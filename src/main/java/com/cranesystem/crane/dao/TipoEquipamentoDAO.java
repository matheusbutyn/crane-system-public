package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.TipoEquipamentoEntity;
import com.cranesystem.crane.state.SQLstate;

public class TipoEquipamentoDAO implements ICrudDAO<TipoEquipamentoEntity,Integer>{
 @Override
    public Integer salvar(TipoEquipamentoEntity tipoEquipamento) {
        String sqlInativo = "SELECT cod_tipoeq FROM Tipo_Equipamento WHERE ativo = false AND LOWER(TRIM(descricao)) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlInativo)) {
            stmtInativo.setString(1, tipoEquipamento.getDescricao());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_tipoeq", Integer.class);
                    if (codExistente != null) {
                        tipoEquipamento.setCodTipoEq(codExistente);
                        if (atualizar(tipoEquipamento) && reativarBase(codExistente, "Tipo_Equipamento", "cod_tipoeq")) {
                            return codExistente;
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Tipo_Equipamento (descricao) VALUES (?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, tipoEquipamento.getDescricao());

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getObject(1, Integer.class);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao salvar: " + e.getMessage());
            SQLstate.setException(e);
            return null;
        }
        return null;
    }

    @Override
    public TipoEquipamentoEntity buscarPorId(Integer codTipoEquipamento) {
        String sql = "SELECT * FROM Tipo_Equipamento WHERE cod_tipoeq = ?";
        TipoEquipamentoEntity tipoEquipamento = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codTipoEquipamento, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    tipoEquipamento = new TipoEquipamentoEntity((Integer)rs.getObject("cod_tipoeq"), rs.getString("descricao"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return tipoEquipamento;
    }

    @Override
    public List<TipoEquipamentoEntity> listarTodos() {
        String sql = "SELECT * FROM Tipo_Equipamento WHERE (ativo = true OR ativo IS NULL) ORDER BY descricao ASC";
        List<TipoEquipamentoEntity> lista = new ArrayList<>();
        TipoEquipamentoEntity tipoEquipamento = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                tipoEquipamento = new TipoEquipamentoEntity((Integer)rs.getObject("cod_tipoeq"), rs.getString("descricao"));
                lista.add(tipoEquipamento);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(TipoEquipamentoEntity tipoEquipamento) {
        String sql = "UPDATE Tipo_Equipamento SET descricao = ? WHERE cod_tipoeq = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipoEquipamento.getDescricao());
            stmt.setObject(2, tipoEquipamento.getCodTipoEq(), java.sql.Types.INTEGER);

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
        if (estaVinculadoBase(cod, "Equipamento", "cod_tipoeq")) {
            return desativarBase(cod, "Tipo_Equipamento", "cod_tipoeq");
        }
        return deletarBase(cod, "Tipo_Equipamento", "cod_tipoeq");
    }

    public boolean reativar(Integer codTipoEq) {
        return reativarBase(codTipoEq, "Tipo_Equipamento", "cod_tipoeq");
    }

    public List<TipoEquipamentoEntity> listarInativos() {
        String sql = "SELECT * FROM Tipo_Equipamento WHERE ativo = false ORDER BY descricao ASC";
        List<TipoEquipamentoEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                TipoEquipamentoEntity tipo = new TipoEquipamentoEntity((Integer)rs.getObject("cod_tipoeq"), rs.getString("descricao"));
                lista.add(tipo);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar tipos de equipamento inativos: " + e.getMessage());
        }
        return lista;
    }
}
