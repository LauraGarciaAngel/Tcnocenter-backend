package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoAdminResponse;
import com.tcnocenter.tcnocenter_backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/productos")
@Tag(name = "Admin Productos", description = "CRUD de productos (administración)")
public class AdminProductoController {

    private final ProductoService productoService;

    public AdminProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos y variantes para administración")
    public PageResponse<ProductoAdminResponse> listar(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return productoService.listarAdmin(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto con todas sus variantes para administración")
    public ProductoAdminResponse obtenerDetalle(@PathVariable Long id) {
        return productoService.obtenerDetalleAdmin(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear producto con sus variantes")
    public ProductoAdminResponse crear(@Valid @RequestBody ProductoRequest request) {
        return productoService.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto y variantes")
    public ProductoAdminResponse actualizar(@PathVariable Long id,
                                             @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar producto")
    public ProductoAdminResponse cambiarEstado(@PathVariable Long id,
                                                @RequestBody Map<String, Boolean> body) {
        Boolean estado = body.get("estado");
        if (estado == null) {
            throw new IllegalArgumentException("El campo 'estado' es obligatorio");
        }
        return productoService.cambiarEstado(id, estado);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto; si tiene historial se desactiva")
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}