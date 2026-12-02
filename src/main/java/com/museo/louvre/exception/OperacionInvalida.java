package com.museo.louvre.exception;

public class OperacionInvalida extends RuntimeException {
    public OperacionInvalida(String mensaje) {
        super(mensaje);
    }
}