package com.incondo.repository;

import com.incondo.domain.PrioridadNota;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrioridadNotaRepository extends JpaRepository<PrioridadNota, Integer> {

    List<PrioridadNota> findAllByOrderByIdPrioridadNotaAsc();
}
