package com.logitrack.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
public record ProductoActualizarRequest(
    @NotBlank @Size(max=140) String nombre,
    @NotBlank @Size(max=100) String categoria,
    @NotNull @DecimalMin("0.01") BigDecimal precio
) { }
