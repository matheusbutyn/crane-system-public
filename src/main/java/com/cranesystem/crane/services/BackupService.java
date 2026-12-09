package com.cranesystem.crane.services;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.cranesystem.crane.config.CriacaoDeConexoes;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.LogUtils;

public class BackupService {

    public static final String SCHEMA_VERSION = "1.0";

    public record BackupResultado(int totalPlanos, int totalGuindastes, int totalImagens, String tamanhoFormatado) {}

    public static class BackupInfo {
        private String data;
        private String hora;
        private String tamanho;
        private int totalPlanos;
        private int totalGuindastes;
        private int totalImagens;

        public BackupInfo() {}

        public BackupInfo(String data, String hora, String tamanho, int totalPlanos, int totalGuindastes, int totalImagens) {
            this.data = data;
            this.hora = hora;
            this.tamanho = tamanho;
            this.totalPlanos = totalPlanos;
            this.totalGuindastes = totalGuindastes;
            this.totalImagens = totalImagens;
        }

        public String getData() { return data != null ? data : "--/--/----"; }
        public String getHora() { return hora != null ? hora : "--:--"; }
        public String getTamanho() { return tamanho != null ? tamanho : "0 KB"; }
        public int getTotalPlanos() { return totalPlanos; }
        public int getTotalGuindastes() { return totalGuindastes; }
        public int getTotalImagens() { return totalImagens; }
    }

    private static final List<String> TABELAS_ORDEM_EXPORT = List.of(
        "Estado",
        "Cidade",
        "Solicitante",
        "Executor",
        "Fabricante",
        "Guindaste",
        "Rigger",
        "Engenheiro",
        "Tipo_Solo",
        "Configuracao_Plano",
        "Tipo_Equipamento",
        "Equipamento",
        "Plano_Rigging",
        "Plano_Equipamento",
        "Guindaste_Equipamento",
        "Tabela_Carga",
        "Imagem_Plano"
    );

    /**
     * Exporta todos os dados do banco e todas as imagens locais em um arquivo compactado único (.crane / .zip).
     * O dump SQL é gerado diretamente no stream do ZIP (streaming contínuo), evitando alto consumo de memória.
     */
    public static BackupResultado exportarBackup(File destino) throws Exception {
        int totalPlanos = 0;
        int totalGuindastes = 0;
        int totalImagens = 0;

        if (destino.getParentFile() != null && !destino.getParentFile().exists()) {
            destino.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(destino);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {

            // 1. Grava o script SQL de dados em streaming
            ZipEntry entrySql = new ZipEntry("dados.sql");
            zos.putNextEntry(entrySql);

            Writer writer = new BufferedWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));

            writer.write("-- BACKUP CRANE SYSTEM - SCHEMA: " + SCHEMA_VERSION + " - GERADO EM " + LocalDateTime.now() + "\n");
            writer.write("SET CONSTRAINTS ALL DEFERRED;\n");
            writer.write("DO $$ BEGIN SET session_replication_role = 'replica'; EXCEPTION WHEN OTHERS THEN RAISE NOTICE 'session_replication_role ignorado: %', SQLERRM; END $$;\n");
            writer.write("DO $$ BEGIN ALTER TABLE Plano_Rigging DISABLE TRIGGER USER; EXCEPTION WHEN OTHERS THEN NULL; END $$;\n\n");

            // Truncamento seguro das tabelas de aplicação para garantir sobreposição limpa
            writer.write("TRUNCATE TABLE Guindaste_Equipamento, Plano_Equipamento, Imagem_Plano, Tabela_Carga, ");
            writer.write("Plano_Rigging, Equipamento, Tipo_Equipamento, Configuracao_Plano, Tipo_Solo, Engenheiro, ");
            writer.write("Rigger, Guindaste, Fabricante, Executor, Solicitante CASCADE;\n\n");

            try (Connection conn = CriacaoDeConexoes.obterConexao()) {
                // Contagens estatísticas
                try (Statement st = conn.createStatement()) {
                    try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Plano_Rigging")) {
                        if (rs.next()) totalPlanos = rs.getInt(1);
                    }
                    try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Guindaste")) {
                        if (rs.next()) totalGuindastes = rs.getInt(1);
                    }
                }

