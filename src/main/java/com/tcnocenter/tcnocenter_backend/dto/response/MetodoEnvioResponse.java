package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;

public record MetodoEnvioResponse(
        String codigo,
        String nombre,
        String tiempoEstimado,
        BigDecimal costo
) {}
