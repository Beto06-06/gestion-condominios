package com.incondo.service;

import com.incondo.domain.Usuario;
import com.incondo.repository.UsuarioRepository;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        var resultado = usuarioRepository.findByCorreoIgnoreCaseAndActivoTrue(PersonaService.texto(correo));
        if (!resultado.isPresent()) {
            throw new UsernameNotFoundException("Usuario no encontrado.");
        }
        var usuario = resultado.get();
        return new User(usuario.getIdUsuario().toString(), usuario.getContrasena(), permisos(usuario));
    }

    static ArrayList<SimpleGrantedAuthority> permisos(Usuario usuario) {
        var permisos = new ArrayList<SimpleGrantedAuthority>();
        for (var rol : usuario.getRoles()) {
            permisos.add(new SimpleGrantedAuthority("ROLE_" + rol.getNombre()));
        }
        return permisos;
    }
}
