package com.santi.extraordinario.service.impl;

import com.santi.extraordinario.domain.AppUser;
import com.santi.extraordinario.domain.UserSession;
import com.santi.extraordinario.dto.AuthLoginRequest;
import com.santi.extraordinario.dto.AuthResponse;
import com.santi.extraordinario.dto.CurrentUserResponse;
import com.santi.extraordinario.exception.UnauthorizedAccessException;
import com.santi.extraordinario.repository.AppUserRepository;
import com.santi.extraordinario.repository.UserSessionRepository;
import com.santi.extraordinario.service.AuthService;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final UserSessionRepository userSessionRepository;
    private final String adminUsername;
    private final String adminPassword;

    public AuthServiceImpl(
            AppUserRepository appUserRepository,
            UserSessionRepository userSessionRepository,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password:admin}") String adminPassword) {
        this.appUserRepository = appUserRepository;
        this.userSessionRepository = userSessionRepository;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public AuthResponse login(AuthLoginRequest request) {
        if (request == null || request.username() == null || request.username().trim().isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        }

        String username = request.username().trim();
        String password = request.password() == null ? "" : request.password().trim();

        AppUser user;
        if (adminUsername.equalsIgnoreCase(username)) {
            if (password.isBlank()) {
                throw new UnauthorizedAccessException("El admin necesita contraseña");
            }
            if (!Objects.equals(adminPassword, password)) {
                throw new UnauthorizedAccessException("Contraseña incorrecta");
            }
            user = appUserRepository.findByUsername(adminUsername).orElseGet(this::createAdmin);
            user.setPassword(adminPassword);
            user.setRole("ADMIN");
            user = appUserRepository.save(user);
        } else {
            if (!password.isBlank()) {
                throw new IllegalArgumentException("Los usuarios normales no usan contraseña");
            }
            user = appUserRepository.findByUsername(username).orElseGet(() -> createUser(username));
        }

        UserSession session = new UserSession();
        session.setToken(UUID.randomUUID().toString());
        session.setUsername(user.getUsername());
        session.setRole(user.getRole());
        userSessionRepository.save(session);

        return new AuthResponse(session.getToken(), user.getUsername(), user.getRole());
    }

    @Override
    public AppUser requireUser(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedAccessException("Debes iniciar sesión");
        }

        UserSession session = userSessionRepository.findByToken(token.trim())
                .orElseThrow(() -> new UnauthorizedAccessException("Sesión inválida"));

        return appUserRepository.findByUsername(session.getUsername())
                .orElseThrow(() -> new UnauthorizedAccessException("Usuario no encontrado"));
    }

    @Override
    public CurrentUserResponse toCurrentUserResponse(AppUser user) {
        return new CurrentUserResponse(user.getUsername(), user.getRole());
    }

    private AppUser createAdmin() {
        AppUser admin = new AppUser();
        admin.setUsername(adminUsername);
        admin.setPassword(adminPassword);
        admin.setRole("ADMIN");
        return appUserRepository.save(admin);
    }

    private AppUser createUser(String username) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setRole("USER");
        user.setPassword(null);
        return appUserRepository.save(user);
    }
}