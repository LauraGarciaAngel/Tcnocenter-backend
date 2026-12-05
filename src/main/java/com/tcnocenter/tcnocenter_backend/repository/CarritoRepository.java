package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Carrito;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    @EntityGraph(attributePaths = {"items", "items.variante", "items.variante.producto", "items.variante.color"})
    Optional<Carrito> findByUsuario_IdAndEstado(Long usuarioId, EstadoCarrito estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Carrito c WHERE c.usuario.id = :usuarioId AND c.estado = :estado")
    Optional<Carrito> findByUsuario_IdAndEstadoForUpdate(@Param("usuarioId") Long usuarioId,
                                                         @Param("estado") EstadoCarrito estado);

    @EntityGraph(attributePaths = {"items", "items.variante", "items.variante.producto", "items.variante.color"})
    Optional<Carrito> findByTokenInvitadoAndEstado(UUID tokenInvitado, EstadoCarrito estado);
}
