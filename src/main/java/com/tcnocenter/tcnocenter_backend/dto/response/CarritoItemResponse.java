package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;

public record CarritoItemResponse(
        Long id,
        Long productoVarianteId,
        String nombreProducto,
        String skuVariante,
        String color,
        Integer almacenamiento,
        Integer ram,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal,
        Integer stockDisponible
) {
}
