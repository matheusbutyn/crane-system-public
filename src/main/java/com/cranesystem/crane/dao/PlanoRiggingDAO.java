package com.cranesystem.crane.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.image.Image;

import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.dto.PlanoCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

public class PlanoRiggingDAO implements ICrudDAO<PlanoRiggingEntity,Integer>{
    @Override
    public Integer salvar(PlanoRiggingEntity planoRigging) {
        String sql = """
        INSERT INTO Plano_Rigging (data_abertura, data_modificacao, status_plano, revisao_int, revisao_ext, sigla_plano, sigla_form, desc_objeto, desc_marg_objeto,
        desc_carga, qtd_carga, peso_carga, comp_eslinga, cateto_adj_b, cateto_adj_c, raio_eslinga, qtd_pts_pega, local, resis_solo, cod_solicit, cod_exec,
        cod_guind, cod_rigger, cod_eng, cod_config, cod_tipo_solo, desc_cabo, comp_cabo, peso_por_comp_cabo, pernas_cabo, diam_cabo, cod_plano_origem, motivo_revisao) VALUES (?, ?, CAST(? AS tipos_status), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setObject(1, planoRigging.getDataAbertura());
            stmt.setObject(2, planoRigging.getDataModificacao());
            stmt.setString(3, planoRigging.getStatusPlano());
            stmt.setInt(4, planoRigging.getRevisaoInt());
            stmt.setInt(5, planoRigging.getRevisaoExt());
            stmt.setString(6, planoRigging.getSiglaPlano());
            stmt.setString(7, planoRigging.getSiglaForm());
            stmt.setString(8, planoRigging.getDescObjeto());
            stmt.setString(9, planoRigging.getDescMargObjeto());
            stmt.setString(10, planoRigging.getDescCarga());
            stmt.setInt(11, planoRigging.getQtdCarga());
            stmt.setDouble(12, planoRigging.getPesoCarga());
            stmt.setDouble(13, planoRigging.getCompEslinga());
            stmt.setObject(14, planoRigging.getCatetoAdjB(), java.sql.Types.DOUBLE);
            stmt.setObject(15, planoRigging.getCatetoAdjC(), java.sql.Types.DOUBLE);
            stmt.setObject(16, planoRigging.getRaioEslinga(), java.sql.Types.DOUBLE);
            stmt.setInt(17, planoRigging.getQtdPtsPega());
            stmt.setString(18, planoRigging.getLocal());
            stmt.setDouble(19, planoRigging.getResisSolo());
            stmt.setObject(20, planoRigging.getCodSolicit(), java.sql.Types.INTEGER);
            stmt.setObject(21, planoRigging.getCodExec(), java.sql.Types.INTEGER);
            stmt.setObject(22, planoRigging.getCodGuind(), java.sql.Types.INTEGER);
            stmt.setObject(23, planoRigging.getCodRigger(), java.sql.Types.INTEGER);
            stmt.setObject(24, planoRigging.getCodEng(), java.sql.Types.INTEGER);
            stmt.setObject(25, planoRigging.getCodConfig(), java.sql.Types.INTEGER);
            stmt.setObject(26, planoRigging.getCodTipoSolo(), java.sql.Types.INTEGER);
            stmt.setString(27, planoRigging.getDescCabo());
            stmt.setObject(28, planoRigging.getCompCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(29, planoRigging.getPesoPorCompCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(30, planoRigging.getPernasCabo(), java.sql.Types.INTEGER);
            stmt.setObject(31, planoRigging.getDiamCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(32, planoRigging.getCodPlanoOrigem(), java.sql.Types.INTEGER);
            stmt.setString(33, planoRigging.getMotivoRevisao());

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
    public PlanoRiggingEntity buscarPorId(Integer codPlano) {
        String sql = "SELECT * FROM Plano_Rigging WHERE cod_plano = ?";
        PlanoRiggingEntity planoRigging = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, codPlano, java.sql.Types.INTEGER);
            
            try (ResultSet rs = stmt.executeQuery()) { // ResultSet é a "tabela" virtual que o banco devolve
                if (rs.next()) {
                    planoRigging = new PlanoRiggingEntity((Integer)rs.getObject("cod_plano"), rs.getObject("data_abertura", LocalDateTime.class),
                    rs.getObject("data_modificacao", LocalDateTime.class), rs.getString("status_plano"), rs.getInt("revisao_int"), rs.getInt("revisao_ext"),
                    rs.getString("sigla_plano"), rs.getString("sigla_form"), rs.getString("desc_objeto"), rs.getString("desc_marg_objeto"), rs.getString("desc_carga"),
                    rs.getInt("qtd_carga"), rs.getDouble("peso_carga"), rs.getString("desc_cabo"), getDoubleOrNull(rs, "comp_cabo"), getDoubleOrNull(rs, "peso_por_comp_cabo"), (Integer)rs.getObject("pernas_cabo"), getDoubleOrNull(rs, "diam_cabo"), rs.getDouble("comp_eslinga"), getDoubleOrNull(rs, "cateto_adj_b"),
                    getDoubleOrNull(rs, "cateto_adj_c"), getDoubleOrNull(rs, "raio_eslinga"),rs.getInt("qtd_pts_pega"), rs.getString("local"),
                    rs.getDouble("resis_solo"), (Integer)rs.getObject("cod_solicit"), (Integer)rs.getObject("cod_exec"), (Integer)rs.getObject("cod_guind"),
                    (Integer)rs.getObject("cod_rigger"),(Integer)rs.getObject("cod_eng"),(Integer)rs.getObject("cod_config"),(Integer)rs.getObject("cod_tipo_solo"));
                    preencherCamposRevisao(planoRigging, rs);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return planoRigging;
    }

    @Override
    public List<PlanoRiggingEntity> listarTodos() {
        String sql = """
    SELECT cod_plano, data_abertura, data_modificacao, status_plano, revisao_int, revisao_ext,
           sigla_plano, sigla_form, desc_objeto, desc_marg_objeto, desc_carga, qtd_carga,
           peso_carga, desc_cabo, comp_cabo, peso_por_comp_cabo, pernas_cabo, diam_cabo,
           comp_eslinga, cateto_adj_b, cateto_adj_c, raio_eslinga, qtd_pts_pega, local,
           resis_solo, cod_solicit, cod_exec, cod_guind, cod_rigger, cod_eng, cod_config,
           cod_tipo_solo, cod_plano_origem, motivo_revisao
    FROM Plano_Rigging
    ORDER BY data_abertura DESC, cod_plano DESC
""";
        List<PlanoRiggingEntity> lista = new ArrayList<>();
        PlanoRiggingEntity planoRigging = null;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // fica em loop enquanto tiver linhas no banco
            while (rs.next()) {
                planoRigging = new PlanoRiggingEntity((Integer)rs.getObject("cod_plano"), rs.getObject("data_abertura", LocalDateTime.class),
                rs.getObject("data_modificacao", LocalDateTime.class), rs.getString("status_plano"), rs.getInt("revisao_int"), rs.getInt("revisao_ext"),
                rs.getString("sigla_plano"), rs.getString("sigla_form"), rs.getString("desc_objeto"), rs.getString("desc_marg_objeto"), rs.getString("desc_carga"),
                rs.getInt("qtd_carga"), rs.getDouble("peso_carga"), rs.getString("desc_cabo"), getDoubleOrNull(rs, "comp_cabo"), getDoubleOrNull(rs, "peso_por_comp_cabo"), (Integer)rs.getObject("pernas_cabo"), getDoubleOrNull(rs, "diam_cabo"), rs.getDouble("comp_eslinga"), getDoubleOrNull(rs, "cateto_adj_b"),
                getDoubleOrNull(rs, "cateto_adj_c"), getDoubleOrNull(rs, "raio_eslinga"),rs.getInt("qtd_pts_pega"), rs.getString("local"),
                rs.getDouble("resis_solo"), (Integer)rs.getObject("cod_solicit"), (Integer)rs.getObject("cod_exec"), (Integer)rs.getObject("cod_guind"),
                (Integer)rs.getObject("cod_rigger"),(Integer)rs.getObject("cod_eng"),(Integer)rs.getObject("cod_config"),(Integer)rs.getObject("cod_tipo_solo"));
                preencherCamposRevisao(planoRigging, rs);
                lista.add(planoRigging);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean atualizar(PlanoRiggingEntity planoRigging) {
        String sql = """
        UPDATE Plano_Rigging SET data_abertura = ?, data_modificacao = ?, status_plano = CAST(? AS tipos_status), revisao_int = ?, revisao_ext = ?, sigla_plano = ?, sigla_form = ?,
        desc_objeto = ?, desc_marg_objeto = ?, desc_carga = ?, qtd_carga = ?, peso_carga = ?, comp_eslinga = ?, cateto_adj_b = ?, cateto_adj_c = ?, raio_eslinga = ?,
        qtd_pts_pega = ?, local = ?, resis_solo = ?, cod_solicit = ?, cod_exec = ?, cod_guind = ?, cod_rigger = ?, cod_eng = ?, cod_config = ?,
        cod_tipo_solo = ?, desc_cabo = ?, comp_cabo = ?, peso_por_comp_cabo = ?, pernas_cabo = ?, diam_cabo = ?, cod_plano_origem = ?, motivo_revisao = ? WHERE cod_plano = ?""";

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, planoRigging.getDataAbertura());
            stmt.setObject(2, planoRigging.getDataModificacao());
            stmt.setString(3, planoRigging.getStatusPlano());
            stmt.setInt(4, planoRigging.getRevisaoInt());
            stmt.setInt(5, planoRigging.getRevisaoExt());
            stmt.setString(6, planoRigging.getSiglaPlano());
            stmt.setString(7, planoRigging.getSiglaForm());
            stmt.setString(8, planoRigging.getDescObjeto());
            stmt.setString(9, planoRigging.getDescMargObjeto());
            stmt.setString(10, planoRigging.getDescCarga());
            stmt.setInt(11, planoRigging.getQtdCarga());
            stmt.setDouble(12, planoRigging.getPesoCarga());
            stmt.setDouble(13, planoRigging.getCompEslinga());
            stmt.setObject(14, planoRigging.getCatetoAdjB(), java.sql.Types.DOUBLE);
            stmt.setObject(15, planoRigging.getCatetoAdjC(), java.sql.Types.DOUBLE);
            stmt.setObject(16, planoRigging.getRaioEslinga(), java.sql.Types.DOUBLE);
            stmt.setInt(17, planoRigging.getQtdPtsPega());
            stmt.setString(18, planoRigging.getLocal());
            stmt.setDouble(19, planoRigging.getResisSolo());
            stmt.setObject(20, planoRigging.getCodSolicit(), java.sql.Types.INTEGER);
            stmt.setObject(21, planoRigging.getCodExec(), java.sql.Types.INTEGER);
            stmt.setObject(22, planoRigging.getCodGuind(), java.sql.Types.INTEGER);
            stmt.setObject(23, planoRigging.getCodRigger(), java.sql.Types.INTEGER);
            stmt.setObject(24, planoRigging.getCodEng(), java.sql.Types.INTEGER);
            stmt.setObject(25, planoRigging.getCodConfig(), java.sql.Types.INTEGER);
            stmt.setObject(26, planoRigging.getCodTipoSolo(), java.sql.Types.INTEGER);
            stmt.setString(27, planoRigging.getDescCabo());
            stmt.setObject(28, planoRigging.getCompCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(29, planoRigging.getPesoPorCompCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(30, planoRigging.getPernasCabo(), java.sql.Types.INTEGER);
            stmt.setObject(31, planoRigging.getDiamCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(32, planoRigging.getCodPlanoOrigem(), java.sql.Types.INTEGER);
            stmt.setString(33, planoRigging.getMotivoRevisao());
            stmt.setObject(34, planoRigging.getCodPlano(), java.sql.Types.INTEGER);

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
        return deletarPlanoCompleto(cod);
    }

    public boolean salvarPlanoCompleto(SessaoPlanoDTO sessao) throws Exception {
        List<File> arquivosNovosCriadosNoDisco = new ArrayList<>();

        String sqlRiggerInsert = "INSERT INTO Rigger (nome, registro, fone, email, eh_terceiro) VALUES (?, ?, ?, ?, ?)";
        String sqlRiggerUpdate = "UPDATE Rigger SET nome = ?, registro = ?, fone = ?, email = ? WHERE cod_rigger = ? AND eh_terceiro = true";

        String sqlConfigInsert = """
            INSERT INTO Configuracao_Plano (momento_max, comp_lanca, lanca_angulo_min, lanca_angulo_max, comp_jib, offset_jib, raio_op_max,
            tambor, vento_max, giro_quad_ini, giro_quad_fin, qtd_sapatas, abertura_sapatas, sapatas_med_longit,
            sapatas_med_lateral) VALUES (?, ?, ?, ?, ?, ?, ?, CAST(? AS tipos_tambor), ?, CAST(? AS tipos_giro), CAST(? AS tipos_giro), ?, CAST(? AS tipos_sapatas), ?, ?)""";

        String sqlConfigUpdate = """
            UPDATE Configuracao_Plano SET momento_max = ?, comp_lanca = ?, lanca_angulo_min = ?, lanca_angulo_max = ?, comp_jib = ?, offset_jib = ?, raio_op_max = ?,
            tambor = CAST(? AS tipos_tambor), vento_max = ?, giro_quad_ini = CAST(? AS tipos_giro), giro_quad_fin = CAST(? AS tipos_giro), qtd_sapatas = ?, abertura_sapatas = CAST(? AS tipos_sapatas),
            sapatas_med_longit = ?, sapatas_med_lateral = ? WHERE cod_config = ?""";

        String sqlPlanoInsert = """
            INSERT INTO Plano_Rigging (data_abertura, data_modificacao, status_plano, revisao_int, revisao_ext, sigla_plano, sigla_form, desc_objeto,
            desc_marg_objeto, desc_carga, qtd_carga, peso_carga, comp_eslinga, cateto_adj_b, cateto_adj_c, raio_eslinga, qtd_pts_pega, local,
            resis_solo, cod_solicit, cod_exec, cod_guind, cod_rigger, cod_eng, cod_config, cod_tipo_solo, desc_cabo, comp_cabo, peso_por_comp_cabo, pernas_cabo, diam_cabo, cod_plano_origem, motivo_revisao)
             VALUES (?, ?, CAST(? AS tipos_status), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

        String sqlPlanoUpdate = """
            UPDATE Plano_Rigging SET data_abertura = ?, data_modificacao = ?, status_plano = CAST(? AS tipos_status), revisao_int = ?, revisao_ext = ?, sigla_plano = ?, sigla_form = ?,
            desc_objeto = ?, desc_marg_objeto = ?, desc_carga = ?, qtd_carga = ?, peso_carga = ?, comp_eslinga = ?, cateto_adj_b = ?, cateto_adj_c = ?, raio_eslinga = ?,
            qtd_pts_pega = ?, local = ?, resis_solo = ?, cod_solicit = ?, cod_exec = ?, cod_guind = ?, cod_rigger = ?, cod_eng = ?, cod_config = ?,
            cod_tipo_solo = ?, desc_cabo = ?, comp_cabo = ?, peso_por_comp_cabo = ?, pernas_cabo = ?, diam_cabo = ?, cod_plano_origem = ?, motivo_revisao = ? WHERE cod_plano = ?""";

        String sqlEquip = """
            INSERT INTO Plano_Equipamento (qtd, peso_atribuido, compoe_levant_total, compoe_icamento, compoe_massa_eslinga, cod_plano, cod_equip)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";

        String sqlImg = "INSERT INTO Imagem_Plano (categoria, nome_imag, cod_plano) VALUES (?, ?, ?)";

        try (Connection conn = CriacaoDeConexoes.obterConexao()) {
            conn.setAutoCommit(false); // inicia a transação conjunta (ou salva tudo ou salva nada)

            try {
                PlanoRiggingEntity plano = sessao.getPlano();
                ConfiguracaoPlanoEntity config = sessao.getConfiguracao();
                int codPlanoFinal;
                Integer riggerAntigoParaDeletar = null;

                // Valida no banco se o plano realmente existe antes de assumir modo de edição
                boolean emEdicao = false;
                if (sessao.getPlano() != null && sessao.getPlano().getCodPlano() != null) {
                    String sqlExiste = "SELECT 1 FROM Plano_Rigging WHERE cod_plano = ?";
                    try (PreparedStatement stmtExiste = conn.prepareStatement(sqlExiste)) {
                        stmtExiste.setInt(1, sessao.getPlano().getCodPlano());
                        try (ResultSet rsExiste = stmtExiste.executeQuery()) {
                            emEdicao = rsExiste.next();
                        }
                    }
                }

                boolean ehTerceiroAgora = sessao.getRiggerTerceiro() != null && sessao.getRiggerTerceiro().getEhTerceiro();

                if (!emEdicao) {
                    // se não está em edição, então deve usar o INSERT em tudo

                    // analisa se há rigger terceiro e reaproveita caso já exista (ex.: revisões/cópias do mesmo plano)
                    if (ehTerceiroAgora) {
                        Integer codExistente = null;
                        String sqlBuscaTerceiro = "SELECT cod_rigger FROM Rigger WHERE UPPER(registro) = UPPER(?) AND eh_terceiro = true";
                        try (PreparedStatement stmtBusca = conn.prepareStatement(sqlBuscaTerceiro)) {
                            stmtBusca.setString(1, sessao.getRiggerTerceiro().getRegistro());
                            try (ResultSet rs = stmtBusca.executeQuery()) {
                                if (rs.next()) codExistente = rs.getInt(1);
                            }
                        }
                        if (codExistente != null) {
                            try (PreparedStatement stmt = conn.prepareStatement(sqlRiggerUpdate)) {
                                stmt.setString(1, sessao.getRiggerTerceiro().getNome());
                                stmt.setString(2, sessao.getRiggerTerceiro().getRegistro());
                                stmt.setString(3, sessao.getRiggerTerceiro().getFone());
                                stmt.setString(4, sessao.getRiggerTerceiro().getEmail());
                                stmt.setInt(5, codExistente);
                                stmt.executeUpdate();
                            }
                            plano.setCodRigger(codExistente);
                        } else {
                            try (PreparedStatement stmt = conn.prepareStatement(sqlRiggerInsert, Statement.RETURN_GENERATED_KEYS)) {
                                stmt.setString(1, sessao.getRiggerTerceiro().getNome());
                                stmt.setString(2, sessao.getRiggerTerceiro().getRegistro());
                                stmt.setString(3, sessao.getRiggerTerceiro().getFone());
                                stmt.setString(4, sessao.getRiggerTerceiro().getEmail());
                                stmt.setBoolean(5, true);
                                stmt.executeUpdate();
                                try (ResultSet rs = stmt.getGeneratedKeys()) {
                                    if (rs.next()) plano.setCodRigger(rs.getInt(1));
                                }
                            }
                        }
                    }

                    // insere configuração do Plano
                    try (PreparedStatement stmt = conn.prepareStatement(sqlConfigInsert, Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setDouble(1, config.getMomentoMax());
                        stmt.setDouble(2, config.getCompLanca());
                        stmt.setDouble(3, config.getLancaAnguloMin());
                        stmt.setDouble(4, config.getLancaAnguloMax());
                        stmt.setObject(5, config.getCompJib(), java.sql.Types.DOUBLE);
                        stmt.setObject(6, config.getOffsetJib(), java.sql.Types.INTEGER);
                        stmt.setDouble(7, config.getRaioOpMax());
                        stmt.setString(8, config.getTambor());
                        stmt.setDouble(9, config.getVentoMax());
                        stmt.setString(10, config.getGiroQuadIni());
                        stmt.setString(11, config.getGiroQuadFin());
                        stmt.setInt(12, config.getQtdSapatas());
                        stmt.setString(13, config.getAberturaSapatas());
                        stmt.setDouble(14, config.getSapatasMedLongit());
                        stmt.setDouble(15, config.getSapatasMedLateral());
                        stmt.executeUpdate();
                        try (ResultSet rs = stmt.getGeneratedKeys()) {
                            if (rs.next()) plano.setCodConfig(rs.getInt(1));
                        }
                    }

                    // insere plano de Rigging
                    try (PreparedStatement stmt = conn.prepareStatement(sqlPlanoInsert, Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setObject(1, plano.getDataAbertura() != null ? plano.getDataAbertura() : LocalDateTime.now());
                        stmt.setObject(2, LocalDateTime.now());
                        stmt.setString(3, plano.getStatusPlano() != null ? plano.getStatusPlano() : "Pendente");
                        stmt.setInt(4, plano.getRevisaoInt());
                        stmt.setInt(5, plano.getRevisaoExt());
                        stmt.setString(6, plano.getSiglaPlano());
                        stmt.setString(7, plano.getSiglaForm());
                        stmt.setString(8, plano.getDescObjeto());
                        stmt.setString(9, plano.getDescMargObjeto());
                        stmt.setString(10, plano.getDescCarga());
                        stmt.setInt(11, plano.getQtdCarga());
                        stmt.setDouble(12, plano.getPesoCarga());
                        stmt.setDouble(13, plano.getCompEslinga());
                        stmt.setObject(14, plano.getCatetoAdjB(), java.sql.Types.DOUBLE);
                        stmt.setObject(15, plano.getCatetoAdjC(), java.sql.Types.DOUBLE);
                        stmt.setObject(16, plano.getRaioEslinga(), java.sql.Types.DOUBLE);
                        stmt.setInt(17, plano.getQtdPtsPega());
                        stmt.setString(18, plano.getLocal());
                        stmt.setDouble(19, plano.getResisSolo());
                        stmt.setObject(20, plano.getCodSolicit(), java.sql.Types.INTEGER);
                        stmt.setObject(21, plano.getCodExec(), java.sql.Types.INTEGER);
                        stmt.setObject(22, plano.getCodGuind(), java.sql.Types.INTEGER);
                        stmt.setObject(23, plano.getCodRigger(), java.sql.Types.INTEGER);
                        stmt.setObject(24, plano.getCodEng(), java.sql.Types.INTEGER);
                        stmt.setObject(25, plano.getCodConfig(), java.sql.Types.INTEGER);
                        stmt.setObject(26, plano.getCodTipoSolo(), java.sql.Types.INTEGER);
                        stmt.setString(27, plano.getDescCabo());
                        stmt.setObject(28, plano.getCompCabo(), java.sql.Types.DOUBLE);
                        stmt.setObject(29, plano.getPesoPorCompCabo(), java.sql.Types.DOUBLE);
                        stmt.setObject(30, plano.getPernasCabo(), java.sql.Types.INTEGER);
                        stmt.setObject(31, plano.getDiamCabo(), java.sql.Types.DOUBLE);
                        stmt.setObject(32, plano.getCodPlanoOrigem(), java.sql.Types.INTEGER);
                        stmt.setString(33, plano.getMotivoRevisao());
                        stmt.executeUpdate();
                        try (ResultSet rs = stmt.getGeneratedKeys()) {
                            if (rs.next()) {
                                codPlanoFinal = rs.getInt(1);
                                plano.setCodPlano(codPlanoFinal);
                            } else {
                                throw new SQLException("Não foi possível gerar o código do Plano de Rigging.");
                            }
                        }
                    }

                } else {
                    // se está em edição, então usa o UPDATE em tudo
                    codPlanoFinal = plano.getCodPlano();

                    // identifica quem é o rigger atualmente no banco para esse plano
                    Integer codRiggerBanco = null;
                    boolean riggerBancoEraTerceiro = false;
                    String sqlBuscaRigger = """
                        SELECT r.cod_rigger, r.eh_terceiro 
                        FROM Plano_Rigging p 
                        JOIN Rigger r ON p.cod_rigger = r.cod_rigger 
                        WHERE p.cod_plano = ?""";
                    try (PreparedStatement stmtBuscaRigger = conn.prepareStatement(sqlBuscaRigger)) {
                        stmtBuscaRigger.setInt(1, codPlanoFinal);
                        try (ResultSet rs = stmtBuscaRigger.executeQuery()) {
                            if (rs.next()) {
                                codRiggerBanco = rs.getInt("cod_rigger");
                                riggerBancoEraTerceiro = rs.getBoolean("eh_terceiro");
                            }
                        }
                    }

                    if (ehTerceiroAgora) {
                        if (riggerBancoEraTerceiro && codRiggerBanco != null) {
                            // se já e continua sendo terceiro, só atualiza seus dados
                            try (PreparedStatement stmt = conn.prepareStatement(sqlRiggerUpdate)) {
                                stmt.setString(1, sessao.getRiggerTerceiro().getNome());
                                stmt.setString(2, sessao.getRiggerTerceiro().getRegistro());
                                stmt.setString(3, sessao.getRiggerTerceiro().getFone());
                                stmt.setString(4, sessao.getRiggerTerceiro().getEmail());
                                stmt.setInt(5, codRiggerBanco);
                                stmt.executeUpdate();
                            }
                            plano.setCodRigger(codRiggerBanco);
                        } else {
                        // se era interno e virou terceiro agora, insere o novo terceiro
                            try (PreparedStatement stmt = conn.prepareStatement(sqlRiggerInsert, Statement.RETURN_GENERATED_KEYS)) {
                                stmt.setString(1, sessao.getRiggerTerceiro().getNome());
                                stmt.setString(2, sessao.getRiggerTerceiro().getRegistro());
                                stmt.setString(3, sessao.getRiggerTerceiro().getFone());
                                stmt.setString(4, sessao.getRiggerTerceiro().getEmail());
                                stmt.setBoolean(5, true);
                                stmt.executeUpdate();
                                try (ResultSet rs = stmt.getGeneratedKeys()) {
                                    if (rs.next()) plano.setCodRigger(rs.getInt(1));
                                }
                            }
                        }
                    } else {
                        // se o rigger anterior do plano era terceiro mas já não é mais, guarda para deletá-lo do banco após desvincular
                        if (riggerBancoEraTerceiro && codRiggerBanco != null) {
                            riggerAntigoParaDeletar = codRiggerBanco;
                        }
                    }

                    // configuração (UPDATE pelo cod_config)
                    Integer codConfigAlvo = plano.getCodConfig();
                    if (codConfigAlvo == null) {
                        String sqlBuscaCfg = "SELECT cod_config FROM Plano_Rigging WHERE cod_plano = ?";
                        try (PreparedStatement stmtBuscaCfg = conn.prepareStatement(sqlBuscaCfg)) {
                            stmtBuscaCfg.setInt(1, codPlanoFinal);
                            try (ResultSet rs = stmtBuscaCfg.executeQuery()) {
                                if (rs.next()) codConfigAlvo = rs.getInt("cod_config");
                            }
                        }
                    }
                    if (codConfigAlvo == null) codConfigAlvo = config.getCodConfig();

                    try (PreparedStatement stmt = conn.prepareStatement(sqlConfigUpdate)) {
                        stmt.setDouble(1, config.getMomentoMax());
                        stmt.setDouble(2, config.getCompLanca());
                        stmt.setDouble(3, config.getLancaAnguloMin());
                        stmt.setDouble(4, config.getLancaAnguloMax());
                        stmt.setObject(5, config.getCompJib(), java.sql.Types.DOUBLE);
                        stmt.setObject(6, config.getOffsetJib(), java.sql.Types.INTEGER);
                        stmt.setDouble(7, config.getRaioOpMax());
                        stmt.setString(8, config.getTambor());
                        stmt.setDouble(9, config.getVentoMax());
                        stmt.setString(10, config.getGiroQuadIni());
                        stmt.setString(11, config.getGiroQuadFin());
                        stmt.setInt(12, config.getQtdSapatas());
                        stmt.setString(13, config.getAberturaSapatas());
                        stmt.setDouble(14, config.getSapatasMedLongit());
                        stmt.setDouble(15, config.getSapatasMedLateral());
                        stmt.setInt(16, codConfigAlvo);
                        stmt.executeUpdate();
                    }
                    plano.setCodConfig(codConfigAlvo);

                    // plano de rigging (UPDATE)
                    try (PreparedStatement stmt = conn.prepareStatement(sqlPlanoUpdate)) {
                        stmt.setObject(1, plano.getDataAbertura() != null ? plano.getDataAbertura() : LocalDateTime.now());
                        stmt.setObject(2, LocalDateTime.now()); // data_modificacao
                        stmt.setString(3, plano.getStatusPlano() != null ? plano.getStatusPlano() : "Pendente");
                        stmt.setInt(4, plano.getRevisaoInt());
                        stmt.setInt(5, plano.getRevisaoExt());
                        stmt.setString(6, plano.getSiglaPlano());
                        stmt.setString(7, plano.getSiglaForm());
                        stmt.setString(8, plano.getDescObjeto());
                        stmt.setString(9, plano.getDescMargObjeto());
                        stmt.setString(10, plano.getDescCarga());
                        stmt.setInt(11, plano.getQtdCarga());
                        stmt.setDouble(12, plano.getPesoCarga());
                        stmt.setDouble(13, plano.getCompEslinga());
                        stmt.setObject(14, plano.getCatetoAdjB(), java.sql.Types.DOUBLE);
                        stmt.setObject(15, plano.getCatetoAdjC(), java.sql.Types.DOUBLE);
                        stmt.setObject(16, plano.getRaioEslinga(), java.sql.Types.DOUBLE);
                        stmt.setInt(17, plano.getQtdPtsPega());
                        stmt.setString(18, plano.getLocal());
                        stmt.setDouble(19, plano.getResisSolo());
                        stmt.setObject(20, plano.getCodSolicit(), java.sql.Types.INTEGER);
                        stmt.setObject(21, plano.getCodExec(), java.sql.Types.INTEGER);
                        stmt.setObject(22, plano.getCodGuind(), java.sql.Types.INTEGER);
                        stmt.setObject(23, plano.getCodRigger(), java.sql.Types.INTEGER);
                        stmt.setObject(24, plano.getCodEng(), java.sql.Types.INTEGER);
                        stmt.setObject(25, plano.getCodConfig(), java.sql.Types.INTEGER);
                        stmt.setObject(26, plano.getCodTipoSolo(), java.sql.Types.INTEGER);
                        stmt.setString(27, plano.getDescCabo());
                        stmt.setObject(28, plano.getCompCabo(), java.sql.Types.DOUBLE);
                        stmt.setObject(29, plano.getPesoPorCompCabo(), java.sql.Types.DOUBLE);
                        stmt.setObject(30, plano.getPernasCabo(), java.sql.Types.INTEGER);
                        stmt.setObject(31, plano.getDiamCabo(), java.sql.Types.DOUBLE);
                        stmt.setObject(32, plano.getCodPlanoOrigem(), java.sql.Types.INTEGER);
                        stmt.setString(33, plano.getMotivoRevisao());
                        stmt.setInt(34, codPlanoFinal);
                        int linhasAfetadas = stmt.executeUpdate();
                        if (linhasAfetadas == 0) {
                            throw new SQLException("O plano de rigging (ID " + codPlanoFinal + ") não foi encontrado no banco para ser atualizado.");
                        }
                    }

                    // se o rigger anterior era terceiro e nenhum outro plano usa, deleta o rigger terceiro
                    if (riggerAntigoParaDeletar != null) {
                        String sqlDelRigger = "DELETE FROM Rigger WHERE cod_rigger = ? AND eh_terceiro = true AND NOT EXISTS (SELECT 1 FROM Plano_Rigging WHERE cod_rigger = ?)";
                        try (PreparedStatement stmtDelRigger = conn.prepareStatement(sqlDelRigger)) {
                            stmtDelRigger.setInt(1, riggerAntigoParaDeletar);
                            stmtDelRigger.setInt(2, riggerAntigoParaDeletar);
                            stmtDelRigger.executeUpdate();
                        }
                    }

                    // limpa equipamentos antigos antes de reinserir os atuais
                    try (PreparedStatement stmtDelEquip = conn.prepareStatement("DELETE FROM Plano_Equipamento WHERE cod_plano = ?")) {
                        stmtDelEquip.setInt(1, codPlanoFinal);
                        stmtDelEquip.executeUpdate();
                    }
                }

                // insere as informações dos equipamentos presentes no plano
                if (sessao.getEquipamentosPlano() != null && !sessao.getEquipamentosPlano().isEmpty()) {
                    try (PreparedStatement stmt = conn.prepareStatement(sqlEquip)) {
                        for (PlanoEquipamentoEntity eq : sessao.getEquipamentosPlano()) {
                            stmt.setObject(1, eq.getQtd(), java.sql.Types.INTEGER);
                            stmt.setObject(2, eq.getPesoAtribuido(), java.sql.Types.DOUBLE);
                            stmt.setBoolean(3, eq.getCompoeLevantTotal());
                            stmt.setBoolean(4, eq.getCompoeIcamento());
                            stmt.setBoolean(5, eq.getCompoeMassaEslinga());
                            stmt.setInt(6, codPlanoFinal);
                            stmt.setObject(7, eq.getCodEquip(), java.sql.Types.INTEGER);
                            stmt.addBatch();
                        }
                        stmt.executeBatch();
                    }
                }

                List<File> arquivosAntigosParaDeletarDoDisco = new ArrayList<>();

                // Mapeamento das imagens temporárias por categoria
                Map<String, Image> imagensParaSalvar = new LinkedHashMap<>();
                imagensParaSalvar.put("TABELA DE CARGA", sessao.getImagemTabelaTemp());
                imagensParaSalvar.put("AEREA", sessao.getImagemAereaTemp());
                imagensParaSalvar.put("FRONTAL", sessao.getImagemFrontalTemp());
                imagensParaSalvar.put("LATERAL", sessao.getImagemLateralTemp());
                imagensParaSalvar.put("3D", sessao.getImagem3DTemp());

                for (Map.Entry<String, Image> entrada : imagensParaSalvar.entrySet()) {
                    String categoria = entrada.getKey();
                    Image imagem = entrada.getValue();

                    if (imagem != null) {
                        // Se estiver em edição, busca se já existia imagem anterior desta categoria para deletar do banco e do disco
                        if (emEdicao) {
                            String sqlBuscaAntiga = "SELECT nome_imag FROM Imagem_Plano WHERE cod_plano = ? AND categoria = ?";
                            try (PreparedStatement stmtBusca = conn.prepareStatement(sqlBuscaAntiga)) {
                                stmtBusca.setInt(1, codPlanoFinal);
                                stmtBusca.setString(2, categoria);
                                try (ResultSet rs = stmtBusca.executeQuery()) {
                                    while (rs.next()) {
                                        String nomeAntigo = rs.getString("nome_imag");
                                        if (nomeAntigo != null && !nomeAntigo.isBlank()) {
                                            File arquivoFisico = GerenciadorArquivosUtils.CAMINHO_PLANOS.resolve(nomeAntigo).toFile();
                                            arquivosAntigosParaDeletarDoDisco.add(arquivoFisico);
                                        }
                                    }
                                }
                            }

                            String sqlDelAntiga = "DELETE FROM Imagem_Plano WHERE cod_plano = ? AND categoria = ?";
                            try (PreparedStatement stmtDel = conn.prepareStatement(sqlDelAntiga)) {
                                stmtDel.setInt(1, codPlanoFinal);
                                stmtDel.setString(2, categoria);
                                stmtDel.executeUpdate();
                            }
                        }

                        // Salva a nova imagem no disco com nome aleatório
                        String nomeGerado = GerenciadorArquivosUtils.salvarImagemComNomeAleatorio(imagem, GerenciadorArquivosUtils.CAMINHO_PLANOS);
                        File arquivoNovo = GerenciadorArquivosUtils.CAMINHO_PLANOS.resolve(nomeGerado).toFile();
                        arquivosNovosCriadosNoDisco.add(arquivoNovo);

                        // Insere a nova imagem no banco vinculada ao codPlanoFinal
                        try (PreparedStatement stmtIns = conn.prepareStatement(sqlImg)) {
                            stmtIns.setString(1, categoria);
                            stmtIns.setString(2, nomeGerado);
                            stmtIns.setInt(3, codPlanoFinal);
                            stmtIns.executeUpdate();
                        }
                    }
                }

                // se não houve nenhum erro, o commit é feito
                conn.commit();
                sessao.setEmEdicao(true);

                // apaga os arquivos antigos do disco após sucesso do commit
                for (File arquivoAntigo : arquivosAntigosParaDeletarDoDisco) {
                    if (arquivoAntigo.exists()) {
                        arquivoAntigo.delete();
                    }
                }

                return true;

            } catch (Exception e) {
                if (e instanceof SQLException sqlE && sqlE.getSQLState() != null) {
                    // erros do banco passam pelo SQLstate, que traduz restrições de integridade e triggers
                    SQLstate.setException(sqlE);
                } else {
                    ExceptionHandler.setException(e);
                }
                // se qualquer erro ocorrer (SQL ou gravação no disco), desfaz tudo
                conn.rollback();

                // se era uma inserção, desfaz os IDs atribuídos em memória para não poluir a sessão
                if (sessao.getPlano() != null && !sessao.getEmEdicao()) {
                    sessao.getPlano().setCodPlano(null);
                    sessao.getPlano().setCodConfig(null);
                    if (sessao.getRiggerTerceiro() != null && sessao.getRiggerTerceiro().getEhTerceiro()) {
                        sessao.getPlano().setCodRigger(null);
                    }
                }
                if (sessao.getConfiguracao() != null && !sessao.getEmEdicao()) {
                    sessao.getConfiguracao().setCodConfig(null);
                }

                // limpa do disco quaisquer arquivos novos criados nesta tentativa falha
                for (File arquivoNovo : arquivosNovosCriadosNoDisco) {
                    if (arquivoNovo.exists()) {
                        arquivoNovo.delete();
                    }
                }

                throw e; // repassa a exceção para que o controller saiba o motivo do erro
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<PlanoCardDTO> listarPorFiltro(List<String> modelosGuindaste, LocalDate dataMin, LocalDate dataMax,
            String empresaExecutora, String empresaSolicitante, String status) {
        StringBuilder sql = new StringBuilder("""
            SELECT * FROM (
                SELECT DISTINCT ON (UPPER(p.sigla_plano))
                    p.cod_plano,
                    p.cod_config,
                    COALESCE(p.desc_carga, p.desc_objeto) AS descricao_plano,
                    e_exec.razao_social AS nome_empresa_exec,
                    g.modelo AS nome_guindaste,
                    COALESCE(calcular_limiar_seguranca(p.cod_plano), 0.0) AS limiar_seguranca,
                    CAST(p.status_plano AS text) AS status_plano,
                    p.sigla_plano,
                    p.data_abertura,
                    p.revisao_int,
                    p.revisao_ext,
                    p.cod_plano_origem,
                    p.motivo_revisao,
                    (SELECT COUNT(*) FROM Plano_Rigging pr WHERE UPPER(pr.sigla_plano) = UPPER(p.sigla_plano)) AS total_revisoes
                FROM Plano_Rigging p
                LEFT JOIN Executor e_exec ON p.cod_exec = e_exec.cod_exec
                LEFT JOIN Solicitante e_solic ON p.cod_solicit = e_solic.cod_solicit
                LEFT JOIN Guindaste g ON p.cod_guind = g.cod_guind
                WHERE 1=1
        """);

        List<Object> parametros = new ArrayList<>();

        if (modelosGuindaste != null && !modelosGuindaste.isEmpty()) {
            sql.append(" AND g.modelo IN (");
            for (int i = 0; i < modelosGuindaste.size(); i++) {
                if (i > 0) sql.append(", ");
                sql.append("?");
                parametros.add(modelosGuindaste.get(i));
            }
            sql.append(")");
        }

        if (dataMin != null) {
            sql.append(" AND p.data_abertura >= ?");
            parametros.add(dataMin.atStartOfDay());
        }

        if (dataMax != null) {
            sql.append(" AND p.data_abertura <= ?");
            parametros.add(dataMax.atTime(23, 59, 59, 999999000));
        }

        if (empresaExecutora != null && !empresaExecutora.isBlank() && !empresaExecutora.equalsIgnoreCase("TODAS")) {
            sql.append(" AND e_exec.razao_social = ?");
            parametros.add(empresaExecutora);
        }

        if (empresaSolicitante != null && !empresaSolicitante.isBlank() && !empresaSolicitante.equalsIgnoreCase("TODAS")) {
            sql.append(" AND e_solic.nome = ?");
            parametros.add(empresaSolicitante);
        }

        if (status != null && !status.isBlank() && !status.equalsIgnoreCase("TODOS")) {
            sql.append(" AND p.status_plano = CAST(? AS tipos_status)");
            parametros.add(status);
        }

        sql.append("""
                ORDER BY UPPER(p.sigla_plano), p.revisao_ext DESC, p.revisao_int DESC, p.cod_plano DESC
            ) planos_agrupados
            ORDER BY data_abertura DESC, cod_plano DESC
        """);

        List<PlanoCardDTO> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                stmt.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer codPlano = (Integer) rs.getObject("cod_plano");
                    Integer codConfig = (Integer) rs.getObject("cod_config");
                    String descricaoPlano = rs.getString("descricao_plano");
                    String nomeEmpresaExec = rs.getString("nome_empresa_exec");
                    String nomeGuindaste = rs.getString("nome_guindaste");
                    Double limiarSeguranca = rs.getObject("limiar_seguranca") != null ? rs.getDouble("limiar_seguranca") : 0.0;
                    String statusPlano = rs.getString("status_plano");
                    String siglaPlano = rs.getString("sigla_plano");
                    LocalDateTime dataAbertura = rs.getObject("data_abertura", LocalDateTime.class);

                    PlanoCardDTO card = new PlanoCardDTO(
                        codPlano, codConfig, descricaoPlano, nomeEmpresaExec,
                        nomeGuindaste, limiarSeguranca, statusPlano, siglaPlano, dataAbertura
                    );
                    card.setRevisaoInt(rs.getInt("revisao_int"));
                    card.setRevisaoExt(rs.getInt("revisao_ext"));
                    card.setCodPlanoOrigem((Integer) rs.getObject("cod_plano_origem"));
                    card.setMotivoRevisao(rs.getString("motivo_revisao"));
                    card.setTotalRevisoes(rs.getInt("total_revisoes"));
                    lista.add(card);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar planos por filtro: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    public List<PlanoCardDTO> listarRecentes(int limite) {
        String sql = """
            SELECT * FROM (
                SELECT DISTINCT ON (UPPER(p.sigla_plano))
                    p.cod_plano,
                    p.cod_config,
                    COALESCE(p.desc_carga, p.desc_objeto) AS descricao_plano,
                    p.data_abertura
                FROM Plano_Rigging p
                ORDER BY UPPER(p.sigla_plano), p.revisao_ext DESC, p.revisao_int DESC, p.cod_plano DESC
            ) recentes_agrupados
            ORDER BY data_abertura DESC NULLS LAST, cod_plano DESC
            LIMIT ?
        """;

        List<PlanoCardDTO> lista = new ArrayList<>();
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, Math.max(limite, 1));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer codPlano = (Integer) rs.getObject("cod_plano");
                    Integer codConfig = (Integer) rs.getObject("cod_config");
                    String descricaoPlano = rs.getString("descricao_plano");
                    LocalDateTime dataAbertura = rs.getObject("data_abertura", LocalDateTime.class);

                    PlanoCardDTO card = new PlanoCardDTO(codPlano, codConfig, descricaoPlano, dataAbertura);
                    lista.add(card);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao listar planos recentes: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    public SessaoPlanoDTO carregarSessaoPlanoPorId(Integer codPlano) {
        PlanoRiggingEntity plano = buscarPorId(codPlano);
        if (plano == null) {
            return null;
        }

        SessaoPlanoDTO sessao = new SessaoPlanoDTO();
        sessao.setPlano(plano);

        if (plano.getCodConfig() != null) {
            ConfiguracaoPlanoDAO configDao = new ConfiguracaoPlanoDAO();
            ConfiguracaoPlanoEntity config = configDao.buscarPorId(plano.getCodConfig());
            if (config != null) {
                sessao.setConfiguracao(config);
            }
        }

        if (plano.getCodRigger() != null) {
            RiggerDAO riggerDao = new RiggerDAO();
            RiggerEntity rigger = riggerDao.buscarPorId(plano.getCodRigger());
            if (rigger != null && rigger.getEhTerceiro()){
                sessao.setRiggerTerceiro(rigger);
            }
        }

        // Carrega equipamentos do plano
        List<PlanoEquipamentoEntity> equipamentos = new ArrayList<>();
        String sqlEquip = "SELECT * FROM Plano_Equipamento WHERE cod_plano = ?";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sqlEquip)) {
            stmt.setInt(1, codPlano);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PlanoEquipamentoEntity eq = new PlanoEquipamentoEntity(
                        (Integer) rs.getObject("cod_planoeq"),
                        rs.getInt("qtd"),
                        getDoubleOrNull(rs, "peso_atribuido"),
                        rs.getBoolean("compoe_levant_total"),
                        rs.getBoolean("compoe_icamento"),
                        rs.getBoolean("compoe_massa_eslinga"),
                        (Integer) rs.getObject("cod_plano"),
                        (Integer) rs.getObject("cod_equip")
                    );
                    equipamentos.add(eq);
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao carregar equipamentos do plano: " + e.getMessage());
        }
        sessao.setEquipamentosPlano(equipamentos);

        // Carrega imagens do plano
        String sqlImg = "SELECT categoria, nome_imag FROM Imagem_Plano WHERE cod_plano = ?";
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sqlImg)) {
            stmt.setInt(1, codPlano);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String categoria = rs.getString("categoria");
                    String nomeImag = rs.getString("nome_imag");
                    if (nomeImag != null && !nomeImag.isBlank()) {
                        File arquivo = GerenciadorArquivosUtils.CAMINHO_PLANOS.resolve(nomeImag).toFile();
                        if (arquivo.exists()) {
                            Image img = new Image(arquivo.toURI().toString());
                            if ("TABELA DE CARGA".equalsIgnoreCase(categoria)) {
                                sessao.setImagemTabelaTemp(img);
                            } else if ("AEREA".equalsIgnoreCase(categoria)) {
                                sessao.setImagemAereaTemp(img);
                            } else if ("FRONTAL".equalsIgnoreCase(categoria)) {
                                sessao.setImagemFrontalTemp(img);
                            } else if ("LATERAL".equalsIgnoreCase(categoria)) {
                                sessao.setImagemLateralTemp(img);
                            } else if ("3D".equalsIgnoreCase(categoria)) {
                                sessao.setImagem3DTemp(img);
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro ao carregar imagens do plano: " + e.getMessage());
        }

        sessao.setEmEdicao(true);
        return sessao;
    }

    public boolean deletarPlanoCompleto(Integer codPlano) {
        List<File> arquivosParaDeletar = new ArrayList<>();

        String sqlBuscaImagens = "SELECT nome_imag FROM Imagem_Plano WHERE cod_plano = ?";
        String sqlDelImagens = "DELETE FROM Imagem_Plano WHERE cod_plano = ?";
        String sqlDelEquipamentos = "DELETE FROM Plano_Equipamento WHERE cod_plano = ?";
        String sqlBuscaInfoPlano = "SELECT cod_config, cod_rigger FROM Plano_Rigging WHERE cod_plano = ?";
        String sqlDelPlano = "DELETE FROM Plano_Rigging WHERE cod_plano = ?";
        String sqlVerificaRigger = "SELECT r.eh_terceiro, (SELECT COUNT(*) FROM Plano_Rigging WHERE cod_rigger = ? AND cod_plano != ?) AS qtd_uso FROM Rigger r WHERE r.cod_rigger = ?";
        String sqlDelRigger = "DELETE FROM Rigger WHERE cod_rigger = ? AND eh_terceiro = true";
        String sqlVerificaConfig = "SELECT COUNT(*) AS qtd_uso FROM Plano_Rigging WHERE cod_config = ? AND cod_plano != ?";
        String sqlDelConfig = "DELETE FROM Configuracao_Plano WHERE cod_config = ?";

        try (Connection conn = CriacaoDeConexoes.obterConexao()) {
            conn.setAutoCommit(false);

            try {
                // 1. Identificar arquivos de imagens
                try (PreparedStatement stmt = conn.prepareStatement(sqlBuscaImagens)) {
                    stmt.setInt(1, codPlano);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            String nome = rs.getString("nome_imag");
                            if (nome != null && !nome.isBlank()) {
                                arquivosParaDeletar.add(GerenciadorArquivosUtils.CAMINHO_PLANOS.resolve(nome).toFile());
                            }
                        }
                    }
                }

                // 2. Buscar cod_config e cod_rigger antes de deletar o plano
                Integer codConfig = null;
                Integer codRigger = null;
                try (PreparedStatement stmt = conn.prepareStatement(sqlBuscaInfoPlano)) {
                    stmt.setInt(1, codPlano);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            codConfig = (Integer) rs.getObject("cod_config");
                            codRigger = (Integer) rs.getObject("cod_rigger");
                        }
                    }
                }

                // 3. Deletar imagens filhas
                try (PreparedStatement stmt = conn.prepareStatement(sqlDelImagens)) {
                    stmt.setInt(1, codPlano);
                    stmt.executeUpdate();
                }

                // 4. Deletar equipamentos associados
                try (PreparedStatement stmt = conn.prepareStatement(sqlDelEquipamentos)) {
                    stmt.setInt(1, codPlano);
                    stmt.executeUpdate();
                }

                // 5. Deletar o plano
                try (PreparedStatement stmt = conn.prepareStatement(sqlDelPlano)) {
                    stmt.setInt(1, codPlano);
                    stmt.executeUpdate();
                }

                // 6. Se havia rigger terceiro usado apenas por este plano, deletar
                if (codRigger != null) {
                    boolean ehTerceiro = false;
                    int qtdUso = 1;
                    try (PreparedStatement stmt = conn.prepareStatement(sqlVerificaRigger)) {
                        stmt.setInt(1, codRigger);
                        stmt.setInt(2, codPlano);
                        stmt.setInt(3, codRigger);
                        try (ResultSet rs = stmt.executeQuery()) {
                            if (rs.next()) {
                                ehTerceiro = rs.getBoolean("eh_terceiro");
                                qtdUso = rs.getInt("qtd_uso");
                            }
                        }
                    }
                    if (ehTerceiro && qtdUso == 0) {
                        try (PreparedStatement stmt = conn.prepareStatement(sqlDelRigger)) {
                            stmt.setInt(1, codRigger);
                            stmt.executeUpdate();
                        }
                    }
                }

                // 7. Se a configuração não é usada por nenhum outro plano, deletar
                if (codConfig != null) {
                    int qtdUso = 1;
                    try (PreparedStatement stmt = conn.prepareStatement(sqlVerificaConfig)) {
                        stmt.setInt(1, codConfig);
                        stmt.setInt(2, codPlano);
                        try (ResultSet rs = stmt.executeQuery()) {
                            if (rs.next()) {
                                qtdUso = rs.getInt("qtd_uso");
                            }
                        }
                    }
                    if (qtdUso == 0) {
                        try (PreparedStatement stmt = conn.prepareStatement(sqlDelConfig)) {
                            stmt.setInt(1, codConfig);
                            stmt.executeUpdate();
                        }
                    }
                }

                conn.commit();

                // 8. Apagar arquivos do disco após o commit
                for (File f : arquivosParaDeletar) {
                    if (f.exists()) {
                        f.delete();
                    }
                }
                return true;

            } catch (Exception e) {
                if (e instanceof SQLException sqlE && sqlE.getSQLState() != null) {
                    // erros do banco passam pelo SQLstate, que traduz restrições de integridade e triggers
                    SQLstate.setException(sqlE);
                } else {
                    ExceptionHandler.setException(e);
                }
                conn.rollback();
                System.err.println("Erro ao deletar plano completo: " + e.getMessage());
                e.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            SQLstate.setException(e);
            System.err.println("Erro de conexão ao deletar plano: " + e.getMessage());
            return false;
        }
    }

    public synchronized String sugerirProximaSiglaPlano() {
        int anoAtual = LocalDate.now().getYear();
        String prefixoAno = "PRG." + anoAtual + ".";
        String sql = "SELECT sigla_plano FROM Plano_Rigging WHERE UPPER(sigla_plano) LIKE ?";
        int maiorSequencia = 0;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, prefixoAno + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String sigla = rs.getString("sigla_plano");
                    if (sigla != null && sigla.length() > prefixoAno.length()) {
                        String sufixo = sigla.substring(prefixoAno.length()).trim();
                        try {
                            int num = Integer.parseInt(sufixo);
                            if (num > maiorSequencia) {
                                maiorSequencia = num;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao sugerir sigla do plano: " + e.getMessage());
        }

        int proximaSequencia = Math.min(maiorSequencia + 1, 999);
        return String.format("PRG.%d.%03d", anoAtual, proximaSequencia);
    }

    private void preencherCamposRevisao(PlanoRiggingEntity plano, ResultSet rs) {
        if (plano == null || rs == null) return;
        try {
            plano.setCodPlanoOrigem((Integer) rs.getObject("cod_plano_origem"));
            plano.setMotivoRevisao(rs.getString("motivo_revisao"));
        } catch (SQLException ignored) {
        }
    }

    /**
     * Calcula o próximo par [revisaoInt, revisaoExt] livre no banco para uma mesma sigla de plano.
     */
    public int[] calcularProximaRevisao(String siglaPlano, int revIntBase, int revExtBase, boolean incrementarExterna) {
        int maxIntNaMesmaExt = revIntBase;
        int maxExtGlobal = revExtBase;

        if (siglaPlano != null && !siglaPlano.isBlank()) {
            String sql = "SELECT revisao_int, revisao_ext FROM Plano_Rigging WHERE UPPER(sigla_plano) = UPPER(?)";
            try (Connection conn = CriacaoDeConexoes.obterConexao();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, siglaPlano.trim());
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        int ri = rs.getInt("revisao_int");
                        int re = rs.getInt("revisao_ext");
                        if (re > maxExtGlobal) {
                            maxExtGlobal = re;
                        }
                        if (re == revExtBase && ri > maxIntNaMesmaExt) {
                            maxIntNaMesmaExt = ri;
                        }
                    }
                }
            } catch (SQLException e) {
                System.err.println("Erro ao calcular próxima revisão: " + e.getMessage());
            }
        }

        if (incrementarExterna) {
            return new int[] { 0, Math.min(maxExtGlobal + 1, 999) };
        }
        return new int[] { Math.min(maxIntNaMesmaExt + 1, 999), revExtBase };
    }

    /**
     * Lista todas as revisões cadastradas para uma mesma sigla de plano, da mais recente para a mais antiga.
     */
    public List<PlanoCardDTO> listarHistoricoRevisoes(String siglaPlano) {
        List<PlanoCardDTO> lista = new ArrayList<>();
        if (siglaPlano == null || siglaPlano.isBlank()) {
            return lista;
        }

        String sql = """
            SELECT
                p.cod_plano,
                p.cod_config,
                COALESCE(p.desc_carga, p.desc_objeto) AS descricao_plano,
                e_exec.razao_social AS nome_empresa_exec,
                g.modelo AS nome_guindaste,
                COALESCE(calcular_limiar_seguranca(p.cod_plano), 0.0) AS limiar_seguranca,
                CAST(p.status_plano AS text) AS status_plano,
                p.sigla_plano,
                p.data_abertura,
                p.revisao_int,
                p.revisao_ext,
                p.cod_plano_origem,
                p.motivo_revisao
            FROM Plano_Rigging p
            LEFT JOIN Executor e_exec ON p.cod_exec = e_exec.cod_exec
            LEFT JOIN Guindaste g ON p.cod_guind = g.cod_guind
            WHERE UPPER(p.sigla_plano) = UPPER(?)
            ORDER BY p.revisao_ext DESC, p.revisao_int DESC, p.cod_plano DESC
        """;

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, siglaPlano.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    PlanoCardDTO card = new PlanoCardDTO(
                        (Integer) rs.getObject("cod_plano"),
                        (Integer) rs.getObject("cod_config"),
                        rs.getString("descricao_plano"),
                        rs.getString("nome_empresa_exec"),
                        rs.getString("nome_guindaste"),
                        rs.getObject("limiar_seguranca") != null ? rs.getDouble("limiar_seguranca") : 0.0,
                        rs.getString("status_plano"),
                        rs.getString("sigla_plano"),
                        rs.getObject("data_abertura", LocalDateTime.class)
                    );
                    card.setRevisaoInt(rs.getInt("revisao_int"));
                    card.setRevisaoExt(rs.getInt("revisao_ext"));
                    card.setCodPlanoOrigem((Integer) rs.getObject("cod_plano_origem"));
                    card.setMotivoRevisao(rs.getString("motivo_revisao"));
                    lista.add(card);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar histórico de revisões: " + e.getMessage());
        }
        return lista;
    }
}