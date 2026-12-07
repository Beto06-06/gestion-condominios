package com.incondo.repository;

import com.incondo.domain.Reserva;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByPersonaIdPersonaOrderByFechaAscHoraInicioAscIdReservaAsc(Integer idPersona);

    Optional<Reserva> findByIdReservaAndPersonaIdPersona(Integer idReserva, Integer idPersona);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.areaComun.idAreaComun = :idAreaComun AND r.fecha = :fecha AND r.estadoReserva.nombre = 'Confirmada' AND r.horaInicio < :horaFin AND r.horaFin > :horaInicio")
    long contarChoques(Integer idAreaComun, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin);

    List<Reserva> findByFechaAndEstadoReservaNombreAndAreaComunCondominioIdCondominioOrderByHoraInicioAscIdReservaAsc(LocalDate fecha, String estado, Integer idCondominio);
}
