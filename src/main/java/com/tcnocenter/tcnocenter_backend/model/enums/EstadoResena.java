package com.tcnocenter.tcnocenter_backend.model.enums;

import jakarta.persistence.AttributeConverter;
import java.util.Locale;

public enum EstadoResena {
    PENDIENTE, PUBLICADA, RECHAZADA;

    public static class Conversor implements AttributeConverter<EstadoResena, String> {
        public String convertToDatabaseColumn(EstadoResena estado) {
            return estado == null ? null : estado.name().toLowerCase(Locale.ROOT);
        }

        public EstadoResena convertToEntityAttribute(String estado) {
            return estado == null ? null : valueOf(estado.toUpperCase(Locale.ROOT));
        }
    }
}

