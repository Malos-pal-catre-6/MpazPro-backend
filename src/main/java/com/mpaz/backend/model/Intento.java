package com.mpaz.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "intentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Intento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id")
    private Usuario estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contenido_id")
    private Contenido contenido;

    // Si este intento corresponde a la actividad (practica libre, sin limite)
    // o a la prueba final (con limite de intentos definido por el docente).
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoContenido tipo;

    @Column(nullable = false)
    private Integer correctas;

    @Column(nullable = false)
    private Integer total;

    // Numero de intento para ESTE estudiante en ESTE contenido (1, 2, 3...)
    @Column(nullable = false)
    private Integer numeroIntento;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime fecha = LocalDateTime.now();

    // Alternativa elegida por el estudiante en cada pregunta (misma posicion
    // que contenido.getPreguntas()), guardada como texto separado por "||"
    // (igual que Pregunta.alternativasRaw) para poder mostrar el detalle
    // completo de cada intento pasado, no solo el ultimo.
    @Column(columnDefinition = "TEXT")
    private String respuestasRaw;

    @Transient
    public List<Integer> getRespuestas() {
        if (respuestasRaw == null || respuestasRaw.isBlank()) return List.of();
        return Arrays.stream(respuestasRaw.split("\\|\\|"))
                .map(Integer::parseInt)
                .toList();
    }

    public void setRespuestas(List<Integer> respuestas) {
        this.respuestasRaw = respuestas.stream().map(String::valueOf).collect(Collectors.joining("||"));
    }
}
