package com.cranesystem.crane.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.dao.ConfiguracaoPlanoDAO;
import com.cranesystem.crane.dao.EngenheiroDAO;
import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dao.FabricanteDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.ImagemPlanoDAO;
import com.cranesystem.crane.dao.PlanoRiggingDAO;
import com.cranesystem.crane.dao.RiggerDAO;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dao.TabelaCargaDAO;
import com.cranesystem.crane.dao.TipoSoloDAO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.entity.FabricanteEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.ImagemPlanoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.entity.TabelaCargaEntity;
import com.cranesystem.crane.entity.TipoSoloEntity;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

/**
 * Exporta e importa pacotes avulsos de Guindaste (.crane-rig) ou Plano de Rigging (.crane-plan)
 * preservando integralmente os dados já existentes no banco de destino.
 */
public final class PacoteAvulsoService {

    public static final String TIPO_GUINDASTE = "GUINDASTE";
    public static final String TIPO_PLANO = "PLANO";

    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .setPrettyPrinting()
        .create();

    private PacoteAvulsoService() {}

    public record ResultadoImportacao(String tipo, String identificador, String resumo) {}

    public static class EquipamentoExportado {
        public String tipoDescricao;
        public String descricao;
        public double peso;
    }

    public static class ItemPlanoEquipamentoExportado {
        public EquipamentoExportado equipamento;
        public int qtd;
        public Double pesoAtribuido;
        public boolean compoeLevantTotal;
        public boolean compoeIcamento;
        public boolean compoeMassaEslinga;
    }

    public static class PacoteGuindaste {
        public String tipoPacote = TIPO_GUINDASTE;
        public String versao = "1.0";
        public String fabricanteNome;
        public GuindasteEntity guindaste;
        public List<TabelaCargaEntity> tabelasCarga = new ArrayList<>();
        public List<EquipamentoExportado> equipamentosVinculados = new ArrayList<>();
    }

