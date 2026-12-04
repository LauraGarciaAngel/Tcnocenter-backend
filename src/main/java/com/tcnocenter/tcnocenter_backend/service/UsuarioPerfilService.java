package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarPerfilRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AuthResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.UsuarioResponse;

public interface UsuarioPerfilService {
    UsuarioResponse obtenerPerfil(String correoAutenticado);
    AuthResponse actualizarPerfil(String correoAutenticado, ActualizarPerfilRequest solicitud);
}
