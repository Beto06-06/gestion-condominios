package com.incondo.service;

import com.incondo.domain.EstadoReserva;
import com.incondo.domain.Reserva;
import com.incondo.domain.Visita;
import com.incondo.repository.ReporteMantenimientoRepository;
import com.incondo.repository.ReservaRepository;
import com.incondo.repository.VisitaRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final AccesoService accesoService;

    private final FilialService filialService;
    private final ParqueoService parqueoService;
    private final VisitaRepository visitaRepository;
    private final ReporteMantenimientoRepository reporteRepository;
    private final ReservaRepository reservaRepository;

    public long getFilialesOcupadas() {
        return contarFiliales(false);
    }

    public long getFilialesDesocupadas() {
        return contarFiliales(true);
    }

    public List<Visita> getVisitasDentro() {
        return visitaRepository.findByFechaSalidaIsNullAndFilialCondominioIdCondominioOrderByFechaIngresoDescIdVisitaDesc(accesoService.idCondominio());
    }

    public long getParqueosDisponibles() {
        long disponibles = 0;
        for (var parqueo : parqueoService.listar()) {
            if ("parqueo.disponible".equals(parqueo.getEstado())) {
                disponibles++;
            }
        }
        return disponibles;
    }

    public long getMantenimientosPendientes() {
        return reporteRepository.countByEstadoReporteNombreAndPersonaCondominioIdCondominio("Pendiente", accesoService.idCondominio());
    }

    public List<Reserva> getReservasHoy() {
        return reservaRepository.findByFechaAndEstadoReservaNombreAndAreaComunCondominioIdCondominioOrderByHoraInicioAscIdReservaAsc(
                LocalDate.now(), EstadoReserva.CONFIRMADA, accesoService.idCondominio());
    }

    private long contarFiliales(boolean desocupadas) {
        long total = 0;
        for (var filial : filialService.listar()) {
            boolean desocupada = "ocupacion.desocupada".equals(filial.getOcupacion());
            if (desocupada == desocupadas) {
                total++;
            }
        }
        return total;
    }
}
