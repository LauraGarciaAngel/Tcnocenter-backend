package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ResenaRequest(
        String comentario,
        @NotNull @DecimalMin("1") @DecimalMax("5") @Digits(integer = 1, fraction = 1)
        BigDecimal puntuacion
) {
    public record CambioEstado(
            @NotBlank @Pattern(regexp = "pendiente|publicada|rechazada", flags = Pattern.Flag.CASE_INSENSITIVE)
            String estado
    ) {}
}

