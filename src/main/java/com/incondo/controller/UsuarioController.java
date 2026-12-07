package com.incondo.controller;

import com.incondo.domain.Cuenta;
import com.incondo.domain.Usuario;
import com.incondo.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }

    private void cargar(Model model, String busqueda, Integer rol, Usuario cuenta,
            Integer idPersona, List<Integer> idsRoles) {
        model.addAttribute("usuarios", usuarioService.listar(busqueda, rol));
        model.addAttribute("roles", usuarioService.getRoles());
        model.addAttribute("idUsuarioActual", usuarioService.getActual().getIdUsuario());
        model.addAttribute("editar", cuenta == null ? null : cuenta.getIdUsuario());
        model.addAttribute("compartida", cuenta != null && usuarioService.cuentaCompartida(cuenta.getIdUsuario()));
        model.addAttribute("nombrePersona", cuenta == null ? "" : cuenta.getPersona().getNombreCompleto());
        model.addAttribute("personasDisponibles", cuenta == null ? usuarioService.getPersonasDisponibles() : List.of());
        model.addAttribute("idPersonaSeleccionada", idPersona);
        model.addAttribute("idsSeleccionados", idsRoles == null ? List.of() : idsRoles);
        model.addAttribute("q", busqueda);
        model.addAttribute("rolFiltro", rol);
        model.addAttribute("rutaIdioma", "/usuario/listado");
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(name = "q", defaultValue = "") String busqueda,
            @RequestParam(required = false) Integer rol, @RequestParam(required = false) Integer editar,
            Model model, Locale locale) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        Cuenta formulario = new Cuenta();
        Usuario cuenta = null;
        List<Integer> idsRoles = new ArrayList<>();
        if (editar != null) {
            try {
                cuenta = usuarioService.get(editar);
                formulario.setCorreo(cuenta.getCorreo());
                for (var rolCuenta : cuenta.getRoles()) {
                    idsRoles.add(rolCuenta.getIdRol());
                }
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            }
        }
        model.addAttribute("usuario", formulario);
        cargar(model, busqueda, rol, cuenta, null, idsRoles);
        return "usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuario") Cuenta usuario, BindingResult bindingResult,
            @RequestParam(required = false) Integer idUsuario, @RequestParam(required = false) Integer idPersona,
            @RequestParam(required = false) List<Integer> idsRoles,
            @RequestParam(name = "q", defaultValue = "") String busqueda,
            @RequestParam(required = false) Integer rol, Model model, Locale locale,
            RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        Usuario cuenta = null;
        try {
            if (idUsuario != null) {
                cuenta = usuarioService.get(idUsuario);
            }
            if (!bindingResult.hasErrors()) {
                usuarioService.save(idUsuario, idPersona, usuario.getCorreo(), usuario.getContrasena(), idsRoles);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
                redirectAttributes.addAttribute("q", busqueda);
                redirectAttributes.addAttribute("rol", rol);
                return "redirect:/usuario/listado";
            }
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", mensaje(exception.getMessage(), locale));
        } catch (IllegalStateException exception) {
            model.addAttribute("error", mensaje(exception.getMessage(), locale));
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("error", mensaje("error.usuarioDuplicado", locale));
        }
        usuario.setContrasena(null);
        cargar(model, busqueda, rol, cuenta, idPersona, idsRoles);
        return "usuario/listado";
    }

    @PostMapping("/estado")
    public String estado(@RequestParam Integer idUsuario, @RequestParam boolean activo,
            @RequestParam(name = "q", defaultValue = "") String busqueda, @RequestParam(required = false) Integer rol,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = activo ? "usuario.activada" : "usuario.desactivada";
        try {
            usuarioService.cambiarEstado(idUsuario, activo);
        } catch (IllegalArgumentException exception) {
            titulo = "error";
            clave = exception.getMessage();
        } catch (IllegalStateException exception) {
            titulo = "error";
            clave = exception.getMessage();
        } catch (Exception exception) {
            titulo = "error";
            clave = "error.operacion";
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
        redirectAttributes.addAttribute("q", busqueda);
        redirectAttributes.addAttribute("rol", rol);
        return "redirect:/usuario/listado";
    }
}
