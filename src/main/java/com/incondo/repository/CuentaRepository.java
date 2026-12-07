package com.incondo.repository;

import com.incondo.domain.Cuenta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaRepository extends JpaRepository<Cuenta, Integer> {

    Optional<Cuenta> findByCorreoIgnoreCase(String correo);

    List<Cuenta> findBySuperAdminTrueOrderByNombreAsc();
}
