package com.incondo.repository;

import com.incondo.domain.TipoFilial;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TipoFilialRepository extends JpaRepository<TipoFilial, Integer> {

    List<TipoFilial> findByCondominioIdCondominioOrderByNombreAsc(Integer idCondominio);

    Optional<TipoFilial> findByIdTipoFilialAndCondominioIdCondominio(Integer idTipoFilial, Integer idCondominio);

    Optional<TipoFilial> findByNombreIgnoreCaseAndCondominioIdCondominio(String nombre, Integer idCondominio);

}
