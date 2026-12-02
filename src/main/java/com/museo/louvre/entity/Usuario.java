package com.museo.louvre.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, unique = true, length = 254)
    private String correo;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rol", nullable = false)
    private Rol rol;

    @Column(nullable = false)
    private boolean bloqueado = false;

    @Column(name = "revision_sesion", nullable = false)
    private long revisionSesion = 0L;

    @Column(nullable = false)
    private OffsetDateTime creado;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
    public long getRevisionSesion() { return revisionSesion; }
    public void setRevisionSesion(long revisionSesion) { this.revisionSesion = revisionSesion; }
    public OffsetDateTime getCreado() { return creado; }
    public void setCreado(OffsetDateTime creado) { this.creado = creado; }
}