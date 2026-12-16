package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoFiltroRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.ProductoRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.VarianteRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoAdminResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoDetalleResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoResumenResponse;
import com.tcnocenter.tcnocenter_backend.exception.ReglaNegocioException;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.mapper.ProductoMapper;
import com.tcnocenter.tcnocenter_backend.model.entity.*;
import com.tcnocenter.tcnocenter_backend.repository.*;
import com.tcnocenter.tcnocenter_backend.service.ProductoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final ResenaRepository resenaRepository;
    private final MarcaRepository marcaRepository;
    private final CategoriaRepository categoriaRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final ColorRepository colorRepository;
    private final ProductoMapper productoMapper;

    public ProductoServiceImpl(ProductoRepository productoRepository,
                               ResenaRepository resenaRepository,
                               MarcaRepository marcaRepository,
                               CategoriaRepository categoriaRepository,
                               EtiquetaRepository etiquetaRepository,
                               ColorRepository colorRepository,
                               ProductoMapper productoMapper) {
        this.productoRepository = productoRepository;
        this.resenaRepository = resenaRepository;
        this.marcaRepository = marcaRepository;
        this.categoriaRepository = categoriaRepository;
        this.etiquetaRepository = etiquetaRepository;
        this.colorRepository = colorRepository;
        this.productoMapper = productoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductoResumenResponse> listarCatalogo(ProductoFiltroRequest filtro, Pageable pageable) {
        Page<Producto> page = productoRepository.findAll(
                ProductoSpecifications.conFiltrosPublicos(filtro), pageable);
        page.getContent().forEach(p -> {
            p.getMarca().getNombre();
            p.getCategoria().getNombre();
            if (p.getEtiqueta() != null) p.getEtiqueta().getNombre();
            p.getVariantes().forEach(v -> {
                if (v.getColor() != null) v.getColor().getNombre();
            });
        });
        List<Long> ids = page.getContent().stream().map(Producto::getId).toList();
        Map<Long, ResenaRepository.ResumenValoracion> valoraciones = ids.isEmpty()
                ? Map.of()
                : resenaRepository.resumenPublicadasPorProductoIds(ids).stream()
                        .collect(Collectors.toMap(
                                ResenaRepository.ResumenValoracion::getProductoId,
                                Function.identity()));

        return PageResponse.from(page.map(producto -> {
            ResenaRepository.ResumenValoracion valoracion = valoraciones.get(producto.getId());
            BigDecimal rating = valoracion != null ? valoracion.getRating() : BigDecimal.ZERO;
            Long reviews = valoracion != null ? valoracion.getReviews() : 0L;
            return productoMapper.toResumen(producto, rating, reviews);
        }));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDetalleResponse obtenerDetalle(Long id) {
        Producto producto = productoRepository.findDetalleByIdAndEstadoTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
        return productoMapper.toDetalle(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductoAdminResponse> listarAdmin(Pageable pageable) {
        Page<Producto> pagina = productoRepository.findAll(pageable);
        Page<ProductoAdminResponse> productos = pagina.map(producto ->
                productoMapper.toAdminResponse(
                        productoRepository.findAdminDetalleById(producto.getId()).orElse(producto)
                ));
        return PageResponse.from(productos);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoAdminResponse obtenerDetalleAdmin(Long id) {
        Producto producto = productoRepository.findAdminDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
        return productoMapper.toAdminResponse(producto);
    }

    @Override
    @Transactional
    public ProductoAdminResponse crear(ProductoRequest request) {
        Producto producto = new Producto();
        mapearProducto(producto, request);
        if (request.variantes() != null) {
            for (VarianteRequest variante : request.variantes()) {
                producto.agregarVariante(mapearVariante(new ProductoVariante(), variante));
            }
        }

        Producto guardado = productoRepository.saveAndFlush(producto);
        return productoRepository.findAdminDetalleById(guardado.getId())
                .map(productoMapper::toAdminResponse)
                .orElseGet(() -> productoMapper.toAdminResponse(guardado));
    }

    @Override
    @Transactional
    public ProductoAdminResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
        mapearProducto(producto, request);

        if (request.variantes() != null) {
            actualizarVariantes(producto, request.variantes());
        }

        productoRepository.saveAndFlush(producto);
        return obtenerDetalleAdmin(id);
    }

    @Override
    @Transactional
    public ProductoAdminResponse cambiarEstado(Long id, boolean estado) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
        producto.setEstado(estado);
        productoRepository.saveAndFlush(producto);
        return obtenerDetalleAdmin(id);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            producto.setEstado(false);
            productoRepository.save(producto);
        }
    }

    private void actualizarVariantes(Producto producto, List<VarianteRequest> solicitudes) {
        List<ProductoVariante> existentes = new ArrayList<>(producto.getVariantes());
        Set<Long> idsActualizados = new HashSet<>();

        for (VarianteRequest solicitud : solicitudes) {
            if (solicitud.id() == null) {
                producto.agregarVariante(mapearVariante(new ProductoVariante(), solicitud));
                continue;
            }

            if (!idsActualizados.add(solicitud.id())) {
                throw new ReglaNegocioException(
                        "VARIANTE_DUPLICADA",
                        "La variante " + solicitud.id() + " aparece más de una vez"
                );
            }

            ProductoVariante existente = existentes.stream()
                    .filter(variante -> solicitud.id().equals(variante.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Variante del producto", solicitud.id()));

            mapearVariante(existente, solicitud);
        }

        for (ProductoVariante existente : existentes) {
            if (!idsActualizados.contains(existente.getId())) {
                existente.setEstado(false);
            }
        }
    }

    private void mapearProducto(Producto producto, ProductoRequest request) {
        Marca marca = marcaRepository.findById(request.idMarca())
                .orElseThrow(() -> new RecursoNoEncontradoException("Marca", request.idMarca()));
        Categoria categoria = categoriaRepository.findById(request.idCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", request.idCategoria()));

        producto.setMarca(marca);
        producto.setCategoria(categoria);
        producto.setNombre(request.nombre());
        producto.setModelo(request.modelo());
        producto.setSku(normalizarSku(request.sku()));
        producto.setDescripcion(request.descripcion());
        producto.setCamara(request.camara());
        producto.setOs(request.os());
        producto.setPantalla(request.pantalla());
        producto.setProductoUrl(request.productoUrl());
        if (request.estado() != null) {
            producto.setEstado(request.estado());
        }

        if (request.idEtiqueta() != null) {
            Etiqueta etiqueta = etiquetaRepository.findById(request.idEtiqueta())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Etiqueta", request.idEtiqueta()));
            producto.setEtiqueta(etiqueta);
        } else {
            producto.setEtiqueta(null);
        }
    }

    private ProductoVariante mapearVariante(ProductoVariante variante, VarianteRequest request) {
        Color color = colorRepository.findById(request.idColor())
                .orElseThrow(() -> new RecursoNoEncontradoException("Color", request.idColor()));
        variante.setColor(color);
        variante.setAlmacenamiento(request.almacenamiento());
        variante.setRam(request.ram());
        variante.setSkuVariante(normalizarSku(request.skuVariante()));
        variante.setPrecio(request.precio());
        variante.setPrecioAnterior(request.precioAnterior());
        variante.setImagenUrl(request.imagenUrl());
        variante.setStock(request.stock() != null ? request.stock() : 0);
        variante.setEstado(request.estado() != null ? request.estado() : true);
        return variante;
    }

    private String normalizarSku(String sku) {
        return sku == null || sku.isBlank() ? null : sku.trim();
    }
}
