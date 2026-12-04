package com.tcnocenter.tcnocenter_backend.controller;

import com.tcnocenter.tcnocenter_backend.dto.request.ActualizarPerfilRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AuthResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.UsuarioResponse;
import com.tcnocenter.tcnocenter_backend.service.UsuarioPerfilService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios/perfil")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioPerfilController {

    private final UsuarioPerfilService perfilService;

    public UsuarioPerfilController(UsuarioPerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public UsuarioResponse obtenerPerfil(Principal principal) {
        return perfilService.obtenerPerfil(principal.getName());
    }

    @PutMapping
    public AuthResponse actualizarPerfil(Principal principal,
                                         @Valid @RequestBody ActualizarPerfilRequest solicitud) {
        return perfilService.actualizarPerfil(principal.getName(), solicitud);
    }
}
