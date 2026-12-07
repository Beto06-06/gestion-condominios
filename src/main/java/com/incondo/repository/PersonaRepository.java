package com.incondo.repository;

import com.incondo.domain.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Integer> {

    java.util.List<Persona> findByCondominioIdCondominioOrderByNombreCompletoAsc(Integer idCondominio);

    java.util.Optional<Persona> findByCedulaAndCondominioIdCondominio(String cedula, Integer idCondominio);

    @Query("""
            SELECT DISTINCT p.nombreCompleto FROM Persona p
            WHERE p.cedula = :cedula AND p.condominio.idCondominio <> :idCondominio
            AND p.condominio.activo = true
            """)
    java.util.List<String> buscarNombresEnOtrosCondominios(String cedula, Integer idCondominio);

    boolean existsByCedulaAndIdPersonaNotAndCondominioIdCondominio(String cedula, Integer idPersona, Integer idCondominio);

    @Query("""
            SELECT p FROM Persona p WHERE p.condominio.idCondominio = :idCondominio
            AND (LOWER(p.nombreCompleto) LIKE LOWER(CONCAT('%', :nombreCompleto, '%'))
            OR LOWER(p.cedula) LIKE LOWER(CONCAT('%', :cedula, '%')))
            ORDER BY p.nombreCompleto
            """)
    java.util.List<Persona> buscar(String nombreCompleto, String cedula, Integer idCondominio);

    java.util.Optional<Persona> findByIdPersonaAndCondominioIdCondominio(Integer idPersona, Integer idCondominio);

    boolean existsByIdPersonaAndCondominioIdCondominio(Integer idPersona, Integer idCondominio);
}
