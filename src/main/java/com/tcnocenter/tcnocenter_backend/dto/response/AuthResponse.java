package com.tcnocenter.tcnocenter_backend.dto.response;

public record AuthResponse(String token, String tipo, UsuarioResponse usuario) {}

