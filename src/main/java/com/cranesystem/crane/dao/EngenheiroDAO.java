package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.dto.ResponsavelCardDTO;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;

public class EngenheiroDAO implements ICrudDAO<EngenheiroEntity, Integer>{
    @Override
    public Integer salvar(EngenheiroEntity engenheiro) {
        String sqlInativo = "SELECT cod_eng FROM Engenheiro WHERE ativo = false AND LOWER(TRIM(registro)) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlInativo)) {
            stmtInativo.setString(1, engenheiro.getRegistro());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_eng", Integer.class);
                    if (codExistente != null) {
                        engenheiro.setCodEng(codExistente);
                        if (atualizar(engenheiro) && reativar(codExistente)) {
                            return codExistente;
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Engenheiro (nome, registro, nome_imag) VALUES (?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, engenheiro.getNome());
            stmt.setString(2, engenheiro.getRegistro());
            stmt.setString(3, engenheiro.getNomeImag());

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
    public EngenheiroEntity buscarPorId(Integer codEng) {
        String sql = "SELECT * FROM Engenheiro WHERE cod_eng = ?";
        EngenheiroEntity engenheiro = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codEng, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    engenheiro = new EngenheiroEntity((Integer)rs.getObject("cod_eng"), rs.getString("nome"), rs.getString("registro"), rs.getString("nome_imag"));
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    engenheiro.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return engenheiro;
    }

    @Override
    public List<EngenheiroEntity> listarTodos() {
        String sql = "SELECT * FROM Engenheiro WHERE (ativo = true OR ativo IS NULL) ORDER BY nome ASC";
        List<EngenheiroEntity> lista = new ArrayList<>();
        EngenheiroEntity engenheiro = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                engenheiro = new EngenheiroEntity((Integer)rs.getObject("cod_eng"), rs.getString("nome"), rs.getString("registro"), rs.getString("nome_imag"));
                lista.add(engenheiro);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(EngenheiroEntity engenheiro) {
        String sql = "UPDATE Engenheiro SET nome = ?, registro = ?, nome_imag = ? WHERE cod_eng = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, engenheiro.getNome());
            stmt.setString(2, engenheiro.getRegistro());
            stmt.setString(3, engenheiro.getNomeImag());
            stmt.setObject(4, engenheiro.getCodEng(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Engenheiro", "cod_eng");
    }

    public List<ResponsavelCardDTO> listarPorFiltro(String nome, String registro) {
        List<ResponsavelCardDTO> resultados = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT cod_eng,nome,registro
            FROM Engenheiro
            WHERE (ativo = true OR ativo IS NULL)
            """);
        // Filtro por nome
        if (nome != null && !nome.trim().isEmpty()) {
            sql.append("AND LOWER(nome) LIKE LOWER(?) ");
            parametrosSql.add("%" + nome.trim() + "%");
        }
        // Filtro por registro
        if (registro != null && !registro.trim().isEmpty()) {
            sql.append("AND LOWER(registro) LIKE LOWER(?) ");
            parametrosSql.add("%" + registro.trim() + "%");
        }
        sql.append("ORDER BY nome ");
        try (Connection conn = CriacaoDeConexoes.obterConexao();
            PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            // Preenche os parâmetros
            for (int i = 0; i < parametrosSql.size(); i++) {
                stmt.setObject(i + 1, parametrosSql.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ResponsavelCardDTO responsavel = new ResponsavelCardDTO(
                        rs.getInt("cod_eng"),
                        rs.getString("nome"),
                        rs.getString("registro"),
                        ContextoApp.TipoDoResponsavel.ENGENHEIRO
                    );
                    resultados.add(responsavel);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println(
                "Erro ao filtrar responsáveis: " + e.getMessage()
            );
        }
        return resultados;
    }

    public boolean desativar(Integer codEng) {
        return desativarBase(codEng, "Engenheiro", "cod_eng");
    }

    public boolean reativar(Integer codEng) {
        return reativarBase(codEng, "Engenheiro", "cod_eng");
    }

    public boolean estaVinculadoAPlano(Integer codEng) {
        return estaVinculadoBase(codEng, "Plano_Rigging", "cod_eng");
    }

    public List<EngenheiroEntity> listarInativos() {
        String sql = "SELECT * FROM Engenheiro WHERE ativo = false ORDER BY nome ASC";
        List<EngenheiroEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                EngenheiroEntity eng = new EngenheiroEntity(
                    (Integer)rs.getObject("cod_eng"), rs.getString("nome"), rs.getString("registro"), rs.getString("nome_imag")
                );
                eng.setAtivo(false);
                lista.add(eng);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar engenheiros inativos: " + e.getMessage());
        }
        return lista;
    }
}