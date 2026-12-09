package com.logitrack.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.logitrack.dto.MovimientoCrearRequest;
import com.logitrack.dto.MovimientoResponse;
import com.logitrack.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/movimientos")
public class MovimientoController {
    private final MovimientoService service; public MovimientoController(MovimientoService service) { this.service=service; }
    @GetMapping public List<MovimientoResponse> listar(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta) { return service.listar(desde, hasta); }
    @GetMapping("/{id}") public MovimientoResponse obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public MovimientoResponse crear(@Valid @RequestBody MovimientoCrearRequest request) { return service.crear(request); }
}
