package com.logitrack.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
public record BodegaRequest(
    @NotBlank @Size(max=120) String nombre,
    @NotBlank @Size(max=180) String ubicacion,
    @NotNull @DecimalMin("0.01") BigDecimal capacidad,
    @NotBlank @Size(max=120) String encargado
) { }
