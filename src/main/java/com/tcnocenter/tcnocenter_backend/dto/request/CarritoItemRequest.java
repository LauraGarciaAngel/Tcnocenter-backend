package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CarritoItemRequest(
        @NotNull @Min(1) Long productoVarianteId,
        @NotNull @Min(1) Integer cantidad
) {
}
