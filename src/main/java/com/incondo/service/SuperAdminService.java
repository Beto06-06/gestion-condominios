package com.incondo.service;

import com.incondo.domain.Condominio;
import com.incondo.domain.Cuenta;
import com.incondo.domain.Persona;
import com.incondo.domain.Usuario;
import com.incondo.repository.CondominioRepository;
import com.incondo.repository.CuentaRepository;
import com.incondo.repository.PersonaRepository;
import com.incondo.repository.RolRepository;
import com.incondo.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SuperAdminService {

    private final AccesoService accesoService;
    private final CuentaService cuentaService;
    private final CondominioRepository condominioRepository;
    private final CuentaRepository cuentaRepository;
    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    @Transactional(readOnly = true)
    public List<Condominio> listarCondominios() {
        accesoService.getSuperAdmin();
        return condominioRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Cuenta> listarSuperAdmins() {
        accesoService.getSuperAdmin();
        return cuentaRepository.findBySuperAdminTrueOrderByNombreAsc();
    }

    @Transactional
    public void crearCondominio(String nombre, Persona administrador, String contrasena) {
        accesoService.getSuperAdmin();
        String nombreNormalizado = PersonaService.texto(nombre);
        if (condominioRepository.existsByNombreIgnoreCase(nombreNormalizado)) {
            throw new IllegalArgumentException("error.condominioDuplicado");
        }
        if (PersonaService.texto(administrador.getCorreo()).isEmpty()) {
            throw new IllegalArgumentException("error.campos");
        }
        var condominio = new Condominio();
        condominio.setNombre(nombreNormalizado);
        condominio = condominioRepository.save(condominio);
        crearAdministrador(condominio, administrador, contrasena);
    }

    private Usuario crearAdministrador(Condominio condominio, Persona formulario, String contrasena) {
        String correo = PersonaService.texto(formulario.getCorreo());
        if (correo.isEmpty()) {
            throw new IllegalArgumentException("error.campos");
        }
        var persona = buscarPersona(condominio, formulario);
        var usuario = usuarioRepository.findByPersonaIdPersona(persona.getIdPersona()).orElse(null);
        var cuenta = cuentaService.vincular(persona, correo, contrasena);
        if (usuario == null) {
            usuario = new Usuario();
            usuario.setPersona(persona);
            usuario.setCondominio(condominio);
            usuario.setCuenta(cuenta);
        } else if (!usuario.getCuenta().getIdCuenta().equals(cuenta.getIdCuenta())) {
            throw new IllegalArgumentException("error.usuarioPersonaDuplicada");
        }
        var resultadoRol = rolRepository.findByNombre("Administrador");
        if (!resultadoRol.isPresent()) {
            throw new IllegalStateException("error.usuarioRoles");
        }
        usuario.setActivo(true);
        usuario.getRoles().add(resultadoRol.get());
        return usuarioRepository.saveAndFlush(usuario);
    }

    private Persona buscarPersona(Condominio condominio, Persona formulario) {
        String cedula = PersonaService.cedulaNormalizada(formulario.getCedula());
        if (cedula.isEmpty()) {
            throw new IllegalArgumentException("error.campos");
        }
        var existente = personaRepository.findByCedulaAndCondominioIdCondominio(cedula, condominio.getIdCondominio());
        if (existente.isPresent()) {
            var persona = existente.get();
            if (!persona.getNombreCompleto().equalsIgnoreCase(PersonaService.texto(formulario.getNombreCompleto()))) {
                throw new IllegalArgumentException("error.personaExistente");
            }
            return persona;
        }
        var persona = new Persona();
        persona.setNombreCompleto(PersonaService.texto(formulario.getNombreCompleto()));
        persona.setCedula(cedula);
        persona.setCorreo(PersonaService.texto(formulario.getCorreo()));
        persona.setCondominio(condominio);
        return personaRepository.save(persona);
    }

    @Transactional(readOnly = true)
    public Condominio getCondominio(Integer idCondominio) {
        accesoService.getSuperAdmin();
        var resultado = condominioRepository.findById(idCondominio);
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        return resultado.get();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarAdministradores(Integer idCondominio) {
        var condominio = getCondominio(idCondominio);
        return usuarioRepository.findByCondominioIdCondominioAndRolesNombreOrderByPersonaNombreCompletoAsc(
                condominio.getIdCondominio(), "Administrador");
    }

    private Usuario getAdministrador(Integer idCondominio, Integer idUsuario) {
        var resultado = usuarioRepository.findByIdUsuarioAndCondominioIdCondominio(idUsuario, idCondominio);
        if (!resultado.isPresent()) {
            throw new IllegalArgumentException("error.noExiste");
        }
        var usuario = resultado.get();
        for (var rol : usuario.getRoles()) {
            if ("Administrador".equals(rol.getNombre())) {
                return usuario;
            }
        }
        throw new IllegalArgumentException("error.noExiste");
    }

    @Transactional
    public void guardarAdministrador(Integer idCondominio, Persona persona, String contrasena, Integer idReemplazo) {
        var condominio = getCondominio(idCondominio);
        var anterior = idReemplazo == null ? null : getAdministrador(idCondominio, idReemplazo);
        var nuevo = crearAdministrador(condominio, persona, contrasena);
        if (anterior != null) {
            if (anterior.getIdUsuario().equals(nuevo.getIdUsuario())) {
                throw new IllegalArgumentException("error.administradorMismo");
            }
            anterior.setActivo(false);
            usuarioRepository.save(anterior);
        }
    }

    @Transactional
    public void desactivarAdministrador(Integer idCondominio, Integer idUsuario) {
        accesoService.getSuperAdmin();
        var administrador = getAdministrador(idCondominio, idUsuario);
        administrador.setActivo(false);
        usuarioRepository.save(administrador);
    }

    @Transactional
    public void cambiarEstado(Integer idCondominio, boolean activo) {
        var condominio = getCondominio(idCondominio);
        condominio.setActivo(activo);
        condominioRepository.save(condominio);
    }

    @Transactional
    public void crearSuperAdmin(Cuenta formulario, String contrasena) {
        accesoService.getSuperAdmin();
        if (PersonaService.texto(formulario.getNombre()).isEmpty()) {
            throw new IllegalArgumentException("error.campos");
        }
        cuentaService.crearSuperAdmin(formulario.getNombre(), formulario.getCorreo(), contrasena);
    }
}
