package com.tcnocenter.tcnocenter_backend.config.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public final class UsuarioPrincipal implements UserDetails {
    private final Long id;
    private final String correo;
    private final String contrasenaHash;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean habilitado;

    public UsuarioPrincipal(Long id, String correo, String contrasenaHash,
                            Collection<? extends GrantedAuthority> authorities, boolean habilitado) {
        this.id = id;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.authorities = authorities;
        this.habilitado = habilitado;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getUsername() {
        return correo;
    }

    @Override
    public String getPassword() {
        return contrasenaHash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return habilitado;
    }
}
