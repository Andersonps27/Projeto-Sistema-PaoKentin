package com.padaria.paokentin.controller;

import com.padaria.paokentin.model.Fornada;
import com.padaria.paokentin.service.FornadaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private FornadaService fornadaService;

    @GetMapping("/visualizar-fornadas")
    public String visualizarFornadas(Model model) {
        // últimas fornadas de cada tipo (seja EM_PREPARO ou PRONTO)
        List<Fornada> ultimas = fornadaService.listarUltimasFornadasPorTipo();
        // list de fornadas ainda em preparo (para contador)
        List<Fornada> emPreparo = fornadaService.listarFornadasParaClientes();

        long countEmPreparo = emPreparo.stream().filter(Fornada::isEmPreparo).count();
        long countProntas    = ultimas.stream().filter(Fornada::isPronta).count();
        long total           = ultimas.size();
        long atrasadas       = emPreparo.stream()
                .filter(f -> f.getDataPrevisaoFim().isBefore(LocalDateTime.now()))
                .count();

        model.addAttribute("ultimasFornadas", ultimas);
        model.addAttribute("fornadasEmPreparo", emPreparo);
        model.addAttribute("countEmPreparo", countEmPreparo);
        model.addAttribute("countProntas", countProntas);
        model.addAttribute("totalFornadas", total);
        model.addAttribute("fornadasAtrasadas", atrasadas);

        LocalDateTime agora = LocalDateTime.now();
        model.addAttribute("horarioAtual",
                agora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        int hora = agora.getHour();
        String saudacao = hora < 12 ? "Bom dia" : hora < 18 ? "Boa tarde" : "Boa noite";
        model.addAttribute("saudacao", saudacao);

        return "cliente/visualizar-fornadas";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/cliente/visualizar-fornadas";
    }
}
