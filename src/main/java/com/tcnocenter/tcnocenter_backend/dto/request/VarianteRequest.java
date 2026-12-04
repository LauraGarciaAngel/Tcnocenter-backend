package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Variante de producto (almacenamiento + RAM + color).
 */
public record VarianteRequest(
        Long id, // null en creación, presente en actualización
        @NotNull Long idColor,
        @NotNull @Min(1) Integer almacenamiento,
        @NotNull @Min(1) Integer ram,
        @Size(max = 100) String skuVariante,
        @NotNull BigDecimal precio,
        BigDecimal precioAnterior,
        String imagenUrl,
        @NotNull @Min(0) Integer stock,
        Boolean estado
) {}
