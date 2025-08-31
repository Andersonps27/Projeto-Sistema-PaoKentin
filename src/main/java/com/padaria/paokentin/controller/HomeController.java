package com.padaria.paokentin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /**
     * Página inicial do sistema - redireciona para tela do cliente
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/cliente/visualizar-fornadas";
    }
}
