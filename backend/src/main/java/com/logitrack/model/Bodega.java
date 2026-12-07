package com.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "bodegas")
public class Bodega {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120) private String nombre;
    @Column(nullable = false, length = 180) private String ubicacion;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal capacidad;
    @Column(nullable = false, length = 120) private String encargado;
}
