package com.logitrack.repository;
import com.logitrack.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByNombreContainingIgnoreCaseOrCategoriaContainingIgnoreCase(String nombre, String categoria);
    List<Producto> findByStockLessThanOrderByStockAsc(Integer limite);
    @Query("select coalesce(sum(p.stock), 0) from Producto p") Long sumarStockTotal();
}
