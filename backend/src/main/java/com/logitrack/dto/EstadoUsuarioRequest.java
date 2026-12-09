package com.logitrack.dto;
import com.logitrack.model.EstadoUsuario;
import jakarta.validation.constraints.NotNull;
public record EstadoUsuarioRequest(@NotNull EstadoUsuario estado) { }
