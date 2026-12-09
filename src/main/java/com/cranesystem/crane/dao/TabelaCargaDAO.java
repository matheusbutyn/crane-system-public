package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.entity.TabelaCargaEntity;
import com.cranesystem.crane.state.SQLstate;

public class TabelaCargaDAO implements ICrudDAO<TabelaCargaEntity,Integer>{
    @Override
    public Integer salvar(TabelaCargaEntity tabelaCarga) {
        String sql = "INSERT INTO Tabela_Carga (descricao, nome_imag, cod_guind, dados_parametrizados) VALUES (?, ?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, tabelaCarga.getDescricao());
            stmt.setString(2, tabelaCarga.getNomeImag());
            stmt.setObject(3, tabelaCarga.getCodGuind(), java.sql.Types.INTEGER);
            stmt.setString(4, tabelaCarga.getDadosParametrizados());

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
    public TabelaCargaEntity buscarPorId(Integer codTabelaCarga) {
        String sql = "SELECT * FROM Tabela_Carga WHERE cod_tabcar = ?";
        TabelaCargaEntity tabelaCarga = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codTabelaCarga, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    tabelaCarga = mapear(rs);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return tabelaCarga;
    }

    @Override
    public List<TabelaCargaEntity> listarTodos() {
        String sql = "SELECT * FROM Tabela_Carga";
        List<TabelaCargaEntity> lista = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(TabelaCargaEntity tabelaCarga) {
        String sql = "UPDATE Tabela_Carga SET descricao = ?, nome_imag = ?, cod_guind = ?, dados_parametrizados = ? WHERE cod_tabcar = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tabelaCarga.getDescricao());
            stmt.setString(2, tabelaCarga.getNomeImag());
            stmt.setObject(3, tabelaCarga.getCodGuind(), java.sql.Types.INTEGER);
            stmt.setString(4, tabelaCarga.getDadosParametrizados());
            stmt.setObject(5, tabelaCarga.getCodTabCar(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Tabela_Carga", "cod_tabcar");
    }

    public List<TabelaCargaEntity> buscarTabelasPorGuindasteId(Integer codGuind) {
        List<TabelaCargaEntity> tabelasEncontradas = new ArrayList<>();
        String sql = "SELECT * FROM Tabela_Carga WHERE cod_guind = ?";
        
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setObject(1, codGuind, java.sql.Types.INTEGER);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tabelasEncontradas.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            e.printStackTrace();
        }
        
        return tabelasEncontradas;
    }

    private TabelaCargaEntity mapear(ResultSet rs) throws SQLException {
        TabelaCargaEntity t = new TabelaCargaEntity(
            (Integer) rs.getObject("cod_tabcar"),
            rs.getString("descricao"),
            rs.getString("nome_imag"),
            (Integer) rs.getObject("cod_guind")
        );
        try {
            t.setDadosParametrizados(rs.getString("dados_parametrizados"));
        } catch (SQLException ignored) {
        }
        return t;
    }
}
