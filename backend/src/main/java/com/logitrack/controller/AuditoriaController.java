package com.logitrack.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.logitrack.dto.AuditoriaResponse;
import com.logitrack.model.TipoOperacion;
import com.logitrack.service.AuditoriaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/auditorias") @PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {
    private final AuditoriaService service; public AuditoriaController(AuditoriaService service) { this.service=service; }
    @GetMapping public List<AuditoriaResponse> listar(@RequestParam(required=false) Long usuarioId, @RequestParam(required=false) TipoOperacion operacion) { return service.listar(usuarioId, operacion); }
}
