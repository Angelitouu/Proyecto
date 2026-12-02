package com.museo.louvre.controller;

import com.museo.louvre.dto.CambioPassword;
import com.museo.louvre.dto.Cantidad;
import com.museo.louvre.exception.OperacionInvalida;
import com.museo.louvre.security.Identidad;
import com.museo.louvre.service.Catalogo;
import com.museo.louvre.service.Consultas;
import com.museo.louvre.service.Cuentas;
import com.museo.louvre.service.Entradas;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente")
public class ClienteController {
    private final Catalogo catalogo;
    private final Entradas entradas;
    private final Consultas consultas;
    private final Cuentas cuentas;

    public ClienteController(Catalogo catalogo, Entradas entradas, Consultas consultas, Cuentas cuentas) {
        this.catalogo = catalogo;
        this.entradas = entradas;
        this.consultas = consultas;
        this.cuentas = cuentas;
    }

    @GetMapping
    public String dashboard(@AuthenticationPrincipal Identidad id, Model model) {
        model.addAttribute("exposiciones", catalogo.publicas());
        model.addAttribute("compras", consultas.comprasPorCliente(id.getId()));
        return "cliente/dashboard";
    }

    @GetMapping("/comprar/{exposicionId}")
    public String formComprar(@PathVariable Long exposicionId, Model model) {
        model.addAttribute("exposicion", catalogo.obtener(exposicionId));
        if (!model.containsAttribute("cantidadForm")) {
            model.addAttribute("cantidadForm", new Cantidad());
        }
        return "cliente/comprar";
    }

    @PostMapping("/comprar/{exposicionId}")
    public String comprar(@PathVariable Long exposicionId,
                          @AuthenticationPrincipal Identidad id,
                          @Valid @ModelAttribute("cantidadForm") Cantidad cantidadForm,
                          BindingResult errores,
                          HttpServletRequest req,
                          Model model,
                          RedirectAttributes flash) {
        if (errores.hasErrors()) {
            model.addAttribute("exposicion", catalogo.obtener(exposicionId));
            return "cliente/comprar";
        }
        try {
            var compra = entradas.comprar(id.getId(), exposicionId, cantidadForm.getCantidad(), req);
            flash.addFlashAttribute("exito", "Compra registrada con referencia: " + compra.getReferencia());
            return "redirect:/cliente/historial";
        } catch (OperacionInvalida ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cliente/comprar/" + exposicionId;
        }
    }

    @GetMapping("/historial")
    public String historial(@AuthenticationPrincipal Identidad id, Model model) {
        model.addAttribute("compras", consultas.comprasPorCliente(id.getId()));
        return "cliente/historial";
    }

    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal Identidad id, Model model) {
        model.addAttribute("usuario", cuentas.buscar(id.getId()));
        return "cliente/perfil";
    }

    @GetMapping("/password")
    public String formPassword(Model model) {
        if (!model.containsAttribute("cambioPassword")) {
            model.addAttribute("cambioPassword", new CambioPassword());
        }
        return "cliente/cambiar-password";
    }

    @PostMapping("/password")
    public String cambiarPassword(@AuthenticationPrincipal Identidad id,
                                  @Valid @ModelAttribute("cambioPassword") CambioPassword form,
                                  BindingResult errores,
                                  HttpServletRequest req,
                                  RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "cliente/cambiar-password";
        }
        try {
            cuentas.cambiarPassword(id.getId(), form, req);
            flash.addFlashAttribute("exito", "Contraseña actualizada correctamente.");
            return "redirect:/cliente/perfil";
        } catch (OperacionInvalida ex) {
            errores.rejectValue("actual", "invalida", ex.getMessage());
            return "cliente/cambiar-password";
        }
    }
}