package com.incondo.controller;

import com.incondo.domain.Torre;
import com.incondo.service.TorreService;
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
@RequestMapping("/filial/torres")
public class TorreController {

    private final TorreService torreService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    private void cargar(Model model, Torre torre) {
        model.addAttribute("torres", torreService.listar());
        model.addAttribute("torre", torre);
        model.addAttribute("editar", torre.getIdTorre());
        model.addAttribute("rutaIdioma", "/filial/torres");
    }

    @GetMapping
    public String listado(@RequestParam(required = false) Integer editar, Model model, Locale locale) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        Torre torre = new Torre();
        if (editar != null) {
            try {
                torre = torreService.get(editar);
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            }
        }
        cargar(model, torre);
        return "filial/torres";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Torre torre, BindingResult bindingResult,
            Model model, Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        if (!bindingResult.hasErrors()) {
            try {
                torreService.save(torre);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
                return "redirect:/filial/torres";
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            } catch (Exception exception) {
                model.addAttribute("error", mensaje("error.operacion", locale));
            }
        }
        cargar(model, torre);
        return "filial/torres";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idTorre, Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = "mensaje.registroEliminado";
        try {
            torreService.delete(idTorre);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            titulo = "error";
            clave = exception.getMessage();
        } catch (Exception exception) {
            titulo = "error";
            clave = "error.operacion";
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
        return "redirect:/filial/torres";
    }

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }
}
