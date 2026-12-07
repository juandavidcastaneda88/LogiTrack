package com.logitrack.dto;
import java.math.BigDecimal;
public record ProductoResponse(Long id, String nombre, String categoria, Integer stock, BigDecimal precio) { }
