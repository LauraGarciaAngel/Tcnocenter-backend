package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;

public record ContactoRequest(
        @NotBlank @Size(max = 255) String nombre,
        @NotBlank @Email @Size(max = 255) String correo,
        @Size(max = 25) String telefono,
        @NotBlank @Pattern(regexp = "Asesoría de compra|Consulta sobre un pedido|Soporte y garantías|Otro motivo",
                message = "Selecciona un motivo válido") String motivo,
        @NotBlank @Size(max = 500, message = "El mensaje debe tener como máximo 500 caracteres") String mensaje
) {}
