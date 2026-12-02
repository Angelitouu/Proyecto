package com.museo.louvre.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Rol {
    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "codigo", length = 20)
    private CodigoRol codigo;

    public Rol() {}
    public Rol(CodigoRol codigo) { this.codigo = codigo; }

    public CodigoRol getCodigo() { return codigo; }
    public void setCodigo(CodigoRol codigo) { this.codigo = codigo; }
}