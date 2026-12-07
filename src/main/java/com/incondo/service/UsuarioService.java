package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.*;
import jakarta.servlet.http.HttpSession;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PersonaRepository personaRepository;
    private final EmpleadoService empleadoService;
    private final AccesoService accesoService;
    private final CuentaService cuentaService;
    private final HttpSession session;

    @Transactional(readOnly = true)
    public boolean sesionVigente() {
        var cuenta = accesoService.buscarUsuarioActual();
        if (cuenta.isEmpty()) {
            return false;
        }
        session.setAttribute("correoCuenta", cuenta.get().getCorreo());
        session.setAttribute("condominioCuenta", cuenta.get().getCondominio().getNombre());
        return true;
    }

    @Transactional(readOnly = true)
    public Usuario getActual() {
        return accesoService.getActual();
    }

    public boolean tieneRol(Usuario usuario, String nombre) {
        for (var rol : usuario.getRoles()) {
            if (nombre.equals(rol.getNombre())) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Usuario getResidente() {
        var usuario = getActual();
        if (!tieneRol(usuario, "Residente")) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return usuario;
    }

    private Usuario getAdministrador() {
        var usuario = getActual();
        if (!tieneRol(usuario, "Administrador")) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return usuario;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar(String busqueda, Integer idRol) {
        getAdministrador();
        String termino = PersonaService.texto(busqueda);
        var cuentas = usuarioRepository.buscarPorNombreOCorreo(accesoService.idCondominio(), termino);
        List<Usuario> resultado = new ArrayList<>();
        for (var cuenta : cuentas) {
            if (idRol == null || tieneRol(cuenta, idRol)) {
                cuenta.getRoles().size();
                resultado.add(cuenta);
            }
        }
        return resultado;
    }

    private boolean tieneRol(Usuario usuario, Integer idRol) {
        for (var rol : usuario.getRoles()) {
            if (rol.getIdRol().equals(idRol)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        getAdministrador();
        return rolRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Persona> getPersonasDisponibles() {
        getAdministrador();
        var ocupadas = new HashSet<Integer>();
        for (var usuario : usuarioRepository.findByCondominioIdCondominio(accesoService.idCondominio())) {
            ocupadas.add(usuario.getPersona().getIdPersona());
        }
        var disponibles = new ArrayList<Persona>();
        for (var persona : personaRepository.findByCondominioIdCondominioOrderByNombreCompletoAsc(accesoService.idCondominio())) {
            if (!ocupadas.contains(persona.getIdPersona())) {
                disponibles.add(persona);
            }
        }
        return disponibles;
    }

    @Transactional(readOnly = true)
    public Usuario get(Integer idUsuario) {
        getAdministrador();
        var cuenta = buscar(idUsuario);
        cuenta.getRoles().size();
        return cuenta;
    }

    private Usuario buscar(Integer idUsuario) {
        return usuarioRepository.findByIdUsuarioAndCondominioIdCondominio(idUsuario, accesoService.idCondominio())
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
    }

    private Persona getPersonaDisponible(Integer idPersona) {
        if (idPersona == null) {
            throw new IllegalArgumentException("error.campos");
        }
        var persona = personaRepository.findByIdPersonaAndCondominioIdCondominio(idPersona, accesoService.idCondominio())
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
        if (usuarioRepository.existsByPersonaIdPersona(idPersona)) {
            throw new IllegalArgumentException("error.usuarioPersonaDuplicada");
        }
        return persona;
    }

    private Set<Rol> obtenerRoles(List<Integer> idsRoles) {
        if (idsRoles == null || idsRoles.isEmpty()) {
            throw new IllegalArgumentException("error.usuarioRoles");
        }
        var roles = new HashSet<Rol>();
        for (Integer idRol : idsRoles) {
            roles.add(rolRepository.findById(idRol)
                    .orElseThrow(() -> new IllegalArgumentException("error.usuarioRoles")));
        }
        return roles;
    }

    private boolean incluyeAdministrador(Set<Rol> roles) {
        for (var rol : roles) {
            if ("Administrador".equals(rol.getNombre())) {
                return true;
            }
        }
        return false;
    }

    private void validarGuarda(Persona persona, Set<Rol> roles) {
        for (var rol : roles) {
            if ("Guarda".equals(rol.getNombre()) && !empleadoService.esGuardaActivo(persona.getIdPersona())) {
                throw new IllegalArgumentException("error.usuarioGuarda");
            }
        }
    }

    @Transactional(readOnly = true)
    public boolean cuentaCompartida(Integer idUsuario) {
        return cuentaService.compartida(get(idUsuario).getCuenta());
    }

    @Transactional
    public void save(Integer idUsuario, Integer idPersona, String correo, String contrasena, List<Integer> idsRoles) {
        var administrador = getAdministrador();
        var cuenta = idUsuario == null ? new Usuario() : buscar(idUsuario);
        var roles = obtenerRoles(idsRoles);
        if (administrador.getIdUsuario().equals(idUsuario)
                && !incluyeAdministrador(roles)) {
            throw new IllegalStateException("error.usuarioPropio");
        }
        var persona = idUsuario == null ? getPersonaDisponible(idPersona) : cuenta.getPersona();
        validarGuarda(persona, roles);
        if (idUsuario == null) {
            var identidad = cuentaService.vincular(persona, correo, contrasena);
            if (usuarioRepository.existsByCuentaIdCuentaAndCondominioIdCondominio(
                    identidad.getIdCuenta(), persona.getCondominio().getIdCondominio())) {
                throw new IllegalArgumentException("error.usuarioDuplicado");
            }
            cuenta.setCuenta(identidad);
            cuenta.setPersona(persona);
            cuenta.setCondominio(persona.getCondominio());
            cuenta.setActivo(true);
        } else {
            cuentaService.actualizar(cuenta.getCuenta(), correo, contrasena);
        }
        if (!cuenta.getRoles().equals(roles)) {
            cuenta.getRoles().clear();
            cuenta.getRoles().addAll(roles);
        }
        usuarioRepository.save(cuenta);
        usuarioRepository.flush();
    }

    @Transactional
    public void cambiarEstado(Integer idUsuario, boolean activo) {
        var administrador = getAdministrador();
        var cuenta = buscar(idUsuario);
        if (!activo && administrador.getIdUsuario().equals(idUsuario)) {
            throw new IllegalStateException("error.usuarioPropio");
        }
        if (activo) {
            validarGuarda(cuenta.getPersona(), cuenta.getRoles());
        }
        cuenta.setActivo(activo);
        usuarioRepository.save(cuenta);
        usuarioRepository.flush();
    }
}
