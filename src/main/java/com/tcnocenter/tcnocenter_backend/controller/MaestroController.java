package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.response.ColorResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.MaestroResponse;
import com.tcnocenter.tcnocenter_backend.service.MaestroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Maestros", description = "Catálogos de marcas, categorías, colores y etiquetas")
public class MaestroController {

    private final MaestroService maestroService;

    public MaestroController(MaestroService maestroService) {
        this.maestroService = maestroService;
    }

    @GetMapping("/marcas")
    @Operation(summary = "Listar marcas activas")
    public List<MaestroResponse> listarMarcas() {
        return maestroService.listarMarcas();
    }

    @GetMapping("/categorias")
    @Operation(summary = "Listar categorías activas")
    public List<MaestroResponse> listarCategorias() {
        return maestroService.listarCategorias();
    }

    @GetMapping("/colores")
    @Operation(summary = "Listar colores")
    public List<ColorResponse> listarColores() {
        return maestroService.listarColores();
    }

    @GetMapping("/etiquetas")
    @Operation(summary = "Listar etiquetas activas")
    public List<MaestroResponse> listarEtiquetas() {
        return maestroService.listarEtiquetas();
    }
}