                // Geração dos INSERTS de cada tabela
                for (String tabela : TABELAS_ORDEM_EXPORT) {
                    gerarInsertsTabela(conn, tabela, writer);
                }
            }

            writer.write("\nDO $$ BEGIN ALTER TABLE Plano_Rigging ENABLE TRIGGER USER; EXCEPTION WHEN OTHERS THEN NULL; END $$;\n");
            writer.write("DO $$ BEGIN SET session_replication_role = 'origin'; EXCEPTION WHEN OTHERS THEN NULL; END $$;\n\n");

            // Bloco PL/pgSQL para sincronizar todos os contadores de sequences do banco
            writer.write("""
                DO $$
                DECLARE
                    r RECORD;
                BEGIN
                    FOR r IN (
                        SELECT table_name, column_name, pg_get_serial_sequence(table_name, column_name) AS seq_name
                        FROM information_schema.columns
                        WHERE table_schema = 'public' 
                          AND column_default LIKE 'nextval%'
                    ) LOOP
                        IF r.seq_name IS NOT NULL THEN
                            EXECUTE format('SELECT setval(%L, COALESCE((SELECT MAX(%I) FROM %I), 1))', r.seq_name, r.column_name, r.table_name);
                        END IF;
                    END LOOP;
                END $$;
            """);

            writer.flush();
            zos.closeEntry();

            // 2. Empacota todas as imagens do sistema
            Path pastaImagens = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("imagens");
            if (Files.exists(pastaImagens) && Files.isDirectory(pastaImagens)) {
                try (var stream = Files.walk(pastaImagens)) {
                    List<Path> arquivos = stream.filter(Files::isRegularFile).toList();
                    for (Path arq : arquivos) {
                        Path rel = GerenciadorArquivosUtils.CAMINHO_BASE.relativize(arq);
                        String entryName = rel.toString().replace('\\', '/');
                        ZipEntry imgEntry = new ZipEntry(entryName);
                        zos.putNextEntry(imgEntry);
                        Files.copy(arq, zos);
                        zos.closeEntry();
                        totalImagens++;
                    }
                }
            }
        }

        String tamFormatado = formatarTamanho(destino.length());
        LocalDateTime agora = LocalDateTime.now();
        BackupInfo info = new BackupInfo(
            agora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            agora.format(DateTimeFormatter.ofPattern("HH:mm")),
            tamFormatado,
            totalPlanos,
            totalGuindastes,
            totalImagens
        );
        salvarUltimoBackupInfo(info);

        return new BackupResultado(totalPlanos, totalGuindastes, totalImagens, tamFormatado);
    }

    private static void gerarInsertsTabela(Connection conn, String tabela, Writer writer) throws SQLException, IOException {
        String sqlConsulta = "Plano_Rigging".equalsIgnoreCase(tabela)
            ? "SELECT * FROM " + tabela + " ORDER BY cod_plano ASC"
            : "SELECT * FROM " + tabela;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sqlConsulta)) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            StringBuilder cols = new StringBuilder();
            for (int i = 1; i <= colCount; i++) {
                if (i > 1) cols.append(", ");
                cols.append(meta.getColumnName(i));
            }

            writer.write("-- Tabela: " + tabela + "\n");
            while (rs.next()) {
                writer.write("INSERT INTO " + tabela + " (" + cols + ") VALUES (");
                for (int i = 1; i <= colCount; i++) {
                    if (i > 1) writer.write(", ");
                    Object val = rs.getObject(i);
                    writer.write(formatarValorSql(val));
                }
                if ("Estado".equalsIgnoreCase(tabela)) {
                    writer.write(") ON CONFLICT (sigla) DO NOTHING;\n");
                } else if ("Cidade".equalsIgnoreCase(tabela)) {
                    writer.write(") ON CONFLICT (cod_cidade) DO NOTHING;\n");
                } else {
                    writer.write(");\n");
                }
            }
            writer.write("\n");
        }
    }

    private static String formatarValorSql(Object valor) {
        if (valor == null) {
            return "NULL";
        }
        if (valor instanceof Number || valor instanceof Boolean) {
            return valor.toString();
        }
        if (valor instanceof java.sql.Timestamp || valor instanceof java.util.Date) {
            return "'" + valor.toString() + "'";
        }
        if (valor instanceof byte[] bytes) {
            StringBuilder hex = new StringBuilder("E'\\\\x");
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            hex.append("'");
            return hex.toString();
        }
        String str;
        if (valor instanceof org.postgresql.util.PGobject pgo) {
            str = pgo.getValue();
            if (str == null) return "NULL";
        } else {
            str = valor.toString();
        }
        return "'" + str.replace("'", "''") + "'";
    }

    /**
     * Restaura os dados e imagens a partir do arquivo de backup (.crane / .zip), sobrepondo os dados atuais.
     * Gera automaticamente um backup de segurança prévio na pasta de backups automáticos antes de modificar qualquer dado.
     */
    public static BackupResultado restaurarBackup(File origem) throws Exception {
        if (!origem.exists()) {
            throw new IllegalArgumentException("Arquivo de backup não encontrado: " + origem.getAbsolutePath());
        }

        // Gera automaticamente um backup de segurança do estado atual antes da restauração
        gerarBackupAutomaticoPreRestauracao();

        String sqlDados = null;
        int totalImagensRestauradas = 0;

        // As imagens são extraídas primeiro para uma pasta temporária e só substituem as atuais
        // depois que o script SQL for executado com sucesso (restauração consistente).
        Path pastaTemporaria = Files.createTempDirectory("crane_restore_");
        try {
            // Descompacta as imagens e lê o script SQL
            try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(origem.toPath()), StandardCharsets.UTF_8)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String nome = entry.getName();
                    if ("dados.sql".equalsIgnoreCase(nome)) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buffer = new byte[8192];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            baos.write(buffer, 0, len);
                        }
                        sqlDados = baos.toString(StandardCharsets.UTF_8);
                    } else if (nome.startsWith("imagens/")) {
                        // Proteção contra Zip Slip: o destino precisa permanecer dentro da pasta temporária
                        Path destinoImagem = pastaTemporaria.resolve(nome).normalize();
                        if (!destinoImagem.startsWith(pastaTemporaria.resolve("imagens").normalize())) {
                            throw new IllegalStateException("Arquivo de backup inválido: entrada com caminho não permitido (" + nome + ").");
                        }
                        if (destinoImagem.getParent() != null && !Files.exists(destinoImagem.getParent())) {
                            Files.createDirectories(destinoImagem.getParent());
                        }
                        Files.copy(zis, destinoImagem, StandardCopyOption.REPLACE_EXISTING);
                        totalImagensRestauradas++;
                    }
                }
            }

            if (sqlDados == null || sqlDados.trim().isEmpty()) {
                throw new IllegalStateException("O arquivo de backup não contém o arquivo de dados obrigatório (dados.sql).");
            }

            // Executa o script SQL no PostgreSQL dentro de uma transação
            try (Connection conn = CriacaoDeConexoes.obterConexao()) {
                conn.setAutoCommit(false);
                try (Statement st = conn.createStatement()) {
                    st.execute(sqlDados);
                    conn.commit();
                } catch (Exception e) {
                    conn.rollback();
                    throw new RuntimeException("Erro ao executar script de restauração no banco: " + e.getMessage(), e);
                }
            }

            // Banco restaurado com sucesso: agora substitui as imagens locais pelas do backup
            Path imagensTemporarias = pastaTemporaria.resolve("imagens");
            if (Files.isDirectory(imagensTemporarias)) {
                try (var stream = Files.walk(imagensTemporarias)) {
                    for (Path arq : stream.filter(Files::isRegularFile).toList()) {
                        Path destinoFinal = GerenciadorArquivosUtils.CAMINHO_BASE
                                .resolve(pastaTemporaria.relativize(arq).toString());
                        if (destinoFinal.getParent() != null) {
                            Files.createDirectories(destinoFinal.getParent());
                        }
                        Files.copy(arq, destinoFinal, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }

            // Obtém totais atualizados pós-restauração
            int totalPlanos = 0;
            int totalGuindastes = 0;
            try (Connection conn = CriacaoDeConexoes.obterConexao();
                 Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Plano_Rigging")) {
                    if (rs.next()) totalPlanos = rs.getInt(1);
                }
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Guindaste")) {
                    if (rs.next()) totalGuindastes = rs.getInt(1);
                }
            }

            return new BackupResultado(totalPlanos, totalGuindastes, totalImagensRestauradas, formatarTamanho(origem.length()));
        } finally {
            excluirPastaRecursivamente(pastaTemporaria);
        }
    }

    private static void gerarBackupAutomaticoPreRestauracao() {
        try {
            Path pastaAuto = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("backups_automaticos");
            if (!Files.exists(pastaAuto)) {
                Files.createDirectories(pastaAuto);
            }
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File arquivoAuto = pastaAuto.resolve("backup_seguranca_pre_restauracao_" + timestamp + ".crane").toFile();
            exportarBackup(arquivoAuto);
            LogUtils.logger().info("Backup de segurança pré-restauração criado com sucesso: " + arquivoAuto.getAbsolutePath());
        } catch (Exception e) {
            LogUtils.logger().log(Level.WARNING, "Não foi possível gerar backup automático pré-restauração: " + e.getMessage(), e);
        }
    }

    public static final int MAX_BACKUPS_ROTATIVOS = 5;
    private static final long INTERVALO_MINIMO_BACKUP_AUTO_HORAS = 24;

    public static Path getPastaBackupsAutomaticos() {
        return GerenciadorArquivosUtils.CAMINHO_BASE.resolve("backups_automaticos");
    }

    /**
     * Agenda em segundo plano a verificação e criação silenciosa de backup automático rotativo
     * (máximo de 1 por dia, mantendo sempre os últimos 5 arquivos backup_auto_*.crane).
     */
    public static void agendarVerificacaoBackupAutomatico() {
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(4000);
                executarBackupAutomaticoRotativoSeNecessario(
                    getPastaBackupsAutomaticos(),
                    MAX_BACKUPS_ROTATIVOS,
                    INTERVALO_MINIMO_BACKUP_AUTO_HORAS
                );
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LogUtils.logger().log(Level.WARNING, "Aviso no backup automático rotativo: " + e.getMessage(), e);
            }
        }, "Crane-AutoBackup");
        thread.setDaemon(true);
        thread.start();
    }

    public static synchronized boolean executarBackupAutomaticoRotativoSeNecessario(
            Path pastaDestino, int maxArquivos, long intervaloHoras) {
        try {
            if (!Files.exists(pastaDestino)) {
                Files.createDirectories(pastaDestino);
            }

            List<File> existentes = listarArquivosRotativosOrdenados(pastaDestino);
            if (!existentes.isEmpty()) {
                long idadeMs = System.currentTimeMillis() - existentes.get(0).lastModified();
                long limiteMs = intervaloHoras * 3600_000L;
                if (idadeMs < limiteMs) {
                    rotacionarArquivosAntigos(pastaDestino, maxArquivos);
                    return false;
                }
            }

            // Só gera backup automático se houver ao menos 1 plano ou guindaste cadastrado
            boolean temDados = false;
            try (Connection conn = CriacaoDeConexoes.obterConexao();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT (SELECT COUNT(*) FROM Plano_Rigging) + (SELECT COUNT(*) FROM Guindaste)")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    temDados = true;
                }
            }
            if (!temDados) {
                return false;
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File novoBackup = pastaDestino.resolve("backup_auto_" + timestamp + ".crane").toFile();
            exportarBackupSilencioso(novoBackup);
            rotacionarArquivosAntigos(pastaDestino, maxArquivos);
            LogUtils.logger().info("Backup automático rotativo gerado: " + novoBackup.getName());
            return true;
        } catch (Exception e) {
            LogUtils.logger().log(Level.WARNING, "Falha ao executar backup automático rotativo: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Remove os arquivos backup_auto_*.crane mais antigos além do limite estipulado.
     */
    public static void rotacionarArquivosAntigos(Path pastaDestino, int maxArquivos) {
        if (maxArquivos < 1 || pastaDestino == null || !Files.isDirectory(pastaDestino)) {
            return;
        }
        List<File> ordenados = listarArquivosRotativosOrdenados(pastaDestino);
        for (int i = maxArquivos; i < ordenados.size(); i++) {
            try {
                Files.deleteIfExists(ordenados.get(i).toPath());
            } catch (Exception ignored) {
            }
        }
    }

    public static List<File> listarArquivosRotativosOrdenados(Path pastaDestino) {
        if (pastaDestino == null || !Files.isDirectory(pastaDestino)) {
            return List.of();
        }
        File[] arquivos = pastaDestino.toFile().listFiles(
            (dir, nome) -> nome.startsWith("backup_auto_") && nome.endsWith(".crane")
        );
        if (arquivos == null || arquivos.length == 0) {
            return List.of();
        }
        List<File> lista = new java.util.ArrayList<>(java.util.Arrays.asList(arquivos));
        lista.sort((a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return lista;
    }

    private static void exportarBackupSilencioso(File destino) throws Exception {
        BackupInfo anterior = Files.exists(getCaminhoBackupInfo()) ? lerUltimoBackupInfo() : null;
        boolean existiaInfo = Files.exists(getCaminhoBackupInfo());
        exportarBackup(destino);
        // Preserva o registro do último backup manual do usuário caso já existisse
        if (existiaInfo && anterior != null) {
            salvarUltimoBackupInfo(anterior);
        }
    }

    private static void excluirPastaRecursivamente(Path pasta) {
        try (var stream = Files.walk(pasta)) {
            stream.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignorado) {
                    // limpeza best-effort da pasta temporária
                }
            });
        } catch (Exception ignorado) {
            // limpeza best-effort da pasta temporária
        }
    }

    private static Path getCaminhoBackupInfo() {
        return GerenciadorArquivosUtils.CAMINHO_BASE.resolve("configs").resolve("backup_info.json");
    }

    public static BackupInfo lerUltimoBackupInfo() {
        Path path = getCaminhoBackupInfo();
        if (!Files.exists(path)) {
            return new BackupInfo("Nenhum backup realizado", "--:--", "0 KB", 0, 0, 0);
        }
        try (FileReader reader = new FileReader(path.toFile(), StandardCharsets.UTF_8)) {
            Gson gson = new Gson();
            BackupInfo info = gson.fromJson(reader, BackupInfo.class);
            return info != null ? info : new BackupInfo("Nenhum backup realizado", "--:--", "0 KB", 0, 0, 0);
        } catch (Exception e) {
            return new BackupInfo("Nenhum backup realizado", "--:--", "0 KB", 0, 0, 0);
        }
    }

    public static void salvarUltimoBackupInfo(BackupInfo info) {
        Path path = getCaminhoBackupInfo();
        try {
            if (path.getParent() != null && !Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            try (FileWriter writer = new FileWriter(path.toFile(), StandardCharsets.UTF_8)) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                gson.toJson(info, writer);
            }
        } catch (Exception e) {
            LogUtils.logger().log(Level.WARNING, "Falha ao salvar backup_info.json: " + e.getMessage(), e);
        }
    }

    public static String formatarTamanho(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format(Locale.forLanguageTag("pt-BR"), "%.1f KB", bytes / 1024.0);
        } else {
            return String.format(Locale.forLanguageTag("pt-BR"), "%.2f MB", bytes / (1024.0 * 1024.0));
        }
    }
}
