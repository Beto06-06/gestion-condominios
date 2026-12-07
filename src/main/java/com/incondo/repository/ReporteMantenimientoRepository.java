package com.incondo.repository;

import com.incondo.domain.ReporteMantenimiento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteMantenimientoRepository extends JpaRepository<ReporteMantenimiento, Integer> {

    long countByEstadoReporteNombre(String nombre);

    List<ReporteMantenimiento> findByPersonaIdPersonaOrderByFechaReporteDescIdReporteMantenimientoDesc(Integer idPersona);

    List<ReporteMantenimiento> findAllByOrderByFechaReporteDescIdReporteMantenimientoDesc();

    List<ReporteMantenimiento> findByEstadoReporteIdEstadoReporteOrderByFechaReporteDescIdReporteMantenimientoDesc(Integer idEstadoReporte);
}
