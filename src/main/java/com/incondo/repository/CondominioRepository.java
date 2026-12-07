package com.incondo.repository;

import com.incondo.domain.Condominio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CondominioRepository extends JpaRepository<Condominio, Integer> {

    List<Condominio> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}
