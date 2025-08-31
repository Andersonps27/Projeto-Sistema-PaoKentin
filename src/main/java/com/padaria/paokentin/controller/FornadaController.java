package com.padaria.paokentin.controller;

import com.padaria.paokentin.model.Fornada;
import com.padaria.paokentin.service.FornadaService;
import com.padaria.paokentin.service.PaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/padeiro")
public class FornadaController {

    @Autowired
    private FornadaService fornadaService;

    @Autowired
    private PaoService paoService;

    @GetMapping("/dashboard")
    public String dashboardPadeiro(Model model) {
        List<Fornada> emAndamento = fornadaService.listarFornadasPorStatus("EM_PREPARO");
        List<Fornada> prontas     = fornadaService.listarFornadasPorStatus("PRONTO");

        int total = emAndamento.size() + prontas.size();
        long atrasadas = emAndamento.stream()
                .filter(f -> f.getDataPrevisaoFim().isBefore(LocalDateTime.now()))
                .count();

        model.addAttribute("listaEmAndamento", emAndamento);
        model.addAttribute("listaProntas",     prontas);
        model.addAttribute("fornadasEmAndamento", emAndamento.size());
        model.addAttribute("fornadasProntas",     prontas.size());
        model.addAttribute("totalFornadas",       total);
        model.addAttribute("fornadasAtrasadas",   atrasadas);

        return "padeiro/dashboard";
    }

    @GetMapping("/cadastrar-fornada")
    public String cadastrarForm(@RequestParam(value = "paoId", required = false) Long paoId,
                                Model model,
                                RedirectAttributes ra) {
        if (paoId != null) {
            fornadaService.iniciarFornada(paoId, 1, null);
            ra.addFlashAttribute("mensagemSucesso", "Fornada rápida iniciada!");
            return "redirect:/padeiro/cadastrar-fornada";
        }
        model.addAttribute("paesDisponiveis", paoService.listarPaesUnicos());
        return "padeiro/cadastrar-fornada";
    }

    @PostMapping("/cadastrar-fornada")
    public String cadastrarManual(@ModelAttribute Fornada fornada,
                                  RedirectAttributes ra) {
        fornadaService.iniciarFornada(fornada.getPaoId(),
                fornada.getQuantidade(),
                fornada.getObservacoes());
        ra.addFlashAttribute("mensagemSucesso", "Fornada manual iniciada!");
        return "redirect:/padeiro/cadastrar-fornada";
    }

    @PostMapping("/atualizar-status/{id}")
    public String atualizarStatus(@PathVariable Long id,
                                  @RequestParam String novoStatus,
                                  RedirectAttributes ra) {
        fornadaService.atualizarStatus(id, novoStatus);
        ra.addFlashAttribute("mensagemSucesso", "Status atualizado!");
        return "redirect:/padeiro/dashboard";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        fornadaService.excluirFornada(id);
        ra.addFlashAttribute("mensagemSucesso", "Fornada excluída!");
        return "redirect:/padeiro/dashboard";
    }
}
