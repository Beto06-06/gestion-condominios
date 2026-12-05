package com.incondo.service;

import com.incondo.domain.Usuario;
import com.incondo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Usuario getActual() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        var resultado = usuarioRepository.findByCorreoIgnoreCaseAndActivoTrue(autenticacion.getName());
        if (!resultado.isPresent()) {
            throw new IllegalStateException("error.usuarioAcceso");
        }
        return resultado.get();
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
}
