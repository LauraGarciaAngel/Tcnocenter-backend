package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoFiltroRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.ProductoRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.VarianteRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoDetalleResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoResumenResponse;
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

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final MarcaRepository marcaRepository;
    private final CategoriaRepository categoriaRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final ColorRepository colorRepository;
    private final ProductoMapper productoMapper;

    public ProductoServiceImpl(ProductoRepository productoRepository,
                               MarcaRepository marcaRepository,
                               CategoriaRepository categoriaRepository,
                               EtiquetaRepository etiquetaRepository,
                               ColorRepository colorRepository,
                               ProductoMapper productoMapper) {
        this.productoRepository = productoRepository;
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
        // Forzar carga de relaciones necesarias para el resumen
        page.getContent().forEach(p -> {
            p.getMarca().getNombre();
            p.getCategoria().getNombre();
            if (p.getEtiqueta() != null) p.getEtiqueta().getNombre();
            p.getVariantes().forEach(v -> {
                if (v.getColor() != null) v.getColor().getNombre();
            });
        });
        return PageResponse.from(page.map(productoMapper::toResumen));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDetalleResponse obtenerDetalle(Long id) {
        Producto producto = productoRepository.findDetalleByIdAndEstadoTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
        return productoMapper.toDetalle(producto);
    }

    @Override
    @Transactional
    public ProductoDetalleResponse crear(ProductoRequest request) {
        Producto producto = new Producto();
        mapearProducto(producto, request);
        if (request.variantes() != null) {
            for (VarianteRequest vr : request.variantes()) {
                producto.agregarVariante(mapearVariante(new ProductoVariante(), vr));
            }
        }
        Producto guardado = productoRepository.save(producto);
        return productoMapper.toDetalle(
                productoRepository.findDetalleByIdAndEstadoTrue(guardado.getId()).orElse(guardado));
    }

    @Override
    @Transactional
    public ProductoDetalleResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
        mapearProducto(producto, request);

        if (request.variantes() != null) {
            // Estrategia simple: reemplazar variantes (orphanRemoval limpia las viejas)
            producto.getVariantes().clear();
            for (VarianteRequest vr : request.variantes()) {
                producto.agregarVariante(mapearVariante(new ProductoVariante(), vr));
            }
        }

        productoRepository.save(producto);
        return productoMapper.toDetalle(
                productoRepository.findDetalleByIdAndEstadoTrue(id)
                        .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id)));
    }

    @Override
    @Transactional
    public ProductoDetalleResponse cambiarEstado(Long id, boolean estado) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
        producto.setEstado(estado);
        productoRepository.save(producto);
        return productoMapper.toDetalle(
                productoRepository.findById(id).orElse(producto));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            // Si tiene historial (items_pedidos, etc.), desactivar en lugar de fallar
            producto.setEstado(false);
            productoRepository.save(producto);
        }
    }

    private void mapearProducto(Producto producto, ProductoRequest request) {
        Marca marca = marcaRepository.findById(request.idMarca())
                .orElseThrow(() -> new RecursoNoEncontradoException("Marca no encontrada: " + request.idMarca()));
        Categoria categoria = categoriaRepository.findById(request.idCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + request.idCategoria()));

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
                    .orElseThrow(() -> new RecursoNoEncontradoException("Etiqueta no encontrada: " + request.idEtiqueta()));
            producto.setEtiqueta(etiqueta);
        } else {
            producto.setEtiqueta(null);
        }
    }

    private ProductoVariante mapearVariante(ProductoVariante variante, VarianteRequest request) {
        Color color = colorRepository.findById(request.idColor())
                .orElseThrow(() -> new RecursoNoEncontradoException("Color no encontrado: " + request.idColor()));
        variante.setColor(color);
        variante.setAlmacenamiento(request.almacenamiento());
        variante.setRam(request.ram());
        variante.setSkuVariante(normalizarSku(request.skuVariante()));
        variante.setPrecio(request.precio());
        variante.setPrecioAnterior(request.precioAnterior());
        // descuento es columna generada: no se escribe
        variante.setImagenUrl(request.imagenUrl());
        variante.setStock(request.stock() != null ? request.stock() : 0);
        variante.setEstado(request.estado() != null ? request.estado() : true);
        return variante;
    }

    /** sku y skuVariante vacíos se guardan como null (regla de negocio). */
    private String normalizarSku(String sku) {
        if (sku == null || sku.isBlank()) {
            return null;
        }
        return sku.trim();
    }
}
