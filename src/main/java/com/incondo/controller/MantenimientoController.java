package com.incondo.controller;

import com.incondo.domain.ReporteMantenimiento;
import com.incondo.service.AreaComunService;
import com.incondo.service.MantenimientoService;
import com.incondo.service.MisFilialesService;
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
@RequestMapping("/mantenimiento")
public class MantenimientoController {

    private final MantenimientoService mantenimientoService;
    private final MisFilialesService misFilialesService;
    private final AreaComunService areaComunService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("reporteMantenimiento", new ReporteMantenimiento());
        cargarNuevo(model, null, null, "");
        return "mantenimiento/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid ReporteMantenimiento reporteMantenimiento, BindingResult bindingResult,
            @RequestParam(required = false) Integer idFilial, @RequestParam(required = false) Integer idAreaComun,
            @RequestParam(defaultValue = "") String tipoDestino, Model model, Locale locale,
            RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        if (!bindingResult.hasErrors()) {
            try {
                mantenimientoService.guardar(reporteMantenimiento.getDescripcion(), idFilial, idAreaComun);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("mantenimiento.guardado", locale));
                return "redirect:/mantenimiento/mis-reportes";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            } catch (Exception exception) {
                model.addAttribute("error", mensaje("error.operacion", locale));
            }
        }
        cargarNuevo(model, idFilial, idAreaComun, tipoDestino);
        return "mantenimiento/nuevo";
    }

    @GetMapping("/mis-reportes")
    public String misReportes(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("reportes", mantenimientoService.misReportes());
        model.addAttribute("rutaIdioma", "/mantenimiento/mis-reportes");
        return "mantenimiento/mis-reportes";
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) Integer idEstadoFiltro,
            @RequestParam(required = false) Integer verReporte, Model model, Locale locale) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        cargarListado(model, idEstadoFiltro, verReporte, locale);
        return "mantenimiento/listado";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Integer idReporteMantenimiento,
            @RequestParam(required = false) Integer idEstadoReporte,
            @RequestParam(required = false) Integer idEmpleadoPuesto,
            @RequestParam(required = false) Integer idEstadoFiltro,
            @RequestParam(defaultValue = "") String solucion, Model model, Locale locale,
            RedirectAttributes redirectAttributes) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        String error;
        try {
            mantenimientoService.actualizar(idReporteMantenimiento, idEstadoReporte, idEmpleadoPuesto, solucion);
            redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
            redirectAttributes.addAttribute("idEstadoFiltro", idEstadoFiltro);
            redirectAttributes.addAttribute("verReporte", idReporteMantenimiento);
            return "redirect:/mantenimiento/listado";
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error = exception.getMessage();
        } catch (Exception exception) {
            error = "error.operacion";
        }
        cargarListado(model, idEstadoFiltro, idReporteMantenimiento, locale);
        model.addAttribute("error", mensaje(error, locale));
        model.addAttribute("estadoSeleccionado", idEstadoReporte);
        model.addAttribute("responsableSeleccionado", idEmpleadoPuesto);
        model.addAttribute("solucionFormulario", solucion);
        return "mantenimiento/listado";
    }

    private void cargarNuevo(Model model, Integer idFilial, Integer idAreaComun, String tipoDestino) {
        var filiales = misFilialesService.listarActivas();
        var reportes = mantenimientoService.misReportes();
        model.addAttribute("filiales", filiales);
        model.addAttribute("areas", areaComunService.getAreas(false));
        model.addAttribute("reportesRecientes", reportes.subList(0, Math.min(3, reportes.size())));
        model.addAttribute("tipoDestino", tipoDestino.isEmpty() ? (filiales.isEmpty() ? "area" : "filial") : tipoDestino);
        model.addAttribute("filialSeleccionada", idFilial);
        model.addAttribute("areaSeleccionada", idAreaComun);
        model.addAttribute("rutaIdioma", "/mantenimiento/nuevo");
    }

    private void cargarListado(Model model, Integer idEstadoFiltro, Integer verReporte, Locale locale) {
        var estados = mantenimientoService.getEstados();
        model.addAttribute("estados", estados);
        model.addAttribute("idEstadoFiltro", idEstadoFiltro);
        model.addAttribute("verReporte", verReporte);
        model.addAttribute("rutaIdioma", "/mantenimiento/listado");
        try {
            model.addAttribute("reportes", mantenimientoService.listar(idEstadoFiltro));
            if (verReporte != null) {
                var reporte = mantenimientoService.get(verReporte);
                model.addAttribute("reporte", reporte);
                model.addAttribute("estadosDisponibles", mantenimientoService.estadosDisponibles(reporte, estados));
                model.addAttribute("estadoSeleccionado", reporte.getEstadoReporte().getIdEstadoReporte());
                model.addAttribute("responsables", mantenimientoService.getResponsables());
                model.addAttribute("responsableSeleccionado", reporte.getResponsable() == null ? null : reporte.getResponsable().getIdEmpleadoPuesto());
                model.addAttribute("solucionFormulario", reporte.getSolucion());
            }
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", mensaje(exception.getMessage(), locale));
        }
    }

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }
}
