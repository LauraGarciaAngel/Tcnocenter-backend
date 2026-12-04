package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotBlank @Size(max = 255) String nombreDestinatario,
        @Size(max = 25) String telefonoContacto,
        @NotBlank @Size(max = 255) String direccionEnvio,
        @NotBlank @Size(max = 100) String ciudad
) {
}
