package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AdminPedidosResumenResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ExpiracionPedidosResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.MetodoEnvioResponse;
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
import com.tcnocenter.tcnocenter_backend.repository.PedidoSpecifications;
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
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class PedidoServiceImpl implements PedidoService {

    public static final String METODO_PAGO_QR = "Pago de contado por Billetera Virtual QR";

    private static final List<MetodoEnvioResponse> METODOS_ENVIO = List.of(
            new MetodoEnvioResponse("SERVIENTREGA", "ServiEntrega", "1–2 días hábiles", new BigDecimal("18250.00")),
            new MetodoEnvioResponse("COORDINADORA", "Coordinadora", "2–3 días hábiles", new BigDecimal("16500.00")),
            new MetodoEnvioResponse("RECOGIDA_TIENDA", "Recogida en tienda (C. C. Avenida Chile)", "Mismo día hábil", BigDecimal.ZERO)
    );

    private static final List<EstadoPedido> ESTADOS_VENTA = List.of(
            EstadoPedido.PAGADO, EstadoPedido.VERIFICADO, EstadoPedido.EN_PREPARACION,
            EstadoPedido.ENVIADO, EstadoPedido.COMPLETADO);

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
    public List<MetodoEnvioResponse> listarMetodosEnvio() {
        return METODOS_ENVIO;
    }

    @Override
    @Transactional
    public PedidoResponse checkout(Long usuarioId, CheckoutRequest request) {
        if (!Boolean.TRUE.equals(request.terminosAceptados())) {
            throw new ReglaNegocioException("TERMINOS_NO_ACEPTADOS",
                    "Debes aceptar los Términos y Condiciones para realizar el pedido");
        }

        MetodoEnvioResponse envioSeleccionado = resolverMetodoEnvio(request.transportadora());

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

        long totalUnidades = carrito.getItems().stream()
                .mapToLong(ItemCarrito::getCantidad)
                .sum();
        if (totalUnidades > CarritoServiceImpl.MAX_UNIDADES_CARRITO) {
            throw new ReglaNegocioException("LIMITE_CARRITO_EXCEDIDO",
                    "Solo puedes llevar máximo " + CarritoServiceImpl.MAX_UNIDADES_CARRITO + " unidades por pedido");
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
        pedido.setNumeroPedido("ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT));
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.PENDIENTE_PAGO);
        pedido.setNombreDestinatario(request.nombreDestinatario().trim());
        pedido.setCedula(request.cedula().trim());
        pedido.setTelefonoContacto(normalizar(request.telefonoContacto()));
        pedido.setCorreoContacto(request.correoContacto().trim().toLowerCase(Locale.ROOT));
        pedido.setDireccionEnvio(request.direccionEnvio().trim());
        pedido.setCiudad(request.ciudad().trim());
        pedido.setDepartamento(request.departamento().trim());
        pedido.setTransportadora(envioSeleccionado.nombre());
        pedido.setCostoEnvio(envioSeleccionado.costo());
        pedido.setMetodoPago(METODO_PAGO_QR);
        pedido.setTerminosAceptados(Boolean.TRUE);
        pedido.setExpiraEn(OffsetDateTime.now().plusHours(24));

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
        pedido.setTotal(subtotalPedido.add(envioSeleccionado.costo()));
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
    public PageResponse<PedidoResponse> listarAdmin(String termino, EstadoPedido estado, Pageable pageable) {
        Page<Pedido> pedidos = pedidoRepository.findAll(
                PedidoSpecifications.conFiltros(termino, estado),
                pageable
        );
        return PageResponse.from(pedidos.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse obtenerAdmin(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + pedidoId));
        return toResponse(pedido);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminPedidosResumenResponse obtenerResumenAdmin() {
        long total = pedidoRepository.count();
        long pendientesPago = pedidoRepository.countByEstado(EstadoPedido.PENDIENTE_PAGO);
        long pagadosVerificados = pedidoRepository.countByEstadoIn(List.of(
                EstadoPedido.PAGADO, EstadoPedido.VERIFICADO, EstadoPedido.COMPLETADO));
        long enProcesoEnviados = pedidoRepository.countByEstadoIn(List.of(
                EstadoPedido.EN_PREPARACION, EstadoPedido.ENVIADO));
        long canceladosExpirados = pedidoRepository.countByEstado(EstadoPedido.CANCELADO_EXPIRADO);
        BigDecimal ingresos = pedidoRepository.sumarIngresosTotales(ESTADOS_VENTA);
        return new AdminPedidosResumenResponse(
                total,
                pendientesPago,
                pagadosVerificados,
                enProcesoEnviados,
                canceladosExpirados,
                ingresos == null ? BigDecimal.ZERO : ingresos
        );
    }

    @Override
    @Transactional
    public PedidoResponse cambiarEstado(Long pedidoId, EstadoPedido estado) {
        if (estado == null) {
            throw new ReglaNegocioException("ESTADO_REQUERIDO", "El estado del pedido es obligatorio");
        }
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado: " + pedidoId));

        EstadoPedido estadoAnterior = pedido.getEstado();
        if (estadoAnterior == EstadoPedido.CANCELADO_EXPIRADO && estado != EstadoPedido.CANCELADO_EXPIRADO) {
            throw new ReglaNegocioException("PEDIDO_CANCELADO",
                    "Un pedido cancelado o expirado no puede reactivarse");
        }

        if (estadoAnterior != EstadoPedido.CANCELADO_EXPIRADO && estado == EstadoPedido.CANCELADO_EXPIRADO) {
            restaurarStockPedido(pedido);
        }

        pedido.setEstado(estado);
        return toResponse(pedidoRepository.saveAndFlush(pedido));
    }

    @Override
    @Transactional
    public ExpiracionPedidosResponse expirarPendientesVencidos() {
        List<Pedido> vencidos = pedidoRepository.findByEstadoAndExpiraEnBefore(
                EstadoPedido.PENDIENTE_PAGO,
                OffsetDateTime.now()
        );
        for (Pedido pedido : vencidos) {
            restaurarStockPedido(pedido);
            pedido.setEstado(EstadoPedido.CANCELADO_EXPIRADO);
            pedidoRepository.save(pedido);
        }
        return new ExpiracionPedidosResponse(vencidos.size());
    }

    private void restaurarStockPedido(Pedido pedido) {
        for (ItemPedido item : pedido.getItems().stream()
                .sorted(Comparator.comparing(i -> i.getVariante().getId()))
                .toList()) {
            Long varianteId = item.getVariante().getId();
            ProductoVariante variante = varianteRepository.findByIdForUpdate(varianteId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Variante no encontrada: " + varianteId));
            variante.setStock(variante.getStock() + item.getCantidad());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String exportarCsv() {
        StringWriter csv = new StringWriter();
        csv.append("numero_pedido,fecha,expira_en,estado,usuario,correo,cedula,telefono,direccion,ciudad,departamento,transportadora,metodo_pago,subtotal,costo_envio,total")
                .append("\r\n");
        pedidoRepository.findAllByOrderByCreadoEnDesc().forEach(pedido -> {
            csv.append(csv(pedido.getNumeroPedido())).append(',')
                    .append(csv(String.valueOf(pedido.getCreadoEn()))).append(',')
                    .append(csv(pedido.getExpiraEn() != null ? pedido.getExpiraEn().toString() : "")).append(',')
                    .append(csv(pedido.getEstado().name())).append(',')
                    .append(csv(pedido.getUsuario().getNombreCompleto())).append(',')
                    .append(csv(pedido.getUsuario().getCorreoElectronico())).append(',')
                    .append(csv(pedido.getCedula())).append(',')
                    .append(csv(pedido.getTelefonoContacto())).append(',')
                    .append(csv(pedido.getDireccionEnvio())).append(',')
                    .append(csv(pedido.getCiudad())).append(',')
                    .append(csv(pedido.getDepartamento())).append(',')
                    .append(csv(pedido.getTransportadora())).append(',')
                    .append(csv(pedido.getMetodoPago())).append(',')
                    .append(pedido.getSubtotal().toPlainString()).append(',')
                    .append((pedido.getCostoEnvio() != null ? pedido.getCostoEnvio() : BigDecimal.ZERO).toPlainString()).append(',')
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
                pedido.getCostoEnvio(),
                pedido.getTotal(),
                pedido.getNombreDestinatario(),
                pedido.getCedula(),
                pedido.getTelefonoContacto(),
                pedido.getCorreoContacto(),
                pedido.getDireccionEnvio(),
                pedido.getCiudad(),
                pedido.getDepartamento(),
                pedido.getTransportadora(),
                pedido.getMetodoPago(),
                usuario.getId(),
                usuario.getCorreoElectronico(),
                pedido.getCreadoEn(),
                pedido.getExpiraEn(),
                items
        );
    }

    private MetodoEnvioResponse resolverMetodoEnvio(String valor) {
        String buscado = valor == null ? "" : valor.trim();
        return METODOS_ENVIO.stream()
                .filter(m -> m.codigo().equalsIgnoreCase(buscado) || m.nombre().equalsIgnoreCase(buscado))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("ENVIO_INVALIDO",
                        "El método de envío seleccionado no es válido"));
    }

    private String normalizar(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String csv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
