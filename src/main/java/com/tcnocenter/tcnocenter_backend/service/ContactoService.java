package com.tcnocenter.tcnocenter_backend.service;

import com.tcnocenter.tcnocenter_backend.dto.request.ContactoRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.ContactoResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ContactoService {
    ContactoResponse crear(ContactoRequest solicitud);
    PageResponse<ContactoResponse> listar(Pageable pagina);
    ContactoResponse marcarLeido(Long id);
}

