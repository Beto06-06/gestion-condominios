package com.incondo.controller;

import com.incondo.domain.Persona;
import com.incondo.service.PersonaService;
import com.incondo.service.RelacionService;
import com.incondo.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
@RequestMapping("/persona")
public class PersonaController {

    private final PersonaService personaService;
    private final UsuarioService usuarioService;
    private final RelacionService relacionService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@RequestParam(name = "q", defaultValue = "") String busqueda, @RequestParam(name = "ver", required = false) Integer idPersonaSeleccionada, Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("personas", personaService.listar(busqueda));
        model.addAttribute("q", busqueda);
        model.addAttribute("ver", idPersonaSeleccionada);
        if (idPersonaSeleccionada != null) {
            try {
                model.addAttribute("seleccionada", personaService.get(idPersonaSeleccionada));
            } catch (IllegalArgumentException exception) {
                return "acceso_denegado";
            }
            model.addAttribute("relaciones", relacionService.porPersona(idPersonaSeleccionada));
            model.addAttribute("alquileres", relacionService.alquileresVigentes(idPersonaSeleccionada));
        }
        return "persona/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("persona", new Persona());
        return "persona/formulario";
    }

    @PostMapping("/buscar")
    public String buscar(Persona persona, Model model, Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        persona.setIdPersona(null);
        model.addAttribute("rutaIdioma", "/persona/nuevo");
        String cedula = PersonaService.cedulaNormalizada(persona.getCedula());
        if (cedula.isBlank() || cedula.length() > 30) {
            model.addAttribute("error", messageSource.getMessage("persona.buscarCedulaRequerida", null, locale));
            return "persona/formulario";
        }
        persona.setCedula(cedula);
        var existente = personaService.buscarPorCedula(cedula);
        if (existente.isPresent()) {
            return abrirExistente(existente.get(), locale, redirectAttributes);
        }
        var nombre = personaService.sugerirNombre(cedula);
        if (nombre.isPresent()) {
            persona.setNombreCompleto(nombre.get());
            model.addAttribute("avisoCedula", "persona.nombreSugerido");
        } else {
            model.addAttribute("avisoCedula", "persona.completarRegistro");
        }
        return "persona/formulario";
    }

    private String abrirExistente(Persona persona, Locale locale, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("persona.yaRegistrada", null, locale));
        return "redirect:/persona/listado?ver=" + persona.getIdPersona();
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Integer idPersona, Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        try {
            model.addAttribute("persona", personaService.get(idPersona));
        } catch (IllegalArgumentException exception) {
            return "acceso_denegado";
        }
        return "persona/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Persona persona, BindingResult bindingResult, Model model, Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("rutaIdioma", persona.getIdPersona() == null ? "/persona/nuevo" : "/persona/modificar/" + persona.getIdPersona());
        boolean esNueva = persona.getIdPersona() == null;
        if (esNueva) {
            var existente = personaService.buscarPorCedula(persona.getCedula());
            if (existente.isPresent()) {
                return abrirExistente(existente.get(), locale, redirectAttributes);
            }
        }
        if (bindingResult.hasErrors()) {
            return "persona/formulario";
        }
        String clave;
        try {
            var personaGuardada = personaService.save(persona);
            redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.guardado", null, locale));
            return "redirect:/persona/listado?ver=" + personaGuardada.getIdPersona();
        } catch (IllegalArgumentException exception) {
            clave = exception.getMessage();
        } catch (DataIntegrityViolationException exception) {
            clave = "error.operacion";
        }
        if (esNueva && ("error.cedulaDuplicada".equals(clave) || "error.operacion".equals(clave))) {
            var existente = personaService.buscarPorCedula(persona.getCedula());
            if (existente.isPresent()) {
                return abrirExistente(existente.get(), locale, redirectAttributes);
            }
        }
        model.addAttribute("error", messageSource.getMessage(clave, null, locale));
        return "persona/formulario";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPersona,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String mensaje = "mensaje.registroEliminado";
        try {
            personaService.delete(idPersona);
        } catch (IllegalArgumentException exception) {
            titulo = "error";
            mensaje = "error.noExiste";
        } catch (IllegalStateException exception) {
            titulo = "error";
            mensaje = "error.personaAsociado";
        } catch (Exception exception) {
            titulo = "error";
            mensaje = "error.operacion";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, locale));
        return "redirect:/persona/listado";
    }

}
