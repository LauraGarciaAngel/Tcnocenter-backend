package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;

/**
 * Variante completa para el panel de administración, incluidas las inactivas.
 */
public record VarianteAdminResponse(
        Long idVariante,
        String skuVariante,
        Integer almacenamiento,
        Integer ram,
        ColorResponse color,
        BigDecimal precio,
        BigDecimal precioAnterior,
        BigDecimal descuento,
        Integer stock,
        Boolean estado
) {}