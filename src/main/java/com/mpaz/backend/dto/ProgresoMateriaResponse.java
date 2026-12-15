package com.mpaz.backend.dto;

public record ProgresoMateriaResponse(
        Long materiaId,
        String materiaNombre,
        int totalUnidades,
        int unidadesCompletadas,
        int porcentaje
) {}
