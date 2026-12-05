package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;

public record RegistroRequest(
        @NotBlank @Size(max = 255) String nombreCompleto,
        @NotBlank @Email @Size(max = 255) String correoElectronico,
        @NotBlank @Size(min = 8, max = 72) String contrasena,
        @Size(max = 25) String telefono
) {
    @AssertTrue(message = "La contraseña debe ocupar como máximo 72 bytes en UTF-8")
    public boolean isLongitudContrasenaValida() {
        return contrasena == null || contrasena.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }
}

