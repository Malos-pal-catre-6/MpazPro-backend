package com.mpaz.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "materias", uniqueConstraints = @UniqueConstraint(columnNames = "tipo"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Materia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unico por materia: evita crear "Matematicas" dos veces (ver TipoMateria).
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private TipoMateria tipo;

    // Nombre que se muestra en pantalla (se llena desde tipo.getNombre() al crear).
    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activa = true;

    // Docentes que UTP asigno a esta materia. Dueno de la relacion: aqui vive
    // la tabla intermedia materia_docente.
    @ManyToMany
    @JoinTable(
            name = "materia_docente",
            joinColumns = @JoinColumn(name = "materia_id"),
            inverseJoinColumns = @JoinColumn(name = "docente_id")
    )
    @Builder.Default
    private Set<Usuario> docentes = new HashSet<>();
}
