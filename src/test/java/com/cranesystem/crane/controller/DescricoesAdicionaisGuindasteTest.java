package com.cranesystem.crane.controller;

import static org.junit.Assert.*;

import org.junit.Test;

public class DescricoesAdicionaisGuindasteTest {

    @Test
    public void testLimiteMaximoTresDescricoesEFormatacaoComCaracteresEspeciais() {
        // Simulação do formato no banco com 3 descrições contendo caracteres especiais
        String desc1Cat = "DIÂMETRO DO CABO (1/2\")";
        String desc1Val = "18 mm - 1960 N/mm² (AACI)";
        
        String desc2Cat = "VELOCIDADE & TEMPERATURA";
        String desc2Val = "Max: 1,5 m/s | -10°C a +45°C"; // Note: | would be sanitized if user typed it, let's test without pipe
        desc2Val = "Max: 1,5 m/s; -10°C a +45°C (100% carga)";

        String desc3Cat = "PRESSÃO HIDRÁULICA [BAR]";
        String desc3Val = "350 bar ± 5% (Grau 8.8*)";

        String banco = desc1Cat + "|" + desc1Val + "~" + desc2Cat + "|" + desc2Val + "~" + desc3Cat + "|" + desc3Val;

        // O tamanho total deve caber no VARCHAR(300) do banco
        assertTrue("O tamanho consolidado de 3 descrições deve ser <= 300 caracteres (atual: " + banco.length() + ")", banco.length() <= 300);

        // Testa o parse
        String[] linhas = banco.split("~");
        assertEquals("Deve ter no máximo 3 linhas", 3, linhas.length);

        for (String linha : linhas) {
            String[] partes = linha.split("\\|");
            assertEquals(2, partes.length);
            assertFalse(partes[0].trim().isEmpty());
            assertFalse(partes[1].trim().isEmpty());
        }
    }

    @Test
    public void testRegexCaracteresEspeciaisPermitidosSemTildeEPipe() {
        String regex = "^[^~|]*$";

        // Válidos com caracteres especiais variados
        assertTrue("DIÂMETRO CABO DE AÇO".matches(regex));
        assertTrue("ÂNGULO DE LANÇA (° e º e ª)".matches(regex));
        assertTrue("ÁREA: 25 m² / VOLUME: 10 m³".matches(regex));
        assertTrue("FATOR DE SEGURANÇA: 100%".matches(regex));
        assertTrue("TEMP: -10°C a +50°C (± 2%)".matches(regex));
        assertTrue("CABO 3/4\" [GRAU 8*]".matches(regex));
        assertTrue("CARGA <= 50t & VELOCIDADE >= 1m/s".matches(regex));

        // Inválidos: não pode conter os delimitadores ~ e |
        assertFalse("Texto com til ~ inválido".matches(regex));
        assertFalse("Texto com pipe | inválido".matches(regex));
    }
}

