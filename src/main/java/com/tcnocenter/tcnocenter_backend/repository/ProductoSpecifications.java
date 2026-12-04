package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoFiltroRequest;
import com.tcnocenter.tcnocenter_backend.model.entity.Producto;
import com.tcnocenter.tcnocenter_backend.model.entity.ProductoVariante;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Filtros dinámicos para GET /api/v1/productos.
 * Usa EXISTS sobre producto_variantes para no duplicar productos al filtrar por atributos de variante.
 */
public final class ProductoSpecifications {

    private ProductoSpecifications() {}

    public static Specification<Producto> conFiltrosPublicos(ProductoFiltroRequest f) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isTrue(root.get("estado")));

            if (f.q() != null && !f.q().isBlank()) {
                String patron = "%" + f.q().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nombre")), patron),
                        cb.like(cb.lower(root.get("modelo")), patron),
                        cb.like(cb.lower(root.get("sku")), patron),
                        cb.like(cb.lower(root.get("marca").get("nombre")), patron)
                ));
            }

            if (f.marcas() != null && !f.marcas().isEmpty()) {
                predicates.add(root.get("marca").get("nombre").in(f.marcas()));
            }

            if (f.categoria() != null && !f.categoria().isBlank()) {
                predicates.add(cb.equal(root.get("categoria").get("nombre"), f.categoria()));
            }

            if (f.etiquetas() != null && !f.etiquetas().isEmpty()) {
                predicates.add(root.get("etiqueta").get("nombre").in(f.etiquetas()));
            }

            boolean necesitaVariante =
                    (f.precioMin() != null) ||
                    (f.precioMax() != null) ||
                    (f.almacenamientos() != null && !f.almacenamientos().isEmpty()) ||
                    (f.rams() != null && !f.rams().isEmpty()) ||
                    (f.colores() != null && !f.colores().isEmpty()) ||
                    Boolean.TRUE.equals(f.soloOfertas());

            if (necesitaVariante) {
                Subquery<Long> sq = query.subquery(Long.class);
                Root<ProductoVariante> v = sq.from(ProductoVariante.class);
                List<Predicate> vp = new ArrayList<>();
                vp.add(cb.equal(v.get("producto"), root));
                vp.add(cb.isTrue(v.get("estado")));

                if (f.precioMin() != null) {
                    vp.add(cb.ge(v.get("precio"), f.precioMin()));
                }
                if (f.precioMax() != null) {
                    vp.add(cb.le(v.get("precio"), f.precioMax()));
                }
                if (f.almacenamientos() != null && !f.almacenamientos().isEmpty()) {
                    vp.add(v.get("almacenamiento").in(f.almacenamientos()));
                }
                if (f.rams() != null && !f.rams().isEmpty()) {
                    vp.add(v.get("ram").in(f.rams()));
                }
                if (f.colores() != null && !f.colores().isEmpty()) {
                    vp.add(v.get("color").get("nombre").in(f.colores()));
                }
                if (Boolean.TRUE.equals(f.soloOfertas())) {
                    vp.add(cb.greaterThan(v.get("descuento"), java.math.BigDecimal.ZERO));
                }

                sq.select(v.get("id")).where(vp.toArray(Predicate[]::new));
                predicates.add(cb.exists(sq));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
