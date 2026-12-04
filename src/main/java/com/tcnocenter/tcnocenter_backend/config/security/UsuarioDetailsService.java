package com.tcnocenter.tcnocenter_backend.config.security;

import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.*;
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
        return User.withUsername(usuario.getCorreoElectronico())
                .password(usuario.getContrasenaHash())
                .authorities("ROLE_" + usuario.getRol().getNombre().toUpperCase(Locale.ROOT))
                .disabled(!Boolean.TRUE.equals(usuario.getEstado()))
                .build();
    }
}
