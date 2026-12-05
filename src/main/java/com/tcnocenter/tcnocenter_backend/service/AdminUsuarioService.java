package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.AdminActualizarUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.AdminCrearUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AdminUsuariosResumenResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.UsuarioResponse;
import org.springframework.data.domain.Pageable;

public interface AdminUsuarioService {
    PageResponse<UsuarioResponse> listar(String termino, String rol, Boolean estado, Pageable pageable);
    AdminUsuariosResumenResponse obtenerResumen();
    UsuarioResponse obtenerPorId(Long id);
    UsuarioResponse crear(AdminCrearUsuarioRequest solicitud);
    UsuarioResponse actualizar(Long id, AdminActualizarUsuarioRequest solicitud, String correoAdminAutenticado);
    UsuarioResponse cambiarEstado(Long id, boolean estado, String correoAdminAutenticado);
}
