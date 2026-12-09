package com.cranesystem.crane.dao;

import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.config.CriacaoDeConexoes;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ConfiguracaoPlanoDAO implements ICrudDAO<ConfiguracaoPlanoEntity, Integer>{
    @Override
    public Integer salvar(ConfiguracaoPlanoEntity configuracaoPlano) {
        String sql = """
        INSERT INTO Configuracao_Plano (momento_max, comp_lanca, lanca_angulo_min, lanca_angulo_max, comp_jib, offset_jib, raio_op_max,
         tambor, vento_max, giro_quad_ini, giro_quad_fin, qtd_sapatas, abertura_sapatas, sapatas_med_longit, sapatas_med_lateral)
          VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setDouble(1, configuracaoPlano.getMomentoMax());
            stmt.setDouble(2, configuracaoPlano.getCompLanca());
            stmt.setDouble(3, configuracaoPlano.getLancaAnguloMin());
            stmt.setDouble(4, configuracaoPlano.getLancaAnguloMax());
            stmt.setObject(5, configuracaoPlano.getCompJib(), java.sql.Types.DOUBLE);
            stmt.setObject(6, configuracaoPlano.getOffsetJib(), java.sql.Types.INTEGER);
            stmt.setDouble(7, configuracaoPlano.getRaioOpMax());
            stmt.setString(8, configuracaoPlano.getTambor());
            stmt.setDouble(9, configuracaoPlano.getVentoMax());
            stmt.setString(10, configuracaoPlano.getGiroQuadIni());
            stmt.setString(11, configuracaoPlano.getGiroQuadFin());
            stmt.setInt(12, configuracaoPlano.getQtdSapatas());
            stmt.setString(13, configuracaoPlano.getAberturaSapatas());
            stmt.setDouble(14, configuracaoPlano.getSapatasMedLongit());
            stmt.setDouble(15, configuracaoPlano.getSapatasMedLateral());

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
    public ConfiguracaoPlanoEntity buscarPorId(Integer codConfig) {
        String sql = "SELECT * FROM Configuracao_Plano WHERE cod_config = ?";
        ConfiguracaoPlanoEntity configuracaoPlano = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codConfig, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    configuracaoPlano = new ConfiguracaoPlanoEntity((Integer)rs.getObject("cod_config"), rs.getDouble("momento_max"), rs.getDouble("comp_lanca"),
                    rs.getDouble("lanca_angulo_min"), rs.getDouble("lanca_angulo_max"), getDoubleOrNull(rs, "comp_jib"), (Integer)rs.getObject("offset_jib"),
                    rs.getDouble("raio_op_max"), rs.getString("tambor"), rs.getDouble("vento_max"),
                    rs.getString("giro_quad_ini"), rs.getString("giro_quad_fin"), rs.getInt("qtd_sapatas"), rs.getString("abertura_sapatas"),
                    rs.getDouble("sapatas_med_longit"), rs.getDouble("sapatas_med_lateral"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return configuracaoPlano;
    }

    @Override
    public List<ConfiguracaoPlanoEntity> listarTodos() {
        String sql = "SELECT * FROM Configuracao_Plano";
        List<ConfiguracaoPlanoEntity> lista = new ArrayList<>();
        ConfiguracaoPlanoEntity configuracaoPlano = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                configuracaoPlano = new ConfiguracaoPlanoEntity((Integer)rs.getObject("cod_config"), rs.getDouble("momento_max"), rs.getDouble("comp_lanca"),
                    rs.getDouble("lanca_angulo_min"), rs.getDouble("lanca_angulo_max"), getDoubleOrNull(rs, "comp_jib"), (Integer)rs.getObject("offset_jib"),
                    rs.getDouble("raio_op_max"), rs.getString("tambor"), rs.getDouble("vento_max"),
                    rs.getString("giro_quad_ini"), rs.getString("giro_quad_fin"), rs.getInt("qtd_sapatas"), rs.getString("abertura_sapatas"),
                    rs.getDouble("sapatas_med_longit"), rs.getDouble("sapatas_med_lateral"));
                lista.add(configuracaoPlano);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(ConfiguracaoPlanoEntity configuracaoPlano) {
        String sql = """
        UPDATE Configuracao_Plano SET momento_max = ?, comp_lanca = ?, lanca_angulo_min = ?, lanca_angulo_max = ?, comp_jib = ?, offset_jib = ?, raio_op_max = ?,
        tambor = ?, vento_max = ?, giro_quad_ini = ?, giro_quad_fin = ?, qtd_sapatas = ?, abertura_sapatas = ?,
        sapatas_med_longit = ?, sapatas_med_lateral = ? WHERE cod_config = ?""";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, configuracaoPlano.getMomentoMax());
            stmt.setDouble(2, configuracaoPlano.getCompLanca());
            stmt.setDouble(3, configuracaoPlano.getLancaAnguloMin());
            stmt.setDouble(4, configuracaoPlano.getLancaAnguloMax());
            stmt.setObject(5, configuracaoPlano.getCompJib(), java.sql.Types.DOUBLE);
            stmt.setObject(6, configuracaoPlano.getOffsetJib(), java.sql.Types.INTEGER);
            stmt.setDouble(7, configuracaoPlano.getRaioOpMax());
            stmt.setString(8, configuracaoPlano.getTambor());
            stmt.setDouble(9, configuracaoPlano.getVentoMax());
            stmt.setString(10, configuracaoPlano.getGiroQuadIni());
            stmt.setString(11, configuracaoPlano.getGiroQuadFin());
            stmt.setInt(12, configuracaoPlano.getQtdSapatas());
            stmt.setString(13, configuracaoPlano.getAberturaSapatas());
            stmt.setDouble(14, configuracaoPlano.getSapatasMedLongit());
            stmt.setDouble(15, configuracaoPlano.getSapatasMedLateral());
            stmt.setObject(16, configuracaoPlano.getCodConfig(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Configuracao_Plano", "cod_config");
    }
}
