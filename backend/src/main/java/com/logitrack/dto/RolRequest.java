package com.logitrack.dto;
import com.logitrack.model.Rol;
import jakarta.validation.constraints.NotNull;
public record RolRequest(@NotNull Rol rol) { }
