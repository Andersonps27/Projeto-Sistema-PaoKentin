package com.padaria.paokentin.repository;

import com.padaria.paokentin.model.Fornada;
import com.padaria.paokentin.model.Fornada.StatusFornada;
import com.padaria.paokentin.model.Pao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.List;
import java.util.Optional;

@Repository
public class FornadaRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * RowMapper para Fornada com dados do Pao relacionado
     */
    private final RowMapper<Fornada> fornadaComPaoRowMapper = (ResultSet rs, int rowNum) -> {
        Fornada fornada = new Fornada();
        fornada.setId(rs.getLong("fornada_id"));
        fornada.setPaoId(rs.getLong("pao_id"));
        fornada.setQuantidade(rs.getInt("quantidade"));
        fornada.setObservacoes(rs.getString("observacoes"));

        Timestamp tsInicio = rs.getTimestamp("data_inicio");
        if (tsInicio != null) {
            fornada.setDataInicio(tsInicio.toLocalDateTime());
        }

        Timestamp tsPrevisao = rs.getTimestamp("data_previsao_fim");
        if (tsPrevisao != null) {
            fornada.setDataPrevisaoFim(tsPrevisao.toLocalDateTime());
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            fornada.setStatus(StatusFornada.valueOf(statusStr));
        }

        Pao pao = new Pao();
        pao.setId(rs.getLong("pao_id"));
        pao.setNome(rs.getString("pao_nome"));
        pao.setDescricao(rs.getString("pao_descricao"));
        pao.setTempoPreparo(rs.getInt("tempo_preparo"));
        pao.setCor(rs.getString("cor"));

        fornada.setPao(pao);
        return fornada;
    };

    public List<Fornada> findFornadasEmPreparoParaCliente() {
        String sql = "SELECT f.id AS fornada_id, f.pao_id, f.data_inicio, f.data_previsao_fim, " +
                "f.status, f.quantidade, f.observacoes, p.nome AS pao_nome, p.descricao AS pao_descricao, " +
                "p.tempo_preparo, p.cor, p.ativo " +
                "FROM fornada f JOIN pao p ON f.pao_id = p.id " +
                "WHERE f.status = 'EM_PREPARO' ORDER BY f.data_previsao_fim ASC";
        return jdbcTemplate.query(sql, fornadaComPaoRowMapper);
    }

    public List<Fornada> findUltimasFornadasPorTipoPao() {
        String sql = "SELECT f.id AS fornada_id, f.pao_id, f.data_inicio, f.data_previsao_fim, " +
                "f.status, f.quantidade, f.observacoes, p.nome AS pao_nome, p.descricao AS pao_descricao, " +
                "p.tempo_preparo, p.cor, p.ativo " +
                "FROM fornada f JOIN pao p ON f.pao_id = p.id " +
                "WHERE f.id IN (SELECT MAX(f2.id) FROM fornada f2 GROUP BY f2.pao_id) " +
                "ORDER BY p.nome ASC";
        return jdbcTemplate.query(sql, fornadaComPaoRowMapper);
    }

    public Fornada save(Fornada fornada) {
        String sql = "INSERT INTO fornada (pao_id, data_inicio, data_previsao_fim, status, quantidade, observacoes) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, fornada.getPaoId());
            ps.setTimestamp(2, Timestamp.valueOf(fornada.getDataInicio()));
            ps.setTimestamp(3, Timestamp.valueOf(fornada.getDataPrevisaoFim()));
            ps.setString(4, fornada.getStatus().name());
            ps.setInt(5, fornada.getQuantidade());
            ps.setString(6, fornada.getObservacoes());
            return ps;
        }, keyHolder);
        Number id = keyHolder.getKey();
        if (id != null) {
            fornada.setId(id.longValue());
        }
        return fornada;
    }

    public List<Fornada> findAllComPaes() {
        String sql = "SELECT f.id AS fornada_id, f.pao_id, f.data_inicio, f.data_previsao_fim, " +
                "f.status, f.quantidade, f.observacoes, p.nome AS pao_nome, p.descricao AS pao_descricao, " +
                "p.tempo_preparo, p.cor, p.ativo " +
                "FROM fornada f JOIN pao p ON f.pao_id = p.id " +
                "ORDER BY f.data_inicio DESC";
        return jdbcTemplate.query(sql, fornadaComPaoRowMapper);
    }

    public void updateStatus(Long fornadaId, StatusFornada novoStatus) {
        String sql = "UPDATE fornada SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, novoStatus.name(), fornadaId);
    }

    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM fornada WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM fornada WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public Optional<Fornada> findById(Long id) {
        String sql = "SELECT f.id AS fornada_id, f.pao_id, f.data_inicio, f.data_previsao_fim, " +
                "f.status, f.quantidade, f.observacoes, p.nome AS pao_nome, p.descricao AS pao_descricao, " +
                "p.tempo_preparo, p.cor, p.ativo " +
                "FROM fornada f JOIN pao p ON f.pao_id = p.id " +
                "WHERE f.id = ?";
        List<Fornada> lista = jdbcTemplate.query(sql, fornadaComPaoRowMapper, id);
        return lista.stream().findFirst();
    }
}
