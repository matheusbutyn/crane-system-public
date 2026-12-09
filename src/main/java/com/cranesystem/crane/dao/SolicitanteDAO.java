package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.state.SQLstate;

public class SolicitanteDAO implements ICrudDAO<SolicitanteEntity,Integer>{
    @Override
    public Integer salvar(SolicitanteEntity solicitante) {
        String sqlInativo = "SELECT cod_solicit FROM Solicitante WHERE ativo = false AND LOWER(TRIM(nome)) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlInativo)) {
            stmtInativo.setString(1, solicitante.getNome());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_solicit", Integer.class);
                    if (codExistente != null) {
                        solicitante.setCodSolicit(codExistente);
                        if (atualizar(solicitante) && reativar(codExistente)) {
                            return codExistente;
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Solicitante (nome) VALUES (?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, solicitante.getNome());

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
    public SolicitanteEntity buscarPorId(Integer codSolicitante) {
        String sql = "SELECT * FROM Solicitante WHERE cod_solicit = ?";
        SolicitanteEntity solicitante = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codSolicitante, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    solicitante = new SolicitanteEntity(rs.getInt("cod_solicit"), rs.getString("nome"));
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    solicitante.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return solicitante;
    }

    @Override
    public List<SolicitanteEntity> listarTodos() {
        String sql = "SELECT * FROM Solicitante WHERE (ativo = true OR ativo IS NULL) ORDER BY nome ASC";
        List<SolicitanteEntity> lista = new ArrayList<>();
        SolicitanteEntity solicitante = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                solicitante = new SolicitanteEntity(rs.getInt("cod_solicit"), rs.getString("nome"));
                lista.add(solicitante);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(SolicitanteEntity solicitante) {
        String sql = "UPDATE Solicitante SET nome = ? WHERE cod_solicit = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, solicitante.getNome());
            stmt.setObject(2, solicitante.getCodSolicit(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Solicitante", "cod_solicit");
    }

    public List<EmpresaCardDTO> listarPorFiltro(String nome){
        List<EmpresaCardDTO> resultados = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>(); // Guarda os valores na ordem exata

        // SELECT base, com DISTINCT para garantir que não venham equipamentos duplicados
        // WHERE 1=1 necessário pra impedir erros com sintaxe incorreta (uso do AND)
        StringBuilder sql = new StringBuilder("SELECT DISTINCT so.cod_solicit, so.nome FROM Solicitante so WHERE (so.ativo = true OR so.ativo IS NULL) ");

        // único filtro, razão social (pesquisa parcial, usuário não precisa escrever exatamente igual ao banco)
        if (nome != null && !nome.isBlank()) {
            sql.append("AND so.nome ILIKE ? ");
            parametrosSql.add("%" + nome + "%");
        }

        sql.append("ORDER BY so.nome ASC ");

        // execução no banco
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            // preenchimento das interrogações
            for (int i = 0; i < parametrosSql.size(); i++) {
                stmt.setObject(i + 1, parametrosSql.get(i));
            }
            // leitura do resultado
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EmpresaCardDTO card = new EmpresaCardDTO((Integer)rs.getObject("cod_solicit"), rs.getString("nome"));
                    resultados.add(card);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro crítico ao filtrar empresas solicitantes: " + e.getMessage());
        }

        return resultados;
    }

    public boolean desativar(Integer codSolic) {
        return desativarBase(codSolic, "Solicitante", "cod_solicit");
    }

    public boolean reativar(Integer codSolic) {
        return reativarBase(codSolic, "Solicitante", "cod_solicit");
    }

    public boolean estaVinculadoAPlano(Integer codSolic) {
        return estaVinculadoBase(codSolic, "Plano_Rigging", "cod_solicit");
    }

    public List<SolicitanteEntity> listarInativos() {
        String sql = "SELECT * FROM Solicitante WHERE ativo = false ORDER BY nome ASC";
        List<SolicitanteEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                SolicitanteEntity solic = new SolicitanteEntity(
                    rs.getInt("cod_solicit"), rs.getString("nome")
                );
                solic.setAtivo(false);
                lista.add(solic);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar solicitantes inativos: " + e.getMessage());
        }
        return lista;
    }
}