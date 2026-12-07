package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VisitaService {

    private final AccesoService accesoService;

    private final PersonaRepository personaRepository;
    private final VisitanteRepository visitanteRepository;
    private final VehiculoRepository vehiculoRepository;
    private final VisitaRepository visitaRepository;
    private final VisitaParqueoRepository visitaParqueoRepository;
    private final PersonaService personaService;
    private final FilialService filialService;
    private final EmpleadoService empleadoService;
    private final ParqueoService parqueoService;

    @Transactional(readOnly = true)
    public Optional<Persona> buscarPersona(String cedula) {
        return personaRepository.findByCedulaAndCondominioIdCondominio(PersonaService.cedulaNormalizada(cedula), accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public boolean estaDentro(String cedula) {
        var resultado = visitanteRepository.findByPersonaCedulaAndPersonaCondominioIdCondominio(PersonaService.cedulaNormalizada(cedula), accesoService.idCondominio());
        return resultado.isPresent() && visitaRepository.existsByVisitanteIdVisitanteAndFechaSalidaIsNull(resultado.get().getIdVisitante());
    }

    private void prepararParqueos(List<Visita> visitas) {
        for (Visita visita : visitas) {
            var resultado = visitaParqueoRepository.findByVisitaIdVisita(visita.getIdVisita());
            visita.setParqueoAsignado(resultado.isPresent() ? resultado.get().getParqueo() : null);
        }
    }

    @Transactional(readOnly = true)
    public List<Visita> listarDentro() {
        var visitas = visitaRepository.findByFechaSalidaIsNullAndFilialCondominioIdCondominioOrderByFechaIngresoDescIdVisitaDesc(accesoService.idCondominio());
        prepararParqueos(visitas);
        return visitas;
    }

    @Transactional(readOnly = true)
    public long contarIngresosHoy() {
        var hoy = LocalDate.now();
        return visitaRepository.countByFechaIngresoBetweenAndFilialCondominioIdCondominio(hoy.atStartOfDay(), hoy.atTime(23, 59, 59), accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public List<Visita> historial(LocalDate desde, LocalDate hasta, Integer idFilial, String cedula) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("error.historialFechas");
        }
        if (idFilial != null) {
            filialService.get(idFilial);
        }
        String cedulaNormalizada = PersonaService.cedulaNormalizada(cedula);
        if (!PersonaService.texto(cedula).isEmpty() && cedulaNormalizada.isEmpty()) {
            throw new IllegalArgumentException("error.campos");
        }
        var visitas = visitaRepository.consultarHistorial(desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.atTime(23, 59, 59), idFilial, cedulaNormalizada, accesoService.idCondominio());
        prepararParqueos(visitas);
        return visitas;
    }

    @Transactional
    public void registrarSalida(Integer idVisita) {
        var resultado = visitaRepository.findByIdVisitaAndFilialCondominioIdCondominio(idVisita, accesoService.idCondominio());
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        var visita = resultado.get();
        if (visita.getFechaSalida() != null) {
            throw new IllegalStateException("error.visitaSalidaRegistrada");
        }
        var salida = LocalDateTime.now().withNano(0);
        if (salida.isBefore(visita.getFechaIngreso())) {
            throw new IllegalStateException("error.visitaSalidaAnterior");
        }
        visita.setFechaSalida(salida);
        visitaRepository.save(visita);
        visitaRepository.flush();
    }

    private Persona obtenerPersona(Persona formulario) {
        var resultado = personaRepository.findByCedulaAndCondominioIdCondominio(formulario.getCedula(), accesoService.idCondominio());
        if (resultado.isPresent()) {
            var persona = resultado.get();
            if (!PersonaService.texto(persona.getNombreCompleto()).equalsIgnoreCase(formulario.getNombreCompleto())) {
                throw new IllegalArgumentException("error.visitaIdentidad");
            }
            return persona;
        }
        var persona = new Persona();
        persona.setCedula(formulario.getCedula());
        persona.setNombreCompleto(formulario.getNombreCompleto());
        persona.setCondominio(accesoService.getActual().getCondominio());
        persona = personaRepository.save(persona);
        personaRepository.flush();
        return persona;
    }

    private Visitante obtenerVisitante(Persona persona) {
        var resultado = visitanteRepository.findByPersonaCedulaAndPersonaCondominioIdCondominio(persona.getCedula(), accesoService.idCondominio());
        if (resultado.isPresent()) {
            return resultado.get();
        }
        var visitante = new Visitante();
        visitante.setPersona(persona);
        visitante = visitanteRepository.save(visitante);
        visitanteRepository.flush();
        return visitante;
    }

    private Parqueo validarVehiculo(boolean llegaEnVehiculo, String placa, Integer idParqueo) {
        if (!llegaEnVehiculo) {
            if (!PersonaService.texto(placa).isEmpty() || idParqueo != null) {
                throw new IllegalArgumentException("error.visitaSinVehiculo");
            }
            return null;
        }
        if (PersonaService.texto(placa).isEmpty()) {
            throw new IllegalArgumentException("error.visitaPlaca");
        }
        if (PersonaService.texto(placa).length() > 20) {
            throw new IllegalArgumentException("error.visitaPlaca");
        }
        return parqueoService.getDisponibleVisita(idParqueo);
    }

    private Vehiculo obtenerVehiculo(String placa) {
        String placaNormalizada = PersonaService.texto(placa).toUpperCase(Locale.ROOT);
        var resultado = vehiculoRepository.findByPlacaIgnoreCaseAndCondominioIdCondominio(placaNormalizada, accesoService.idCondominio());
        if (resultado.isPresent()) {
            return resultado.get();
        }
        var vehiculo = new Vehiculo();
        vehiculo.setPlaca(placaNormalizada);
        vehiculo.setCondominio(accesoService.getActual().getCondominio());
        vehiculo = vehiculoRepository.save(vehiculo);
        vehiculoRepository.flush();
        return vehiculo;
    }

    private void guardarParqueo(Visita visita, Parqueo parqueo) {
        if (parqueo == null) {
            return;
        }
        var asignacion = new VisitaParqueo();
        asignacion.setVisita(visita);
        asignacion.setParqueo(parqueo);
        visitaParqueoRepository.save(asignacion);
        visitaParqueoRepository.flush();
    }

    @Transactional
    public Visita save(Persona formulario, Integer idFilial,
            boolean llegaEnVehiculo, String placa, Integer idParqueo) {
        personaService.normalizar(formulario);
        if (idFilial == null) {
            throw new IllegalArgumentException("error.campos");
        }
        var filial = filialService.getActiva(idFilial);
        var guarda = empleadoService.buscarGuardaActual()
                .orElseThrow(() -> new IllegalStateException("error.visitaGuarda"));
        var parqueo = validarVehiculo(llegaEnVehiculo, placa, idParqueo);
        var persona = obtenerPersona(formulario);
        var visitante = obtenerVisitante(persona);
        if (visitaRepository.existsByVisitanteIdVisitanteAndFechaSalidaIsNull(visitante.getIdVisitante())) {
            throw new IllegalStateException("error.visitanteDentro");
        }
        var visita = new Visita();
        visita.setVisitante(visitante);
        visita.setFilial(filial);
        visita.setEmpleadoPuesto(guarda);
        visita.setVehiculo(llegaEnVehiculo ? obtenerVehiculo(placa) : null);
        visita.setFechaIngreso(LocalDateTime.now().withNano(0));
        visita = visitaRepository.save(visita);
        visitaRepository.flush();
        guardarParqueo(visita, parqueo);
        return visita;
    }
}
