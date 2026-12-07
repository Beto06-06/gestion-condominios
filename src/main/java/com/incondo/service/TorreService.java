package com.incondo.service;

import com.incondo.domain.Torre;
import com.incondo.repository.TorreRepository;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TorreService {

    private final AccesoService accesoService;

    private final TorreRepository torreRepository;

    @Transactional(readOnly = true)
    public List<Torre> listar() {
        return torreRepository.findByCondominioIdCondominioOrderByNombreAsc(accesoService.idCondominio());
    }

    @Transactional(readOnly = true)
    public Torre get(Integer idTorre) {
        var resultado = torreRepository.findByIdTorreAndCondominioIdCondominio(idTorre, accesoService.idCondominio());
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        return resultado.get();
    }

    @Transactional
    public void save(Torre formulario) {
        String nombre = PersonaService.texto(formulario.getNombre());
        var duplicada = torreRepository.findByNombreIgnoreCaseAndCondominioIdCondominio(nombre, accesoService.idCondominio());
        if (duplicada.isPresent() && !Objects.equals(duplicada.get().getIdTorre(), formulario.getIdTorre())) {
            throw new IllegalArgumentException("error.torreDuplicada");
        }
        var torre = formulario.getIdTorre() == null ? new Torre() : get(formulario.getIdTorre());
        torre.setNombre(nombre);
        try {
            torre.setCondominio(accesoService.getActual().getCondominio());
            torreRepository.save(torre);
            torreRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalArgumentException("error.torreDuplicada", exception);
        }
    }

    @Transactional
    public void delete(Integer idTorre) {
        var torre = get(idTorre);
        try {
            torreRepository.delete(torre);
            torreRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException("error.torreEnUso", exception);
        }
    }
}
