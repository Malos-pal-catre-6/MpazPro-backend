package com.mpaz.backend.dto;

import com.mpaz.backend.model.Contenido;

import java.time.LocalDateTime;
import java.util.List;

public record ContenidoResponse(
        Long id,
        Long materiaId,
        String asignatura, // nombre de la materia (Materia.nombre), se mantiene el nombre de campo por compatibilidad
        String unidad,
        String objetivo,
        String explicacion,
        String ejemplo,
        String estado,
        Integer maxIntentos,
        Boolean activo,
        String docenteNombre,
        LocalDateTime creadoEn,
        String observaciones,
        List<PreguntaDto> preguntasActividad,
        List<PreguntaDto> preguntasPrueba
) {
    public static ContenidoResponse desde(Contenido c) {
        return new ContenidoResponse(
                c.getId(),
                c.getMateria().getId(),
                c.getMateria().getNombre(),
                c.getUnidad(),
                c.getObjetivo(),
                c.getExplicacion(),
                c.getEjemplo(),
                c.getEstado().name(),
                c.getMaxIntentos(),
                c.getActivo(),
                c.getDocente().getNombre(),
                c.getCreadoEn(),
                c.getObservaciones(),
                c.getPreguntasActividad().stream()
                        .map(p -> new PreguntaDto(p.getId(), p.getEnunciado(), p.getAlternativas(), p.getCorrecta()))
                        .toList(),
                c.getPreguntasPrueba().stream()
                        .map(p -> new PreguntaDto(p.getId(), p.getEnunciado(), p.getAlternativas(), p.getCorrecta()))
                        .toList()
        );
    }
}
