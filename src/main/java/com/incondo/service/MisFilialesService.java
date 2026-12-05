package com.incondo.service;

import com.incondo.domain.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MisFilialesService {

    private final UsuarioService usuarioService;
    private final FilialService filialService;
    private final RelacionService relacionService;
    private final AlquilerService alquilerService;
    private final ParqueoService parqueoService;

    private void agregar(List<Filial> filiales, Filial filial) {
        for (var actual : filiales) {
            if (actual.getIdFilial().equals(filial.getIdFilial())) {
                return;
            }
        }
        filiales.add(filial);
    }

    private void preparar(Filial filial, List<PersonaFilial> relaciones) {
        filial.setRelacionUsuario("misFiliales.inquilino");
        filial.setViveUsuario(true);
        filial.setPropietarioUsuario(false);
        for (var relacion : relaciones) {
            if (relacion.getFilial().getIdFilial().equals(filial.getIdFilial())) {
                boolean propietario = "Propietario".equals(relacion.getTipoRelacion().getNombre());
                filial.setPropietarioUsuario(propietario);
                filial.setRelacionUsuario(propietario ? "misFiliales.propietario" : "misFiliales.residente");
                filial.setViveUsuario(relacion.isViveEnFilial());
            }
        }
        var hoy = LocalDate.now();
        List<Alquiler> vigentes = new ArrayList<>();
        for (var alquiler : alquilerService.porFilial(filial.getIdFilial())) {
            if (alquiler.getFechaSalida() == null && !alquiler.getFechaInicio().isAfter(hoy) && !alquiler.getFechaFin().isBefore(hoy)) {
                vigentes.add(alquiler);
            }
        }
        filial.setAlquileresVigentes(vigentes);
        filial.setParqueosAsignados(parqueoService.porFilial(filial.getIdFilial()));
    }

    @Transactional(readOnly = true)
    public List<Filial> listar() {
        Integer idPersona = usuarioService.getResidente().getPersona().getIdPersona();
        var relaciones = relacionService.porPersona(idPersona);
        List<Filial> filiales = new ArrayList<>();
        for (var vinculada : vinculadas(idPersona, relaciones)) {
            var filial = filialService.get(vinculada.getIdFilial());
            preparar(filial, relaciones);
            filiales.add(filial);
        }
        return filiales;
    }

    private List<Filial> vinculadas(Integer idPersona, List<PersonaFilial> relaciones) {
        List<Filial> filiales = new ArrayList<>();
        for (var relacion : relaciones) {
            agregar(filiales, relacion.getFilial());
        }
        for (var relacion : relacionService.alquileresVigentes(idPersona)) {
            agregar(filiales, relacion.getAlquiler().getFilial());
        }
        return filiales;
    }

    private List<Filial> vinculadas() {
        Integer idPersona = usuarioService.getResidente().getPersona().getIdPersona();
        return vinculadas(idPersona, relacionService.porPersona(idPersona));
    }

    @Transactional(readOnly = true)
    public List<Filial> listarActivas() {
        List<Filial> activas = new ArrayList<>();
        for (var filial : vinculadas()) {
            if (filial.isActivo()) {
                activas.add(filial);
            }
        }
        return activas;
    }

    @Transactional(readOnly = true)
    public Filial getPropia(Integer idFilial) {
        if (idFilial == null) {
            throw new IllegalArgumentException("error.campos");
        }
        for (var filial : vinculadas()) {
            if (filial.getIdFilial().equals(idFilial)) {
                if (!filial.isActivo()) {
                    throw new IllegalStateException("error.filialInactiva");
                }
                return filial;
            }
        }
        throw new IllegalStateException("error.filialAjena");
    }
}
