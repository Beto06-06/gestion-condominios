package com.incondo.service;

import com.incondo.domain.Cuenta;
import com.incondo.domain.Usuario;
import com.incondo.repository.CuentaRepository;
import com.incondo.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccesoService {

    private final CuentaRepository cuentaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SecurityContextRepository securityContextRepository;

    private Authentication autenticacion() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean tienePermiso(String permiso) {
        var autenticacion = autenticacion();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            return false;
        }
        for (var rol : autenticacion.getAuthorities()) {
            if (permiso.equals(rol.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Cuenta getSuperAdmin() {
        if (!tienePermiso("ROLE_SuperAdmin")) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        var resultado = cuentaRepository.findById(Integer.valueOf(autenticacion().getName()));
        if (!resultado.isPresent()) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        var cuenta = resultado.get();
        if (!cuenta.isSuperAdmin()) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return cuenta;
    }

    private Integer cuentaEnSeleccion() {
        if (!tienePermiso("ROLE_Seleccion")) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return Integer.valueOf(autenticacion().getName());
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarAccesos() {
        return usuarioRepository.listarAccesosActivos(cuentaEnSeleccion());
    }

    @Transactional(readOnly = true)
    public Usuario seleccionar(Integer idCondominio) {
        var resultado = usuarioRepository.buscarAccesoActivo(cuentaEnSeleccion(), idCondominio);
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.condominioAcceso");
        }
        var usuario = resultado.get();
        if (usuario.getRoles().isEmpty()) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        // Carga los roles antes de cerrar la transaccion.
        usuario.getRoles().size();
        return usuario;
    }

    @Transactional(readOnly = true)
    public void seleccionar(Integer idCondominio, HttpServletRequest request, HttpServletResponse response) {
        var usuario = seleccionar(idCondominio);
        var autenticacion = UsernamePasswordAuthenticationToken.authenticated(
                usuario.getIdUsuario().toString(), null, permisos(usuario));
        var contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacion);
        SecurityContextHolder.setContext(contexto);
        securityContextRepository.saveContext(contexto, request, response);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuarioActual() {
        var autenticacion = autenticacion();
        if (autenticacion == null || !autenticacion.isAuthenticated()
                || tienePermiso("ROLE_SuperAdmin") || tienePermiso("ROLE_Seleccion")) {
            return Optional.empty();
        }
        try {
            var resultado = usuarioRepository.findByIdUsuarioAndActivoTrueAndCondominioActivoTrue(
                    Integer.valueOf(autenticacion.getName()));
            if (!resultado.isPresent()) {
                return Optional.empty();
            }
            var usuario = resultado.get();
            var permisos = autenticacion.getAuthorities();
            var vigentes = UsuarioDetailsService.permisos(usuario);
            if (permisos.size() == vigentes.size() && permisos.containsAll(vigentes)) {
                return Optional.of(usuario);
            }
            return Optional.empty();
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }

    @Transactional(readOnly = true)
    public Usuario getActual() {
        var resultado = buscarUsuarioActual();
        if (!resultado.isPresent()) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return resultado.get();
    }

    @Transactional(readOnly = true)
    public Integer idCondominio() {
        return getActual().getCondominio().getIdCondominio();
    }

    public List<SimpleGrantedAuthority> permisos(Usuario usuario) {
        return UsuarioDetailsService.permisos(usuario);
    }

    public String inicio() {
        if (tienePermiso("ROLE_SuperAdmin")) {
            return "/super-admin";
        }
        if (tienePermiso("ROLE_Seleccion")) {
            return "/seleccionar-condominio";
        }
        if (tienePermiso("ROLE_Administrador")) {
            return "/dashboard";
        }
        if (tienePermiso("ROLE_Guarda")) {
            return "/visita/dentro";
        }
        if (tienePermiso("ROLE_Residente")) {
            return "/mis-filiales";
        }
        return "/acceso_denegado";
    }
}
