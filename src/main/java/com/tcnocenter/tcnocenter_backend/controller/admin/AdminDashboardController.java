package com.tcnocenter.tcnocenter_backend.controller.admin;

import com.tcnocenter.tcnocenter_backend.dto.response.DashboardResponse;
import com.tcnocenter.tcnocenter_backend.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/admin/dashboard")
@Tag(name = "Admin Dashboard", description = "Métricas y pedidos recientes")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Obtener el resumen del dashboard")
    public DashboardResponse obtenerResumen() {
        return dashboardService.obtenerResumen();
    }
}
