package com.padaria.paokentin.controller;

import com.padaria.paokentin.model.Pao;
import com.padaria.paokentin.service.PaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dono")
public class PaoController {

    @Autowired
    private PaoService paoService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalAtivos = paoService.contarPaesAtivos();
        List<Pao> ultimos = paoService.listarUltimosPaes(5);
        model.addAttribute("totalPaes", totalAtivos);
        model.addAttribute("ultimosPaes", ultimos);
        return "dono/dashboard";
    }

    @GetMapping("/listar-paes")
    public String listarPaes(@RequestParam(value="busca", required=false) String busca,
                             Model model) {
        List<Pao> paes = paoService.listarPaesUnicos();
        if (busca != null && !busca.isBlank()) {
            String termo = busca.toLowerCase();
            paes = paes.stream()
                    .filter(p -> p.getNome().toLowerCase().contains(termo))
                    .collect(Collectors.toList());
        }
        model.addAttribute("paes", paes);
        model.addAttribute("totalPaes", paes.size());
        model.addAttribute("termoBusca", busca);
        return "dono/listar-paes";
    }

    @GetMapping("/cadastro-pao")
    public String exibirCadastroPao(Model model) {
        if (!model.containsAttribute("pao")) {
            model.addAttribute("pao", new Pao());
        }
        model.addAttribute("coresPredefinidas", List.of(
                "#D2691E","#FFB6C1","#FFF8DC","#8B4513",
                "#F5F5DC","#FFFFE0","#DEB887","#CD853F","#F4A460"
        ));
        return "dono/cadastro-pao";
    }

    @PostMapping("/cadastro-pao")
    public String cadastrarPao(@ModelAttribute Pao pao, RedirectAttributes ra) {
        try {
            paoService.cadastrar(pao);
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/dono/cadastro-pao";
        }
        return "redirect:/dono/listar-paes";
    }

    @GetMapping("/editar-pao/{id}")
    public String exibirEdicao(@PathVariable Long id, Model model) {
        paoService.buscarPorId(id).ifPresent(p -> model.addAttribute("pao", p));
        model.addAttribute("coresPredefinidas", List.of(
                "#D2691E","#FFB6C1","#FFF8DC","#8B4513",
                "#F5F5DC","#FFFFE0","#DEB887","#CD853F","#F4A460"
        ));
        return "dono/cadastro-pao";
    }

    @PostMapping("/editar-pao")
    public String editarPao(@ModelAttribute Pao pao, RedirectAttributes ra) {
        try {
            paoService.atualizar(pao);
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("mensagemErro", ex.getMessage());
            return "redirect:/dono/editar-pao/" + pao.getId();
        }
        return "redirect:/dono/listar-paes";
    }

    @GetMapping("/pao/{id}")
    public String detalhesPao(@PathVariable Long id, Model model) {
        paoService.buscarPorId(id).ifPresent(p -> model.addAttribute("pao", p));
        return "dono/detalhes-pao";
    }
}
