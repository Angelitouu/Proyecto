package com.museo.louvre.dto;

import jakarta.validation.constraints.*;

public class Cantidad {
    @NotNull(message = "Ingresa una cantidad")
    @Min(value = 1, message = "Mínimo 1 entrada")
    @Max(value = 20, message = "Máximo 20 entradas")
    private Integer cantidad = 1;

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}