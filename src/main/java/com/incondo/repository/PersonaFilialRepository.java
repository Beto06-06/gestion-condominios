package com.incondo.repository;

import com.incondo.domain.PersonaFilial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaFilialRepository extends JpaRepository<PersonaFilial, Integer> {

    java.util.List<PersonaFilial> findByFilialIdFilialAndFilialCondominioIdCondominioOrderByPersonaNombreCompletoAsc(Integer idFilial, Integer idCondominio);

    java.util.List<PersonaFilial> findByPersonaIdPersonaAndPersonaCondominioIdCondominioOrderByFilialNumeroAsc(Integer idPersona, Integer idCondominio);

    boolean existsByPersonaIdPersonaAndFilialIdFilialAndIdPersonaFilialNot(Integer idPersona, Integer idFilial, Integer idPersonaFilial);

    boolean existsByFilialIdFilialAndViveEnFilialTrue(Integer idFilial);

    boolean existsByFilialIdFilialAndTipoRelacionNombreAndViveEnFilialTrue(Integer idFilial, String nombreTipoRelacion);

    java.util.Optional<PersonaFilial> findByIdPersonaFilialAndFilialCondominioIdCondominio(Integer idPersonaFilial, Integer idCondominio);
}
