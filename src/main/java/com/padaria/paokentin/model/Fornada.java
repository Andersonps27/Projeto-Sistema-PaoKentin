package com.padaria.paokentin.model;

import java.time.LocalDateTime;

public class Fornada {

    private Long id;
    private Long paoId;
    private Pao pao;
    private LocalDateTime dataInicio;
    private LocalDateTime dataPrevisaoFim;
    private StatusFornada status;
    private Integer quantidade;
    private String observacoes;
    private LocalDateTime dataCriacao;

    /**
     * Enum para representar os possíveis status de uma fornada
     */
    public enum StatusFornada {
        EM_PREPARO("Em Preparo", "O pão ainda está sendo assado no forno"),
        PRONTO("Pronto", "O pão está pronto e pode ser retirado"),
        RETIRADO("Retirado", "O pão já foi retirado do forno");

        private final String descricao;
        private final String explicacao;

        StatusFornada(String descricao, String explicacao) {
            this.descricao = descricao;
            this.explicacao = explicacao;
        }

        public String getDescricao() {
            return descricao;
        }

        public String getExplicacao() {
            return explicacao;
        }
    }

    /**
     * Construtor padrão
     */
    public Fornada() {
        this.status = StatusFornada.EM_PREPARO;
        this.quantidade = 1;
        this.dataCriacao = LocalDateTime.now();
    }

    /**
     * Construtor com parâmetros principais
     */
    public Fornada(Long paoId, LocalDateTime dataInicio, LocalDateTime dataPrevisaoFim) {
        this();
        this.paoId = paoId;
        this.dataInicio = dataInicio;
        this.dataPrevisaoFim = dataPrevisaoFim;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPaoId() {
        return paoId;
    }

    public void setPaoId(Long paoId) {
        this.paoId = paoId;
    }

    public Pao getPao() {
        return pao;
    }

    public void setPao(Pao pao) {
        this.pao = pao;
        if (pao != null) {
            this.paoId = pao.getId();
        }
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDateTime dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDateTime getDataPrevisaoFim() {
        return dataPrevisaoFim;
    }

    public void setDataPrevisaoFim(LocalDateTime dataPrevisaoFim) {
        this.dataPrevisaoFim = dataPrevisaoFim;
    }

    public StatusFornada getStatus() {
        return status;
    }

    public void setStatus(StatusFornada status) {
        this.status = status;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }


    /**
     * Verifica se a fornada ainda está no forno (em preparo)
     */
    public boolean isEmPreparo() {
        return StatusFornada.EM_PREPARO.equals(this.status);
    }

    /**
     * Verifica se a fornada já está pronta
     */
    public boolean isPronta() {
        return StatusFornada.PRONTO.equals(this.status);
    }

    /**
     * Verifica se a fornada já foi retirada
     */
    public boolean isRetirada() {
        return StatusFornada.RETIRADO.equals(this.status);
    }

    /**
     * Calcula quantos minutos restam para a fornada ficar pronta
     */
    public long getMinutosRestantes() {
        if (dataPrevisaoFim == null) return 0;

        LocalDateTime agora = LocalDateTime.now();
        long minutos = java.time.Duration.between(agora, dataPrevisaoFim).toMinutes();
        return Math.max(0, minutos); // Retorna 0 se já passou do tempo
    }

    /**
     * Verifica se a fornada já deveria estar pronta baseado no horário atual
     */
    public boolean isTempoEsgotado() {
        return dataPrevisaoFim != null && LocalDateTime.now().isAfter(dataPrevisaoFim);
    }

    /**
     * Marca a fornada como pronta
     */
    public void marcarComoPronta() {
        this.status = StatusFornada.PRONTO;
    }

    /**
     * Marca a fornada como retirada
     */
    public void marcarComoRetirada() {
        this.status = StatusFornada.RETIRADO;
    }

    @Override
    public String toString() {
        return String.format("Fornada{id=%d, paoId=%d, status=%s, quantidade=%d, minutosRestantes=%d}", 
                           id, paoId, status, quantidade, getMinutosRestantes());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Fornada fornada = (Fornada) obj;
        return id != null && id.equals(fornada.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
