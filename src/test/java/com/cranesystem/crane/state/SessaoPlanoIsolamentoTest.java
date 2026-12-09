package com.cranesystem.crane.state;

import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import org.junit.Test;

import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.dto.SessaoPlanoDTO;

public class SessaoPlanoIsolamentoTest {

    @Test
    public void pausarERetomarVisualizacaoPreservaEstadoIsoladoDeCadaSessao() {
        ContextoApp ctx = ContextoApp.getInstancia();
        ctx.limparInstancia();
        ctx.setSessaoPlano(null);

        try {
            SessaoPlanoDTO sessaoEdicao = new SessaoPlanoDTO();
            sessaoEdicao.setCaminhoTelaAtual("planos/TelaMomentoCargaPlano.fxml");
            sessaoEdicao.setImagemTabelaOverride(true);
            sessaoEdicao.setRestricaoViolada("chk_config_momento");
            sessaoEdicao.setCamposVaziosMomen(true);

            ctx.setSessaoPlano(sessaoEdicao);
            assertEquals("planos/TelaMomentoCargaPlano.fxml", ctx.getCaminhoTelaPlanoAtual());

            // Abre outro plano em modo visualização (pausando a sessão ativa)
            SessaoPlanoDTO sessaoVisualizacao = new SessaoPlanoDTO();
            ctx.iniciarVisualizacao(sessaoVisualizacao);

            assertTrue(ctx.isModoVisualizacao());
            assertEquals(SessaoPlanoDTO.TELA_PADRAO, ctx.getCaminhoTelaPlanoAtual());
            assertFalse(ctx.getSessaoPlano().isImagemTabelaOverride());
            assertNull(ctx.getSessaoPlano().getRestricaoViolada());

            // Navega na sessão de visualização sem contaminar a sessão em pausa
            ctx.setCaminhoTelaPlanoAtual("planos/TelaVistasPlano.fxml");
            assertEquals("planos/TelaVistasPlano.fxml", sessaoVisualizacao.getCaminhoTelaAtual());
            assertEquals("planos/TelaMomentoCargaPlano.fxml", sessaoEdicao.getCaminhoTelaAtual());

            // Ao encerrar a visualização, a sessão anterior retorna exatamente onde estava
            ctx.finalizarVisualizacao();
            assertFalse(ctx.isModoVisualizacao());
            assertSame(sessaoEdicao, ctx.getSessaoPlano());
            assertEquals("planos/TelaMomentoCargaPlano.fxml", ctx.getCaminhoTelaPlanoAtual());
            assertTrue(ctx.getSessaoPlano().isImagemTabelaOverride());
            assertEquals("chk_config_momento", ctx.getSessaoPlano().getRestricaoViolada());
            assertTrue(ctx.getSessaoPlano().isCamposVaziosMomen());

            // Limpar flags de validação não deve apagar overrides de imagem
            sessaoEdicao.limparFlagsValidacao();
            assertFalse(sessaoEdicao.isCamposVaziosMomen());
            assertTrue(sessaoEdicao.isImagemTabelaOverride());
        } finally {
            ctx.limparInstancia();
            ctx.setSessaoPlano(null);
        }
    }

    @Test
    public void menuElaborarPlanoControllerNaoPossuiCamposPublicosEstaticosMutaveis() {
        for (Field f : MenuElaborarPlanoController.class.getDeclaredFields()) {
            int mod = f.getModifiers();
            if (Modifier.isPublic(mod) && Modifier.isStatic(mod)) {
                assertTrue(
                    "Campo público estático mutável não permitido em MenuElaborarPlanoController: " + f.getName(),
                    Modifier.isFinal(mod)
                );
            }
        }
    }
}
