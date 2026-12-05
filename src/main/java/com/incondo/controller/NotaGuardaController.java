package com.incondo.controller;

import com.incondo.domain.NotaGuarda;
import com.incondo.service.UsuarioService;
import com.incondo.service.NotaGuardaService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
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
@RequestMapping("/nota")
public class NotaGuardaController {

    private final NotaGuardaService notaGuardaService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }

    private void cargar(Model model, String estado, String fecha, Locale locale) {
        model.addAttribute("notas", new ArrayList<>());
        model.addAttribute("prioridades", notaGuardaService.getPrioridades());
        model.addAttribute("estadoNotas", estado);
        model.addAttribute("fechaNotas", fecha);
        model.addAttribute("rutaIdioma", "/nota/listado");
        try {
            model.addAttribute("notas", notaGuardaService.listar(estado, fecha.isBlank() ? null : LocalDate.parse(fecha)));
        } catch (DateTimeParseException exception) {
            model.addAttribute("error", mensaje("error.historialFechaInvalida", locale));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", mensaje(exception.getMessage(), locale));
        } catch (IllegalStateException exception) {
            model.addAttribute("error", mensaje(exception.getMessage(), locale));
        }
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(defaultValue = "pendientes") String estado,
            @RequestParam(defaultValue = "") String fecha, Model model, Locale locale) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("notaGuarda", new NotaGuarda());
        cargar(model, estado, fecha, locale);
        return "nota/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid NotaGuarda notaGuarda, BindingResult bindingResult,
            @RequestParam(required = false) Integer idPrioridadNota,
            @RequestParam(defaultValue = "pendientes") String estado,
            @RequestParam(defaultValue = "") String fecha, Model model,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = "mensaje.notaGuardada";
        if (!bindingResult.hasErrors()) {
            try {
                notaGuardaService.save(notaGuarda, idPrioridadNota);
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
            if ("todoOk".equals(titulo)) {
                redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
                redirectAttributes.addAttribute("estado", estado);
                redirectAttributes.addAttribute("fecha", fecha);
                return "redirect:/nota/listado";
            }
        }
        cargar(model, estado, fecha, locale);
        if (!bindingResult.hasErrors()) {
            model.addAttribute(titulo, mensaje(clave, locale));
        }
        model.addAttribute("idPrioridadSeleccionada", idPrioridadNota);
        return "nota/listado";
    }

    @PostMapping("/atender")
    public String atender(@RequestParam Integer idNotaGuarda,
            @RequestParam(defaultValue = "pendientes") String estado,
            @RequestParam(defaultValue = "") String fecha,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = "mensaje.notaAtendida";
        try {
            notaGuardaService.atender(idNotaGuarda);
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
        redirectAttributes.addAttribute("estado", estado);
        redirectAttributes.addAttribute("fecha", fecha);
        return "redirect:/nota/listado";
    }
}
