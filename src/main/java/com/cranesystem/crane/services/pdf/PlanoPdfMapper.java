package com.cranesystem.crane.services.pdf;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
import com.cranesystem.crane.services.MotorCalculoPlanoRigging;
import com.cranesystem.crane.services.pdf.PlanoPdfContexto.ImagensPdfBytes;
import com.cranesystem.crane.services.pdf.PlanoPdfContexto.ItemCatalogoEquipamento;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;

/**
 * Mapeador puro (sem dependência de banco ou JavaFX) responsável por transformar
 * um {@link PlanoPdfContexto} no mapa de variáveis e no HTML final do relatório.
 */
public final class PlanoPdfMapper {

    public static final String PIXEL_TRANSPARENTE =
        "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=";

    private static final Pattern TAG_PATTERN = Pattern.compile("\\{\\{([A-Za-z0-9_]+)\\}\\}");

    private PlanoPdfMapper() {}

    public static String montarHtmlCompleto(PlanoPdfContexto ctx) throws IOException {
        Map<String, String> valores = gerarMapaValores(ctx);
        String template = carregarTemplatePadrao();
        return preencherTemplateHtml(template, valores);
    }

    public static String carregarTemplatePadrao() throws IOException {
        try (InputStream is = PlanoPdfMapper.class.getResourceAsStream("/templates/pdf/modelo_plano.html")) {
            if (is == null) {
                throw new FileNotFoundException("Template modelo_plano.html não encontrado em /templates/pdf/modelo_plano.html");
            }
            String htmlTemplate = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return htmlTemplate.startsWith("\uFEFF") ? htmlTemplate.substring(1) : htmlTemplate;
        }
    }

