package com.padaria.paokentin.repository;

import com.padaria.paokentin.model.Pao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class PaoRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * RowMapper para converter ResultSet em objetos Pao
     */
    private final RowMapper<Pao> paoRowMapper = new RowMapper<Pao>() {
        @Override
        public Pao mapRow(ResultSet rs, int rowNum) throws SQLException {
            Pao pao = new Pao();

            pao.setId(rs.getLong("id"));
            pao.setNome(rs.getString("nome"));
            pao.setDescricao(rs.getString("descricao"));
            pao.setTempoPreparo(rs.getInt("tempo_preparo"));
            pao.setCor(rs.getString("cor"));
            pao.setAtivo(rs.getBoolean("ativo"));

            Timestamp tsCreated = rs.getTimestamp("data_criacao");
            if (tsCreated != null) {
                pao.setDataCriacao(tsCreated.toLocalDateTime());
            }

            Timestamp tsUpdated = rs.getTimestamp("data_atualizacao");
            if (tsUpdated != null) {
                pao.setDataAtualizacao(tsUpdated.toLocalDateTime());
            }

            return pao;
        }
    };

    /**
     * Busca todos os pães ativos
     */
    public List<Pao> findAllAtivos() {
        String sql = "SELECT * FROM pao WHERE ativo = true ORDER BY nome";
        System.out.println("Executando query: " + sql);
        return jdbcTemplate.query(sql, paoRowMapper);
    }

    /**
     * Busca todos os pães (ativos e inativos)
     */
    public List<Pao> findAll() {
        String sql = "SELECT * FROM pao ORDER BY nome";
        return jdbcTemplate.query(sql, paoRowMapper);
    }

    /**
     * Busca um pão por ID
     */
    public Optional<Pao> findById(Long id) {
        String sql = "SELECT * FROM pao WHERE id = ?";

        try {
            Pao pao = jdbcTemplate.queryForObject(sql, paoRowMapper, id);
            return Optional.of(pao);
        } catch (Exception e) {
            System.out.println("Pão não encontrado com ID: " + id);
            return Optional.empty();
        }
    }

    /**
     * Salva um novo pão no banco de dados
     */
    public Pao save(Pao pao) {
        String sql = "INSERT INTO pao (nome, descricao, tempo_preparo, cor, ativo) VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, pao.getNome());
            ps.setString(2, pao.getDescricao());
            ps.setInt(3, pao.getTempoPreparo());
            ps.setString(4, pao.getCor());
            ps.setBoolean(5, pao.getAtivo());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            pao.setId(generatedId.longValue());
        }

        System.out.println("Pão salvo com sucesso: " + pao);
        return pao;
    }

    /**
     * Atualiza um pão existente
     */
    public Pao update(Pao pao) {
        String sql = "UPDATE pao SET nome = ?, descricao = ?, tempo_preparo = ?, cor = ?, ativo = ?, data_atualizacao = CURRENT_TIMESTAMP WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, 
                                             pao.getNome(), 
                                             pao.getDescricao(), 
                                             pao.getTempoPreparo(), 
                                             pao.getCor(), 
                                             pao.getAtivo(), 
                                             pao.getId());

        if (rowsAffected == 0) {
            throw new RuntimeException("Nenhum pão foi atualizado. ID pode não existir: " + pao.getId());
        }

        System.out.println("Pão atualizado com sucesso: " + pao);
        return pao;
    }

    /**
     * Remove um pão por ID
     */
    public void deleteById(Long id) {
        String sql = "UPDATE pao SET ativo = false, data_atualizacao = CURRENT_TIMESTAMP WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, id);

        if (rowsAffected == 0) {
            throw new RuntimeException("Nenhum pão foi removido. ID pode não existir: " + id);
        }

        System.out.println("Pão marcado como inativo (ID: " + id + ")");
    }

    /**
     * Busca pães por nome (busca parcial, ignora maiúscula/minúscula)
     */
    public List<Pao> findByNomeContaining(String nome) {
        String sql = "SELECT * FROM pao WHERE nome LIKE ? AND ativo = true ORDER BY nome";
        String nomePattern = "%" + nome + "%";

        return jdbcTemplate.query(sql, paoRowMapper, nomePattern);
    }

    /**
     * Conta quantos pães estão cadastrados (ativos)
     */
    public int countAtivos() {
        String sql = "SELECT COUNT(*) FROM pao WHERE ativo = true";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    /**
     * Verifica se existe um pão com o nome especificado
     */
    public boolean existsByNome(String nome) {
        String sql = "SELECT COUNT(*) FROM pao WHERE nome = ? AND ativo = true";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, nome);
        return count != null && count > 0;
    }
}
