package com.museo.louvre.repository;

import com.museo.louvre.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.OffsetDateTime;
import java.util.List;

public interface Compras extends JpaRepository<Compra, Long> {
    List<Compra> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Compra> findAllByOrderByFechaDesc();
    List<Compra> findByFechaBetweenOrderByFechaDesc(OffsetDateTime desde, OffsetDateTime hasta);
}