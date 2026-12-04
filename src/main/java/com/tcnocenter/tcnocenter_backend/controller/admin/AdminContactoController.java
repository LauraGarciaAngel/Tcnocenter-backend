package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.response.ContactoResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.service.ContactoService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/contacto")
public class AdminContactoController {
    private final ContactoService contacto;

    public AdminContactoController(ContactoService contacto) {
        this.contacto = contacto;
    }

    @GetMapping
    public PageResponse<ContactoResponse> listar(
            @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pagina) {
        return contacto.listar(pagina);
    }

    @PatchMapping("/{id}/leido")
    public ContactoResponse marcarLeido(@PathVariable Long id) {
        return contacto.marcarLeido(id);
    }
}

