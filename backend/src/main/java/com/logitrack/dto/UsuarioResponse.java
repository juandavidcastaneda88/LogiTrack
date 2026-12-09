package com.logitrack.dto;
import com.logitrack.model.EstadoUsuario;
import com.logitrack.model.Rol;
import java.time.LocalDateTime;
public record UsuarioResponse(Long id, String nombre, String apellido, String direccion, String correo, Rol rol, EstadoUsuario estado, LocalDateTime fechaRegistro) { }
