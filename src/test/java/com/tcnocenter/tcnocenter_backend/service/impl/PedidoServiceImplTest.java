package com.tcnocenter.tcnocenter_backend.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.tcnocenter.tcnocenter_backend.dto.request.CheckoutRequest;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.model.entity.*;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoPedido;
import com.tcnocenter.tcnocenter_backend.repository.CarritoRepository;
import com.tcnocenter.tcnocenter_backend.repository.PedidoRepository;
import com.tcnocenter.tcnocenter_backend.repository.ProductoVarianteRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoVarianteRepository varianteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private PedidoServiceImpl service;

    private Usuario crearUsuario() {
        Rol rol = new Rol();
        rol.setNombre("cliente");

        Usuario u = new Usuario();
        ReflectionTestUtils.setField(u, "id", 7L);
        u.setRol(rol);
        u.setNombreCompleto("Camila Morales");
        u.setCorreoElectronico("camila@tcnocenter.com");
        u.setEstado(true);
        return u;
    }

    private ProductoVariante crearVariante(Long id, BigDecimal precio, int stock) {
        Producto p = new Producto();
        ReflectionTestUtils.setField(p, "id", 1L);
        p.setNombre("Apple iPhone 15 Pro");
        p.setEstado(true);

        Color c = new Color();
        c.setNombre("Azul");

        ProductoVariante v = new ProductoVariante();
        ReflectionTestUtils.setField(v, "id", id);
        v.setProducto(p);
        v.setColor(c);
        v.setAlmacenamiento(256);
        v.setRam(8);
        v.setSkuVariante("A3101-256-8-AZU");
        v.setPrecio(precio);
        v.setStock(stock);
        v.setEstado(true);
        return v;
    }

    private CheckoutRequest solicitudValida(boolean terminosAceptados, String transportadora) {
        return new CheckoutRequest(
                "Camila Morales",
                "1020304050",
                "+57 300 123 4567",
                "CAMILA@tcnocenter.com",
                "Cra 15 # 72-10 Apto 402",
                "Bogotá D.C.",
                "Bogotá D.C.",
                transportadora,
                terminosAceptados
        );
    }

    @Test
    void checkout_rechazaSiTerminosNoAceptados() {
        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.checkout(7L, solicitudValida(false, "SERVIENTREGA")));

        assertEquals("TERMINOS_NO_ACEPTADOS", ex.getCode());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void checkout_rechazaSiCarritoSuperaDosUnidades() {
        Usuario usuario = crearUsuario();
        ProductoVariante variante = crearVariante(2L, new BigDecimal("4700000"), 10);

        Carrito carrito = new Carrito();
        ReflectionTestUtils.setField(carrito, "id", 30L);
        carrito.setUsuario(usuario);
        carrito.setEstado(EstadoCarrito.ACTIVO);

        ItemCarrito item = new ItemCarrito();
        item.setVariante(variante);
        item.setCantidad(3);
        item.setPrecioUnitario(variante.getPrecio());
        carrito.agregarItem(item);

        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(carritoRepository.findByUsuario_IdAndEstadoForUpdate(7L, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));
        when(carritoRepository.findByUsuario_IdAndEstado(7L, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));

        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.checkout(7L, solicitudValida(true, "SERVIENTREGA")));

        assertEquals("LIMITE_CARRITO_EXCEDIDO", ex.getCode());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void checkout_creaPedidoPendientePagoCalculaEnvioYExpiraEn24Horas() {
        Usuario usuario = crearUsuario();
        ProductoVariante variante = crearVariante(2L, new BigDecimal("3759800.00"), 5);

        Carrito carrito = new Carrito();
        ReflectionTestUtils.setField(carrito, "id", 30L);
        carrito.setUsuario(usuario);
        carrito.setEstado(EstadoCarrito.ACTIVO);

        ItemCarrito item = new ItemCarrito();
        item.setVariante(variante);
        item.setCantidad(1);
        item.setPrecioUnitario(new BigDecimal("1.00")); // Precio viejo ignorado por integridad
        carrito.agregarItem(item);

        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(carritoRepository.findByUsuario_IdAndEstadoForUpdate(7L, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));
        when(carritoRepository.findByUsuario_IdAndEstado(7L, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));
        when(varianteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(variante));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 99L);
            ReflectionTestUtils.setField(p, "creadoEn", OffsetDateTime.now());
            return p;
        });

        var respuesta = service.checkout(7L, solicitudValida(true, "SERVIENTREGA"));

        assertEquals(99L, respuesta.id());
        assertEquals(EstadoPedido.PENDIENTE_PAGO, respuesta.estado());
        assertEquals(new BigDecimal("3759800.00"), respuesta.subtotal());
        assertEquals(new BigDecimal("18250.00"), respuesta.costoEnvio());
        assertEquals(new BigDecimal("3778050.00"), respuesta.total());
        assertEquals("ServiEntrega", respuesta.transportadora());
        assertEquals(PedidoServiceImpl.METODO_PAGO_QR, respuesta.metodoPago());
        assertEquals("1020304050", respuesta.cedula());
        assertEquals("camila@tcnocenter.com", respuesta.correoContacto());
        assertNotNull(respuesta.expiraEn());
        assertEquals(4, variante.getStock());
        assertEquals(EstadoCarrito.CONVERTIDO, carrito.getEstado());
    }

    @Test
    void cambiarEstado_aCanceladoExpiradoRestauraStock() {
        Usuario usuario = crearUsuario();
        ProductoVariante variante = crearVariante(2L, new BigDecimal("3759800.00"), 3);

        Pedido pedido = new Pedido();
        ReflectionTestUtils.setField(pedido, "id", 55L);
        ReflectionTestUtils.setField(pedido, "creadoEn", OffsetDateTime.now());
        pedido.setNumeroPedido("ORD-111");
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.PENDIENTE_PAGO);
        pedido.setSubtotal(new BigDecimal("3759800.00"));
        pedido.setCostoEnvio(new BigDecimal("18250.00"));
        pedido.setTotal(new BigDecimal("3778050.00"));
        pedido.setNombreDestinatario("Camila Morales");
        pedido.setDireccionEnvio("Cra 15 # 72-10");
        pedido.setCiudad("Bogotá D.C.");

        ItemPedido item = new ItemPedido();
        item.setVariante(variante);
        item.setNombreProducto("Apple iPhone 15 Pro");
        item.setColor("Azul");
        item.setAlmacenamiento(256);
        item.setRam(8);
        item.setCantidad(2);
        item.setPrecioUnitario(new BigDecimal("3759800.00"));
        pedido.agregarItem(item);

        when(pedidoRepository.findById(55L)).thenReturn(Optional.of(pedido));
        when(varianteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(variante));
        when(pedidoRepository.saveAndFlush(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = service.cambiarEstado(55L, EstadoPedido.CANCELADO_EXPIRADO);

        assertEquals(EstadoPedido.CANCELADO_EXPIRADO, respuesta.estado());
        assertEquals(5, variante.getStock());
    }

    @Test
    void cambiarEstado_impideReactivarPedidoCanceladoExpirado() {
        Usuario usuario = crearUsuario();
        Pedido pedido = new Pedido();
        ReflectionTestUtils.setField(pedido, "id", 56L);
        pedido.setUsuario(usuario);
        pedido.setEstado(EstadoPedido.CANCELADO_EXPIRADO);

        when(pedidoRepository.findById(56L)).thenReturn(Optional.of(pedido));

        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.cambiarEstado(56L, EstadoPedido.PAGADO));

        assertEquals("PEDIDO_CANCELADO", ex.getCode());
        verify(pedidoRepository, never()).saveAndFlush(any());
    }

    @Test
    void expirarPendientesVencidos_cancelaOrdenesYLiberaStock() {
        Usuario usuario = crearUsuario();
        ProductoVariante variante = crearVariante(2L, new BigDecimal("3759800.00"), 1);

        Pedido vencido = new Pedido();
        ReflectionTestUtils.setField(vencido, "id", 57L);
        vencido.setUsuario(usuario);
        vencido.setEstado(EstadoPedido.PENDIENTE_PAGO);
        vencido.setExpiraEn(OffsetDateTime.now().minusHours(2));

        ItemPedido item = new ItemPedido();
        item.setVariante(variante);
        item.setCantidad(1);
        vencido.agregarItem(item);

        when(pedidoRepository.findByEstadoAndExpiraEnBefore(eq(EstadoPedido.PENDIENTE_PAGO), any()))
                .thenReturn(List.of(vencido));
        when(varianteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(variante));

        var resultado = service.expirarPendientesVencidos();

        assertEquals(1, resultado.pedidosExpirados());
        assertEquals(EstadoPedido.CANCELADO_EXPIRADO, vencido.getEstado());
        assertEquals(2, variante.getStock());
    }

    @Test
    void obtenerResumenAdmin_retornaTotalesKpiCorrectos() {
        when(pedidoRepository.count()).thenReturn(15L);
        when(pedidoRepository.countByEstado(EstadoPedido.PENDIENTE_PAGO)).thenReturn(4L);
        when(pedidoRepository.countByEstadoIn(List.of(
                EstadoPedido.PAGADO, EstadoPedido.VERIFICADO, EstadoPedido.COMPLETADO))).thenReturn(6L);
        when(pedidoRepository.countByEstadoIn(List.of(
                EstadoPedido.EN_PREPARACION, EstadoPedido.ENVIADO))).thenReturn(3L);
        when(pedidoRepository.countByEstado(EstadoPedido.CANCELADO_EXPIRADO)).thenReturn(2L);
        when(pedidoRepository.sumarIngresosTotales(anyList())).thenReturn(new BigDecimal("18500000.00"));

        var resumen = service.obtenerResumenAdmin();

        assertEquals(15L, resumen.totalPedidos());
        assertEquals(4L, resumen.pendientesPago());
        assertEquals(6L, resumen.pagadosVerificados());
        assertEquals(3L, resumen.enProcesoEnviados());
        assertEquals(2L, resumen.canceladosExpirados());
        assertEquals(new BigDecimal("18500000.00"), resumen.ingresosConfirmados());
    }
}
