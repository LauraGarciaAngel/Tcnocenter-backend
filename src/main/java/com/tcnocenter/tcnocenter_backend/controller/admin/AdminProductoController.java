package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoDetalleResponse;
import com.tcnocenter.tcnocenter_backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear producto con sus variantes")
    public ProductoDetalleResponse crear(@Valid @RequestBody ProductoRequest request) {
        return productoService.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto y variantes")
    public ProductoDetalleResponse actualizar(@PathVariable Long id,
                                              @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar producto")
    public ProductoDetalleResponse cambiarEstado(@PathVariable Long id,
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
