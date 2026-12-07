package com.logitrack.dto;

import com.logitrack.model.TipoOperacion;
import java.time.LocalDateTime;

public record AuditoriaResponse(
        Long id,
        TipoOperacion tipoOperacion,
        LocalDateTime fechaHora,
        String usuario,
        String entidad,
        Long entidadId,
        String valoresAnteriores,
        String valoresNuevos
) { }
