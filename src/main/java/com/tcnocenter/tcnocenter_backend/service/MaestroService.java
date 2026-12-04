package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.response.ColorResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.MaestroResponse;

import java.util.List;

public interface MaestroService {
    List<MaestroResponse> listarMarcas();
    List<MaestroResponse> listarCategorias();
    List<ColorResponse> listarColores();
    List<MaestroResponse> listarEtiquetas();
}
