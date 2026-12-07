package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.request.CambioEstadoPedidoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AdminPedidosResumenResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ExpiracionPedidosResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import com.tcnocenter.tcnocenter_backend.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/pedidos")
@Tag(name = "Admin Pedidos", description = "Consulta y administración de pedidos")
public class AdminPedidoController {

    private final PedidoService pedidoService;

    public AdminPedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Listar pedidos con filtros por texto y estado")
    public PageResponse<PedidoResponse> listar(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(required = false) EstadoPedido estado,
            @PageableDefault(size = 10, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return pedidoService.listarAdmin(q, estado, pageable);
    }

    @GetMapping("/resumen")
    @Operation(summary = "Obtener métricas de resumen de pedidos")
    public AdminPedidosResumenResponse obtenerResumen() {
        return pedidoService.obtenerResumenAdmin();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle completo de un pedido")
    public PedidoResponse obtener(@PathVariable Long id) {
        return pedidoService.obtenerAdmin(id);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de un pedido")
    public PedidoResponse cambiarEstado(@PathVariable Long id,
                                        @Valid @RequestBody CambioEstadoPedidoRequest request) {
        return pedidoService.cambiarEstado(id, request.estado());
    }

    @PostMapping("/expirar-vencidos")
    @Operation(summary = "Expirar pedidos pendientes de pago con más de 24 horas y liberar stock")
    public ExpiracionPedidosResponse expirarVencidos() {
        return pedidoService.expirarPendientesVencidos();
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    @Operation(summary = "Exportar los pedidos a CSV")
    public ResponseEntity<byte[]> exportarCsv() {
        byte[] csv = pedidoService.exportarCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"pedidos.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv);
    }
}
