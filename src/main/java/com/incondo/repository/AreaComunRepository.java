package com.incondo.repository;

import com.incondo.domain.AreaComun;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AreaComunRepository extends JpaRepository<AreaComun, Integer> {

    List<AreaComun> findByCondominioIdCondominioOrderByNombreAsc(Integer idCondominio);

    List<AreaComun> findByActivoTrueAndCondominioIdCondominioOrderByNombreAsc(Integer idCondominio);

    Optional<AreaComun> findByNombreIgnoreCaseAndCondominioIdCondominio(String nombre, Integer idCondominio);

    java.util.Optional<AreaComun> findByIdAreaComunAndCondominioIdCondominio(Integer idAreaComun, Integer idCondominio);

    boolean existsByIdAreaComunAndCondominioIdCondominio(Integer idAreaComun, Integer idCondominio);
}
