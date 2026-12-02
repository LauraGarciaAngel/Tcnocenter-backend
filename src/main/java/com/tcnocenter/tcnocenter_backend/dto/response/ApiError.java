package com.tcnocenter.tcnocenter_backend.dto.response;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Formato uniforme para todas las respuestas de error de la API.
 */
public record ApiError(
        OffsetDateTime timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        List<FieldDetail> details
) {
    public record FieldDetail(String field, String message) {}
}
