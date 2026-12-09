package com.logitrack.controller;

import com.logitrack.dto.*;
import com.logitrack.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService=authService; }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request) { return authService.login(request); }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public UsuarioResponse register(@Valid @RequestBody RegistroRequest request) { return authService.registrar(request); }
}
