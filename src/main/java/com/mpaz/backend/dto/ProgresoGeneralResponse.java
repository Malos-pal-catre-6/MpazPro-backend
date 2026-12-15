package com.mpaz.backend.dto;

import java.util.List;

public record ProgresoGeneralResponse(
        int porcentajeGeneral,
        int totalUnidades,
        int unidadesCompletadas,
        List<ProgresoMateriaResponse> materias
) {}
