package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.response.ColorResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.MaestroResponse;
import com.tcnocenter.tcnocenter_backend.repository.CategoriaRepository;
import com.tcnocenter.tcnocenter_backend.repository.ColorRepository;
import com.tcnocenter.tcnocenter_backend.repository.EtiquetaRepository;
import com.tcnocenter.tcnocenter_backend.repository.MarcaRepository;
import com.tcnocenter.tcnocenter_backend.service.MaestroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MaestroServiceImpl implements MaestroService {

    private final MarcaRepository marcaRepository;
    private final CategoriaRepository categoriaRepository;
    private final ColorRepository colorRepository;
    private final EtiquetaRepository etiquetaRepository;

    public MaestroServiceImpl(MarcaRepository marcaRepository,
                              CategoriaRepository categoriaRepository,
                              ColorRepository colorRepository,
                              EtiquetaRepository etiquetaRepository) {
        this.marcaRepository = marcaRepository;
        this.categoriaRepository = categoriaRepository;
        this.colorRepository = colorRepository;
        this.etiquetaRepository = etiquetaRepository;
    }

    @Override
    public List<MaestroResponse> listarMarcas() {
        return marcaRepository.findAll().stream()
                .filter(m -> Boolean.TRUE.equals(m.getEstado()))
                .map(m -> new MaestroResponse(m.getId(), m.getNombre(), m.getEstado(), m.getLogoUrl()))
                .toList();
    }

    @Override
    public List<MaestroResponse> listarCategorias() {
        return categoriaRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getEstado()))
                .map(c -> new MaestroResponse(c.getId(), c.getNombre(), c.getEstado(), null))
                .toList();
    }

    @Override
    public List<ColorResponse> listarColores() {
        return colorRepository.findAll().stream()
                .map(c -> new ColorResponse(c.getId(), c.getNombre(), c.getCodigoHex()))
                .toList();
    }

    @Override
    public List<MaestroResponse> listarEtiquetas() {
        return etiquetaRepository.findAll().stream()
                .filter(e -> Boolean.TRUE.equals(e.getEstado()))
                .map(e -> new MaestroResponse(e.getId(), e.getNombre(), e.getEstado(), e.getColor()))
                .toList();
    }
}
