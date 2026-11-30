package com.mpaz.backend.service;

import com.mpaz.backend.dto.IntentoRequest;
import com.mpaz.backend.dto.IntentoResponse;
import com.mpaz.backend.model.Contenido;
import com.mpaz.backend.model.EstadoContenido;
import com.mpaz.backend.model.Intento;
import com.mpaz.backend.model.TipoContenido;
import com.mpaz.backend.model.Usuario;
import com.mpaz.backend.repository.IntentoRepository;
import com.mpaz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IntentoService {

    private final IntentoRepository intentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ContenidoService contenidoService;

    @Transactional
    public IntentoResponse registrar(Long estudianteId, IntentoRequest req) {
        Contenido contenido = contenidoService.obtener(req.contenidoId());

        if (contenido.getEstado() != EstadoContenido.AUTORIZADO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El contenido aun no esta autorizado");
        }

        Usuario estudiante = usuarioRepository.findById(estudianteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudiante no encontrado"));

        // Los intentos se cuentan por separado para actividad y para prueba: son
        // dos practicas independientes dentro de la misma materia.
        List<Intento> previos = intentoRepository.findByEstudianteIdAndContenidoIdAndTipo(
                estudianteId, contenido.getId(), req.tipo());

        // El limite maximo de intentos solo aplica a la prueba; la actividad es
        // practica libre, sin tope.
        if (req.tipo() == TipoContenido.PRUEBA && previos.size() >= contenido.getMaxIntentos()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Ya alcanzaste el maximo de intentos (" + contenido.getMaxIntentos() + ") para esta prueba");
        }

        Intento intento = Intento.builder()
                .estudiante(estudiante)
                .contenido(contenido)
                .tipo(req.tipo())
                .correctas(req.correctas())
                .total(req.total())
                .numeroIntento(previos.size() + 1)
                .build();
        intento.setRespuestas(req.respuestas());

        return IntentoResponse.desde(intentoRepository.save(intento));
    }

    // Usado por el estudiante para saber cuantos intentos de PRUEBA lleva (la
    // actividad no tiene limite, asi que no necesita este conteo).
    @Transactional(readOnly = true)
    public List<IntentoResponse> misIntentos(Long estudianteId, Long contenidoId) {
        return intentoRepository.findByEstudianteIdAndContenidoIdAndTipo(estudianteId, contenidoId, TipoContenido.PRUEBA)
                .stream()
                .map(IntentoResponse::desde)
                .toList();
    }

    // Usado por el docente (resultados del curso, limite de intentos): solo
    // intentos de PRUEBA, que es lo que esas pantallas muestran.
    @Transactional(readOnly = true)
    public List<IntentoResponse> porContenido(Long contenidoId) {
        return intentoRepository.findByContenidoIdAndTipo(contenidoId, TipoContenido.PRUEBA).stream()
                .map(IntentoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Intento> todos() {
        return intentoRepository.findAllByOrderByFechaDesc();
    }
}
