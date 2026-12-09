package com.cranesystem.crane.controller.planos;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.services.MotorCalculoPlanoRigging;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TelaParametrosOperacionaisPlanoController implements ITelaPlano{
    SessaoPlanoDTO sessaoAtual;
    @FXML private TextField campoSapataLongit;
    @FXML private TextField campoSapataLater;
    @FXML private TextField campoCompLanca;
    @FXML private TextField campoAngMinLanca;
    @FXML private TextField campoAngMaxLanca;
    @FXML private TextField campoRaioMaximo;
    @FXML private TextField campoVentoMaximo;
    @FXML private TextField campoCompJib;
    @FXML private SearchableComboBox<String> comboboxSapatas;
    @FXML private SearchableComboBox<String> comboboxTambor;
    @FXML private SearchableComboBox<String> comboboxQuadInicial;
    @FXML private SearchableComboBox<String> comboboxQuadFinal;
    @FXML private SearchableComboBox<Integer> comboboxJib;
    @FXML private Label info;
    @FXML private VBox guindasteNull;
    @FXML private Label sapatasEsteiras;
    @FXML private Label aberturaSapatasEsteiras;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    ObservableList<String> opcoesCaixaSapatas;
    ObservableList<String> opcoesCaixaTambor;
    ObservableList<String> opcoesCaixaQuad;
    ObservableList<Integer> opcoesCaixaJib;

    GuindasteEntity guindaste;
    GuindasteDAO guindDao = new GuindasteDAO();

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private void initialize() {
        campoSapataLongit.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
        campoSapataLater.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
        campoCompLanca.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        campoAngMinLanca.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
        campoAngMaxLanca.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        campoRaioMaximo.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        campoVentoMaximo.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
        campoCompJib.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.PARAMETROS);

        ContextoApp.getInstancia().setTelaPlanoAtiva(this);

        opcoesCaixaSapatas = FXCollections.observableArrayList("100% Abertas", "50% Abertas", "Esteiras", "Fechadas");
        opcoesCaixaTambor = FXCollections.observableArrayList("Auxiliar", "Outro", "Principal", "Terciário");
        opcoesCaixaQuad = FXCollections.observableArrayList("360º", "Frontal", "Lateral", "Lateral/Traseiro", "Traseiro");
        opcoesCaixaJib = FXCollections.observableArrayList(0, 15, 30, 45);

        comboboxSapatas.setItems(opcoesCaixaSapatas);
        comboboxTambor.setItems(opcoesCaixaTambor);
        comboboxQuadInicial.setItems(opcoesCaixaQuad);
        comboboxQuadFinal.setItems(opcoesCaixaQuad);
        comboboxJib.setItems(opcoesCaixaJib);

        sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);

        if(sessaoAtual != null){
            carregarGuindasteAsync();
        }
        else{
            setListenerAnguloMinLanca();
            setListenerAberturaSapatas();
            atualizarGuindasteNull();
            comboFocous();      
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosParam()) {
                Platform.runLater(this::temCamposVazios);
            }      
        }
    }

    @FXML private StackPane stack1;
    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVaziosNoAction(comboboxSapatas);
        campoVazio |= UIUtils.checarCamposVazios(campoSapataLongit);
        campoVazio |= UIUtils.checarCamposVazios(campoSapataLater);
        if(campoVazio && guindasteNull.isVisible()){
            UIUtils.alterarEstilo("barra_de_navegacao_borda_vermelho","barra_de_navegacao", stack1);
        }
        campoVazio |= UIUtils.checarCamposVazios(campoCompLanca);
        campoVazio |= UIUtils.checarCamposVazios(campoAngMinLanca);
        campoVazio |= UIUtils.checarCamposVazios(campoAngMaxLanca);
        campoVazio |= UIUtils.checarCamposVazios(campoRaioMaximo);
        campoVazio |= UIUtils.checarCamposVazios(campoVentoMaximo);        
        campoVazio |= UIUtils.checarCamposVaziosNoAction(comboboxTambor);
        campoVazio |= UIUtils.checarCamposVaziosNoAction(comboboxTambor);
        campoVazio |= UIUtils.checarCamposVaziosNoAction(comboboxQuadInicial);
        campoVazio |= UIUtils.checarCamposVaziosNoAction(comboboxQuadFinal);

        // destaca também o campo caso tenha violado alguma restrição de integridade do banco
        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        Double sapataLongit = ConversorNumericoUtils.formatarParaDouble(campoSapataLongit.getText());
        Double sapataLater = ConversorNumericoUtils.formatarParaDouble(campoSapataLater.getText());
        Double compLanca = ConversorNumericoUtils.formatarParaDouble(campoCompLanca.getText());
        Double angMin = ConversorNumericoUtils.formatarParaDouble(campoAngMinLanca.getText());
        Double angMax = ConversorNumericoUtils.formatarParaDouble(campoAngMaxLanca.getText());
        Double raioMax = ConversorNumericoUtils.formatarParaDouble(campoRaioMaximo.getText());
        Double ventoMax = ConversorNumericoUtils.formatarParaDouble(campoVentoMaximo.getText());
        Double compJib = ConversorNumericoUtils.formatarParaDouble(campoCompJib.getText());

        if ("chk_config_sapatas_longit".equals(restricao) || (sapataLongit != null && sapataLongit <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoSapataLongit);
        }
        if ("chk_config_sapatas_lateral".equals(restricao) || (sapataLater != null && sapataLater <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoSapataLater);
        }
        if ("chk_config_comp_lanca".equals(restricao) || (compLanca != null && compLanca <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoCompLanca);
        }
        if ("chk_config_lanca_ang_min".equals(restricao) || (angMin != null && angMin <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoAngMinLanca);
        }
        if ("chk_config_lanca_ang_max".equals(restricao) || (angMax != null && angMax > 85)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoAngMaxLanca);
        }
        if ("chk_config_lanca_ang_intervalo".equals(restricao) || (angMin != null && angMax != null && angMin > angMax)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoAngMinLanca);
            campoVazio |= UIUtils.marcarCampoInvalido(campoAngMaxLanca);
        }
        if ("chk_config_comp_jib".equals(restricao) || (compJib != null && compJib < 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoCompJib);
        }
        if ("chk_config_offset_jib".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxJib);
        }
        if ("chk_config_raio_op_max".equals(restricao) || (raioMax != null && raioMax <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoRaioMaximo);
        }
        if ("chk_config_vento_max".equals(restricao) || (ventoMax != null && ventoMax < 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoVentoMaximo);
        }
        return campoVazio;
    }

    private void carregarGuindasteAsync(){
        Integer codGuindaste = sessaoAtual.getPlano().getCodGuind();
        if(codGuindaste == null){
            preencherTela();
            setListenerAnguloMinLanca();
            setListenerAberturaSapatas();
            atualizarGuindasteNull();
            comboFocous();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosParam()) {
                Platform.runLater(this::temCamposVazios);
            }
            return;
        }
        desativarParaTransicao();
        info.setText("Carregando...");
        Task<GuindasteEntity> task = new Task<>() {
            @Override
            protected GuindasteEntity call(){
                return guindDao.buscarPorId(codGuindaste);
            }
        };
        task.setOnSucceeded(event -> {
            guindaste = task.getValue();
            preencherTela();
            setListenerAnguloMinLanca();
            setListenerAberturaSapatas();
            atualizarGuindasteNull();
            comboFocous();
            info.setText("");
            if(sessaoAtual.getEmEdicao()){
                Platform.runLater(()->{
                    info.setText("Modo de Edição");
                });
            }
            if(sessaoAtual.getEmVisualizacao()){
            Platform.runLater(()->{
                info.setText("Modo de Visualização");
                btnSair.setText("VOLTAR");
            });
            }
            ativarAposTransicao();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosParam()) {
                Platform.runLater(this::temCamposVazios);
            }
        });
        task.setOnFailed(event -> {
            info.setText("");
            if(task.getException() != null){
                task.getException().printStackTrace();
            }
            guindaste = null;
            preencherTela();
            setListenerAnguloMinLanca();
            setListenerAberturaSapatas();
            atualizarGuindasteNull();
            comboFocous();
            ativarAposTransicao();
        });
        Thread thread = new Thread(task, "carregar-guindaste-parametros");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML private void atualizarGuindasteNull(){
        if(guindaste!=null){
            UIUtils.fecharMenu(guindasteNull);
        }
        else{
            UIUtils.abrirMenu(guindasteNull);
        }
    }

    @FXML private void comboFocous(){
        comboboxSapatas.requestFocus();
    }

    @FXML private void clicarBotaoInicio(){
        salvarSecao();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void avancarSecao(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaMomentoCargaPlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaMomentoCargaPlano.fxml");
        });
    }

    @Override
    public void salvarSecao(){
        ConfiguracaoPlanoEntity configuracaoPlano = sessaoAtual.getConfiguracao();

        configuracaoPlano.setSapatasMedLongit(ConversorNumericoUtils.formatarParaDouble(campoSapataLongit.getText()));
        configuracaoPlano.setSapatasMedLateral(ConversorNumericoUtils.formatarParaDouble(campoSapataLater.getText()));
        configuracaoPlano.setCompLanca(ConversorNumericoUtils.formatarParaDouble(campoCompLanca.getText()));
        configuracaoPlano.setLancaAnguloMin(ConversorNumericoUtils.formatarParaDouble(campoAngMinLanca.getText()));
        configuracaoPlano.setLancaAnguloMax(ConversorNumericoUtils.formatarParaDouble(campoAngMaxLanca.getText()));


        configuracaoPlano.setRaioOpMax(ConversorNumericoUtils.formatarParaDouble(campoRaioMaximo.getText()));
        configuracaoPlano.setVentoMax(ConversorNumericoUtils.formatarParaDouble(campoVentoMaximo.getText()));
        configuracaoPlano.setCompJib(ConversorNumericoUtils.formatarParaDouble(campoCompJib.getText()));
        configuracaoPlano.setAberturaSapatas(comboboxSapatas.getValue());
        configuracaoPlano.setTambor(comboboxTambor.getValue());
        configuracaoPlano.setGiroQuadIni(comboboxQuadInicial.getValue());
        configuracaoPlano.setGiroQuadFin(comboboxQuadFinal.getValue());
        configuracaoPlano.setOffsetJib(comboboxJib.getValue());

        sessaoAtual.setConfiguracao(configuracaoPlano);
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);

        limparListener();
    }

    @FXML private void atualizarEsteiraSapataLabel(){
        if(comboboxSapatas.getValue()!=null){
            if(comboboxSapatas.getValue().contains("Esteiras")){
                UIUtils.fecharMenu(aberturaSapatasEsteiras);
                sapatasEsteiras.setText("ESTEIRAS");
            }
            else{
                UIUtils.abrirMenu(aberturaSapatasEsteiras);
                aberturaSapatasEsteiras.setText("Abertura das Sapatas*");
                sapatasEsteiras.setText("SAPATAS");
            }
        }
        else{
            UIUtils.abrirMenu(aberturaSapatasEsteiras);
            aberturaSapatasEsteiras.setText("Abertura das Sapatas* / Esteiras*");
            sapatasEsteiras.setText("SAPATAS / ESTEIRAS");
        }
    }

    private void preencherTela(){
        ConfiguracaoPlanoEntity configuracaoPlano = sessaoAtual.getConfiguracao();

        comboboxSapatas.setValue(configuracaoPlano.getAberturaSapatas());
        comboboxTambor.setValue(configuracaoPlano.getTambor());
        comboboxQuadInicial.setValue(configuracaoPlano.getGiroQuadIni());
        comboboxQuadFinal.setValue(configuracaoPlano.getGiroQuadFin());
        atualizarEsteiraSapataLabel();
        comboboxTambor.setOnAction(event ->{
            UIUtils.resetarCamposVazios(comboboxTambor); 
            event.consume();
            comboboxTambor.requestFocus();
        });

        comboboxQuadInicial.setOnAction(event ->{
            UIUtils.resetarCamposVazios(comboboxQuadInicial); 
            event.consume();
            comboboxQuadInicial.requestFocus();
        });

        comboboxQuadFinal.setOnAction(event ->{
            UIUtils.resetarCamposVazios(comboboxQuadFinal); 
            event.consume();
            comboboxQuadFinal.requestFocus();
        });

        if(configuracaoPlano.getOffsetJib() != null){
            comboboxJib.setValue(configuracaoPlano.getOffsetJib());
        }
        if(configuracaoPlano.getCompJib() != null){
            campoCompJib.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getCompJib()));
        }

        campoSapataLongit.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getSapatasMedLongit()));
        campoSapataLater.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getSapatasMedLateral()));
        campoCompLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getCompLanca()));
        campoAngMinLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getLancaAnguloMin()));
        campoAngMaxLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getLancaAnguloMax()));


        campoRaioMaximo.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getRaioOpMax()));
        campoVentoMaximo.setText(ConversorNumericoUtils.formatarDoubleParaBr(configuracaoPlano.getVentoMax()));
    }

    private void atualizarLanca(){
        String textoCompLanca = campoCompLanca.getText();
        String textoRaioMax = campoRaioMaximo.getText();

        // verificar se os campos estão vazios
        if (textoCompLanca == null || textoCompLanca.isEmpty() || textoRaioMax == null || textoRaioMax.isEmpty()) {
            campoAngMinLanca.setText("");
            return;
        }

        Double valorCompLanca = ConversorNumericoUtils.formatarParaDouble(textoCompLanca);
        Double valorRaioMax = ConversorNumericoUtils.formatarParaDouble(textoRaioMax);

        Double valorAnguloMin = MotorCalculoPlanoRigging.calcularAnguloMinimoLanca(valorCompLanca, valorRaioMax);
        campoAngMinLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(valorAnguloMin));
    }

    private ChangeListener<String> listenerAnguloMin;
    private WeakChangeListener<String> weakListenerAnguloMin;

    private void setListenerAnguloMinLanca(){
        listenerAnguloMin = (obs, oldValue, newValue) -> {
            atualizarLanca();
        };

        weakListenerAnguloMin = new WeakChangeListener<>(listenerAnguloMin);

        campoCompLanca.textProperty().addListener(weakListenerAnguloMin);
        campoRaioMaximo.textProperty().addListener(weakListenerAnguloMin);
    }

    private void atualizarSapata(){
        String valorCaixaSapatas = comboboxSapatas.getValue();

        // deixa em branco para o usuário digitar a medida do chassi ou da esteira
        if (valorCaixaSapatas == null) {
            campoSapataLongit.setText("");
            campoSapataLater.setText("");
            campoSapataLongit.requestFocus();
            return;
        }
        else if(valorCaixaSapatas.equals("50% Abertas")){
            // a longitudinal mantém 100%, só a lateral divide por 2
            if(guindaste == null){
                return;
            }

            Double valorSapataLongit = guindaste.getSapataLong();
            Double valorSapataLater = guindaste.getSapataLater() * 0.5;

            campoSapataLongit.setText(ConversorNumericoUtils.formatarDoubleParaBr(valorSapataLongit));
            campoSapataLater.setText(ConversorNumericoUtils.formatarDoubleParaBr(valorSapataLater));
            campoSapataLongit.requestFocus();
            return;
        }
        else if(valorCaixaSapatas.equals("100% Abertas")){
            if(guindaste == null){
                return;
            }

            Double valorSapataLongit = guindaste.getSapataLong();
            Double valorSapataLater = guindaste.getSapataLater();

            campoSapataLongit.setText(ConversorNumericoUtils.formatarDoubleParaBr(valorSapataLongit));
            campoSapataLater.setText(ConversorNumericoUtils.formatarDoubleParaBr(valorSapataLater));
            campoSapataLongit.requestFocus();
            return;
        }
    }

    private void setListenerAberturaSapatas(){
        comboboxSapatas.setOnAction(event ->{
            UIUtils.resetarCamposVazios(comboboxSapatas); 
            event.consume();
            atualizarEsteiraSapataLabel();
            atualizarSapata();
        });
    }

    private void limparListener(){
        if (weakListenerAnguloMin != null) {
            campoCompLanca.textProperty().removeListener(weakListenerAnguloMin);
            campoRaioMaximo.textProperty().removeListener(weakListenerAnguloMin);
        }

        this.listenerAnguloMin = null;
        this.weakListenerAnguloMin = null;
    }

    @FXML private void direcionarAbaGuindaste(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaGuindastePlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaGuindastePlano.fxml");
        });
    }

    @FXML private void sairSemSalvar(){
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
            ContextoApp.getInstancia().finalizarVisualizacao();
            Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
            return;
        }
        String cabecalho = "Tem certeza que deseja descartar esse plano?";
        String principal = "Todos os dados do plano serão perdidos";
        if(sessaoAtual.getEmEdicao() == true){
            cabecalho = "Tem certeza que deseja cancelar a edição?";
            principal = "Todas as modificações serão perdidas";
        }

        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Voltar ao Início",
            cabecalho,
            "AVISO:",
            null,
            null,
            principal,
            null,
            null,
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if(confirmacao){
            ContextoApp.getInstancia().setSessaoPlano(null);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    }

    public  void executarDepoisDeRenderizar(Runnable acao) {
        desativarParaTransicao();
        info.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> acao.run());
        pause.play();
    }
    @FXML private VBox barraNavegacao;
    @FXML private HBox botoesAvancar;
    public void desativarParaTransicao(){
        barraNavegacao.setMouseTransparent(true);
        botoesAvancar.setMouseTransparent(true);
        MenuElaborarPlanoController menuCtrlDesat = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlDesat != null && menuCtrlDesat.menuLateral != null) {
            menuCtrlDesat.menuLateral.setMouseTransparent(true);
        }
    }
    public void ativarAposTransicao(){
        barraNavegacao.setMouseTransparent(false);
        botoesAvancar.setMouseTransparent(false);
        MenuElaborarPlanoController menuCtrlAtiv = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlAtiv != null && menuCtrlAtiv.menuLateral != null) {
            menuCtrlAtiv.menuLateral.setMouseTransparent(false);
        }
    }
}