package com.cranesystem.crane.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.state.SQLstate;

public class EquipamentoDAO implements ICrudDAO<EquipamentoEntity, Integer>{
    @Override
    public Integer salvar(EquipamentoEntity equipamento) {
        String sqlBuscaInativo = "SELECT cod_equip FROM Equipamento WHERE cod_tipoeq = ? AND LOWER(TRIM(descricao)) = LOWER(TRIM(?)) AND peso = ? AND ativo = false LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmtInativo = conn.prepareStatement(sqlBuscaInativo)) {
            stmtInativo.setObject(1, equipamento.getCodTipoEq(), java.sql.Types.INTEGER);
            stmtInativo.setString(2, equipamento.getDescricao());
            stmtInativo.setDouble(3, equipamento.getPeso());
            try (ResultSet rsInativo = stmtInativo.executeQuery()) {
                if (rsInativo.next()) {
                    Integer codExistente = rsInativo.getObject("cod_equip", Integer.class);
                    if (codExistente != null && reativar(codExistente)) {
                        return codExistente;
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        String sql = "INSERT INTO Equipamento (descricao, peso, cod_tipoeq) VALUES (?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, equipamento.getDescricao());
            stmt.setDouble(2, equipamento.getPeso());
            stmt.setObject(3, equipamento.getCodTipoEq(), java.sql.Types.INTEGER);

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
    public EquipamentoEntity buscarPorId(Integer codEquip) {
        String sql = "SELECT * FROM Equipamento WHERE cod_equip = ?";
        EquipamentoEntity equipamento = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codEquip, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    equipamento = new EquipamentoEntity((Integer)rs.getObject("cod_equip"), rs.getString("descricao"), rs.getDouble("peso"),
                    (Integer)rs.getObject("cod_tipoeq"));
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    equipamento.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return equipamento;
    }

    @Override
    public List<EquipamentoEntity> listarTodos() {
        String sql = "SELECT cod_equip, descricao, peso, cod_tipoeq, ativo FROM Equipamento WHERE (ativo = true OR ativo IS NULL) ORDER BY descricao ASC, peso ASC";
        List<EquipamentoEntity> lista = new ArrayList<>();
        EquipamentoEntity equipamento = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                equipamento = new EquipamentoEntity((Integer)rs.getObject("cod_equip"), rs.getString("descricao"), rs.getDouble("peso"),
                (Integer)rs.getObject("cod_tipoeq"));
                lista.add(equipamento);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(EquipamentoEntity equipamento) {
        String sql = "UPDATE Equipamento SET descricao = ?, peso = ?, cod_tipoeq = ? WHERE cod_equip = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, equipamento.getDescricao());
            stmt.setDouble(2, equipamento.getPeso());
            stmt.setObject(3, equipamento.getCodTipoEq(), java.sql.Types.INTEGER);
            stmt.setObject(4, equipamento.getCodEquip(), java.sql.Types.INTEGER);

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
        desvincularDeGuindastes(cod);
        if (estaVinculadoAPlano(cod)) {
            return desativar(cod);
        }
        return deletarBase(cod, "Equipamento", "cod_equip");
    }
    public double menorPeso(){
        return buscaPeso("MIN");
    }

    public double maiorPeso(){
        return buscaPeso("MAX");
    }
    private double buscaPeso(String limite){
        String sql = "SELECT "+limite+"(peso) AS peso_buscado FROM Equipamento WHERE (ativo = true OR ativo IS NULL)";
        double peso = 0;
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                peso = rs.getDouble("peso_buscado");
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return peso;
    }
    public List<EquipamentoCardDTO> listarPorFiltro(List<Integer> listaCodTipos, Double pesoMin, Double pesoMax, Integer codGuindAssociado) {
        List<EquipamentoCardDTO> resultados = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>(); 

        // SELECT e JOINs obrigatórios
        StringBuilder sql = new StringBuilder("""
            SELECT DISTINCT e.cod_equip, e.descricao, e.peso, te.descricao AS nome_tipo 
            FROM Equipamento e 
            INNER JOIN Tipo_Equipamento te ON e.cod_tipoeq = te.cod_tipoeq 
            """);

        // JOINs dinâmicos
        if (codGuindAssociado != null && codGuindAssociado > 0) {
            sql.append("INNER JOIN Guindaste_Equipamento ge ON e.cod_equip = ge.cod_equip ");
        }

        // WHERE 1=1 necessário pra impedir erros com sintaxe incorreta (uso do AND)
        sql.append("WHERE (e.ativo = true OR e.ativo IS NULL) ");

        // primeiro filtro (guindaste)
        if (codGuindAssociado != null && codGuindAssociado > 0) {
            sql.append("AND ge.cod_guind = ? ");
            parametrosSql.add(codGuindAssociado);
        }

        // segundo filtro (lista de Tipos)
        if (listaCodTipos != null && !listaCodTipos.isEmpty()) {
            String interrogacoes = String.join(",", java.util.Collections.nCopies(listaCodTipos.size(), "?"));
            sql.append("AND e.cod_tipoeq IN (").append(interrogacoes).append(") ");
            parametrosSql.addAll(listaCodTipos); 
        }

        // terceiro filtro (peso Mínimo)
        if (pesoMin != null) {
            sql.append("AND e.peso >= ? ");
            parametrosSql.add(pesoMin);
        }

        // quarto filtro (peso máximo)
        if (pesoMax != null) {
            sql.append("AND e.peso <= ? ");
            parametrosSql.add(pesoMax);
        }

        sql.append("ORDER BY te.descricao ASC, e.descricao ASC, e.peso ASC ");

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
                    EquipamentoCardDTO equipamento = new EquipamentoCardDTO();
                    equipamento = new EquipamentoCardDTO((Integer)rs.getObject("cod_equip"), rs.getString("descricao"),
                    rs.getString("nome_tipo"), rs.getDouble("peso"));                    
                    resultados.add(equipamento);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro crítico ao filtrar equipamentos: " + e.getMessage());
        }

        return resultados;
    }

    public boolean estaVinculadoAPlano(Integer codEquip) {
        String sql = "SELECT 1 FROM Plano_Equipamento WHERE cod_equip = ? LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codEquip);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            return true;
        }
    }

    public boolean estaVinculadoAGuindaste(Integer codEquip) {
        String sql = "SELECT 1 FROM Guindaste_Equipamento ge INNER JOIN Guindaste g ON g.cod_guind = ge.cod_guind WHERE ge.cod_equip = ? AND (g.ativo = true OR g.ativo IS NULL) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codEquip);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            return false;
        }
    }

    public boolean desvincularDeGuindastes(Integer codEquip) {
        String sql = "DELETE FROM Guindaste_Equipamento WHERE cod_equip = ?";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, codEquip);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            SQLstate.setException(e);
            return false;
        }
    }
    public List<EquipamentoEntity> buscarPorListaIds(List<Integer> codigos) {
        if (codigos == null || codigos.isEmpty()) {
            return new ArrayList<>();
        }
        String placeholders = String.join(",", Collections.nCopies(codigos.size(), "?"));
        String sql = "SELECT * FROM Equipamento WHERE cod_equip IN (" + placeholders + ") ORDER BY descricao ASC";
        List<EquipamentoEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < codigos.size(); i++) {
                stmt.setInt(i + 1, codigos.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new EquipamentoEntity(
                        (Integer) rs.getObject("cod_equip"),
                        rs.getString("descricao"),
                        rs.getDouble("peso"),
                        (Integer) rs.getObject("cod_tipoeq")
                    ));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar lista de equipamentos: " + e.getMessage());
        }
        return lista;
    }


    public boolean desativar(Integer codEquip) {
        return desativarBase(codEquip, "Equipamento", "cod_equip");
    }

    public boolean reativar(Integer codEquip) {
        return reativarBase(codEquip, "Equipamento", "cod_equip");
    }

    public List<EquipamentoEntity> listarInativos() {
        String sql = "SELECT cod_equip, descricao, peso, cod_tipoeq FROM Equipamento WHERE ativo = false ORDER BY descricao ASC, peso ASC";
        List<EquipamentoEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                EquipamentoEntity eq = new EquipamentoEntity(
                    (Integer)rs.getObject("cod_equip"), rs.getString("descricao"), rs.getDouble("peso"),
                    (Integer)rs.getObject("cod_tipoeq")
                );
                eq.setAtivo(false);
                lista.add(eq);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar equipamentos inativos: " + e.getMessage());
        }
        return lista;
    }
}