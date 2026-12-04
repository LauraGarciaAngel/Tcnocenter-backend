package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record DashboardResponse(
        BigDecimal ventasHoy,
        long pedidosNuevos,
        long pedidosHoy,
        long clientesRegistrados,
        long productosEnStock,
        long variantesConStockBajo,
        OffsetDateTime actualizadoEn,
        List<PedidoResponse> pedidosRecientes
) {
}
