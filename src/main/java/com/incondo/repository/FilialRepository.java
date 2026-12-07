package com.incondo.repository;

import com.incondo.domain.Filial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FilialRepository extends JpaRepository<Filial, Integer> {

    java.util.Optional<Filial> findByNumeroIgnoreCaseAndCondominioIdCondominio(String numero, Integer idCondominio);

    java.util.List<Filial> findByCondominioIdCondominioOrderByNumeroAsc(Integer idCondominio);

    java.util.List<Filial> findByActivoTrueAndCondominioIdCondominioOrderByNumeroAsc(Integer idCondominio);

    java.util.Optional<Filial> findByIdFilialAndCondominioIdCondominio(Integer idFilial, Integer idCondominio);

    boolean existsByIdFilialAndCondominioIdCondominio(Integer idFilial, Integer idCondominio);
}
