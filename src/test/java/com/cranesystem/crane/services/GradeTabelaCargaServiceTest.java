package com.cranesystem.crane.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.List;

import org.junit.Test;

import com.cranesystem.crane.services.GradeTabelaCargaService.PontoCapacidade;
import com.cranesystem.crane.services.GradeTabelaCargaService.ResultadoCruzamento;
import com.cranesystem.crane.services.GradeTabelaCargaService.TipoCruzamento;

public class GradeTabelaCargaServiceTest {

    @Test
    public void consultarCapacidade_pontoExatoEDegrauConservadorEForaDeFaixa() {
        String textoColado = """
            32,0\t12,0\t28500
            32,0\t14,0\t24500
            40,0 ; 14,0 ; 21000
            40,0 ; 16,0 ; 18200
        """;

        List<PontoCapacidade> pontos = GradeTabelaCargaService.importarLinhasTexto(textoColado);
        assertEquals(4, pontos.size());

        // 1. Ponto exato
        ResultadoCruzamento exato = GradeTabelaCargaService.consultarCapacidade(pontos, 32.0, 14.0);
        assertEquals(TipoCruzamento.EXATO, exato.tipo());
        assertNotNull(exato.pontoEncontrado());
        assertEquals(24500.0, exato.pontoEncontrado().getCapacidadeKg(), 0.01);

        // 2. Degrau conservador de raio (raio 13m -> usa degrau superior 14m = 24.500 kg)
        ResultadoCruzamento degrauRaio = GradeTabelaCargaService.consultarCapacidade(pontos, 32.0, 13.0);
        assertEquals(TipoCruzamento.DEGRAU_CONSERVADOR, degrauRaio.tipo());
        assertEquals(24500.0, degrauRaio.pontoEncontrado().getCapacidadeKg(), 0.01);

        // 3. Degrau conservador de lança + raio (lança 36m, raio 15m -> usa lança 40m, raio 16m = 18.200 kg)
        ResultadoCruzamento degrauAmbos = GradeTabelaCargaService.consultarCapacidade(pontos, 36.0, 15.0);
        assertEquals(TipoCruzamento.DEGRAU_CONSERVADOR, degrauAmbos.tipo());
        assertEquals(18200.0, degrauAmbos.pontoEncontrado().getCapacidadeKg(), 0.01);

        // 4. Fora da faixa de raio (lança 32m, raio 18m > 14m max na lança 32m)
        ResultadoCruzamento foraRaio = GradeTabelaCargaService.consultarCapacidade(pontos, 32.0, 18.0);
        assertEquals(TipoCruzamento.FORA_DA_FAIXA, foraRaio.tipo());
        assertNull(foraRaio.pontoEncontrado());

        // 5. Serialização e desserialização JSON
        String json = GradeTabelaCargaService.serializar(pontos);
        List<PontoCapacidade> lidos = GradeTabelaCargaService.desserializar(json);
        assertEquals(4, lidos.size());
        assertEquals(28500.0, lidos.get(0).getCapacidadeKg(), 0.01);
    }
}
