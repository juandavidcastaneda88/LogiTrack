package com.logitrack.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.logitrack.dto.*;
import com.logitrack.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/usuarios") @PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {
    private final UsuarioService service; public UsuarioController(UsuarioService service) { this.service=service; }
    @GetMapping public List<UsuarioResponse> listar() { return service.listar(); }
    @PatchMapping("/{id}/estado") public UsuarioResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoUsuarioRequest request) { return service.cambiarEstado(id, request); }
    @PatchMapping("/{id}/rol") public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody RolRequest request) { return service.cambiarRol(id, request); }
}
