package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.entity.Resena;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Locale;

public record ResenaResponse(Long id, Long idProducto, String autor, String comentario,
                             BigDecimal puntuacion, String estado, OffsetDateTime creadoEn) {
    public static ResenaResponse from(Resena resena) {
        return new ResenaResponse(resena.getId(), resena.getProducto().getId(),
                resena.getUsuario().getNombreCompleto(), resena.getComentario(), resena.getPuntuacion(),
                resena.getEstado().name().toLowerCase(Locale.ROOT), resena.getCreadoEn());
    }
}
