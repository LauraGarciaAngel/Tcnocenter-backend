package com.tcnocenter.tcnocenter_backend.mapper;

import com.tcnocenter.tcnocenter_backend.dto.response.*;
import com.tcnocenter.tcnocenter_backend.model.entity.Color;
import com.tcnocenter.tcnocenter_backend.model.entity.Producto;
import com.tcnocenter.tcnocenter_backend.model.entity.ProductoVariante;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoStock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class ProductoMapper {

    private final int umbralBajo;

    public ProductoMapper(@Value("${tcnocenter.stock.umbral-bajo:10}") int umbralBajo) {
        this.umbralBajo = umbralBajo;
    }

    public ProductoResumenResponse toResumen(Producto p) {
        return toResumen(p, null, null);
    }

    public ProductoResumenResponse toResumen(Producto p, BigDecimal rating, Long reviews) {
        List<ProductoVariante> activas = p.getVariantes().stream()
                .filter(v -> Boolean.TRUE.equals(v.getEstado()))
                .toList();

        BigDecimal precioDesde = activas.stream()
                .map(ProductoVariante::getPrecio)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);

        ProductoVariante ref = activas.stream()
                .filter(v -> precioDesde != null && precioDesde.compareTo(v.getPrecio()) == 0)
                .findFirst()
                .orElse(activas.isEmpty() ? null : activas.get(0));

        return new ProductoResumenResponse(
                p.getId(),
                p.getNombre(),
                p.getMarca() != null ? p.getMarca().getNombre() : null,
                p.getModelo(),
                p.getCategoria() != null ? p.getCategoria().getNombre() : null,
                p.getEtiqueta() != null ? p.getEtiqueta().getNombre() : null,
                p.getEtiqueta() != null ? p.getEtiqueta().getColor() : null,
                precioDesde,
                ref != null ? ref.getPrecioAnterior() : null,
                ref != null ? ref.getDescuento() : null,
                p.getPantalla(),
                p.getCamara(),
                p.getStockTotal(),
                EstadoStock.calcular(p.getStockTotal(), umbralBajo),
                p.getProductoUrl(),
                activas.stream().map(ProductoVariante::getAlmacenamiento).distinct().sorted().toList(),
                activas.stream().map(ProductoVariante::getRam).distinct().sorted().toList(),
                activas.stream()
                        .map(ProductoVariante::getColor)
                        .filter(Objects::nonNull)
                        .map(this::toColorResponse)
                        .distinct()
                        .toList(),
                rating,
                reviews
        );
    }

    public ProductoAdminResponse toAdminResponse(Producto p) {
        List<VarianteAdminResponse> variantes = p.getVariantes().stream()
                .sorted(Comparator
                        .comparing(ProductoVariante::getAlmacenamiento)
                        .thenComparing(ProductoVariante::getRam)
                        .thenComparing(v -> v.getColor() != null ? v.getColor().getNombre() : ""))
                .map(v -> new VarianteAdminResponse(
                        v.getId(),
                        v.getSkuVariante(),
                        v.getAlmacenamiento(),
                        v.getRam(),
                        v.getColor() != null ? toColorResponse(v.getColor()) : null,
                        v.getPrecio(),
                        v.getPrecioAnterior(),
                        v.getDescuento(),
                        v.getStock(),
                        v.getEstado()
                ))
                .toList();

        return new ProductoAdminResponse(
                p.getId(),
                p.getNombre(),
                p.getMarca() != null ? p.getMarca().getNombre() : null,
                p.getModelo(),
                p.getCategoria() != null ? p.getCategoria().getNombre() : null,
                p.getSku(),
                p.getEtiqueta() != null ? p.getEtiqueta().getNombre() : null,
                p.getEtiqueta() != null ? p.getEtiqueta().getColor() : null,
                p.getDescripcion(),
                p.getPantalla(),
                p.getCamara(),
                p.getOs(),
                p.getProductoUrl(),
                p.getEstado(),
                p.getStockTotal(),
                variantes
        );
    }
    public ProductoDetalleResponse toDetalle(Producto p) {
        List<ProductoVariante> activas = p.getVariantes().stream()
                .filter(v -> Boolean.TRUE.equals(v.getEstado()))
                .sorted(Comparator
                        .comparing(ProductoVariante::getAlmacenamiento)
                        .thenComparing(ProductoVariante::getRam)
                        .thenComparing(v -> v.getColor() != null ? v.getColor().getNombre() : ""))
                .toList();

        List<Integer> almacenamientos = activas.stream()
                .map(ProductoVariante::getAlmacenamiento).distinct().sorted().toList();
        List<Integer> rams = activas.stream()
                .map(ProductoVariante::getRam).distinct().sorted().toList();
        List<ColorResponse> colores = activas.stream()
                .map(ProductoVariante::getColor)
                .filter(Objects::nonNull)
                .map(this::toColorResponse)
                .distinct()
                .toList();

        List<VarianteResponse> variantes = activas.stream()
                .map(this::toVarianteResponse)
                .toList();

        return new ProductoDetalleResponse(
                p.getId(),
                p.getNombre(),
                p.getMarca() != null ? p.getMarca().getNombre() : null,
                p.getModelo(),
                p.getCategoria() != null ? p.getCategoria().getNombre() : null,
                p.getSku(),
                p.getEtiqueta() != null ? p.getEtiqueta().getNombre() : null,
                p.getEtiqueta() != null ? p.getEtiqueta().getColor() : null,
                p.getDescripcion(),
                p.getPantalla(),
                p.getCamara(),
                p.getOs(),
                p.getProductoUrl(),
                p.getStockTotal(),
                EstadoStock.calcular(p.getStockTotal(), umbralBajo),
                new OpcionesVarianteResponse(almacenamientos, rams, colores),
                variantes
        );
    }

    public VarianteResponse toVarianteResponse(ProductoVariante v) {
        return new VarianteResponse(
                v.getId(),
                v.getSkuVariante(),
                v.getAlmacenamiento(),
                v.getRam(),
                v.getColor() != null ? toColorResponse(v.getColor()) : null,
                v.getPrecio(),
                v.getPrecioAnterior(),
                v.getDescuento(),
                v.getStock(),
                v.getStock() != null && v.getStock() > 0,
                v.getImagenUrl()
        );
    }

    public ColorResponse toColorResponse(Color c) {
        return new ColorResponse(c.getId(), c.getNombre(), c.getCodigoHex());
    }
}
