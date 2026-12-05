package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record CambioEstadoUsuarioRequest(
        @NotNull(message = "El campo estado es obligatorio")
        Boolean estado
) {}
