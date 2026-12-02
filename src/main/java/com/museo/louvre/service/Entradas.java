package com.museo.louvre.service;

import com.museo.louvre.entity.Compra;
import com.museo.louvre.entity.DetalleCompra;
import com.museo.louvre.entity.Exposicion;
import com.museo.louvre.entity.Usuario;
import com.museo.louvre.exception.OperacionInvalida;
import com.museo.louvre.repository.Compras;
import com.museo.louvre.repository.Detalles;
import com.museo.louvre.repository.Usuarios;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class Entradas {
    private final Catalogo catalogo;
    private final Usuarios usuarios;
    private final Compras compras;
    private final Detalles detalles;
    private final Bitacora bitacora;

    public Entradas(Catalogo catalogo, Usuarios usuarios, Compras compras, Detalles detalles, Bitacora bitacora) {
        this.catalogo = catalogo;
        this.usuarios = usuarios;
        this.compras = compras;
        this.detalles = detalles;
        this.bitacora = bitacora;
    }

    @Transactional
    public Compra comprar(Long usuarioId, Long exposicionId, int cantidad, HttpServletRequest req) {
        if (cantidad < 1 || cantidad > 20) {
            throw new OperacionInvalida("La cantidad debe estar entre 1 y 20 entradas.");
        }
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new OperacionInvalida("Usuario no válido."));
        Exposicion exp = catalogo.obtener(exposicionId);
        if (!exp.isDisponible()) {
            throw new OperacionInvalida("La exposición seleccionada no está disponible.");
        }

        BigDecimal total = exp.getPrecio().multiply(BigDecimal.valueOf(cantidad));
        Compra compra = new Compra();
        compra.setUsuario(usuario);
        compra.setReferencia(UUID.randomUUID());
        compra.setFecha(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        compra.setTotal(total);
        compra = compras.save(compra);

        DetalleCompra det = new DetalleCompra();
        det.setCompra(compra);
        det.setExposicion(exp);
        det.setTitulo(exp.getNombre());
        det.setCantidad(cantidad);
        det.setPrecioUnitario(exp.getPrecio());
        detalles.save(det);

        bitacora.registrar(usuario.getCorreo(), "COMPRA_ENTRADAS", req, "Compra", compra.getId(),
                "Compra de " + cantidad + " entrada(s) para " + exp.getNombre() + " por $" + total);
        return compra;
    }
}