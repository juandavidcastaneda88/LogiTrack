package com.logitrack.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.logitrack.dto.ReporteResumenResponse;
import com.logitrack.service.ReporteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth") @RequestMapping("/api/reportes")
public class ReporteController {
    private final ReporteService service; public ReporteController(ReporteService service) { this.service=service; }
    @GetMapping("/resumen") public ReporteResumenResponse resumen() { return service.resumen(); }
}
