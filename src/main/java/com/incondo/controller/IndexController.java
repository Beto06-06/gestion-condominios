package com.incondo.controller;

import com.incondo.service.DashboardService;
import com.incondo.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final UsuarioService usuarioService;
    private final DashboardService dashboardService;

    @GetMapping("/")
    public String inicio() {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        return "redirect:" + usuarioService.inicio();
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("ocupadas", dashboardService.getFilialesOcupadas());
        model.addAttribute("desocupadas", dashboardService.getFilialesDesocupadas());
        model.addAttribute("visitas", dashboardService.getVisitasDentro());
        model.addAttribute("parqueos", dashboardService.getParqueosDisponibles());
        model.addAttribute("pendientes", dashboardService.getMantenimientosPendientes());
        model.addAttribute("reservas", dashboardService.getReservasHoy());
        model.addAttribute("rutaIdioma", "/dashboard");
        return "dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }
}
