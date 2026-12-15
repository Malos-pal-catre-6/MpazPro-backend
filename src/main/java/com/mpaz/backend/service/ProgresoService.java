package com.mpaz.backend.service;

import com.mpaz.backend.dto.ProgresoGeneralResponse;
import com.mpaz.backend.dto.ProgresoMateriaResponse;
import com.mpaz.backend.model.Contenido;
import com.mpaz.backend.model.EstadoContenido;
import com.mpaz.backend.model.Materia;
import com.mpaz.backend.repository.ContenidoRepository;
import com.mpaz.backend.repository.IntentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgresoService {

    private final ContenidoRepository contenidoRepository;
    private final IntentoRepository intentoRepository;

    // "Completada" = el estudiante ya tiene al menos un intento (actividad o
    // prueba) registrado en esa unidad. Solo cuentan las unidades autorizadas
    // y activas, que son las que el estudiante efectivamente puede ver.
    @Transactional(readOnly = true)
    public ProgresoGeneralResponse deEstudiante(Long estudianteId) {
        List<Contenido> autorizadas = contenidoRepository.findByEstado(EstadoContenido.AUTORIZADO).stream()
                .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                .toList();

        var porMateria = autorizadas.stream().collect(Collectors.groupingBy(Contenido::getMateria));

        List<ProgresoMateriaResponse> materias = new ArrayList<>();
        int totalGeneral = 0;
        int completadasGeneral = 0;

        for (var entrada : porMateria.entrySet()) {
            Materia materia = entrada.getKey();
            List<Contenido> unidades = entrada.getValue();

            int total = unidades.size();
            int completadas = (int) unidades.stream()
                    .filter(c -> !intentoRepository.findByEstudianteIdAndContenidoId(estudianteId, c.getId()).isEmpty())
                    .count();

            materias.add(new ProgresoMateriaResponse(
                    materia.getId(),
                    materia.getNombre(),
                    total,
                    completadas,
                    porcentaje(completadas, total)
            ));

            totalGeneral += total;
            completadasGeneral += completadas;
        }

        materias.sort(Comparator.comparing(ProgresoMateriaResponse::materiaNombre, String.CASE_INSENSITIVE_ORDER));

        return new ProgresoGeneralResponse(
                porcentaje(completadasGeneral, totalGeneral),
                totalGeneral,
                completadasGeneral,
                materias
        );
    }

    private int porcentaje(int completadas, int total) {
        return total == 0 ? 0 : (completadas * 100) / total;
    }
}
