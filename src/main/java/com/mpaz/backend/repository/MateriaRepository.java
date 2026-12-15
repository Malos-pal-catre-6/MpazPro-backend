package com.mpaz.backend.repository;

import com.mpaz.backend.model.Materia;
import com.mpaz.backend.model.TipoMateria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MateriaRepository extends JpaRepository<Materia, Long> {
    boolean existsByTipo(TipoMateria tipo);
    Optional<Materia> findByTipo(TipoMateria tipo);
}
