package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Pedido;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository
        extends JpaRepository<Pedido, Long>, JpaSpecificationExecutor<Pedido> {

    @Override
    @EntityGraph(attributePaths = {"usuario"})
    Page<Pedido> findAll(Specification<Pedido> spec, Pageable pageable);

    Page<Pedido> findByUsuario_IdOrderByCreadoEnDesc(Long usuarioId, Pageable pageable);
    Optional<Pedido> findByIdAndUsuario_Id(Long id, Long usuarioId);
    Page<Pedido> findByEstadoOrderByCreadoEnDesc(EstadoPedido estado, Pageable pageable);
    Page<Pedido> findAllByOrderByCreadoEnDesc(Pageable pageable);
    List<Pedido> findAllByOrderByCreadoEnDesc();
    List<Pedido> findTop6ByOrderByCreadoEnDesc();
    long countByEstado(EstadoPedido estado);
    long countByEstadoIn(List<EstadoPedido> estados);
    long countByCreadoEnGreaterThanEqualAndCreadoEnLessThan(OffsetDateTime desde, OffsetDateTime hasta);
    List<Pedido> findByEstadoAndExpiraEnBefore(EstadoPedido estado, OffsetDateTime limite);

    @Query("""
            SELECT COALESCE(SUM(p.total), 0)
            FROM Pedido p
            WHERE p.estado IN :estados
            """)
    BigDecimal sumarIngresosTotales(@Param("estados") List<EstadoPedido> estados);

    @Query("""
            SELECT COALESCE(SUM(p.total), 0)
            FROM Pedido p
            WHERE p.creadoEn >= :desde AND p.creadoEn < :hasta
              AND p.estado IN :estados
            """)
    BigDecimal sumarVentasEntre(@Param("desde") OffsetDateTime desde,
                                @Param("hasta") OffsetDateTime hasta,
                                @Param("estados") List<EstadoPedido> estados);

    @Query("""
            SELECT COUNT(p)
            FROM Pedido p
            WHERE p.creadoEn >= :desde AND p.creadoEn < :hasta
              AND p.estado IN :estados
            """)
    long contarPedidosEntre(@Param("desde") OffsetDateTime desde,
                            @Param("hasta") OffsetDateTime hasta,
                            @Param("estados") List<EstadoPedido> estados);
}
