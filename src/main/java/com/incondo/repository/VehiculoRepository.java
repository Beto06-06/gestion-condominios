package com.incondo.repository;

import com.incondo.domain.Vehiculo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer> {

    Optional<Vehiculo> findByPlacaIgnoreCaseAndCondominioIdCondominio(String placa, Integer idCondominio);

    java.util.Optional<Vehiculo> findByIdVehiculoAndCondominioIdCondominio(Integer idVehiculo, Integer idCondominio);
}
