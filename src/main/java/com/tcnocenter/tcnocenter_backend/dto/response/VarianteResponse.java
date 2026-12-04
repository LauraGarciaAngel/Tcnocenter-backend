package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;

public record VarianteResponse(
        Long idVariante,
        String skuVariante,
        Integer almacenamiento,
        Integer ram,
        ColorResponse color,
        BigDecimal precio,
        BigDecimal precioAnterior,
        BigDecimal descuento,
        Integer stock,
        boolean disponible,
        String imagenUrl
) {}
