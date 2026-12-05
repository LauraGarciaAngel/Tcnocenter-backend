package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.request.AdminActualizarUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.AdminCrearUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.request.CambioEstadoUsuarioRequest;
import com.tcnocenter.tcnocenter_backend.dto.response.AdminUsuariosResumenResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.PageResponse;
import com.tcnocenter.tcnocenter_backend.dto.response.UsuarioResponse;
import com.tcnocenter.tcnocenter_backend.service.AdminUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/usuarios")
@Tag(name = "Admin Usuarios", description = "Gestión de clientes y usuarios (administración)")
public class AdminUsuarioController {

    private final AdminUsuarioService adminUsuarioService;

    public AdminUsuarioController(AdminUsuarioService adminUsuarioService) {
        this.adminUsuarioService = adminUsuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios y clientes con filtros y paginación")
    public PageResponse<UsuarioResponse> listar(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "rol", required = false) String rol,
            @RequestParam(name = "estado", required = false) Boolean estado,
            @PageableDefault(size = 10, sort = "creadoEn", direction = Sort.Direction.DESC) Pageable pageable) {
        return adminUsuarioService.listar(q, rol, estado, pageable);
    }

    @GetMapping("/resumen")
    @Operation(summary = "Obtener métricas de resumen de usuarios")
    public AdminUsuariosResumenResponse obtenerResumen() {
        return adminUsuarioService.obtenerResumen();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar detalle de un usuario por ID")
    public UsuarioResponse obtenerPorId(@PathVariable Long id) {
        return adminUsuarioService.obtenerPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un nuevo usuario o cliente")
    public UsuarioResponse crear(@Valid @RequestBody AdminCrearUsuarioRequest solicitud) {
        return adminUsuarioService.crear(solicitud);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos, rol o estado de un usuario")
    public UsuarioResponse actualizar(@PathVariable Long id,
                                      @Valid @RequestBody AdminActualizarUsuarioRequest solicitud,
                                      Principal principal) {
        return adminUsuarioService.actualizar(id, solicitud, principal != null ? principal.getName() : null);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o desactivar la cuenta de un usuario")
    public UsuarioResponse cambiarEstado(@PathVariable Long id,
                                         @Valid @RequestBody CambioEstadoUsuarioRequest solicitud,
                                         Principal principal) {
        return adminUsuarioService.cambiarEstado(
                id,
                Boolean.TRUE.equals(solicitud.estado()),
                principal != null ? principal.getName() : null
        );
    }
}
