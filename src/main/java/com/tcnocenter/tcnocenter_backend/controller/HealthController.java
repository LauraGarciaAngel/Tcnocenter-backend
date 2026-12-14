package com.tcnocenter.tcnocenter_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Salud", description = "Verificación de estado del servicio (keep-alive)")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Verificar estado del servidor", description = "Endpoint ligero sin acceso a base de datos, ideal para cron-job / keep-alive en Render.")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "timestamp", Instant.now().toString()
        );
    }
}
