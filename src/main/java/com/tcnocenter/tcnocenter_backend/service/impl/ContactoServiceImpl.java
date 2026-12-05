package com.tcnocenter.tcnocenter_backend.service.impl;

import com.tcnocenter.tcnocenter_backend.dto.request.ContactoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.ContactoResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.exception.RecursoNoEncontradoException;
import com.tcnocenter.tcnocenter_backend.model.entity.MensajeContacto;
import com.tcnocenter.tcnocenter_backend.repository.MensajeContactoRepository;
import com.tcnocenter.tcnocenter_backend.service.ContactoService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactoServiceImpl implements ContactoService {
    private final MensajeContactoRepository repositorio;

    public ContactoServiceImpl(MensajeContactoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public ContactoResponse crear(ContactoRequest solicitud) {
        var mensaje = new MensajeContacto(solicitud.nombre(), solicitud.correo(), solicitud.telefono(),
                solicitud.motivo(), solicitud.mensaje());
        return ContactoResponse.from(repositorio.save(mensaje));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ContactoResponse> listar(Pageable pagina) {
        return PageResponse.from(repositorio.findAll(pagina).map(ContactoResponse::from));
    }

    @Override
    @Transactional
    public ContactoResponse marcarLeido(Long id) {
        var mensaje = repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje de contacto", id));
        mensaje.marcarLeido();
        return ContactoResponse.from(mensaje);
    }
}
