package com.incondo.service;

import com.incondo.domain.Condominio;
import com.incondo.domain.TipoCondominio;
import com.incondo.domain.TipoFilial;
import com.incondo.repository.CondominioRepository;
import com.incondo.repository.TipoCondominioRepository;
import com.incondo.repository.TipoFilialRepository;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TipoFilialService {

    private final AccesoService accesoService;
    private final CondominioRepository condominioRepository;
    private final TipoCondominioRepository tipoCondominioRepository;
    private final TipoFilialRepository tipoFilialRepository;

    @Transactional(readOnly = true)
    public Condominio getCondominio() {
        return accesoService.getActual().getCondominio();
    }

    @Transactional(readOnly = true)
    public List<TipoCondominio> listarClasificaciones() {
        return tipoCondominioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<TipoFilial> listar() {
        return tipoFilialRepository.findByCondominioIdCondominioOrderByNombreAsc(accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public TipoFilial get(Integer idTipoFilial) {
        var resultado = tipoFilialRepository.findByIdTipoFilialAndCondominioIdCondominio(idTipoFilial, accesoService.idCondominio());
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        return resultado.get();
    }

    @Transactional
    public void clasificar(Integer idTipoCondominio) {
        var resultado = tipoCondominioRepository.findById(idTipoCondominio);
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.campos");
        }
        var tipo = resultado.get();
        var condominio = getCondominio();
        condominio.setTipoCondominio(tipo);
        condominioRepository.save(condominio);
    }

    @Transactional
    public void save(TipoFilial formulario) {
        var condominio = getCondominio();
        String nombre = PersonaService.texto(formulario.getNombre());
        var existente = tipoFilialRepository.findByNombreIgnoreCaseAndCondominioIdCondominio(nombre, condominio.getIdCondominio());
        if (existente.isPresent() && !Objects.equals(existente.get().getIdTipoFilial(), formulario.getIdTipoFilial())) {
            throw new IllegalArgumentException("error.tipoFilialDuplicado");
        }
        var tipo = formulario.getIdTipoFilial() == null ? new TipoFilial() : get(formulario.getIdTipoFilial());
        tipo.setCondominio(condominio);
        tipo.setNombre(nombre);
        String nombreEn = PersonaService.texto(formulario.getNombreEn());
        tipo.setNombreEn(nombreEn.isEmpty() ? null : nombreEn);
        try {
            tipoFilialRepository.saveAndFlush(tipo);
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalArgumentException("error.tipoFilialDuplicado", exception);
        }
    }

    @Transactional
    public void delete(Integer idTipoFilial) {
        var tipo = get(idTipoFilial);
        try {
            tipoFilialRepository.delete(tipo);
            tipoFilialRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("error.tipoFilialEnUso", exception);
        }
    }
}
