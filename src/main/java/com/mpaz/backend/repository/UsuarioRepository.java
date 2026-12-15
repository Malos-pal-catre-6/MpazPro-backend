package com.mpaz.backend.repository;

import com.mpaz.backend.model.Rol;
import com.mpaz.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsuario(String usuario);
    boolean existsByUsuario(String usuario);
    List<Usuario> findByRol(Rol rol);
}
