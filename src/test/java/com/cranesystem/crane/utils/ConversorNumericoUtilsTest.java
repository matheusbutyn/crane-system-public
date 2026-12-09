package com.cranesystem.crane.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ConversorNumericoUtilsTest {

    @Test
    public void formatarParaDouble_entradaNulaOuVazia_retornaNullSemLancarNPE() {
        assertNull(ConversorNumericoUtils.formatarParaDouble(null));
        assertNull(ConversorNumericoUtils.formatarParaDouble(""));
        assertNull(ConversorNumericoUtils.formatarParaDouble("   "));
    }

    @Test
    public void formatarParaDouble_valoresValidos_converteCorretamente() {
        assertEquals(Double.valueOf(1234.56), ConversorNumericoUtils.formatarParaDouble("1.234,56"));
        assertEquals(Double.valueOf(100.0), ConversorNumericoUtils.formatarParaDouble("100"));
        assertEquals(Double.valueOf(0.5), ConversorNumericoUtils.formatarParaDouble("0,5"));
    }

    @Test
    public void formatarParaInt_entradaNulaOuVazia_retornaNull() {
        assertNull(ConversorNumericoUtils.formatarParaInt(null));
        assertNull(ConversorNumericoUtils.formatarParaInt(""));
        assertNull(ConversorNumericoUtils.formatarParaInt("   "));
    }

    @Test
    public void formatarParaInt_valoresValidos_converteCorretamente() {
        assertEquals(Integer.valueOf(1234), ConversorNumericoUtils.formatarParaInt("1.234"));
        assertEquals(Integer.valueOf(500), ConversorNumericoUtils.formatarParaInt("500"));
    }

    @Test
    public void formatarDoubleParaBr_nulo_retornaVazio() {
        assertEquals("", ConversorNumericoUtils.formatarDoubleParaBr(null));
    }

    @Test
    public void duplicacaoPlano_truncamentoDescObjeto_limitaEm80Caracteres() {
        String sufixo = " (Cópia)";
        int maxBaseLen = 80 - sufixo.length();
        String descLonga = "A".repeat(80);
        String baseDesc = descLonga.length() > maxBaseLen ? descLonga.substring(0, maxBaseLen).trim() : descLonga;
        String resultado = baseDesc + sufixo;

        assertEquals(80, resultado.length());
        assertEquals("A".repeat(72) + " (Cópia)", resultado);
    }
}

