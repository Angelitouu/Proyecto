package com.museo.louvre.dto;

import com.museo.louvre.entity.CodigoRol;
import jakarta.validation.constraints.*;

public class FormUsuario {
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    @Size(max = 254)
    private String correo;

    @Pattern(regexp = "^$|^.{8,72}$", message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    @NotNull(message = "Selecciona un rol")
    private CodigoRol rol;

    private boolean bloqueado;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public CodigoRol getRol() { return rol; }
    public void setRol(CodigoRol rol) { this.rol = rol; }
    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
}