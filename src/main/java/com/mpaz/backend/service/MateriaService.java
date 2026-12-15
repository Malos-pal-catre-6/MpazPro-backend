package com.mpaz.backend.service;

import com.mpaz.backend.dto.MateriaResponse;
import com.mpaz.backend.dto.TipoMateriaDto;
import com.mpaz.backend.model.Materia;
import com.mpaz.backend.model.Rol;
import com.mpaz.backend.model.TipoMateria;
import com.mpaz.backend.model.Usuario;
import com.mpaz.backend.repository.MateriaRepository;
import com.mpaz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final UsuarioRepository usuarioRepository;

    // Catalogo fijo (TipoMateria) marcando cuales ya existen como Materia.
    @Transactional(readOnly = true)
    public List<TipoMateriaDto> catalogo() {
        return List.of(TipoMateria.values()).stream()
                .map(t -> new TipoMateriaDto(t.name(), t.getNombre(), materiaRepository.existsByTipo(t)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MateriaResponse> listar() {
        return materiaRepository.findAll().stream()
                .map(MateriaResponse::desde)
                .sorted((a, b) -> a.nombre().compareToIgnoreCase(b.nombre()))
                .toList();
    }

    // Materias asignadas al docente autenticado (lo que vera en "Crear unidad").
    @Transactional(readOnly = true)
    public List<MateriaResponse> mias(Long docenteId) {
        Usuario docente = usuarioRepository.findById(docenteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Docente no encontrado"));
        return docente.getMaterias().stream()
                .map(MateriaResponse::desde)
                .sorted((a, b) -> a.nombre().compareToIgnoreCase(b.nombre()))
                .toList();
    }

    // UTP crea una materia nueva eligiendo un tipo del catalogo. Si ya existe
    // una materia de ese tipo, se rechaza (evita duplicados tipo "Matematicas 2").
    @Transactional
    public MateriaResponse crear(String tipoTexto) {
        TipoMateria tipo;
        try {
            tipo = TipoMateria.valueOf(tipoTexto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de materia invalido");
        }

        if (materiaRepository.existsByTipo(tipo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esa materia ya existe");
        }

        Materia materia = Materia.builder()
                .tipo(tipo)
                .nombre(tipo.getNombre())
                .build();

        return MateriaResponse.desde(materiaRepository.save(materia));
    }

    @Transactional
    public MateriaResponse asignarDocente(Long materiaId, Long docenteId) {
        Materia materia = obtener(materiaId);
        Usuario docente = usuarioRepository.findById(docenteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Docente no encontrado"));

        if (docente.getRol() != Rol.DOCENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ese usuario no es Docente");
        }

        materia.getDocentes().add(docente);
        return MateriaResponse.desde(materiaRepository.save(materia));
    }

    @Transactional
    public MateriaResponse quitarDocente(Long materiaId, Long docenteId) {
        Materia materia = obtener(materiaId);
        materia.getDocentes().removeIf(d -> d.getId().equals(docenteId));
        return MateriaResponse.desde(materiaRepository.save(materia));
    }

    public Materia obtener(Long id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Materia no encontrada"));
    }

    // Usado por ContenidoService para validar que el docente puede crear
    // contenido en esta materia (debe estar entre sus materias asignadas).
    public boolean docenteAsignado(Materia materia, Long docenteId) {
        return materia.getDocentes().stream().anyMatch(d -> d.getId().equals(docenteId));
    }
}
