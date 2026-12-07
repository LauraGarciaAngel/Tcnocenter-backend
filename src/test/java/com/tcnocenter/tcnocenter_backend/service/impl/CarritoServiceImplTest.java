package com.tcnocenter.tcnocenter_backend.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarCantidadRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.CarritoItemRequest;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.model.entity.*;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import com.tcnocenter.tcnocenter_backend.repository.*;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CarritoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private ItemCarritoRepository itemCarritoRepository;

    @Mock
    private ProductoVarianteRepository varianteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CarritoServiceImpl service;

    private ProductoVariante crearVariante(Long id, BigDecimal precio, int stock) {
        Producto producto = new Producto();
        ReflectionTestUtils.setField(producto, "id", 1L);
        producto.setNombre("Samsung Galaxy S24 Ultra");
        producto.setEstado(true);

        Color color = new Color();
        color.setNombre("Negro");

        ProductoVariante variante = new ProductoVariante();
        ReflectionTestUtils.setField(variante, "id", id);
        variante.setProducto(producto);
        variante.setColor(color);
        variante.setAlmacenamiento(256);
        variante.setRam(12);
        variante.setSkuVariante("SM-S928B-256-12-NEG");
        variante.setPrecio(precio);
        variante.setStock(stock);
        variante.setEstado(true);
        return variante;
    }

    private Carrito crearCarritoConUnidades(UUID token, ProductoVariante variante, int cantidad) {
        Carrito carrito = new Carrito();
        ReflectionTestUtils.setField(carrito, "id", 10L);
        carrito.setTokenInvitado(token);
        carrito.setEstado(EstadoCarrito.ACTIVO);

        if (cantidad > 0) {
            ItemCarrito item = new ItemCarrito();
            ReflectionTestUtils.setField(item, "id", 100L);
            item.setVariante(variante);
            item.setCantidad(cantidad);
            item.setPrecioUnitario(variante.getPrecio());
            carrito.agregarItem(item);
        }
        return carrito;
    }

    @Test
    void agregarItem_bloqueaTerceraUnidadConReglaNegocio() {
        UUID token = UUID.randomUUID();
        ProductoVariante variante = crearVariante(1L, new BigDecimal("4500000"), 10);
        Carrito carrito = crearCarritoConUnidades(token, variante, 2);

        when(carritoRepository.findByTokenInvitadoAndEstado(token, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));

        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.agregarItem(null, token, new CarritoItemRequest(1L, 1)));

        assertEquals("LIMITE_CARRITO_EXCEDIDO", ex.getCode());
        verify(itemCarritoRepository, never()).save(any());
    }

    @Test
    void actualizarCantidad_bloqueaSiSuperaDosUnidades() {
        UUID token = UUID.randomUUID();
        ProductoVariante variante = crearVariante(1L, new BigDecimal("4500000"), 10);
        Carrito carrito = crearCarritoConUnidades(token, variante, 1);
        ItemCarrito item = carrito.getItems().get(0);

        when(carritoRepository.findByTokenInvitadoAndEstado(token, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));
        when(itemCarritoRepository.findByIdAndCarrito_Id(100L, 10L))
                .thenReturn(Optional.of(item));

        var ex = assertThrows(ReglaNegocioException.class,
                () -> service.actualizarCantidad(null, token, 100L, new ActualizarCantidadRequest(3)));

        assertEquals("LIMITE_CARRITO_EXCEDIDO", ex.getCode());
    }

    @Test
    void agregarItem_permiteHastaDosUnidades() {
        UUID token = UUID.randomUUID();
        ProductoVariante variante = crearVariante(1L, new BigDecimal("4500000"), 10);
        Carrito carrito = crearCarritoConUnidades(token, variante, 1);
        ItemCarrito item = carrito.getItems().get(0);

        when(carritoRepository.findByTokenInvitadoAndEstado(token, EstadoCarrito.ACTIVO))
                .thenReturn(Optional.of(carrito));
        when(varianteRepository.findById(1L)).thenReturn(Optional.of(variante));
        when(itemCarritoRepository.findByCarrito_IdAndVariante_Id(10L, 1L)).thenReturn(Optional.of(item));
        when(carritoRepository.findById(10L)).thenReturn(Optional.of(carrito));

        var res = service.agregarItem(null, token, new CarritoItemRequest(1L, 1));

        assertEquals(1, res.items().size());
        assertEquals(2, res.items().get(0).cantidad());
        assertEquals(new BigDecimal("9000000"), res.total());
    }
}
