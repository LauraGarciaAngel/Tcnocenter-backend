package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CarritoResponse(
        Long id,
        EstadoCarrito estado,
        UUID tokenInvitado,
        List<CarritoItemResponse> items,
        BigDecimal subtotal,
        BigDecimal total
) {
}
