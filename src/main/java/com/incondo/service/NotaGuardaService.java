package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotaGuardaService {

    private final AccesoService accesoService;

    private final NotaGuardaRepository notaGuardaRepository;
    private final PrioridadNotaRepository prioridadNotaRepository;
    private final EmpleadoPuestoRepository empleadoPuestoRepository;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<PrioridadNota> getPrioridades() {
        return prioridadNotaRepository.findAllByOrderByIdPrioridadNotaAsc();
    }

    private Usuario getUsuarioNotas(boolean registrar) {
        var usuario = usuarioService.getActual();
        boolean guarda = usuarioService.tieneRol(usuario, "Guarda");
        boolean administrador = usuarioService.tieneRol(usuario, "Administrador");
        if (!guarda && (!administrador || registrar)) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return usuario;
    }

    private boolean enHorario(Turno turno, LocalTime hora) {
        var inicio = turno.getHoraInicio();
        var fin = turno.getHoraFin();
        if (inicio.isBefore(fin)) {
            return !hora.isBefore(inicio) && hora.isBefore(fin);
        }
        return !hora.isBefore(inicio) || hora.isBefore(fin);
    }

    private EmpleadoPuesto getAsignacion(Usuario usuario, boolean soloSeguridad, LocalTime hora) {
        EmpleadoPuesto seleccionada = null;
        for (var asignacion : empleadoPuestoRepository.findByEmpleadoPersonaIdPersonaAndEmpleadoActivoTrue(usuario.getPersona().getIdPersona())) {
            if (soloSeguridad && !"Seguridad".equals(asignacion.getPuesto().getNombre())) {
                continue;
            }
            if (enHorario(asignacion.getTurno(), hora)) {
                if (seleccionada != null) {
                    throw new IllegalStateException("error.notaTurnoAmbiguo");
                }
                seleccionada = asignacion;
            }
        }
        if (seleccionada == null) {
            throw new IllegalStateException("error.notaSinTurno");
        }
        return seleccionada;
    }

    private void validarEstado(String estado) {
        if (!"todas".equals(estado) && !"pendientes".equals(estado) && !"atendidas".equals(estado)) {
            throw new IllegalArgumentException("error.notaFiltro");
        }
    }

    private List<NotaGuarda> ordenar(List<NotaGuarda> notas, String estado) {
        List<NotaGuarda> urgentes = new ArrayList<>();
        List<NotaGuarda> normales = new ArrayList<>();
        List<NotaGuarda> atendidas = new ArrayList<>();
        for (var nota : notas) {
            if (nota.getFechaAtencion() != null) {
                if (!"pendientes".equals(estado)) {
                    atendidas.add(nota);
                }
            } else if (!"atendidas".equals(estado)) {
                if ("Urgente".equals(nota.getPrioridadNota().getNombre())) {
                    urgentes.add(nota);
                } else {
                    normales.add(nota);
                }
            }
        }
        urgentes.addAll(normales);
        urgentes.addAll(atendidas);
        return urgentes;
    }

    @Transactional(readOnly = true)
    public List<NotaGuarda> listar(String estado, LocalDate fecha) {
        getUsuarioNotas(false);
        validarEstado(estado);
        var notas = fecha == null ? notaGuardaRepository.listar(accesoService.idCondominio())
                : notaGuardaRepository.buscarPorFecha(fecha.atStartOfDay(), fecha.atTime(23, 59, 59), accesoService.idCondominio());
        return ordenar(notas, estado);
    }

    @Transactional
    public void save(NotaGuarda formulario, Integer idPrioridadNota) {
        var usuario = getUsuarioNotas(true);
        if (idPrioridadNota == null) {
            throw new IllegalArgumentException("error.campos");
        }
        var prioridad = prioridadNotaRepository.findById(idPrioridadNota);
        if (!prioridad.isPresent()) {
            throw new IllegalArgumentException("error.campos");
        }
        var ahora = LocalDateTime.now().withNano(0);
        var nota = new NotaGuarda();
        nota.setTexto(formulario.getTexto().trim());
        nota.setPrioridadNota(prioridad.get());
        nota.setEmpleadoPuesto(getAsignacion(usuario, true, ahora.toLocalTime()));
        nota.setFechaRegistro(ahora);
        notaGuardaRepository.save(nota);
        notaGuardaRepository.flush();
    }

    @Transactional
    public void atender(Integer idNotaGuarda) {
        var usuario = getUsuarioNotas(false);
        var resultado = notaGuardaRepository.findByIdNotaGuardaAndEmpleadoPuestoEmpleadoPersonaCondominioIdCondominio(idNotaGuarda, accesoService.idCondominio());
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        var nota = resultado.get();
        if (nota.getFechaAtencion() != null) {
            throw new IllegalStateException("error.notaAtendida");
        }
        var ahora = LocalDateTime.now().withNano(0);
        if (ahora.isBefore(nota.getFechaRegistro())) {
            throw new IllegalStateException("error.notaFecha");
        }
        boolean soloSeguridad = !usuarioService.tieneRol(usuario, "Administrador");
        nota.setEmpleadoAtendio(getAsignacion(usuario, soloSeguridad, ahora.toLocalTime()));
        nota.setFechaAtencion(ahora);
        notaGuardaRepository.save(nota);
        notaGuardaRepository.flush();
    }
}
