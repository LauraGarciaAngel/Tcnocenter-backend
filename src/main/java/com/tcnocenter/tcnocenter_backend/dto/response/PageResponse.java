package com.tcnocenter.tcnocenter_backend.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Envoltorio estándar para respuestas paginadas de la API.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> from(Page<T> pagina) {
        return new PageResponse<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages()
        );
    }
}
