package com.tcnocenter.tcnocenter_backend.dto.response;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String numeroPedido,
        EstadoPedido estado,
        BigDecimal subtotal,
        BigDecimal total,
        String nombreDestinatario,
        String telefonoContacto,
        String direccionEnvio,
        String ciudad,
        Long usuarioId,
        String correoUsuario,
        OffsetDateTime creadoEn,
        List<PedidoItemResponse> items
) {
}
