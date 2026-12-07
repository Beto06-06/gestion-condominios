package com.incondo.controller;

import com.incondo.service.AccesoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/seleccionar-condominio")
public class AccesoController {

    private final AccesoService accesoService;
    private final MessageSource messageSource;

    @GetMapping
    public String listado(Model model) {
        model.addAttribute("accesos", accesoService.listarAccesos());
        model.addAttribute("rutaIdioma", "/seleccionar-condominio");
        return "seleccionar_condominio";
    }

    @PostMapping
    public String seleccionar(@RequestParam Integer idCondominio, HttpServletRequest request,
            HttpServletResponse response, Locale locale, RedirectAttributes redirectAttributes) {
        try {
            accesoService.seleccionar(idCondominio, request, response);
            return "redirect:/";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage(exception.getMessage(), null, locale));
            return "redirect:/seleccionar-condominio";
        }
    }
}
