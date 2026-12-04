package com.tcnocenter.tcnocenter_backend.dto.request;

import java.math.BigDecimal;
import java.util.List;

/**
 * Filtros de catálogo público para GET /api/v1/productos.
 * Los arrays se reciben como query params repetidos (marca=Xiaomi&marca=Samsung).
 */
public record ProductoFiltroRequest(
        String q,
        List<String> marcas,
        String categoria,
        BigDecimal precioMin,
        BigDecimal precioMax,
        List<Integer> almacenamientos,
        List<Integer> rams,
        List<String> colores,
        List<String> etiquetas,
        Boolean soloOfertas
) {}
