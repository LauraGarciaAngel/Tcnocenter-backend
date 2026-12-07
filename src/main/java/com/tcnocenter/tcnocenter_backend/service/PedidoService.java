package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AdminPedidosResumenResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ExpiracionPedidosResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.MetodoEnvioResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PedidoService {
    List<MetodoEnvioResponse> listarMetodosEnvio();
    PedidoResponse checkout(Long usuarioId, CheckoutRequest request);
    PageResponse<PedidoResponse> listarPorUsuario(Long usuarioId, Pageable pageable);
    PedidoResponse obtenerPorUsuario(Long usuarioId, Long pedidoId);
    PageResponse<PedidoResponse> listarAdmin(String termino, EstadoPedido estado, Pageable pageable);
    PedidoResponse obtenerAdmin(Long pedidoId);
    AdminPedidosResumenResponse obtenerResumenAdmin();
    PedidoResponse cambiarEstado(Long pedidoId, EstadoPedido estado);
    ExpiracionPedidosResponse expirarPendientesVencidos();
    String exportarCsv();
}
