package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @NotBlank @Email @Size(max = 255) String correoElectronico,
        @NotBlank @Size(max = 72) String contrasena
) {}

