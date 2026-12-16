package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoStock;

import java.math.BigDecimal;
import java.util.List;

public record ProductoResumenResponse(
        Long id,
        String nombre,
        String marca,
        String modelo,
        String categoria,
        String etiqueta,
        String etiquetaColor,
        BigDecimal precioDesde,
        BigDecimal precioAnterior,
        BigDecimal descuento,
        String pantalla,
        BigDecimal camaraPrincipal,
        Long stockTotal,
        EstadoStock estadoStock,
        String imagenPrincipal,
        List<Integer> almacenamientos,
        List<Integer> rams,
        List<ColorResponse> colores,
        BigDecimal rating,
        Long reviews
) {}