    public static Map<String, String> gerarMapaValores(PlanoPdfContexto ctx) {
        SessaoPlanoDTO sessao = ctx.sessao() != null ? ctx.sessao() : new SessaoPlanoDTO();
        PlanoRiggingEntity plano = sessao.getPlano() != null ? sessao.getPlano() : new PlanoRiggingEntity();
        ConfiguracaoPlanoEntity config = sessao.getConfiguracao() != null ? sessao.getConfiguracao() : new ConfiguracaoPlanoEntity();

        SolicitanteEntity solicitante = ctx.solicitante();
        String nomeSolicitante = (solicitante != null && solicitante.getNome() != null) ? solicitante.getNome() : "";

        ExecutorEntity executora = ctx.executora();
        String razaoExecutora = (executora != null && executora.getRazaoSocial() != null) ? executora.getRazaoSocial() : "";
        String cnpjExecutora = (executora != null && executora.getCnpj() != null) ? executora.getCnpj() : "";
        String endExecutora = (executora != null && executora.getEndereco() != null) ? executora.getEndereco() : "";
        String foneExecutora = (executora != null && executora.getFone() != null) ? executora.getFone() : "";
        String emailExecutora = (executora != null && executora.getEmail() != null) ? executora.getEmail() : "";

        RiggerEntity rigger = ctx.rigger();
        String nomeRigger = (rigger != null && rigger.getNome() != null) ? rigger.getNome() : "";
        String regRigger = (rigger != null && rigger.getRegistro() != null) ? rigger.getRegistro() : "";
        String foneRigger = (rigger != null && rigger.getFone() != null) ? rigger.getFone() : "";
        String emailRigger = (rigger != null && rigger.getEmail() != null) ? rigger.getEmail() : "";

        EngenheiroEntity eng = ctx.engenheiro();
        String nomeEngenheiro = (eng != null && eng.getNome() != null) ? eng.getNome() : "";
        String regEngenheiro = (eng != null && eng.getRegistro() != null) ? eng.getRegistro() : "";

        GuindasteEntity guindaste = ctx.guindaste();
        String descGuindaste = "";
        String caracGuindaste = "";
        double pesoGuindaste = 0.0;
        if (guindaste != null) {
            descGuindaste = guindaste.getDescricao() != null ? guindaste.getDescricao() : "";
            pesoGuindaste = guindaste.getPeso();
            String fabNome = ctx.nomeFabricanteGuindaste() != null ? ctx.nomeFabricanteGuindaste() : "";
            caracGuindaste = montarCaracteristicasGuindaste(guindaste, fabNome);
        }

        double contrapesoAdd = 0.0;
        String descricaoMoitao = "";
        double comprimentoCabo = 0.0;

        List<PlanoEquipamentoEntity> todosEquips = sessao.getEquipamentosPlano() != null
            ? sessao.getEquipamentosPlano()
            : Collections.emptyList();
        List<PlanoEquipamentoEntity> listaMassaTotal = new ArrayList<>();
        List<PlanoEquipamentoEntity> listaMassaIcada = new ArrayList<>();
        List<PlanoEquipamentoEntity> listaMassaEslinga = new ArrayList<>();

        Map<Integer, ItemCatalogoEquipamento> catalogo = ctx.catalogoEquipamentos();

        for (PlanoEquipamentoEntity eqPlano : todosEquips) {
            if (eqPlano.getCompoeLevantTotal()) listaMassaTotal.add(eqPlano);
            if (eqPlano.getCompoeIcamento()) listaMassaIcada.add(eqPlano);
            if (eqPlano.getCompoeMassaEslinga()) listaMassaEslinga.add(eqPlano);

            if (eqPlano.getCodEquip() != null) {
                ItemCatalogoEquipamento itemCat = catalogo.get(eqPlano.getCodEquip());
                if (itemCat != null && itemCat.tipoDescricao() != null) {
                    String tipoDesc = itemCat.tipoDescricao().toUpperCase(Locale.ROOT);
                    String descItem = itemCat.descricao() != null ? itemCat.descricao() : "";
                    int qtdInt = valorOuZero(eqPlano.getQtd());
                    double pesoItem = valorOuZero(eqPlano.getPesoAtribuido()) * qtdInt;
                    if (tipoDesc.contains("CONTRAPESO")) {
                        contrapesoAdd += pesoItem;
                    }
                    if (tipoDesc.contains("MOIT") || tipoDesc.contains("PATESCA")) {
                        descricaoMoitao = descItem;
                    }
                    if (tipoDesc.contains("CABO")) {
                        comprimentoCabo += qtdInt;
                    }
                }
            }
        }

        // Cálculos de sapatas e solo (com proteção para rascunhos parciais em pré-visualização)
        double capacidadeMax = valorOuZero(config.getMomentoMax());
        double raioMax = valorOuZero(config.getRaioOpMax());
        double aberturaLongit = valorOuZero(config.getSapatasMedLongit());
        double aberturaLateral = valorOuZero(config.getSapatasMedLateral());
        int qtdSapatas = (config.getQtdSapatas() != null && config.getQtdSapatas() > 0) ? config.getQtdSapatas() : 4;
        double cargaSapata = MotorCalculoPlanoRigging.calcularCargaNaSapata(
            capacidadeMax, raioMax, pesoGuindaste, aberturaLongit, aberturaLateral, qtdSapatas, contrapesoAdd
        );

        double resSolo = valorOuZero(plano.getResisSolo());
        double areaMatsM2 = resSolo > 0 ? MotorCalculoPlanoRigging.calcularAreaMats(cargaSapata, resSolo) : 0.0;
        double dimMatsCm = areaMatsM2 > 0 ? MotorCalculoPlanoRigging.calcularDimensaoMats(areaMatsM2) : 0.0;
        double areaMatsCm2 = areaMatsM2 * 10000.0;

        double catetoA = aberturaLateral / 2.0;
        double catetoB = aberturaLongit / 2.0;
        double hipotenusaSapata = Math.sqrt((catetoA * catetoA) + (catetoB * catetoB));

        // Cálculos de amarração e eslingas
        int qtdPtsPega = valorOuZero(plano.getQtdPtsPega());
        double medA = valorOuZero(plano.getCompEslinga());
        double medB = valorOuZero(plano.getCatetoAdjB());
        double medC = plano.getCatetoAdjC() != null
            ? plano.getCatetoAdjC()
            : valorOuZero(plano.getRaioEslinga());
        double medD = 0.0;
        double medE = 0.0;

        String aplicabilidadeUmaPega = "MODELO NÃO APLICÁVEL";
        String aplicabilidadeDuasPegas = "MODELO NÃO APLICÁVEL";
        String aplicabilidadeTresPegas = "MODELO NÃO APLICÁVEL";
        String aplicabilidadeQuatroPegas = "MODELO NÃO APLICÁVEL";
        String simboloKgUmaPega = "";
        String simboloKgDuasPegas = "";
        String simboloKgTresPegas = "";
        String simboloKgQuatroPegas = "";

        double pesoCargaUnit = valorOuZero(plano.getPesoCarga());
        int qtdCarga = valorOuZero(plano.getQtdCarga());
        double pesoTotalSobreEslinga = pesoCargaUnit * qtdCarga;
        for (PlanoEquipamentoEntity eq : listaMassaEslinga) {
            if (eq.getPesoAtribuido() != null && eq.getQtd() != null) {
                pesoTotalSobreEslinga += eq.getPesoAtribuido() * eq.getQtd();
            }
        }
        double pesoDuasPegas = pesoTotalSobreEslinga / 2.0;
        double pesoTresPegas = pesoTotalSobreEslinga / (qtdPtsPega >= 3 ? qtdPtsPega : 3.0);
        double pesoQuatroPegas = pesoTotalSobreEslinga / 4.0;

        Integer tensao1 = null;
        Integer tensao2 = null;
        Integer tensao3 = null;
        Integer tensao4 = null;

        String estiloLingada1 = "display: none;";
        String estiloLingada2 = "display: none;";
        String estiloLingada3 = "display: none;";
        String estiloLingada4 = "display: none;";

        if (qtdPtsPega == 1) {
            estiloLingada1 = "";
            aplicabilidadeUmaPega = "";
            simboloKgUmaPega = "KG";
            Double t = MotorCalculoPlanoRigging.calcularTensaoEslinga(1, medA, medB, medC, todosEquips, pesoCargaUnit, qtdCarga);
            tensao1 = (t != null) ? (int) Math.round(t) : null;
        } else if (qtdPtsPega == 2) {
            estiloLingada2 = "";
            if (medA > medB) {
                medD = Math.sqrt(medA * medA - medB * medB);
            }
            aplicabilidadeDuasPegas = "";
            simboloKgDuasPegas = "KG";
            Double t = MotorCalculoPlanoRigging.calcularTensaoEslinga(2, medA, medB, medC, todosEquips, pesoCargaUnit, qtdCarga);
            tensao2 = (t != null) ? (int) Math.round(t) : null;
        } else if (qtdPtsPega == 4) {
            estiloLingada4 = "";
            medE = Math.sqrt(medB * medB + medC * medC) / 2.0;
            if (medA > medE) medD = Math.sqrt(medA * medA - medE * medE);
            aplicabilidadeQuatroPegas = "";
            simboloKgQuatroPegas = "KG";
            Double t = MotorCalculoPlanoRigging.calcularTensaoEslinga(4, medA, medB, medC, todosEquips, pesoCargaUnit, qtdCarga);
            tensao4 = (t != null) ? (int) Math.round(t) : null;
        } else if (qtdPtsPega == 3 || qtdPtsPega >= 5) {
            estiloLingada3 = "";
            if (medA > medC) {
                medD = Math.sqrt(medA * medA - medC * medC);
            }
            aplicabilidadeTresPegas = "";
            simboloKgTresPegas = "KG";
            Double t = MotorCalculoPlanoRigging.calcularTensaoEslinga(qtdPtsPega, medA, medB, medC, todosEquips, pesoCargaUnit, qtdCarga);
            tensao3 = (t != null) ? (int) Math.round(t) : null;
        }

        double limiarSeguranca = MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(todosEquips, plano, capacidadeMax);

        String dataStr = ctx.dataGeracao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String horaStr = ctx.horaGeracao().format(DateTimeFormatter.ofPattern("HH:mm"));

        Map<String, String> mapaValores = new HashMap<>();

        // Identificação e cabeçalho/rodapé
        mapaValores.put("SIGLA_PLANO", plano.getSiglaPlano() != null ? plano.getSiglaPlano() : "");
        mapaValores.put("REVISAO_INT", ConversorNumericoUtils.formatarIntParaBr(plano.getRevisaoInt()));
        mapaValores.put("SIGLA_FORM", plano.getSiglaForm() != null ? plano.getSiglaForm() : "");
        mapaValores.put("REVISAO_EXT", ConversorNumericoUtils.formatarIntParaBr(plano.getRevisaoExt()));
        mapaValores.put("DESCRICAO_MARGEM_OBJ", plano.getDescMargObjeto() != null ? plano.getDescMargObjeto() : "");
        mapaValores.put("LOCAL_PLANO", plano.getLocal() != null ? plano.getLocal() : "");
        mapaValores.put("DESCRICAO_OBJETO", plano.getDescObjeto() != null ? plano.getDescObjeto() : "");
        mapaValores.put("NOME_SOLICITANTE", nomeSolicitante);
        mapaValores.put("RAZAO_SOCIAL_EXECUTORA", razaoExecutora);
        mapaValores.put("CNPJ_EXECUTORA", FormatadorTextoUtils.formatarParaCNPJ(cnpjExecutora));
        mapaValores.put("ENDERECO_EXECUTORA", endExecutora);
        mapaValores.put("FONE_EXECUTORA", FormatadorTextoUtils.formatarParaNumeroTelefone(foneExecutora));
        mapaValores.put("EMAIL_EXECUTORA", emailExecutora);
        mapaValores.put("NOME_RIGGER", nomeRigger);
        mapaValores.put("NOME_RIGGER_TITLE_CASE", FormatadorTextoUtils.formatarParaTitleCase(nomeRigger));
        mapaValores.put("REGISTRO_RIGGER", regRigger);
        mapaValores.put("FONE_RIGGER", FormatadorTextoUtils.formatarParaNumeroTelefone(foneRigger));
        mapaValores.put("EMAIL_RIGGER", emailRigger);
        mapaValores.put("NOME_ENGENHEIRO", nomeEngenheiro);
        mapaValores.put("REGISTRO_ENGENHEIRO", regEngenheiro);
        mapaValores.put("DATA", dataStr);
        mapaValores.put("HORA", horaStr);

        // Guindaste e parâmetros de trabalho
        mapaValores.put("DESCRICAO_GUINDASTE", descGuindaste);
        mapaValores.put("CARACTERISTICAS_GUINDASTE", escapeXml(caracGuindaste).replace("\n", "<br/>"));
        mapaValores.put("PESO_GUINDASTE", ConversorNumericoUtils.formatarDoubleParaBr(pesoGuindaste));
        mapaValores.put("TOTAL_GUINDASTE", ConversorNumericoUtils.formatarDoubleParaBr(pesoGuindaste));
        mapaValores.put("COMPRIMENTO_LANCA", ConversorNumericoUtils.formatarDoubleParaBr(config.getCompLanca()));
        mapaValores.put("ANGULO_MIN_LANCA", ConversorNumericoUtils.formatarDoubleParaBr(config.getLancaAnguloMin()));
        mapaValores.put("ANGULO_MAX_LANCA", ConversorNumericoUtils.formatarDoubleParaBr(config.getLancaAnguloMax()));
        mapaValores.put("COMPRIMENTO_JIB", config.getCompJib() != null ? ConversorNumericoUtils.formatarDoubleParaBr(config.getCompJib()) : "0,00");
        mapaValores.put("RAIO_MAXIMO", ConversorNumericoUtils.formatarDoubleParaBr(config.getRaioOpMax()));
        mapaValores.put("MOMENTO_MAXIMO", ConversorNumericoUtils.formatarDoubleParaBr(capacidadeMax));
        mapaValores.put("PERNAS_CABO", ConversorNumericoUtils.formatarIntParaBr(plano.getPernasCabo()));
        mapaValores.put("DIAMETRO_CABO", ConversorNumericoUtils.formatarDoubleParaBr(plano.getDiamCabo()));
        mapaValores.put("COMPRIMENTO_CABO", ConversorNumericoUtils.formatarDoubleParaBr(plano.getCompCabo() != null ? plano.getCompCabo() : comprimentoCabo));
        mapaValores.put("VENTO_MAXIMO_KM_H", ConversorNumericoUtils.formatarDoubleParaBr(config.getVentoMax()));
        mapaValores.put("VENTO_MAXIMO_M_S", config.getVentoMax() != null
            ? ConversorNumericoUtils.formatarDoubleParaBr(MotorCalculoPlanoRigging.converterParaMetrosPorSegundo(config.getVentoMax()))
            : "");
        mapaValores.put("QUADRANTE_INICIAL", config.getGiroQuadIni() != null ? config.getGiroQuadIni().toUpperCase() : "");
        mapaValores.put("QUADRANTE_FINAL", config.getGiroQuadFin() != null ? config.getGiroQuadFin().toUpperCase() : "");
        mapaValores.put("QTD_SAPATAS", ConversorNumericoUtils.formatarIntParaBr(qtdSapatas));
        mapaValores.put("MED_SAPATA_LONGIT", ConversorNumericoUtils.formatarDoubleParaBr(aberturaLongit));
        mapaValores.put("MED_SAPATA_LATER", ConversorNumericoUtils.formatarDoubleParaBr(aberturaLateral));
        mapaValores.put("CONTRAPESO_ADICIONAL", ConversorNumericoUtils.formatarDoubleParaBr(contrapesoAdd));
        mapaValores.put("MOITAO", descricaoMoitao);

        // Carga e amarração
        mapaValores.put("DESCRICAO_CARGA", plano.getDescCarga() != null ? plano.getDescCarga() : "");
        mapaValores.put("PESO_CARGA", ConversorNumericoUtils.formatarDoubleParaBr(plano.getPesoCarga()));
        mapaValores.put("QTD_CARGA", ConversorNumericoUtils.formatarIntParaBr(plano.getQtdCarga()));
        mapaValores.put("TOTAL_CARGA", ConversorNumericoUtils.formatarDoubleParaBr(pesoCargaUnit * qtdCarga));
        mapaValores.put("QTD_PONTOS_PEGA", ConversorNumericoUtils.formatarIntParaBr(qtdPtsPega));
        mapaValores.put("MEDIDA_A", ConversorNumericoUtils.formatarDoubleParaBr(medA));
        mapaValores.put("MEDIDA_B", ConversorNumericoUtils.formatarDoubleParaBr(medB));
        mapaValores.put("MEDIDA_C", ConversorNumericoUtils.formatarDoubleParaBr(medC));
        mapaValores.put("MEDIDA_D", ConversorNumericoUtils.formatarDoubleParaBr(medD));
        mapaValores.put("MEDIDA_E", ConversorNumericoUtils.formatarDoubleParaBr(medE));
        mapaValores.put("PESO_DUAS_PEGAS", ConversorNumericoUtils.formatarDoubleParaBr(pesoDuasPegas));
        mapaValores.put("PESO_TRES_PEGAS", ConversorNumericoUtils.formatarDoubleParaBr(pesoTresPegas));
        mapaValores.put("PESO_QUATRO_PEGAS", ConversorNumericoUtils.formatarDoubleParaBr(pesoQuatroPegas));
        mapaValores.put("TENSAO_ESLINGA_UMA_PEGA", ConversorNumericoUtils.formatarIntParaBr(tensao1));
        mapaValores.put("TENSAO_ESLINGA_DUAS_PEGAS", ConversorNumericoUtils.formatarIntParaBr(tensao2));
        mapaValores.put("TENSAO_ESLINGA_TRES_PEGAS", ConversorNumericoUtils.formatarIntParaBr(tensao3));
        mapaValores.put("TENSAO_ESLINGA_QUATRO_PEGAS", ConversorNumericoUtils.formatarIntParaBr(tensao4));
        mapaValores.put("APLICABILIDADE_UMA_PEGA", aplicabilidadeUmaPega);
        mapaValores.put("APLICABILIDADE_DUAS_PEGAS", aplicabilidadeDuasPegas);
        mapaValores.put("APLICABILIDADE_TRES_PEGAS", aplicabilidadeTresPegas);
        mapaValores.put("APLICABILIDADE_QUATRO_PEGAS", aplicabilidadeQuatroPegas);
        mapaValores.put("SIMBOLO_KG_UMA_PEGA", simboloKgUmaPega);
        mapaValores.put("SIMBOLO_KG_DUAS_PEGAS", simboloKgDuasPegas);
        mapaValores.put("SIMBOLO_KG_TRES_PEGAS", simboloKgTresPegas);
        mapaValores.put("ESTILO_LINGADA_1_PEGA", estiloLingada1);
        mapaValores.put("ESTILO_LINGADA_2_PEGAS", estiloLingada2);
        mapaValores.put("ESTILO_LINGADA_3_PEGAS", estiloLingada3);
        mapaValores.put("ESTILO_LINGADA_4_PEGAS", estiloLingada4);
        mapaValores.put("SIMBOLO_KG_QUATRO_PEGAS", simboloKgQuatroPegas);
        mapaValores.put("LIMIAR_SEGURANCA", ConversorNumericoUtils.formatarDoubleParaBr(limiarSeguranca) + " %");
        mapaValores.put("IMAGEM_MEDIDOR_LIMIAR", PdfGraficoHelper.gerarImagemMedidorLimiar(limiarSeguranca));

        // Solo e mats
        mapaValores.put("SAPATA_CATETO_A", ConversorNumericoUtils.formatarDoubleParaBr(catetoA));
        mapaValores.put("SAPATA_CATETO_B", ConversorNumericoUtils.formatarDoubleParaBr(catetoB));
        mapaValores.put("SAPATA_HIPOTENUSA", ConversorNumericoUtils.formatarDoubleParaBr(hipotenusaSapata));
        mapaValores.put("CARGA_SAPATA", ConversorNumericoUtils.formatarDoubleParaBr(cargaSapata));
        mapaValores.put("RESISTENCIA_SOLO", ConversorNumericoUtils.formatarDoubleParaBr(resSolo));
        mapaValores.put("AREA_MATS_M2", ConversorNumericoUtils.formatarDoubleParaBr(areaMatsM2));
        mapaValores.put("AREA_MATS_CM2", ConversorNumericoUtils.formatarDoubleParaBr(areaMatsCm2));
        mapaValores.put("DIMENSAO_MATS", ConversorNumericoUtils.formatarDoubleParaBr(dimMatsCm));

        // Tabela massa total (até 8 itens)
        double totalMassaTotalCalculada = pesoGuindaste + (pesoCargaUnit * qtdCarga);
        for (int i = 1; i <= 8; i++) {
            if (i <= listaMassaTotal.size()) {
                PlanoEquipamentoEntity eqP = listaMassaTotal.get(i - 1);
                ItemCatalogoEquipamento itemCat = eqP.getCodEquip() != null ? catalogo.get(eqP.getCodEquip()) : null;
                String eqTipo = (itemCat != null && itemCat.tipoDescricao() != null) ? itemCat.tipoDescricao() : "";
                String eqDesc = (itemCat != null && itemCat.descricao() != null) ? itemCat.descricao() : "";
                double pUnit = valorOuZero(eqP.getPesoAtribuido());
                int qtdEq = valorOuZero(eqP.getQtd());
                double subTot = pUnit * qtdEq;
                totalMassaTotalCalculada += subTot;
                mapaValores.put("EQ_" + i + "_MASSA_TOTAL", eqTipo);
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_TOTAL", eqDesc);
                mapaValores.put("QTD_EQ_" + i + "_MASSA_TOTAL", ConversorNumericoUtils.formatarIntParaBr(eqP.getQtd()));
                mapaValores.put("PESO_EQ_" + i + "_MASSA_TOTAL", ConversorNumericoUtils.formatarDoubleParaBr(pUnit));
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_TOTAL", ConversorNumericoUtils.formatarDoubleParaBr(subTot));
            } else {
                mapaValores.put("EQ_" + i + "_MASSA_TOTAL", "");
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_TOTAL", "");
                mapaValores.put("QTD_EQ_" + i + "_MASSA_TOTAL", "");
                mapaValores.put("PESO_EQ_" + i + "_MASSA_TOTAL", "");
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_TOTAL", "");
            }
        }
        mapaValores.put("PESO_MASSA_TOTAL", ConversorNumericoUtils.formatarDoubleParaBr(totalMassaTotalCalculada));

        // Tabela massa içada (até 7 itens)
        double totalMassaIcadaCalculada = pesoCargaUnit * qtdCarga;
        boolean dadosDoCaboEstaoPreenchidos = MotorCalculoPlanoRigging.dadosDoCaboPreenchidos(plano);
        int offsetCabo = dadosDoCaboEstaoPreenchidos ? 1 : 0;
        for (int i = 1; i <= 7; i++) {
            if (i == 1 && dadosDoCaboEstaoPreenchidos) {
                double pesoCabo = plano.getPesoPorCompCabo();
                double caboTotal = pesoCabo * plano.getCompCabo();
                totalMassaIcadaCalculada += caboTotal;
                mapaValores.put("EQ_" + i + "_MASSA_ICADA", "CABO DESENROLADO");
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_ICADA", plano.getDescCabo());
                mapaValores.put("QTD_EQ_" + i + "_MASSA_ICADA", ConversorNumericoUtils.formatarDoubleParaBr(plano.getCompCabo()));
                mapaValores.put("PESO_EQ_" + i + "_MASSA_ICADA", ConversorNumericoUtils.formatarDoubleParaBr(plano.getPesoPorCompCabo()));
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_ICADA", ConversorNumericoUtils.formatarDoubleParaBr(caboTotal));
            } else if ((i - 1 - offsetCabo) < listaMassaIcada.size()) {
                PlanoEquipamentoEntity eqP = listaMassaIcada.get(i - 1 - offsetCabo);
                ItemCatalogoEquipamento itemCat = eqP.getCodEquip() != null ? catalogo.get(eqP.getCodEquip()) : null;
                String eqTipo = (itemCat != null && itemCat.tipoDescricao() != null) ? itemCat.tipoDescricao() : "";
                String eqDesc = (itemCat != null && itemCat.descricao() != null) ? itemCat.descricao() : "";
                double pUnit = valorOuZero(eqP.getPesoAtribuido());
                int qtdEq = valorOuZero(eqP.getQtd());
                double subTot = pUnit * qtdEq;
                totalMassaIcadaCalculada += subTot;
                mapaValores.put("EQ_" + i + "_MASSA_ICADA", eqTipo);
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_ICADA", eqDesc);
                mapaValores.put("QTD_EQ_" + i + "_MASSA_ICADA", ConversorNumericoUtils.formatarIntParaBr(eqP.getQtd()));
                mapaValores.put("PESO_EQ_" + i + "_MASSA_ICADA", ConversorNumericoUtils.formatarDoubleParaBr(pUnit));
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_ICADA", ConversorNumericoUtils.formatarDoubleParaBr(subTot));
            } else {
                mapaValores.put("EQ_" + i + "_MASSA_ICADA", "");
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_ICADA", "");
                mapaValores.put("QTD_EQ_" + i + "_MASSA_ICADA", "");
                mapaValores.put("PESO_EQ_" + i + "_MASSA_ICADA", "");
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_ICADA", "");
            }
        }
        mapaValores.put("PESO_MASSA_ICADA", ConversorNumericoUtils.formatarDoubleParaBr(totalMassaIcadaCalculada));
        if (capacidadeMax > 0) {
            limiarSeguranca = (totalMassaIcadaCalculada / capacidadeMax) * 100.0;
            mapaValores.put("LIMIAR_SEGURANCA", ConversorNumericoUtils.formatarDoubleParaBr(limiarSeguranca) + " %");
            mapaValores.put("IMAGEM_MEDIDOR_LIMIAR", PdfGraficoHelper.gerarImagemMedidorLimiar(limiarSeguranca));
        }

        // Tabela massa eslinga (até 3 itens)
        double totalMassaEslingaCalculada = pesoCargaUnit * qtdCarga;
        for (int i = 1; i <= 3; i++) {
            if (i <= listaMassaEslinga.size()) {
                PlanoEquipamentoEntity eqP = listaMassaEslinga.get(i - 1);
                ItemCatalogoEquipamento itemCat = eqP.getCodEquip() != null ? catalogo.get(eqP.getCodEquip()) : null;
                String eqTipo = (itemCat != null && itemCat.tipoDescricao() != null) ? itemCat.tipoDescricao() : "";
                String eqDesc = (itemCat != null && itemCat.descricao() != null) ? itemCat.descricao() : "";
                double pUnit = valorOuZero(eqP.getPesoAtribuido());
                int qtdEq = valorOuZero(eqP.getQtd());
                double subTot = pUnit * qtdEq;
                totalMassaEslingaCalculada += subTot;
                mapaValores.put("EQ_" + i + "_MASSA_ESLINGA", eqTipo);
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_ESLINGA", eqDesc);
                mapaValores.put("QTD_EQ_" + i + "_MASSA_ESLINGA", ConversorNumericoUtils.formatarIntParaBr(eqP.getQtd()));
                mapaValores.put("PESO_EQ_" + i + "_MASSA_ESLINGA", ConversorNumericoUtils.formatarDoubleParaBr(pUnit));
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_ESLINGA", ConversorNumericoUtils.formatarDoubleParaBr(subTot));
            } else {
                mapaValores.put("EQ_" + i + "_MASSA_ESLINGA", "");
                mapaValores.put("DESCRICAO_EQ_" + i + "_MASSA_ESLINGA", "");
                mapaValores.put("QTD_EQ_" + i + "_MASSA_ESLINGA", "");
                mapaValores.put("PESO_EQ_" + i + "_MASSA_ESLINGA", "");
                mapaValores.put("TOTAL_EQ_" + i + "_MASSA_ESLINGA", "");
            }
        }
        mapaValores.put("PESO_MASSA_ESLINGA", ConversorNumericoUtils.formatarDoubleParaBr(totalMassaEslingaCalculada));

        // Checkboxes e tensões de solo
        String tamborSel = config.getTambor() != null ? config.getTambor().trim() : "";
        mapaValores.put("CAIXA_TAMBOR_1", formatarCaixa(tamborSel.equalsIgnoreCase("Principal")));
        mapaValores.put("CAIXA_TAMBOR_2", formatarCaixa(tamborSel.equalsIgnoreCase("Auxiliar")));
        mapaValores.put("CAIXA_TAMBOR_3", formatarCaixa(tamborSel.equalsIgnoreCase("Terciário") || tamborSel.equalsIgnoreCase("Terciario")));
        mapaValores.put("CAIXA_TAMBOR_4", formatarCaixa(tamborSel.equalsIgnoreCase("Outro")));

        String sapatasSel = config.getAberturaSapatas() != null ? config.getAberturaSapatas().trim() : "";
        mapaValores.put("CAIXA_SAPATA_1", formatarCaixa(sapatasSel.equalsIgnoreCase("Esteiras")));
        mapaValores.put("CAIXA_SAPATA_2", formatarCaixa(sapatasSel.equalsIgnoreCase("Fechadas")));
        mapaValores.put("CAIXA_SAPATA_3", formatarCaixa(sapatasSel.equalsIgnoreCase("50% Abertas")));
        mapaValores.put("CAIXA_SAPATA_4", formatarCaixa(sapatasSel.equalsIgnoreCase("100% Abertas")));

        Integer jibSel = config.getOffsetJib();
        mapaValores.put("CAIXA_JIB_1", formatarCaixa(jibSel != null && jibSel == 0));
        mapaValores.put("CAIXA_JIB_2", formatarCaixa(jibSel != null && jibSel == 15));
        mapaValores.put("CAIXA_JIB_3", formatarCaixa(jibSel != null && jibSel == 30));
        mapaValores.put("CAIXA_JIB_4", formatarCaixa(jibSel != null && jibSel == 45));

        List<TipoSoloEntity> listaSolos = new ArrayList<>(ctx.tiposSolo());
        listaSolos.sort(Comparator.comparingDouble((TipoSoloEntity s) -> s.getResisPadraoMin() != null ? s.getResisPadraoMin() : 0.0)
            .thenComparingDouble(s -> s.getResisPadraoMax() != null ? s.getResisPadraoMax() : 0.0)
            .thenComparing(s -> s.getDescricao() != null ? s.getDescricao() : "", String.CASE_INSENSITIVE_ORDER));

        Integer codSoloPlano = plano.getCodTipoSolo();
        for (int i = 1; i <= 15; i++) {
            if (i <= listaSolos.size()) {
                TipoSoloEntity sEntity = listaSolos.get(i - 1);
                String descricaoSolo = sEntity.getDescricao() != null ? sEntity.getDescricao() : "";
                boolean marcado = codSoloPlano != null && codSoloPlano.equals(sEntity.getCodTipoSolo());
                String tensaoSoloStr;
                if (sEntity.getResisPadraoMin() != null && sEntity.getResisPadraoMax() != null
                        && Double.compare(sEntity.getResisPadraoMin(), sEntity.getResisPadraoMax()) == 0) {
                    tensaoSoloStr = ConversorNumericoUtils.formatarDoubleParaBr(sEntity.getResisPadraoMin());
                } else {
                    tensaoSoloStr = ConversorNumericoUtils.formatarDoubleParaBr(sEntity.getResisPadraoMin())
                        + " A " + ConversorNumericoUtils.formatarDoubleParaBr(sEntity.getResisPadraoMax());
                }
                mapaValores.put("CAIXA_SOLO_" + i, formatarCaixa(marcado));
                mapaValores.put("DESCRICAO_SOLO_" + i, descricaoSolo);
                mapaValores.put("TENSAO_SOLO_" + i, tensaoSoloStr);
            } else {
                mapaValores.put("CAIXA_SOLO_" + i, "");
                mapaValores.put("DESCRICAO_SOLO_" + i, "");
                mapaValores.put("TENSAO_SOLO_" + i, "");
            }
        }

        // Textos de segurança e legendas (Páginas 8 e 9)
        TextosPadrao textos = ctx.textosPadrao();
        List<String> listaConsideracoes = textos != null ? textos.getConsideracoes() : null;
        List<String> listaDirAutorais = textos != null ? textos.getDirAutorais() : null;
        List<String> listaLegVariaveis = textos != null ? textos.getLegVariaveis() : null;
        List<String> listaLegObservacoes = textos != null ? textos.getLegObservacoes() : null;

        int linhasVisuaisSeg = contarLinhasVisuais(listaConsideracoes, 108);
        int numParagrafosSeg = listaConsideracoes != null ? listaConsideracoes.size() : 0;
        double alturaEstSeg = linhasVisuaisSeg * 4.2 + Math.max(0, numParagrafosSeg - 1) * 2.2;
        double marginSegMm = 2.2;
        String estiloDinamicoSeg = "";
        if (alturaEstSeg > 246.0) {
            double fatorSeg = Math.max(0.55, 246.0 / alturaEstSeg);
            marginSegMm = Math.max(0.5, 2.2 * fatorSeg);
            double fontSegPt = Math.max(6.8, 9.0 * Math.sqrt(fatorSeg));
            double lineSeg = Math.max(1.12, 1.32 * Math.sqrt(fatorSeg));
            estiloDinamicoSeg = String.format(Locale.US, "font-size: %.2fpt; line-height: %.2f;", fontSegPt, lineSeg);
        }

        int linhasVisLegEsq = contarLinhasVisuais(listaLegVariaveis, 46);
        int linhasVisLegDir = contarLinhasVisuais(listaLegObservacoes, 56);
        int linhasVisLeg = Math.max(linhasVisLegEsq, linhasVisLegDir);
        int numParLeg = Math.max(
            listaLegVariaveis != null ? listaLegVariaveis.size() : 0,
            listaLegObservacoes != null ? listaLegObservacoes.size() : 0
        );
        int linhasVisAut = contarLinhasVisuais(listaDirAutorais, 112);
        int numParAut = listaDirAutorais != null ? listaDirAutorais.size() : 0;

        double alturaTextoP9 = (linhasVisLeg + linhasVisAut) * 4.0
            + Math.max(0, numParLeg - 1) * 1.0
            + Math.max(0, numParAut - 1) * 1.0;
        double espacoMaxTextoP9 = sessao.getExibirCabecalhoERodape() ? 140.0 : 175.0;
        double marginP9Mm = 1.0;
        String estiloDinamicoLeg = "";
        String estiloDinamicoAut = "";
        String estiloDinamicoAssin = "";

        if (alturaTextoP9 > espacoMaxTextoP9 - 11.0) {
            double excesso = alturaTextoP9 - (espacoMaxTextoP9 - 11.0);
            double marginTopAssin = Math.max(3.0, 15.0 - excesso);
            estiloDinamicoAssin = String.format(Locale.US, "margin-top: %.1fmm; margin-bottom: 2mm;", marginTopAssin);
            double limiteComAssinCompacta = espacoMaxTextoP9 + (15.0 - marginTopAssin);
            if (alturaTextoP9 > limiteComAssinCompacta) {
                double fatorP9 = Math.max(0.55, limiteComAssinCompacta / alturaTextoP9);
                marginP9Mm = Math.max(0.3, 1.0 * fatorP9);
                double fontLegPt = Math.max(6.8, 9.0 * Math.sqrt(fatorP9));
                double fontAutPt = Math.max(6.5, 8.5 * Math.sqrt(fatorP9));
                double lineP9 = Math.max(1.10, 1.30 * Math.sqrt(fatorP9));
                estiloDinamicoLeg = String.format(Locale.US, "font-size: %.2fpt; line-height: %.2f;", fontLegPt, lineP9);
                estiloDinamicoAut = String.format(Locale.US, "font-size: %.2fpt; line-height: %.2f;", fontAutPt, lineP9);
            }
        }

        mapaValores.put("CONSIDERACOES_GERAIS_DE_SEGURANCA", formatarLinhasHtml(listaConsideracoes, marginSegMm));
        mapaValores.put("DIREITOS_AUTORAIS", formatarLinhasHtml(listaDirAutorais, marginP9Mm));
        mapaValores.put("LEGENDAS_ESQUERDA", formatarLinhasHtml(listaLegVariaveis, marginP9Mm));
        mapaValores.put("LEGENDAS_DIREITA", formatarLinhasHtml(listaLegObservacoes, marginP9Mm));
        mapaValores.put("ESTILO_DINAMICO_SEGURANCA", estiloDinamicoSeg);
        mapaValores.put("ESTILO_DINAMICO_LEGENDAS", estiloDinamicoLeg);
        mapaValores.put("ESTILO_DINAMICO_AUTORAIS", estiloDinamicoAut);
        mapaValores.put("ESTILO_DINAMICO_ASSINATURAS", estiloDinamicoAssin);

        // Visibilidade de cabeçalho e rodapé
        if (!sessao.getExibirCabecalhoERodape()) {
            mapaValores.put("ESTILO_CABECALHO_EMPRESA", "display: none;");
            mapaValores.put("ESTILO_RODAPE_EMPRESA", "display: none;");
        } else {
            mapaValores.put("ESTILO_CABECALHO_EMPRESA", "");
            mapaValores.put("ESTILO_RODAPE_EMPRESA", "");
        }
        mapaValores.put("ESTILO_CABECALHO", "");
        mapaValores.put("ESTILO_RODAPE", "");

        // Imagens Base64 / Data-URI
        ImagensPdfBytes imgs = ctx.imagens();
        mapaValores.put("IMAGEM_EXECUTORA_SRC", (imgs.bytesEmpresaExecutora() != null && sessao.getExibirCabecalhoERodape())
            ? paraDataUriPng(imgs.bytesEmpresaExecutora())
            : (!sessao.getExibirCabecalhoERodape() ? PIXEL_TRANSPARENTE : "assets/logo_padrao.png"));
        mapaValores.put("IMAGEM_GUINDASTE_SRC", paraDataUriOuTransparente(imgs.bytesGuindaste()));
        mapaValores.put("IMAGEM_TABELA_SRC", paraDataUriOuTransparente(imgs.bytesTabela()));
        mapaValores.put("IMAGEM_AEREA_SRC", paraDataUriOuTransparente(imgs.bytesAerea()));
        mapaValores.put("IMAGEM_LATERAL_SRC", paraDataUriOuTransparente(imgs.bytesLateral()));
        mapaValores.put("IMAGEM_FRONTAL_SRC", paraDataUriOuTransparente(imgs.bytesFrontal()));
        mapaValores.put("IMAGEM_3D_SRC", paraDataUriOuTransparente(imgs.bytes3D()));
        mapaValores.put("IMAGEM_ASSINATURA_RIGGER_SRC", paraDataUriOuTransparente(imgs.bytesAssinaturaRigger()));
        mapaValores.put("IMAGEM_ASSINATURA_ENGENHEIRO_SRC", paraDataUriOuTransparente(imgs.bytesAssinaturaEngenheiro()));

        // Rótulos verticais de 90 graus
        mapaValores.put("IMAGEM_ROT_EQUIPAMENTO", PdfGraficoHelper.gerarImagemTextoVertical("1.1. EQUIPAMENTO UTILIZADO", 6, 46, 7.2f));
        mapaValores.put("IMAGEM_ROT_CARACTERISTICAS", PdfGraficoHelper.gerarImagemTextoVertical("1.2. CARACTERÍSTICAS TÉCNICAS", 6, 46, 7.2f));
        mapaValores.put("IMAGEM_ROT_TIPOLOGIA_SOLO", PdfGraficoHelper.gerarImagemTextoVertical("TIPOLOGIA DO SOLO (BÉTON KALENDER 1962)", 6, 65, 6.5f));
        mapaValores.put("IMAGEM_ROT_FORMULAS_SOLO", PdfGraficoHelper.gerarImagemTextoVertical("FÓRMULAS/FONTES", 6, 46, 7.2f));

        return mapaValores;
    }

