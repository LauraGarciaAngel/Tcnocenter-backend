package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Payload de creación/actualización de producto (admin).
 */
public record ProductoRequest(
        @NotNull Long idMarca,
        Long idEtiqueta,
        @NotNull Long idCategoria,
        @NotBlank @Size(max = 255) String nombre,
        @NotBlank @Size(max = 160) String modelo,
        @Size(max = 100) String sku,
        String descripcion,
        BigDecimal camara,
        @Size(max = 80) String os,
        @Size(max = 100) String pantalla,
        String productoUrl,
        Boolean estado,
        @Valid List<VarianteRequest> variantes
) {}
