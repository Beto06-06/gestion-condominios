package com.incondo.controller;

import com.incondo.service.MisFilialesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MisFilialesController {

    private final MisFilialesService misFilialesService;

    @GetMapping("/mis-filiales")
    public String listado(Model model) {
        model.addAttribute("filiales", misFilialesService.listar());
        model.addAttribute("rutaIdioma", "/mis-filiales");
        return "filial/mis-filiales";
    }
}
