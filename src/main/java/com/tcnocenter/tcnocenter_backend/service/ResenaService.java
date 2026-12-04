package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.ResenaRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ResenaResponse;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoResena;
import org.springframework.data.domain.Pageable;

public interface ResenaService {
    PageResponse<ResenaResponse> listarPublicadas(Long idProducto, Pageable pagina);
    ResenaResponse crear(Long idProducto, String correo, ResenaRequest solicitud);
    ResenaResponse cambiarEstado(Long id, EstadoResena estado);
}

