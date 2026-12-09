package com.cranesystem.crane.utils;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Utilitário para gerenciamento e abertura da documentação e guia do usuário.
 */
public class AjudaUtils {

    private static final Path PASTA_AJUDA = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("ajuda");
    private static final Path ARQUIVO_MANUAL = PASTA_AJUDA.resolve("manual_usuario.html");

    /**
     * Extrai o manual HTML atualizado dos resources para o diretório local do sistema
     * e o abre no navegador web padrão do usuário de forma assíncrona, leve e sem travamento.
     */
    public static void abrirManualUsuario() {
        Thread thread = new Thread(() -> {
            try {
                if (!Files.exists(PASTA_AJUDA)) {
                    Files.createDirectories(PASTA_AJUDA);
                }

                // Atualiza o arquivo HTML a partir do pacote interno, sem falhar se já estiver aberto
                try (InputStream in = AjudaUtils.class.getResourceAsStream("/ajuda/manual_usuario.html")) {
                    if (in != null) {
                        try {
                            Files.copy(in, ARQUIVO_MANUAL, StandardCopyOption.REPLACE_EXISTING);
                        } catch (Exception exCopy) {
                            // Caso o navegador esteja com o arquivo em cache/bloqueado, continua com o arquivo atual
                        }
                    }
                }

                if (Files.exists(ARQUIVO_MANUAL)) {
                    File htmlFile = ARQUIVO_MANUAL.toFile();
                    String os = System.getProperty("os.name", "").toLowerCase();
                    if (os.contains("win")) {
                        // No Windows, 'cmd /c start "" arquivo.html' é 100% assíncrono e não trava o canal DDE/Shell
                        new ProcessBuilder("cmd", "/c", "start", "\"\"", htmlFile.getAbsolutePath()).start();
                    } else if (os.contains("mac")) {
                        new ProcessBuilder("open", htmlFile.getAbsolutePath()).start();
                    } else {
                        String url = htmlFile.toURI().toString();
                        abrirNoNavegadorLinux(url);
                    }
                }
            } catch (Exception e) {
                System.err.println("[AjudaUtils] Erro ao abrir manual do usuário: " + e.getMessage());
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private static void abrirNoNavegadorLinux(String url) throws Exception {
        String[] comandos = { "sensible-browser", "x-www-browser", "xdg-open" };
        for (String cmd : comandos) {
            try {
                new ProcessBuilder(cmd, url).start();
                return;
            } catch (Exception ignored) {
            }
        }
        new ProcessBuilder("xdg-open", url).start();
    }
}
