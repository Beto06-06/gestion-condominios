package com.incondo.service;

import com.incondo.domain.EmpleadoPuesto;
import com.incondo.domain.EstadoReporte;
import com.incondo.domain.ReporteMantenimiento;
import com.incondo.repository.EstadoReporteRepository;
import com.incondo.repository.ReporteMantenimientoRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MantenimientoService {

    private final AccesoService accesoService;

    private static final String PENDIENTE = "Pendiente";
    private static final String EN_PROCESO = "En proceso";
    private static final String FINALIZADO = "Finalizado";

    private final ReporteMantenimientoRepository reporteRepository;
    private final EstadoReporteRepository estadoRepository;
    private final UsuarioService usuarioService;
    private final MisFilialesService misFilialesService;
    private final AreaComunService areaComunService;
    private final EmpleadoService empleadoService;

    @Transactional(readOnly = true)
    public List<ReporteMantenimiento> misReportes() {
        var persona = usuarioService.getResidente().getPersona();
        return reporteRepository.findByPersonaIdPersonaOrderByFechaReporteDescIdReporteMantenimientoDesc(persona.getIdPersona());
    }

    @Transactional
    public void guardar(String descripcion, Integer idFilial, Integer idAreaComun) {
        var persona = usuarioService.getResidente().getPersona();
        if ((idFilial == null) == (idAreaComun == null)) {
            throw new IllegalArgumentException("error.mantenimientoUbicacion");
        }
        var reporte = new ReporteMantenimiento();
        reporte.setPersona(persona);
        reporte.setDescripcion(descripcion.trim());
        reporte.setFechaReporte(LocalDateTime.now().withNano(0));
        reporte.setEstadoReporte(estadoRepository.findByNombre(PENDIENTE)
                .orElseThrow(() -> new IllegalStateException("error.mantenimientoEstado")));
        if (idFilial != null) {
            reporte.setFilial(misFilialesService.getPropia(idFilial));
        } else {
            reporte.setAreaComun(areaComunService.get(idAreaComun));
        }
        reporteRepository.save(reporte);
    }

    @Transactional(readOnly = true)
    public List<ReporteMantenimiento> listar(Integer idEstadoReporte) {
        verificarAdministrador();
        if (idEstadoReporte == null) {
            return reporteRepository.findByPersonaCondominioIdCondominioOrderByFechaReporteDescIdReporteMantenimientoDesc(accesoService.idCondominio());
        }
        buscarEstado(idEstadoReporte);
        return reporteRepository.findByEstadoReporteIdEstadoReporteAndPersonaCondominioIdCondominioOrderByFechaReporteDescIdReporteMantenimientoDesc(idEstadoReporte, accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public ReporteMantenimiento get(Integer idReporteMantenimiento) {
        verificarAdministrador();
        return reporteRepository.findByIdReporteMantenimientoAndPersonaCondominioIdCondominio(idReporteMantenimiento, accesoService.idCondominio())
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
    }

    @Transactional(readOnly = true)
    public List<EstadoReporte> getEstados() {
        verificarAdministrador();
        return estadoRepository.findAllByOrderByIdEstadoReporteAsc();
    }

    @Transactional(readOnly = true)
    public List<EmpleadoPuesto> getResponsables() {
        verificarAdministrador();
        return empleadoService.getAsignacionesMantenimiento();
    }

    public List<EstadoReporte> estadosDisponibles(ReporteMantenimiento reporte, List<EstadoReporte> estados) {
        List<EstadoReporte> disponibles = new ArrayList<>();
        String actual = reporte.getEstadoReporte().getNombre();
        for (var estado : estados) {
            if (permiteEstado(actual, estado.getNombre())) {
                disponibles.add(estado);
            }
        }
        return disponibles;
    }

    @Transactional
    public void actualizar(Integer idReporteMantenimiento, Integer idEstadoReporte, Integer idEmpleadoPuesto, String solucion) {
        var reporte = get(idReporteMantenimiento);
        var estado = buscarEstado(idEstadoReporte);
        String estadoNuevo = estado.getNombre();
        if (!permiteEstado(reporte.getEstadoReporte().getNombre(), estadoNuevo)) {
            throw new IllegalStateException("error.mantenimientoTransicion");
        }
        reporte.setResponsable(buscarResponsable(idEmpleadoPuesto, estadoNuevo));
        if (FINALIZADO.equals(estadoNuevo)) {
            cerrar(reporte, solucion);
        }
        reporte.setEstadoReporte(estado);
        reporteRepository.save(reporte);
    }

    private void verificarAdministrador() {
        var usuario = usuarioService.getActual();
        if (!usuarioService.tieneRol(usuario, "Administrador")) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
    }

    private EstadoReporte buscarEstado(Integer idEstadoReporte) {
        if (idEstadoReporte == null) {
            throw new IllegalArgumentException("error.mantenimientoEstado");
        }
        return estadoRepository.findById(idEstadoReporte)
                .orElseThrow(() -> new IllegalArgumentException("error.mantenimientoEstado"));
    }

    private boolean permiteEstado(String actual, String nuevo) {
        if (PENDIENTE.equals(actual)) {
            return PENDIENTE.equals(nuevo) || EN_PROCESO.equals(nuevo);
        }
        if (EN_PROCESO.equals(actual)) {
            return EN_PROCESO.equals(nuevo) || FINALIZADO.equals(nuevo);
        }
        return false;
    }

    private EmpleadoPuesto buscarResponsable(Integer idEmpleadoPuesto, String estado) {
        if (idEmpleadoPuesto != null) {
            return empleadoService.getResponsableMantenimiento(idEmpleadoPuesto);
        }
        if (!PENDIENTE.equals(estado)) {
            throw new IllegalArgumentException("error.mantenimientoResponsable");
        }
        return null;
    }

    private void cerrar(ReporteMantenimiento reporte, String solucion) {
        if (solucion == null || solucion.isBlank()) {
            throw new IllegalArgumentException("error.mantenimientoSolucion");
        }
        reporte.setSolucion(solucion.trim());
        reporte.setFechaCierre(LocalDateTime.now().withNano(0));
    }
}
