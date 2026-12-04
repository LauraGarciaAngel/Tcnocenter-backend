package com.tcnocenter.tcnocenter_backend.model.converter;

import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter
public class EstadoPedidoConverter implements AttributeConverter<EstadoPedido, String> {
    @Override
    public String convertToDatabaseColumn(EstadoPedido estado) {
        return estado == null ? null : estado.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public EstadoPedido convertToEntityAttribute(String estado) {
        return estado == null ? null : EstadoPedido.valueOf(estado.toUpperCase(Locale.ROOT));
    }
}
