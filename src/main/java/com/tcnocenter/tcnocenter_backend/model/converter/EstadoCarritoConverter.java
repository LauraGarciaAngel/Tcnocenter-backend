package com.tcnocenter.tcnocenter_backend.model.converter;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter
public class EstadoCarritoConverter implements AttributeConverter<EstadoCarrito, String> {
    @Override
    public String convertToDatabaseColumn(EstadoCarrito estado) {
        return estado == null ? null : estado.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public EstadoCarrito convertToEntityAttribute(String estado) {
        return estado == null ? null : EstadoCarrito.valueOf(estado.toUpperCase(Locale.ROOT));
    }
}
