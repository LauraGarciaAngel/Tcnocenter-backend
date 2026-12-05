package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificaciones JPA dinámicas para filtrar usuarios en el panel de administración.
 */
public final class UsuarioSpecifications {

    private UsuarioSpecifications() {}

    public static Specification<Usuario> conFiltros(String termino, String rol, Boolean estado) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (termino != null && !termino.trim().isEmpty()) {
                String patron = "%" + termino.trim().toLowerCase(Locale.ROOT) + "%";
                predicados.add(cb.or(
                        cb.like(cb.lower(root.get("nombreCompleto")), patron),
                        cb.like(cb.lower(root.get("correoElectronico")), patron),
                        cb.and(
                                cb.isNotNull(root.get("telefono")),
                                cb.like(cb.lower(root.get("telefono")), patron)
                        )
                ));
            }

            if (rol != null && !rol.trim().isEmpty()) {
                predicados.add(cb.equal(
                        cb.lower(root.join("rol").get("nombre")),
                        rol.trim().toLowerCase(Locale.ROOT)
                ));
            }

            if (estado != null) {
                predicados.add(cb.equal(root.get("estado"), estado));
            }

            return cb.and(predicados.toArray(Predicate[]::new));
        };
    }
}
