package com.tcnocenter.tcnocenter_backend.dto.response;

import java.math.BigDecimal;

public record AdminPedidosResumenResponse(
        long totalPedidos,
        long pendientesPago,
        long pagadosVerificados,
        long enProcesoEnviados,
        long canceladosExpirados,
        BigDecimal ingresosConfirmados
) {}
