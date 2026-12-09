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
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;

public class RiggerDAO implements ICrudDAO<RiggerEntity,Integer>{
    @Override
    public Integer salvar(RiggerEntity rigger) {
        String sqlInativo = "SELECT cod_rigger FROM Rigger WHERE ativo = false AND LOWER(TRIM(registro)) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlInativo)) {
            stmtInativo.setString(1, rigger.getRegistro());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_rigger", Integer.class);
                    if (codExistente != null) {
                        rigger.setCodRigger(codExistente);
                        if (atualizar(rigger) && reativar(codExistente)) {
                            return codExistente;
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Rigger (nome, registro, fone, email, eh_terceiro, nome_imag) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, rigger.getNome());
            stmt.setString(2, rigger.getRegistro());
            stmt.setString(3, rigger.getFone());
            stmt.setString(4, rigger.getEmail());
            stmt.setBoolean(5, rigger.getEhTerceiro());
            stmt.setString(6, rigger.getNomeImag());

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
    public RiggerEntity buscarPorId(Integer codRigger) {
        String sql = "SELECT * FROM Rigger WHERE cod_rigger = ?";
        RiggerEntity rigger = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codRigger, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    rigger = new RiggerEntity((Integer)rs.getObject("cod_rigger"), rs.getString("nome"), rs.getString("registro"), rs.getString("fone"),
                    rs.getString("email"), rs.getBoolean("eh_terceiro"), rs.getString("nome_imag"));
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    rigger.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return rigger;
    }

    @Override
    public List<RiggerEntity> listarTodos() {
        String sql = "SELECT * FROM Rigger r WHERE r.eh_terceiro = false AND (r.ativo = true OR r.ativo IS NULL) ORDER BY r.nome ASC";
        List<RiggerEntity> lista = new ArrayList<>();
        RiggerEntity rigger = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                rigger = new RiggerEntity((Integer)rs.getObject("cod_rigger"), rs.getString("nome"), rs.getString("registro"), rs.getString("fone"),
                rs.getString("email"), rs.getBoolean("eh_terceiro"), rs.getString("nome_imag"));
                lista.add(rigger);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(RiggerEntity rigger) {
        String sql = "UPDATE Rigger SET nome = ?, registro = ?, fone = ?, email = ?, eh_terceiro = ?, nome_imag = ? WHERE cod_rigger = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, rigger.getNome());
            stmt.setString(2, rigger.getRegistro());
            stmt.setString(3, rigger.getFone());
            stmt.setString(4, rigger.getEmail());
            stmt.setBoolean(5, rigger.getEhTerceiro());
            stmt.setString(6, rigger.getNomeImag());
            stmt.setObject(7, rigger.getCodRigger(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Rigger", "cod_rigger");
    }

    public List<ResponsavelCardDTO> listarPorFiltro(String nome, String registro) {
        List<ResponsavelCardDTO> resultados = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT cod_rigger,nome,registro
            FROM Rigger r
            WHERE r.eh_terceiro = false AND (r.ativo = true OR r.ativo IS NULL)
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
                        rs.getInt("cod_rigger"),
                        rs.getString("nome"),
                        rs.getString("registro"),
                        ContextoApp.TipoDoResponsavel.RIGGER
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

    public boolean desativar(Integer codRigger) {
        return desativarBase(codRigger, "Rigger", "cod_rigger");
    }

    public boolean reativar(Integer codRigger) {
        return reativarBase(codRigger, "Rigger", "cod_rigger");
    }

    public boolean estaVinculadoAPlano(Integer codRigger) {
        return estaVinculadoBase(codRigger, "Plano_Rigging", "cod_rigger");
    }

    public List<RiggerEntity> listarInativos() {
        String sql = "SELECT * FROM Rigger WHERE ativo = false AND eh_terceiro = false ORDER BY nome ASC";
        List<RiggerEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                RiggerEntity rig = new RiggerEntity(
                    (Integer)rs.getObject("cod_rigger"), rs.getString("nome"), rs.getString("registro"),
                    rs.getString("fone"), rs.getString("email"), rs.getBoolean("eh_terceiro"), rs.getString("nome_imag")
                );
                rig.setAtivo(false);
                lista.add(rig);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar riggers inativos: " + e.getMessage());
        }
        return lista;
    }
}