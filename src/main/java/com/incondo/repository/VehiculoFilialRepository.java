package com.incondo.repository;

import com.incondo.domain.VehiculoFilial;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehiculoFilialRepository extends JpaRepository<VehiculoFilial, Integer> {

    List<VehiculoFilial> findByPersonaIdPersonaAndActivoTrueOrderByVehiculoPlacaAsc(Integer idPersona);

    Optional<VehiculoFilial> findByIdVehiculoFilialAndPersonaIdPersonaAndActivoTrue(Integer idVehiculoFilial, Integer idPersona);

    Optional<VehiculoFilial> findByVehiculoIdVehiculo(Integer idVehiculo);
}
