package com.museo.louvre.controller;

import com.museo.louvre.dto.FormUsuario;
import com.museo.louvre.entity.CodigoRol;
import com.museo.louvre.entity.Usuario;
import com.museo.louvre.exception.OperacionInvalida;
import com.museo.louvre.security.Identidad;
import com.museo.louvre.service.Consultas;
import com.museo.louvre.service.Cuentas;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final Cuentas cuentas;
    private final Consultas consultas;

    public AdminController(Cuentas cuentas, Consultas consultas) {
        this.cuentas = cuentas;
        this.consultas = consultas;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("usuarios", cuentas.listarTodos());
        model.addAttribute("aprobaciones", cuentas.listarAprobaciones());
        model.addAttribute("eventos", consultas.ultimosEventos());
        return "admin/dashboard";
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", cuentas.listarTodos());
        return "admin/usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevoUsuario(Model model) {
        if (!model.containsAttribute("formUsuario")) {
            model.addAttribute("formUsuario", new FormUsuario());
        }
        model.addAttribute("roles", CodigoRol.values());
        return "admin/usuario-form";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String editarUsuario(@PathVariable Long id, Model model) {
        Usuario u = cuentas.buscar(id);
        FormUsuario form = new FormUsuario();
        form.setId(u.getId());
        form.setNombre(u.getNombre());
        form.setCorreo(u.getCorreo());
        form.setRol(u.getRol().getCodigo());
        form.setBloqueado(u.isBloqueado());
        model.addAttribute("formUsuario", form);
        model.addAttribute("roles", CodigoRol.values());
        return "admin/usuario-form";
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("formUsuario") FormUsuario form,
                                 BindingResult errores,
                                 @AuthenticationPrincipal Identidad admin,
                                 HttpServletRequest req,
                                 Model model,
                                 RedirectAttributes flash) {
        if (errores.hasErrors()) {
            model.addAttribute("roles", CodigoRol.values());
            return "admin/usuario-form";
        }
        try {
            cuentas.guardarDesdeAdmin(form, admin.getUsername(), req);
            flash.addFlashAttribute("exito", "Usuario guardado correctamente.");
            return "redirect:/admin/usuarios";
        } catch (OperacionInvalida ex) {
            model.addAttribute("roles", CodigoRol.values());
            model.addAttribute("error", ex.getMessage());
            return "admin/usuario-form";
        }
    }

    @PostMapping("/usuarios/{id}/bloquear")
    public String alternarBloqueo(@PathVariable Long id,
                                  @AuthenticationPrincipal Identidad admin,
                                  HttpServletRequest req,
                                  RedirectAttributes flash) {
        try {
            cuentas.alternarBloqueo(id, admin.getUsername(), req);
            flash.addFlashAttribute("exito", "Estado de bloqueo actualizado.");
        } catch (OperacionInvalida ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/aprobaciones")
    public String listarAprobaciones(Model model) {
        model.addAttribute("aprobaciones", cuentas.listarAprobaciones());
        return "admin/aprobaciones";
    }

    @PostMapping("/aprobaciones/{id}/aprobar")
    public String aprobar(@PathVariable Long id,
                          @AuthenticationPrincipal Identidad admin,
                          HttpServletRequest req,
                          RedirectAttributes flash) {
        cuentas.resolverAprobacion(id, true, admin.getUsername(), req);
        flash.addFlashAttribute("exito", "Solicitud aprobada.");
        return "redirect:/admin/aprobaciones";
    }

    @PostMapping("/aprobaciones/{id}/rechazar")
    public String rechazar(@PathVariable Long id,
                           @AuthenticationPrincipal Identidad admin,
                           HttpServletRequest req,
                           RedirectAttributes flash) {
        cuentas.resolverAprobacion(id, false, admin.getUsername(), req);
        flash.addFlashAttribute("exito", "Solicitud rechazada.");
        return "redirect:/admin/aprobaciones";
    }

    @GetMapping("/bitacora")
    public String bitacora(Model model) {
        model.addAttribute("eventos", consultas.ultimosEventos());
        return "admin/bitacora";
    }
}