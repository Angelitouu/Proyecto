package com.museo.louvre.repository;

import com.museo.louvre.entity.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface Eventos extends JpaRepository<Evento, Long> {
    List<Evento> findTop200ByOrderByFechaDesc();
}