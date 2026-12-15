package com.mpaz.backend.model;

// Catalogo FIJO de tipos de materia. Al crear una Materia, UTP elige uno de
// estos tipos en vez de escribir texto libre: asi nunca se crean "Matematicas",
// "matematica" y "Mate" como tres materias distintas. La restriccion de que
// cada tipo exista una sola vez se aplica con un UNIQUE en Materia.tipo.
public enum TipoMateria {
    MATEMATICAS("Matemáticas"),
    LENGUAJE("Lenguaje y Comunicación"),
    INGLES("Inglés"),
    HISTORIA("Historia, Geografía y Ciencias Sociales"),
    CIENCIAS_NATURALES("Ciencias Naturales"),
    EDUCACION_FISICA("Educación Física y Salud"),
    ARTES_VISUALES("Artes Visuales"),
    MUSICA("Música"),
    TECNOLOGIA("Tecnología"),
    RELIGION("Religión"),
    ORIENTACION("Orientación");

    private final String nombre;

    TipoMateria(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
