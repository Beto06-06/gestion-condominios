package com.incondo.repository;

import com.incondo.domain.ParqueoFilial;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParqueoFilialRepository extends JpaRepository<ParqueoFilial, Integer> {

    Optional<ParqueoFilial> findByParqueoIdParqueoAndParqueoCondominioIdCondominio(Integer idParqueo, Integer idCondominio);

    List<ParqueoFilial> findByFilialIdFilialAndFilialCondominioIdCondominioOrderByParqueoCodigoAsc(Integer idFilial, Integer idCondominio);
}
