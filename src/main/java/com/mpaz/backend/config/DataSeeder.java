package com.mpaz.backend.config;

import com.mpaz.backend.model.Materia;
import com.mpaz.backend.model.TipoMateria;
import com.mpaz.backend.repository.MateriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final MateriaRepository materiaRepository;

    // Crea de una vez todas las materias del catalogo (TipoMateria) si no
    // existen todavia. Asi UTP no tiene que crearlas una por una: solo
    // asigna docentes. Si en el futuro se agrega un TipoMateria nuevo,
    // aparece aqui solo al reiniciar el backend.
    @Override
    public void run(String... args) {
        for (TipoMateria tipo : TipoMateria.values()) {
            if (!materiaRepository.existsByTipo(tipo)) {
                materiaRepository.save(Materia.builder()
                        .tipo(tipo)
                        .nombre(tipo.getNombre())
                        .build());
            }
        }
    }
}
