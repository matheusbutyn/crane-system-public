package com.cranesystem.crane.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

import com.cranesystem.crane.model.TextosPadrao;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

public class TextosPadraoServices {
    private final String CAMINHO_ARQUIVO = "./config/textos-padrao.json";

    private Path obterCaminhoLeitura() {
        Path userConfig = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("configs").resolve("textos-padrao.json");
        if (Files.isRegularFile(userConfig)) {
            return userConfig;
        }
        Path appConfig = GerenciadorArquivosUtils.resolverArquivoAplicacao("config", "textos-padrao.json");
        if (Files.isRegularFile(appConfig)) {
            return appConfig;
        }
        return Paths.get(CAMINHO_ARQUIVO);
    }

    private Path obterCaminhoEscrita() {
        Path appConfig = GerenciadorArquivosUtils.resolverArquivoAplicacao("config", "textos-padrao.json");
        try {
            Path parent = appConfig.getParent();
            if (parent != null && Files.isDirectory(parent)) {
                Path teste = parent.resolve(".crane_write_test");
                Files.writeString(teste, "ok", StandardCharsets.UTF_8);
                Files.deleteIfExists(teste);
                return appConfig;
            }
        } catch (Exception ignored) {
        }
        Path userConfig = GerenciadorArquivosUtils.CAMINHO_BASE.resolve("configs").resolve("textos-padrao.json");
        try {
            Files.createDirectories(userConfig.getParent());
        } catch (Exception ignored) {
        }
        return userConfig;
    }

    public TextosPadrao carregarTudo() {
        try {
            Path caminho = obterCaminhoLeitura();
            String json = Files.readString(caminho, StandardCharsets.UTF_8); // leitura do arquivo inteiro de uma vez só, em UTF-8
            return new Gson().fromJson(json, TextosPadrao.class); // gson converte direto para a classe
            
        } catch (Exception e) {
            System.out.println("Aviso: Arquivo JSON não encontrado ou corrompido");
            e.printStackTrace();
            return new TextosPadrao();
        }
    }

    // pega o objeto Java atualizado e salva de volta no JSON
    public boolean salvarTudo(TextosPadrao textosAtualizados) {
        try {
            Path caminho = obterCaminhoEscrita();

            Gson gsonBonito = new GsonBuilder().setPrettyPrinting().create(); // gson configurado para "imprimir bonito" (Pretty Printing)
            String json = gsonBonito.toJson(textosAtualizados); // transformando o objeto java de volta num texto JSON
            Files.writeString(caminho, json, StandardCharsets.UTF_8); // texto é escrito no arquivo por cima do antigo
            return true;

        } catch (Exception e) {
            System.out.println("Erro Crítico: Não foi possível salvar o arquivo JSON das configurações.");
            e.printStackTrace();
            return false;
        }
    }
}
