package com.mpaz.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// Lo que envia el Docente al crear contenido. El docente puede llenar solo
// preguntasActividad, solo preguntasPrueba, o las dos (se valida en el
// servicio que venga al menos una de las dos con preguntas).
// materiaId debe ser una materia asignada a ese docente por UTP (se valida
// en el servicio), de modo que un profesor de Lenguaje no pueda crear
// contenido dentro de Ingles.
public record ContenidoRequest(
        @NotNull Long materiaId,
        @NotBlank String unidad,
        @NotBlank String objetivo,
        @NotBlank String explicacion,
        String ejemplo,
        @Valid List<PreguntaDto> preguntasActividad,
        @Valid List<PreguntaDto> preguntasPrueba
) {}
