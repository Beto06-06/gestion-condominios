package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.*;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final VehiculoFilialRepository vehiculoFilialRepository;
    private final UsuarioService usuarioService;
    private final MisFilialesService misFilialesService;

    @Transactional(readOnly = true)
    public List<VehiculoFilial> listar() {
        var persona = usuarioService.getResidente().getPersona();
        return vehiculoFilialRepository.findByPersonaIdPersonaAndActivoTrueOrderByVehiculoPlacaAsc(persona.getIdPersona());
    }

    @Transactional(readOnly = true)
    public VehiculoFilial getPropio(Integer idVehiculoFilial) {
        var persona = usuarioService.getResidente().getPersona();
        var resultado = vehiculoFilialRepository.findById(idVehiculoFilial);
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        var relacion = resultado.get();
        if (!relacion.isActivo() || !relacion.getPersona().getIdPersona().equals(persona.getIdPersona())) {
            throw new IllegalStateException("error.vehiculoAjeno");
        }
        return relacion;
    }

    private void normalizar(Vehiculo formulario) {
        formulario.setPlaca(PersonaService.texto(formulario.getPlaca()).toUpperCase(Locale.ROOT));
        formulario.setMarca(PersonaService.texto(formulario.getMarca()));
        formulario.setModelo(PersonaService.texto(formulario.getModelo()));
        formulario.setColor(PersonaService.texto(formulario.getColor()));
        if (formulario.getMarca().isEmpty() || formulario.getModelo().isEmpty() || formulario.getColor().isEmpty()) {
            throw new IllegalArgumentException("error.vehiculoDatos");
        }
    }

    private VehiculoFilial obtenerRelacion(String placa) {
        var vehiculoExistente = vehiculoRepository.findByPlacaIgnoreCase(placa);
        if (!vehiculoExistente.isPresent()) {
            return new VehiculoFilial();
        }
        var vehiculo = vehiculoExistente.get();
        var resultado = vehiculoFilialRepository.findByVehiculoIdVehiculo(vehiculo.getIdVehiculo());
        var relacion = resultado.isPresent() ? resultado.get() : new VehiculoFilial();
        if (resultado.isPresent() && relacion.isActivo()) {
            throw new IllegalStateException("error.vehiculoRegistrado");
        }
        relacion.setVehiculo(vehiculo);
        return relacion;
    }

    private Vehiculo guardarVehiculo(VehiculoFilial relacion, Vehiculo formulario) {
        var vehiculo = relacion.getVehiculo() == null ? new Vehiculo() : relacion.getVehiculo();
        if (vehiculo.getIdVehiculo() != null && !vehiculo.getPlaca().equalsIgnoreCase(formulario.getPlaca())) {
            throw new IllegalArgumentException("error.vehiculoPlacaFija");
        }
        vehiculo.setPlaca(formulario.getPlaca());
        vehiculo.setMarca(formulario.getMarca());
        vehiculo.setModelo(formulario.getModelo());
        vehiculo.setColor(formulario.getColor());
        vehiculo = vehiculoRepository.save(vehiculo);
        vehiculoRepository.flush();
        return vehiculo;
    }

    @Transactional
    public void save(Integer idVehiculoFilial, Vehiculo formulario, Integer idFilial) {
        var persona = usuarioService.getResidente().getPersona();
        var filial = misFilialesService.getPropia(idFilial);
        normalizar(formulario);
        var relacion = idVehiculoFilial == null ? obtenerRelacion(formulario.getPlaca()) : getPropio(idVehiculoFilial);
        relacion.setVehiculo(guardarVehiculo(relacion, formulario));
        relacion.setPersona(persona);
        relacion.setFilial(filial);
        relacion.setActivo(true);
        vehiculoFilialRepository.save(relacion);
        vehiculoFilialRepository.flush();
    }

    @Transactional
    public void desactivar(Integer idVehiculoFilial) {
        var relacion = getPropio(idVehiculoFilial);
        relacion.setActivo(false);
        vehiculoFilialRepository.save(relacion);
        vehiculoFilialRepository.flush();
    }
}
