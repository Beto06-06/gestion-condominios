package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.*;
import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FilialService {

    private final AccesoService accesoService;

    private final FilialRepository filialRepository;
    private final TorreRepository torreRepository;
    private final TipoFilialRepository tipoFilialRepository;
    private final PersonaFilialRepository personaFilialRepository;
    private final AlquilerRepository alquilerRepository;

    @Transactional(readOnly = true)
    public List<Filial> listar() {
        var filiales = filialRepository.findByCondominioIdCondominioOrderByNumeroAsc(accesoService.idCondominio());
        for (Filial filial : filiales) {
            ocupacion(filial);
        }
        return filiales;
    }

    @Transactional(readOnly = true)
    public Filial get(Integer idFilial) {
        var busquedaFilial = filialRepository.findByIdFilialAndCondominioIdCondominio(idFilial, accesoService.idCondominio());
        if (!busquedaFilial.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        var filial = busquedaFilial.get();
        ocupacion(filial);
        return filial;
    }

    @Transactional(readOnly = true)
    public List<Filial> listarActivas() {
        return filialRepository.findByActivoTrueAndCondominioIdCondominioOrderByNumeroAsc(accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public Filial getActiva(Integer idFilial) {
        if (idFilial == null) {
            throw new IllegalArgumentException("error.campos");
        }
        var filial = filialRepository.findByIdFilialAndCondominioIdCondominio(idFilial, accesoService.idCondominio())
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
        if (!filial.isActivo()) {
            throw new IllegalStateException("error.filialInactiva");
        }
        return filial;
    }

    private void ocupacion(Filial filial) {
        String estado = "ocupacion.desocupada";
        LocalDate hoy = LocalDate.now();
        if (alquilerRepository.existsByFilialIdFilialAndFechaSalidaIsNullAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(filial.getIdFilial(), hoy, hoy)) {
            estado = "ocupacion.inquilino";
        } else if (personaFilialRepository.existsByFilialIdFilialAndTipoRelacionNombreAndViveEnFilialTrue(filial.getIdFilial(), "Propietario")) {
            estado = "ocupacion.propietario";
        } else if (personaFilialRepository.existsByFilialIdFilialAndViveEnFilialTrue(filial.getIdFilial())) {
            estado = "ocupacion.residente";
        }
        filial.setOcupacion(estado);
    }

    @Transactional
    public Filial save(Filial filialFormulario, Integer idTorre, Integer idTipoFilial) {
        String numero = PersonaService.texto(filialFormulario.getNumero()).toUpperCase(Locale.ROOT);
        var filialExistente = filialRepository.findByNumeroIgnoreCaseAndCondominioIdCondominio(numero, accesoService.idCondominio());
        if (filialExistente.isPresent() && !Objects.equals(filialExistente.get().getIdFilial(), filialFormulario.getIdFilial())) {
            throw new IllegalArgumentException("error.filialDuplicada");
        }
        var filial = filialFormulario.getIdFilial() == null ? new Filial() : get(filialFormulario.getIdFilial());
        filial.setNumero(numero);
        filial.setActivo(filialFormulario.isActivo());
        var busquedaTorre = torreRepository.findByIdTorreAndCondominioIdCondominio(idTorre, accesoService.idCondominio());
        if (!busquedaTorre.isPresent()) {
            throw new IllegalArgumentException("error.campos");
        }
        filial.setTorre(busquedaTorre.get());
        var busquedaTipo = getTipoFilial(idTipoFilial);
        if (!busquedaTipo.isPresent()) {
            throw new IllegalArgumentException("error.campos");
        }
        filial.setTipoFilial(busquedaTipo.get());
        filial.setCondominio(accesoService.getActual().getCondominio());
        filial = filialRepository.save(filial);
        filialRepository.flush();
        return filial;
    }

    @Transactional(readOnly = true)
    public List<Torre> getTorres() {
        return torreRepository.findByCondominioIdCondominioOrderByNombreAsc(accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public Optional<Torre> getTorre(Integer idTorre) {
        return torreRepository.findByIdTorreAndCondominioIdCondominio(idTorre, accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public List<TipoFilial> getTiposFilial() {
        return tipoFilialRepository.findByCondominioIdCondominioOrderByNombreAsc(accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public Optional<TipoFilial> getTipoFilial(Integer idTipoFilial) {
        return tipoFilialRepository.findByIdTipoFilialAndCondominioIdCondominio(idTipoFilial, accesoService.idCondominio());
    }

    @Transactional
    public void delete(Integer idFilial) {
        if (!filialRepository.existsByIdFilialAndCondominioIdCondominio(idFilial, accesoService.idCondominio())) {
            throw new IllegalArgumentException("error.noExiste");
        }
        try {
            filialRepository.deleteById(idFilial);
            filialRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("error.filialAsociado", exception);
        }
    }

}
