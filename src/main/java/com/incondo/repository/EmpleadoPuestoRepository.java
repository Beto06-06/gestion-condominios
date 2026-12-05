package com.incondo.repository;

import com.incondo.domain.EmpleadoPuesto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoPuestoRepository extends JpaRepository<EmpleadoPuesto, Integer> {

    boolean existsByEmpleadoIdEmpleadoAndPuestoIdPuestoAndTurnoIdTurnoAndIdEmpleadoPuestoNot(Integer idEmpleado, Integer idPuesto, Integer idTurno, Integer idEmpleadoPuesto);

    boolean existsByEmpleadoPersonaIdPersonaAndEmpleadoActivoTrueAndPuestoNombre(Integer idPersona, String nombrePuesto);

    List<EmpleadoPuesto> findByEmpleadoIdEmpleado(Integer idEmpleado);

    List<EmpleadoPuesto> findByEmpleadoPersonaIdPersonaAndEmpleadoActivoTrue(Integer idPersona);

    List<EmpleadoPuesto> findByEmpleadoActivoTrueAndPuestoNombreOrderByEmpleadoPersonaNombreCompletoAsc(String nombrePuesto);

}
