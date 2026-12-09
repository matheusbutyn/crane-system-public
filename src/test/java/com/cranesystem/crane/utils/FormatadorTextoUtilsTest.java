package com.cranesystem.crane.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.cranesystem.crane.services.pdf.PdfGraficoHelper;

public class FormatadorTextoUtilsTest {

    @Test
    public void testFormatarParaTitleCase() {
        assertEquals("Carlos da Silva", FormatadorTextoUtils.formatarParaTitleCase("CARLOS DA SILVA"));
        assertEquals("João dos Santos e Silva", FormatadorTextoUtils.formatarParaTitleCase("JOÃO DOS SANTOS E SILVA"));
        assertEquals("Pedro de Alcântara", FormatadorTextoUtils.formatarParaTitleCase("PEDRO DE ALCÂNTARA"));
        assertEquals("Lucas do Amaral", FormatadorTextoUtils.formatarParaTitleCase("lucas do amaral"));
        assertEquals("", FormatadorTextoUtils.formatarParaTitleCase(null));
        assertEquals("", FormatadorTextoUtils.formatarParaTitleCase("   "));
    }

    @Test
    public void testFormatarParaCNPJ() {
        assertEquals("12.345.678/0001-90", FormatadorTextoUtils.formatarParaCNPJ("12345678000190"));
        assertEquals("12.345.678/0001-90", FormatadorTextoUtils.formatarParaCNPJ("12.345.678/0001-90"));
        assertEquals("", FormatadorTextoUtils.formatarParaCNPJ(null));
        assertEquals("", FormatadorTextoUtils.formatarParaCNPJ(""));
    }

    @Test
    public void testFormatarParaNumeroTelefone() {
        assertEquals("+55 (11) 98765-4321", FormatadorTextoUtils.formatarParaNumeroTelefone("11987654321"));
        assertEquals("+55 (11) 3456-7890", FormatadorTextoUtils.formatarParaNumeroTelefone("1134567890"));
        assertEquals("+55 (11) 98765-4321", FormatadorTextoUtils.formatarParaNumeroTelefone("+5511987654321"));
        assertEquals("", FormatadorTextoUtils.formatarParaNumeroTelefone(null));
        assertEquals("", FormatadorTextoUtils.formatarParaNumeroTelefone(""));
    }

    @Test
    public void testGerarImagemTextoVerticalNitidez() {
        String dataUri = PdfGraficoHelper.gerarImagemTextoVertical("1.2. CARACTERÍSTICAS TÉCNICAS", 6, 46, 7.2f);
        assertNotNull(dataUri);
        assertTrue(dataUri.startsWith("data:image/png;base64,"));
        assertTrue(dataUri.length() > 500); // Garante que a imagem gerada tem conteúdo real e alta resolução
    }

    @Test
    public void testEmailValido() {
        assertTrue(FormatadorTextoUtils.emailValido("contato@exemplo.com.br"));
        assertTrue(FormatadorTextoUtils.emailValido(" a.b+c@empresa.com "));
        org.junit.Assert.assertFalse(FormatadorTextoUtils.emailValido("a@b"));
        org.junit.Assert.assertFalse(FormatadorTextoUtils.emailValido("sem-arroba.com"));
        org.junit.Assert.assertFalse(FormatadorTextoUtils.emailValido(""));
        org.junit.Assert.assertFalse(FormatadorTextoUtils.emailValido(null));
    }
}

