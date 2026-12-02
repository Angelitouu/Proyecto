package com.museo.louvre.security;

import com.museo.louvre.entity.CodigoRol;
import com.museo.louvre.entity.EstadoAprobacion;
import com.museo.louvre.entity.Usuario;
import com.museo.louvre.repository.Aprobaciones;
import com.museo.louvre.repository.Usuarios;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Optional;

public class CuentaVigente extends OncePerRequestFilter {
    private final Usuarios usuarios;
    private final Aprobaciones aprobaciones;

    public CuentaVigente(Usuarios usuarios, Aprobaciones aprobaciones) {
        this.usuarios = usuarios;
        this.aprobaciones = aprobaciones;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Identidad id) {
            Optional<Usuario> actual = usuarios.findById(id.getId());
            boolean activa = actual.isPresent()
                    && !actual.get().isBloqueado()
                    && actual.get().getRevisionSesion() == id.getRevisionSesion()
                    && actual.get().getRol().getCodigo() == id.getRol();
            if (activa && id.getRol() == CodigoRol.CLIENTE) {
                activa = aprobaciones.findByUsuarioId(id.getId())
                        .map(a -> a.getEstado() == EstadoAprobacion.APROBADO)
                        .orElse(false);
            }
            if (!activa) {
                var sesion = req.getSession(false);
                if (sesion != null) sesion.invalidate();
                SecurityContextHolder.clearContext();
                res.sendRedirect(req.getContextPath() + "/login?bloqueado");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}