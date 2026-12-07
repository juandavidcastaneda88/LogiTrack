package com.logitrack.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
public record ProductoCrearRequest(
    @NotBlank @Size(max=140) String nombre,
    @NotBlank @Size(max=100) String categoria,
    @NotNull @Min(0) Integer stock,
    @NotNull @DecimalMin("0.01") BigDecimal precio,
    Long bodegaInicialId
) { }
