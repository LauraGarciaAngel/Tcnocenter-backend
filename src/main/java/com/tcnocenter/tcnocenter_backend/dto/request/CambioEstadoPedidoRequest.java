package com.tcnocenter.tcnocenter_backend.dto.request;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoPedidoRequest(
        @NotNull EstadoPedido estado
) {
}
