package com.museo.louvre.security;

import com.museo.louvre.entity.CodigoRol;
import com.museo.louvre.entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public class Identidad implements UserDetails {
    private final Long id;
    private final String nombre;
    private final String correo;
    private final String passwordHash;
    private final CodigoRol rol;
    private final boolean habilitado;
    private final long revisionSesion;

    public Identidad(Usuario usuario, boolean habilitado) {
        this.id = usuario.getId();
        this.nombre = usuario.getNombre();
        this.correo = usuario.getCorreo();
        this.passwordHash = usuario.getPasswordHash();
        this.rol = usuario.getRol().getCodigo();
        this.habilitado = habilitado;
        this.revisionSesion = usuario.getRevisionSesion();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public CodigoRol getRol() { return rol; }
    public long getRevisionSesion() { return revisionSesion; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return correo; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return habilitado; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return habilitado; }
}