package com.cranesystem.crane.entity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Test;

import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.services.GeradorPDF;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

public class AssinaturaResponsavelTest {

    @Test
    public void riggerSemAssinaturaTemNomeImagNulo() {
        RiggerEntity r = new RiggerEntity(1, "CARLOS EDUARDO (DEMO)", "DEMO/0001-0", "00999990001", "rigger@exemplo.test", false);
        assertNull(r.getNomeImag());
    }

    @Test
    public void riggerEEngenheiroGuardamNomeDaAssinatura() {
        RiggerEntity r = new RiggerEntity(1, "A", "R1", "1", "a@x.com", false, "assinatura_rigger_1.png");
        EngenheiroEntity e = new EngenheiroEntity(2, "B", "R2", "assinatura_eng_1.png");
        assertEquals("assinatura_rigger_1.png", r.getNomeImag());
        assertEquals("assinatura_eng_1.png", e.getNomeImag());
        e.setNomeImag(null);
        assertNull(e.getNomeImag());
    }

    @Test
    public void riggerTerceiroNaSessaoNaoPossuiAssinaturaPorPadrao() {
        SessaoPlanoDTO sessao = new SessaoPlanoDTO();
        assertNotNull(sessao.getRiggerTerceiro());
        assertNull(sessao.getRiggerTerceiro().getNomeImag());
    }

    @Test
    public void geradorPdfRetornaNuloQuandoAssinaturaAusenteOuInexistente() throws Exception {
        Method m = GeradorPDF.class.getDeclaredMethod("carregarImagemAssinatura", String.class);
        m.setAccessible(true);
        assertNull(m.invoke(null, new Object[] { null }));
        assertNull(m.invoke(null, ""));
        assertNull(m.invoke(null, "   "));
        assertNull(m.invoke(null, "arquivo_que_nao_existe_12345.png"));
    }

    @Test
    public void helpersDeImagemCriamObtemEApagamCorretamente() throws Exception {
        Path tempDir = Files.createTempDirectory("crane_test_imgs");
        try {
            assertNull(GerenciadorArquivosUtils.obterArquivoImagemExistente(tempDir, null));
            assertNull(GerenciadorArquivosUtils.obterArquivoImagemExistente(tempDir, "  "));
            assertNull(GerenciadorArquivosUtils.obterArquivoImagemExistente(tempDir, "inexistente.png"));

            Path imgFile = tempDir.resolve("teste_ass.png");
            Files.write(imgFile, new byte[] { 1, 2, 3 });
            File obtido = GerenciadorArquivosUtils.obterArquivoImagemExistente(tempDir, "teste_ass.png");
            assertNotNull(obtido);
            assertTrue(obtido.exists());

            GerenciadorArquivosUtils.apagarImagemSilenciosamente(tempDir, "teste_ass.png");
            assertFalse(Files.exists(imgFile));
        } finally {
            Files.deleteIfExists(tempDir);
        }
    }
}
