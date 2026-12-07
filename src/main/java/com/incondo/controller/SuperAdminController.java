package com.incondo.controller;

import com.incondo.domain.AltaCondominio;
import com.incondo.domain.Cuenta;
import com.incondo.domain.Persona;
import com.incondo.service.AccesoService;
import com.incondo.service.SuperAdminService;
import jakarta.servlet.http.HttpSession;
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
@RequestMapping("/super-admin")
public class SuperAdminController {

    private final SuperAdminService superAdminService;
    private final AccesoService accesoService;
    private final MessageSource messageSource;

    private void cargar(Model model) {
        model.addAttribute("condominios", superAdminService.listarCondominios());
        model.addAttribute("superAdmins", superAdminService.listarSuperAdmins());
        model.addAttribute("rutaIdioma", "/super-admin");
        if (!model.containsAttribute("altaCondominio")) {
            model.addAttribute("altaCondominio", new AltaCondominio());
        }
        if (!model.containsAttribute("superAdmin")) {
            model.addAttribute("superAdmin", new Cuenta());
        }
    }

    @GetMapping
    public String listado(Model model, HttpSession session) {
        session.setAttribute("correoCuenta", accesoService.getSuperAdmin().getCorreo());
        cargar(model);
        return "superadmin/listado";
    }

    @PostMapping("/condominios/guardar")
    public String guardarCondominio(@Valid AltaCondominio altaCondominio,
            BindingResult bindingResult, @RequestParam String claveAdministrador,
            Model model, Locale locale, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                superAdminService.crearCondominio(altaCondominio.getCondominio().getNombre(), altaCondominio.getAdministrador(), claveAdministrador);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("condominio.creado", locale));
                return "redirect:/super-admin";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            } catch (Exception exception) {
                model.addAttribute("error", mensaje("error.operacion", locale));
            }
        }
        cargar(model);
        return "superadmin/listado";
    }

    @PostMapping("/condominios/estado")
    public String estado(@RequestParam Integer idCondominio, @RequestParam(defaultValue = "false") boolean activo,
            Locale locale, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String clave = activo ? "condominio.activado" : "condominio.desactivado";
        try {
            superAdminService.cambiarEstado(idCondominio, activo);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            titulo = "error";
            clave = exception.getMessage();
        } catch (Exception exception) {
            titulo = "error";
            clave = "error.operacion";
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
        return "redirect:/super-admin";
    }

    @PostMapping("/cuentas/guardar")
    public String guardarSuperAdmin(@Valid @ModelAttribute("superAdmin") Cuenta superAdmin, BindingResult bindingResult,
            @RequestParam String claveSuperAdmin, Model model, Locale locale, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                superAdminService.crearSuperAdmin(superAdmin, claveSuperAdmin);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
                return "redirect:/super-admin";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            } catch (Exception exception) {
                model.addAttribute("error", mensaje("error.operacion", locale));
            }
        }
        cargar(model);
        return "superadmin/listado";
    }

    private void cargarAdministradores(Integer idCondominio, Model model) {
        model.addAttribute("condominio", superAdminService.getCondominio(idCondominio));
        model.addAttribute("administradores", superAdminService.listarAdministradores(idCondominio));
        model.addAttribute("rutaIdioma", "/super-admin/condominios/" + idCondominio + "/administradores");
    }

    @GetMapping("/condominios/{idCondominio}/administradores")
    public String administradores(@PathVariable Integer idCondominio, Model model,
            Locale locale, RedirectAttributes redirectAttributes) {
        try {
            cargarAdministradores(idCondominio, model);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", mensaje(exception.getMessage(), locale));
            return "redirect:/super-admin";
        }
        model.addAttribute("administrador", new Persona());
        return "superadmin/administradores";
    }

    @PostMapping("/condominios/{idCondominio}/administradores/guardar")
    public String guardarAdministrador(@PathVariable Integer idCondominio,
            @Valid @ModelAttribute("administrador") Persona administrador, BindingResult bindingResult,
            @RequestParam String claveAdministrador, @RequestParam(required = false) Integer idReemplazo,
            Model model, Locale locale, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                superAdminService.guardarAdministrador(idCondominio, administrador, claveAdministrador, idReemplazo);
                redirectAttributes.addFlashAttribute("todoOk", mensaje("mensaje.guardado", locale));
                return "redirect:/super-admin/condominios/" + idCondominio + "/administradores";
            } catch (IllegalArgumentException | IllegalStateException exception) {
                model.addAttribute("error", mensaje(exception.getMessage(), locale));
            } catch (Exception exception) {
                model.addAttribute("error", mensaje("error.operacion", locale));
            }
        }
        try {
            cargarAdministradores(idCondominio, model);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", mensaje(exception.getMessage(), locale));
            return "redirect:/super-admin";
        }
        model.addAttribute("idReemplazo", idReemplazo);
        return "superadmin/administradores";
    }

    @PostMapping("/condominios/{idCondominio}/administradores/desactivar")
    public String desactivarAdministrador(@PathVariable Integer idCondominio, @RequestParam Integer idUsuario,
            Locale locale, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String clave = "usuario.desactivada";
        try {
            superAdminService.desactivarAdministrador(idCondominio, idUsuario);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            titulo = "error";
            clave = exception.getMessage();
        } catch (Exception exception) {
            titulo = "error";
            clave = "error.operacion";
        }
        redirectAttributes.addFlashAttribute(titulo, mensaje(clave, locale));
        return "redirect:/super-admin/condominios/" + idCondominio + "/administradores";
    }

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, messageSource.getMessage("error.operacion", null, locale), locale);
    }
}
