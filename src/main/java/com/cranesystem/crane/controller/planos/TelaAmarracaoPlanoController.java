package com.cranesystem.crane.controller.planos;

import java.util.List;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.services.MotorCalculoPlanoRigging;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class TelaAmarracaoPlanoController implements ITelaPlano{
    SessaoPlanoDTO sessaoAtual;

    @FXML private TextField campoPontosPega;
    @FXML private TextField campoMedidaA;
    @FXML private TextField campoMedidaB;
    @FXML private TextField campoMedidaC;

    @FXML private Label labelMedidaC;
    @FXML private Label labelTensaoEslinga;
    @FXML private Label info;

    @FXML private ImageView imagemLingada;
    
    @FXML private VBox vboxMedidaA;
    @FXML private VBox vboxMedidaB;
    @FXML private VBox vboxMedidaC;
    @FXML private VBox equipamentoNull;

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    @FXML private void initialize() {
        campoPontosPega.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",2));
        campoMedidaA.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        campoMedidaB.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        campoMedidaC.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setTelaPlanoAtiva(this);
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.AMARRACAO);
        esconderCampos();

        setListenerPontosDePega();
        setListenerTensaoEslinga();

        if(ContextoApp.getInstancia().getSessaoPlano() != null){      // se o plano está em edição ou se já foi instanciado a sessão do plano, só recupera os dados
            sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
            Platform.runLater(this::preencherTela); 
            PlanoRiggingEntity plano = sessaoAtual.getPlano();
            if(plano.getQtdCarga()!= null && plano.getQtdCarga()>0 && plano.getPesoCarga()!=null && plano.getPesoCarga()>0 && plano.getDescCarga()!=null && !plano.getDescCarga().isEmpty()){
                UIUtils.fecharMenu(equipamentoNull);
            }
            else{
                UIUtils.abrirMenu(equipamentoNull);
            }
        }
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);
        if (sessaoAtual != null && sessaoAtual.isCamposVaziosAmarr()) {
            Platform.runLater(this::temCamposVazios);
        }
        if(sessaoAtual != null && sessaoAtual.getEmEdicao()){
            Platform.runLater(()->{
                info.setText("Modo de Edição");
            });
        }
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            Platform.runLater(()->{
                info.setText("Modo de Visualização");
                btnSair.setText("VOLTAR");
            });
            }
    }

    @FXML private VBox stack1;
    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        if(equipamentoNull.isVisible()){
            UIUtils.alterarEstilo("barra_de_navegacao_borda_vermelho","barra_de_navegacao", stack1);
        }
        campoVazio |= UIUtils.checarCamposVazios(campoPontosPega);
        if(vboxMedidaA.isVisible()){
            campoVazio |= UIUtils.checarCamposVazios(campoMedidaA);
        }
        if(vboxMedidaB.isVisible()){
            campoVazio |= UIUtils.checarCamposVazios(campoMedidaB);
        }
        if(vboxMedidaC.isVisible()){
            campoVazio |= UIUtils.checarCamposVazios(campoMedidaC);
        }

        // destaca também o campo caso tenha violado alguma restrição de integridade do banco
        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        Integer qtdPts = ConversorNumericoUtils.formatarParaInt(campoPontosPega.getText());
        Double medidaA = ConversorNumericoUtils.formatarParaDouble(campoMedidaA.getText());
        Double medidaB = ConversorNumericoUtils.formatarParaDouble(campoMedidaB.getText());
        Double medidaC = ConversorNumericoUtils.formatarParaDouble(campoMedidaC.getText());

        if ("chk_plano_qtd_pts_pega".equals(restricao) || (qtdPts != null && qtdPts < 1)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoPontosPega);
        }
        if (vboxMedidaA.isVisible() && ("chk_plano_comp_eslinga".equals(restricao) || (medidaA != null && medidaA <= 0))) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaA);
        }
        if (vboxMedidaB.isVisible()) {
            if ("chk_plano_cateto_b_positivo".equals(restricao) || (medidaB != null && medidaB < 0)) {
                campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaB);
            }
            if ("chk_plano_cateto_b_eslinga".equals(restricao) || (medidaA != null && medidaB != null && medidaA < medidaB)) {
                campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaA);
                campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaB);
            }
        }
        if (vboxMedidaC.isVisible()) {
            if ("chk_plano_cateto_c_positivo".equals(restricao) || "chk_plano_raio_eslinga".equals(restricao)
                || (medidaC != null && medidaC < 0)) {
                campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaC);
            }
            if ("chk_plano_cateto_c_eslinga".equals(restricao)
                || (qtdPts != null && qtdPts == 4 && medidaA != null && medidaC != null && medidaA < medidaC)) {
                campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaA);
                campoVazio |= UIUtils.marcarCampoInvalido(campoMedidaC);
            }
        }
        return campoVazio;
    }

    @FXML private void avancarSecao(){
        if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaVistasPlano.fxml");
        salvarSecao();
        Navegador.trocarTela(null, "planos/TelaVistasPlano.fxml");
    }
    @FXML private void clicarBotaoInicio(){
        ContextoApp.getInstancia().setSessaoPlano(null);
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @Override 
    public void salvarSecao(){
       PlanoRiggingEntity plano = sessaoAtual.getPlano();
        
        // Uso de Wrappers para capturar o que o usuário digitou
        Integer qtdPontosPega = ConversorNumericoUtils.formatarParaInt(campoPontosPega.getText());
        Double medidaA = ConversorNumericoUtils.formatarParaDouble(campoMedidaA.getText());
        
        // se o usuário apagou a qtd de Pegas, nós zeramos a tela toda
        if (qtdPontosPega == null) {
            plano.setQtdPtsPega(null);
            plano.setCompEslinga(null);
            limparValores(); 
        } 
        // se tem Qtd de Pegas (inclusive 0, para permitir validação e manter o valor digitado), é salvo
        else {
            plano.setQtdPtsPega(qtdPontosPega);
            plano.setCompEslinga(medidaA);
            
            // limpa tudo para não misturar B, C e Raio no banco
            limparValores(); 
            
            // salva apenas os campos que pertencem ao quadrante visual ativo
            if(qtdPontosPega == 2 || qtdPontosPega == 4){
                Double medidaB = ConversorNumericoUtils.formatarParaDouble(campoMedidaB.getText());
                plano.setCatetoAdjB(medidaB);
                
                if(qtdPontosPega == 4){
                    Double medidaC = ConversorNumericoUtils.formatarParaDouble(campoMedidaC.getText());
                    plano.setCatetoAdjC(medidaC);
                }
            }
            else if(qtdPontosPega == 3 || qtdPontosPega >= 5){
                Double raio = ConversorNumericoUtils.formatarParaDouble(campoMedidaC.getText());
                plano.setRaioEslinga(raio);
            }
        }

        sessaoAtual.setPlano(plano);
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
        limparListener();
    }

    private void preencherTela(){
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        Integer qtdPontosPega = plano.getQtdPtsPega();
        if(qtdPontosPega == null){
            return;
        }

        // preenche primeiro a quantidade de pontos de pega para acionar o listener que abre os campos correspondentes
        if(campoPontosPega != null){
            campoPontosPega.setText(ConversorNumericoUtils.formatarIntParaBr(qtdPontosPega));
        }

        if(qtdPontosPega >= 1){
            // preenche a Medida A
            if(campoMedidaA != null && plano.getCompEslinga() != null){
                campoMedidaA.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getCompEslinga()));
            }
            // campos opcionais (Wrappers Double) protegidos contra null
            if(qtdPontosPega == 2 || qtdPontosPega == 4){
                if (plano.getCatetoAdjB() != null) {
                    campoMedidaB.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getCatetoAdjB()));
                }
                
                if(qtdPontosPega == 4 && plano.getCatetoAdjC() != null){
                    campoMedidaC.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getCatetoAdjC()));
                }
            }
            else if(qtdPontosPega == 3 || qtdPontosPega >= 5){
                if (plano.getRaioEslinga() != null) {
                    campoMedidaC.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getRaioEslinga()));
                }
            }
        }
    }
    private void exibirCamposUmaPega(){
        UIUtils.abrirMenu(vboxMedidaA);
        campoMedidaB.clear();
        campoMedidaC.clear();
        Image image = new Image(getClass().getResourceAsStream("/images/lingada_uma_pega.png"));
        imagemLingada.setImage(image);
        clipImage(imagemLingada);
    }
    private void exibirCamposDuasPegas(){
        UIUtils.abrirMenu(vboxMedidaA);
        UIUtils.abrirMenu(vboxMedidaB);
        campoMedidaC.clear();
        Image image = new Image(getClass().getResourceAsStream("/images/lingada_duas_pegas.png"));
        imagemLingada.setImage(image);
        clipImage(imagemLingada);
    }
    private void exibirCamposQuatroPegas(){
        UIUtils.abrirMenu(vboxMedidaA);
        UIUtils.abrirMenu(vboxMedidaB);
        UIUtils.abrirMenu(vboxMedidaC);
        labelMedidaC.setText("C - Cateto Adjacente (m)*");
        Image image = new Image(getClass().getResourceAsStream("/images/lingada_quatro_pegas.png"));
        imagemLingada.setImage(image);
        clipImage(imagemLingada);
    }
    private void exibirCamposTresOuMaisPegas(){
        UIUtils.abrirMenu(vboxMedidaA);
        UIUtils.abrirMenu(vboxMedidaC);
        campoMedidaB.clear();
        labelMedidaC.setText("C - Raio (m)*");
        Image image = new Image(getClass().getResourceAsStream("/images/lingada_tres_ou_mais_pegas.png"));
        imagemLingada.setImage(image);
        clipImage(imagemLingada);
    }
    private void esconderCampos(){
        UIUtils.fecharMenu(vboxMedidaA);
        UIUtils.fecharMenu(vboxMedidaB);
        UIUtils.fecharMenu(vboxMedidaC);
        imagemLingada.setImage(null);
    }
    private void limparValores(){
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        plano.setCatetoAdjB(null);
        plano.setCatetoAdjC(null);
        plano.setRaioEslinga(null);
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

    @FXML private void direcionarAbaEquipamentos(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaEquipamentosPlano.fxml");
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaEquipamentosPlano.fxml");
        });
    }

    @FXML private StackPane painel;
    private void clipImage(ImageView image){
        Rectangle clip = new Rectangle();
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        clip.widthProperty().bind(painel.widthProperty());
        clip.heightProperty().bind(painel.heightProperty());
        painel.setClip(clip);
        Image novaImg = image.getImage();
         if (novaImg != null) {
            double imgW = novaImg.getWidth();
            double imgH = novaImg.getHeight();
            double targetAspect = 1;
            double imgAspect = imgW / imgH;
            double cropX = 0, cropY = 0, cropW = imgW, cropH = imgH;
            if (imgAspect > targetAspect) {
                cropW = imgH * targetAspect;
                cropX = (imgW - cropW) / 2;
            } else {
                cropH = imgW / targetAspect;
                cropY = (imgH - cropH) / 2;
            }
            image.setViewport(new Rectangle2D(cropX, cropY, cropW, cropH));
        }   
    }

    private ChangeListener<String> listenerPontosDePega; 
    private WeakChangeListener<String> weakListenerPontosDePega;
    private void setListenerPontosDePega(){
        listenerPontosDePega = (obs, oldValue, newValue) -> {
            esconderCampos();
            if(campoPontosPega.getText()==null || campoPontosPega.getText().isEmpty()){
                return;
            }
            Integer pontosDePega = ConversorNumericoUtils.formatarParaInt(campoPontosPega.getText());            
            if(pontosDePega == null || pontosDePega <= 0) return;
            if(pontosDePega == 1) exibirCamposUmaPega();
            else if(pontosDePega == 2) exibirCamposDuasPegas();
            else if(pontosDePega == 4) exibirCamposQuatroPegas();
            else exibirCamposTresOuMaisPegas();
        };
        weakListenerPontosDePega = new WeakChangeListener<>(listenerPontosDePega);
        campoPontosPega.textProperty().addListener(weakListenerPontosDePega);
    }

    private ChangeListener<String> listenerTensaoEslinga; 
    private WeakChangeListener<String> weakListenerTensaoEslinga;
    private void setListenerTensaoEslinga(){
        listenerTensaoEslinga = (obs, oldValue, newValue) -> {
            String textoPontosPega = campoPontosPega.getText();
            String textoMedidaA = campoMedidaA.getText();
            if(textoPontosPega != null && !textoPontosPega.trim().isEmpty() && textoMedidaA != null && !textoMedidaA.trim().isEmpty()){
                PlanoRiggingEntity plano = sessaoAtual.getPlano();
                int pontosPega = ConversorNumericoUtils.formatarParaInt(textoPontosPega);
                Double medidaA = ConversorNumericoUtils.formatarParaDouble(textoMedidaA);
                
                if (pontosPega <= 0 || medidaA == null || medidaA <= 0) return;

                double medidaB = 0;
                double medidaC = 0;
                
                Double objMedidaB = ConversorNumericoUtils.formatarParaDouble(campoMedidaB.getText());
                Double objMedidaC = ConversorNumericoUtils.formatarParaDouble(campoMedidaC.getText());

                if(pontosPega == 2){
                    if(objMedidaB == null || objMedidaB <= 0) return;
                    medidaB = objMedidaB;
                }
                else if(pontosPega == 4){
                    if(objMedidaB == null || objMedidaB <= 0 || objMedidaC == null || objMedidaC <= 0) return;
                    medidaB = objMedidaB;
                    medidaC = objMedidaC;
                }
                else if(pontosPega == 3 || pontosPega >= 5){
                    if(objMedidaC == null || objMedidaC <= 0) return;
                    medidaC = objMedidaC;
                }

                List<PlanoEquipamentoEntity> listaEquipamentos = sessaoAtual.getEquipamentosPlano();
                Double pesoCarga = plano.getPesoCarga();
                Integer qtdCarga = plano.getQtdCarga();
                if(pesoCarga == null || qtdCarga == null){
                    return;
                }

                Double tensaoEslinga = MotorCalculoPlanoRigging.calcularTensaoEslinga(pontosPega, medidaA, medidaB, medidaC, listaEquipamentos, pesoCarga, qtdCarga);
                if(tensaoEslinga == null || tensaoEslinga <= 0){
                    labelTensaoEslinga.setText("0,0 kg");
                }
                else{
                    labelTensaoEslinga.setText(ConversorNumericoUtils.formatarDoubleParaBr(tensaoEslinga)+" kg");
                }
            }
            else{
                labelTensaoEslinga.setText("0,0 kg");
            }
        };
        weakListenerTensaoEslinga = new WeakChangeListener<>(listenerTensaoEslinga);
        campoPontosPega.textProperty().addListener(weakListenerTensaoEslinga);
        campoMedidaA.textProperty().addListener(weakListenerTensaoEslinga);
        campoMedidaB.textProperty().addListener(weakListenerTensaoEslinga);
        campoMedidaC.textProperty().addListener(weakListenerTensaoEslinga);
    }

    private void limparListener(){
        if(weakListenerPontosDePega != null){
            campoPontosPega.textProperty().removeListener(weakListenerPontosDePega);
        }

        this.weakListenerPontosDePega = null;
        this.listenerPontosDePega = null;

        if(weakListenerTensaoEslinga != null){
            campoPontosPega.textProperty().removeListener(weakListenerTensaoEslinga);
            campoMedidaA.textProperty().removeListener(weakListenerTensaoEslinga);
            campoMedidaB.textProperty().removeListener(weakListenerTensaoEslinga);
            campoMedidaC.textProperty().removeListener(weakListenerTensaoEslinga);
        }
        this.weakListenerTensaoEslinga = null;
        this.listenerTensaoEslinga = null;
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
