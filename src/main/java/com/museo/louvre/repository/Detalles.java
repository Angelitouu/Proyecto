package com.museo.louvre.repository;

import com.museo.louvre.entity.DetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface Detalles extends JpaRepository<DetalleCompra, Long> {
    List<DetalleCompra> findByCompraIdIn(List<Long> compraIds);
}