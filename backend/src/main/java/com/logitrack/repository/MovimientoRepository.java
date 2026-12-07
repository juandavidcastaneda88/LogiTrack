package com.logitrack.repository;
import com.logitrack.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findAllByOrderByFechaDesc();
    List<Movimiento> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);
    long countByFechaBetween(LocalDateTime desde, LocalDateTime hasta);
    boolean existsByBodegaOrigenIdOrBodegaDestinoId(Long origenId, Long destinoId);
}
