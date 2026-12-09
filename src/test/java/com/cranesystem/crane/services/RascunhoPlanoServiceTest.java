package com.cranesystem.crane.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;

public class RascunhoPlanoServiceTest {

    private static final Path PASTA_TESTE = Paths.get("target", "test-rascunhos");

    @Before
    public void setup() {
        RascunhoPlanoService.setPastaBaseCustomizada(PASTA_TESTE);
        RascunhoPlanoService.limparRascunho();
    }

    @After
    public void tearDown() {
        RascunhoPlanoService.limparRascunho();
        RascunhoPlanoService.setPastaBaseCustomizada(null);
    }

    @Test
    public void cicloVidaRascunho_salvarRecuperarLimpar_funcionaCorretamente() {
        assertFalse(RascunhoPlanoService.existeRascunho());

        SessaoPlanoDTO sessaoOriginal = new SessaoPlanoDTO();
        PlanoRiggingEntity plano = new PlanoRiggingEntity();
        plano.setSiglaPlano("PR-TESTE");
        plano.setDescObjeto("Transformador Industrial 50t");
        plano.setPesoCarga(50000.0);
        sessaoOriginal.setPlano(plano);

        ConfiguracaoPlanoEntity config = new ConfiguracaoPlanoEntity();
        config.setCompLanca(45.5);
        config.setMomentoMax(120.0);
        sessaoOriginal.setConfiguracao(config);

        List<PlanoEquipamentoEntity> equips = new ArrayList<>();
        PlanoEquipamentoEntity eq1 = new PlanoEquipamentoEntity();
        eq1.setQtd(2);
        eq1.setPesoAtribuido(150.0);
        equips.add(eq1);
        sessaoOriginal.setEquipamentosPlano(equips);

        boolean salvou = RascunhoPlanoService.salvarRascunho(sessaoOriginal, "planos/TelaGuindastePlano.fxml");
        assertTrue(salvou);
        assertTrue(RascunhoPlanoService.existeRascunho());

        assertEquals("planos/TelaGuindastePlano.fxml", RascunhoPlanoService.obterTelaSalva());
        assertNotNull(RascunhoPlanoService.obterDataHoraRascunho());
        assertTrue(RascunhoPlanoService.obterDescricaoRascunho().contains("PR-TESTE"));

        SessaoPlanoDTO recuperada = RascunhoPlanoService.carregarRascunho();
        assertNotNull(recuperada);
        assertEquals("PR-TESTE", recuperada.getPlano().getSiglaPlano());
        assertEquals("Transformador Industrial 50t", recuperada.getPlano().getDescObjeto());
        assertEquals(Double.valueOf(50000.0), recuperada.getPlano().getPesoCarga());
        assertEquals(Double.valueOf(45.5), recuperada.getConfiguracao().getCompLanca());
        assertEquals(1, recuperada.getEquipamentosPlano().size());
        assertEquals(Integer.valueOf(2), recuperada.getEquipamentosPlano().get(0).getQtd());

        RascunhoPlanoService.limparRascunho();
        assertFalse(RascunhoPlanoService.existeRascunho());
    }

    @Test
    public void multiplosRascunhos_salvarListarExcluirIndividual_mantemDemaisIntactos() {
        SessaoPlanoDTO sessao1 = new SessaoPlanoDTO();
        PlanoRiggingEntity p1 = new PlanoRiggingEntity();
        p1.setSiglaPlano("PRG.2026.010");
        p1.setDescObjeto("Gerador 30t");
        sessao1.setPlano(p1);

        SessaoPlanoDTO sessao2 = new SessaoPlanoDTO();
        PlanoRiggingEntity p2 = new PlanoRiggingEntity();
        p2.setSiglaPlano("PRG.2026.020");
        p2.setDescObjeto("Caldeira 80t");
        sessao2.setPlano(p2);

        assertTrue(RascunhoPlanoService.salvarRascunho(sessao1, "planos/TelaIdentificacaoPlano.fxml"));
        assertTrue(RascunhoPlanoService.salvarRascunho(sessao2, "planos/TelaMomentoCargaPlano.fxml"));

        assertNotNull(sessao1.getIdRascunho());
        assertNotNull(sessao2.getIdRascunho());
        assertEquals(2, RascunhoPlanoService.listarRascunhos().size());

        SessaoPlanoDTO rec1 = RascunhoPlanoService.carregarRascunho(sessao1.getIdRascunho());
        SessaoPlanoDTO rec2 = RascunhoPlanoService.carregarRascunho(sessao2.getIdRascunho());
        assertEquals("PRG.2026.010", rec1.getPlano().getSiglaPlano());
        assertEquals("PRG.2026.020", rec2.getPlano().getSiglaPlano());
        assertEquals("planos/TelaMomentoCargaPlano.fxml", RascunhoPlanoService.obterTelaSalva(sessao2.getIdRascunho()));

        RascunhoPlanoService.excluirRascunhoDaSessao(sessao1);
        assertEquals(1, RascunhoPlanoService.listarRascunhos().size());
        assertEquals("PRG.2026.020", RascunhoPlanoService.carregarRascunho().getPlano().getSiglaPlano());
    }
}
