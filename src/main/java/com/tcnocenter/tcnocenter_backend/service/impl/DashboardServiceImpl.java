package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.response.DashboardResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoItemResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.model.entity.Pedido;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import com.tcnocenter.tcnocenter_backend.repository.PedidoRepository;
import com.tcnocenter.tcnocenter_backend.repository.ProductoRepository;
import com.tcnocenter.tcnocenter_backend.repository.ProductoVarianteRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import com.tcnocenter.tcnocenter_backend.service.DashboardService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final List<EstadoPedido> ESTADOS_VENTA = List.of(
            EstadoPedido.PAGADO, EstadoPedido.VERIFICADO, EstadoPedido.EN_PREPARACION,
            EstadoPedido.ENVIADO, EstadoPedido.COMPLETADO);

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final ProductoVarianteRepository varianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final int umbralStockBajo;

    public DashboardServiceImpl(PedidoRepository pedidoRepository,
                                ProductoRepository productoRepository,
                                ProductoVarianteRepository varianteRepository,
                                UsuarioRepository usuarioRepository,
                                @Value("${tcnocenter.stock.umbral-bajo:10}") int umbralStockBajo) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.varianteRepository = varianteRepository;
        this.usuarioRepository = usuarioRepository;
        this.umbralStockBajo = umbralStockBajo;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse obtenerResumen() {
        OffsetDateTime ahora = OffsetDateTime.now();
        OffsetDateTime inicioDia = LocalDate.now(ahora.getOffset()).atStartOfDay().atOffset(ahora.getOffset());
        OffsetDateTime inicioManana = inicioDia.plusDays(1);
        BigDecimal ventasHoy = pedidoRepository.sumarVentasEntre(inicioDia, inicioManana, ESTADOS_VENTA);

        return new DashboardResponse(
                ventasHoy == null ? BigDecimal.ZERO : ventasHoy,
                pedidoRepository.countByEstado(EstadoPedido.PENDIENTE_PAGO),
                pedidoRepository.countByCreadoEnGreaterThanEqualAndCreadoEnLessThan(inicioDia, inicioManana),
                usuarioRepository.countByRol_NombreIgnoreCaseAndEstadoTrue("cliente"),
                productoRepository.sumarStockTotalActivo(),
                varianteRepository.countByEstadoTrueAndStockLessThan(umbralStockBajo),
                ahora,
                pedidoRepository.findTop6ByOrderByCreadoEnDesc().stream().map(this::toResponse).toList()
        );
    }

    private PedidoResponse toResponse(Pedido pedido) {
        List<PedidoItemResponse> items = pedido.getItems().stream()
                .map(item -> new PedidoItemResponse(
                        item.getId(),
                        item.getVariante().getId(),
                        item.getNombreProducto(),
                        item.getSkuVariante(),
                        item.getColor(),
                        item.getAlmacenamiento(),
                        item.getRam(),
                        item.getCantidad(),
                        item.getPrecioUnitario(),
                        item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad()))
                ))
                .toList();
        Usuario usuario = pedido.getUsuario();
        return new PedidoResponse(
                pedido.getId(), pedido.getNumeroPedido(), pedido.getEstado(), pedido.getSubtotal(),
                pedido.getCostoEnvio(), pedido.getTotal(), pedido.getNombreDestinatario(),
                pedido.getCedula(), pedido.getTelefonoContacto(), pedido.getCorreoContacto(),
                pedido.getDireccionEnvio(), pedido.getCiudad(), pedido.getDepartamento(),
                pedido.getTransportadora(), pedido.getMetodoPago(), usuario.getId(),
                usuario.getCorreoElectronico(), pedido.getCreadoEn(), pedido.getExpiraEn(), items
        );
    }
}
