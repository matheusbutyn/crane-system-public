package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.EstadoEntity;
import com.cranesystem.crane.state.SQLstate;

public class EstadoDAO implements ICrudDAO<EstadoEntity, String>{
    @Override
    public String salvar(EstadoEntity estado) {
        String sql = "INSERT INTO Estado (nome, sigla) VALUES (?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, estado.getNome());
            stmt.setString(2, estado.getSigla());

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getString(1);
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
    public EstadoEntity buscarPorId(String sigla) {
        String sql = "SELECT * FROM Estado WHERE sigla = ?";
        EstadoEntity estado = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sigla);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    estado = new EstadoEntity(rs.getString("sigla"), rs.getString("nome"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return estado;
    }

    @Override
    public List<EstadoEntity> listarTodos() {
        String sql = "SELECT * FROM Estado ORDER BY nome";
        List<EstadoEntity> lista = new ArrayList<>();
        EstadoEntity estado = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                estado = new EstadoEntity(rs.getString("sigla"), rs.getString("nome"));
                lista.add(estado);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    public List<EstadoEntity> listarEstadosComEmpresas() {
        String sql = """
            SELECT DISTINCT e.sigla, e.nome
            FROM Estado e
            INNER JOIN Cidade c ON c.sigla = e.sigla
            INNER JOIN Executor ex ON ex.cod_cidade = c.cod_cidade
            ORDER BY e.nome
        """;
        List<EstadoEntity> lista = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                EstadoEntity estado = new EstadoEntity(rs.getString("sigla"), rs.getString("nome"));
                lista.add(estado);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(EstadoEntity estado) {
        String sql = "UPDATE Estado SET nome = ? WHERE sigla = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, estado.getNome());
            stmt.setString(2, estado.getSigla());

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deletar(String sigla) {
        String sql = "DELETE FROM Estado WHERE sigla = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sigla);

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao deletar: " + e.getMessage());
            return false;
        }
    }
}
