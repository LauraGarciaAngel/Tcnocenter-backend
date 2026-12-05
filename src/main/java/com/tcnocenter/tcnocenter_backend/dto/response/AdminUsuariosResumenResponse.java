package com.tcnocenter.tcnocenter_backend.dto.response;

public record AdminUsuariosResumenResponse(
        long totalUsuarios,
        long usuariosActivos,
        long usuariosInactivos,
        long totalClientes,
        long totalAdministradores
) {}
