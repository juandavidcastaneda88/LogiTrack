package com.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "inventarios", uniqueConstraints = @UniqueConstraint(name = "uk_inventario_bodega_producto", columnNames = {"bodega_id", "producto_id"}))
public class Inventario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "bodega_id", nullable = false) private Bodega bodega;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "producto_id", nullable = false) private Producto producto;
    @Column(nullable = false) private Integer cantidad = 0;
}
