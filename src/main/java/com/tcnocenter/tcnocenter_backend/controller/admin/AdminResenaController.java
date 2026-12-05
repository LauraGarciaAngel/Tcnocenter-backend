package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.request.ResenaRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.ResenaResponse;
import com.tcnocenter.tcnocenter_backend.model.enums.EstadoResena;
import com.tcnocenter.tcnocenter_backend.service.ResenaService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.Locale;
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/resenas")
public class AdminResenaController {
    private final ResenaService resenas;

    public AdminResenaController(ResenaService resenas) {
        this.resenas = resenas;
    }

    @PatchMapping("/{id}/estado")
    public ResenaResponse cambiarEstado(@PathVariable Long id,
                                        @Valid @RequestBody ResenaRequest.CambioEstado solicitud) {
        return resenas.cambiarEstado(id, EstadoResena.valueOf(solicitud.estado().toUpperCase(Locale.ROOT)));
    }
}

