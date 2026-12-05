package com.incondo.controller;

import com.incondo.domain.Vehiculo;
import com.incondo.service.UsuarioService;
import com.incondo.service.*;
import jakarta.validation.Valid;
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
@RequestMapping("/vehiculo")
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final UsuarioService usuarioService;
    private final MisFilialesService misFilialesService;
    private final MessageSource messageSource;

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }

    private void cargar(Model model, Integer editar, Integer idFilial) {
        model.addAttribute("vehiculos", vehiculoService.listar());
        model.addAttribute("filiales", misFilialesService.listarActivas());
        model.addAttribute("editar", editar);
        model.addAttribute("idFilialSeleccionada", idFilial);
        model.addAttribute("rutaIdioma", "/vehiculo/listado");
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) Integer editar, Model model, Locale locale) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        var vehiculo = new Vehiculo();
        Integer idFilial = null;
        if (editar != null) {
            try {
                var relacion = vehiculoService.getPropio(editar);
                vehiculo = relacion.getVehiculo();
                idFilial = relacion.getFilial().getIdFilial();
            } catch (IllegalArgumentException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
                editar = null;
            } catch (IllegalStateException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
                editar = null;
            }
        }
        model.addAttribute("vehiculo", vehiculo);
        cargar(model, editar, idFilial);
        return "vehiculo/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Vehiculo vehiculo, BindingResult bindingResult,
            @RequestParam(required = false) Integer idVehiculoFilial,
            @RequestParam(required = false) Integer idFilial, Model model,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = "mensaje.vehiculoGuardado";
        if (!bindingResult.hasErrors()) {
            try {
                vehiculoService.save(idVehiculoFilial, vehiculo, idFilial);
            } catch (IllegalArgumentException exception) {
                titulo = "error";
                clave = exception.getMessage();
            } catch (IllegalStateException exception) {
                titulo = "error";
                clave = exception.getMessage();
            } catch (DataIntegrityViolationException exception) {
                titulo = "error";
                clave = "error.vehiculoRegistrado";
            } catch (Exception exception) {
                titulo = "error";
                clave = "error.operacion";
            }
            if ("todoOk".equals(titulo)) {
                redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
                return "redirect:/vehiculo/listado";
            }
            model.addAttribute(titulo, mensaje(clave, locale));
        }
        cargar(model, idVehiculoFilial, idFilial);
        return "vehiculo/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idVehiculoFilial,
            Locale locale, RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String titulo = "todoOk";
        String clave = "mensaje.vehiculoBaja";
        try {
            vehiculoService.desactivar(idVehiculoFilial);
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
        return "redirect:/vehiculo/listado";
    }
}
