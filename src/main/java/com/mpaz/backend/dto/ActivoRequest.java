package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotNull;

// Docente activa/desactiva una materia que ya creo (sin borrarla).
public record ActivoRequest(@NotNull Boolean activo) {}
