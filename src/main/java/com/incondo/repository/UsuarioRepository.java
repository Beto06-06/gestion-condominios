package com.incondo.repository;

import com.incondo.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreoIgnoreCaseAndActivoTrue(String correo);

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByPersonaIdPersona(Integer idPersona);

    List<Usuario> findByPersonaNombreCompletoContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByPersonaNombreCompletoAsc(
            String nombre, String correo);
}
