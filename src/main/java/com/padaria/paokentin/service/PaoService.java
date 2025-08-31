package com.padaria.paokentin.service;

import com.padaria.paokentin.model.Pao;
import com.padaria.paokentin.repository.PaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaoService {

    @Autowired
    private PaoRepository paoRepository;

    public List<Pao> listarTodos() {
        return paoRepository.findAll();
    }

    public Optional<Pao> buscarPorId(Long id) {
        return paoRepository.findById(id);
    }

    public Pao cadastrar(Pao pao) {
        return paoRepository.save(pao);
    }

    public Pao atualizar(Pao pao) {
        if (pao.getId() == null || paoRepository.findById(pao.getId()).isEmpty()) {
            throw new IllegalArgumentException("Pão não encontrado para atualizar");
        }
        return paoRepository.save(pao);
    }

    public long contarPaesAtivos() {
        return listarPaesUnicos().stream().filter(Pao::getAtivo).count();
    }

    public List<Pao> listarPaesUnicos() {
        return paoRepository.findAll().stream()
                .filter(Pao::getAtivo)
                .collect(Collectors.toMap(
                        Pao::getNome,
                        pao -> pao,
                        (existing, replacement) -> existing
                ))
                .values().stream().collect(Collectors.toList());
    }

    public List<Pao> listarUltimosPaes(int limit) {
        return paoRepository.findAll().stream()
                .sorted(Comparator.comparing(Pao::getDataCriacao).reversed())
                .collect(Collectors.toMap(
                        Pao::getNome,
                        pao -> pao,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ))
                .values().stream().limit(limit).collect(Collectors.toList());
    }
}
