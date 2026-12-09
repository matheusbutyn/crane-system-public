package com.cranesystem.crane.services.pdf;

import static org.junit.Assert.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.entity.TipoSoloEntity;
import com.cranesystem.crane.model.TextosPadrao;
import com.cranesystem.crane.services.GeradorPDF;
import com.cranesystem.crane.services.pdf.PlanoPdfContexto.ImagensPdfBytes;
import com.cranesystem.crane.services.pdf.PlanoPdfContexto.ItemCatalogoEquipamento;

public class PlanoPdfMapperTest {

    @Test
    public void mapeiaDadosCompletosERenderizaPdfSemBancoDeDadosNemJavaFX() throws Exception {
        SessaoPlanoDTO sessao = new SessaoPlanoDTO();
        PlanoRiggingEntity plano = sessao.getPlano();
        plano.setSiglaPlano("PR-2026-900");
        plano.setSiglaForm("FRL-SEG-001");
        plano.setRevisaoInt(2);
        plano.setRevisaoExt(1);
        plano.setDescObjeto("IÇAMENTO DE TRANSFORMADOR <TR-01> & PAINEL");
        plano.setDescMargObjeto("TRANSFORMADOR TR-01");
        plano.setLocal("SUBESTAÇÃO NORTE");
        plano.setDescCarga("TRANSFORMADOR 138kV");
        plano.setPesoCarga(18000.0);
        plano.setQtdCarga(1);
        plano.setQtdPtsPega(4);
        plano.setCompEslinga(6.0);
        plano.setCatetoAdjB(3.0);
        plano.setCatetoAdjC(4.0);
        plano.setCodTipoSolo(2);
        plano.setResisSolo(2.5);

        ConfiguracaoPlanoEntity cfg = sessao.getConfiguracao();
        cfg.setMomentoMax(25000.0);
        cfg.setCompLanca(32.0);
        cfg.setLancaAnguloMin(45.0);
        cfg.setLancaAnguloMax(72.0);
        cfg.setRaioOpMax(14.0);
        cfg.setTambor("Principal");
        cfg.setAberturaSapatas("100% Abertas");
        cfg.setGiroQuadIni("Frontal");
        cfg.setGiroQuadFin("Lateral");
        cfg.setVentoMax(36.0);
        cfg.setQtdSapatas(4);
        cfg.setSapatasMedLongit(7.2);
        cfg.setSapatasMedLateral(7.0);

        PlanoEquipamentoEntity eqMoitao = new PlanoEquipamentoEntity();
        eqMoitao.setCodEquip(10);
        eqMoitao.setQtd(1);
        eqMoitao.setPesoAtribuido(650.0);
        eqMoitao.setCompoeIcamento(true);
        eqMoitao.setCompoeLevantTotal(true);

        PlanoEquipamentoEntity eqEslinga = new PlanoEquipamentoEntity();
        eqEslinga.setCodEquip(20);
        eqEslinga.setQtd(4);
        eqEslinga.setPesoAtribuido(87.5);
        eqEslinga.setCompoeIcamento(true);
        eqEslinga.setCompoeMassaEslinga(true);
        eqEslinga.setCompoeLevantTotal(true);

        sessao.setEquipamentosPlano(List.of(eqMoitao, eqEslinga));

        GuindasteEntity guindaste = new GuindasteEntity();
        guindaste.setModelo("LTM 1100");
        guindaste.setDescricao("GUINDASTE RODOVIÁRIO 100T");
        guindaste.setPeso(48000.0);
        guindaste.setCapacMax(100000.0);
        guindaste.setAlturaCapacMax(12.0);
        guindaste.setLancaMax(52.0);
        guindaste.setSapataLong(7.2);
        guindaste.setSapataLater(7.0);

        Map<Integer, ItemCatalogoEquipamento> catalogo = Map.of(
            10, new ItemCatalogoEquipamento("MOITÃO", "MOITÃO 3 POLIAS 60T"),
            20, new ItemCatalogoEquipamento("ESLINGA", "CABO DE AÇO 1 POL")
        );

        List<TipoSoloEntity> solos = List.of(
            new TipoSoloEntity(1, "ARGILA MOLE", 0.5, 1.0, true),
            new TipoSoloEntity(2, "AREIA COMPACTA", 2.0, 3.0, true)
        );

        TextosPadrao textos = new TextosPadrao(
            List.of("a) Isolar toda a área de giro do guindaste."),
            List.of("Direitos reservados."),
            List.of("R = Raio operacional (m)"),
            List.of("Conferir nivelamento das sapatas.")
        );

        PlanoPdfContexto ctx = new PlanoPdfContexto(
            sessao,
            new SolicitanteEntity(1, "ENERGIA SUL S/A"),
            new ExecutorEntity(1, "LOCADORA DEMO LTDA", "Rua Industrial, 100", "12345678000199", "0033334444", "eng@exemplo.test", "exemplo.test", "logo.png", 1),
            new RiggerEntity(1, "CARLOS SILVA", "RIG-100", "00999990000", "carlos@exemplo.test", false),
            new EngenheiroEntity(1, "DRA. ANA COSTA", "CREA-PR 55443"),
            guindaste,
            "LIEBHERR",
            catalogo,
            solos,
            textos,
            LocalDate.of(2026, 11, 29),
            LocalTime.of(14, 30),
            ImagensPdfBytes.vazias()
        );

        Map<String, String> valores = PlanoPdfMapper.gerarMapaValores(ctx);
        assertEquals("PR-2026-900", valores.get("SIGLA_PLANO"));
        assertEquals("MOITÃO 3 POLIAS 60T", valores.get("MOITAO"));
        // Massa içada = 18.000 + 650 + (4 * 87,5 = 350) = 19.000,00 kg -> Limiar = 19.000 / 25.000 = 76,00 %
        assertEquals("19.000,00", valores.get("PESO_MASSA_ICADA"));
        assertEquals("76,00 %", valores.get("LIMIAR_SEGURANCA"));
        assertTrue(valores.get("CAIXA_TAMBOR_1").contains("marcado"));
        assertTrue(valores.get("CAIXA_SOLO_2").contains("marcado"));

        String html = PlanoPdfMapper.montarHtmlCompleto(ctx);
        // Caracteres especiais XML devem estar escapados no HTML final
        assertTrue(html.contains("IÇAMENTO DE TRANSFORMADOR &lt;TR-01&gt; &amp; PAINEL"));
        assertFalse("Nenhuma tag obrigatória mapeada deve sobrar crua", html.contains("{{SIGLA_PLANO}}"));

        File pdfTemp = Files.createTempFile("teste_plano_pdf_", ".pdf").toFile();
        try {
            GeradorPDF.gerarPDF(ctx, pdfTemp);
            assertTrue(pdfTemp.exists());
            assertTrue("PDF renderizado deve ter conteúdo válido", pdfTemp.length() > 1500);
            byte[] cabecalho = Files.readAllBytes(pdfTemp.toPath());
            String assinatura = new String(cabecalho, 0, 5, StandardCharsets.US_ASCII);
            assertEquals("%PDF-", assinatura);
        } finally {
            Files.deleteIfExists(pdfTemp.toPath());
        }
    }

    @Test
    public void suportaRascunhoParcialEmBrancoParaPreVisualizacaoSemNullPointerException() throws Exception {
        PlanoPdfContexto ctxVazio = new PlanoPdfContexto(
            new SessaoPlanoDTO(),
            null, null, null, null, null, null,
            null, null, null, null, null, null
        );
        Map<String, String> valores = PlanoPdfMapper.gerarMapaValores(ctxVazio);
        assertEquals("0,00 %", valores.get("LIMIAR_SEGURANCA"));
        String html = PlanoPdfMapper.montarHtmlCompleto(ctxVazio);
        assertNotNull(html);
        assertTrue(html.contains("data:image/png;base64,"));
    }
}
