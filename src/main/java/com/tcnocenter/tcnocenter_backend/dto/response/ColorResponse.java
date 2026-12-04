package com.tcnocenter.tcnocenter_backend.dto.response;

public record ColorResponse(
        Long idColor,
        String nombre,
        String codigoHex
) {}
