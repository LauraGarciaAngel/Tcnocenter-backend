package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.config.security.JwtService;
import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarPerfilRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AuthResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.UsuarioResponse;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import com.tcnocenter.tcnocenter_backend.service.UsuarioPerfilService;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestión del perfil personal del usuario autenticado sobre la tabla {@code usuarios}.
 */
@Service
public class UsuarioPerfilServiceImpl implements UsuarioPerfilService {

    private final UsuarioRepository usuarios;
    private final JwtService jwt;

    public UsuarioPerfilServiceImpl(UsuarioRepository usuarios, JwtService jwt) {
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(String correoAutenticado) {
        var usuario = usuarios.findByCorreoElectronicoIgnoreCase(correoAutenticado)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el perfil del usuario autenticado"));
        return UsuarioResponse.from(usuario);
    }

    @Override
    @Transactional
    public AuthResponse actualizarPerfil(String correoAutenticado, ActualizarPerfilRequest solicitud) {
        var usuario = usuarios.findByCorreoElectronicoIgnoreCase(correoAutenticado)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el perfil del usuario autenticado"));

        String nombreLimpio = solicitud.nombreCompleto().trim();
        if (nombreLimpio.length() < 3) {
            throw new ReglaNegocioException("NOMBRE_INVALIDO",
                    "El nombre completo debe tener al menos 3 caracteres");
        }

        String correoNormalizado = solicitud.correoElectronico().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByCorreoElectronicoIgnoreCaseAndIdNot(correoNormalizado, usuario.getId())) {
            throw new ReglaNegocioException("CORREO_YA_REGISTRADO",
                    "Ya existe otra cuenta registrada con ese correo electrónico");
        }

        String telefonoNormalizado = (solicitud.telefono() == null || solicitud.telefono().trim().isEmpty())
                ? null
                : solicitud.telefono().trim();

        usuario.setNombreCompleto(nombreLimpio);
        usuario.setCorreoElectronico(correoNormalizado);
        usuario.setTelefono(telefonoNormalizado);

        var guardado = usuarios.saveAndFlush(usuario);
        // Rotar el JWT asegura que la sesión siga válida si cambia el correo electrónico (subject del token).
        String nuevoToken = jwt.emitir(guardado.getCorreoElectronico());
        return new AuthResponse(nuevoToken, "Bearer", UsuarioResponse.from(guardado));
    }
}
