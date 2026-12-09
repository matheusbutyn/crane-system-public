package com.cranesystem.crane.controller.planos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.dao.TipoSoloDAO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.entity.TipoSoloEntity;
import com.cranesystem.crane.services.RascunhoPlanoService;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.ContextoApp.TipoDaTelaPlano;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.TradutorErrosBD;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class MenuElaborarPlanoController {

    @FXML private Button btnInicio;
    @FXML private Button btnVoltar;
    @FXML private Button btnSalvarRascunho;
    @FXML private ImageView iconSalvarRascunho;
    @FXML private Button btnBuscarPlanos;
    @FXML private Button btnIdentificacao;
    @FXML private Button btnGuindaste;
    @FXML private Button btnEquipamentos;
    @FXML private Button btnParametros;
    @FXML private Button btnMomento;
    @FXML private Button btnEstudo;
    @FXML private Button btnAmarracao;
    @FXML private Button btnVistas;
    @FXML private Button btnFinalizacao;
    @FXML private ImageView identificacaoImage;
    @FXML private ImageView guindasteImage;
    @FXML private ImageView equipamentoImage;
    @FXML private ImageView parametrosImage;
    @FXML private ImageView momentoImage;
    @FXML private ImageView estudoImage;
    @FXML private ImageView amarracaoImage;
    @FXML private ImageView vistasImage;
    @FXML private ImageView finalizacaoImage;
    @FXML public VBox menuLateral;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;

    @FXML private void initialize() {
        menuLateral.getStylesheets().remove(UIUtils.darkTheme);
        menuLateral.getStylesheets().remove(UIUtils.lightTheme);
        if (ContextoApp.darkTheme) {
            menuLateral.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
            if (iconSalvarRascunho != null) {
                UIUtils.inverterCor(iconSalvarRascunho, true);
            }
        } else {
            menuLateral.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setControladorMenuElaborarPlano(this);
        if (btnInicio != null) {
            btnInicio.setTooltip(new Tooltip("Ir para a tela inicial"));
        }
        if (btnVoltar != null) {
            btnVoltar.setTooltip(new Tooltip("Voltar"));
        }
        iniciarAutoSavePeriodico();
        Platform.runLater(this::setBotaoListener);

        SessaoPlanoDTO sessao = ContextoApp.getInstancia().getSessaoPlano();
        if (sessao != null) {
            String destino = sessao.getCaminhoTelaAtual();
            sincronizarQualTelaPlanoPorCaminho(destino);
            Navegador.trocarTela(null, destino);
            if (sessao.possuiCamposObrigatoriosVazios()) {
                Platform.runLater(this::temCamposVazios);
            }
        } else {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.IDENTIFICACAO);
            Navegador.trocarTela(null, SessaoPlanoDTO.TELA_PADRAO);
        }

        atualizarSelecaoDoBotao();
        if (sessao != null && sessao.getEmVisualizacao()) {
            btnBuscarPlanos.setVisible(false);
            btnBuscarPlanos.setManaged(false);
            if (btnSalvarRascunho != null) {
                btnSalvarRascunho.setVisible(false);
                btnSalvarRascunho.setManaged(false);
            }
            btnFinalizacao.setVisible(false);
            btnFinalizacao.setManaged(false);
        }
    }

    public void atualizarEstiloCampoVazio() {
        btnAmarracao.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnEquipamentos.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnEstudo.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnGuindaste.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnIdentificacao.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnMomento.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnParametros.getStyleClass().remove("botoes_menu_plano_vermelho");
        btnVistas.getStyleClass().remove("botoes_menu_plano_vermelho");

        SessaoPlanoDTO s = ContextoApp.getInstancia().getSessaoPlano();
        if (s != null) {
            if (s.isCamposVaziosAmarr()) btnAmarracao.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosEquip()) btnEquipamentos.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosEstud()) btnEstudo.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosGuind()) btnGuindaste.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosIdent()) btnIdentificacao.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosMomen()) btnMomento.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosParam()) btnParametros.getStyleClass().add("botoes_menu_plano_vermelho");
            if (s.isCamposVaziosVista()) btnVistas.getStyleClass().add("botoes_menu_plano_vermelho");
        }
        menuLateral.applyCss();
    }

    public static void resetCaminhoTelaAtual() {
        ContextoApp.getInstancia().setCaminhoTelaPlanoAtual(SessaoPlanoDTO.TELA_PADRAO);
    }

    public static void limparStatusCamposVazios() {
        SessaoPlanoDTO s = ContextoApp.getInstancia().getSessaoPlano();
        if (s != null) {
            s.resetarEstadoValidacaoENavegacao();
        }
    }

    private ChangeListener<TipoDaTelaPlano> listenerBotao;
    private WeakChangeListener<TipoDaTelaPlano> weakListenerBotao;

    public void setBotaoListener() {
        listenerBotao = (obs, oldValue, newValue) -> atualizarSelecaoDoBotao();
        weakListenerBotao = new WeakChangeListener<>(listenerBotao);
        ContextoApp.getInstancia().qualTelaPlanoProperty().addListener(weakListenerBotao);
    }

    @FXML private void clicarBotaoInicio() {
        if (ContextoApp.getInstancia().isModoVisualizacao()) {
            ContextoApp.getInstancia().finalizarVisualizacao();
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
            return;
        }
        ITelaPlano telaAtiva = ContextoApp.getInstancia().getTelaPlanoAtiva();
        if (telaAtiva != null) {
            telaAtiva.salvarSecao();
        }
        SessaoPlanoDTO sessaoIni = ContextoApp.getInstancia().getSessaoPlano();
        if (sessaoIni != null && RascunhoPlanoService.temDadosRelevantes(sessaoIni)) {
            RascunhoPlanoService.salvarRascunho(sessaoIni, sessaoIni.getCaminhoTelaAtual());
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void clicarBotaoVoltar() {
        if (ContextoApp.getInstancia().isModoVisualizacao()) {
            ContextoApp.getInstancia().finalizarVisualizacao();
            Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
            return;
        }
        ITelaPlano telaAtiva = ContextoApp.getInstancia().getTelaPlanoAtiva();
        if (telaAtiva != null) {
            telaAtiva.salvarSecao();
        }
        SessaoPlanoDTO sessaoVoltar = ContextoApp.getInstancia().getSessaoPlano();
        if (sessaoVoltar != null && RascunhoPlanoService.temDadosRelevantes(sessaoVoltar)) {
            RascunhoPlanoService.salvarRascunho(sessaoVoltar, sessaoVoltar.getCaminhoTelaAtual());
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void clicarBotaoConsultarPlanos() {
        ITelaPlano telaAtiva = ContextoApp.getInstancia().getTelaPlanoAtiva();
        if (telaAtiva != null) {
            telaAtiva.salvarSecao();
        }
        SessaoPlanoDTO sessaoCons = ContextoApp.getInstancia().getSessaoPlano();
        if (sessaoCons != null && RascunhoPlanoService.temDadosRelevantes(sessaoCons)) {
            RascunhoPlanoService.salvarRascunho(sessaoCons, sessaoCons.getCaminhoTelaAtual());
        }
        Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
    }

    @FXML private void clicarBotaoIdentificacaoPlano() { acionarSalvamentoTela("planos/TelaIdentificacaoPlano.fxml"); }
    @FXML private void clicarBotaoGuindastePlano() { acionarSalvamentoTela("planos/TelaGuindastePlano.fxml"); }
    @FXML private void clicarBotaoEquipamentosPlano() { acionarSalvamentoTela("planos/TelaEquipamentosPlano.fxml"); }
    @FXML private void clicarBotaoParametrosOperacionaisPlano() { acionarSalvamentoTela("planos/TelaParametrosOperacionaisPlano.fxml"); }
    @FXML private void clicarBotaoMomentoCargaPlano() { acionarSalvamentoTela("planos/TelaMomentoCargaPlano.fxml"); }
    @FXML private void clicarBotaoEstudoEmpiricoPlano() { acionarSalvamentoTela("planos/TelaEstudoEmpiricoPlano.fxml"); }
    @FXML private void clicarBotaoAmarracaoPlano() { acionarSalvamentoTela("planos/TelaAmarracaoPlano.fxml"); }
    @FXML private void clicarBotaoVistasPlano() { acionarSalvamentoTela("planos/TelaVistasPlano.fxml"); }
    @FXML private void clicarBotaoFinalizacaoPlano() { acionarSalvamentoTela("planos/TelaFinalizacaoPlano.fxml"); }

    private void acionarSalvamentoTela(String destinoTela) {
        String telaAtual = ContextoApp.getInstancia().getCaminhoTelaPlanoAtual();
        if (destinoTela.equals(telaAtual)) {
            return;
        }
        ITelaPlano telaAtiva = ContextoApp.getInstancia().getTelaPlanoAtiva();
        if (telaAtiva != null) {
            telaAtiva.salvarSecao();
            SessaoPlanoDTO sessaoEtapa = ContextoApp.getInstancia().getSessaoPlano();
            if (sessaoEtapa != null) {
                sessaoEtapa.setCaminhoTelaAtual(destinoTela);
                if (RascunhoPlanoService.temDadosRelevantes(sessaoEtapa)) {
                    RascunhoPlanoService.salvarRascunho(sessaoEtapa, destinoTela);
                }
            }
            telaAtiva.executarDepoisDeRenderizar(() -> {
                ContextoApp.getInstancia().setCaminhoTelaPlanoAtual(destinoTela);
                Navegador.trocarTela("planos/MenuElaborarPlano.fxml", destinoTela);
            });
        } else {
            ContextoApp.getInstancia().setCaminhoTelaPlanoAtual(destinoTela);
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", destinoTela);
        }
    }

    // Marca em vermelho a seção do menu lateral correspondente à restrição de integridade violada
    public void destacarRestricaoViolada(Throwable erro) {
        SessaoPlanoDTO sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        if (sessaoAtual != null) {
            sessaoAtual.setRestricaoViolada(TradutorErrosBD.extrairIdentificadorRestricao(erro));
            aplicarRestricaoViolada(sessaoAtual);
        }
        atualizarEstiloCampoVazio();
    }

    private void aplicarRestricaoViolada(SessaoPlanoDTO sessaoAtual) {
        if (sessaoAtual == null || sessaoAtual.getRestricaoViolada() == null) {
            return;
        }
        String restricao = sessaoAtual.getRestricaoViolada();
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        ConfiguracaoPlanoEntity config = sessaoAtual.getConfiguracao();
        List<PlanoEquipamentoEntity> equips = sessaoAtual.getEquipamentosPlano();

        boolean aindaViolada = switch (restricao) {
            // Identificação
            case "chk_plano_revisao_int" -> {
                boolean inv = plano != null && plano.getRevisaoInt() != null && plano.getRevisaoInt() < 0;
                sessaoAtual.setCamposVaziosIdent(sessaoAtual.isCamposVaziosIdent() || inv);
                yield inv;
            }
            case "chk_plano_revisao_ext" -> {
                boolean inv = plano != null && plano.getRevisaoExt() != null && plano.getRevisaoExt() < 0;
                sessaoAtual.setCamposVaziosIdent(sessaoAtual.isCamposVaziosIdent() || inv);
                yield inv;
            }
            case "uq_plano_sigla_plano", "rigger_registro_key", "fk_plano_solicitante", "fk_plano_executor",
                 "fk_plano_rigger", "fk_plano_engenheiro", "chk_plano_datas" -> {
                sessaoAtual.setCamposVaziosIdent(true);
                yield true;
            }
            // Guindaste
            case "fk_plano_guindaste" -> {
                sessaoAtual.setCamposVaziosGuind(true);
                yield true;
            }
            // Equipamentos
            case "chk_plano_peso_carga" -> {
                boolean inv = plano != null && plano.getPesoCarga() != null && plano.getPesoCarga() <= 0;
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_plano_qtd_carga" -> {
                boolean inv = plano != null && plano.getQtdCarga() != null && plano.getQtdCarga() < 1;
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_plano_comp_cabo" -> {
                boolean inv = plano != null && plano.getCompCabo() != null && plano.getCompCabo() <= 0;
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_plano_peso_por_comp_cabo" -> {
                boolean inv = plano != null && plano.getPesoPorCompCabo() != null && plano.getPesoPorCompCabo() < 0;
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_plano_pernas_cabo" -> {
                boolean inv = plano != null && plano.getPernasCabo() != null && plano.getPernasCabo() < 1;
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_plano_diam_cabo" -> {
                boolean inv = plano != null && plano.getDiamCabo() != null && plano.getDiamCabo() <= 0;
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_planoeq_qtd" -> {
                boolean inv = equips != null && equips.stream().anyMatch(e -> e.getQtd() != null && e.getQtd() < 1);
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "chk_planoeq_peso_atribuido" -> {
                boolean inv = equips != null && equips.stream().anyMatch(e -> e.getPesoAtribuido() != null && e.getPesoAtribuido() < 0);
                sessaoAtual.setCamposVaziosEquip(sessaoAtual.isCamposVaziosEquip() || inv);
                yield inv;
            }
            case "fk_planoeq_equip" -> {
                sessaoAtual.setCamposVaziosEquip(true);
                yield true;
            }
            // Parâmetros Operacionais
            case "chk_config_comp_lanca" -> {
                boolean inv = config != null && config.getCompLanca() != null && config.getCompLanca() <= 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_lanca_ang_min" -> {
                boolean inv = config != null && config.getLancaAnguloMin() != null && config.getLancaAnguloMin() <= 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_lanca_ang_max" -> {
                boolean inv = config != null && config.getLancaAnguloMax() != null && config.getLancaAnguloMax() > 85;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_lanca_ang_intervalo" -> {
                boolean inv = config != null && config.getLancaAnguloMin() != null && config.getLancaAnguloMax() != null
                    && config.getLancaAnguloMin() > config.getLancaAnguloMax();
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_comp_jib" -> {
                boolean inv = config != null && config.getCompJib() != null && config.getCompJib() < 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_offset_jib" -> {
                boolean inv = config != null && config.getOffsetJib() != null && config.getOffsetJib() < 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_raio_op_max" -> {
                boolean inv = config != null && config.getRaioOpMax() != null && config.getRaioOpMax() <= 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_vento_max" -> {
                boolean inv = config != null && config.getVentoMax() != null && config.getVentoMax() < 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_sapatas_longit" -> {
                boolean inv = config != null && config.getSapatasMedLongit() != null && config.getSapatasMedLongit() <= 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            case "chk_config_sapatas_lateral" -> {
                boolean inv = config != null && config.getSapatasMedLateral() != null && config.getSapatasMedLateral() <= 0;
                sessaoAtual.setCamposVaziosParam(sessaoAtual.isCamposVaziosParam() || inv);
                yield inv;
            }
            // Momento de Carga / Limiar de Segurança
            case "chk_config_momento" -> {
                boolean inv = config != null && config.getMomentoMax() != null && config.getMomentoMax() <= 0;
                sessaoAtual.setCamposVaziosMomen(sessaoAtual.isCamposVaziosMomen() || inv);
                yield inv;
            }
            case "p0001" -> {
                sessaoAtual.setCamposVaziosMomen(true);
                yield true;
            }
            // Estudo Empírico
            case "chk_config_qtd_sapatas" -> {
                boolean inv = config != null && config.getQtdSapatas() != null && config.getQtdSapatas() <= 0;
                sessaoAtual.setCamposVaziosEstud(sessaoAtual.isCamposVaziosEstud() || inv);
                yield inv;
            }
            case "chk_plano_resis_solo" -> {
                boolean inv = plano != null && plano.getResisSolo() != null && plano.getResisSolo() <= 0;
                sessaoAtual.setCamposVaziosEstud(sessaoAtual.isCamposVaziosEstud() || inv);
                yield inv;
            }
            case "chk_plano_resis_solo_intervalo" -> {
                boolean inv = resistenciaSoloForaDoIntervalo(plano);
                sessaoAtual.setCamposVaziosEstud(sessaoAtual.isCamposVaziosEstud() || inv);
                yield inv;
            }
            case "fk_plano_tiposolo" -> {
                sessaoAtual.setCamposVaziosEstud(true);
                yield true;
            }
            // Amarração
            case "chk_plano_qtd_pts_pega" -> {
                boolean inv = plano != null && plano.getQtdPtsPega() != null && plano.getQtdPtsPega() < 1;
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            case "chk_plano_comp_eslinga" -> {
                boolean inv = plano != null && plano.getCompEslinga() != null && plano.getCompEslinga() <= 0;
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            case "chk_plano_cateto_b_positivo" -> {
                boolean inv = plano != null && plano.getCatetoAdjB() != null && plano.getCatetoAdjB() < 0;
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            case "chk_plano_cateto_b_eslinga" -> {
                boolean inv = plano != null && plano.getCatetoAdjB() != null && plano.getCompEslinga() != null
                    && plano.getCompEslinga() < plano.getCatetoAdjB();
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            case "chk_plano_cateto_c_positivo" -> {
                boolean inv = plano != null && plano.getCatetoAdjC() != null && plano.getCatetoAdjC() < 0;
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            case "chk_plano_cateto_c_eslinga" -> {
                boolean inv = plano != null && plano.getCatetoAdjC() != null && plano.getCompEslinga() != null
                    && plano.getCompEslinga() < plano.getCatetoAdjC();
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            case "chk_plano_raio_eslinga" -> {
                boolean inv = plano != null && plano.getRaioEslinga() != null && plano.getRaioEslinga() < 0;
                sessaoAtual.setCamposVaziosAmarr(sessaoAtual.isCamposVaziosAmarr() || inv);
                yield inv;
            }
            default -> false;
        };

        if (!aindaViolada) {
            sessaoAtual.setRestricaoViolada(null);
        }
    }

    private boolean resistenciaSoloForaDoIntervalo(PlanoRiggingEntity plano) {
        if (plano == null || plano.getCodTipoSolo() == null || plano.getResisSolo() == null) {
            return false;
        }
        TipoSoloEntity solo = new TipoSoloDAO().buscarPorId(plano.getCodTipoSolo());
        if (solo == null || solo.getResisPadraoMin() == null || solo.getResisPadraoMax() == null) {
            return false;
        }
        return plano.getResisSolo() < solo.getResisPadraoMin() || plano.getResisSolo() > solo.getResisPadraoMax();
    }

    public boolean temCamposVazios() {
        SessaoPlanoDTO sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        if (sessaoAtual == null) {
            return true;
        }
        sessaoAtual.limparFlagsValidacao();

        ConfiguracaoPlanoEntity configPlano = sessaoAtual.getConfiguracao();
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        List<PlanoEquipamentoEntity> planoEquipamento = sessaoAtual.getEquipamentosPlano();
        RiggerEntity riggerTerceiro = sessaoAtual.getRiggerTerceiro();

        if (configPlano != null && plano != null) {
            // Identificação
            boolean vzIdent = (plano.getLocal() == null || plano.getLocal().isEmpty())
                || plano.getRevisaoInt() == null
                || plano.getRevisaoExt() == null
                || plano.getSiglaPlano() == null
                || plano.getSiglaForm() == null
                || plano.getDescObjeto() == null
                || plano.getDescMargObjeto() == null
                || plano.getCodSolicit() == null
                || plano.getCodExec() == null
                || plano.getCodEng() == null;
            if (plano.getCodRigger() == null) {
                if (riggerTerceiro != null && riggerTerceiro.getEhTerceiro()) {
                    vzIdent |= !FormatadorTextoUtils.emailValido(riggerTerceiro.getEmail());
                    vzIdent |= riggerTerceiro.getFone() == null || riggerTerceiro.getFone().isEmpty();
                    vzIdent |= riggerTerceiro.getNome() == null || riggerTerceiro.getNome().isEmpty();
                    vzIdent |= riggerTerceiro.getRegistro() == null || riggerTerceiro.getRegistro().isEmpty();
                } else {
                    vzIdent = true;
                }
            }
            sessaoAtual.setCamposVaziosIdent(vzIdent);

            // Guindaste
            sessaoAtual.setCamposVaziosGuind(plano.getCodGuind() == null);

            // Equipamentos
            boolean vzEquip = (plano.getDescCarga() == null || plano.getDescCarga().isEmpty())
                || plano.getQtdCarga() == null
                || plano.getPesoCarga() == null;
            if (planoEquipamento != null && !planoEquipamento.isEmpty() && !vzEquip) {
                for (PlanoEquipamentoEntity equipamento : planoEquipamento) {
                    vzEquip |= equipamento.getQtd() == null
                        || equipamento.getCodEquip() == null
                        || equipamento.getPesoAtribuido() == null;
                    if (vzEquip) {
                        break;
                    }
                }
            }
            sessaoAtual.setCamposVaziosEquip(vzEquip);

            // Parâmetros operacionais
            boolean vzParam = configPlano.getCompLanca() == null
                || configPlano.getLancaAnguloMin() == null
                || configPlano.getLancaAnguloMax() == null
                || configPlano.getRaioOpMax() == null
                || (configPlano.getTambor() == null || configPlano.getTambor().isEmpty())
                || configPlano.getVentoMax() == null
                || (configPlano.getGiroQuadIni() == null || configPlano.getGiroQuadIni().isEmpty())
                || (configPlano.getGiroQuadFin() == null || configPlano.getGiroQuadFin().isEmpty())
                || (configPlano.getAberturaSapatas() == null || configPlano.getAberturaSapatas().isEmpty())
                || configPlano.getSapatasMedLongit() == null
                || configPlano.getSapatasMedLateral() == null;
            sessaoAtual.setCamposVaziosParam(vzParam);

            // Momento de carga
            boolean vzMomen = sessaoAtual.getImagemTabelaTemp() == null && !sessaoAtual.isImagemTabelaOverride();
            vzMomen |= configPlano.getMomentoMax() == null;
            sessaoAtual.setCamposVaziosMomen(vzMomen);

            // Estudo empírico
            boolean vzEstud = plano.getCodTipoSolo() == null
                || plano.getResisSolo() == null
                || configPlano.getQtdSapatas() == null;
            sessaoAtual.setCamposVaziosEstud(vzEstud);

            // Amarração
            boolean vzAmarr = plano.getCompEslinga() == null;
            Integer qtdPtsPega = plano.getQtdPtsPega();
            vzAmarr |= qtdPtsPega == null;
            if (qtdPtsPega != null) {
                if (qtdPtsPega == 2 || qtdPtsPega == 4) {
                    vzAmarr |= plano.getCatetoAdjB() == null;
                    if (qtdPtsPega == 4) {
                        vzAmarr |= plano.getCatetoAdjC() == null;
                    }
                } else if (qtdPtsPega == 3 || qtdPtsPega >= 5) {
                    vzAmarr |= plano.getRaioEslinga() == null;
                }
            }
            sessaoAtual.setCamposVaziosAmarr(vzAmarr);

            // Vistas
            boolean vzVista = sessaoAtual.getImagemAereaTemp() == null
                || sessaoAtual.getImagemFrontalTemp() == null
                || sessaoAtual.getImagemLateralTemp() == null
                || sessaoAtual.getImagem3DTemp() == null;
            if (sessaoAtual.isImagemVistaAOverride()
                    && sessaoAtual.isImagemVistaFOverride()
                    && sessaoAtual.isImagemVistaLOverride()
                    && sessaoAtual.isImagemVista3Override()) {
                vzVista = false;
            }
            sessaoAtual.setCamposVaziosVista(vzVista);
        }

        aplicarRestricaoViolada(sessaoAtual);
        atualizarEstiloCampoVazio();
        return sessaoAtual.possuiCamposObrigatoriosVazios();
    }

    @FXML public void atualizarSelecaoDoBotao() {
        UIUtils.alterarEstilo("botoes_menu_plano", btnIdentificacao, identificacaoImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnGuindaste, guindasteImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnEquipamentos, equipamentoImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnParametros, parametrosImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnMomento, momentoImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnEstudo, estudoImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnAmarracao, amarracaoImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnVistas, vistasImage, ContextoApp.darkTheme);
        UIUtils.alterarEstilo("botoes_menu_plano", btnFinalizacao, finalizacaoImage, ContextoApp.darkTheme);
        switch (ContextoApp.getInstancia().getQualTelaPlano()) {
            case IDENTIFICACAO -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnIdentificacao, identificacaoImage, true);
            case GUINDASTE -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnGuindaste, guindasteImage, true);
            case EQUIPAMENTO -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnEquipamentos, equipamentoImage, true);
            case PARAMETROS -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnParametros, parametrosImage, true);
            case MOMENTO -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnMomento, momentoImage, true);
            case ESTUDO -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnEstudo, estudoImage, true);
            case AMARRACAO -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnAmarracao, amarracaoImage, true);
            case VISTAS -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnVistas, vistasImage, true);
            case FINALIZACAO -> UIUtils.alterarEstilo("botoes_menu_plano_selecionado", btnFinalizacao, finalizacaoImage, true);
        }
        atualizarEstiloCampoVazio();
    }

    private Timeline timelineAutoSave;

    private void iniciarAutoSavePeriodico() {
        if (ContextoApp.getInstancia().isModoVisualizacao()) return;
        if (btnSalvarRascunho != null && btnSalvarRascunho.getTooltip() == null) {
            btnSalvarRascunho.setTooltip(new Tooltip("Auto-save ativo a cada 60 segundos"));
        }
        timelineAutoSave = new Timeline(
            new KeyFrame(Duration.seconds(60), ev -> executarAutoSaveSilencioso())
        );
        timelineAutoSave.setCycleCount(Animation.INDEFINITE);
        timelineAutoSave.play();

        if (menuLateral != null) {
            menuLateral.sceneProperty().addListener((obs, cenaAntiga, cenaNova) -> {
                if (cenaNova == null && timelineAutoSave != null) {
                    timelineAutoSave.stop();
                }
            });
        }
    }

    private void executarAutoSaveSilencioso() {
        if (ContextoApp.getInstancia().isModoVisualizacao()) return;
        if (menuLateral == null || menuLateral.getScene() == null) {
            if (timelineAutoSave != null) timelineAutoSave.stop();
            return;
        }
        ITelaPlano telaAtiva = ContextoApp.getInstancia().getTelaPlanoAtiva();
        if (telaAtiva != null) {
            telaAtiva.salvarSecao();
        }
        SessaoPlanoDTO sessao = ContextoApp.getInstancia().getSessaoPlano();
        if (sessao != null && RascunhoPlanoService.temDadosRelevantes(sessao)) {
            if (RascunhoPlanoService.salvarRascunho(sessao, sessao.getCaminhoTelaAtual()) && btnSalvarRascunho != null) {
                String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                btnSalvarRascunho.setTooltip(new Tooltip("Auto-save realizado às " + hora));
            }
        }
    }

    @FXML private void salvarRascunho() {
        if (ContextoApp.getInstancia().isModoVisualizacao()) {
            return;
        }
        ITelaPlano telaAtiva = ContextoApp.getInstancia().getTelaPlanoAtiva();
        if (telaAtiva != null) {
            telaAtiva.salvarSecao();
        }
        SessaoPlanoDTO sessao = ContextoApp.getInstancia().getSessaoPlano();
        if (sessao == null) {
            return;
        }
        boolean salvou = RascunhoPlanoService.salvarRascunho(sessao, sessao.getCaminhoTelaAtual());
        if (salvou) {
            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            if (btnSalvarRascunho != null) {
                btnSalvarRascunho.setText("RASCUNHO SALVO ✓");
                btnSalvarRascunho.setTooltip(new Tooltip("Salvo manualmente às " + hora));
                PauseTransition restauraTexto = new PauseTransition(Duration.seconds(2.5));
                restauraTexto.setOnFinished(e -> btnSalvarRascunho.setText("SALVAR RASCUNHO"));
                restauraTexto.play();
            }
        } else {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Falha ao salvar rascunho!",
                "Não foi possível salvar o arquivo de rascunho no disco."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
        }
    }

    public static void sincronizarQualTelaPlanoPorCaminho(String caminho) {
        if (caminho == null) return;
        if (caminho.contains("TelaIdentificacaoPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.IDENTIFICACAO);
        } else if (caminho.contains("TelaGuindastePlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.GUINDASTE);
        } else if (caminho.contains("TelaEquipamentosPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.EQUIPAMENTO);
        } else if (caminho.contains("TelaParametrosOperacionaisPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.PARAMETROS);
        } else if (caminho.contains("TelaMomentoCargaPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.MOMENTO);
        } else if (caminho.contains("TelaEstudoEmpiricoPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.ESTUDO);
        } else if (caminho.contains("TelaAmarracaoPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.AMARRACAO);
        } else if (caminho.contains("TelaVistasPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.VISTAS);
        } else if (caminho.contains("TelaFinalizacaoPlano")) {
            ContextoApp.getInstancia().setQualTelaPlano(TipoDaTelaPlano.FINALIZACAO);
        }
    }
}
