package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.request.ResenaRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.*;
import com.tcnocenter.tcnocenter_backend.service.ResenaService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.security.Principal;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos/{id}/resenas")
public class ResenaController {
    private final ResenaService resenas;

    public ResenaController(ResenaService resenas) {
        this.resenas = resenas;
    }

    @GetMapping
    public PageResponse<ResenaResponse> listar(@PathVariable Long id,
                                               @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pagina) {
        return resenas.listarPublicadas(id, pagina);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ResenaResponse> crear(@PathVariable Long id, Principal autor,
                                                @Valid @RequestBody ResenaRequest solicitud) {
        if (autor == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(resenas.crear(id, autor.getName(), solicitud));
    }
}


