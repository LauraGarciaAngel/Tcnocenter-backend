package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.config.security.JwtService;
import com.tcnocenter.tcnocenter_backend.dto.request.*;
import com.tcnocenter.tcnocenter_backend.dto.response.*;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.repository.*;
import com.tcnocenter.tcnocenter_backend.service.AuthService;
import java.nio.charset.StandardCharsets;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;
    private final AuthenticationManager autenticador;
    private final JwtService jwt;

    public AuthServiceImpl(UsuarioRepository usuarios, RolRepository roles, PasswordEncoder encoder,
                           AuthenticationManager autenticador, JwtService jwt) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
        this.autenticador = autenticador;
        this.jwt = jwt;
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistroRequest solicitud) {
        var rol = roles.findByNombreIgnoreCase("cliente")
                .orElseThrow(() -> new IllegalStateException("Falta el rol cliente"));
        var usuario = new Usuario();
        usuario.setRol(rol);
        usuario.setNombreCompleto(solicitud.nombreCompleto());
        usuario.setCorreoElectronico(solicitud.correoElectronico());
        usuario.setTelefono(solicitud.telefono());
        usuario.setContrasenaHash(encoder.encode(solicitud.contrasena()));
        return UsuarioResponse.from(usuarios.saveAndFlush(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest solicitud) {
        if (solicitud.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        var sesion = autenticador.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                solicitud.correoElectronico(), solicitud.contrasena()));
        return new AuthResponse(jwt.emitir(sesion.getName()), "Bearer", me(sesion.getName()));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse me(String correo) {
        return usuarios.findByCorreoElectronicoIgnoreCase(correo)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new BadCredentialsException("Usuario inválido"));
    }
}

