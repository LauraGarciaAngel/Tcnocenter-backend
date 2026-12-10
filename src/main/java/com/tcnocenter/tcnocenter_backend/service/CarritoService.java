package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarCantidadRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.CarritoItemRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.CarritoFusionResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.CarritoResponse;

import java.util.UUID;

public interface CarritoService {
    CarritoResponse crearCarritoInvitado();
    CarritoResponse obtenerActual(Long usuarioId, UUID tokenInvitado);
    CarritoResponse agregarItem(Long usuarioId, UUID tokenInvitado, CarritoItemRequest request);
    CarritoResponse actualizarCantidad(Long usuarioId, UUID tokenInvitado, Long itemId,
                                       ActualizarCantidadRequest request);
    CarritoResponse eliminarItem(Long usuarioId, UUID tokenInvitado, Long itemId);
    void vaciar(Long usuarioId, UUID tokenInvitado);
    CarritoFusionResponse fusionar(Long usuarioId, UUID tokenInvitado);
}
