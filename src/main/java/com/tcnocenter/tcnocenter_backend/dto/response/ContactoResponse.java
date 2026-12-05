package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.entity.MensajeContacto;
import java.time.OffsetDateTime;

public record ContactoResponse(Long id, String nombre, String correo, String telefono, String motivo,
                               String mensaje, boolean leido, OffsetDateTime creadoEn) {
    public static ContactoResponse from(MensajeContacto mensaje) {
        return new ContactoResponse(mensaje.getId(), mensaje.getNombre(), mensaje.getCorreo(),
                mensaje.getTelefono(), mensaje.getMotivo(), mensaje.getMensaje(),
                mensaje.isLeido(), mensaje.getCreadoEn());
    }
}

