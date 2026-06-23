const API_BASE_URL = window.__API_BASE_URL__ || 'http://localhost:8080';
const API_URL = `${API_BASE_URL}/api`;

const loginForm = document.getElementById('loginForm');
const loginBtn = document.getElementById('loginBtn');
const loginUsername = document.getElementById('loginUsername');
const loginPassword = document.getElementById('loginPassword');
const authPanel = document.getElementById('authPanel');
const appPanel = document.getElementById('appPanel');
const sessionName = document.getElementById('sessionName');
const sessionRole = document.getElementById('sessionRole');
const logoutBtn = document.getElementById('logoutBtn');

const form = document.getElementById('futbolistaForm');
const formTitle = document.getElementById('formTitle');
const submitBtn = document.getElementById('submitBtn');
const resetBtn = document.getElementById('resetBtn');
const cards = document.getElementById('cards');
const countPill = document.getElementById('countPill');
const message = document.getElementById('message');
const statusDot = document.getElementById('statusDot');
const statusText = document.getElementById('statusText');
const statusDetail = document.getElementById('statusDetail');

const fields = {
  id: document.getElementById('id'),
  nombre: document.getElementById('nombre'),
  nacionalidad: document.getElementById('nacionalidad'),
  edad: document.getElementById('edad'),
  goles: document.getElementById('goles'),
  equipos: document.getElementById('equipos'),
};

const storageKeys = {
  token: 'extraordinario.token',
  username: 'extraordinario.username',
  role: 'extraordinario.role',
};

const state = {
  token: localStorage.getItem(storageKeys.token) || '',
  user: localStorage.getItem(storageKeys.username)
    ? {
        username: localStorage.getItem(storageKeys.username),
        role: localStorage.getItem(storageKeys.role) || 'USER',
      }
    : null,
};

function showMessage(text, type = 'success') {
  message.textContent = text;
  message.classList.remove('hidden', 'error');
  if (type === 'error') {
    message.classList.add('error');
  }
  window.clearTimeout(showMessage.timer);
  showMessage.timer = window.setTimeout(() => message.classList.add('hidden'), 3200);
}

function setOnline(online, detail) {
  statusDot.classList.toggle('online', online);
  statusText.textContent = online ? 'API conectada' : 'Desconectado';
  statusDetail.textContent = detail;
}

function setSession(session) {
  state.token = session.token;
  state.user = {
    username: session.username,
    role: session.role,
  };

  localStorage.setItem(storageKeys.token, session.token);
  localStorage.setItem(storageKeys.username, session.username);
  localStorage.setItem(storageKeys.role, session.role);

  renderSessionState();
}

function clearSession() {
  state.token = '';
  state.user = null;
  localStorage.removeItem(storageKeys.token);
  localStorage.removeItem(storageKeys.username);
  localStorage.removeItem(storageKeys.role);
  renderSessionState();
}

function renderSessionState() {
  const authenticated = Boolean(state.user);
  authPanel.classList.toggle('hidden', authenticated);
  appPanel.classList.toggle('hidden', !authenticated);

  if (!authenticated) {
    sessionName.textContent = 'Sin sesión';
    sessionRole.textContent = '';
    return;
  }

  sessionName.textContent = state.user.username;
  sessionRole.textContent = state.user.role;
}

function resetForm() {
  form.reset();
  fields.id.value = '';
  formTitle.textContent = 'Nuevo futbolista';
  submitBtn.textContent = 'Guardar futbolista';
}

