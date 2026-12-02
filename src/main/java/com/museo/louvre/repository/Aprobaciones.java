package com.museo.louvre.repository;

import com.museo.louvre.entity.Aprobacion;
import com.museo.louvre.entity.EstadoAprobacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface Aprobaciones extends JpaRepository<Aprobacion, Long> {
    Optional<Aprobacion> findByUsuarioId(Long usuarioId);
    List<Aprobacion> findByEstadoOrderBySolicitadoAsc(EstadoAprobacion estado);
    List<Aprobacion> findAllByOrderBySolicitadoDesc();
}