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
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.state.SQLstate;

public class ExecutorDAO implements ICrudDAO<ExecutorEntity,Integer>{
    @Override
    public Integer salvar(ExecutorEntity executor) {
        String sqlInativo = "SELECT cod_exec FROM Executor WHERE ativo = false AND (LOWER(TRIM(razao_social)) = LOWER(TRIM(?)) OR cnpj = ?) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlInativo)) {
            stmtInativo.setString(1, executor.getRazaoSocial());
            stmtInativo.setString(2, executor.getCnpj());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_exec", Integer.class);
                    if (codExistente != null) {
                        executor.setCodExec(codExistente);
                        if (atualizar(executor) && reativar(codExistente)) {
                            return codExistente;
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Executor (razao_social, endereco, cnpj, fone, email, site, nome_imag, cod_cidade) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, executor.getRazaoSocial());
            stmt.setString(2, executor.getEndereco());
            stmt.setString(3, executor.getCnpj());
            stmt.setString(4, executor.getFone());
            stmt.setString(5, executor.getEmail());
            stmt.setString(6, executor.getSite());
            stmt.setString(7, executor.getNomeImag());
            stmt.setObject(8, executor.getCodCidade(), java.sql.Types.INTEGER);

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
    public ExecutorEntity buscarPorId(Integer codExecutor) {
        String sql = "SELECT * FROM Executor WHERE cod_exec = ?";
        ExecutorEntity executor = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codExecutor, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    executor = new ExecutorEntity((Integer)rs.getObject("cod_exec"), rs.getString("razao_social"), rs.getString("endereco"), rs.getString("cnpj"),
                    rs.getString("fone"), rs.getString("email"), rs.getString("site"), rs.getString("nome_imag"), (Integer)rs.getObject("cod_cidade"));
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    executor.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return executor;
    }

    @Override
    public List<ExecutorEntity> listarTodos() {
        String sql = "SELECT * FROM Executor WHERE (ativo = true OR ativo IS NULL) ORDER BY razao_social ASC";
        List<ExecutorEntity> lista = new ArrayList<>();
        ExecutorEntity executor = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                executor = new ExecutorEntity((Integer)rs.getObject("cod_exec"), rs.getString("razao_social"), rs.getString("endereco"), rs.getString("cnpj"),
                rs.getString("fone"), rs.getString("email"), rs.getString("site"), rs.getString("nome_imag"), (Integer)rs.getObject("cod_cidade"));
                lista.add(executor);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(ExecutorEntity executor) {
        String sql = "UPDATE Executor SET razao_social = ?, endereco = ?, cnpj = ?, fone = ?, email = ?, site = ?, nome_imag = ?, cod_cidade = ? WHERE cod_exec = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, executor.getRazaoSocial());
            stmt.setString(2, executor.getEndereco());
            stmt.setString(3, executor.getCnpj());
            stmt.setString(4, executor.getFone());
            stmt.setString(5, executor.getEmail());
            stmt.setString(6, executor.getSite());
            stmt.setString(7, executor.getNomeImag());
            stmt.setObject(8, executor.getCodCidade(), java.sql.Types.INTEGER);
            stmt.setObject(9, executor.getCodExec(), java.sql.Types.INTEGER);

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
        return deletarBase(cod, "Executor", "cod_exec");
    }

    public List<EmpresaCardDTO> listarPorFiltro(Integer codCidade, String sigla, String razaoSocial, String cnpj){
        List<EmpresaCardDTO> resultados = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>(); // Guarda os valores na ordem exata

        // SELECT base, com DISTINCT para garantir que não venham equipamentos duplicados
        // WHERE 1=1 necessário pra impedir erros com sintaxe incorreta (uso do AND)
        StringBuilder sql = new StringBuilder(
        """
            SELECT DISTINCT ex.cod_exec, ex.razao_social, ex.endereco, ex.cnpj, ex.fone, ex.nome_imag,
            c.nome AS cidade, e.sigla AS sigla FROM Executor ex 
            INNER JOIN Cidade c ON c.cod_cidade = ex.cod_cidade
            INNER JOIN Estado e ON c.sigla = e.sigla
            WHERE (ex.ativo = true OR ex.ativo IS NULL)
        """);

        // primeiro filtro, caso tenha uma cidade escolhida
        if (codCidade != null && codCidade > 0) {
            sql.append("AND c.cod_cidade = ? ");
            parametrosSql.add(codCidade);
        }

        // segundo filtro, caso tenha um estado escolhido
        if (sigla != null) {
            sql.append("AND e.sigla = ? ");
            parametrosSql.add(sigla);
        }

        // terceiro filtro, razão social (pesquisa parcial, usuário não precisa escrever exatamente igual ao banco)
        if (razaoSocial != null && !razaoSocial.isBlank()) {
            sql.append("AND ex.razao_social ILIKE ? ");
            parametrosSql.add("%" + razaoSocial + "%");
        }
        // quarto filtro, cnpj
        if (cnpj != null && !cnpj.isBlank()) {
            sql.append("AND ex.cnpj = ? ");
            parametrosSql.add(cnpj);
        }

        sql.append("ORDER BY ex.razao_social ASC ");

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
                    EmpresaCardDTO card = new EmpresaCardDTO((Integer)rs.getObject("cod_exec"), rs.getString("razao_social"), rs.getString("endereco"),
                    rs.getString("cnpj"), rs.getString("fone"), rs.getString("nome_imag"), rs.getString("cidade"), rs.getString("sigla"));
                    resultados.add(card);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro crítico ao filtrar empresas executoras: " + e.getMessage());
        }

        return resultados;
    }

    public boolean desativar(Integer codExec) {
        return desativarBase(codExec, "Executor", "cod_exec");
    }

    public boolean reativar(Integer codExec) {
        return reativarBase(codExec, "Executor", "cod_exec");
    }

    public boolean estaVinculadoAPlano(Integer codExec) {
        return estaVinculadoBase(codExec, "Plano_Rigging", "cod_exec");
    }

    public List<ExecutorEntity> listarInativos() {
        String sql = "SELECT * FROM Executor WHERE ativo = false ORDER BY razao_social ASC";
        List<ExecutorEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ExecutorEntity exec = new ExecutorEntity(
                    (Integer)rs.getObject("cod_exec"), rs.getString("razao_social"), rs.getString("endereco"),
                    rs.getString("cnpj"), rs.getString("fone"), rs.getString("email"), rs.getString("site"),
                    rs.getString("nome_imag"), (Integer)rs.getObject("cod_cidade")
                );
                exec.setAtivo(false);
                lista.add(exec);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar executoras inativas: " + e.getMessage());
        }
        return lista;
    }
}