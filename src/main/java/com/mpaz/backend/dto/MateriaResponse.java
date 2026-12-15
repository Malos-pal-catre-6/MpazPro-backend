package com.mpaz.backend.dto;

import com.mpaz.backend.model.Materia;

import java.util.List;

public record MateriaResponse(
        Long id,
        String tipo,
        String nombre,
        Boolean activa,
        List<DocenteBasicoDto> docentes
) {
    public static MateriaResponse desde(Materia m) {
        return new MateriaResponse(
                m.getId(),
                m.getTipo().name(),
                m.getNombre(),
                m.getActiva(),
                m.getDocentes().stream()
                        .map(DocenteBasicoDto::desde)
                        .sorted((a, b) -> a.nombre().compareToIgnoreCase(b.nombre()))
                        .toList()
        );
    }
}
