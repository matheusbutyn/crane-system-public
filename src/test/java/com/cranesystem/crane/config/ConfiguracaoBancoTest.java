package com.cranesystem.crane.config;

import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Test;

public class ConfiguracaoBancoTest {

    @Test
    public void devePriorizarModoRedeSobreServidorEmbutidoERestaurarModoLocal() throws Exception {
        Path dirTemp = Files.createTempDirectory("crane_cfg_test_");
        Path arqTeste = dirTemp.resolve("configs").resolve("banco.properties");

        try {
            ConfiguracaoBanco.definirArquivoPropertiesParaTeste(arqTeste);

            // 1. Modo local com servidor portátil embutido ativo
            ConfiguracaoBanco.salvarConfiguracao(
                false, "192.168.1.50", "5432", "banco_rede", "equipe", "segredo", "/mnt/rede/imagens"
            );
            ConfiguracaoBanco.definirServidorEmbutido("127.0.0.1", "55432", "postgres", "postgres");

            assertFalse(ConfiguracaoBanco.isModoRede());
            assertEquals("127.0.0.1", ConfiguracaoBanco.host());
            assertEquals("55432", ConfiguracaoBanco.porta());
            assertEquals("postgres", ConfiguracaoBanco.usuario());

            // 2. Ao ativar modo_rede=true, as credenciais LAN prevalecem e o override embutido é limpo
            ConfiguracaoBanco.salvarConfiguracao(
                true, "192.168.1.50", "5433", "banco_rede", "equipe", "segredo", "/mnt/rede/imagens"
            );
            assertTrue(ConfiguracaoBanco.isModoRede());
            assertEquals("192.168.1.50", ConfiguracaoBanco.host());
            assertEquals("5433", ConfiguracaoBanco.porta());
            assertEquals("banco_rede", ConfiguracaoBanco.nomeBanco());
            assertEquals("equipe", ConfiguracaoBanco.usuario());
            assertEquals("segredo", ConfiguracaoBanco.senha());
            assertEquals("/mnt/rede/imagens", ConfiguracaoBanco.pastaImagensCompartilhada());
            assertEquals("jdbc:postgresql://192.168.1.50:5433/banco_rede", ConfiguracaoBanco.urlBanco());
        } finally {
            ConfiguracaoBanco.limparServidorEmbutido();
            ConfiguracaoBanco.definirArquivoPropertiesParaTeste(null);
            Files.deleteIfExists(arqTeste);
            if (arqTeste.getParent() != null) Files.deleteIfExists(arqTeste.getParent());
            Files.deleteIfExists(dirTemp);
        }
    }
}