    public static class PacotePlano {
        public String tipoPacote = TIPO_PLANO;
        public String versao = "1.0";
        public PlanoRiggingEntity plano;
        public ConfiguracaoPlanoEntity configuracao;
        public String solicitanteNome;
        public ExecutorEntity executor;
        public String executorCidadeNome;
        public String executorEstadoSigla;
        public String executorEstadoNome;
        public PacoteGuindaste pacoteGuindaste;
        public RiggerEntity rigger;
        public EngenheiroEntity engenheiro;
        public TipoSoloEntity tipoSolo;
        public List<ItemPlanoEquipamentoExportado> itensEquipamento = new ArrayList<>();
        public List<ImagemPlanoEntity> imagensPlano = new ArrayList<>();
    }

    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext ctx) {
            return src == null ? null : new JsonPrimitive(src.format(FMT));
        }
        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
            return (json == null || json.getAsString().isBlank()) ? null : LocalDateTime.parse(json.getAsString(), FMT);
        }
    }

    // ===================== EXPORTAÇÃO DE GUINDASTE =====================

    public static void exportarGuindaste(int codGuind, File destino) throws Exception {
        PacoteGuindaste pacote = montarPacoteGuindaste(codGuind);
        if (pacote == null || pacote.guindaste == null) {
            throw new IllegalArgumentException("Guindaste não encontrado para exportação.");
        }
        if (destino.getParentFile() != null) destino.getParentFile().mkdirs();

        try (FileOutputStream fos = new FileOutputStream(destino);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {

            zos.putNextEntry(new ZipEntry("manifesto.json"));
            Writer writer = new OutputStreamWriter(zos, StandardCharsets.UTF_8);
            GSON.toJson(pacote, writer);
            writer.flush();
            zos.closeEntry();

            adicionarImagensGuindasteNoZip(pacote, zos);
        }
    }

    private static PacoteGuindaste montarPacoteGuindaste(int codGuind) throws SQLException {
        GuindasteDAO guindDao = new GuindasteDAO();
        GuindasteEntity g = guindDao.buscarPorId(codGuind);
        if (g == null) return null;

        PacoteGuindaste pacote = new PacoteGuindaste();
        pacote.guindaste = g;

        if (g.getCodFabric() != null) {
            FabricanteEntity fab = new FabricanteDAO().buscarPorId(g.getCodFabric());
            pacote.fabricanteNome = fab != null ? fab.getNome() : "Fabricante";
        }
        pacote.tabelasCarga = new TabelaCargaDAO().buscarTabelasPorGuindasteId(codGuind);

        String sqlEq = """
            SELECT te.descricao AS tipo_desc, e.descricao, e.peso
            FROM Guindaste_Equipamento ge
            JOIN Equipamento e ON ge.cod_equip = e.cod_equip
            JOIN Tipo_Equipamento te ON e.cod_tipoeq = te.cod_tipoeq
            WHERE ge.cod_guind = ?
        """;
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sqlEq)) {
            stmt.setInt(1, codGuind);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    EquipamentoExportado ee = new EquipamentoExportado();
                    ee.tipoDescricao = rs.getString("tipo_desc");
                    ee.descricao = rs.getString("descricao");
                    ee.peso = rs.getDouble("peso");
                    pacote.equipamentosVinculados.add(ee);
                }
            }
        }
        return pacote;
    }

    private static void adicionarImagensGuindasteNoZip(PacoteGuindaste pacote, ZipOutputStream zos) throws IOException {
        if (pacote.guindaste != null && naoVazio(pacote.guindaste.getNomeImag())) {
            adicionarArquivoNoZip(
                GerenciadorArquivosUtils.CAMINHO_GUINDASTES.resolve(pacote.guindaste.getNomeImag()),
                "imagens/guindastes/" + pacote.guindaste.getNomeImag(),
                zos
            );
        }
        if (pacote.tabelasCarga != null) {
            for (TabelaCargaEntity tc : pacote.tabelasCarga) {
                if (naoVazio(tc.getNomeImag())) {
                    adicionarArquivoNoZip(
                        GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA.resolve(tc.getNomeImag()),
                        "imagens/tabelas_de_carga/" + tc.getNomeImag(),
                        zos
                    );
                }
            }
        }
    }

    // ===================== EXPORTAÇÃO DE PLANO =====================

    public static void exportarPlano(int codPlano, File destino) throws Exception {
        PlanoRiggingDAO planoDao = new PlanoRiggingDAO();
        PlanoRiggingEntity plano = planoDao.buscarPorId(codPlano);
        if (plano == null) {
            throw new IllegalArgumentException("Plano de Rigging não encontrado para exportação.");
        }

        PacotePlano pacote = new PacotePlano();
        pacote.plano = plano;
        if (plano.getCodConfig() != null) {
            pacote.configuracao = new ConfiguracaoPlanoDAO().buscarPorId(plano.getCodConfig());
        }
        if (plano.getCodSolicit() != null) {
            SolicitanteEntity sol = new SolicitanteDAO().buscarPorId(plano.getCodSolicit());
            pacote.solicitanteNome = sol != null ? sol.getNome() : "Solicitante";
        }
        if (plano.getCodExec() != null) {
            pacote.executor = new ExecutorDAO().buscarPorId(plano.getCodExec());
            if (pacote.executor != null && pacote.executor.getCodCidade() != null) {
                String sqlCid = """
                    SELECT c.nome AS cid_nome, es.sigla, es.nome AS est_nome
                    FROM Cidade c JOIN Estado es ON c.sigla = es.sigla
                    WHERE c.cod_cidade = ?
                """;
                try (Connection conn = CriacaoDeConexoes.obterConexao();
                     PreparedStatement stmt = conn.prepareStatement(sqlCid)) {
                    stmt.setInt(1, pacote.executor.getCodCidade());
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            pacote.executorCidadeNome = rs.getString("cid_nome");
                            pacote.executorEstadoSigla = rs.getString("sigla");
                            pacote.executorEstadoNome = rs.getString("est_nome");
                        }
                    }
                }
            }
        }
        if (plano.getCodGuind() != null) {
            pacote.pacoteGuindaste = montarPacoteGuindaste(plano.getCodGuind());
        }
        if (plano.getCodRigger() != null) {
            pacote.rigger = new RiggerDAO().buscarPorId(plano.getCodRigger());
        }
        if (plano.getCodEng() != null) {
            pacote.engenheiro = new EngenheiroDAO().buscarPorId(plano.getCodEng());
        }
        if (plano.getCodTipoSolo() != null) {
            pacote.tipoSolo = new TipoSoloDAO().buscarPorId(plano.getCodTipoSolo());
        }
        pacote.imagensPlano = new ImagemPlanoDAO().listarPorPlano(codPlano);

        String sqlItens = """
            SELECT pe.qtd, pe.peso_atribuido, pe.compoe_levant_total, pe.compoe_icamento, pe.compoe_massa_eslinga,
                   te.descricao AS tipo_desc, e.descricao AS eq_desc, e.peso AS eq_peso
            FROM Plano_Equipamento pe
            JOIN Equipamento e ON pe.cod_equip = e.cod_equip
            JOIN Tipo_Equipamento te ON e.cod_tipoeq = te.cod_tipoeq
            WHERE pe.cod_plano = ?
        """;
        try (Connection conn = CriacaoDeConexoes.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sqlItens)) {
            stmt.setInt(1, codPlano);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ItemPlanoEquipamentoExportado item = new ItemPlanoEquipamentoExportado();
                    EquipamentoExportado ee = new EquipamentoExportado();
                    ee.tipoDescricao = rs.getString("tipo_desc");
                    ee.descricao = rs.getString("eq_desc");
                    ee.peso = rs.getDouble("eq_peso");
                    item.equipamento = ee;
                    item.qtd = rs.getInt("qtd");
                    item.pesoAtribuido = rs.getObject("peso_atribuido") != null ? rs.getDouble("peso_atribuido") : null;
                    item.compoeLevantTotal = rs.getBoolean("compoe_levant_total");
                    item.compoeIcamento = rs.getBoolean("compoe_icamento");
                    item.compoeMassaEslinga = rs.getBoolean("compoe_massa_eslinga");
                    pacote.itensEquipamento.add(item);
                }
            }
        }

        if (destino.getParentFile() != null) destino.getParentFile().mkdirs();

        try (FileOutputStream fos = new FileOutputStream(destino);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {

            zos.putNextEntry(new ZipEntry("manifesto.json"));
            Writer writer = new OutputStreamWriter(zos, StandardCharsets.UTF_8);
            GSON.toJson(pacote, writer);
            writer.flush();
            zos.closeEntry();

            if (pacote.pacoteGuindaste != null) {
                adicionarImagensGuindasteNoZip(pacote.pacoteGuindaste, zos);
            }
            if (pacote.executor != null && naoVazio(pacote.executor.getNomeImag())) {
                adicionarArquivoNoZip(
                    GerenciadorArquivosUtils.CAMINHO_EMPRESAS.resolve(pacote.executor.getNomeImag()),
                    "imagens/empresas/" + pacote.executor.getNomeImag(),
                    zos
                );
            }
            if (pacote.rigger != null && naoVazio(pacote.rigger.getNomeImag())) {
                adicionarArquivoNoZip(
                    GerenciadorArquivosUtils.CAMINHO_ASSINATURAS.resolve(pacote.rigger.getNomeImag()),
                    "imagens/assinaturas/" + pacote.rigger.getNomeImag(),
                    zos
                );
            }
            if (pacote.engenheiro != null && naoVazio(pacote.engenheiro.getNomeImag())) {
                adicionarArquivoNoZip(
                    GerenciadorArquivosUtils.CAMINHO_ASSINATURAS.resolve(pacote.engenheiro.getNomeImag()),
                    "imagens/assinaturas/" + pacote.engenheiro.getNomeImag(),
                    zos
                );
            }
            if (pacote.imagensPlano != null) {
                for (ImagemPlanoEntity img : pacote.imagensPlano) {
                    if (naoVazio(img.getNomeImag())) {
                        adicionarArquivoNoZip(
                            GerenciadorArquivosUtils.CAMINHO_PLANOS.resolve(img.getNomeImag()),
                            "imagens/planos/" + img.getNomeImag(),
                            zos
                        );
                    }
                }
            }
        }
    }

    // ===================== IMPORTAÇÃO SEGURA (GUINDASTE OU PLANO) =====================

    public static ResultadoImportacao importarPacote(File arquivoZip) throws Exception {
        if (arquivoZip == null || !arquivoZip.isFile()) {
            throw new IllegalArgumentException("Arquivo de pacote não encontrado.");
        }

        Path tempDir = Files.createTempDirectory("crane_pkg_import_");
        List<Path> imagensCriadasNoDestino = new ArrayList<>();

        try {
            extrairZipSeguro(arquivoZip, tempDir);
            Path manifesto = tempDir.resolve("manifesto.json");
            if (!Files.isRegularFile(manifesto)) {
                throw new IllegalArgumentException("O arquivo selecionado não é um pacote válido (manifesto.json ausente).");
            }

            String jsonBruto = Files.readString(manifesto, StandardCharsets.UTF_8);
            Map<?, ?> cabecalho = GSON.fromJson(jsonBruto, Map.class);
            String tipo = cabecalho != null && cabecalho.get("tipoPacote") != null
                ? cabecalho.get("tipoPacote").toString()
                : "";

            try (Connection conn = CriacaoDeConexoes.obterConexao()) {
                conn.setAutoCommit(false);
                try {
                    ResultadoImportacao res;
                    if (TIPO_GUINDASTE.equalsIgnoreCase(tipo)) {
                        try (Reader r = new InputStreamReader(Files.newInputStream(manifesto), StandardCharsets.UTF_8)) {
                            PacoteGuindaste pg = GSON.fromJson(r, PacoteGuindaste.class);
                            int codGuind = importarGuindasteEmTransacao(conn, pg, tempDir, imagensCriadasNoDestino);
                            res = new ResultadoImportacao(
                                TIPO_GUINDASTE,
                                pg.guindaste.getModelo(),
                                "Guindaste '" + pg.guindaste.getModelo() + "' importado/atualizado (ID " + codGuind + ") com "
                                    + (pg.tabelasCarga != null ? pg.tabelasCarga.size() : 0) + " tabela(s) de carga."
                            );
                        }
                    } else if (TIPO_PLANO.equalsIgnoreCase(tipo)) {
                        try (Reader r = new InputStreamReader(Files.newInputStream(manifesto), StandardCharsets.UTF_8)) {
                            PacotePlano pp = GSON.fromJson(r, PacotePlano.class);
                            res = importarPlanoEmTransacao(conn, pp, tempDir, imagensCriadasNoDestino);
                        }
                    } else {
                        throw new IllegalArgumentException("Tipo de pacote desconhecido: " + tipo);
                    }
                    conn.commit();
                    return res;
                } catch (Exception e) {
                    conn.rollback();
                    for (Path criada : imagensCriadasNoDestino) {
                        try { Files.deleteIfExists(criada); } catch (Exception ignored) {}
                    }
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            }
        } finally {
            apagarPastaRecursiva(tempDir);
        }
    }

    private static int importarGuindasteEmTransacao(
            Connection conn, PacoteGuindaste pg, Path tempDir, List<Path> imagensCriadas) throws Exception {
        if (pg == null || pg.guindaste == null) {
            throw new IllegalArgumentException("Dados do guindaste ausentes no pacote.");
        }
        GuindasteEntity g = pg.guindaste;
        int codFabric = resolverOuCriarFabricante(conn, pg.fabricanteNome != null ? pg.fabricanteNome : "Fabricante Importado");

        // Verifica se já existe guindaste idêntico no banco
        Integer codGuindExistente = buscarGuindasteIdentico(conn, g, codFabric);
        int codGuindFinal;

        if (codGuindExistente != null) {
            codGuindFinal = codGuindExistente;
        } else {
            String novoNomeImag = copiarImagemDoPacote(
                tempDir.resolve("imagens/guindastes").resolve(g.getNomeImag() != null ? g.getNomeImag() : ""),
                GerenciadorArquivosUtils.CAMINHO_GUINDASTES,
                g.getNomeImag(),
                imagensCriadas
            );
            String sqlIns = """
                INSERT INTO Guindaste (modelo, descricao, desc_adic, nome_imag, peso, capac_max, cp_total,
                    lanca_max, jib_max, altura_capac_max, raio_min, raio_max, sapata_long, sapata_later, ativo, cod_fabric)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, true, ?)
            """;
            try (PreparedStatement stmt = conn.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, g.getModelo());
                stmt.setString(2, g.getDescricao());
                stmt.setString(3, g.getDescAdic());
                stmt.setString(4, novoNomeImag);
                stmt.setDouble(5, g.getPeso());
                stmt.setDouble(6, g.getCapacMax());
                stmt.setObject(7, g.getCpTotal(), java.sql.Types.DOUBLE);
                stmt.setDouble(8, g.getLancaMax());
                stmt.setObject(9, g.getJibMax(), java.sql.Types.DOUBLE);
                stmt.setDouble(10, g.getAlturaCapacMax());
                stmt.setObject(11, g.getRaioMin(), java.sql.Types.DOUBLE);
                stmt.setObject(12, g.getRaioMax(), java.sql.Types.DOUBLE);
                stmt.setDouble(13, g.getSapataLong());
                stmt.setDouble(14, g.getSapataLater());
                stmt.setInt(15, codFabric);
                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("Falha ao obter ID do guindaste importado.");
                    codGuindFinal = rs.getInt(1);
                }
            }
        }

        // Vincula equipamentos
        if (pg.equipamentosVinculados != null) {
            String sqlVinc = "INSERT INTO Guindaste_Equipamento (cod_guind, cod_equip) VALUES (?, ?) ON CONFLICT DO NOTHING";
            for (EquipamentoExportado ee : pg.equipamentosVinculados) {
                int codEq = resolverOuCriarEquipamento(conn, ee);
                try (PreparedStatement stmt = conn.prepareStatement(sqlVinc)) {
                    stmt.setInt(1, codGuindFinal);
                    stmt.setInt(2, codEq);
                    stmt.executeUpdate();
                }
            }
        }

        // Importa tabelas de carga caso ainda não existam com a mesma descrição para este guindaste
        if (pg.tabelasCarga != null) {
            for (TabelaCargaEntity tc : pg.tabelasCarga) {
                if (codGuindExistente != null && existeTabelaComMesmaDescricao(conn, codGuindFinal, tc.getDescricao())) {
                    continue;
                }
                String imgTab = copiarImagemDoPacote(
                    tempDir.resolve("imagens/tabelas_de_carga").resolve(tc.getNomeImag() != null ? tc.getNomeImag() : ""),
                    GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                    tc.getNomeImag(),
                    imagensCriadas
                );
                String sqlTab = "INSERT INTO Tabela_Carga (descricao, nome_imag, cod_guind, dados_parametrizados) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlTab)) {
                    stmt.setString(1, tc.getDescricao());
                    stmt.setString(2, imgTab);
                    stmt.setInt(3, codGuindFinal);
                    stmt.setString(4, tc.getDadosParametrizados());
                    stmt.executeUpdate();
                }
            }
        }

        return codGuindFinal;
    }

    private static ResultadoImportacao importarPlanoEmTransacao(
            Connection conn, PacotePlano pp, Path tempDir, List<Path> imagensCriadas) throws Exception {
        if (pp == null || pp.plano == null || pp.configuracao == null) {
            throw new IllegalArgumentException("Dados do plano incompletos no pacote.");
        }

        PlanoRiggingEntity p = pp.plano;
        ConfiguracaoPlanoEntity c = pp.configuracao;

        int codSolic = resolverOuCriarSolicitante(conn, pp.solicitanteNome != null ? pp.solicitanteNome : "Solicitante Importado");
        int codExec = resolverOuCriarExecutor(conn, pp.executor, pp.executorCidadeNome, pp.executorEstadoSigla, pp.executorEstadoNome, tempDir, imagensCriadas);
        int codGuind = importarGuindasteEmTransacao(conn, pp.pacoteGuindaste, tempDir, imagensCriadas);
        int codRigger = resolverOuCriarRigger(conn, pp.rigger, tempDir, imagensCriadas);
        int codEng = resolverOuCriarEngenheiro(conn, pp.engenheiro, tempDir, imagensCriadas);
        int codSolo = resolverOuCriarTipoSolo(conn, pp.tipoSolo);

        // Insere Configuracao_Plano
        int codConfig;
        String sqlCfg = """
            INSERT INTO Configuracao_Plano (momento_max, comp_lanca, lanca_angulo_min, lanca_angulo_max,
                comp_jib, offset_jib, raio_op_max, tambor, vento_max, giro_quad_ini, giro_quad_fin,
                qtd_sapatas, abertura_sapatas, sapatas_med_longit, sapatas_med_lateral)
            VALUES (?, ?, ?, ?, ?, ?, ?, CAST(? AS tipos_tambor), ?, CAST(? AS tipos_giro), CAST(? AS tipos_giro), ?, CAST(? AS tipos_sapatas), ?, ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sqlCfg, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDouble(1, c.getMomentoMax());
            stmt.setDouble(2, c.getCompLanca());
            stmt.setDouble(3, c.getLancaAnguloMin());
            stmt.setDouble(4, c.getLancaAnguloMax());
            stmt.setObject(5, c.getCompJib(), java.sql.Types.DOUBLE);
            stmt.setObject(6, c.getOffsetJib(), java.sql.Types.INTEGER);
            stmt.setDouble(7, c.getRaioOpMax());
            stmt.setString(8, c.getTambor());
            stmt.setDouble(9, c.getVentoMax());
            stmt.setString(10, c.getGiroQuadIni());
            stmt.setString(11, c.getGiroQuadFin());
            stmt.setInt(12, c.getQtdSapatas());
            stmt.setString(13, c.getAberturaSapatas());
            stmt.setDouble(14, c.getSapatasMedLongit());
            stmt.setDouble(15, c.getSapatasMedLateral());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                codConfig = rs.getInt(1);
            }
        }

        // Garante sigla + revisão sem colisão no banco de destino
        int revInt = p.getRevisaoInt() != null ? p.getRevisaoInt() : 0;
        int revExt = p.getRevisaoExt() != null ? p.getRevisaoExt() : 0;
        if (existePlanoComSiglaERevisao(conn, p.getSiglaPlano(), revInt, revExt)) {
            String sqlMax = "SELECT COALESCE(MAX(revisao_int), 0) + 1 FROM Plano_Rigging WHERE UPPER(sigla_plano) = UPPER(?) AND revisao_ext = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlMax)) {
                stmt.setString(1, p.getSiglaPlano());
                stmt.setInt(2, revExt);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) revInt = Math.min(rs.getInt(1), 999);
                }
            }
        }

        // Insere Plano_Rigging inicialmente como Pendente (para só ativar trigger de conclusão depois de inserir Plano_Equipamento)
        String statusOriginal = p.getStatusPlano() != null ? p.getStatusPlano() : "Pendente";
        int codPlanoNovo;
        String sqlPlano = """
            INSERT INTO Plano_Rigging (data_abertura, data_modificacao, status_plano, revisao_int, revisao_ext,
                sigla_plano, sigla_form, desc_objeto, desc_marg_objeto, desc_carga, qtd_carga, peso_carga,
                comp_eslinga, cateto_adj_b, cateto_adj_c, raio_eslinga, qtd_pts_pega, local, resis_solo,
                cod_solicit, cod_exec, cod_guind, cod_rigger, cod_eng, cod_config, cod_tipo_solo,
                desc_cabo, comp_cabo, peso_por_comp_cabo, pernas_cabo, diam_cabo, motivo_revisao)
            VALUES (?, ?, CAST('Pendente' AS tipos_status), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sqlPlano, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setObject(1, p.getDataAbertura() != null ? p.getDataAbertura() : LocalDateTime.now());
            stmt.setObject(2, LocalDateTime.now());
            stmt.setInt(3, revInt);
            stmt.setInt(4, revExt);
            stmt.setString(5, p.getSiglaPlano());
            stmt.setString(6, p.getSiglaForm());
            stmt.setString(7, p.getDescObjeto());
            stmt.setString(8, p.getDescMargObjeto());
            stmt.setString(9, p.getDescCarga());
            stmt.setInt(10, p.getQtdCarga());
            stmt.setDouble(11, p.getPesoCarga());
            stmt.setDouble(12, p.getCompEslinga());
            stmt.setObject(13, p.getCatetoAdjB(), java.sql.Types.DOUBLE);
            stmt.setObject(14, p.getCatetoAdjC(), java.sql.Types.DOUBLE);
            stmt.setObject(15, p.getRaioEslinga(), java.sql.Types.DOUBLE);
            stmt.setInt(16, p.getQtdPtsPega());
            stmt.setString(17, p.getLocal());
            stmt.setDouble(18, p.getResisSolo());
            stmt.setInt(19, codSolic);
            stmt.setInt(20, codExec);
            stmt.setInt(21, codGuind);
            stmt.setInt(22, codRigger);
            stmt.setInt(23, codEng);
            stmt.setInt(24, codConfig);
            stmt.setInt(25, codSolo);
            stmt.setString(26, p.getDescCabo());
            stmt.setObject(27, p.getCompCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(28, p.getPesoPorCompCabo(), java.sql.Types.DOUBLE);
            stmt.setObject(29, p.getPernasCabo(), java.sql.Types.INTEGER);
            stmt.setObject(30, p.getDiamCabo(), java.sql.Types.DOUBLE);
            stmt.setString(31, p.getMotivoRevisao());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                rs.next();
                codPlanoNovo = rs.getInt(1);
            }
        }

        // Insere itens de equipamento do plano
        if (pp.itensEquipamento != null) {
            String sqlItem = """
                INSERT INTO Plano_Equipamento (qtd, peso_atribuido, compoe_levant_total, compoe_icamento, compoe_massa_eslinga, cod_plano, cod_equip)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
            for (ItemPlanoEquipamentoExportado item : pp.itensEquipamento) {
                int codEq = resolverOuCriarEquipamento(conn, item.equipamento);
                try (PreparedStatement stmt = conn.prepareStatement(sqlItem)) {
                    stmt.setInt(1, item.qtd);
                    stmt.setObject(2, item.pesoAtribuido, java.sql.Types.DOUBLE);
                    stmt.setBoolean(3, item.compoeLevantTotal);
                    stmt.setBoolean(4, item.compoeIcamento);
                    stmt.setBoolean(5, item.compoeMassaEslinga);
                    stmt.setInt(6, codPlanoNovo);
                    stmt.setInt(7, codEq);
                    stmt.executeUpdate();
                }
            }
        }

        // Atualiza status final caso fosse Concluído
        if ("Concluído".equalsIgnoreCase(statusOriginal)) {
            try (PreparedStatement stmt = conn.prepareStatement("UPDATE Plano_Rigging SET status_plano = CAST('Concluído' AS tipos_status) WHERE cod_plano = ?")) {
                stmt.setInt(1, codPlanoNovo);
                stmt.executeUpdate();
            }
        }

        // Insere imagens do plano
        if (pp.imagensPlano != null) {
            String sqlImg = "INSERT INTO Imagem_Plano (desc_adic, categoria, nome_imag, cod_plano) VALUES (?, ?, ?, ?)";
            for (ImagemPlanoEntity img : pp.imagensPlano) {
                String novoNome = copiarImagemDoPacote(
                    tempDir.resolve("imagens/planos").resolve(img.getNomeImag() != null ? img.getNomeImag() : ""),
                    GerenciadorArquivosUtils.CAMINHO_PLANOS,
                    img.getNomeImag(),
                    imagensCriadas
                );
                try (PreparedStatement stmt = conn.prepareStatement(sqlImg)) {
                    stmt.setString(1, img.getDescAdic());
                    stmt.setString(2, img.getCategoria());
                    stmt.setString(3, novoNome);
                    stmt.setInt(4, codPlanoNovo);
                    stmt.executeUpdate();
                }
            }
        }

        return new ResultadoImportacao(
            TIPO_PLANO,
            p.getSiglaPlano(),
            "Plano '" + p.getSiglaPlano() + "' (Rev. Int " + revInt + " | Ext " + revExt + ") importado com sucesso."
        );
    }

    // ===================== RESOLUTORES DE DEPENDÊNCIAS =====================

    private static int resolverOuCriarFabricante(Connection conn, String nome) throws SQLException {
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_fabric FROM Fabricante WHERE UPPER(nome) = UPPER(?)")) {
            st.setString(1, nome.trim());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement st = conn.prepareStatement("INSERT INTO Fabricante (nome, ativo) VALUES (?, true)", Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, nome.trim());
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int resolverOuCriarSolicitante(Connection conn, String nome) throws SQLException {
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_solicit FROM Solicitante WHERE UPPER(nome) = UPPER(?)")) {
            st.setString(1, nome.trim());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement st = conn.prepareStatement("INSERT INTO Solicitante (nome, ativo) VALUES (?, true)", Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, nome.trim());
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int resolverOuCriarExecutor(
            Connection conn, ExecutorEntity ex, String cidadeNome, String estadoSigla, String estadoNome,
            Path tempDir, List<Path> imagensCriadas) throws Exception {
        if (ex == null) throw new IllegalArgumentException("Empresa executora ausente no pacote.");
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_exec FROM Executor WHERE cnpj = ? OR UPPER(razao_social) = UPPER(?)")) {
            st.setString(1, ex.getCnpj());
            st.setString(2, ex.getRazaoSocial());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }

        String sigla = naoVazio(estadoSigla) ? estadoSigla.trim().toUpperCase() : "PR";
        String nomeEst = naoVazio(estadoNome) ? estadoNome.trim() : "Paraná";
        try (PreparedStatement st = conn.prepareStatement("INSERT INTO Estado (sigla, nome) VALUES (?, ?) ON CONFLICT (sigla) DO NOTHING")) {
            st.setString(1, sigla);
            st.setString(2, nomeEst);
            st.executeUpdate();
        }

        String cid = naoVazio(cidadeNome) ? cidadeNome.trim() : "Cidade";
        Integer codCidade = null;
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_cidade FROM Cidade WHERE UPPER(nome) = UPPER(?) AND sigla = ?")) {
            st.setString(1, cid);
            st.setString(2, sigla);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) codCidade = rs.getInt(1);
            }
        }
        if (codCidade == null) {
            try (PreparedStatement st = conn.prepareStatement("INSERT INTO Cidade (nome, sigla) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                st.setString(1, cid);
                st.setString(2, sigla);
                st.executeUpdate();
                try (ResultSet rs = st.getGeneratedKeys()) {
                    rs.next();
                    codCidade = rs.getInt(1);
                }
            }
        }

        String img = copiarImagemDoPacote(
            tempDir.resolve("imagens/empresas").resolve(ex.getNomeImag() != null ? ex.getNomeImag() : ""),
            GerenciadorArquivosUtils.CAMINHO_EMPRESAS,
            ex.getNomeImag(),
            imagensCriadas
        );

        String sql = "INSERT INTO Executor (razao_social, endereco, cnpj, fone, email, site, nome_imag, ativo, cod_cidade) VALUES (?, ?, ?, ?, ?, ?, ?, true, ?)";
        try (PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, ex.getRazaoSocial());
            st.setString(2, ex.getEndereco());
            st.setString(3, ex.getCnpj());
            st.setString(4, ex.getFone());
            st.setString(5, ex.getEmail());
            st.setString(6, ex.getSite());
            st.setString(7, img);
            st.setInt(8, codCidade);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int resolverOuCriarRigger(Connection conn, RiggerEntity r, Path tempDir, List<Path> imagensCriadas) throws Exception {
        if (r == null) throw new IllegalArgumentException("Rigger ausente no pacote.");
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_rigger FROM Rigger WHERE UPPER(registro) = UPPER(?)")) {
            st.setString(1, r.getRegistro());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String img = naoVazio(r.getNomeImag()) ? copiarImagemDoPacote(
            tempDir.resolve("imagens/assinaturas").resolve(r.getNomeImag()),
            GerenciadorArquivosUtils.CAMINHO_ASSINATURAS,
            r.getNomeImag(),
            imagensCriadas
        ) : null;
        String sql = "INSERT INTO Rigger (nome, registro, fone, email, eh_terceiro, nome_imag, ativo) VALUES (?, ?, ?, ?, ?, ?, true)";
        try (PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, r.getNome());
            st.setString(2, r.getRegistro());
            st.setString(3, r.getFone() != null ? r.getFone() : "0000000000");
            st.setString(4, r.getEmail() != null ? r.getEmail() : "importado@crane.local");
            st.setBoolean(5, r.getEhTerceiro());
            st.setString(6, img);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int resolverOuCriarEngenheiro(Connection conn, EngenheiroEntity eng, Path tempDir, List<Path> imagensCriadas) throws Exception {
        if (eng == null) throw new IllegalArgumentException("Engenheiro ausente no pacote.");
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_eng FROM Engenheiro WHERE UPPER(registro) = UPPER(?)")) {
            st.setString(1, eng.getRegistro());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String img = naoVazio(eng.getNomeImag()) ? copiarImagemDoPacote(
            tempDir.resolve("imagens/assinaturas").resolve(eng.getNomeImag()),
            GerenciadorArquivosUtils.CAMINHO_ASSINATURAS,
            eng.getNomeImag(),
            imagensCriadas
        ) : null;
        String sql = "INSERT INTO Engenheiro (nome, registro, nome_imag, ativo) VALUES (?, ?, ?, true)";
        try (PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, eng.getNome());
            st.setString(2, eng.getRegistro());
            st.setString(3, img);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int resolverOuCriarTipoSolo(Connection conn, TipoSoloEntity solo) throws SQLException {
        if (solo == null) throw new IllegalArgumentException("Tipo de solo ausente no pacote.");
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_tipo_solo FROM Tipo_Solo WHERE UPPER(descricao) = UPPER(?)")) {
            st.setString(1, solo.getDescricao());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String sql = "INSERT INTO Tipo_Solo (descricao, resis_padrao_min, resis_padrao_max, ativo) VALUES (?, ?, ?, true)";
        try (PreparedStatement st = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, solo.getDescricao());
            st.setDouble(2, solo.getResisPadraoMin());
            st.setDouble(3, solo.getResisPadraoMax());
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int resolverOuCriarEquipamento(Connection conn, EquipamentoExportado ee) throws SQLException {
        String tipoDesc = naoVazio(ee.tipoDescricao) ? ee.tipoDescricao.trim() : "ACESSÓRIO";
        Integer codTipo = null;
        try (PreparedStatement st = conn.prepareStatement("SELECT cod_tipoeq FROM Tipo_Equipamento WHERE UPPER(descricao) = UPPER(?)")) {
            st.setString(1, tipoDesc);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) codTipo = rs.getInt(1);
            }
        }
        if (codTipo == null) {
            try (PreparedStatement st = conn.prepareStatement("INSERT INTO Tipo_Equipamento (descricao, ativo) VALUES (?, true)", Statement.RETURN_GENERATED_KEYS)) {
                st.setString(1, tipoDesc);
                st.executeUpdate();
                try (ResultSet rs = st.getGeneratedKeys()) {
                    rs.next();
                    codTipo = rs.getInt(1);
                }
            }
        }

        String sqlBusca = "SELECT cod_equip FROM Equipamento WHERE cod_tipoeq = ? AND UPPER(descricao) = UPPER(?) AND ABS(peso - ?) < 0.005";
        try (PreparedStatement st = conn.prepareStatement(sqlBusca)) {
            st.setInt(1, codTipo);
            st.setString(2, ee.descricao);
            st.setDouble(3, ee.peso);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }

        String sqlIns = "INSERT INTO Equipamento (descricao, peso, ativo, cod_tipoeq) VALUES (?, ?, true, ?)";
        try (PreparedStatement st = conn.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, ee.descricao);
            st.setDouble(2, ee.peso);
            st.setInt(3, codTipo);
            st.executeUpdate();
            try (ResultSet rs = st.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static Integer buscarGuindasteIdentico(Connection conn, GuindasteEntity g, int codFabric) throws SQLException {
        String sql = """
            SELECT cod_guind FROM Guindaste
            WHERE cod_fabric = ? AND UPPER(modelo) = UPPER(?) AND ABS(capac_max - ?) < 0.01 AND ABS(peso - ?) < 0.01
            LIMIT 1
        """;
        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, codFabric);
            st.setString(2, g.getModelo());
            st.setDouble(3, g.getCapacMax());
            st.setDouble(4, g.getPeso());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return null;
    }

    private static boolean existeTabelaComMesmaDescricao(Connection conn, int codGuind, String desc) throws SQLException {
        if (desc == null) return false;
        try (PreparedStatement st = conn.prepareStatement("SELECT 1 FROM Tabela_Carga WHERE cod_guind = ? AND UPPER(descricao) = UPPER(?)")) {
            st.setInt(1, codGuind);
            st.setString(2, desc);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean existePlanoComSiglaERevisao(Connection conn, String sigla, int ri, int re) throws SQLException {
        String sql = "SELECT 1 FROM Plano_Rigging WHERE UPPER(sigla_plano) = UPPER(?) AND revisao_int = ? AND revisao_ext = ?";
        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, sigla);
            st.setInt(2, ri);
            st.setInt(3, re);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ===================== UTILITÁRIOS DE ARQUIVO E ANTI-ZIP-SLIP =====================

    private static void adicionarArquivoNoZip(Path arquivoFisico, String caminhoNoZip, ZipOutputStream zos) throws IOException {
        if (arquivoFisico == null || !Files.isRegularFile(arquivoFisico)) {
            return;
        }
        zos.putNextEntry(new ZipEntry(caminhoNoZip));
        Files.copy(arquivoFisico, zos);
        zos.closeEntry();
    }

    private static String copiarImagemDoPacote(
            Path origemTemp, Path pastaDestino, String nomeOriginal, List<Path> imagensCriadas) throws IOException {
        Files.createDirectories(pastaDestino);
        if (origemTemp == null || !Files.isRegularFile(origemTemp)) {
            return nomeOriginal != null ? nomeOriginal : "sem_imagem.png";
        }
        String ext = ".png";
        if (nomeOriginal != null && nomeOriginal.contains(".")) {
            ext = nomeOriginal.substring(nomeOriginal.lastIndexOf('.'));
        }
        String novoNome = UUID.randomUUID().toString().replace("-", "") + ext;
        Path destino = pastaDestino.resolve(novoNome);
        Files.copy(origemTemp, destino, StandardCopyOption.REPLACE_EXISTING);
        imagensCriadas.add(destino);
        return novoNome;
    }

    public static void extrairZipSeguro(File arquivoZip, Path destinoBase) throws IOException {
        Path baseNormalizada = destinoBase.toAbsolutePath().normalize();
        try (FileInputStream fis = new FileInputStream(arquivoZip);
             ZipInputStream zis = new ZipInputStream(fis, StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path destinoEntry = baseNormalizada.resolve(entry.getName()).normalize();
                if (!destinoEntry.startsWith(baseNormalizada)) {
                    throw new SecurityException("Entrada ZIP inválida bloqueada (Zip-Slip): " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(destinoEntry);
                } else {
                    if (destinoEntry.getParent() != null) {
                        Files.createDirectories(destinoEntry.getParent());
                    }
                    Files.copy(zis, destinoEntry, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }

    private static void apagarPastaRecursiva(Path pasta) {
        if (pasta == null || !Files.exists(pasta)) return;
        try (var stream = Files.walk(pasta)) {
            stream.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    private static boolean naoVazio(String s) {
        return s != null && !s.isBlank();
    }
}
