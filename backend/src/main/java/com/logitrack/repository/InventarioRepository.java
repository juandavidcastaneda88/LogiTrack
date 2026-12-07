package com.logitrack.repository;
import com.logitrack.model.Inventario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    Optional<Inventario> findByProductoIdAndBodegaId(Long productoId, Long bodegaId);
    List<Inventario> findByBodegaId(Long bodegaId);
    List<Inventario> findByProductoId(Long productoId);
    boolean existsByBodegaId(Long bodegaId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventario i where i.producto.id = :productoId and i.bodega.id = :bodegaId")
    Optional<Inventario> buscarParaActualizar(@Param("productoId") Long productoId, @Param("bodegaId") Long bodegaId);
    @Query("select i.bodega.id, i.bodega.nombre, coalesce(sum(i.cantidad), 0) from Inventario i group by i.bodega.id, i.bodega.nombre order by i.bodega.nombre")
    List<Object[]> resumenPorBodega();
}
