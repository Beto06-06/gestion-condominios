package com.incondo.repository;

import com.incondo.domain.Alquiler;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlquilerRepository extends JpaRepository<Alquiler, Integer> {

    boolean existsByFilialIdFilialAndFechaSalidaIsNullAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            Integer idFilial, LocalDate inicio, LocalDate fin);

    @Query("""
            SELECT COUNT(a) FROM Alquiler a
            WHERE a.filial.idFilial = :idFilial
            AND a.idAlquiler <> :idAlquiler
            AND a.fechaInicio <= :fin
            AND ((a.fechaSalida IS NULL AND a.fechaFin >= :inicio)
            OR (a.fechaSalida > a.fechaInicio AND a.fechaSalida > :inicio))
            """)
    long contarTraslapes(Integer idFilial, Integer idAlquiler, LocalDate inicio, LocalDate fin);

    java.util.List<Alquiler> findByFilialCondominioIdCondominioOrderByFechaInicioDescIdAlquilerDesc(Integer idCondominio);

    java.util.List<Alquiler> findByFilialIdFilialAndFilialCondominioIdCondominioOrderByFechaInicioDescIdAlquilerDesc(Integer idFilial, Integer idCondominio);

    java.util.Optional<Alquiler> findByIdAlquilerAndFilialCondominioIdCondominio(Integer idAlquiler, Integer idCondominio);

    boolean existsByIdAlquilerAndFilialCondominioIdCondominio(Integer idAlquiler, Integer idCondominio);
}
