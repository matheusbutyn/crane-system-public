package com.cranesystem.crane.config;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

/**
 * Gerencia o ciclo de vida do PostgreSQL portátil embutido na instalação do aplicativo,
 * permitindo que o usuário utilize o sistema sem precisar instalar o PostgreSQL manualmente.
 */
public final class GerenciadorPostgresEmbutido {

    private static final String PORTA_EMBUTIDA = "5433";
    private static volatile boolean iniciadoPorEstaInstancia = false;
    private static volatile Path pgCtlExecutavel = null;
    private static volatile Path diretorioDados = null;

    private GerenciadorPostgresEmbutido() {}

    public static void iniciarSeDisponivel() {
        if (ConfiguracaoBanco.isModoRede()) {
            System.out.println("Modo em rede ativo em banco.properties — pulando inicialização do PostgreSQL portátil local.");
            return;
        }
        try {
            Path pastaPgsql = GerenciadorArquivosUtils.resolverArquivoAplicacao("pgsql");
            Path binDir = pastaPgsql.resolve("bin");
            boolean ehWindows = ehSistemaWindows();
            Path pgCtl = binDir.resolve(ehWindows ? "pg_ctl.exe" : "pg_ctl");
            Path initDb = binDir.resolve(ehWindows ? "initdb.exe" : "initdb");

            if (!Files.isRegularFile(pgCtl) || !Files.isRegularFile(initDb)) {
                return;
            }

            if (!ehWindows) {
                garantirPermissaoExecucao(pgCtl);
                garantirPermissaoExecucao(initDb);
                Path postgresBin = binDir.resolve("postgres");
                if (Files.isRegularFile(postgresBin)) {
                    garantirPermissaoExecucao(postgresBin);
                }
            }

            pgCtlExecutavel = pgCtl;
            diretorioDados = resolverDiretorioDados();

            ConfiguracaoBanco.definirServidorEmbutido("127.0.0.1", PORTA_EMBUTIDA, "postgres", "1234");

            if (portaEmUso("127.0.0.1", Integer.parseInt(PORTA_EMBUTIDA))) {
                System.out.println("PostgreSQL portátil já está em execução na porta " + PORTA_EMBUTIDA + ".");
                return;
            }

            if (!Files.isRegularFile(diretorioDados.resolve("PG_VERSION"))) {
                inicializarCluster(initDb, diretorioDados);
            } else {
                limparPidOrfaoSeNecessario(pgCtl, diretorioDados);
            }

            iniciarServidor(pgCtl, diretorioDados);
        } catch (Exception e) {
            System.err.println("Aviso ao iniciar PostgreSQL portátil embutido: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Path resolverDiretorioDados() {
        Path pgdataUser = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("pgdata");
        if (Files.isRegularFile(pgdataUser.resolve("PG_VERSION"))) {
            return pgdataUser;
        }
        Path baseApp = GerenciadorArquivosUtils.obterDiretorioAplicacao();
        Path pgdataApp = baseApp.resolve("pgdata");
        if (Files.isRegularFile(pgdataApp.resolve("PG_VERSION"))) {
            try {
                Path testeEscrita = pgdataApp.resolve(".crane_write_test");
                Files.writeString(testeEscrita, "ok");
                Files.deleteIfExists(testeEscrita);
                return pgdataApp;
            } catch (Exception ignored) {
            }
        }
        return pgdataUser;
    }

    private static void inicializarCluster(Path initDb, Path pgData) throws Exception {
        System.out.println("Inicializando banco de dados portátil em: " + pgData);
        if (Files.exists(pgData)) {
            apagarDiretorioRecursivamente(pgData.toFile());
        }
        Files.createDirectories(pgData.getParent());

        ProcessBuilder pb = new ProcessBuilder(
            initDb.toAbsolutePath().toString(),
            "-D", pgData.toAbsolutePath().toString(),
            "-U", "postgres",
            "-E", "UTF8",
            "--locale=C",
            "-A", "trust"
        );
        configurarAmbienteProcesso(pb, initDb.getParent());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String saida = new String(p.getInputStream().readAllBytes());
        boolean terminou = p.waitFor(60, TimeUnit.SECONDS);
        if (!terminou || p.exitValue() != 0) {
            throw new IllegalStateException("Falha no initdb (código " + (terminou ? p.exitValue() : -1) + "): " + saida);
        }
        System.out.println("Cluster PostgreSQL portátil inicializado com sucesso.");
    }

    private static void limparPidOrfaoSeNecessario(Path pgCtl, Path pgData) {
        try {
            Path pidFile = pgData.resolve("postmaster.pid");
            if (Files.isRegularFile(pidFile)) {
                ProcessBuilder pb = new ProcessBuilder(
                    pgCtl.toAbsolutePath().toString(),
                    "-D", pgData.toAbsolutePath().toString(),
                    "status"
                );
                configurarAmbienteProcesso(pb, pgCtl.getParent());
                Process p = pb.start();
                p.waitFor(5, TimeUnit.SECONDS);
                if (p.exitValue() != 0 && !portaEmUso("127.0.0.1", Integer.parseInt(PORTA_EMBUTIDA))) {
                    Files.deleteIfExists(pidFile);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void iniciarServidor(Path pgCtl, Path pgData) throws Exception {
        System.out.println("Iniciando servidor PostgreSQL portátil na porta " + PORTA_EMBUTIDA + "...");
        Path logFile = pgData.resolve("postgres.log");

        ProcessBuilder pb = new ProcessBuilder(
            pgCtl.toAbsolutePath().toString(),
            "-D", pgData.toAbsolutePath().toString(),
            "-l", logFile.toAbsolutePath().toString(),
            "-o", "-p " + PORTA_EMBUTIDA,
            "start",
            "-w"
        );
        configurarAmbienteProcesso(pb, pgCtl.getParent());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        p.waitFor(30, TimeUnit.SECONDS);

        for (int i = 0; i < 30; i++) {
            if (portaEmUso("127.0.0.1", Integer.parseInt(PORTA_EMBUTIDA))) {
                iniciadoPorEstaInstancia = true;
                registrarDesligamentoAutomatico();
                System.out.println("Servidor PostgreSQL portátil iniciado com sucesso!");
                return;
            }
            Thread.sleep(300);
        }
    }

    public static synchronized void encerrarSeIniciado() {
        if (iniciadoPorEstaInstancia && pgCtlExecutavel != null && diretorioDados != null) {
            iniciadoPorEstaInstancia = false;
            try {
                CriacaoDeConexoes.fecharPool();
                ProcessBuilder pb = new ProcessBuilder(
                    pgCtlExecutavel.toAbsolutePath().toString(),
                    "-D", diretorioDados.toAbsolutePath().toString(),
                    "stop",
                    "-m", "fast"
                );
                configurarAmbienteProcesso(pb, pgCtlExecutavel.getParent());
                Process p = pb.start();
                p.waitFor(10, TimeUnit.SECONDS);
            } catch (Exception ignored) {
            }
        }
    }

    private static void registrarDesligamentoAutomatico() {
        Runtime.getRuntime().addShutdownHook(new Thread(
            GerenciadorPostgresEmbutido::encerrarSeIniciado,
            "Crane-PostgresShutdown"
        ));
    }

    private static boolean portaEmUso(String host, int porta) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(host, porta), 400);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean ehSistemaWindows() {
        String os = System.getProperty("os.name", "").toLowerCase();
        return os.contains("win");
    }

    private static void garantirPermissaoExecucao(Path arquivo) {
        try {
            File f = arquivo.toFile();
            if (!f.canExecute()) {
                f.setExecutable(true, false);
            }
        } catch (Exception ignored) {
        }
    }

    private static void configurarAmbienteProcesso(ProcessBuilder pb, Path binDir) {
        pb.directory(binDir.toFile());
        String binPath = binDir.toAbsolutePath().toString();
        pb.environment().put("PATH", binPath + File.pathSeparator + pb.environment().getOrDefault("PATH", ""));

        Path libDir = binDir.getParent() != null ? binDir.getParent().resolve("lib") : null;
        if (libDir != null && Files.isDirectory(libDir)) {
            String libPath = libDir.toAbsolutePath().toString();
            String os = System.getProperty("os.name", "").toLowerCase();
            String envVar = os.contains("mac") ? "DYLD_LIBRARY_PATH" : "LD_LIBRARY_PATH";
            String atual = pb.environment().getOrDefault(envVar, "");
            pb.environment().put(envVar, atual.isEmpty() ? libPath : libPath + File.pathSeparator + atual);
        }
    }

    private static void apagarDiretorioRecursivamente(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                apagarDiretorioRecursivamente(f);
            }
        }
        dir.delete();
    }
}

