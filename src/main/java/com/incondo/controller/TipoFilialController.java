package com.incondo.controller;

import com.incondo.domain.TipoFilial;
import com.incondo.service.TipoFilialService;
import com.incondo.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/filial/tipos")
public class TipoFilialController {

    private final TipoFilialService tipoFilialService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    private void cargar(Model model, TipoFilial tipoFilial) {
        model.addAttribute("tipoFilial", tipoFilial);
        model.addAttribute("editar", tipoFilial.getIdTipoFilial());
        model.addAttribute("condominio", tipoFilialService.getCondominio());
        model.addAttribute("clasificaciones", tipoFilialService.listarClasificaciones());
        model.addAttribute("tipos", tipoFilialService.listar());
        model.addAttribute("rutaIdioma", "/filial/tipos");
    }

    @GetMapping
    public String listado(@RequestParam(required = false) Integer editar, Model model, Locale locale) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        TipoFilial tipoFilial = new TipoFilial();
        if (editar != null) {
            try {
                tipoFilial = tipoFilialService.get(editar);
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            }
        }
        cargar(model, tipoFilial);
        return "filial/tipos";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid TipoFilial tipoFilial, BindingResult bindingResult, Model model,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        if (!bindingResult.hasErrors()) {
            try {
                tipoFilialService.save(tipoFilial);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
                return "redirect:/filial/tipos";
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            }
        }
        cargar(model, tipoFilial);
        return "filial/tipos";
    }

    @PostMapping("/clasificar")
    public String clasificar(@RequestParam Integer idTipoCondominio, Locale locale,
            RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        try {
            tipoFilialService.clasificar(idTipoCondominio);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", mensaje(exception.getMessage(), locale));
        }
        return "redirect:/filial/tipos";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idTipoFilial, Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = "mensaje.registroEliminado";
        try {
            tipoFilialService.delete(idTipoFilial);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            titulo = "error";
            clave = exception.getMessage();
        } catch (Exception exception) {
            titulo = "error";
            clave = "error.operacion";
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
        return "redirect:/filial/tipos";
    }

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }
}
