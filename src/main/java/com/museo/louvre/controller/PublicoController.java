package com.museo.louvre.controller;

import com.museo.louvre.dto.Registro;
import com.museo.louvre.exception.OperacionInvalida;
import com.museo.louvre.service.Catalogo;
import com.museo.louvre.service.Cuentas;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicoController {
    private final Catalogo catalogo;
    private final Cuentas cuentas;

    public PublicoController(Catalogo catalogo, Cuentas cuentas) {
        this.catalogo = catalogo;
        this.cuentas = cuentas;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("exposiciones", catalogo.publicas());
        return "index";
    }

    @GetMapping("/museo")
    public String museo() {
        return "museo";
    }

    @GetMapping("/exposiciones")
    public String exposiciones(Model model) {
        model.addAttribute("exposiciones", catalogo.publicas());
        return "exposiciones";
    }

    @GetMapping("/exposiciones/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("exposicion", catalogo.obtener(id));
        return "detalle-exposicion";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String formRegistro(Model model) {
        if (!model.containsAttribute("registro")) {
            model.addAttribute("registro", new Registro());
        }
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registro") Registro registro,
                            BindingResult errores,
                            HttpServletRequest req,
                            RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "registro";
        }
        try {
            cuentas.registrarCliente(registro, req);
            flash.addFlashAttribute("exito",
                    "Solicitud enviada. Un administrador revisará y aprobará tu cuenta antes de iniciar sesión.");
            return "redirect:/login";
        } catch (OperacionInvalida ex) {
            errores.rejectValue("correo", "duplicado", ex.getMessage());
            return "registro";
        }
    }
}