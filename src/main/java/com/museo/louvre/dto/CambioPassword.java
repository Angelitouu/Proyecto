package com.museo.louvre.dto;

import jakarta.validation.constraints.*;

public class CambioPassword {
    @NotBlank(message = "Ingresa tu contraseña actual")
    private String actual;

    @NotBlank(message = "Ingresa la nueva contraseña")
    @Pattern(regexp = "^.{8,72}$", message = "La nueva contraseña debe tener al menos 8 caracteres")
    private String nueva;

    public String getActual() { return actual; }
    public void setActual(String actual) { this.actual = actual; }
    public String getNueva() { return nueva; }
    public void setNueva(String nueva) { this.nueva = nueva; }
}