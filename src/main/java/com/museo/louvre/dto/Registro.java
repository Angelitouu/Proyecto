package com.museo.louvre.dto;

import jakarta.validation.constraints.*;

public class Registro {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    @Size(max = 254)
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = "^.{8,72}$", message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}