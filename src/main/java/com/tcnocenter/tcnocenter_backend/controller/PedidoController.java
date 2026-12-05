package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.MetodoEnvioResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.service.PedidoService;
import com.tcnocenter.tcnocenter_backend.config.security.UsuarioPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping({"/api/v1/pedidos", "/api/v1/orders", "/api/v1/checkout"})
@Tag(name = "Pedidos", description = "Checkout y consulta de pedidos del usuario")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping("/metodos-envio")
    @Operation(summary = "Listar métodos de envío disponibles con tarifa autoritativa")
    public List<MetodoEnvioResponse> listarMetodosEnvio() {
        return pedidoService.listarMetodosEnvio();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear pedido desde el carrito del usuario")
    public PedidoResponse checkout(
            @AuthenticationPrincipal UsuarioPrincipal usuario,
            @Valid @RequestBody CheckoutRequest request) {
        return pedidoService.checkout(usuario.getId(), request);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos del usuario")
    public PageResponse<PedidoResponse> listar(
            @AuthenticationPrincipal UsuarioPrincipal usuario,
            @PageableDefault(size = 20, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listarPorUsuario(usuario.getId(), pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un pedido propio")
    public PedidoResponse obtener(
            @AuthenticationPrincipal UsuarioPrincipal usuario,
            @PathVariable Long id) {
        return pedidoService.obtenerPorUsuario(usuario.getId(), id);
    }
}
