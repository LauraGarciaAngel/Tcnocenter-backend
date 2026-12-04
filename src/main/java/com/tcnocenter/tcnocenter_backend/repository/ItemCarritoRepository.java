package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.ItemCarrito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {
    Optional<ItemCarrito> findByIdAndCarrito_Id(Long id, Long carritoId);
    Optional<ItemCarrito> findByCarrito_IdAndVariante_Id(Long carritoId, Long varianteId);
}
