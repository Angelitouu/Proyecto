package com.museo.louvre.controller;

import com.museo.louvre.dto.FormExposicion;
import com.museo.louvre.entity.Exposicion;
import com.museo.louvre.security.Identidad;
import com.museo.louvre.service.Catalogo;
import com.museo.louvre.service.Consultas;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/empleado")
public class EmpleadoController {
    private final Catalogo catalogo;
    private final Consultas consultas;

    public EmpleadoController(Catalogo catalogo, Consultas consultas) {
        this.catalogo = catalogo;
        this.consultas = consultas;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalExposiciones", catalogo.todas().size());
        model.addAttribute("totalCompras", consultas.comprasPorRango(null, null).size());
        return "empleado/dashboard";
    }

    @GetMapping("/exposiciones")
    public String listarExposiciones(Model model) {
        model.addAttribute("exposiciones", catalogo.todas());
        return "empleado/exposiciones";
    }

    @GetMapping("/exposiciones/nueva")
    public String nuevaExposicion(Model model) {
        if (!model.containsAttribute("formExposicion")) {
            model.addAttribute("formExposicion", new FormExposicion());
        }
        return "empleado/exposicion-form";
    }

    @GetMapping("/exposiciones/{id}/editar")
    public String editarExposicion(@PathVariable Long id, Model model) {
        Exposicion exp = catalogo.obtener(id);
        FormExposicion form = new FormExposicion();
        form.setId(exp.getId());
        form.setNombre(exp.getNombre());
        form.setDescripcion(exp.getDescripcion());
        form.setCategoria(exp.getCategoria());
        form.setFecha(exp.getFecha());
        form.setImagen(exp.getImagen());
        form.setPrecio(exp.getPrecio());
        form.setDisponible(exp.isDisponible());
        model.addAttribute("formExposicion", form);
        return "empleado/exposicion-form";
    }

    @PostMapping("/exposiciones/guardar")
    public String guardarExposicion(@Valid @ModelAttribute("formExposicion") FormExposicion form,
                                    BindingResult errores,
                                    @AuthenticationPrincipal Identidad id,
                                    HttpServletRequest req,
                                    RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "empleado/exposicion-form";
        }
        catalogo.guardar(form, id.getUsername(), req);
        flash.addFlashAttribute("exito", "Exposición guardada correctamente.");
        return "redirect:/empleado/exposiciones";
    }

    @PostMapping("/exposiciones/{id}/eliminar")
    public String eliminarExposicion(@PathVariable Long id,
                                     @AuthenticationPrincipal Identidad identidad,
                                     HttpServletRequest req,
                                     RedirectAttributes flash) {
        catalogo.eliminar(id, identidad.getUsername(), req);
        flash.addFlashAttribute("exito", "Exposición eliminada del catálogo.");
        return "redirect:/empleado/exposiciones";
    }

    @GetMapping("/compras")
    public String historialCompras(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                   Model model) {
        model.addAttribute("compras", consultas.comprasPorRango(desde, hasta));
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "empleado/compras";
    }
}