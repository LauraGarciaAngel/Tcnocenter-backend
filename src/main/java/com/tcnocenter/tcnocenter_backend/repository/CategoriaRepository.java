package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByEstadoTrueOrderByNombreAsc();
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
}
