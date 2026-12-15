package com.mpaz.backend.dto;

// Un tipo del catalogo (TipoMateria) junto con si ya existe como Materia creada.
public record TipoMateriaDto(String tipo, String nombre, boolean yaCreada) {}
