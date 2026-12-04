package com.tcnocenter.tcnocenter_backend.config.security;

import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import java.util.Locale;
import java.util.List;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) {
        var usuario = usuarios.findByCorreoElectronicoIgnoreCase(correo.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return new UsuarioPrincipal(
                usuario.getId(),
                usuario.getCorreoElectronico(),
                usuario.getContrasenaHash(),
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getRol().getNombre().toUpperCase(Locale.ROOT))),
                Boolean.TRUE.equals(usuario.getEstado())
        );
    }
}
