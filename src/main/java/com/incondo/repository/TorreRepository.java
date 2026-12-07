package com.incondo.repository;

import com.incondo.domain.Torre;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TorreRepository extends JpaRepository<Torre, Integer> {

    List<Torre> findByCondominioIdCondominioOrderByNombreAsc(Integer idCondominio);

    Optional<Torre> findByNombreIgnoreCaseAndCondominioIdCondominio(String nombre, Integer idCondominio);

    java.util.Optional<Torre> findByIdTorreAndCondominioIdCondominio(Integer idTorre, Integer idCondominio);
}
