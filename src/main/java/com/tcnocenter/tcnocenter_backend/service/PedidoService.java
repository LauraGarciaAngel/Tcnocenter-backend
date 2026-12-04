package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import org.springframework.data.domain.Pageable;

public interface PedidoService {
    PedidoResponse checkout(Long usuarioId, CheckoutRequest request);
    PageResponse<PedidoResponse> listarPorUsuario(Long usuarioId, Pageable pageable);
    PedidoResponse obtenerPorUsuario(Long usuarioId, Long pedidoId);
    PageResponse<PedidoResponse> listarAdmin(EstadoPedido estado, Pageable pageable);
    PedidoResponse cambiarEstado(Long pedidoId, EstadoPedido estado);
    String exportarCsv();
}
