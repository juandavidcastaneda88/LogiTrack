package com.logitrack.repository;
import com.logitrack.model.MovimientoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface MovimientoDetalleRepository extends JpaRepository<MovimientoDetalle, Long> {
    boolean existsByProductoId(Long productoId);
    @Query("select d.producto.id, d.producto.nombre, coalesce(sum(d.cantidad), 0) from MovimientoDetalle d group by d.producto.id, d.producto.nombre order by sum(d.cantidad) desc")
    List<Object[]> productosMasMovidos();
}
