package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ProductoRepository
        extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    @EntityGraph(attributePaths = {"marca", "categoria", "etiqueta", "variantes", "variantes.color"})
    Optional<Producto> findDetalleByIdAndEstadoTrue(Long id);

    @EntityGraph(attributePaths = {"marca", "categoria", "etiqueta", "variantes", "variantes.color"})
    Optional<Producto> findAdminDetalleById(Long id);

    boolean existsBySkuIgnoreCase(String sku);

    @Query("SELECT COALESCE(SUM(p.stockTotal), 0) FROM Producto p WHERE p.estado = true")
    Long sumarStockTotalActivo();
}
