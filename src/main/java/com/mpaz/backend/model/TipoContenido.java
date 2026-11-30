package com.mpaz.backend.model;

// Marca si una Pregunta pertenece a la actividad (practica libre) o a la
// prueba final (con intentos limitados) de un Contenido. Un mismo Contenido
// (una materia/unidad) puede tener preguntas de ambos tipos a la vez: el
// docente elige si llena una seccion, la otra, o las dos.
public enum TipoContenido {
    ACTIVIDAD,
    PRUEBA
}
