package com.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name = "auditorias")
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(name = "tipo_operacion", nullable = false, length = 16) private TipoOperacion tipoOperacion;
    @Column(name = "fecha_hora", nullable = false) private LocalDateTime fechaHora;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "usuario_id") private Usuario usuario;
    @Column(name = "usuario_correo", length = 140) private String usuarioCorreo;
    @Column(nullable = false, length = 80) private String entidad;
    @Column(name = "entidad_id") private Long entidadId;
    @Lob @Column(name = "valores_anteriores") private String valoresAnteriores;
    @Lob @Column(name = "valores_nuevos") private String valoresNuevos;

    @PrePersist
    void antesDeGuardar() { if (fechaHora == null) fechaHora = LocalDateTime.now(); }
}
