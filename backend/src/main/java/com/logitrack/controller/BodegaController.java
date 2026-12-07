package com.logitrack.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.logitrack.dto.BodegaRequest;
import com.logitrack.dto.BodegaResponse;
import com.logitrack.service.BodegaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/bodegas")
public class BodegaController {
    private final BodegaService service; public BodegaController(BodegaService service) { this.service=service; }
    @GetMapping public List<BodegaResponse> listar() { return service.listar(); }
    @GetMapping("/{id}") public BodegaResponse obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')") public BodegaResponse crear(@Valid @RequestBody BodegaRequest request) { return service.crear(request); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public BodegaResponse actualizar(@PathVariable Long id, @Valid @RequestBody BodegaRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
