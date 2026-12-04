package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.ResenaRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.*;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.model.entity.Resena;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoResena;
import com.tcnocenter.tcnocenter_backend.repository.*;
import com.tcnocenter.tcnocenter_backend.service.ResenaService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResenaServiceImpl implements ResenaService {
    private final ResenaRepository resenas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public ResenaServiceImpl(ResenaRepository resenas, ProductoRepository productos, UsuarioRepository usuarios) {
        this.resenas = resenas;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ResenaResponse> listarPublicadas(Long idProducto, Pageable pagina) {
        if (!productos.existsById(idProducto)) {
            throw new RecursoNoEncontradoException("Producto", idProducto);
        }
        return PageResponse.from(resenas.findByProductoIdAndEstado(idProducto, EstadoResena.PUBLICADA, pagina)
                .map(ResenaResponse::from));
    }

    @Override
    @Transactional
    public ResenaResponse crear(Long idProducto, String correo, ResenaRequest solicitud) {
        var producto = productos.findById(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", idProducto));
        var usuario = usuarios.findByCorreoElectronicoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        var resena = new Resena(usuario, producto, solicitud.comentario(), solicitud.puntuacion());
        return ResenaResponse.from(resenas.saveAndFlush(resena));
    }

    @Override
    @Transactional
    public ResenaResponse cambiarEstado(Long id, EstadoResena estado) {
        var resena = resenas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Reseña", id));
        resena.setEstado(estado);
        return ResenaResponse.from(resena);
    }
}
