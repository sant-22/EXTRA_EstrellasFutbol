package com.santi.extraordinario.controller;

import com.santi.extraordinario.domain.AppUser;
import com.santi.extraordinario.dto.FutbolistaRequest;
import com.santi.extraordinario.dto.FutbolistaResponse;
import com.santi.extraordinario.service.AuthService;
import com.santi.extraordinario.service.FutbolistaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/futbolistas")
public class FutbolistaController {

    private final FutbolistaService futbolistaService;
    private final AuthService authService;

    public FutbolistaController(FutbolistaService futbolistaService, AuthService authService) {
        this.futbolistaService = futbolistaService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<FutbolistaResponse>> listar(@RequestHeader(name = "X-Auth-Token", required = false) String token) {
        AppUser currentUser = authService.requireUser(token);
        return ResponseEntity.ok(futbolistaService.findAll(currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FutbolistaResponse> obtener(
            @PathVariable Long id,
            @RequestHeader(name = "X-Auth-Token", required = false) String token) {
        AppUser currentUser = authService.requireUser(token);
        return ResponseEntity.ok(futbolistaService.findById(id, currentUser));
    }

    @PostMapping
    public ResponseEntity<FutbolistaResponse> crear(
            @RequestBody FutbolistaRequest request,
            @RequestHeader(name = "X-Auth-Token", required = false) String token) {
        AppUser currentUser = authService.requireUser(token);
        return ResponseEntity.status(HttpStatus.CREATED).body(futbolistaService.create(request, currentUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FutbolistaResponse> actualizar(
            @PathVariable Long id,
            @RequestBody FutbolistaRequest request,
            @RequestHeader(name = "X-Auth-Token", required = false) String token) {
        AppUser currentUser = authService.requireUser(token);
        return ResponseEntity.ok(futbolistaService.update(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader(name = "X-Auth-Token", required = false) String token) {
        AppUser currentUser = authService.requireUser(token);
        futbolistaService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}