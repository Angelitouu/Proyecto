package com.museo.louvre.repository;

import com.museo.louvre.entity.CodigoRol;
import com.museo.louvre.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Roles extends JpaRepository<Rol, CodigoRol> {}