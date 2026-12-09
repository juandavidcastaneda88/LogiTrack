package com.logitrack.dto;
import com.logitrack.model.Rol;
import java.time.Instant;
public record AuthResponse(String token, String tipo, Long id, String nombre, String apellido, String correo, Rol rol, Instant expiraEn) { }
