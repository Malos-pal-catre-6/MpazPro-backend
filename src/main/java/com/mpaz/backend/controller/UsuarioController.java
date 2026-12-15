package com.mpaz.backend.controller;

import com.mpaz.backend.dto.DocenteBasicoDto;
import com.mpaz.backend.model.Rol;
import com.mpaz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    // UTP ve la lista de docentes registrados para asignarlos a una materia.
    @GetMapping("/docentes")
    public ResponseEntity<List<DocenteBasicoDto>> docentes() {
        List<DocenteBasicoDto> lista = usuarioRepository.findByRol(Rol.DOCENTE).stream()
                .map(DocenteBasicoDto::desde)
                .sorted((a, b) -> a.nombre().compareToIgnoreCase(b.nombre()))
                .toList();
        return ResponseEntity.ok(lista);
    }
}
