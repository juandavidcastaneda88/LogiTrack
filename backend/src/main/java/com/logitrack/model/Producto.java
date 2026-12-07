package com.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "productos")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 140) private String nombre;
    @Column(nullable = false, length = 100) private String categoria;
    @Column(nullable = false) private Integer stock = 0;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal precio;
}
