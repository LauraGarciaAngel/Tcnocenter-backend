package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoItemResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PedidoResponse;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.exception.StockInsuficienteException;
import com.tcnocenter.tcnocenter_backend.model.entity.Carrito;
import com.tcnocenter.tcnocenter_backend.model.entity.ItemCarrito;
import com.tcnocenter.tcnocenter_backend.model.entity.ItemPedido;
import com.tcnocenter.tcnocenter_backend.model.entity.Pedido;
import com.tcnocenter.tcnocenter_backend.model.entity.ProductoVariante;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import com.tcnocenter.tcnocenter_backend.repository.CarritoRepository;
import com.tcnocenter.tcnocenter_backend.repository.PedidoRepository;
import com.tcnocenter.tcnocenter_backend.repository.ProductoVarianteRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import com.tcnocenter.tcnocenter_backend.service.PedidoService;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class PedidoServiceImpl implements PedidoService {

    private static final List<EstadoPedido> ESTADOS_VENTA = List.of(
            EstadoPedido.PAGADO, EstadoPedido.ENVIADO, EstadoPedido.COMPLETADO);

    private final CarritoRepository carritoRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductoVarianteRepository varianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager entityManager;

    public PedidoServiceImpl(CarritoRepository carritoRepository,
                             PedidoRepository pedidoRepository,
                             ProductoVarianteRepository varianteRepository,
                             UsuarioRepository usuarioRepository,
                             EntityManager entityManager) {
        this.carritoRepository = carritoRepository;
        this.pedidoRepository = pedidoRepository;
        this.varianteRepository = varianteRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public PedidoResponse checkout(Long usuarioId, CheckoutRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId));
        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new ReglaNegocioException("USUARIO_INACTIVO", "El usuario no está activo");
        }

        carritoRepository.findByUsuario_IdAndEstadoForUpdate(usuarioId, EstadoCarrito.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito activo no encontrado"));
        Carrito carrito = carritoRepository.findByUsuario_IdAndEstado(usuarioId, EstadoCarrito.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito activo no encontrado"));
        if (carrito.getItems().isEmpty()) {
            throw new ReglaNegocioException("CARRITO_VACIO", "No se puede crear un pedido con el carrito vacío");
        }

        Map<Long, ProductoVariante> variantesBloqueadas = new TreeMap<>();
        for (ItemCarrito item : carrito.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getVariante().getId()))
                .toList()) {
            Long varianteId = item.getVariante().getId();
            ProductoVariante variante = varianteRepository.findByIdForUpdate(varianteId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Variante no encontrada: " + varianteId));
            if (!Boolean.TRUE.equals(variante.getEstado())
                    || !Boolean.TRUE.equals(variante.getProducto().getEstado())) {
                throw new RecursoNoEncontradoException("Variante no disponible: " + varianteId);
            }
            if (variante.getStock() < item.getCantidad()) {
                throw new StockInsuficienteException("Stock insuficiente para la variante "
                        + varianteId + ". Disponible: " + variante.getStock()
                        + ", solicitado: " + item.getCantidad());
            }
            variantesBloqueadas.put(varianteId, variante);
        }

        Pedido pedido = new Pedido();
        pedido.setNumeroPedido("ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 26));
        pedido.setUsuario(usuario);
        pedido.setNombreDestinatario(request.nombreDestinatario().trim());
        pedido.setTelefonoContacto(normalizar(request.telefonoContacto()));
        pedido.setDireccionEnvio(request.direccionEnvio().trim());
        pedido.setCiudad(request.ciudad().trim());

        BigDecimal subtotalPedido = BigDecimal.ZERO;
        for (ItemCarrito itemCarrito : carrito.getItems()) {
            ProductoVariante variante = variantesBloqueadas.get(itemCarrito.getVariante().getId());
            BigDecimal precioActual = variante.getPrecio();
            BigDecimal subtotalItem = precioActual.multiply(BigDecimal.valueOf(itemCarrito.getCantidad()));
            subtotalPedido = subtotalPedido.add(subtotalItem);

            ItemPedido itemPedido = new ItemPedido();
            itemPedido.setVariante(variante);
            itemPedido.setNombreProducto(variante.getProducto().getNombre());
            itemPedido.setSkuVariante(variante.getSkuVariante());
            itemPedido.setColor(variante.getColor().getNombre());
            itemPedido.setAlmacenamiento(variante.getAlmacenamiento());
            itemPedido.setRam(variante.getRam());
            itemPedido.setCantidad(itemCarrito.getCantidad());
            itemPedido.setPrecioUnitario(precioActual);
            pedido.agregarItem(itemPedido);

            variante.setStock(variante.getStock() - itemCarrito.getCantidad());
        }
        pedido.setSubtotal(subtotalPedido);
        pedido.setTotal(subtotalPedido);
        carrito.setEstado(EstadoCarrito.CONVERTIDO);

        Pedido guardado = pedidoRepository.save(pedido);
        entityManager.flush();
        entityManager.refresh(guardado);
        return toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PedidoResponse> listarPorUsuario(Long usuarioId, Pageable pageable) {
        Page<Pedido> pedidos = pedidoRepository.findByUsuario_IdOrderByCreadoEnDesc(usuarioId, pageable);
        return PageResponse.from(pedidos.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorUsuario(Long usuarioId, Long pedidoId) {
        Pedido pedido = pedidoRepository.findByIdAndUsuario_Id(pedidoId, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + pedidoId));
        return toResponse(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PedidoResponse> listarAdmin(EstadoPedido estado, Pageable pageable) {
        Page<Pedido> pedidos = estado == null
                ? pedidoRepository.findAllByOrderByCreadoEnDesc(pageable)
                : pedidoRepository.findByEstadoOrderByCreadoEnDesc(estado, pageable);
        return PageResponse.from(pedidos.map(this::toResponse));
    }

    @Override
    @Transactional
    public PedidoResponse cambiarEstado(Long pedidoId, EstadoPedido estado) {
        if (estado == null) {
            throw new ReglaNegocioException("ESTADO_REQUERIDO", "El estado del pedido es obligatorio");
        }
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + pedidoId));
        pedido.setEstado(estado);
        return toResponse(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public String exportarCsv() {
        StringWriter csv = new StringWriter();
        csv.append("numero_pedido,fecha,estado,usuario,correo,nombre_destinatario,telefono,direccion,ciudad,subtotal,total")
                .append("\r\n");
        pedidoRepository.findAllByOrderByCreadoEnDesc().forEach(pedido -> {
            csv.append(csv(pedido.getNumeroPedido())).append(',')
                    .append(csv(String.valueOf(pedido.getCreadoEn()))).append(',')
                    .append(csv(pedido.getEstado().name())).append(',')
                    .append(csv(pedido.getUsuario().getNombreCompleto())).append(',')
                    .append(csv(pedido.getUsuario().getCorreoElectronico())).append(',')
                    .append(csv(pedido.getNombreDestinatario())).append(',')
                    .append(csv(pedido.getTelefonoContacto())).append(',')
                    .append(csv(pedido.getDireccionEnvio())).append(',')
                    .append(csv(pedido.getCiudad())).append(',')
                    .append(pedido.getSubtotal().toPlainString()).append(',')
                    .append(pedido.getTotal().toPlainString()).append("\r\n");
        });
        return csv.toString();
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
                pedido.getId(),
                pedido.getNumeroPedido(),
                pedido.getEstado(),
                pedido.getSubtotal(),
                pedido.getTotal(),
                pedido.getNombreDestinatario(),
                pedido.getTelefonoContacto(),
                pedido.getDireccionEnvio(),
                pedido.getCiudad(),
                usuario.getId(),
                usuario.getCorreoElectronico(),
                pedido.getCreadoEn(),
                items
        );
    }

    private String normalizar(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
