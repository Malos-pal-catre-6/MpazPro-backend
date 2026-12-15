package com.mpaz.backend.dto;

import com.mpaz.backend.model.Intento;

import java.time.format.DateTimeFormatter;
import java.util.List;

public record IntentoResponse(
        Long id,
        String estudianteNombre,
        Long contenidoId,
        String asignatura,
        String tipo,
        Integer correctas,
        Integer total,
        Integer numeroIntento,
        // Formato pedido: dia/mes-hora:minuto (ej: 26/11-21:17)
        String fecha,
        List<Integer> respuestas
) {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM-HH:mm");

    public static IntentoResponse desde(Intento i) {
        return new IntentoResponse(
                i.getId(),
                i.getEstudiante().getNombre(),
                i.getContenido().getId(),
                i.getContenido().getMateria().getNombre(),
                i.getTipo().name(),
                i.getCorrectas(),
                i.getTotal(),
                i.getNumeroIntento(),
                i.getFecha().format(FORMATO_FECHA),
                i.getRespuestas()
        );
    }
}
