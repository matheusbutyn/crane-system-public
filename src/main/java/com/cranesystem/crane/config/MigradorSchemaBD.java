package com.cranesystem.crane.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gerencia a aplicação incremental e idempotente das migrações SQL versionadas
 * localizadas em {@code /db/migrations/}, registrando histórico e checksum na
 * tabela {@code versao_schema}.
 */
public final class MigradorSchemaBD {

    public record MigracaoSQL(int versao, String descricao, String caminhoRecurso, boolean repetivelSeAlterada) {}

    private static final List<MigracaoSQL> MIGRACOES = List.of(
        new MigracaoSQL(1, "Estrutura base de tabelas, tipos e restrições", "/db/migrations/V001__estrutura_base_e_restricoes.sql", false),
        new MigracaoSQL(2, "Linhagem de revisões e tabelas parametrizadas", "/db/migrations/V002__revisoes_e_tabelas_parametrizadas.sql", false),
        new MigracaoSQL(3, "Funções PL/pgSQL e triggers operacionais", "/db/migrations/V003__funcoes_e_triggers.sql", true)
    );

    private MigradorSchemaBD() {}

    public static List<MigracaoSQL> listarMigracoesEmbarcadas() {
        return MIGRACOES;
    }

    public static String carregarSqlRecurso(String caminhoRecurso) throws IOException {
        try (InputStream in = MigradorSchemaBD.class.getResourceAsStream(caminhoRecurso)) {
            if (in == null) {
                throw new IOException("Script de migração SQL não encontrado no classpath: " + caminhoRecurso);
            }
            String conteudo = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return conteudo.startsWith("\uFEFF") ? conteudo.substring(1) : conteudo;
        }
    }

    public static String calcularSha256(String conteudo) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(conteudo.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível", e);
        }
    }

    public static int aplicarMigracoesPendentes(Connection conn) throws SQLException, IOException {
        garantirTabelaControle(conn);
        Map<Integer, String> aplicadas = consultarMigracoesAplicadas(conn);

        boolean autoCommitOriginal = conn.getAutoCommit();
        int executadas = 0;
        try {
            conn.setAutoCommit(false);
            for (MigracaoSQL mig : MIGRACOES) {
                String sql = carregarSqlRecurso(mig.caminhoRecurso());
                String checksumAtual = calcularSha256(sql);
                String checksumGravado = aplicadas.get(mig.versao());

                boolean precisaExecutar = (checksumGravado == null)
                    || (mig.repetivelSeAlterada() && !checksumAtual.equals(checksumGravado));

                if (!precisaExecutar) {
                    continue;
                }

                try (Statement st = conn.createStatement()) {
                    st.execute(sql);
                }
                registrarMigracao(conn, mig.versao(), mig.descricao(), checksumAtual);
                conn.commit();
                executadas++;
                System.out.println("Migração SQL V" + String.format("%03d", mig.versao()) + " aplicada (" + mig.descricao() + ").");
            }
        } catch (SQLException | IOException | RuntimeException ex) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            throw ex;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
        return executadas;
    }

    private static void garantirTabelaControle(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS versao_schema (
                    versao INTEGER PRIMARY KEY,
                    descricao VARCHAR(150) NOT NULL,
                    checksum VARCHAR(64) NOT NULL,
                    aplicado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
            """);
        }
    }

    private static Map<Integer, String> consultarMigracoesAplicadas(Connection conn) throws SQLException {
        Map<Integer, String> mapa = new HashMap<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT versao, checksum FROM versao_schema")) {
            while (rs.next()) {
                mapa.put(rs.getInt("versao"), rs.getString("checksum"));
            }
        }
        return mapa;
    }

    private static void registrarMigracao(Connection conn, int versao, String descricao, String checksum) throws SQLException {
        String sql = """
            INSERT INTO versao_schema (versao, descricao, checksum, aplicado_em)
            VALUES (?, ?, ?, CURRENT_TIMESTAMP)
            ON CONFLICT (versao) DO UPDATE
               SET descricao = EXCLUDED.descricao,
                   checksum = EXCLUDED.checksum,
                   aplicado_em = CURRENT_TIMESTAMP
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, versao);
            ps.setString(2, descricao);
            ps.setString(3, checksum);
            ps.executeUpdate();
        }
    }
}
