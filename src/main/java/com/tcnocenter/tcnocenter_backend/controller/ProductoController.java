package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoFiltroRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoDetalleResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoResumenResponse;
import com.tcnocenter.tcnocenter_backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catálogo público de productos y variantes")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos del catálogo con filtros y paginación")
    public PageResponse<ProductoResumenResponse> listar(
            @RequestParam(required = false) String q,
            @RequestParam(name = "marca", required = false) List<String> marcas,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(name = "almacenamiento", required = false) List<Integer> almacenamientos,
            @RequestParam(name = "ram", required = false) List<Integer> rams,
            @RequestParam(name = "color", required = false) List<String> colores,
            @RequestParam(name = "etiqueta", required = false) List<String> etiquetas,
            @RequestParam(required = false) Boolean soloOfertas,
            @PageableDefault(size = 16, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        var filtro = new ProductoFiltroRequest(
                q, marcas, categoria, precioMin, precioMax,
                almacenamientos, rams, colores, etiquetas, soloOfertas
        );
        return productoService.listarCatalogo(filtro, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de producto con opcionesDisponibles y variantes (selector en cascada)")
    public ProductoDetalleResponse obtenerDetalle(@PathVariable Long id) {
        return productoService.obtenerDetalle(id);
    }
}
