package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Producto con todas sus variantes para las vistas administrativas.
 */
public record ProductoAdminResponse(
        Long id,
        String nombre,
        String marca,
        String modelo,
        String categoria,
        String sku,
        String etiqueta,
        String etiquetaColor,
        String descripcion,
        String pantalla,
        BigDecimal camaraPrincipal,
        String os,
        String imagenPrincipal,
        Boolean estado,
        Long stockTotal,
        List<VarianteAdminResponse> variantes
) {}