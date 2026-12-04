package com.tcnocenter.tcnocenter_backend.dto.response;

/**
 * Respuesta genérica para maestros (marca, categoría, etiqueta).
 */
public record MaestroResponse(
        Long id,
        String nombre,
        Boolean estado,
        String extra // logoUrl, color hex de etiqueta, etc.
) {}
