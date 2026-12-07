package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;

public record CheckoutRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(min = 3, max = 255, message = "El nombre debe tener entre 3 y 255 caracteres")
        String nombreDestinatario,

        @NotBlank(message = "La cédula o documento es obligatorio")
        @Size(min = 5, max = 40, message = "Ingresa un número de documento válido")
        String cedula,

        @NotBlank(message = "El teléfono de contacto es obligatorio")
        @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres")
        @Pattern(
                regexp = "^[+0-9()\\s-]{7,25}$",
                message = "Ingresa un número de teléfono válido (7 a 25 caracteres)"
        )
        String telefonoContacto,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "Ingresa un correo electrónico válido")
        @Size(max = 255)
        String correoContacto,

        @NotBlank(message = "La dirección de entrega es obligatoria")
        @Size(min = 5, max = 255, message = "La dirección debe tener al menos 5 caracteres")
        String direccionEnvio,

        @NotBlank(message = "El municipio o ciudad es obligatorio")
        @Size(min = 2, max = 100)
        String ciudad,

        @NotBlank(message = "El departamento es obligatorio")
        @Size(min = 2, max = 100)
        String departamento,

        @NotBlank(message = "Selecciona un método de envío")
        @Size(max = 80)
        String transportadora,

        @NotNull(message = "Debes aceptar los Términos y Condiciones")
        @AssertTrue(message = "Debes aceptar los Términos y Condiciones para realizar el pedido")
        Boolean terminosAceptados
) {}
