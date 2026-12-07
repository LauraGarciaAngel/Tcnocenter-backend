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
        BigDecimal costoEnvio,
        BigDecimal total,
        String nombreDestinatario,
        String cedula,
        String telefonoContacto,
        String correoContacto,
        String direccionEnvio,
        String ciudad,
        String departamento,
        String transportadora,
        String metodoPago,
        Long usuarioId,
        String correoUsuario,
        OffsetDateTime creadoEn,
        OffsetDateTime expiraEn,
        List<PedidoItemResponse> items
) {}
