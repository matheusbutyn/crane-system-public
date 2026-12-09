package com.cranesystem.crane.dao;

import com.cranesystem.crane.entity.CidadeEntity;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.config.CriacaoDeConexoes;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CidadeDAO implements ICrudDAO<CidadeEntity, Integer> {

    @Override
    public Integer salvar(CidadeEntity cidade) {
        String sql = "INSERT INTO Cidade (nome, sigla) VALUES (?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, cidade.getNome());
            stmt.setString(2, cidade.getSigla());

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getObject(1, Integer.class);
                    }
                }
            }

        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao salvar: " + e.getMessage());
        }
        return null;
    }

    @Override
    public CidadeEntity buscarPorId(Integer codCidade) {
        String sql = "SELECT * FROM Cidade WHERE cod_cidade = ?";
        CidadeEntity cidade = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codCidade, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    cidade = new CidadeEntity((Integer) rs.getObject("cod_cidade"), rs.getString("nome"), rs.getString("sigla"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return cidade;
    }

    @Override
    public List<CidadeEntity> listarTodos() {
        String sql = "SELECT * FROM Cidade ORDER BY nome";
        List<CidadeEntity> lista = new ArrayList<>();
        CidadeEntity cidade = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                cidade = new CidadeEntity((Integer) rs.getObject("cod_cidade"), rs.getString("nome"), rs.getString("sigla"));
                lista.add(cidade);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(CidadeEntity cidade) {
        String sql = "UPDATE Cidade SET nome = ?, sigla = ? WHERE cod_cidade = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cidade.getNome());
            stmt.setString(2, cidade.getSigla());
            stmt.setObject(3, cidade.getCodCidade(), java.sql.Types.INTEGER);

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deletar(Integer cod) {
        return deletarBase(cod, "Cidade", "cod_cidade");
    }

    public List<CidadeEntity> listarCidadesComEmpresas() {
        String sql = """
            SELECT DISTINCT c.cod_cidade, c.nome, c.sigla
            FROM Cidade c
            INNER JOIN Executor ex ON ex.cod_cidade = c.cod_cidade
            WHERE (ex.ativo = true OR ex.ativo IS NULL)
            ORDER BY c.nome
        """;
        List<CidadeEntity> lista = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                CidadeEntity cidade = new CidadeEntity((Integer) rs.getObject("cod_cidade"), rs.getString("nome"), rs.getString("sigla"));
                lista.add(cidade);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }
}