package com.cranesystem.crane.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

/**
 * Centraliza host, porta, nome do banco, usuário, senha do PostgreSQL e pasta compartilhada em rede.
 *
 * Ordem de prioridade de cada valor:
 *  1. Quando {@code modo_rede=true} em {@code banco.properties}: prioriza as credenciais de rede salvas pelo usuário;
 *  2. Override do PostgreSQL portátil embutido (quando presente na instalação e modo_rede=false);
 *  3. Variável de ambiente (CRANE_DB_HOST, CRANE_DB_PORT, CRANE_DB_NAME, CRANE_DB_USER, CRANE_DB_PASSWORD);
 *  4. Arquivo {@code <CAMINHO_BASE>/configs/banco.properties};
 *  5. Valor padrão de desenvolvimento (localhost:5432, banco_plano_rigging, postgres/1234).
 */
public final class ConfiguracaoBanco {

    private static final String PADRAO_HOST = "localhost";
    private static final String PADRAO_PORTA = "5432";
    private static final String PADRAO_BANCO = "banco_plano_rigging";
    private static final String PADRAO_USUARIO = "postgres";
    private static final String PADRAO_SENHA = "1234";

    private static volatile String overrideHost = null;
    private static volatile String overridePorta = null;
    private static volatile String overrideUsuario = null;
    private static volatile String overrideSenha = null;
    private static volatile Path overrideArquivoProperties = null;

    private static volatile Properties ARQUIVO = carregarArquivo();

    private ConfiguracaoBanco() {}

    static synchronized void definirArquivoPropertiesParaTeste(Path arquivoTeste) {
        overrideArquivoProperties = arquivoTeste;
        ARQUIVO = carregarArquivo();
    }

    public record ResultadoTesteConexao(boolean sucesso, String mensagem) {}

    public static void definirServidorEmbutido(String host, String porta, String usuario, String senha) {
        overrideHost = host;
        overridePorta = porta;
        overrideUsuario = usuario;
        overrideSenha = senha;
    }

    public static void limparServidorEmbutido() {
        overrideHost = null;
        overridePorta = null;
        overrideUsuario = null;
        overrideSenha = null;
    }

    public static synchronized void recarregarArquivo() {
        ARQUIVO = carregarArquivo();
    }

    public static boolean isModoRede() {
        return Boolean.parseBoolean(ARQUIVO.getProperty("modo_rede", "false").trim());
    }

    public static String pastaImagensCompartilhada() {
        String p = ARQUIVO.getProperty("pasta_imagens", "").trim();
        return p.isEmpty() ? null : p;
    }

    public static Properties obterPropriedadesSalvas() {
        Properties copia = new Properties();
        copia.putAll(ARQUIVO);
        return copia;
    }

    public static synchronized void salvarConfiguracao(
            boolean modoRede, String host, String porta, String banco,
            String usuario, String senha, String pastaImagens) throws IOException {
        Path arquivo = getCaminhoArquivoProperties();
        if (arquivo.getParent() != null) {
            Files.createDirectories(arquivo.getParent());
        }
        Properties props = new Properties();
        props.setProperty("modo_rede", Boolean.toString(modoRede));
        if (host != null && !host.isBlank()) props.setProperty("host", host.trim());
        if (porta != null && !porta.isBlank()) props.setProperty("porta", porta.trim());
        if (banco != null && !banco.isBlank()) props.setProperty("banco", banco.trim());
        if (usuario != null && !usuario.isBlank()) props.setProperty("usuario", usuario.trim());
        if (senha != null && !senha.isEmpty()) props.setProperty("senha", senha);
        if (pastaImagens != null && !pastaImagens.isBlank()) {
            props.setProperty("pasta_imagens", pastaImagens.trim());
        }

        try (OutputStream out = Files.newOutputStream(arquivo)) {
            props.store(out, "Configuracao de Banco e Rede - Crane System");
        }
        ARQUIVO = props;
        if (modoRede) {
            limparServidorEmbutido();
        }
    }

