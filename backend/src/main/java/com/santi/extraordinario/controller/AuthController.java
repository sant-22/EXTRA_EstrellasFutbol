package com.santi.extraordinario.controller;

import com.santi.extraordinario.dto.AuthLoginRequest;
import com.santi.extraordinario.dto.AuthResponse;
import com.santi.extraordinario.dto.CurrentUserResponse;
import com.santi.extraordinario.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthLoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me(@RequestHeader(name = "X-Auth-Token", required = false) String token) {
        return ResponseEntity.ok(authService.toCurrentUserResponse(authService.requireUser(token)));
    }
}