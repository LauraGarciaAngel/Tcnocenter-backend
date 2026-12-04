package com.tcnocenter.tcnocenter_backend.dto.request;

import jakarta.validation.constraints.*;

/**
 * Datos permitidos para actualizar el perfil del usuario autenticado.
 * Excluye explícitamente rol, estado y contraseña para evitar manipulación no autorizada.
 */
public record ActualizarPerfilRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(min = 3, max = 255, message = "El nombre completo debe tener entre 3 y 255 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "Ingresa un correo electrónico válido")
        @Size(max = 255, message = "El correo electrónico no puede superar los 255 caracteres")
        String correoElectronico,

        @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres")
        @Pattern(
                regexp = "^$|^[+0-9()\\s-]{7,25}$",
                message = "Ingresa un número de teléfono válido (7 a 25 caracteres)"
        )
        String telefono
) {}
