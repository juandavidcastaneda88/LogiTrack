package com.logitrack.dto;
import java.math.BigDecimal;
public record BodegaResponse(Long id, String nombre, String ubicacion, BigDecimal capacidad, String encargado, Long stockActual) { }
