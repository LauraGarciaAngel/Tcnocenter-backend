package com.tcnocenter.tcnocenter_backend.dto.response;

import java.util.List;

public record OpcionesVarianteResponse(
        List<Integer> almacenamientos,
        List<Integer> rams,
        List<ColorResponse> colores
) {}
