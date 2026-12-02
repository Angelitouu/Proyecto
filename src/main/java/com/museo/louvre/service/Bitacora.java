package com.museo.louvre.service;

import com.museo.louvre.entity.Evento;
import com.museo.louvre.repository.Eventos;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
public class Bitacora {
    private final Eventos eventos;

    public Bitacora(Eventos eventos) {
        this.eventos = eventos;
    }

    @Transactional
    public void registrar(String responsable, String accion, HttpServletRequest req,
                          String entidad, Long identificador, String descripcion) {
        Evento ev = new Evento();
        ev.setResponsable(responsable == null || responsable.isBlank() ? "invitado" : responsable);
        ev.setAccion(accion);
        ev.setFecha(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        ev.setIp(extraerIp(req));
        ev.setEntidad(entidad);
        ev.setIdentificador(identificador);
        ev.setDescripcion(descripcion.length() > 500 ? descripcion.substring(0, 500) : descripcion);
        eventos.save(ev);
    }

    private String extraerIp(HttpServletRequest req) {
        if (req == null) return "127.0.0.1";
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        String ip = req.getRemoteAddr();
        return ip != null ? ip : "127.0.0.1";
    }
}