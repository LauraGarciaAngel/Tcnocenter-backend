package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Pedido;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificaciones JPA para filtrar pedidos en el panel administrativo.
 */
public final class PedidoSpecifications {

    private PedidoSpecifications() {}

    public static Specification<Pedido> conFiltros(String termino, EstadoPedido estado) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (termino != null && !termino.trim().isEmpty()) {
                String limpio = termino.trim();
                if (limpio.startsWith("#")) {
                    limpio = limpio.substring(1).trim();
                }
                String patron = "%" + limpio.toLowerCase(Locale.ROOT) + "%";
                var usuarioJoin = root.join("usuario");
                predicados.add(cb.or(
                        cb.like(cb.lower(root.get("numeroPedido")), patron),
                        cb.like(cb.lower(root.get("nombreDestinatario")), patron),
                        cb.and(cb.isNotNull(root.get("cedula")), cb.like(cb.lower(root.get("cedula")), patron)),
                        cb.and(cb.isNotNull(root.get("correoContacto")), cb.like(cb.lower(root.get("correoContacto")), patron)),
                        cb.like(cb.lower(usuarioJoin.get("correoElectronico")), patron)
                ));
            }

            if (estado != null) {
                predicados.add(cb.equal(root.get("estado"), estado));
            }

            return cb.and(predicados.toArray(Predicate[]::new));
        };
    }
}
