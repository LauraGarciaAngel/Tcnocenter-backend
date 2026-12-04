package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.*;
import com.tcnocenter.tcnocenter_backend.dto.response.*;

public interface AuthService {
    UsuarioResponse registrar(RegistroRequest solicitud);
    AuthResponse login(LoginRequest solicitud);
    UsuarioResponse me(String correo);
}

