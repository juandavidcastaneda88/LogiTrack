package com.logitrack.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.logitrack.dto.*;
import com.logitrack.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService service; public ProductoController(ProductoService service) { this.service=service; }
    @GetMapping public List<ProductoResponse> listar(@RequestParam(required=false) String buscar) { return service.listar(buscar); }
    @GetMapping("/{id}") public ProductoResponse obtener(@PathVariable Long id) { return service.obtener(id); }
    @GetMapping("/stock-bajo") public List<ProductoResponse> stockBajo() { return service.stockBajo(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')") public ProductoResponse crear(@Valid @RequestBody ProductoCrearRequest request) { return service.crear(request); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoActualizarRequest request) { return service.actualizar(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
