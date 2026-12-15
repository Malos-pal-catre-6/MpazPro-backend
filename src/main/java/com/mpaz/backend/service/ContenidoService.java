package com.mpaz.backend.service;

import com.mpaz.backend.dto.ContenidoRequest;
import com.mpaz.backend.dto.ContenidoResponse;
import com.mpaz.backend.dto.PreguntaDto;
import com.mpaz.backend.model.Contenido;
import com.mpaz.backend.model.EstadoContenido;
import com.mpaz.backend.model.Materia;
import com.mpaz.backend.model.Pregunta;
import com.mpaz.backend.model.TipoContenido;
import com.mpaz.backend.model.Usuario;
import com.mpaz.backend.repository.ContenidoRepository;
import com.mpaz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContenidoService {

    private final ContenidoRepository contenidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MateriaService materiaService;

    @Transactional
    public ContenidoResponse crear(Long docenteId, ContenidoRequest req) {
        Usuario docente = usuarioRepository.findById(docenteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Docente no encontrado"));

        Materia materia = materiaService.obtener(req.materiaId());
        if (!materiaService.docenteAsignado(materia, docenteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tienes asignada la materia \"" + materia.getNombre() + "\". Pidele a UTP que te asigne primero.");
        }

        List<PreguntaDto> preguntasActividad = req.preguntasActividad() == null ? List.of() : req.preguntasActividad();
        List<PreguntaDto> preguntasPrueba = req.preguntasPrueba() == null ? List.of() : req.preguntasPrueba();
        if (preguntasActividad.isEmpty() && preguntasPrueba.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Agrega al menos una pregunta, de actividad o de prueba");
        }

        Contenido contenido = Contenido.builder()
                .materia(materia)
                .unidad(req.unidad())
                .objetivo(req.objetivo())
                .explicacion(req.explicacion())
                .ejemplo(req.ejemplo())
                .estado(EstadoContenido.EN_REVISION) // nace pidiendo autorizacion de UTP
                .docente(docente)
                .build();

        agregarPreguntas(contenido, preguntasActividad, TipoContenido.ACTIVIDAD);
        agregarPreguntas(contenido, preguntasPrueba, TipoContenido.PRUEBA);

        return ContenidoResponse.desde(contenidoRepository.save(contenido));
    }

    private void agregarPreguntas(Contenido contenido, List<PreguntaDto> preguntasDto, TipoContenido tipo) {
        preguntasDto.forEach(p -> {
            Pregunta pregunta = Pregunta.builder()
                    .enunciado(p.enunciado())
                    .correcta(p.correcta())
                    .tipo(tipo)
                    .contenido(contenido)
                    .build();
            pregunta.setAlternativas(p.alternativas());
            contenido.getPreguntas().add(pregunta);
        });
    }

    // Devuelve TODO el contenido de las materias que UTP le asigno a este
    // docente, lo haya creado el o un colega (dos profesores de Historia
    // comparten el trabajo de la materia, no solo lo que cada uno escribio).
    @Transactional(readOnly = true)
    public List<ContenidoResponse> misContenidos(Long docenteId) {
        Usuario docente = usuarioRepository.findById(docenteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Docente no encontrado"));

        List<Long> materiaIds = docente.getMaterias().stream().map(Materia::getId).toList();
        if (materiaIds.isEmpty()) {
            return List.of();
        }

        return contenidoRepository.findByMateriaIdIn(materiaIds).stream()
                .map(ContenidoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContenidoResponse> pendientes() {
        return contenidoRepository.findByEstado(EstadoContenido.EN_REVISION).stream()
                .map(ContenidoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContenidoResponse> autorizados() {
        // Solo lo autorizado por UTP y que el docente no haya desactivado.
        return contenidoRepository.findByEstado(EstadoContenido.AUTORIZADO).stream()
                .filter(c -> Boolean.TRUE.equals(c.getActivo()))
                .map(ContenidoResponse::desde)
                .toList();
    }

    @Transactional
    public ContenidoResponse cambiarActivo(Long contenidoId, Long docenteId, boolean activo) {
        Contenido c = obtener(contenidoId);
        if (!materiaService.docenteAsignado(c.getMateria(), docenteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tienes asignada la materia \"" + c.getMateria().getNombre() + "\"");
        }
        c.setActivo(activo);
        return ContenidoResponse.desde(contenidoRepository.save(c));
    }

    @Transactional
    public ContenidoResponse cambiarEstado(Long contenidoId, String nuevoEstadoTexto, String observaciones) {
        Contenido c = obtener(contenidoId);
        EstadoContenido nuevoEstado;
        try {
            nuevoEstado = EstadoContenido.valueOf(nuevoEstadoTexto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado invalido");
        }
        c.setEstado(nuevoEstado);
        if (observaciones != null) {
            c.setObservaciones(observaciones.isBlank() ? null : observaciones.trim());
        }
        return ContenidoResponse.desde(contenidoRepository.save(c));
    }

    @Transactional
    public ContenidoResponse definirMaxIntentos(Long contenidoId, Long docenteId, int maxIntentos) {
        Contenido c = obtener(contenidoId);
        if (!materiaService.docenteAsignado(c.getMateria(), docenteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tienes asignada la materia \"" + c.getMateria().getNombre() + "\"");
        }
        c.setMaxIntentos(maxIntentos);
        return ContenidoResponse.desde(contenidoRepository.save(c));
    }

    public Contenido obtener(Long id) {
        return contenidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contenido no encontrado"));
    }
}
