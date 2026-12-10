package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.ProductoFiltroRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.ProductoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoAdminResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoDetalleResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.ProductoResumenResponse;
import org.springframework.data.domain.Pageable;

public interface ProductoService {
    PageResponse<ProductoResumenResponse> listarCatalogo(ProductoFiltroRequest filtro, Pageable pageable);
    ProductoDetalleResponse obtenerDetalle(Long id);
    PageResponse<ProductoAdminResponse> listarAdmin(Pageable pageable);
    ProductoAdminResponse obtenerDetalleAdmin(Long id);
    ProductoAdminResponse crear(ProductoRequest request);
    ProductoAdminResponse actualizar(Long id, ProductoRequest request);
    ProductoAdminResponse cambiarEstado(Long id, boolean estado);
    void eliminar(Long id);
}