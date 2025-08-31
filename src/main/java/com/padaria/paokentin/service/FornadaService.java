package com.padaria.paokentin.service;

import com.padaria.paokentin.model.Fornada;
import com.padaria.paokentin.model.Fornada.StatusFornada;
import com.padaria.paokentin.model.Pao;
import com.padaria.paokentin.repository.FornadaRepository;
import com.padaria.paokentin.repository.PaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FornadaService {

    @Autowired
    private FornadaRepository fornadaRepository;

    @Autowired
    private PaoRepository paoRepository;

    public Fornada iniciarFornada(Long paoId, Integer quantidade, String observacoes) {
        if (paoId == null || paoId <= 0) {
            throw new IllegalArgumentException("ID do pão inválido");
        }
        Pao pao = paoRepository.findById(paoId)
                .orElseThrow(() -> new IllegalArgumentException("Pão não encontrado: " + paoId));
        if (!pao.getAtivo()) {
            throw new IllegalArgumentException("Pão inativo: " + pao.getNome());
        }
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime fim = agora.plusMinutes(pao.getTempoPreparo());
        Fornada f = new Fornada();
        f.setPaoId(paoId);
        f.setDataInicio(agora);
        f.setDataPrevisaoFim(fim);
        f.setStatus(StatusFornada.EM_PREPARO);
        f.setQuantidade(quantidade != null && quantidade > 0 ? quantidade : 1);
        f.setObservacoes(observacoes);
        return fornadaRepository.save(f);
    }

    public List<Fornada> listarUltimasFornadasPorTipo() {
        return fornadaRepository.findUltimasFornadasPorTipoPao();
    }

    public List<Fornada> listarFornadasParaClientes() {
        List<Fornada> lista = fornadaRepository.findFornadasEmPreparoParaCliente();
        LocalDateTime agora = LocalDateTime.now();
        for (Fornada f : lista) {
            if (f.getDataPrevisaoFim().isBefore(agora) && f.getStatus() == StatusFornada.EM_PREPARO) {
                fornadaRepository.updateStatus(f.getId(), StatusFornada.PRONTO);
                f.setStatus(StatusFornada.PRONTO);
            }
        }
        return fornadaRepository.findFornadasEmPreparoParaCliente();
    }

    public void atualizarStatus(Long id, String novoStatus) {
        if ("PRONTO".equals(novoStatus)) {
            marcarComoPronta(id);
        } else if ("RETIRADO".equals(novoStatus)) {
            marcarComoRetirada(id);
        } else {
            throw new IllegalArgumentException("Status inválido: " + novoStatus);
        }
    }

    public void marcarComoPronta(Long id) {
        if (!fornadaRepository.existsById(id)) {
            throw new IllegalArgumentException("Fornada não encontrada: " + id);
        }
        fornadaRepository.updateStatus(id, StatusFornada.PRONTO);
    }

    public void marcarComoRetirada(Long id) {
        if (!fornadaRepository.existsById(id)) {
            throw new IllegalArgumentException("Fornada não encontrada: " + id);
        }
        fornadaRepository.updateStatus(id, StatusFornada.RETIRADO);
    }

    public void excluirFornada(Long id) {
        if (!fornadaRepository.existsById(id)) {
            throw new IllegalArgumentException("Fornada não encontrada: " + id);
        }
        fornadaRepository.deleteById(id);
    }

    public List<Fornada> listarFornadasPorStatus(String status) {
        StatusFornada s = StatusFornada.valueOf(status);
        return fornadaRepository.findAllComPaes().stream()
                .filter(f -> f.getStatus() == s)
                .collect(Collectors.toList());
    }
}
