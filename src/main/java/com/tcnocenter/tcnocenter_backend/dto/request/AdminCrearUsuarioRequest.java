package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;

public record AdminCrearUsuarioRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(min = 3, max = 255, message = "El nombre completo debe tener entre 3 y 255 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "Ingresa un correo electrónico válido")
        @Size(max = 255, message = "El correo electrónico no puede superar los 255 caracteres")
        String correoElectronico,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String contrasena,

        @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres")
        @Pattern(
                regexp = "^$|^[+0-9()\\s-]{7,25}$",
                message = "Ingresa un número de teléfono válido (7 a 25 caracteres)"
        )
        String telefono,

        @NotBlank(message = "El rol es obligatorio")
        String rol,

        Boolean estado
) {
    @AssertTrue(message = "La contraseña debe ocupar como máximo 72 bytes en UTF-8")
    public boolean isLongitudContrasenaValida() {
        return contrasena == null || contrasena.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
