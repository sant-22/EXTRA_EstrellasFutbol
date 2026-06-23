# Extraordinario - Futbolistas

Proyecto funcional con backend Spring Boot y frontend estático para gestionar futbolistas con acceso público por usuario.

## Estructura

- `backend/`: API REST con CRUD, JPA, PostgreSQL y login simple.
- `front/`: interfaz web que consume la API y guarda sesión en el navegador.

## URLs locales

- Front: `http://localhost:5500`
- Back: `http://localhost:8080`

## Cómo funciona el acceso
- Cualquier persona puede entrar con un nombre de usuario.
- Si el usuario no existe, se crea automáticamente.
- Solo `admin` usa contraseña.
- Cada futbolista queda asociado al usuario que lo creó.
- Un usuario normal solo puede editar o borrar sus propios futbolistas.
- `admin` puede editar o borrar cualquiera.

## Ejecución rápida

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd front
python3 -m http.server 5500
```

## PostgreSQL local setup

The project is configured for PostgreSQL. The quick setup below creates a local DB and a user used by the app.

Run these commands (may require sudo):

```bash
# create user and database
sudo -u postgres psql -c "CREATE USER extra_user WITH PASSWORD 'extra_pass';"
sudo -u postgres psql -c "CREATE DATABASE extraordinario OWNER extra_user;"
sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE extraordinario TO extra_user;"
```

The app expects the DB at `jdbc:postgresql://localhost:5432/extraordinario` with user `extra_user` / `extra_pass`.

Login for the admin account: `admin` / `admin`.

## Deploy on Render

Render-compatible settings:

- `PORT` is provided by Render automatically. The backend already uses `server.port=${PORT:8080}`.
- Set these environment variables on the Render web service:
	- `SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<db>?sslmode=require`
	- `SPRING_DATASOURCE_USERNAME=<db-user>`
	- `SPRING_DATASOURCE_PASSWORD=<db-password>`
	- `APP_ADMIN_PASSWORD=<admin-password>`

Backend start command for Render:

```bash
java -jar backend/target/extraordinario-backend-0.0.1-SNAPSHOT.jar
```

Build command for Render:

```bash
cd backend && mvn -DskipTests package
```

Frontend note:

- `front/app.js` uses `window.__API_BASE_URL__ || 'http://localhost:8080'`.
- For a Render-deployed frontend, set `window.__API_BASE_URL__` to your backend URL before loading `app.js`.

If you want, I can add a `render.yaml` blueprint next so the deploy is one-click.

## Campos del modelo

- Nombre
- Nacionalidad
- Edad
- Goles