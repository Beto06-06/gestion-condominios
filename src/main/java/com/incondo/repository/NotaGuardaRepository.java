package com.incondo.repository;

import com.incondo.domain.NotaGuarda;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface NotaGuardaRepository extends JpaRepository<NotaGuarda, Integer> {

    @Query("""
            SELECT n FROM NotaGuarda n
            WHERE n.empleadoPuesto.empleado.persona.condominio.idCondominio = :idCondominio
            ORDER BY n.fechaRegistro DESC, n.idNotaGuarda DESC
            """)
    List<NotaGuarda> listar(Integer idCondominio);

    @Query("""
            SELECT n FROM NotaGuarda n
            WHERE n.empleadoPuesto.empleado.persona.condominio.idCondominio = :idCondominio
            AND n.fechaRegistro BETWEEN :desde AND :hasta
            ORDER BY n.fechaRegistro DESC, n.idNotaGuarda DESC
            """)
    List<NotaGuarda> buscarPorFecha(LocalDateTime desde, LocalDateTime hasta, Integer idCondominio);

    java.util.Optional<NotaGuarda> findByIdNotaGuardaAndEmpleadoPuestoEmpleadoPersonaCondominioIdCondominio(Integer idNotaGuarda, Integer idCondominio);
}
