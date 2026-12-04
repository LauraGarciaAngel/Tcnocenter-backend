package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Checkout y consulta de pedidos del usuario")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido desde el carrito del usuario")
    public PedidoResponse checkout(
            @RequestHeader("X-Usuario-Id") Long usuarioId,
            @Valid @RequestBody CheckoutRequest request) {
        return pedidoService.checkout(usuarioId, request);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos del usuario")
    public PageResponse<PedidoResponse> listar(
            @RequestHeader("X-Usuario-Id") Long usuarioId,
            @PageableDefault(size = 20, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listarPorUsuario(usuarioId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un pedido propio")
    public PedidoResponse obtener(
            @RequestHeader("X-Usuario-Id") Long usuarioId,
            @PathVariable Long id) {
        return pedidoService.obtenerPorUsuario(usuarioId, id);
    }
}
