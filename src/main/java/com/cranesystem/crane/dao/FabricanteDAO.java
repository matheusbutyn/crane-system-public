package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.FabricanteEntity;
import com.cranesystem.crane.state.SQLstate;

public class FabricanteDAO implements ICrudDAO<FabricanteEntity,Integer>{
 @Override
    public Integer salvar(FabricanteEntity fabricante) {
        String sqlInativo = "SELECT cod_fabric FROM Fabricante WHERE ativo = false AND LOWER(TRIM(nome)) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlInativo)) {
            stmtInativo.setString(1, fabricante.getNome());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_fabric", Integer.class);
                    if (codExistente != null) {
                        fabricante.setCodFabricante(codExistente);
                        if (atualizar(fabricante) && reativarBase(codExistente, "Fabricante", "cod_fabric")) {
                            return codExistente;
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Fabricante (nome) VALUES (?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, fabricante.getNome());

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
    public FabricanteEntity buscarPorId(Integer codFabricante) {
        String sql = "SELECT * FROM Fabricante WHERE cod_fabric = ?";
        FabricanteEntity fabricante = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codFabricante, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    fabricante = new FabricanteEntity((Integer)rs.getObject("cod_fabric"), rs.getString("nome"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return fabricante;
    }

    @Override
    public List<FabricanteEntity> listarTodos() {
        String sql = "SELECT * FROM Fabricante WHERE (ativo = true OR ativo IS NULL) ORDER BY nome ASC";
        List<FabricanteEntity> lista = new ArrayList<>();
        FabricanteEntity fabricante = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                fabricante = new FabricanteEntity((Integer)rs.getObject("cod_fabric"), rs.getString("nome"));
                lista.add(fabricante);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(FabricanteEntity fabricante) {
        String sql = "UPDATE Fabricante SET nome = ? WHERE cod_fabric = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fabricante.getNome());
            stmt.setObject(2, fabricante.getCodFabricante(), java.sql.Types.INTEGER);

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
        if (estaVinculadoBase(cod, "Guindaste", "cod_fabric")) {
            return desativarBase(cod, "Fabricante", "cod_fabric");
        }
        return deletarBase(cod, "Fabricante", "cod_fabric");
    }

    public boolean reativar(Integer codFabric) {
        return reativarBase(codFabric, "Fabricante", "cod_fabric");
    }

    public List<FabricanteEntity> listarInativos() {
        String sql = "SELECT * FROM Fabricante WHERE ativo = false ORDER BY nome ASC";
        List<FabricanteEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                FabricanteEntity fab = new FabricanteEntity((Integer)rs.getObject("cod_fabric"), rs.getString("nome"));
                lista.add(fab);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar fabricantes inativos: " + e.getMessage());
        }
        return lista;
    }
}
