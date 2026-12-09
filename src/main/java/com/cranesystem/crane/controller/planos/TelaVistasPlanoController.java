package com.cranesystem.crane.controller.planos;

import java.io.File;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TelaVistasPlanoController implements ITelaPlano{
    SessaoPlanoDTO sessaoAtual;

    @FXML private ImageView imagemAerea;
    @FXML private ImageView imagemFrontal;
    @FXML private ImageView imagemLateral;
    @FXML private ImageView imagem3D;

    @FXML private Button btnAnexarAerea;
    @FXML private Button btnAnexarFrontal;
    @FXML private Button btnAnexarLateral;
    @FXML private Button btnAnexar3D;
    @FXML private Button btnAvancar;

    @FXML public VBox main;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private ImageView icon4;
    @FXML private ImageView icon5;

    @FXML public Pane bordaA;
    @FXML public Pane bordaF;
    @FXML public Pane bordaL;
    @FXML public Pane borda3;

    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    @FXML private void initialize(){
        ContextoApp.getInstancia().setTelaPlanoAtiva(this);
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
            UIUtils.inverterCor(icon4, true);
            UIUtils.inverterCor(icon5, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.VISTAS);
        if(ContextoApp.getInstancia().getSessaoPlano() != null){      // se o plano está em edição ou se já foi instanciado a sessão do plano, só recupera os dados
            sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
            Platform.runLater(this::preencherTela); 
        }
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);
        if (sessaoAtual != null && sessaoAtual.isCamposVaziosVista()) {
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
                btnAvancar.setVisible(false);
                btnAvancar.setManaged(false);
                btnSair.setText("VOLTAR");
            });
            }
    }

    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(imagemAerea,"borda_imagem_vermelho","borda_imagem",bordaA);
        campoVazio |= UIUtils.checarCamposVazios(imagemFrontal,"borda_imagem_vermelho","borda_imagem",bordaF);
        campoVazio |= UIUtils.checarCamposVazios(imagemLateral,"borda_imagem_vermelho","borda_imagem",bordaL);
        campoVazio |= UIUtils.checarCamposVazios(imagem3D,"borda_imagem_vermelho","borda_imagem",borda3);
        return campoVazio;
    }

    @FXML private void clicarBotaoInicio(){
        ContextoApp.getInstancia().setSessaoPlano(null);
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void avancarSecao(){
        if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaFinalizacaoPlano.fxml");
        salvarSecao();
        Navegador.trocarTela(null, "planos/TelaFinalizacaoPlano.fxml");
    }

    @FXML private void anexarImagemAerea(){
        // cria o file chooser, pra buscar arquivos
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecione a Foto da Imagem Aérea");

        // faz um filtro de segurança, onde o usuário só pode escolher imagens 
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Imagem", "*.png", "*.jpg", "*.jpeg")
        );

        // descobre em qual janela o programa está rodando agora
        Stage janelaAtual = (Stage) btnAnexarAerea.getScene().getWindow();

        // abre a janela do windows e espera o usuário escolher algo
        File arquivoEscolhido = fileChooser.showOpenDialog(janelaAtual);

        // verifica se o usuário escolheu um arquivo ou se ele clicou pra cancelar a ação
        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            Image imagemSelecionada = new Image(arquivoEscolhido.toURI().toString());
            imagemAerea.setImage(imagemSelecionada);
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaA);
            UIUtils.clipImage(imagemAerea, painelA);
            sessaoAtual.setImagemAereaTemp(imagemSelecionada);
        }
    }

    @FXML private void anexarImagemFrontal(){
        // cria o file chooser, pra buscar arquivos
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecione a Foto da Imagem Frontal");

        // faz um filtro de segurança, onde o usuário só pode escolher imagens 
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Imagem", "*.png", "*.jpg", "*.jpeg")
        );

        // descobre em qual janela o programa está rodando agora
        Stage janelaAtual = (Stage) btnAnexarAerea.getScene().getWindow();

        // abre a janela do windows e espera o usuário escolher algo
        File arquivoEscolhido = fileChooser.showOpenDialog(janelaAtual);

        // verifica se o usuário escolheu um arquivo ou se ele clicou pra cancelar a ação
        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            Image imagemSelecionada = new Image(arquivoEscolhido.toURI().toString());
            imagemFrontal.setImage(imagemSelecionada);
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaF);
            UIUtils.clipImage(imagemFrontal, painelF);
            sessaoAtual.setImagemFrontalTemp(imagemSelecionada);
        }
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

    @FXML private void anexarImagemLateral(){
        // cria o file chooser, pra buscar arquivos
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecione a Foto da Imagem Lateral");

        // faz um filtro de segurança, onde o usuário só pode escolher imagens 
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Imagem", "*.png", "*.jpg", "*.jpeg")
        );

        // descobre em qual janela o programa está rodando agora
        Stage janelaAtual = (Stage) btnAnexarAerea.getScene().getWindow();

        // abre a janela do windows e espera o usuário escolher algo
        File arquivoEscolhido = fileChooser.showOpenDialog(janelaAtual);

        // verifica se o usuário escolheu um arquivo ou se ele clicou pra cancelar a ação
        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            Image imagemSelecionada = new Image(arquivoEscolhido.toURI().toString());
            imagemLateral.setImage(imagemSelecionada);
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaL);
            UIUtils.clipImage(imagemLateral, painelL);
            sessaoAtual.setImagemLateralTemp(imagemSelecionada);
        }
    }

    @FXML private void anexarImagem3D(){
        // cria o file chooser, pra buscar arquivos
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecione a Foto da Imagem 3D");

        // faz um filtro de segurança, onde o usuário só pode escolher imagens 
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Imagem", "*.png", "*.jpg", "*.jpeg")
        );

        // descobre em qual janela o programa está rodando agora
        Stage janelaAtual = (Stage) btnAnexarAerea.getScene().getWindow();

        // abre a janela do windows e espera o usuário escolher algo
        File arquivoEscolhido = fileChooser.showOpenDialog(janelaAtual);

        // verifica se o usuário escolheu um arquivo ou se ele clicou pra cancelar a ação
        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            Image imagemSelecionada = new Image(arquivoEscolhido.toURI().toString());
            imagem3D.setImage(imagemSelecionada);
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", borda3);
            UIUtils.clipImage(imagem3D, painel3);
            sessaoAtual.setImagem3DTemp(imagemSelecionada);
        }  
    }

    @Override
    public void salvarSecao(){
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
    }

   private void preencherTela() {
    if (sessaoAtual.getImagemAereaTemp() != null) {
        imagemAerea.setImage(sessaoAtual.getImagemAereaTemp());
        UIUtils.clipImage(imagemAerea, painelA);
        UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaA);
        sessaoAtual.setImagemVistaAOverride(true);
    }
    if (sessaoAtual.getImagemFrontalTemp() != null) {
        imagemFrontal.setImage(sessaoAtual.getImagemFrontalTemp());
        UIUtils.clipImage(imagemFrontal, painelF);
        UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaF);
        sessaoAtual.setImagemVistaFOverride(true);
    }
    if (sessaoAtual.getImagemLateralTemp() != null) {
        imagemLateral.setImage(sessaoAtual.getImagemLateralTemp());
        UIUtils.clipImage(imagemLateral, painelL);
        UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaL);
        sessaoAtual.setImagemVistaLOverride(true);
    }
    if (sessaoAtual.getImagem3DTemp() != null) {
        imagem3D.setImage(sessaoAtual.getImagem3DTemp());
        UIUtils.clipImage(imagem3D, painel3);
        UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", borda3);
        sessaoAtual.setImagemVista3Override(true);
    }
    }

    @FXML private StackPane painelA;
    @FXML private StackPane painelF;
    @FXML private StackPane painelL;
    @FXML private StackPane painel3;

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
    @FXML private Label info;
    public void executarDepoisDeRenderizar(Runnable acao) {
        desativarParaTransicao();
        info.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> acao.run());
        pause.play();
    }
}
