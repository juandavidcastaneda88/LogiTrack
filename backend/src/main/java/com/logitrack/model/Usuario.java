package com.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80) private String nombre;
    @Column(nullable = false, length = 80) private String apellido;
    @Column(nullable = false, length = 180) private String direccion;
    @Column(nullable = false, unique = true, length = 140) private String correo;
    @Column(nullable = false, length = 255) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Rol rol;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private EstadoUsuario estado;
    @Column(name = "fecha_registro", nullable = false) private LocalDateTime fechaRegistro;

    @PrePersist
    void antesDeGuardar() { if (fechaRegistro == null) fechaRegistro = LocalDateTime.now(); }
}
