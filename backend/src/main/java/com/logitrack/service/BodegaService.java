package com.logitrack.service;

import com.logitrack.dto.BodegaRequest;
import com.logitrack.dto.BodegaResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Bodega;
import com.logitrack.model.TipoOperacion;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.InventarioRepository;
import com.logitrack.repository.MovimientoRepository;
import com.logitrack.util.SnapshotUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BodegaService {
    private final BodegaRepository bodegaRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final AuditoriaService auditoriaService;
    public BodegaService(BodegaRepository b, InventarioRepository i, MovimientoRepository m, AuditoriaService a) {
        this.bodegaRepository=b; this.inventarioRepository=i; this.movimientoRepository=m; this.auditoriaService=a;
    }
    @Transactional(readOnly = true)
    public List<BodegaResponse> listar() { return bodegaRepository.findAll(Sort.by("nombre")).stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true)
    public Bodega obtenerEntidad(Long id) { return bodegaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe la bodega con id " + id)); }
    @Transactional(readOnly = true)
    public BodegaResponse obtener(Long id) { return toResponse(obtenerEntidad(id)); }
    @Transactional
    public BodegaResponse crear(BodegaRequest request) {
        Bodega b = new Bodega(); aplicar(b, request); b = bodegaRepository.save(b);
        auditoriaService.registrar(TipoOperacion.INSERT, "Bodega", b.getId(), null, SnapshotUtil.bodega(b));
        return toResponse(b);
    }
    @Transactional
    public BodegaResponse actualizar(Long id, BodegaRequest request) {
        Bodega b = obtenerEntidad(id); String anterior = SnapshotUtil.bodega(b); aplicar(b, request); b = bodegaRepository.save(b);
        auditoriaService.registrar(TipoOperacion.UPDATE, "Bodega", b.getId(), anterior, SnapshotUtil.bodega(b));
        return toResponse(b);
    }
    @Transactional
    public void eliminar(Long id) {
        Bodega b = obtenerEntidad(id);
        if (inventarioRepository.existsByBodegaId(id) || movimientoRepository.existsByBodegaOrigenIdOrBodegaDestinoId(id, id))
            throw new BusinessException("No se puede eliminar la bodega porque tiene inventario o movimientos asociados.");
        String anterior = SnapshotUtil.bodega(b); bodegaRepository.delete(b);
        auditoriaService.registrar(TipoOperacion.DELETE, "Bodega", id, anterior, null);
    }
    private void aplicar(Bodega b, BodegaRequest r) { b.setNombre(r.nombre()); b.setUbicacion(r.ubicacion()); b.setCapacidad(r.capacidad()); b.setEncargado(r.encargado()); }
    private BodegaResponse toResponse(Bodega b) {
        long total = inventarioRepository.findByBodegaId(b.getId()).stream().mapToLong(i -> i.getCantidad()).sum();
        return new BodegaResponse(b.getId(), b.getNombre(), b.getUbicacion(), b.getCapacidad(), b.getEncargado(), total);
    }
}
