package com.cranesystem.crane.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.state.SQLstate;

public class GuindasteDAO implements ICrudDAO<GuindasteEntity,Integer>{
    @Override
    public Integer salvar(GuindasteEntity guindaste) {
        Integer idGerado = null;
        String sqlGuindaste = """
        INSERT INTO Guindaste (modelo, descricao, desc_adic, nome_imag, peso, capac_max, cp_total, lanca_max, jib_max,
        altura_capac_max, raio_min, raio_max, sapata_long, sapata_later, cod_fabric) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        String sqlRelac = "INSERT INTO Guindaste_Equipamento (cod_guind, cod_equip) VALUES (?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao()) {
            conn.setAutoCommit(false); // desligado para garantir que ou salva tudo ou não salva nada

            // salvar o guindaste e pedir a PK pro banco
            try (PreparedStatement stmtGuind = conn.prepareStatement(sqlGuindaste, Statement.RETURN_GENERATED_KEYS)) {
                stmtGuind.setString(1, guindaste.getModelo());
                stmtGuind.setString(2, guindaste.getDescricao());
                stmtGuind.setString(3, guindaste.getDescAdic());
                stmtGuind.setString(4, guindaste.getNomeImag());
                stmtGuind.setDouble(5, guindaste.getPeso());
                stmtGuind.setDouble(6, guindaste.getCapacMax());
                stmtGuind.setObject(7, guindaste.getCpTotal(), java.sql.Types.DOUBLE);
                stmtGuind.setDouble(8, guindaste.getLancaMax());
                stmtGuind.setObject(9, guindaste.getJibMax(), java.sql.Types.DOUBLE);
                stmtGuind.setDouble(10, guindaste.getAlturaCapacMax());
                stmtGuind.setObject(11, guindaste.getRaioMin(), java.sql.Types.DOUBLE);
                stmtGuind.setObject(12, guindaste.getRaioMax(), java.sql.Types.DOUBLE);
                stmtGuind.setDouble(13, guindaste.getSapataLong());
                stmtGuind.setDouble(14, guindaste.getSapataLater());
                stmtGuind.setObject(15, guindaste.getCodFabric(), java.sql.Types.INTEGER);
                stmtGuind.executeUpdate();

                // pegando a PK que o banco acabou de criar
                try (ResultSet rsChaves = stmtGuind.getGeneratedKeys()) {
                    if (rsChaves.next()) {
                        idGerado = rsChaves.getObject(1, Integer.class);

                        // salvar o relacionamento para cada equipamento
                        try (PreparedStatement stmtRelac = conn.prepareStatement(sqlRelac)) {
                            for (EquipamentoEntity equip : guindaste.getEquipamentos()) {
                                stmtRelac.setObject(1, idGerado, java.sql.Types.INTEGER);
                                stmtRelac.setObject(2, equip.getCodEquip(), java.sql.Types.INTEGER);
                                stmtRelac.executeUpdate();
                            }
                        }
                    }
                }
                conn.commit(); // confirma a transação
                return idGerado;
            } catch (SQLException e) {
                SQLstate.setException(e);
                conn.rollback(); // se der erro, desfaz a criação do guindaste
                throw e;
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao salvar guindaste com lista: " + e.getMessage());
            return null;
        }
    }

    @Override
    public GuindasteEntity buscarPorId(Integer codGuind) {
        String sql = "SELECT * FROM Guindaste WHERE cod_guind = ?";
        GuindasteEntity guindaste = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codGuind, java.sql.Types.INTEGER);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    guindaste = new GuindasteEntity((Integer)rs.getObject("cod_guind"), rs.getString("modelo"), rs.getString("descricao"), rs.getString("desc_adic"),
                    rs.getString("nome_imag"), rs.getDouble("peso"), rs.getDouble("capac_max"), getDoubleOrNull(rs, "cp_total"),
                    rs.getDouble("lanca_max"), getDoubleOrNull(rs, "jib_max"), rs.getDouble("altura_capac_max"), getDoubleOrNull(rs, "raio_min"),
                    getDoubleOrNull(rs, "raio_max"), rs.getDouble("sapata_long"), rs.getDouble("sapata_later"), (Integer)rs.getObject("cod_fabric"),
                    buscarEquipamentosDoGuindaste(codGuind));
                    Boolean at = rs.getObject("ativo", Boolean.class);
                    guindaste.setAtivo(at == null ? true : at);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar guindaste: " + e.getMessage());
        }
        return guindaste;
    }

    @Override
    public List<GuindasteEntity> listarTodos() {
        String sql = "SELECT * FROM Guindaste WHERE (ativo = true OR ativo IS NULL) ORDER BY modelo ASC";
        List<GuindasteEntity> listaGuindastes = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                GuindasteEntity guindaste = new GuindasteEntity();
                guindaste = new GuindasteEntity((Integer)rs.getObject("cod_guind"), rs.getString("modelo"), rs.getString("descricao"), rs.getString("desc_adic"),
                rs.getString("nome_imag"), rs.getDouble("peso"), rs.getDouble("capac_max"), getDoubleOrNull(rs, "cp_total"),
                rs.getDouble("lanca_max"), getDoubleOrNull(rs, "jib_max"), rs.getDouble("altura_capac_max"), getDoubleOrNull(rs, "raio_min"),
                getDoubleOrNull(rs, "raio_max"), rs.getDouble("sapata_long"), rs.getDouble("sapata_later"), (Integer)rs.getObject("cod_fabric"),
                buscarEquipamentosDoGuindaste((Integer)rs.getObject("cod_guind")));
                
                listaGuindastes.add(guindaste);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar guindastes: " + e.getMessage());
        }
        return listaGuindastes;
    }

    @Override
    public boolean atualizar(GuindasteEntity guindaste) {
        String sqlGuind = """
        UPDATE Guindaste SET modelo = ?, descricao = ?, desc_adic = ?, nome_imag = ?, peso = ?, capac_max = ?, cp_total = ?,
        lanca_max = ?, jib_max = ?, altura_capac_max = ?, raio_min = ?, raio_max = ?, sapata_long = ?, sapata_later = ?, cod_fabric = ? WHERE cod_guind = ?""";
        
        // apaga as relações antigas e cria as novas
        String sqlDeletarRelac = "DELETE FROM Guindaste_Equipamento WHERE cod_guind = ?";
        String sqlInserirRelac = "INSERT INTO Guindaste_Equipamento (cod_guind, cod_equip) VALUES (?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao()) {
            conn.setAutoCommit(false); // Proteção de transação

            try (PreparedStatement stmtGuind = conn.prepareStatement(sqlGuind);
                 PreparedStatement stmtDel = conn.prepareStatement(sqlDeletarRelac);
                 PreparedStatement stmtIns = conn.prepareStatement(sqlInserirRelac)) {

                // atualiza os dados do Guindaste
                stmtGuind.setString(1, guindaste.getModelo());
                stmtGuind.setString(2, guindaste.getDescricao());
                stmtGuind.setString(3, guindaste.getDescAdic());
                stmtGuind.setString(4, guindaste.getNomeImag());
                stmtGuind.setDouble(5, guindaste.getPeso());
                stmtGuind.setDouble(6, guindaste.getCapacMax());
                stmtGuind.setObject(7, guindaste.getCpTotal(), java.sql.Types.DOUBLE);
                stmtGuind.setDouble(8, guindaste.getLancaMax());
                stmtGuind.setObject(9, guindaste.getJibMax(), java.sql.Types.DOUBLE);
                stmtGuind.setDouble(10, guindaste.getAlturaCapacMax());
                stmtGuind.setObject(11, guindaste.getRaioMin(), java.sql.Types.DOUBLE);
                stmtGuind.setObject(12, guindaste.getRaioMax(), java.sql.Types.DOUBLE);
                stmtGuind.setDouble(13, guindaste.getSapataLong());
                stmtGuind.setDouble(14, guindaste.getSapataLater());
                stmtGuind.setObject(15, guindaste.getCodFabric(), java.sql.Types.INTEGER);
                stmtGuind.setObject(16, guindaste.getCodGuind(), java.sql.Types.INTEGER);
                stmtGuind.executeUpdate();

                // limpa as conexões antigas
                stmtDel.setObject(1, guindaste.getCodGuind(), java.sql.Types.INTEGER);
                stmtDel.executeUpdate();

                // insere a lista atualizada
                for (EquipamentoEntity eq : guindaste.getEquipamentos()) {
                    stmtIns.setObject(1, guindaste.getCodGuind(), java.sql.Types.INTEGER);
                    stmtIns.setObject(2, eq.getCodEquip(), java.sql.Types.INTEGER);
                    stmtIns.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                SQLstate.setException(e);
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao atualizar: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deletar(Integer cod) {
        if (estaVinculadoAPlano(cod)) {
            String sqlRel = "DELETE FROM Guindaste_Equipamento WHERE cod_guind = ?";
            try (Connection conn = CriacaoDeConexoes.obterConexao();
                 PreparedStatement stmtRel = conn.prepareStatement(sqlRel)) {
                stmtRel.setObject(1, cod, java.sql.Types.INTEGER);
                stmtRel.executeUpdate();
            } catch (SQLException ignored) {
            }
            return desativar(cod);
        }
        String sqlDeletarRelac = "DELETE FROM Guindaste_Equipamento WHERE cod_guind = ?";
        String sqlDeletarGuind = "DELETE FROM Guindaste WHERE cod_guind = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmtRelac = conn.prepareStatement(sqlDeletarRelac);
                 PreparedStatement stmtGuind = conn.prepareStatement(sqlDeletarGuind)) {

                // apagando a tabela associativa
                stmtRelac.setObject(1, cod, java.sql.Types.INTEGER);
                stmtRelac.executeUpdate();

                // apagando o guindaste
                stmtGuind.setObject(1, cod, java.sql.Types.INTEGER);
                stmtGuind.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                SQLstate.setException(e);
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao deletar: " + e.getMessage());
            return false;
        }
    }

    public List<EquipamentoEntity> buscarEquipamentosDoGuindaste(int codGuind) {
        String sql = """
        SELECT e.* FROM Equipamento e
        INNER JOIN Guindaste_Equipamento ge ON e.cod_equip = ge.cod_equip
        WHERE ge.cod_guind = ? AND (e.ativo = true OR e.ativo IS NULL)
        ORDER BY e.descricao ASC, e.peso ASC""";
                     
        List<EquipamentoEntity> equipamentos = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setInt(1, codGuind);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EquipamentoEntity eq = new EquipamentoEntity((Integer)rs.getObject("cod_equip"), rs.getString("descricao"), rs.getDouble("peso"),
                    (Integer)rs.getObject("cod_tipoeq"));
                    equipamentos.add(eq);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar equipamentos: " + e.getMessage());
        }
        return equipamentos;
    }
    public List<EquipamentoCardDTO> buscarCardsEquipVinculados(int codGuind) {
        String sql = """
        SELECT e.*, te.descricao AS tipo_equipamento FROM Equipamento e
        INNER JOIN Tipo_Equipamento te ON e.cod_tipoeq = te.cod_tipoeq
        INNER JOIN Guindaste_Equipamento ge ON e.cod_equip = ge.cod_equip
        WHERE ge.cod_guind = ? AND (e.ativo = true OR e.ativo IS NULL)
        ORDER BY te.descricao ASC, e.descricao ASC, e.peso ASC""";
                     
        List<EquipamentoCardDTO> equipamentos = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setInt(1, codGuind);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EquipamentoCardDTO eq = new EquipamentoCardDTO((Integer)rs.getObject("cod_equip"), rs.getString("descricao"),
                    rs.getString("tipo_equipamento"), rs.getDouble("peso"));
                    equipamentos.add(eq);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar equipamentos: " + e.getMessage());
        }
        return equipamentos;
    }
    public double menorCapacMax(){
        return buscaLimiteItem("MIN", "capac_max");
    }
    public double maiorCapacMax(){
        return buscaLimiteItem("MAX", "capac_max");
    }
    public double menorCompLanca(){
        return buscaLimiteItem("MIN", "lanca_max");
    }
    public double maiorCompLanca(){
        return buscaLimiteItem("MAX", "lanca_max");
    }
    public double menorPeso(){
        return buscaLimiteItem("MIN", "peso");
    }
    public double maiorPeso(){
        return buscaLimiteItem("MAX", "peso");
    }
    private double buscaLimiteItem(String limite, String atributo){
        String sql = "SELECT "+limite+"("+atributo+") AS item_buscado FROM Guindaste WHERE (ativo = true OR ativo IS NULL)";
        double itemBuscado = 0;
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                itemBuscado = rs.getDouble("item_buscado");
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return itemBuscado;
    }
    public List<String> listarModelosPorFabricantes(List<Integer> listaCodFabricantes) {
        List<String> modelos = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT DISTINCT modelo FROM Guindaste WHERE (ativo = true OR ativo IS NULL) ");

        // se a lista não estiver vazia, o filtro IN é aplicado
        if (listaCodFabricantes != null && !listaCodFabricantes.isEmpty()) {
            String interrogacoes = String.join(",", java.util.Collections.nCopies(listaCodFabricantes.size(), "?"));
            sql.append("AND cod_fabric IN (").append(interrogacoes).append(") ");
            parametrosSql.addAll(listaCodFabricantes);
        }

        sql.append("ORDER BY modelo ASC"); // pra listar os modelos em ordem alfabética

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametrosSql.size(); i++) {
                stmt.setObject(i + 1, parametrosSql.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    modelos.add(rs.getString("modelo"));
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            e.printStackTrace();
        }
        return modelos;
    }
    public List<GuindasteCardDTO> listarPorFiltro(List<Integer> listaCodFabric, String modelo, Double compLancaInf, Double compLancaSup, Double capacMaxInf, Double capacMaxSup,
      Double pesoInf, Double pesoSup){
        List<GuindasteCardDTO> resultados = new ArrayList<>();
        List<Object> parametrosSql = new ArrayList<>(); // Guarda os valores na ordem exata

        // SELECT base, com DISTINCT para garantir que não venham equipamentos duplicados
        StringBuilder sql = new StringBuilder(
        """
            SELECT DISTINCT gd.cod_guind, gd.modelo, gd.nome_imag, gd.peso, gd.capac_max, gd.altura_capac_max, gd.lanca_max, gd.sapata_long, gd.sapata_later,
            f.nome FROM Guindaste gd 
            INNER JOIN Fabricante f ON gd.cod_fabric = f.cod_fabric""");

        // WHERE 1=1 necessário pra impedir erros com sintaxe incorreta (uso do AND)
        sql.append(" WHERE (gd.ativo = true OR gd.ativo IS NULL) ");

        // primeiro filtro, lista de fabricantes
        if (listaCodFabric != null && !listaCodFabric.isEmpty()) {
            // a quantidade de interrogações são baseadas no tamanho da lista.
            String interrogacoes = String.join(",", java.util.Collections.nCopies(listaCodFabric.size(), "?"));
            
            sql.append("AND gd.cod_fabric IN (").append(interrogacoes).append(") ");
            parametrosSql.addAll(listaCodFabric); // adiciona todos os códigos dos tipos na lista
        }
        // segundo filtro, caso tenha um modelo escolhido
        if (modelo != null) {
            sql.append("AND gd.modelo = ? ");
            parametrosSql.add(modelo);
        }
        // terceiro filtro, limite inferior do comprimento de lança máximo
        if (compLancaInf != null) {
            sql.append("AND gd.lanca_max >= ? ");
            parametrosSql.add(compLancaInf);
        }
        // quarto filtro, limite superior do comprimento de lança máximo
        if (compLancaSup != null) {
            sql.append("AND gd.lanca_max <= ? ");
            parametrosSql.add(compLancaSup);
        }
        // quinto filtro, limite inferior da capacidade máxima
        if (capacMaxInf != null) {
            sql.append("AND gd.capac_max >= ? ");
            parametrosSql.add(capacMaxInf);
        }
        // sexto filtro, limite superior da capacidade máxima
        if (capacMaxSup != null) {
            sql.append("AND gd.capac_max <= ? ");
            parametrosSql.add(capacMaxSup);
        }
        // sétimo filtro, peso mínimo
        if (pesoInf != null) {
            sql.append("AND gd.peso >= ? ");
            parametrosSql.add(pesoInf);
        }
        // oitavo filtro, peso máximo
        if (pesoSup != null) {
            sql.append("AND gd.peso <= ? ");
            parametrosSql.add(pesoSup);
        }

        sql.append("ORDER BY gd.modelo ASC ");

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
                    GuindasteCardDTO card = new GuindasteCardDTO((Integer)rs.getObject("cod_guind"), rs.getString("modelo"),rs.getString("nome_imag"), rs.getDouble("peso"),
                    rs.getDouble("capac_max"), rs.getDouble("altura_capac_max"), rs.getDouble("lanca_max"), rs.getDouble("sapata_long"), rs.getDouble("sapata_later"),
                    rs.getString("nome"));
                    resultados.add(card);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro crítico ao filtrar guindastes: " + e.getMessage());
        }

        return resultados;
    }

    public List<GuindasteEntity> listarCaixaFiltro() {
        String sql = "SELECT g.cod_guind, g.modelo FROM Guindaste g WHERE (g.ativo = true OR g.ativo IS NULL) ORDER BY g.modelo ASC";
        List<GuindasteEntity> listaGuindastes = new ArrayList<>();

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                GuindasteEntity guindaste = new GuindasteEntity();
                guindaste.setCodGuind(rs.getObject("cod_guind", Integer.class));
                guindaste.setModelo(rs.getString("modelo"));
                listaGuindastes.add(guindaste);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar guindastes: " + e.getMessage());
        }
        return listaGuindastes;
    }

    public Integer buscarIdPorModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            return null;
        }
        String sql = "SELECT cod_guind FROM Guindaste WHERE UPPER(modelo) = UPPER(?) AND (ativo = true OR ativo IS NULL) LIMIT 1";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, modelo.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getObject("cod_guind", Integer.class);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao buscar guindaste por modelo: " + e.getMessage());
        }
        return null;
    }

    public boolean desativar(Integer codGuind) {
        return desativarBase(codGuind, "Guindaste", "cod_guind");
    }

    public boolean reativar(Integer codGuind) {
        return reativarBase(codGuind, "Guindaste", "cod_guind");
    }

    public boolean estaVinculadoAPlano(Integer codGuind) {
        return estaVinculadoBase(codGuind, "Plano_Rigging", "cod_guind");
    }

    public List<GuindasteEntity> listarInativos() {
        String sql = "SELECT * FROM Guindaste WHERE ativo = false ORDER BY modelo ASC";
        List<GuindasteEntity> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                GuindasteEntity guindaste = new GuindasteEntity(
                    (Integer)rs.getObject("cod_guind"), rs.getString("modelo"), rs.getString("descricao"), rs.getString("desc_adic"),
                    rs.getString("nome_imag"), rs.getDouble("peso"), rs.getDouble("capac_max"), getDoubleOrNull(rs, "cp_total"),
                    rs.getDouble("lanca_max"), getDoubleOrNull(rs, "jib_max"), rs.getDouble("altura_capac_max"), getDoubleOrNull(rs, "raio_min"),
                    getDoubleOrNull(rs, "raio_max"), rs.getDouble("sapata_long"), rs.getDouble("sapata_later"), (Integer)rs.getObject("cod_fabric"),
                    null
                );
                guindaste.setAtivo(false);
                lista.add(guindaste);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar guindastes inativos: " + e.getMessage());
        }
        return lista;
    }
}