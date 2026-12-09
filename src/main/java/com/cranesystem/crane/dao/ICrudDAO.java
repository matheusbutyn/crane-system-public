package com.cranesystem.crane.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.state.SQLstate;

public interface ICrudDAO<T, ID>{ // <T> serve como um "coringa", sendo substituído pela entidade correta ao implementar essa interface.
                                // <ID> é o tipo da chave
    ID salvar(T entidade);       // retorna o ID criado
    boolean atualizar(T entidade);
    boolean deletar(ID cod);
    T buscarPorId(ID cod);
    List<T> listarTodos();

    default boolean deletarBase(Integer cod, String rotulaTabela, String rotuloChave){
        String sql = "DELETE FROM "+rotulaTabela+" WHERE "+rotuloChave+ " = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, cod, java.sql.Types.INTEGER);

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) { // código "23503" é o padrão do banco para violação de chave estrangeira
                if (desativarBase(cod, rotulaTabela, rotuloChave)) {
                    return true;
                }
                System.out.println("BLOQUEADO: Violação de chave estrangeira!");
            }
            SQLstate.setException(e);
            System.err.println("Erro ao deletar: " + e.getMessage());
            return false;
        }
    }

    default Double getDoubleOrNull(ResultSet rs, String coluna) throws SQLException {
        BigDecimal valor = rs.getBigDecimal(coluna);
        return valor != null ? valor.doubleValue() : null;
    }

    default boolean desativarBase(Integer cod, String rotuloTabela, String rotuloChave) {
        String sql = "UPDATE " + rotuloTabela + " SET ativo = false WHERE " + rotuloChave + " = ?";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, cod, java.sql.Types.INTEGER);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao desativar registro em " + rotuloTabela + ": " + e.getMessage());
            return false;
        }
    }

    default boolean reativarBase(Integer cod, String rotuloTabela, String rotuloChave) {
        String sql = "UPDATE " + rotuloTabela + " SET ativo = true WHERE " + rotuloChave + " = ?";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, cod, java.sql.Types.INTEGER);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao reativar registro em " + rotuloTabela + ": " + e.getMessage());
            return false;
        }
    }

    default boolean estaVinculadoBase(Integer cod, String rotuloTabelaDestino, String rotuloChaveEstrangeira) {
        String sql = "SELECT 1 FROM " + rotuloTabelaDestino + " WHERE " + rotuloChaveEstrangeira + " = ? LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, cod, java.sql.Types.INTEGER);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            return false;
        }
    }
}
