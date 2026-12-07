package com.incondo.service;

import com.incondo.domain.Usuario;
import com.incondo.repository.CuentaRepository;
import com.incondo.repository.UsuarioRepository;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final CuentaRepository cuentaRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        var resultado = cuentaRepository.findByCorreoIgnoreCase(PersonaService.texto(correo));
        if (!resultado.isPresent()) {
            throw new UsernameNotFoundException("Usuario no encontrado.");
        }
        var cuenta = resultado.get();
        String rol = "SuperAdmin";
        if (!cuenta.isSuperAdmin()) {
            var accesos = usuarioRepository.listarAccesosActivos(cuenta.getIdCuenta());
            if (accesos.isEmpty()) {
                throw new UsernameNotFoundException("Usuario no encontrado.");
            }
            rol = "Seleccion";
        }
        return User.withUsername(cuenta.getIdCuenta().toString()).password(cuenta.getContrasena()).roles(rol).build();
    }

    static ArrayList<SimpleGrantedAuthority> permisos(Usuario usuario) {
        var permisos = new ArrayList<SimpleGrantedAuthority>();
        for (var rol : usuario.getRoles()) {
            permisos.add(new SimpleGrantedAuthority("ROLE_" + rol.getNombre()));
        }
        return permisos;
    }
}
