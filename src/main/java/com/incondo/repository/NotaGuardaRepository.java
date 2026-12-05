package com.incondo.repository;

import com.incondo.domain.NotaGuarda;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotaGuardaRepository extends JpaRepository<NotaGuarda, Integer> {

    List<NotaGuarda> findAllByOrderByFechaRegistroDescIdNotaGuardaDesc();

    List<NotaGuarda> findByFechaRegistroBetweenOrderByFechaRegistroDescIdNotaGuardaDesc(LocalDateTime desde, LocalDateTime hasta);
}
