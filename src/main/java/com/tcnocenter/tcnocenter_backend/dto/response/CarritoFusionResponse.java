package com.tcnocenter.tcnocenter_backend.dto.response;

public record CarritoFusionResponse(
        CarritoResponse carrito,
        boolean carritoInvitadoDescartado
) {
}
