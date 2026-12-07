package com.incondo.repository;

import com.incondo.domain.EmpleadoPuesto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoPuestoRepository extends JpaRepository<EmpleadoPuesto, Integer> {

    boolean existsByEmpleadoIdEmpleadoAndPuestoIdPuestoAndTurnoIdTurnoAndIdEmpleadoPuestoNot(Integer idEmpleado, Integer idPuesto, Integer idTurno, Integer idEmpleadoPuesto);

    boolean existsByEmpleadoPersonaIdPersonaAndEmpleadoActivoTrueAndPuestoNombre(Integer idPersona, String nombrePuesto);

    Optional<EmpleadoPuesto> findFirstByEmpleadoPersonaIdPersonaAndEmpleadoActivoTrueAndPuestoNombreOrderByIdEmpleadoPuestoAsc(
            Integer idPersona, String nombrePuesto);

    List<EmpleadoPuesto> findByEmpleadoIdEmpleado(Integer idEmpleado);

    List<EmpleadoPuesto> findByEmpleadoPersonaIdPersonaAndEmpleadoActivoTrue(Integer idPersona);

    @Query("""
            SELECT ep FROM EmpleadoPuesto ep
            WHERE ep.empleado.persona.condominio.idCondominio = :idCondominio
            AND ep.empleado.activo = true AND ep.puesto.nombre = :nombrePuesto
            ORDER BY ep.empleado.persona.nombreCompleto
            """)
    List<EmpleadoPuesto> buscarActivosPorPuesto(String nombrePuesto, Integer idCondominio);

    java.util.Optional<EmpleadoPuesto> findByIdEmpleadoPuestoAndEmpleadoPersonaCondominioIdCondominio(Integer idEmpleadoPuesto, Integer idCondominio);
}
