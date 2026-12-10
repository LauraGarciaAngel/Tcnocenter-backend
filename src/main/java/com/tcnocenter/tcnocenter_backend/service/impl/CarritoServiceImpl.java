package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarCantidadRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.CarritoItemRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.CarritoItemResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.CarritoFusionResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.CarritoResponse;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.exception.StockInsuficienteException;
import com.tcnocenter.tcnocenter_backend.model.entity.Carrito;
import com.tcnocenter.tcnocenter_backend.model.entity.ItemCarrito;
import com.tcnocenter.tcnocenter_backend.model.entity.ProductoVariante;
import com.tcnocenter.tcnocenter_backend.model.entity.Usuario;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoCarrito;
import com.tcnocenter.tcnocenter_backend.repository.CarritoRepository;
import com.tcnocenter.tcnocenter_backend.repository.ItemCarritoRepository;
import com.tcnocenter.tcnocenter_backend.repository.ProductoVarianteRepository;
import com.tcnocenter.tcnocenter_backend.repository.UsuarioRepository;
import com.tcnocenter.tcnocenter_backend.service.CarritoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class CarritoServiceImpl implements CarritoService {

    public static final int MAX_UNIDADES_CARRITO = 2;

    private final CarritoRepository carritoRepository;
    private final ItemCarritoRepository itemCarritoRepository;
    private final ProductoVarianteRepository varianteRepository;
    private final UsuarioRepository usuarioRepository;

    public CarritoServiceImpl(CarritoRepository carritoRepository,
                              ItemCarritoRepository itemCarritoRepository,
                              ProductoVarianteRepository varianteRepository,
                              UsuarioRepository usuarioRepository) {
        this.carritoRepository = carritoRepository;
        this.itemCarritoRepository = itemCarritoRepository;
        this.varianteRepository = varianteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public CarritoResponse crearCarritoInvitado() {
        Carrito carrito = new Carrito();
        carrito.setTokenInvitado(UUID.randomUUID());
        return toResponse(carritoRepository.save(carrito));
    }

    @Override
    @Transactional
    public CarritoResponse obtenerActual(Long usuarioId, UUID tokenInvitado) {
        return toResponse(obtenerOCrearCarrito(usuarioId, tokenInvitado));
    }

    @Override
    @Transactional
    public CarritoResponse agregarItem(Long usuarioId, UUID tokenInvitado, CarritoItemRequest request) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId, tokenInvitado);
        long unidadesActuales = carrito.getItems().stream()
                .mapToLong(ItemCarrito::getCantidad)
                .sum();
        if (unidadesActuales + request.cantidad() > MAX_UNIDADES_CARRITO) {
            throw new ReglaNegocioException("LIMITE_CARRITO_EXCEDIDO",
                    "Solo puedes llevar máximo " + MAX_UNIDADES_CARRITO + " unidades por pedido");
        }

        ProductoVariante variante = obtenerVarianteDisponible(request.productoVarianteId());
        ItemCarrito item = itemCarritoRepository
                .findByCarrito_IdAndVariante_Id(carrito.getId(), variante.getId())
                .orElseGet(() -> {
                    ItemCarrito nuevo = new ItemCarrito();
                    nuevo.setVariante(variante);
                    nuevo.setCantidad(0);
                    nuevo.setPrecioUnitario(variante.getPrecio());
                    carrito.agregarItem(nuevo);
                    return nuevo;
                });

        long cantidadFinal = (long) item.getCantidad() + request.cantidad();
        validarStock(variante, cantidadFinal);
        item.setCantidad((int) cantidadFinal);
        item.setPrecioUnitario(variante.getPrecio());
        carrito.marcarActualizado();
        itemCarritoRepository.save(item);
        return toResponse(recargarCarrito(carrito.getId()));
    }

    @Override
    @Transactional
    public CarritoResponse actualizarCantidad(Long usuarioId, UUID tokenInvitado, Long itemId,
                                               ActualizarCantidadRequest request) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId, tokenInvitado);
        ItemCarrito item = itemCarritoRepository.findByIdAndCarrito_Id(itemId, carrito.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Ítem de carrito no encontrado: " + itemId));
        long otrasUnidades = carrito.getItems().stream()
                .filter(i -> !i.getId().equals(item.getId()))
                .mapToLong(ItemCarrito::getCantidad)
                .sum();
        if (otrasUnidades + request.cantidad() > MAX_UNIDADES_CARRITO) {
            throw new ReglaNegocioException("LIMITE_CARRITO_EXCEDIDO",
                    "Solo puedes llevar máximo " + MAX_UNIDADES_CARRITO + " unidades por pedido");
        }
        ProductoVariante variante = obtenerVarianteDisponible(item.getVariante().getId());
        validarStock(variante, request.cantidad());
        item.setCantidad(request.cantidad());
        item.setPrecioUnitario(variante.getPrecio());
        carrito.marcarActualizado();
        return toResponse(recargarCarrito(carrito.getId()));
    }

    @Override
    @Transactional
    public CarritoResponse eliminarItem(Long usuarioId, UUID tokenInvitado, Long itemId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId, tokenInvitado);
        ItemCarrito item = itemCarritoRepository.findByIdAndCarrito_Id(itemId, carrito.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Ítem de carrito no encontrado: " + itemId));
        carrito.quitarItem(item);
        return toResponse(recargarCarrito(carrito.getId()));
    }

    @Override
    @Transactional
    public void vaciar(Long usuarioId, UUID tokenInvitado) {
        Carrito carrito = obtenerCarrito(usuarioId, tokenInvitado);
        carritoRepository.delete(carrito);
    }

    @Override
    @Transactional
    public CarritoFusionResponse fusionar(Long usuarioId, UUID tokenInvitado) {
        if (usuarioId == null) {
            throw new ReglaNegocioException("USUARIO_REQUERIDO", "Se requiere un usuario autenticado para fusionar el carrito");
        }
        if (tokenInvitado == null) {
            throw new ReglaNegocioException("TOKEN_CARRITO_REQUERIDO", "Se requiere X-Carrito-Token para fusionar el carrito");
        }

        Usuario usuario = obtenerUsuario(usuarioId);
        Carrito invitado = carritoRepository.findByTokenInvitadoAndEstado(tokenInvitado, EstadoCarrito.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito invitado no encontrado"));
        Carrito destino = carritoRepository.findByUsuario_IdAndEstado(usuarioId, EstadoCarrito.ACTIVO)
                .orElseGet(() -> {
                    Carrito nuevo = new Carrito();
                    nuevo.setUsuario(usuario);
                    return carritoRepository.save(nuevo);
                });

        long totalCombinado = destino.getItems().stream().mapToLong(ItemCarrito::getCantidad).sum()
                + invitado.getItems().stream().mapToLong(ItemCarrito::getCantidad).sum();
        if (totalCombinado > MAX_UNIDADES_CARRITO) {
            invitado.getItems().clear();
            invitado.setEstado(EstadoCarrito.CONVERTIDO);
            carritoRepository.save(invitado);
            return new CarritoFusionResponse(toResponse(recargarCarrito(destino.getId())), true);
        }

        for (ItemCarrito itemInvitado : invitado.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getVariante().getId()))
                .toList()) {
            ProductoVariante variante = obtenerVarianteDisponible(itemInvitado.getVariante().getId());
            ItemCarrito itemDestino = itemCarritoRepository
                    .findByCarrito_IdAndVariante_Id(destino.getId(), variante.getId())
                    .orElseGet(() -> {
                        ItemCarrito nuevo = new ItemCarrito();
                        nuevo.setVariante(variante);
                        nuevo.setCantidad(0);
                        nuevo.setPrecioUnitario(variante.getPrecio());
                        destino.agregarItem(nuevo);
                        return nuevo;
                    });
            long cantidadFinal = (long) itemDestino.getCantidad() + itemInvitado.getCantidad();
            validarStock(variante, cantidadFinal);
            itemDestino.setCantidad((int) cantidadFinal);
            itemDestino.setPrecioUnitario(variante.getPrecio());
            destino.marcarActualizado();
        }

        invitado.getItems().clear();
        invitado.setEstado(EstadoCarrito.CONVERTIDO);
        carritoRepository.save(destino);
        carritoRepository.save(invitado);
        return new CarritoFusionResponse(toResponse(recargarCarrito(destino.getId())), false);
    }

    private Carrito obtenerOCrearCarrito(Long usuarioId, UUID tokenInvitado) {
        if (usuarioId != null) {
            Usuario usuario = obtenerUsuario(usuarioId);
            return carritoRepository.findByUsuario_IdAndEstado(usuarioId, EstadoCarrito.ACTIVO)
                    .orElseGet(() -> {
                        Carrito nuevo = new Carrito();
                        nuevo.setUsuario(usuario);
                        return carritoRepository.save(nuevo);
                    });
        }
        if (tokenInvitado == null) {
            throw new ReglaNegocioException("IDENTIFICADOR_CARRITO_REQUERIDO",
                    "Se requiere X-Carrito-Token o autenticación de usuario");
        }
        return carritoRepository.findByTokenInvitadoAndEstado(tokenInvitado, EstadoCarrito.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito invitado no encontrado"));
    }

    private Carrito obtenerCarrito(Long usuarioId, UUID tokenInvitado) {
        if (usuarioId != null) {
            return carritoRepository.findByUsuario_IdAndEstado(usuarioId, EstadoCarrito.ACTIVO)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Carrito activo no encontrado"));
        }
        if (tokenInvitado == null) {
            throw new ReglaNegocioException("IDENTIFICADOR_CARRITO_REQUERIDO",
                    "Se requiere X-Carrito-Token o autenticación de usuario");
        }
        return carritoRepository.findByTokenInvitadoAndEstado(tokenInvitado, EstadoCarrito.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito invitado no encontrado"));
    }

    private Usuario obtenerUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId));
        if (!Boolean.TRUE.equals(usuario.getEstado())) {
            throw new ReglaNegocioException("USUARIO_INACTIVO", "El usuario no está activo");
        }
        return usuario;
    }

    private ProductoVariante obtenerVarianteDisponible(Long varianteId) {
        ProductoVariante variante = varianteRepository.findById(varianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Variante no encontrada: " + varianteId));
        if (!Boolean.TRUE.equals(variante.getEstado())
                || !Boolean.TRUE.equals(variante.getProducto().getEstado())) {
            throw new RecursoNoEncontradoException("Variante no disponible: " + varianteId);
        }
        return variante;
    }

    private void validarStock(ProductoVariante variante, long cantidad) {
        if (cantidad > variante.getStock()) {
            throw new StockInsuficienteException("Stock insuficiente para la variante "
                    + variante.getId() + ". Disponible: " + variante.getStock()
                    + ", solicitado: " + cantidad);
        }
    }

    private Carrito recargarCarrito(Long carritoId) {
        return carritoRepository.findById(carritoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Carrito no encontrado: " + carritoId));
    }

    private CarritoResponse toResponse(Carrito carrito) {
        List<CarritoItemResponse> items = carrito.getItems().stream()
                .map(item -> {
                    ProductoVariante variante = item.getVariante();
                    BigDecimal subtotal = item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad()));
                    return new CarritoItemResponse(
                            item.getId(),
                            variante.getId(),
                            variante.getProducto().getNombre(),
                            variante.getSkuVariante(),
                            variante.getColor().getNombre(),
                            variante.getAlmacenamiento(),
                            variante.getRam(),
                            item.getCantidad(),
                            item.getPrecioUnitario(),
                            subtotal,
                            variante.getStock()
                    );
                })
                .toList();
        BigDecimal subtotal = items.stream().map(CarritoItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CarritoResponse(carrito.getId(), carrito.getEstado(), carrito.getTokenInvitado(),
                items, subtotal, subtotal);
    }
}
