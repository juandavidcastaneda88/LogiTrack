package com.logitrack.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record RegistroRequest(
    @NotBlank @Size(max=80) String nombre,
    @NotBlank @Size(max=80) String apellido,
    @NotBlank @Size(max=180) String direccion,
    @NotBlank @Email @Size(max=140) String correo,
    @NotBlank @Size(min=8, max=72) String password
) { }
