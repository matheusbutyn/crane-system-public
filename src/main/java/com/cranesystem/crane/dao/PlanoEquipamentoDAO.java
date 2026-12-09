package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.state.SQLstate;

public class PlanoEquipamentoDAO implements ICrudDAO<PlanoEquipamentoEntity,Integer>{
    @Override
    public Integer salvar(PlanoEquipamentoEntity planoEq) {
        String sql = """
        INSERT INTO Plano_Equipamento (qtd, peso_atribuido, compoe_levant_total, compoe_icamento, compoe_massa_eslinga, cod_plano, cod_equip) VALUES 
        (?, ?, ?, ?, ?, ?, ?)""";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setObject(1, planoEq.getQtd(), java.sql.Types.INTEGER);
            stmt.setObject(2, planoEq.getPesoAtribuido(), java.sql.Types.DOUBLE);
            stmt.setBoolean(3, planoEq.getCompoeLevantTotal());
            stmt.setBoolean(4, planoEq.getCompoeIcamento());
            stmt.setBoolean(5, planoEq.getCompoeMassaEslinga());
            stmt.setObject(6, planoEq.getCodPlano(), java.sql.Types.INTEGER);
            stmt.setObject(7, planoEq.getCodEquip(), java.sql.Types.INTEGER);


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
    public PlanoEquipamentoEntity buscarPorId(Integer codPlanoEq) {
        String sql = "SELECT * FROM Plano_Equipamento WHERE cod_planoeq = ?";
        PlanoEquipamentoEntity planoEq = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codPlanoEq, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    planoEq = new PlanoEquipamentoEntity((Integer)rs.getObject("cod_planoeq"), rs.getInt("qtd"), getDoubleOrNull(rs, "peso_atribuido"),
                    rs.getBoolean("compoe_levant_total"), rs.getBoolean("compoe_icamento"), rs.getBoolean("compoe_massa_eslinga"), (Integer)rs.getObject("cod_plano"),
                    (Integer)rs.getObject("cod_equip"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return planoEq;
    }

    @Override
    public List<PlanoEquipamentoEntity> listarTodos() {
        String sql = "SELECT * FROM Plano_Equipamento";
        List<PlanoEquipamentoEntity> lista = new ArrayList<>();
        PlanoEquipamentoEntity planoEq = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                planoEq = new PlanoEquipamentoEntity((Integer)rs.getObject("cod_planoeq"), rs.getInt("qtd"), getDoubleOrNull(rs, "peso_atribuido"),
                rs.getBoolean("compoe_levant_total"), rs.getBoolean("compoe_icamento"), rs.getBoolean("compoe_massa_eslinga"), (Integer)rs.getObject("cod_plano"),
                (Integer)rs.getObject("cod_equip"));
                lista.add(planoEq);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(PlanoEquipamentoEntity planoEq) {
        String sql = """
        UPDATE Plano_Equipamento SET qtd = ?, peso_atribuido = ?, compoe_levant_total = ?, compoe_icamento = ?, compoe_massa_eslinga = ?, cod_plano = ?,
        cod_equip = ? WHERE cod_planoeq = ?""";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, planoEq.getQtd(), java.sql.Types.INTEGER);
            stmt.setObject(2, planoEq.getPesoAtribuido(), java.sql.Types.DOUBLE);
            stmt.setBoolean(3, planoEq.getCompoeLevantTotal());
            stmt.setBoolean(4, planoEq.getCompoeIcamento());
            stmt.setBoolean(5, planoEq.getCompoeMassaEslinga());
            stmt.setObject(6, planoEq.getCodPlano(), java.sql.Types.INTEGER);
            stmt.setObject(7, planoEq.getCodEquip(), java.sql.Types.INTEGER);
            stmt.setObject(8, planoEq.getCodPlanoEq(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Plano_Equipamento", "cod_planoeq");
    }
}
