package com.incondo.repository;

import com.incondo.domain.EstadoReserva;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadoReservaRepository extends JpaRepository<EstadoReserva, Integer> {

    Optional<EstadoReserva> findByNombre(String nombre);
}
