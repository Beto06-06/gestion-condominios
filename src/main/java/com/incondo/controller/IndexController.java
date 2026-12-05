package com.incondo.controller;

import com.incondo.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final UsuarioService usuarioService;

    @GetMapping("/")
    public String inicio() {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        return "redirect:" + usuarioService.inicio();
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
