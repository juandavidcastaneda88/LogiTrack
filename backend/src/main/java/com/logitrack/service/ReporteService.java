package com.logitrack.service;

import com.logitrack.dto.*;
import com.logitrack.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReporteService {
    private final BodegaRepository bodegaRepository; private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository; private final InventarioRepository inventarioRepository;
    private final MovimientoDetalleRepository movimientoDetalleRepository; private final ProductoService productoService;
    public ReporteService(BodegaRepository b, ProductoRepository p, MovimientoRepository m, InventarioRepository i, MovimientoDetalleRepository d, ProductoService ps) {
        this.bodegaRepository=b; this.productoRepository=p; this.movimientoRepository=m; this.inventarioRepository=i; this.movimientoDetalleRepository=d; this.productoService=ps;
    }
    @Transactional(readOnly = true)
    public ReporteResumenResponse resumen() {
        LocalDate hoy = LocalDate.now();
        long movimientosHoy = movimientoRepository.countByFechaBetween(hoy.atStartOfDay(), hoy.atTime(LocalTime.MAX));
        List<StockBodegaResponse> stock = bodegaRepository.findAll(org.springframework.data.domain.Sort.by("nombre")).stream()
            .map(b -> new StockBodegaResponse(b.getId(), b.getNombre(), inventarioRepository.findByBodegaId(b.getId()).stream().mapToLong(i -> i.getCantidad()).sum()))
            .toList();
        List<ProductoMovidoResponse> masMovidos = movimientoDetalleRepository.productosMasMovidos().stream().limit(5)
            .map(r -> new ProductoMovidoResponse(((Number) r[0]).longValue(), (String) r[1], ((Number) r[2]).longValue())).toList();
        Long totalStock = productoRepository.sumarStockTotal();
        return new ReporteResumenResponse(bodegaRepository.count(), productoRepository.count(), totalStock == null ? 0L : totalStock, movimientosHoy, movimientoRepository.count(), stock, masMovidos, productoService.stockBajo());
    }
}
