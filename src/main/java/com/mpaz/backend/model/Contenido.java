package com.mpaz.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contenidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // La "unidad" (este Contenido) vive dentro de una Materia del catalogo
    // (ver Materia/TipoMateria). Reemplaza al antiguo campo "asignatura"
    // (texto libre), que permitia crear la misma materia varias veces.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "materia_id")
    private Materia materia;

    @Column(nullable = false)
    private String unidad;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String objetivo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explicacion;

    @Column(columnDefinition = "TEXT")
    private String ejemplo;

    // Observaciones que deja UTP al autorizar o rechazar (opcional).
    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EstadoContenido estado = EstadoContenido.BORRADOR;

    @Column(nullable = false)
    @Builder.Default
    private Integer maxIntentos = 3;

    // El docente puede desactivar una materia sin borrarla (deja de verla el estudiante).
    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_id")
    private Usuario docente;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime creadoEn = LocalDateTime.now();

    @OneToMany(mappedBy = "contenido", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Pregunta> preguntas = new ArrayList<>();

    @Transient
    public List<Pregunta> getPreguntasActividad() {
        return preguntas.stream().filter(p -> p.getTipo() == TipoContenido.ACTIVIDAD).toList();
    }

    @Transient
    public List<Pregunta> getPreguntasPrueba() {
        return preguntas.stream().filter(p -> p.getTipo() == TipoContenido.PRUEBA).toList();
    }
}
