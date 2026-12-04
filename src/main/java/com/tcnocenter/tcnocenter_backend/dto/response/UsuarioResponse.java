package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;

public record UsuarioResponse(Long id, String nombreCompleto, String correoElectronico, String telefono, String rol) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombreCompleto(), usuario.getCorreoElectronico(),
                usuario.getTelefono(), usuario.getRol().getNombre());
    }
}
