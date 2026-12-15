package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotBlank;

// UTP crea una materia eligiendo un tipo del catalogo (TipoMateria), no
// escribiendo texto libre. El servicio valida que el tipo no este repetido.
public record MateriaRequest(@NotBlank String tipo) {}
