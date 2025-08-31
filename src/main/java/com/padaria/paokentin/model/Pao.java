package com.padaria.paokentin.model;

import java.time.LocalDateTime;

public class Pao {

    private Long id;
    private String nome;
    private String descricao;
    private Integer tempoPreparo;
    private String cor;
    private Boolean ativo;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    /**
     * Construtor padrão (vazio) - obrigatório para o Spring JDBC
     */
    public Pao() {
        this.ativo = true; // Por padrão, um pão é criado como ativo
        this.cor = "#4CAF50"; // Cor verde padrão
    }

    /**
     * Construtor com parâmetros principais
     */
    public Pao(String nome, String descricao, Integer tempoPreparo) {
        this(); // Chama o construtor padrão
        this.nome = nome;
        this.descricao = descricao;
        this.tempoPreparo = tempoPreparo;
    }

    /**
     * Construtor completo
     */
    public Pao(String nome, String descricao, Integer tempoPreparo, String cor) {
        this(nome, descricao, tempoPreparo);
        this.cor = cor;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getTempoPreparo() {
        return tempoPreparo;
    }

    public void setTempoPreparo(Integer tempoPreparo) {
        this.tempoPreparo = tempoPreparo;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }


    @Override
    public String toString() {
        return String.format("Pao{id=%d, nome='%s', tempoPreparo=%d min, cor='%s', ativo=%s}", 
                           id, nome, tempoPreparo, cor, ativo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Pao pao = (Pao) obj;
        return id != null && id.equals(pao.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
