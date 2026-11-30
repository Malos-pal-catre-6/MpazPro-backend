package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotBlank;

// Usado por UTP para autorizar/rechazar: nuevoEstado = "AUTORIZADO" | "RECHAZADO" | "EN_REVISION"
// observaciones es opcional (puede venir null o vacio).
public record EstadoUpdateRequest(@NotBlank String nuevoEstado, String observaciones) {}
