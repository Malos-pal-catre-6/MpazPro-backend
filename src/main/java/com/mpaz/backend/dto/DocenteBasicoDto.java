package com.mpaz.backend.dto;

import com.mpaz.backend.model.Usuario;

public record DocenteBasicoDto(Long id, String nombre, String usuario) {
    public static DocenteBasicoDto desde(Usuario u) {
        return new DocenteBasicoDto(u.getId(), u.getNombre(), u.getUsuario());
    }
}