    public static String preencherTemplateHtml(String xmlContent, Map<String, String> values) {
        Matcher matcher = TAG_PATTERN.matcher(xmlContent);
        StringBuilder sb = new StringBuilder(xmlContent.length());
        while (matcher.find()) {
            String tag = matcher.group(1);
            String val = values.get(tag);
            if (val != null) {
                String replacement = ehTagHtmlPreFormatada(tag) ? val : escapeXml(val);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            } else {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static boolean ehTagHtmlPreFormatada(String tag) {
        return tag.startsWith("CAIXA_")
            || tag.equals("CARACTERISTICAS_GUINDASTE")
            || tag.equals("CONSIDERACOES_GERAIS_DE_SEGURANCA")
            || tag.equals("DIREITOS_AUTORAIS")
            || tag.equals("LEGENDAS_ESQUERDA")
            || tag.equals("LEGENDAS_DIREITA")
            || tag.startsWith("ESTILO_")
            || tag.startsWith("IMAGEM_");
    }

    public static String montarCaracteristicasGuindaste(GuindasteEntity guindaste, String fabNome) {
        StringBuilder sb = new StringBuilder();
        sb.append("FABRICANTE: ").append(fabNome != null ? fabNome : "").append("\n")
          .append("MODELO: ").append(guindaste.getModelo() != null ? guindaste.getModelo() : "").append("\n")
          .append("CAPACIDADE MÁXIMA DE ELEVAÇÃO: ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCapacMax()))
          .append(" KG A ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getAlturaCapacMax())).append(" M\n")
          .append("COMPRIMENTO DA LANÇA: ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getLancaMax())).append(" METROS\n")
          .append("ABERTURA SAPATAS: ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLong())).append(" M (LONGIT) X ")
          .append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLater())).append(" M (LATER)\n")
          .append("PESO: ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getPeso())).append(" KG\n");

        if (guindaste.getRaioMin() != null && guindaste.getRaioMax() != null) {
            sb.append("RAIO MÍNIMO/MÁXIMO: ")
              .append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getRaioMin()))
              .append("/")
              .append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getRaioMax()))
              .append("M\n");
        }
        if (guindaste.getJibMax() != null) {
            sb.append("COMPRIMENTO DA JIB: ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getJibMax())).append(" METROS\n");
        }
        if (guindaste.getCpTotal() != null) {
            sb.append("CONTRAPESO TOTAL: ").append(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCpTotal())).append(" KG\n");
        }
        if (guindaste.getDescAdic() != null && !guindaste.getDescAdic().trim().isEmpty()) {
            String descFormatada = formatarDescricoesAdicionais(guindaste.getDescAdic());
            if (!descFormatada.isEmpty()) {
                sb.append(descFormatada);
            }
        }
        return sb.toString();
    }

    public static String formatarDescricoesAdicionais(String descricaoAdicional) {
        if (descricaoAdicional == null || descricaoAdicional.trim().isEmpty()) {
            return "";
        }
        StringBuilder textoFormatado = new StringBuilder();
        String[] linhas = descricaoAdicional.split("~");
        for (String linha : linhas) {
            String[] partes = linha.split("\\|");
            String categoria = partes.length > 0 ? partes[0].trim() : "Sem Categoria";
            String descricao = partes.length > 1 ? partes[1].trim() : "Sem Descrição";
            textoFormatado.append(categoria).append(": ").append(descricao).append("\n");
        }
        return textoFormatado.toString();
    }

    private static String paraDataUriPng(byte[] bytes) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private static String paraDataUriOuTransparente(byte[] bytes) {
        return (bytes != null && bytes.length > 0) ? paraDataUriPng(bytes) : PIXEL_TRANSPARENTE;
    }

    private static String formatarCaixa(boolean marcado) {
        return marcado ? "<span class=\"chk marcado\"></span>" : "<span class=\"chk desmarcado\"></span>";
    }

    private static int contarLinhasVisuais(List<String> linhas, int charsPorLinha) {
        if (linhas == null || linhas.isEmpty()) return 0;
        int total = 0;
        for (String s : linhas) {
            if (s == null || s.isEmpty()) {
                total += 1;
            } else {
                total += Math.max(1, (int) Math.ceil((double) s.length() / charsPorLinha));
            }
        }
        return total;
    }

    private static String formatarLinhasHtml(List<String> linhas, double marginBottomMm) {
        if (linhas == null || linhas.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < linhas.size(); i++) {
            String linha = escapeXml(linhas.get(i));
            if (linha.matches("^[A-Za-z0-9]\\).*")) {
                int pos = linha.indexOf(')');
                linha = "<strong>" + linha.substring(0, pos + 1) + "</strong>" + linha.substring(pos + 1);
            }
            String estiloMargin = (i < linhas.size() - 1)
                ? String.format(Locale.US, " style=\"margin-bottom: %.2fmm;\"", marginBottomMm)
                : " style=\"margin-bottom: 0;\"";
            sb.append("<div class=\"linha-texto\"").append(estiloMargin).append(">").append(linha).append("</div>");
        }
        return sb.toString();
    }

    public static String escapeXml(String str) {
        if (str == null) return "";
        StringBuilder sb = new StringBuilder(str.length() + 16);
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&apos;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static double valorOuZero(Double d) {
        return d != null ? d : 0.0;
    }

    private static int valorOuZero(Integer i) {
        return i != null ? i : 0;
    }
}
