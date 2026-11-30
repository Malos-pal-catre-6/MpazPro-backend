package com.mpaz.backend.dto;

import com.mpaz.backend.model.TipoContenido;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record IntentoRequest(
        @NotNull Long contenidoId,
        // ACTIVIDAD (practica libre, sin limite) o PRUEBA (con limite de intentos)
        @NotNull TipoContenido tipo,
        @Min(0) int correctas,
        @Min(1) int total,
        // Alternativa elegida por el estudiante en cada pregunta (misma
        // posicion que las preguntas del contenido), para poder mostrar
        // despues el detalle completo de este intento.
        @NotEmpty List<@NotNull Integer> respuestas
) {}
