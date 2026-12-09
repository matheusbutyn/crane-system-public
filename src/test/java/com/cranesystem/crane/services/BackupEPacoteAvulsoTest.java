package com.cranesystem.crane.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.Test;

public class BackupEPacoteAvulsoTest {

    @Test
    public void rotacionarArquivosAntigos_mantemCincoMaisRecentesEPreservaPreRestauracao() throws Exception {
        Path tempDir = Files.createTempDirectory("crane_test_rotacao_");
        try {
            long baseTime = System.currentTimeMillis() - 100_000L;
            for (int i = 1; i <= 7; i++) {
                Path arq = tempDir.resolve("backup_auto_2026112" + i + "_120000.crane");
                Files.writeString(arq, "conteudo_" + i);
                arq.toFile().setLastModified(baseTime + (i * 5000L));
            }
            Path preRest = tempDir.resolve("backup_seguranca_pre_restauracao_20261120.crane");
            Files.writeString(preRest, "seguranca");

            BackupService.rotacionarArquivosAntigos(tempDir, 5);

            List<File> restantes = BackupService.listarArquivosRotativosOrdenados(tempDir);
            assertEquals(5, restantes.size());
            assertEquals("backup_auto_20261127_120000.crane", restantes.get(0).getName());
            assertEquals("backup_auto_20261123_120000.crane", restantes.get(4).getName());
            assertTrue(Files.exists(preRest));
        } finally {
            apagar(tempDir);
        }
    }

    @Test
    public void extrairZipSeguro_bloqueiaZipSlipEExtraiEntradasValidas() throws Exception {
        Path tempDir = Files.createTempDirectory("crane_test_zip_");
        try {
            File zipValido = tempDir.resolve("valido.crane-rig").toFile();
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipValido), StandardCharsets.UTF_8)) {
                zos.putNextEntry(new ZipEntry("manifesto.json"));
                zos.write("{\"tipoPacote\":\"GUINDASTE\"}".getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
            Path destOk = tempDir.resolve("out_ok");
            PacoteAvulsoService.extrairZipSeguro(zipValido, destOk);
            assertTrue(Files.isRegularFile(destOk.resolve("manifesto.json")));

            File zipMalicioso = tempDir.resolve("malicioso.crane-rig").toFile();
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipMalicioso), StandardCharsets.UTF_8)) {
                zos.putNextEntry(new ZipEntry("../../escape.txt"));
                zos.write("ataque".getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
            Path destMal = tempDir.resolve("out_mal");
            try {
                PacoteAvulsoService.extrairZipSeguro(zipMalicioso, destMal);
                fail("Deveria ter bloqueado tentativa de Zip-Slip");
            } catch (SecurityException esperado) {
                assertTrue(esperado.getMessage().contains("Zip-Slip"));
            }
        } finally {
            apagar(tempDir);
        }
    }

    private static void apagar(Path dir) throws Exception {
        if (dir == null || !Files.exists(dir)) return;
        try (var s = Files.walk(dir)) {
            s.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
    }
}
