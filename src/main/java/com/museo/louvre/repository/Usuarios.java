package com.museo.louvre.repository;

import com.museo.louvre.entity.CodigoRol;
import com.museo.louvre.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface Usuarios extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    List<Usuario> findAllByOrderByCreadoDesc();
    long countByRolCodigoAndBloqueadoFalse(CodigoRol codigo);
}