function fillForm(futbolista) {
  fields.id.value = futbolista.id;
  fields.nombre.value = futbolista.nombre;
  fields.nacionalidad.value = futbolista.nacionalidad;
  fields.edad.value = futbolista.edad;
  fields.goles.value = futbolista.goles;
  fields.equipos.value = futbolista.equipos;
  formTitle.textContent = 'Editar futbolista';
  submitBtn.textContent = 'Actualizar futbolista';
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function canEdit(item) {
  if (!state.user) {
    return false;
  }

  return state.user.role === 'ADMIN' || item.ownerUsername === state.user.username;
}

function escapeHtml(value) {
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function renderCards(list) {
  countPill.textContent = `${list.length} futbolistas`;

  if (list.length === 0) {
    cards.innerHTML = `
      <div class="card">
        <h3>No hay registros</h3>
        <p class="meta">Crea el primer futbolista con el formulario de la izquierda.</p>
      </div>
    `;
    return;
  }

  cards.innerHTML = list.map((item) => `
    <article class="card">
      <div class="card-top">
        <div>
          <h3>${escapeHtml(item.nombre)}</h3>
          <p class="meta">${escapeHtml(item.nacionalidad)} · ${item.edad} años · ${item.goles} goles</p>
        </div>
        <span class="tag">${escapeHtml(item.ownerUsername || 'sin dueño')}</span>
      </div>
      <p class="meta small">ID #${item.id}</p>
      <div class="tags">
        ${escapeHtml(item.equipos)
          .split(',')
          .map((equipo) => `<span class="tag">${equipo.trim()}</span>`)
          .join('')}
      </div>
      <div class="actions">
        ${canEdit(item) ? `
        <button class="ghost-btn" type="button" data-edit="${item.id}">Editar</button>
        <button class="ghost-btn danger" type="button" data-delete="${item.id}">Eliminar</button>
        ` : '<span class="meta small">Solo el dueño o admin puede modificarlo</span>'}
      </div>
    </article>
  `).join('');
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, {
    headers: {
      'Content-Type': 'application/json',
      ...(state.token ? { 'X-Auth-Token': state.token } : {}),
      ...(options.headers ?? {}),
    },
    ...options,
  });

  const contentType = response.headers.get('content-type') || '';
  const payload = contentType.includes('application/json') ? await response.json() : null;

  if (!response.ok) {
    const error = new Error(payload?.message || `Error HTTP ${response.status}`);
    error.status = response.status;
    throw error;
  }

  return payload;
}

async function login(event) {
  event.preventDefault();

  loginBtn.disabled = true;

  try {
    const session = await requestJson(`${API_URL}/auth/login`, {
      method: 'POST',
      body: JSON.stringify({
        username: loginUsername.value.trim(),
        password: loginPassword.value,
      }),
    });

    setSession(session);
    resetForm();
    showMessage(`Bienvenido, ${session.username}`);
    await loadFutbolistas();
  } catch (error) {
    showMessage(error.message, 'error');
  } finally {
    loginBtn.disabled = false;
  }
}

async function restoreSession() {
  if (!state.token) {
    renderSessionState();
    setOnline(false, 'Debes iniciar sesión para usar la API');
    return;
  }

  try {
    const me = await requestJson(`${API_URL}/auth/me`, { method: 'GET' });
    setSession({ token: state.token, ...me });
    setOnline(true, `Sesión activa como ${me.username}`);
    await loadFutbolistas();
  } catch (error) {
    clearSession();
    setOnline(false, 'La sesión expiró o no es válida');
    showMessage('Inicia sesión de nuevo', 'error');
  }
}

async function loadFutbolistas() {
  if (!state.user) {
    renderCards([]);
    return;
  }

  try {
    const list = await requestJson(`${API_URL}/futbolistas`);
    renderCards(list);
    setOnline(true, `Se cargaron ${list.length} futbolistas desde la API`);
  } catch (error) {
    if (error.status === 401) {
      clearSession();
      setOnline(false, 'La sesión dejó de ser válida');
      showMessage('Vuelve a entrar con tu usuario', 'error');
      return;
    }

    setOnline(false, 'No se pudo conectar con el backend');
    renderCards([]);
    showMessage(error.message, 'error');
  }
}

async function saveFutbolista(event) {
  event.preventDefault();

  const payload = {
    nombre: fields.nombre.value.trim(),
    nacionalidad: fields.nacionalidad.value.trim(),
    edad: Number(fields.edad.value),
    goles: Number(fields.goles.value),
    equipos: fields.equipos.value.trim(),
  };

  try {
    const isEditing = Boolean(fields.id.value);
    const method = isEditing ? 'PUT' : 'POST';
    const url = isEditing ? `${API_URL}/futbolistas/${fields.id.value}` : `${API_URL}/futbolistas`;
    await requestJson(url, {
      method,
      body: JSON.stringify(payload),
    });
    showMessage(isEditing ? 'Futbolista actualizado' : 'Futbolista creado');
    resetForm();
    await loadFutbolistas();
  } catch (error) {
    showMessage(error.message, 'error');
  }
}

async function deleteFutbolista(id) {
  if (!window.confirm('¿Eliminar este futbolista?')) {
    return;
  }

  try {
    await requestJson(`${API_URL}/futbolistas/${id}`, { method: 'DELETE' });
    showMessage('Futbolista eliminado');
    if (fields.id.value === String(id)) {
      resetForm();
    }
    await loadFutbolistas();
  } catch (error) {
    showMessage(error.message, 'error');
  }
}

async function loadFutbolistaById(id) {
  try {
    const futbolista = await requestJson(`${API_URL}/futbolistas/${id}`);
    fillForm(futbolista);
  } catch (error) {
    showMessage(error.message, 'error');
  }
}

function logout() {
  clearSession();
  resetForm();
  renderCards([]);
  setOnline(false, 'Sin sesión activa');
  showMessage('Sesión cerrada');
}

cards.addEventListener('click', (event) => {
  const editId = event.target.dataset.edit;
  const deleteId = event.target.dataset.delete;

  if (editId) {
    loadFutbolistaById(editId);
  }

  if (deleteId) {
    deleteFutbolista(deleteId);
  }
});

loginForm.addEventListener('submit', login);
form.addEventListener('submit', saveFutbolista);
resetBtn.addEventListener('click', resetForm);
logoutBtn.addEventListener('click', logout);

renderSessionState();
restoreSession();