package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Resena;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoResena;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    @EntityGraph(attributePaths = "usuario")
    Page<Resena> findByProductoIdAndEstado(Long productoId, EstadoResena estado, Pageable pagina);

    @Query(value = "SELECT AVG(puntuacion) FROM resenas WHERE id_producto = :id AND estado = 'publicada'",
            nativeQuery = true)
    BigDecimal promedioPublicadas(@Param("id") Long idProducto);

    @Query(value = "SELECT COUNT(*) FROM resenas WHERE id_producto = :id AND estado = 'publicada'",
            nativeQuery = true)
    long contarPublicadas(@Param("id") Long idProducto);
}