    public static ResultadoTesteConexao testarConexao(String host, String porta, String banco, String usuario, String senha) {
        String h = (host != null && !host.isBlank()) ? host.trim() : PADRAO_HOST;
        String p = (porta != null && !porta.isBlank()) ? porta.trim() : PADRAO_PORTA;
        String b = (banco != null && !banco.isBlank()) ? banco.trim() : PADRAO_BANCO;
        String u = (usuario != null && !usuario.isBlank()) ? usuario.trim() : PADRAO_USUARIO;
        String s = senha != null ? senha : PADRAO_SENHA;

        int timeoutAntigo = DriverManager.getLoginTimeout();
        DriverManager.setLoginTimeout(4);
        long t0 = System.currentTimeMillis();
        try {
            String urlTeste = "jdbc:postgresql://" + h + ":" + p + "/" + b + "?connectTimeout=4&socketTimeout=4";
            try (Connection conn = DriverManager.getConnection(urlTeste, u, s);
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SHOW server_version")) {
                long ms = System.currentTimeMillis() - t0;
                String ver = rs.next() ? rs.getString(1) : "PostgreSQL";
                return new ResultadoTesteConexao(true, "Conectado em " + ms + " ms (PostgreSQL " + ver + ").");
            } catch (Exception exBancoEspecifico) {
                // Caso o banco da aplicação ainda não exista, testa no banco administrativo 'postgres'
                String urlMestre = "jdbc:postgresql://" + h + ":" + p + "/postgres?connectTimeout=4&socketTimeout=4";
                try (Connection conn = DriverManager.getConnection(urlMestre, u, s);
                     Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SHOW server_version")) {
                    long ms = System.currentTimeMillis() - t0;
                    String ver = rs.next() ? rs.getString(1) : "PostgreSQL";
                    return new ResultadoTesteConexao(true,
                        "Servidor acessível em " + ms + " ms (PostgreSQL " + ver + " — banco '" + b + "' será criado na inicialização).");
                }
            }
        } catch (Exception e) {
            return new ResultadoTesteConexao(false, "Falha na conexão: " + e.getMessage());
        } finally {
            DriverManager.setLoginTimeout(timeoutAntigo);
        }
    }

    /** URL JDBC do banco da aplicação. */
    public static String urlBanco() {
        return "jdbc:postgresql://" + host() + ":" + porta() + "/" + nomeBanco();
    }

    /** URL JDBC do banco administrativo "postgres", usado apenas para criar o banco da aplicação. */
    public static String urlMestre() {
        return "jdbc:postgresql://" + host() + ":" + porta() + "/postgres";
    }

    public static String nomeBanco() {
        return valor(null, "CRANE_DB_NAME", "banco", PADRAO_BANCO);
    }

    public static String usuario() {
        return valor(overrideUsuario, "CRANE_DB_USER", "usuario", PADRAO_USUARIO);
    }

    public static String senha() {
        return valor(overrideSenha, "CRANE_DB_PASSWORD", "senha", PADRAO_SENHA);
    }

    public static String host() {
        return valor(overrideHost, "CRANE_DB_HOST", "host", PADRAO_HOST);
    }

    public static String porta() {
        return valor(overridePorta, "CRANE_DB_PORT", "porta", PADRAO_PORTA);
    }

    private static String valor(String override, String variavelAmbiente, String chaveArquivo, String padrao) {
        if (isModoRede()) {
            String doArquivoRede = ARQUIVO.getProperty(chaveArquivo);
            if (doArquivoRede != null && !doArquivoRede.isBlank()) {
                return doArquivoRede.trim();
            }
        }
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        String doAmbiente = System.getenv(variavelAmbiente);
        if (doAmbiente != null && !doAmbiente.isBlank()) {
            return doAmbiente.trim();
        }
        String doArquivo = ARQUIVO.getProperty(chaveArquivo);
        if (doArquivo != null && !doArquivo.isBlank()) {
            return doArquivo.trim();
        }
        return padrao;
    }

    public static Path getCaminhoArquivoProperties() {
        Path override = overrideArquivoProperties;
        if (override != null) {
            return override;
        }
        return GerenciadorArquivosUtils.CAMINHO_BASE.resolve("configs").resolve("banco.properties");
    }

    private static Properties carregarArquivo() {
        Properties props = new Properties();
        try {
            Path arquivo = getCaminhoArquivoProperties();
            if (Files.isRegularFile(arquivo)) {
                try (InputStream in = Files.newInputStream(arquivo)) {
                    props.load(in);
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Aviso: não foi possível ler banco.properties, usando valores padrão: " + e.getMessage());
        }
        return props;
    }
}
