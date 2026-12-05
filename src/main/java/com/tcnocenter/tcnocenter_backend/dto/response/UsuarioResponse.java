package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import java.time.OffsetDateTime;

public record UsuarioResponse(
        Long id,
        String nombreCompleto,
        String correoElectronico,
        String telefono,
        String rol,
        Boolean estado,
        OffsetDateTime creadoEn
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getCorreoElectronico(),
                usuario.getTelefono(),
                usuario.getRol().getNombre(),
                usuario.getEstado(),
                usuario.getCreadoEn()
        );
    }
}
