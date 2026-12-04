package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoFiltroRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.ProductoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoDetalleResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoResumenResponse;
import org.springframework.data.domain.Pageable;

public interface ProductoService {
    PageResponse<ProductoResumenResponse> listarCatalogo(ProductoFiltroRequest filtro, Pageable pageable);
    ProductoDetalleResponse obtenerDetalle(Long id);
    ProductoDetalleResponse crear(ProductoRequest request);
    ProductoDetalleResponse actualizar(Long id, ProductoRequest request);
    ProductoDetalleResponse cambiarEstado(Long id, boolean estado);
    void eliminar(Long id);
}
