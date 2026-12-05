package com.tcnocenter.tcnocenter_backend.repository;

import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Usuario> {

    @Override
    @EntityGraph(attributePaths = {"rol"})
    Page<Usuario> findAll(Specification<Usuario> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"rol"})
    Optional<Usuario> findById(Long id);

    Optional<Usuario> findByCorreoElectronicoIgnoreCase(String correoElectronico);

    boolean existsByCorreoElectronicoIgnoreCase(String correoElectronico);

    boolean existsByCorreoElectronicoIgnoreCaseAndIdNot(String correoElectronico, Long id);

    long countByRol_NombreIgnoreCaseAndEstadoTrue(String nombreRol);

    long countByEstadoTrue();

    long countByEstadoFalse();

    long countByRol_NombreIgnoreCase(String nombreRol);
}
