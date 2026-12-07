package com.incondo.repository;

import com.incondo.domain.Rol;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    List<Rol> findAllByOrderByNombreAsc();

    java.util.Optional<Rol> findByNombre(String nombre);
}
