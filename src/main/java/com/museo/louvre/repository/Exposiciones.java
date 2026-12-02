package com.museo.louvre.repository;

import com.museo.louvre.entity.Exposicion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface Exposiciones extends JpaRepository<Exposicion, Long> {
    List<Exposicion> findByEliminadaFalseOrderByFechaAsc();
    List<Exposicion> findByEliminadaFalseAndDisponibleTrueOrderByFechaAsc();
    Optional<Exposicion> findByIdAndEliminadaFalse(Long id);
}