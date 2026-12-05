package com.incondo.service;

import com.incondo.domain.*;
import com.incondo.repository.*;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PersonaRepository personaRepository;
    private final EmpleadoService empleadoService;
    private final PasswordEncoder passwordEncoder;
    private final HttpSession session;

    @Transactional(readOnly = true)
    public boolean sesionVigente() {
        var cuenta = buscarCuentaActual();
        if (cuenta.isEmpty()) {
            return false;
        }
        var usuario = cuenta.get();
        var permisosVigentes = UsuarioDetailsService.permisos(usuario);
        var permisosSesion = SecurityContextHolder.getContext().getAuthentication().getAuthorities();
        if (!permisosSesion.containsAll(permisosVigentes)) {
            return false;
        }
        for (var permiso : permisosSesion) {
            if (permiso.getAuthority().startsWith("ROLE_") && !permisosVigentes.contains(permiso)) {
                return false;
            }
        }
        session.setAttribute("correoCuenta", usuario.getCorreo());
        return true;
    }

    @Transactional(readOnly = true)
    public Usuario getActual() {
        return buscarCuentaActual()
                .orElseThrow(() -> new IllegalStateException("error.usuarioAcceso"));
    }

    private Optional<Usuario> buscarCuentaActual() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            return Optional.empty();
        }
        try {
            var cuenta = usuarioRepository.findById(Integer.valueOf(autenticacion.getName()));
            return cuenta.filter(Usuario::isActivo);
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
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

    @Transactional(readOnly = true)
    public String inicio() {
        var usuario = getActual();
        if (tieneRol(usuario, "Administrador")) {
            return "/persona/listado";
        }
        if (tieneRol(usuario, "Guarda")) {
            return "/visita/dentro";
        }
        if (tieneRol(usuario, "Residente")) {
            return "/mis-filiales";
        }
        return "/acceso_denegado";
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
        var cuentas = usuarioRepository.findByPersonaNombreCompletoContainingIgnoreCaseOrCorreoContainingIgnoreCaseOrderByPersonaNombreCompletoAsc(
                termino, termino);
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
        for (var usuario : usuarioRepository.findAll()) {
            ocupadas.add(usuario.getPersona().getIdPersona());
        }
        var disponibles = new ArrayList<Persona>();
        for (var persona : personaRepository.findAllByOrderByNombreCompletoAsc()) {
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
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
    }

    private Persona getPersonaDisponible(Integer idPersona) {
        if (idPersona == null) {
            throw new IllegalArgumentException("error.campos");
        }
        if (usuarioRepository.existsByPersonaIdPersona(idPersona)) {
            throw new IllegalArgumentException("error.usuarioPersonaDuplicada");
        }
        return personaRepository.findById(idPersona)
                .orElseThrow(() -> new IllegalArgumentException("error.noExiste"));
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

    private void validarCorreo(String correo, Integer idUsuario) {
        var duplicada = usuarioRepository.findByCorreoIgnoreCase(correo);
        if (duplicada.isPresent() && !duplicada.get().getIdUsuario().equals(idUsuario)) {
            throw new IllegalArgumentException("error.usuarioCorreoDuplicado");
        }
    }

    private void asignarClave(Usuario cuenta, String contrasena) {
        if (contrasena == null || contrasena.isBlank()) {
            if (cuenta.getIdUsuario() == null) {
                throw new IllegalArgumentException("error.usuarioClave");
            }
            return;
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("error.usuarioClaveLarga");
        }
        cuenta.setContrasena(passwordEncoder.encode(contrasena));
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
        String correoNormalizado = PersonaService.texto(correo).toLowerCase(Locale.ROOT);
        validarCorreo(correoNormalizado, idUsuario);
        asignarClave(cuenta, contrasena);
        if (idUsuario == null) {
            cuenta.setPersona(persona);
            cuenta.setActivo(true);
        }
        cuenta.setCorreo(correoNormalizado);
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
