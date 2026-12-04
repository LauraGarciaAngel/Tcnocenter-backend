package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarCantidadRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.CarritoItemRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.CarritoResponse;
import com.tcnocenter.tcnocenter_backend.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/carritos")
@Tag(name = "Carritos", description = "Carrito de compras para invitados y usuarios")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear carrito de invitado")
    public CarritoResponse crear() {
        return carritoService.crearCarritoInvitado();
    }

    @GetMapping("/actual")
    @Operation(summary = "Consultar el carrito actual")
    public CarritoResponse obtenerActual(
            @RequestHeader(name = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestHeader(name = "X-Carrito-Token", required = false) UUID tokenInvitado) {
        return carritoService.obtenerActual(usuarioId, tokenInvitado);
    }

    @PostMapping({"/actual/items", "/items"})
    @Operation(summary = "Agregar variante al carrito")
    public CarritoResponse agregarItem(
            @RequestHeader(name = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestHeader(name = "X-Carrito-Token", required = false) UUID tokenInvitado,
            @Valid @RequestBody CarritoItemRequest request) {
        return carritoService.agregarItem(usuarioId, tokenInvitado, request);
    }

    @PutMapping({"/actual/items/{itemId}", "/items/{itemId}"})
    @Operation(summary = "Actualizar la cantidad de un ítem")
    public CarritoResponse actualizarCantidad(
            @RequestHeader(name = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestHeader(name = "X-Carrito-Token", required = false) UUID tokenInvitado,
            @PathVariable Long itemId,
            @Valid @RequestBody ActualizarCantidadRequest request) {
        return carritoService.actualizarCantidad(usuarioId, tokenInvitado, itemId, request);
    }

    @DeleteMapping({"/actual/items/{itemId}", "/items/{itemId}"})
    @Operation(summary = "Eliminar un ítem del carrito")
    public CarritoResponse eliminarItem(
            @RequestHeader(name = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestHeader(name = "X-Carrito-Token", required = false) UUID tokenInvitado,
            @PathVariable Long itemId) {
        return carritoService.eliminarItem(usuarioId, tokenInvitado, itemId);
    }

    @DeleteMapping("/actual")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar el carrito actual")
    public void vaciar(
            @RequestHeader(name = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestHeader(name = "X-Carrito-Token", required = false) UUID tokenInvitado) {
        carritoService.vaciar(usuarioId, tokenInvitado);
    }

    @PostMapping("/fusionar")
    @Operation(summary = "Fusionar el carrito invitado con el del usuario")
    public CarritoResponse fusionar(
            @RequestHeader(name = "X-Usuario-Id", required = false) Long usuarioId,
            @RequestHeader(name = "X-Carrito-Token", required = false) UUID tokenInvitado) {
        return carritoService.fusionar(usuarioId, tokenInvitado);
    }
}
