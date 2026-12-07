package com.incondo.repository;

import com.incondo.domain.EstadoReporte;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoReporteRepository extends JpaRepository<EstadoReporte, Integer> {

    List<EstadoReporte> findAllByOrderByIdEstadoReporteAsc();

    Optional<EstadoReporte> findByNombre(String nombre);
}
