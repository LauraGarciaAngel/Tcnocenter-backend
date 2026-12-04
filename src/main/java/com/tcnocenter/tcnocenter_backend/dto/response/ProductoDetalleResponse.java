package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoStock;

import java.math.BigDecimal;
import java.util.List;

public record ProductoDetalleResponse(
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
        Long stockTotal,
        EstadoStock estadoStock,
        OpcionesVarianteResponse opcionesDisponibles,
        List<VarianteResponse> variantes
) {}
