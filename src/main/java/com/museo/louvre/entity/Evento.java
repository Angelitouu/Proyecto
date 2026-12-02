package com.museo.louvre.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bitacora")
public class Evento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 254)
    private String responsable;

    @Column(nullable = false, length = 40)
    private String accion;

    @Column(nullable = false)
    private OffsetDateTime fecha;

    @Column(nullable = false, length = 45)
    private String ip;

    @Column(nullable = false, length = 40)
    private String entidad;

    @Column
    private Long identificador;

    @Column(nullable = false, length = 500)
    private String descripcion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public OffsetDateTime getFecha() { return fecha; }
    public void setFecha(OffsetDateTime fecha) { this.fecha = fecha; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public Long getIdentificador() { return identificador; }
    public void setIdentificador(Long identificador) { this.identificador = identificador; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}