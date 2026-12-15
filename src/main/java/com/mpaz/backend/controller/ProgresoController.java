package com.mpaz.backend.controller;

import com.mpaz.backend.dto.ProgresoGeneralResponse;
import com.mpaz.backend.security.UsuarioAutenticado;
import com.mpaz.backend.service.ProgresoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/progreso")
@RequiredArgsConstructor
public class ProgresoController {

    private final ProgresoService progresoService;

    // Estudiante: su progreso por materia y el porcentaje general.
    @GetMapping("/estudiante")
    public ResponseEntity<ProgresoGeneralResponse> deEstudiante(Authentication auth) {
        UsuarioAutenticado actual = (UsuarioAutenticado) auth.getPrincipal();
        return ResponseEntity.ok(progresoService.deEstudiante(actual.id()));
    }
}
