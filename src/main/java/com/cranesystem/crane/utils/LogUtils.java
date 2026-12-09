package com.cranesystem.crane.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Registro de eventos em arquivo ({@code <Documents>/craneSystem/logs/crane-N.log}, rotativo: 5 arquivos de 1 MB).
 *
 * Além de oferecer um {@link Logger} para código novo, espelha tudo que já é escrito em
 * {@code System.out}/{@code System.err} (inclusive {@code printStackTrace()}) e registra exceções não tratadas,
 * de modo que erros ocorridos em campo possam ser enviados ao suporte sem alterar os pontos de chamada existentes.
 * Qualquer falha ao configurar o log é ignorada: o log nunca deve impedir o sistema de iniciar.
 */
public final class LogUtils {

    private static final Logger LOGGER = Logger.getLogger("com.cranesystem.crane");
    private static boolean iniciado = false;

    private LogUtils() {}

    /** Logger da aplicação (grava apenas em arquivo, após {@link #iniciar()}). */
    public static Logger logger() {
        return LOGGER;
    }

    public static synchronized void iniciar() {
        if (iniciado) {
            return;
        }
        iniciado = true;
        try {
            Path pastaLogs = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("logs");
            Files.createDirectories(pastaLogs);

            System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tF %1$tT [%4$s] %5$s%6$s%n");
            FileHandler arquivo = new FileHandler(pastaLogs.resolve("crane-%g.log").toString(), 1_000_000, 5, true);
            arquivo.setEncoding(StandardCharsets.UTF_8.name());
            arquivo.setFormatter(new SimpleFormatter());

            // Só arquivo: se herdasse o ConsoleHandler, a saída voltaria para System.err e entraria em laço.
            LOGGER.setUseParentHandlers(false);
            LOGGER.setLevel(Level.INFO);
            LOGGER.addHandler(arquivo);

            PrintStream outOriginal = System.out;
            PrintStream errOriginal = System.err;
            System.setOut(new PrintStream(new EspelhoEmLog(outOriginal, Level.INFO), true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(new EspelhoEmLog(errOriginal, Level.SEVERE), true, StandardCharsets.UTF_8));

            Thread.setDefaultUncaughtExceptionHandler((thread, erro) ->
                LOGGER.log(Level.SEVERE, "Exceção não tratada na thread " + thread.getName(), erro));

            LOGGER.info("Crane System iniciado. Logs em: " + pastaLogs);
        } catch (IOException | RuntimeException e) {
            // log é opcional; segue sem ele
            System.err.println("Aviso: não foi possível iniciar o log em arquivo: " + e.getMessage());
        }
    }

    /** Repassa os bytes ao stream original e registra cada linha completa no log. */
    private static final class EspelhoEmLog extends OutputStream {
        private final PrintStream original;
        private final Level nivel;
        private final ByteArrayOutputStream linha = new ByteArrayOutputStream();

        EspelhoEmLog(PrintStream original, Level nivel) {
            this.original = original;
            this.nivel = nivel;
        }

        @Override
        public synchronized void write(int b) {
            original.write(b);
            if (b == '\n') {
                registrarLinha();
            } else if (b != '\r') {
                linha.write(b);
            }
        }

        @Override
        public void flush() {
            original.flush();
        }

        private void registrarLinha() {
            String texto = linha.toString(StandardCharsets.UTF_8);
            linha.reset();
            if (!texto.isBlank()) {
                LOGGER.log(nivel, texto);
            }
        }
    }
}

