package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.PersonaFilialRepository;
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
    private final PersonaFilialRepository personaFilialRepository;

    private void agregar(List<Filial> filiales, Filial filial) {
        for (var actual : filiales) {
            if (actual.getIdFilial().equals(filial.getIdFilial())) {
                return;
            }
        }
        filiales.add(filialService.get(filial.getIdFilial()));
    }

    private void preparar(Filial filial, Integer idPersona) {
        filial.setRelacionUsuario("misFiliales.inquilino");
        filial.setViveUsuario(true);
        filial.setPropietarioUsuario(false);
        for (var relacion : personaFilialRepository.findByPersonaIdPersonaOrderByFilialNumeroAsc(idPersona)) {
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
        List<Filial> filiales = new ArrayList<>();
        for (var relacion : relacionService.porPersona(idPersona)) {
            agregar(filiales, relacion.getFilial());
        }
        for (var relacion : relacionService.alquileresVigentes(idPersona)) {
            agregar(filiales, relacion.getAlquiler().getFilial());
        }
        for (var filial : filiales) {
            preparar(filial, idPersona);
        }
        return filiales;
    }

    @Transactional(readOnly = true)
    public Filial getPropia(Integer idFilial) {
        if (idFilial == null) {
            throw new IllegalArgumentException("error.campos");
        }
        for (var filial : listar()) {
            if (filial.getIdFilial().equals(idFilial)) {
                return filial;
            }
        }
        throw new IllegalStateException("error.filialAjena");
    }
}
