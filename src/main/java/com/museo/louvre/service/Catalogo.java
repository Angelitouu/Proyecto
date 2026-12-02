package com.museo.louvre.service;

import com.museo.louvre.dto.FormExposicion;
import com.museo.louvre.entity.Exposicion;
import com.museo.louvre.exception.NoEncontrado;
import com.museo.louvre.repository.Exposiciones;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class Catalogo {
    private final Exposiciones exposiciones;
    private final Bitacora bitacora;

    public Catalogo(Exposiciones exposiciones, Bitacora bitacora) {
        this.exposiciones = exposiciones;
        this.bitacora = bitacora;
    }

    @Transactional(readOnly = true)
    public List<Exposicion> publicas() {
        return exposiciones.findByEliminadaFalseAndDisponibleTrueOrderByFechaAsc();
    }

    @Transactional(readOnly = true)
    public List<Exposicion> todas() {
        return exposiciones.findByEliminadaFalseOrderByFechaAsc();
    }

    @Transactional(readOnly = true)
    public Exposicion obtener(Long id) {
        return exposiciones.findByIdAndEliminadaFalse(id)
                .orElseThrow(() -> new NoEncontrado("Exposición no encontrada"));
    }

    @Transactional
    public Exposicion guardar(FormExposicion form, String responsable, HttpServletRequest req) {
        boolean nueva = form.getId() == null;
        Exposicion exp = nueva ? new Exposicion() : obtener(form.getId());
        exp.setNombre(form.getNombre().trim());
        exp.setDescripcion(form.getDescripcion().trim());
        exp.setCategoria(form.getCategoria().trim());
        exp.setFecha(form.getFecha());
        exp.setImagen(form.getImagen());
        exp.setPrecio(form.getPrecio());
        exp.setDisponible(form.isDisponible());
        exp = exposiciones.save(exp);

        bitacora.registrar(responsable, nueva ? "CREAR_EXPOSICION" : "EDITAR_EXPOSICION",
                req, "Exposicion", exp.getId(),
                (nueva ? "Creación" : "Actualización") + " de exposición: " + exp.getNombre());
        return exp;
    }

    @Transactional
    public void eliminar(Long id, String responsable, HttpServletRequest req) {
        Exposicion exp = obtener(id);
        exp.setEliminada(true);
        exp.setDisponible(false);
        exposiciones.save(exp);
        bitacora.registrar(responsable, "ELIMINAR_EXPOSICION", req, "Exposicion", exp.getId(),
                "Eliminación lógica de exposición: " + exp.getNombre());
    }
}