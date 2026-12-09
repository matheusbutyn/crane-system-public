package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.TipoSoloEntity;
import com.cranesystem.crane.state.SQLstate;

public class TipoSoloDAO implements ICrudDAO<TipoSoloEntity,Integer>{
    @Override
    public Integer salvar(TipoSoloEntity tipoSolo) {
        TipoSoloEntity existente = buscarPorDescricao(tipoSolo.getDescricao());
        if (existente != null && !existente.isAtivo()) {
            existente.setResisPadraoMin(tipoSolo.getResisPadraoMin());
            existente.setResisPadraoMax(tipoSolo.getResisPadraoMax());
            existente.setAtivo(true);
            if (atualizar(existente)) {
                return existente.getCodTipoSolo();
            }
        }

        String sql = "INSERT INTO Tipo_Solo (descricao, resis_padrao_min, resis_padrao_max, ativo) VALUES (?, ?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, tipoSolo.getDescricao());
            stmt.setDouble(2, tipoSolo.getResisPadraoMin());
            stmt.setDouble(3, tipoSolo.getResisPadraoMax());
            stmt.setBoolean(4, tipoSolo.isAtivo());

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
            return null;
        }
        return null;
    }

    @Override
    public TipoSoloEntity buscarPorId(Integer codTipoSolo) {
        String sql = "SELECT * FROM Tipo_Solo WHERE cod_tipo_solo = ?";
        TipoSoloEntity tipoSolo = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codTipoSolo, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    tipoSolo = new TipoSoloEntity(
                        (Integer) rs.getObject("cod_tipo_solo"),
                        rs.getString("descricao"),
                        rs.getDouble("resis_padrao_min"),
                        rs.getDouble("resis_padrao_max")
                    );
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    tipoSolo.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar: " + e.getMessage());
        }
        return tipoSolo;
    }

    @Override
    public List<TipoSoloEntity> listarTodos() {
        String sql = "SELECT * FROM Tipo_Solo WHERE (ativo = true OR ativo IS NULL) ORDER BY descricao ASC";
        List<TipoSoloEntity> lista = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TipoSoloEntity tipoSolo = new TipoSoloEntity(
                    (Integer) rs.getObject("cod_tipo_solo"),
                    rs.getString("descricao"),
                    rs.getDouble("resis_padrao_min"),
                    rs.getDouble("resis_padrao_max")
                );
                Boolean at = rs.getObject("ativo", Boolean.class);
                tipoSolo.setAtivo(at == null ? true : at);
                lista.add(tipoSolo);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(TipoSoloEntity tipoSolo) {
        String sql = "UPDATE Tipo_Solo SET descricao = ?, resis_padrao_min = ?, resis_padrao_max = ?, ativo = ? WHERE cod_tipo_solo = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tipoSolo.getDescricao());
            stmt.setDouble(2, tipoSolo.getResisPadraoMin());
            stmt.setDouble(3, tipoSolo.getResisPadraoMax());
            stmt.setBoolean(4, tipoSolo.isAtivo());
            stmt.setObject(5, tipoSolo.getCodTipoSolo(), java.sql.Types.INTEGER);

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
        if (estaVinculadoAPlano(cod)) {
            return desativar(cod);
        }
        return deletarBase(cod, "Tipo_Solo", "cod_tipo_solo");
    }

    public List<TipoSoloEntity> listarTodosOrdenadosPorResistenciaMinima() {
        String sql = "SELECT * FROM Tipo_Solo WHERE (ativo = true OR ativo IS NULL) ORDER BY resis_padrao_min ASC, resis_padrao_max ASC, descricao ASC";
        List<TipoSoloEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                TipoSoloEntity tipoSolo = new TipoSoloEntity(
                    (Integer) rs.getObject("cod_tipo_solo"),
                    rs.getString("descricao"),
                    rs.getDouble("resis_padrao_min"),
                    rs.getDouble("resis_padrao_max")
                );
                Boolean at = rs.getObject("ativo", Boolean.class);
                tipoSolo.setAtivo(at == null ? true : at);
                lista.add(tipoSolo);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean desativar(Integer codTipoSolo) {
        return desativarBase(codTipoSolo, "Tipo_Solo", "cod_tipo_solo");
    }

    public boolean reativar(Integer codTipoSolo) {
        return reativarBase(codTipoSolo, "Tipo_Solo", "cod_tipo_solo");
    }

    public boolean estaVinculadoAPlano(Integer codTipoSolo) {
        return estaVinculadoBase(codTipoSolo, "Plano_Rigging", "cod_tipo_solo");
    }

    public TipoSoloEntity buscarPorDescricao(String descricao) {
        if (descricao == null) return null;
        String sql = "SELECT * FROM Tipo_Solo WHERE LOWER(TRIM(descricao)) = LOWER(TRIM(?))";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, descricao.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TipoSoloEntity tipoSolo = new TipoSoloEntity(
                        (Integer) rs.getObject("cod_tipo_solo"),
                        rs.getString("descricao"),
                        rs.getDouble("resis_padrao_min"),
                        rs.getDouble("resis_padrao_max")
                    );
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    tipoSolo.setAtivo(at == null ? true : at);
                    return tipoSolo;
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar por descrição: " + e.getMessage());
        }
        return null;
    }

    public List<TipoSoloEntity> listarInativos() {
        String sql = "SELECT * FROM Tipo_Solo WHERE ativo = false ORDER BY descricao ASC";
        List<TipoSoloEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                TipoSoloEntity solo = new TipoSoloEntity(
                    (Integer)rs.getObject("cod_tipo_solo"), rs.getString("descricao"),
                    rs.getDouble("resis_padrao_min"), rs.getDouble("resis_padrao_max")
                );
                solo.setAtivo(false);
                lista.add(solo);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar tipos de solo inativos: " + e.getMessage());
        }
        return lista;
    }
}
