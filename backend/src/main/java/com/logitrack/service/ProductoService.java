package com.logitrack.service;

import com.logitrack.dto.ProductoActualizarRequest;
import com.logitrack.dto.ProductoCrearRequest;
import com.logitrack.dto.ProductoResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Bodega;
import com.logitrack.model.Inventario;
import com.logitrack.model.Producto;
import com.logitrack.model.TipoOperacion;
import com.logitrack.repository.InventarioRepository;
import com.logitrack.repository.MovimientoDetalleRepository;
import com.logitrack.repository.ProductoRepository;
import com.logitrack.util.SnapshotUtil;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final BodegaService bodegaService;
    private final InventarioRepository inventarioRepository;
    private final MovimientoDetalleRepository detalleRepository;
    private final AuditoriaService auditoriaService;
    public ProductoService(ProductoRepository p, BodegaService b, InventarioRepository i, MovimientoDetalleRepository d, AuditoriaService a) {
        this.productoRepository=p; this.bodegaService=b; this.inventarioRepository=i; this.detalleRepository=d; this.auditoriaService=a;
    }
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String buscar) {
        List<Producto> rows = buscar == null || buscar.isBlank() ? productoRepository.findAll(Sort.by("nombre")) : productoRepository.findByNombreContainingIgnoreCaseOrCategoriaContainingIgnoreCase(buscar, buscar);
        return rows.stream().map(this::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public Producto obtenerEntidad(Long id) { return productoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe el producto con id " + id)); }
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) { return toResponse(obtenerEntidad(id)); }
    @Transactional(readOnly = true)
    public List<ProductoResponse> stockBajo() { return productoRepository.findByStockLessThanOrderByStockAsc(10).stream().map(this::toResponse).toList(); }
    @Transactional
    public ProductoResponse crear(ProductoCrearRequest request) {
        Producto p = new Producto(); p.setNombre(request.nombre()); p.setCategoria(request.categoria()); p.setPrecio(request.precio()); p.setStock(request.stock());
        if (request.stock() > 0 && request.bodegaInicialId() == null) throw new BusinessException("Indica la bodega inicial cuando registres stock mayor que cero.");
        p = productoRepository.save(p);
        if (request.stock() > 0) {
            Bodega b = bodegaService.obtenerEntidad(request.bodegaInicialId());
            Inventario inv = new Inventario(); inv.setProducto(p); inv.setBodega(b); inv.setCantidad(request.stock()); inventarioRepository.save(inv);
        }
        auditoriaService.registrar(TipoOperacion.INSERT, "Producto", p.getId(), null, SnapshotUtil.producto(p));
        return toResponse(p);
    }
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoActualizarRequest request) {
        Producto p = obtenerEntidad(id); String anterior = SnapshotUtil.producto(p);
        p.setNombre(request.nombre()); p.setCategoria(request.categoria()); p.setPrecio(request.precio());
        p = productoRepository.save(p); auditoriaService.registrar(TipoOperacion.UPDATE, "Producto", id, anterior, SnapshotUtil.producto(p));
        return toResponse(p);
    }
    @Transactional
    public void eliminar(Long id) {
        Producto p = obtenerEntidad(id);
        if (p.getStock() > 0 || detalleRepository.existsByProductoId(id)) throw new BusinessException("No se puede eliminar el producto porque tiene stock o aparece en movimientos.");
        String anterior = SnapshotUtil.producto(p);
        inventarioRepository.findByProductoId(id).forEach(inventarioRepository::delete);
        productoRepository.delete(p); auditoriaService.registrar(TipoOperacion.DELETE, "Producto", id, anterior, null);
    }
    private ProductoResponse toResponse(Producto p) { return new ProductoResponse(p.getId(), p.getNombre(), p.getCategoria(), p.getStock(), p.getPrecio()); }
}
