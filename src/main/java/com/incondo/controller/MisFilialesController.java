package com.incondo.controller;

import com.incondo.service.MisFilialesService;
import com.incondo.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MisFilialesController {

    private final MisFilialesService misFilialesService;
    private final UsuarioService usuarioService;

    @GetMapping("/mis-filiales")
    public String listado(Model model) {
        if (!usuarioService.sesionVigente()) {
            return "acceso_denegado";
        }
        model.addAttribute("filiales", misFilialesService.listar());
        model.addAttribute("rutaIdioma", "/mis-filiales");
        return "filial/mis-filiales";
    }
}
