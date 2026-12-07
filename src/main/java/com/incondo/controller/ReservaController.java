package com.incondo.controller;

import com.incondo.domain.AreaComun;
import com.incondo.domain.Reserva;
import com.incondo.service.AreaComunService;
import com.incondo.service.ReservaService;
import com.incondo.service.UsuarioService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reserva")
public class ReservaController {

    private final ReservaService reservaService;
    private final AreaComunService areaComunService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/nueva")
    public String nueva(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        if (!model.containsAttribute("reserva")) {
            var reserva = new Reserva();
            reserva.setAreaComun(new AreaComun());
            model.addAttribute("reserva", reserva);
        }
        cargarFormulario(model);
        return "reserva/nueva";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Reserva reserva, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        if (bindingResult.hasErrors()) {
            if (reserva.getAreaComun() == null) {
                reserva.setAreaComun(new AreaComun());
            }
            cargarFormulario(model);
            return "reserva/nueva";
        }

        try {
            boolean correoEnviado = reservaService.save(reserva);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("reserva.guardada"));
            if (!correoEnviado) {
                redirectAttributes.addFlashAttribute("avisoCorreo", mensaje("reserva.correoPendiente"));
            }
            return "redirect:/reserva/mis-reservas";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("reserva", reserva);
            redirectAttributes.addFlashAttribute("error", mensaje(exception.getMessage()));
            return "redirect:/reserva/nueva";
        }
    }

    @GetMapping("/mis-reservas")
    public String misReservas(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("proximas", reservaService.getProximas());
        model.addAttribute("pasadas", reservaService.getPasadas());
        model.addAttribute("rutaIdioma", "/reserva/mis-reservas");
        return "reserva/mis-reservas";
    }

    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Integer idReserva, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        try {
            boolean correoEnviado = reservaService.cancelar(idReserva);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("reserva.cancelada"));
            if (!correoEnviado) {
                redirectAttributes.addFlashAttribute("avisoCorreo", mensaje("reserva.correoCancelacionPendiente"));
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("error", mensaje(exception.getMessage()));
        }
        return "redirect:/reserva/mis-reservas";
    }

    private void cargarFormulario(Model model) {
        model.addAttribute("areas", areaComunService.getAreas(true));
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("rutaIdioma", "/reserva/nueva");
    }

    private String mensaje(String clave) {
        var locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }
}
