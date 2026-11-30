package com.mpaz.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

// Lo que envia el Docente al crear contenido. El docente puede llenar solo
// preguntasActividad, solo preguntasPrueba, o las dos (se valida en el
// servicio que venga al menos una de las dos con preguntas).
public record ContenidoRequest(
        @NotBlank String asignatura,
        @NotBlank String unidad,
        @NotBlank String objetivo,
        @NotBlank String explicacion,
        String ejemplo,
        @Valid List<PreguntaDto> preguntasActividad,
        @Valid List<PreguntaDto> preguntasPrueba
) {}
