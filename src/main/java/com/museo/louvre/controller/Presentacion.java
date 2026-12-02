package com.museo.louvre.controller;

import com.museo.louvre.security.Identidad;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class Presentacion {
    @ModelAttribute("usuarioActual")
    public Identidad usuarioActual(@AuthenticationPrincipal Identidad identidad) {
        return identidad;
    }
}