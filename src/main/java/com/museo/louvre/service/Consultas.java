package com.museo.louvre.service;

import com.museo.louvre.dto.ResumenCompra;
import com.museo.louvre.entity.Compra;
import com.museo.louvre.entity.DetalleCompra;
import com.museo.louvre.entity.Evento;
import com.museo.louvre.repository.Compras;
import com.museo.louvre.repository.Detalles;
import com.museo.louvre.repository.Eventos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class Consultas {
    private final Compras compras;
    private final Detalles detalles;
    private final Eventos eventos;

    public Consultas(Compras compras, Detalles detalles, Eventos eventos) {
        this.compras = compras;
        this.detalles = detalles;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<ResumenCompra> comprasPorCliente(Long usuarioId) {
        return armarResumen(compras.findByUsuarioIdOrderByFechaDesc(usuarioId));
    }

    @Transactional(readOnly = true)
    public List<ResumenCompra> comprasPorRango(LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return armarResumen(compras.findAllByOrderByFechaDesc());
        }
        OffsetDateTime ini = (desde != null ? desde : LocalDate.of(2020, 1, 1)).atStartOfDay().atOffset(ZoneOffset.ofHours(-5));
        OffsetDateTime fin = (hasta != null ? hasta : LocalDate.of(2100, 1, 1)).plusDays(1).atStartOfDay().atOffset(ZoneOffset.ofHours(-5));
        return armarResumen(compras.findByFechaBetweenOrderByFechaDesc(ini, fin));
    }

    @Transactional(readOnly = true)
    public List<Evento> ultimosEventos() {
        return eventos.findTop200ByOrderByFechaDesc();
    }

    private List<ResumenCompra> armarResumen(List<Compra> lista) {
        if (lista.isEmpty()) return Collections.emptyList();
        List<Long> ids = lista.stream().map(Compra::getId).toList();
        Map<Long, List<DetalleCompra>> mapa = detalles.findByCompraIdIn(ids).stream()
                .collect(Collectors.groupingBy(d -> d.getCompra().getId()));
        return lista.stream()
                .map(c -> new ResumenCompra(c, mapa.getOrDefault(c.getId(), Collections.emptyList())))
                .toList();
    }
}