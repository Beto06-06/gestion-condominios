package com.incondo.repository;

import com.incondo.domain.ReporteMantenimiento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteMantenimientoRepository extends JpaRepository<ReporteMantenimiento, Integer> {

    long countByEstadoReporteNombreAndPersonaCondominioIdCondominio(String nombre, Integer idCondominio);

    List<ReporteMantenimiento> findByPersonaIdPersonaOrderByFechaReporteDescIdReporteMantenimientoDesc(Integer idPersona);

    List<ReporteMantenimiento> findByPersonaCondominioIdCondominioOrderByFechaReporteDescIdReporteMantenimientoDesc(Integer idCondominio);

    List<ReporteMantenimiento> findByEstadoReporteIdEstadoReporteAndPersonaCondominioIdCondominioOrderByFechaReporteDescIdReporteMantenimientoDesc(Integer idEstadoReporte, Integer idCondominio);

    java.util.Optional<ReporteMantenimiento> findByIdReporteMantenimientoAndPersonaCondominioIdCondominio(Integer idReporteMantenimiento, Integer idCondominio);
}
