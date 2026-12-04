package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Marca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MarcaRepository extends JpaRepository<Marca, Long> {
    List<Marca> findByEstadoTrueOrderByNombreAsc();
    Optional<Marca> findByNombreIgnoreCase(String nombre);
}
