package com.mpaz.backend.controller;

import com.mpaz.backend.dto.MateriaRequest;
import com.mpaz.backend.dto.MateriaResponse;
import com.mpaz.backend.dto.TipoMateriaDto;
import com.mpaz.backend.security.UsuarioAutenticado;
import com.mpaz.backend.service.MateriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/materias")
@RequiredArgsConstructor
public class MateriaController {

    private final MateriaService materiaService;

    private UsuarioAutenticado actual(Authentication auth) {
        return (UsuarioAutenticado) auth.getPrincipal();
    }

    // Catalogo fijo de tipos (para el selector al crear una materia nueva)
    @GetMapping("/catalogo")
    public ResponseEntity<List<TipoMateriaDto>> catalogo() {
        return ResponseEntity.ok(materiaService.catalogo());
    }

    // Todas las materias ya creadas (UTP las usa para asignar docentes)
    @GetMapping
    public ResponseEntity<List<MateriaResponse>> listar() {
        return ResponseEntity.ok(materiaService.listar());
    }

    // Materias asignadas al docente autenticado (para elegir al crear una unidad)
    @GetMapping("/mias")
    public ResponseEntity<List<MateriaResponse>> mias(Authentication auth) {
        return ResponseEntity.ok(materiaService.mias(actual(auth).id()));
    }

    // UTP crea una materia nueva eligiendo un tipo del catalogo
    @PostMapping
    public ResponseEntity<MateriaResponse> crear(@Valid @RequestBody MateriaRequest req) {
        return ResponseEntity.ok(materiaService.crear(req.tipo()));
    }

    // UTP asigna un docente a una materia
    @PostMapping("/{materiaId}/docentes/{docenteId}")
    public ResponseEntity<MateriaResponse> asignarDocente(@PathVariable Long materiaId, @PathVariable Long docenteId) {
        return ResponseEntity.ok(materiaService.asignarDocente(materiaId, docenteId));
    }

    // UTP quita un docente de una materia
    @DeleteMapping("/{materiaId}/docentes/{docenteId}")
    public ResponseEntity<MateriaResponse> quitarDocente(@PathVariable Long materiaId, @PathVariable Long docenteId) {
        return ResponseEntity.ok(materiaService.quitarDocente(materiaId, docenteId));
    }
}
