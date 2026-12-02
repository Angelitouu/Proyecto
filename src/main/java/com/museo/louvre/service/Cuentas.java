package com.museo.louvre.service;

import com.museo.louvre.dto.CambioPassword;
import com.museo.louvre.dto.FormUsuario;
import com.museo.louvre.dto.Registro;
import com.museo.louvre.entity.*;
import com.museo.louvre.exception.NoEncontrado;
import com.museo.louvre.exception.OperacionInvalida;
import com.museo.louvre.repository.Aprobaciones;
import com.museo.louvre.repository.Roles;
import com.museo.louvre.repository.Usuarios;
import com.museo.louvre.security.Identidad;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

@Service
public class Cuentas implements UserDetailsService {
    private final Usuarios usuarios;
    private final Roles roles;
    private final Aprobaciones aprobaciones;
    private final PasswordEncoder codificador;
    private final Bitacora bitacora;

    public Cuentas(Usuarios usuarios, Roles roles, Aprobaciones aprobaciones,
                   PasswordEncoder codificador, Bitacora bitacora) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.aprobaciones = aprobaciones;
        this.codificador = codificador;
        this.bitacora = bitacora;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = usuarios.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
        boolean habilitado = !u.isBloqueado();
        if (habilitado && u.getRol().getCodigo() == CodigoRol.CLIENTE) {
            habilitado = aprobaciones.findByUsuarioId(u.getId())
                    .map(a -> a.getEstado() == EstadoAprobacion.APROBADO)
                    .orElse(false);
        }
        return new Identidad(u, habilitado);
    }

    @Transactional
    public void inicializar(String nombre, String correo, String password, CodigoRol codigoRol) {
        if (correo == null || correo.isBlank() || password == null || password.length() < 8) return;
        String limpio = normalizar(correo);
        if (usuarios.existsByCorreo(limpio)) return;
        Rol rol = roles.findById(codigoRol).orElseGet(() -> roles.save(new Rol(codigoRol)));
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(limpio);
        u.setPasswordHash(codificador.encode(password));
        u.setRol(rol);
        u.setBloqueado(false);
        u.setCreado(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        usuarios.save(u);
    }

    @Transactional
    public void registrarCliente(Registro dto, HttpServletRequest req) {
        String correo = normalizar(dto.getCorreo());
        if (usuarios.existsByCorreo(correo)) {
            throw new OperacionInvalida("Ese correo ya se encuentra registrado.");
        }
        Rol rol = roles.findById(CodigoRol.CLIENTE).orElseThrow();
        Usuario u = new Usuario();
        u.setNombre(dto.getNombre().trim());
        u.setCorreo(correo);
        u.setPasswordHash(codificador.encode(dto.getPassword()));
        u.setRol(rol);
        u.setBloqueado(false);
        u.setCreado(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        u = usuarios.save(u);

        Aprobacion ap = new Aprobacion();
        ap.setUsuario(u);
        ap.setEstado(EstadoAprobacion.PENDIENTE);
        ap.setSolicitado(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        aprobaciones.save(ap);

        bitacora.registrar(correo, "REGISTRO_CLIENTE", req, "Usuario", u.getId(),
                "Solicitud de registro público enviada por " + correo);
    }

    @Transactional
    public void cambiarPassword(Long usuarioId, CambioPassword dto, HttpServletRequest req) {
        Usuario u = buscar(usuarioId);
        if (!codificador.matches(dto.getActual(), u.getPasswordHash())) {
            throw new OperacionInvalida("La contraseña actual es incorrecta.");
        }
        u.setPasswordHash(codificador.encode(dto.getNueva()));
        usuarios.save(u);
        bitacora.registrar(u.getCorreo(), "CAMBIO_PASSWORD", req, "Usuario", u.getId(),
                "El cliente actualizó su contraseña");
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarios.findAllByOrderByCreadoDesc();
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new NoEncontrado("Usuario no encontrado"));
    }

    @Transactional
    public void guardarDesdeAdmin(FormUsuario form, String adminCorreo, HttpServletRequest req) {
        String correo = normalizar(form.getCorreo());
        boolean nuevo = form.getId() == null;
        Usuario u;
        if (nuevo) {
            if (form.getPassword() == null || form.getPassword().length() < 8) {
                throw new OperacionInvalida("La contraseña debe tener mínimo 8 caracteres.");
            }
            if (usuarios.existsByCorreo(correo)) {
                throw new OperacionInvalida("Ya existe un usuario con ese correo.");
            }
            u = new Usuario();
            u.setCreado(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        } else {
            u = buscar(form.getId());
            if (!u.getCorreo().equals(correo) && usuarios.existsByCorreo(correo)) {
                throw new OperacionInvalida("Ya existe otro usuario con ese correo.");
            }
            if (u.getRol().getCodigo() == CodigoRol.ADMINISTRADOR
                    && (form.getRol() != CodigoRol.ADMINISTRADOR || form.isBloqueado())
                    && usuarios.countByRolCodigoAndBloqueadoFalse(CodigoRol.ADMINISTRADOR) <= 1) {
                throw new OperacionInvalida("Debe existir al menos un administrador activo.");
            }
            u.setRevisionSesion(u.getRevisionSesion() + 1);
        }

        Rol rol = roles.findById(form.getRol()).orElseThrow();
        u.setNombre(form.getNombre().trim());
        u.setCorreo(correo);
        u.setRol(rol);
        u.setBloqueado(form.isBloqueado());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            u.setPasswordHash(codificador.encode(form.getPassword()));
        }
        u = usuarios.save(u);

        if (form.getRol() == CodigoRol.CLIENTE && aprobaciones.findByUsuarioId(u.getId()).isEmpty()) {
            Aprobacion ap = new Aprobacion();
            ap.setUsuario(u);
            ap.setEstado(EstadoAprobacion.APROBADO);
            ap.setSolicitado(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
            ap.setDecidido(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
            ap.setResponsable(usuarios.findByCorreo(normalizar(adminCorreo)).orElse(u));
            aprobaciones.save(ap);
        }

        bitacora.registrar(adminCorreo, nuevo ? "CREAR_USUARIO" : "ACTUALIZAR_USUARIO", req, "Usuario", u.getId(),
                (nuevo ? "Creación" : "Edición") + " de usuario " + correo + " (" + form.getRol() + ", bloqueado=" + form.isBloqueado() + ")");
    }

    @Transactional
    public void alternarBloqueo(Long usuarioId, String adminCorreo, HttpServletRequest req) {
        Usuario u = buscar(usuarioId);
        if (!u.isBloqueado() && u.getRol().getCodigo() == CodigoRol.ADMINISTRADOR
                && usuarios.countByRolCodigoAndBloqueadoFalse(CodigoRol.ADMINISTRADOR) <= 1) {
            throw new OperacionInvalida("No puedes bloquear al único administrador activo.");
        }
        u.setBloqueado(!u.isBloqueado());
        u.setRevisionSesion(u.getRevisionSesion() + 1);
        usuarios.save(u);
        bitacora.registrar(adminCorreo, u.isBloqueado() ? "BLOQUEAR_USUARIO" : "DESBLOQUEAR_USUARIO",
                req, "Usuario", u.getId(), "Estado bloqueado=" + u.isBloqueado() + " para " + u.getCorreo());
    }

    @Transactional(readOnly = true)
    public List<Aprobacion> listarAprobaciones() {
        return aprobaciones.findAllByOrderBySolicitadoDesc();
    }

    @Transactional
    public void resolverAprobacion(Long aprobacionId, boolean aprobar, String adminCorreo, HttpServletRequest req) {
        Aprobacion ap = aprobaciones.findById(aprobacionId)
                .orElseThrow(() -> new NoEncontrado("Solicitud no encontrada"));
        Usuario admin = usuarios.findByCorreo(normalizar(adminCorreo)).orElseThrow();
        ap.setEstado(aprobar ? EstadoAprobacion.APROBADO : EstadoAprobacion.RECHAZADO);
        ap.setResponsable(admin);
        ap.setDecidido(OffsetDateTime.now(ZoneOffset.ofHours(-5)));
        aprobaciones.save(ap);

        Usuario cliente = ap.getUsuario();
        cliente.setRevisionSesion(cliente.getRevisionSesion() + 1);
        usuarios.save(cliente);

        bitacora.registrar(adminCorreo, aprobar ? "APROBAR_CLIENTE" : "RECHAZAR_CLIENTE",
                req, "Aprobacion", ap.getId(),
                (aprobar ? "Aprobación" : "Rechazo") + " de acceso para " + cliente.getCorreo());
    }

    private String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}