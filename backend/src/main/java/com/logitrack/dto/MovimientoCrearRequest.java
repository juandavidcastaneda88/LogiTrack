package com.logitrack.dto;
import com.logitrack.model.TipoMovimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
public record MovimientoCrearRequest(
    @NotNull TipoMovimiento tipo,
    Long bodegaOrigenId,
    Long bodegaDestinoId,
    @NotEmpty List<@Valid MovimientoDetalleRequest> detalles
) { }
