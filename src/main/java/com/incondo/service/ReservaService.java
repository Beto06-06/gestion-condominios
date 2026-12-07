package com.incondo.service;

import com.incondo.domain.AreaComun;
import com.incondo.domain.EstadoReserva;
import com.incondo.domain.Reserva;
import com.incondo.repository.EstadoReservaRepository;
import com.incondo.repository.ReservaRepository;
import jakarta.mail.MessagingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final ReservaRepository reservaRepository;
    private final EstadoReservaRepository estadoReservaRepository;
    private final AreaComunService areaComunService;
    private final UsuarioService usuarioService;
    private final CorreoService correoService;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<Reserva> getProximas() {
        return filtrarReservas(true);
    }

    @Transactional(readOnly = true)
    public List<Reserva> getPasadas() {
        var reservas = filtrarReservas(false);
        Collections.reverse(reservas);
        return reservas;
    }

    private List<Reserva> filtrarReservas(boolean proximas) {
        var persona = usuarioService.getResidente().getPersona();
        var ahora = LocalDateTime.now();
        List<Reserva> resultado = new ArrayList<>();
        for (var reserva : reservaRepository.findByPersonaIdPersonaOrderByFechaAscHoraInicioAscIdReservaAsc(persona.getIdPersona())) {
            if (reserva.esProxima(ahora) == proximas) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }

    @Transactional
    public boolean save(Reserva reserva) {
        if (reserva.getAreaComun() == null || reserva.getAreaComun().getIdAreaComun() == null) {
            throw new IllegalArgumentException("error.campos");
        }
        var residente = usuarioService.getResidente();
        var area = areaComunService.get(reserva.getAreaComun().getIdAreaComun());
        validarHorario(reserva, area);
        if (reservaRepository.contarChoques(area.getIdAreaComun(), reserva.getFecha(),
                reserva.getHoraInicio(), reserva.getHoraFin()) > 0) {
            throw new IllegalStateException("error.reservaTraslape");
        }

        reserva.setIdReserva(null);
        reserva.setPersona(residente.getPersona());
        reserva.setAreaComun(area);
        reserva.setEstadoReserva(buscarEstado(EstadoReserva.CONFIRMADA));
        var guardada = reservaRepository.save(reserva);
        return enviarCorreo(guardada, residente.getCorreo(), "reserva.correoAsunto", "reserva.correoMensaje");
    }

    @Transactional
    public boolean cancelar(Integer idReserva) {
        var residente = usuarioService.getResidente();
        var reserva = reservaRepository.findByIdReservaAndPersonaIdPersona(idReserva, residente.getPersona().getIdPersona())
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
        if (!reserva.isConfirmada() || !reserva.esProxima(LocalDateTime.now())) {
            throw new IllegalStateException("error.reservaCancelar");
        }
        reserva.setEstadoReserva(buscarEstado(EstadoReserva.CANCELADA));
        var cancelada = reservaRepository.save(reserva);
        return enviarCorreo(cancelada, residente.getCorreo(), "reserva.correoCancelacionAsunto", "reserva.correoCancelacionMensaje");
    }

    private void validarHorario(Reserva reserva, AreaComun area) {
        var inicio = reserva.getHoraInicio().withNano(0);
        var fin = reserva.getHoraFin().withNano(0);
        if (!area.isActivo()) {
            throw new IllegalArgumentException("error.reservaArea");
        }
        if (!reserva.getFecha().atTime(inicio).isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("error.reservaFecha");
        }
        if (!fin.isAfter(inicio) || inicio.isBefore(area.getHoraApertura()) || fin.isAfter(area.getHoraCierre())) {
            throw new IllegalArgumentException("error.reservaHorario");
        }
        reserva.setHoraInicio(inicio);
        reserva.setHoraFin(fin);
    }

    private boolean enviarCorreo(Reserva reserva, String para, String claveAsunto, String claveTexto) {
        var locale = LocaleContextHolder.getLocale();
        Object[] datos = {
            reserva.getAreaComun().getNombre(), reserva.getFecha().format(FECHA),
            reserva.getHoraInicio().format(HORA), reserva.getHoraFin().format(HORA)
        };
        String asunto = messageSource.getMessage(claveAsunto, null, locale);
        String texto = messageSource.getMessage(claveTexto, datos, locale);
        try {
            correoService.enviarCorreo(para, asunto, texto);
            return true;
        } catch (MessagingException | MailException exception) {
            return false;
        }
    }

    private EstadoReserva buscarEstado(String nombre) {
        return estadoReservaRepository.findByNombre(nombre)
                .orElseThrow(() -> new IllegalStateException("error.operacion"));
    }
}
