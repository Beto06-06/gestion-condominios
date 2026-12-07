package com.incondo.service;

import com.incondo.domain.Cuenta;
import com.incondo.domain.Persona;
import com.incondo.repository.CuentaRepository;
import com.incondo.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    private String normalizarCorreo(String correo) {
        return PersonaService.texto(correo).toLowerCase(Locale.ROOT);
    }

    private String codificar(String contrasena) {
        if (contrasena == null || contrasena.isBlank()) {
            throw new IllegalArgumentException("error.usuarioClave");
        }
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("error.usuarioClaveLarga");
        }
        return passwordEncoder.encode(contrasena);
    }

    @Transactional
    public Cuenta vincular(Persona persona, String correo, String contrasena) {
        String correoNormalizado = normalizarCorreo(correo);
        var existente = cuentaRepository.findByCorreoIgnoreCase(correoNormalizado);
        if (existente.isPresent()) {
            var cuenta = existente.get();
            if (cuenta.isSuperAdmin() || !persona.getCedula().equals(cuenta.getCedula())
                    || (contrasena != null && !contrasena.isBlank())) {
                throw new IllegalArgumentException("error.usuarioCorreoDuplicado");
            }
            return cuenta;
        }
        var cuenta = new Cuenta();
        cuenta.setCedula(persona.getCedula());
        cuenta.setCorreo(correoNormalizado);
        cuenta.setContrasena(codificar(contrasena));
        return cuentaRepository.saveAndFlush(cuenta);
    }

    @Transactional(readOnly = true)
    public boolean compartida(Cuenta cuenta) {
        return usuarioRepository.countByCuentaIdCuenta(cuenta.getIdCuenta()) > 1;
    }

    @Transactional
    public void actualizar(Cuenta cuenta, String correo, String contrasena) {
        String correoNormalizado = normalizarCorreo(correo);
        boolean cambioClave = contrasena != null && !contrasena.isBlank();
        if (correoNormalizado.equals(cuenta.getCorreo()) && !cambioClave) {
            return;
        }
        if (compartida(cuenta)) {
            throw new IllegalStateException("error.cuentaCompartida");
        }
        var existente = cuentaRepository.findByCorreoIgnoreCase(correoNormalizado);
        if (existente.isPresent() && !existente.get().getIdCuenta().equals(cuenta.getIdCuenta())) {
            throw new IllegalArgumentException("error.usuarioCorreoDuplicado");
        }
        cuenta.setCorreo(correoNormalizado);
        if (cambioClave) {
            cuenta.setContrasena(codificar(contrasena));
        }
        cuentaRepository.saveAndFlush(cuenta);
    }

    @Transactional
    public void crearSuperAdmin(String nombre, String correo, String contrasena) {
        String correoNormalizado = normalizarCorreo(correo);
        if (cuentaRepository.findByCorreoIgnoreCase(correoNormalizado).isPresent()) {
            throw new IllegalArgumentException("error.usuarioCorreoDuplicado");
        }
        var cuenta = new Cuenta();
        cuenta.setNombre(PersonaService.texto(nombre));
        cuenta.setCorreo(correoNormalizado);
        cuenta.setContrasena(codificar(contrasena));
        cuenta.setSuperAdmin(true);
        cuentaRepository.saveAndFlush(cuenta);
    }
}
