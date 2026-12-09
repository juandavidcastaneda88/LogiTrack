package com.logitrack.service;

import com.logitrack.dto.MovimientoCrearRequest;
import com.logitrack.dto.MovimientoDetalleResponse;
import com.logitrack.dto.MovimientoResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.*;
import com.logitrack.repository.*;
import com.logitrack.util.SnapshotUtil;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final BodegaRepository bodegaRepository;
    private final InventarioRepository inventarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public MovimientoService(MovimientoRepository m, ProductoRepository p, BodegaRepository b, InventarioRepository i, UsuarioRepository u, AuditoriaService a) {
        this.movimientoRepository=m; this.productoRepository=p; this.bodegaRepository=b; this.inventarioRepository=i; this.usuarioRepository=u; this.auditoriaService=a;
    }

    @Transactional
    public MovimientoResponse crear(MovimientoCrearRequest request) {
        validarBodegas(request);
        String correo = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado."));
        Bodega origen = request.bodegaOrigenId() == null ? null : bodegaRepository.findById(request.bodegaOrigenId()).orElseThrow(() -> new ResourceNotFoundException("No existe la bodega de origen."));
        Bodega destino = request.bodegaDestinoId() == null ? null : bodegaRepository.findById(request.bodegaDestinoId()).orElseThrow(() -> new ResourceNotFoundException("No existe la bodega de destino."));

        Set<Long> ids = new HashSet<>();
        Movimiento movimiento = new Movimiento(); movimiento.setTipo(request.tipo()); movimiento.setUsuario(usuario); movimiento.setBodegaOrigen(origen); movimiento.setBodegaDestino(destino);
        List<String> detalleAuditoria = new ArrayList<>();

        for (var linea : request.detalles()) {
            if (!ids.add(linea.productoId())) throw new BusinessException("No repitas productos en el mismo movimiento; combina sus cantidades en una sola línea.");
            Producto producto = productoRepository.findById(linea.productoId()).orElseThrow(() -> new ResourceNotFoundException("No existe el producto con id " + linea.productoId()));
            Integer cantidad = linea.cantidad();

            if (request.tipo() == TipoMovimiento.SALIDA || request.tipo() == TipoMovimiento.TRANSFERENCIA) {
                Inventario invOrigen = inventarioRepository.buscarParaActualizar(producto.getId(), origen.getId())
                    .orElseThrow(() -> new BusinessException("El producto " + producto.getNombre() + " no tiene inventario registrado en la bodega de origen."));
                if (invOrigen.getCantidad() < cantidad) throw new BusinessException("Stock insuficiente de " + producto.getNombre() + " en " + origen.getNombre() + ". Disponible: " + invOrigen.getCantidad());
                invOrigen.setCantidad(invOrigen.getCantidad() - cantidad); inventarioRepository.save(invOrigen);
            }

            if (request.tipo() == TipoMovimiento.ENTRADA || request.tipo() == TipoMovimiento.TRANSFERENCIA) {
                Inventario invDestino = inventarioRepository.buscarParaActualizar(producto.getId(), destino.getId()).orElseGet(() -> {
                    Inventario nuevo = new Inventario(); nuevo.setProducto(producto); nuevo.setBodega(destino); nuevo.setCantidad(0); return nuevo;
                });
                invDestino.setCantidad(invDestino.getCantidad() + cantidad); inventarioRepository.save(invDestino);
            }

            if (request.tipo() == TipoMovimiento.ENTRADA) producto.setStock(producto.getStock() + cantidad);
            if (request.tipo() == TipoMovimiento.SALIDA) producto.setStock(producto.getStock() - cantidad);

            MovimientoDetalle detalle = new MovimientoDetalle(); detalle.setMovimiento(movimiento); detalle.setProducto(producto); detalle.setCantidad(cantidad); movimiento.getDetalles().add(detalle);
            detalleAuditoria.add("{\"productoId\":" + producto.getId() + ",\"producto\":\"" + escapar(producto.getNombre()) + "\",\"cantidad\":" + cantidad + "}");
        }

        movimiento = movimientoRepository.save(movimiento);
        String nuevo = SnapshotUtil.movimiento(movimiento.getTipo().name(), origen == null ? null : origen.getId(), destino == null ? null : destino.getId(), "[" + String.join(",", detalleAuditoria) + "]");
        auditoriaService.registrar(TipoOperacion.INSERT, "Movimiento", movimiento.getId(), null, nuevo);
        return toResponse(movimiento);
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(LocalDate desde, LocalDate hasta) {
        if ((desde == null) != (hasta == null)) throw new BusinessException("Debes indicar las dos fechas: desde y hasta.");
        if (desde != null && hasta.isBefore(desde)) throw new BusinessException("La fecha hasta no puede ser anterior a desde.");
        List<Movimiento> rows = desde == null ? movimientoRepository.findAll(Sort.by(Sort.Direction.DESC, "fecha"))
            : movimientoRepository.findByFechaBetweenOrderByFechaDesc(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));
        return rows.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Long id) {
        Movimiento m = movimientoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe el movimiento con id " + id));
        return toResponse(m);
    }

    private void validarBodegas(MovimientoCrearRequest r) {
        switch (r.tipo()) {
            case ENTRADA -> { if (r.bodegaDestinoId() == null || r.bodegaOrigenId() != null) throw new BusinessException("Una ENTRADA requiere bodega destino y no requiere origen."); }
            case SALIDA -> { if (r.bodegaOrigenId() == null || r.bodegaDestinoId() != null) throw new BusinessException("Una SALIDA requiere bodega origen y no requiere destino."); }
            case TRANSFERENCIA -> { if (r.bodegaOrigenId() == null || r.bodegaDestinoId() == null) throw new BusinessException("Una TRANSFERENCIA requiere bodega origen y destino."); if (r.bodegaOrigenId().equals(r.bodegaDestinoId())) throw new BusinessException("La bodega origen y destino deben ser diferentes."); }
        }
    }
    private MovimientoResponse toResponse(Movimiento m) {
        List<MovimientoDetalleResponse> detalles = m.getDetalles().stream().map(d -> new MovimientoDetalleResponse(d.getProducto().getId(), d.getProducto().getNombre(), d.getCantidad())).toList();
        return new MovimientoResponse(m.getId(), m.getFecha(), m.getTipo(), m.getUsuario().getCorreo(), m.getBodegaOrigen() == null ? null : m.getBodegaOrigen().getNombre(), m.getBodegaDestino() == null ? null : m.getBodegaDestino().getNombre(), detalles);
    }
    private String escapar(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
}
