package com.cranesystem.crane.controller.planos;

import java.io.File;
import java.util.List;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.FabricanteDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.TabelaCargaDAO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.ImagemPlanoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.TabelaCargaEntity;
import com.cranesystem.crane.services.MotorCalculoPlanoRigging;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TelaMomentoCargaPlanoController implements ITelaPlano{
    SessaoPlanoDTO sessaoAtual;

    @FXML TextField campoCapacidadeMax;
    @FXML Label labelLimiarSeguranca;
    @FXML Label labelPesoTotalIcado;
    @FXML Slider sliderZoom;
    @FXML FlowPane flowPaneTabelasCarga;
    @FXML ImageView imagemTabelaColada;
    @FXML private Button btnAnotarTabela;
    @FXML Label info;
    @FXML private Group imagemFechaZoom;
    @FXML private HBox caixaZoom;
    @FXML private Button guindasteNull;
    @FXML private VBox equipamentoNull;
    @FXML private VBox caixaDeFerramentas;
    @FXML private VBox limiarVbox;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;
    @FXML private HBox boxSugestaoTabela;
    @FXML private Label labelSugestaoTabela;
    @FXML private Button btnAplicarSugestao;
    @FXML private Label labelAvisoDivergencia;

    private TabelaCargaEntity tabelaSelecionada = null;
    private Double capacidadeSugeridaAtual = null;
    
    private Double escalaAtual = 0.9;

    private final int larguraBase = 410;
    private final int alturaBase = 231;
    private int imageOffset = 10;
    private Pane cardSelecionado = null;
    private ImageView imagemSelecionada = null;
    GuindasteDAO guindDao = new GuindasteDAO();
    private FabricanteDAO fabDao = new FabricanteDAO();

    private TabelaCargaDAO tabDao = new TabelaCargaDAO();

    private List<TabelaCargaEntity> tabelasCarregadas;
    private List<ImagemPlanoEntity> imagensPlanoCarregadas;
    private GuindasteEntity guindasteAtual;
    private String fabricanteGuindaste;

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private void initialize() {
        campoCapacidadeMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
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
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.MOMENTO);
        setZoomListener();
        setLimiarListener();
        sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);
        if(sessaoAtual != null){
            PlanoRiggingEntity plano = sessaoAtual.getPlano();
            if(plano.getCodGuind()!=null){
                UIUtils.fecharMenu(guindasteNull);
            }
            else{
                UIUtils.fecharMenu(caixaDeFerramentas);
            }
            if(plano.getQtdCarga()!= null && plano.getQtdCarga()>0 && plano.getPesoCarga()!=null && plano.getPesoCarga()>0 && plano.getDescCarga()!=null && !plano.getDescCarga().isEmpty()){
                UIUtils.fecharMenu(equipamentoNull);
            }
            else{
                UIUtils.fecharMenu(limiarVbox);
            }
            carregarDadosAsync();
        }
    }

    private void carregarDadosAsync(){
        desativarParaTransicao();
        info.setText("Carregando...");
        Task<DadosTela> task = new Task<>() {
            @Override
            protected DadosTela call() {
                Integer codGuind = sessaoAtual.getPlano().getCodGuind();
                List<TabelaCargaEntity> tabelas = List.of();
                List<ImagemPlanoEntity> imagens = List.of();
                GuindasteEntity guindaste = null;
                String fabricante = null;
                if(codGuind != null){
                    tabelas = tabDao.buscarTabelasPorGuindasteId(codGuind);
                    guindaste = guindDao.buscarPorId(codGuind);
                    if(guindaste != null){
                        fabricante = fabDao.buscarPorId(guindaste.getCodFabric()).getNome();
                    }
                }
                return new DadosTela(
                    tabelas,
                    imagens,
                    guindaste,
                    fabricante
                );
            }
        };

        task.setOnSucceeded(event -> {
            DadosTela dados = task.getValue();
            tabelasCarregadas = dados.tabelas();
            imagensPlanoCarregadas = dados.imagens();
            guindasteAtual = dados.guindaste();
            fabricanteGuindaste = dados.fabricante();
            carregarTabelasDoBanco(tabelasCarregadas);
            atualizarTamanhoCards();
            preencherTela();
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
                    UIUtils.bloquearCamposParaVisualizacao(main);
                });
            }
            ativarAposTransicao();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosMomen()) {
                Platform.runLater(this::temCamposVazios);
            }
        });

        task.setOnFailed(event -> {
            info.setText("");
            if(task.getException() != null){
                task.getException().printStackTrace();
            }
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha ao carregar os dados!",
                "Erro ao carregar os dados do banco de dados"
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            ativarAposTransicao();
        });
        Thread thread = new Thread(task, "carregar-momento-carga");
        thread.setDaemon(true);
        thread.start();
    }

    private record DadosTela(
        List<TabelaCargaEntity> tabelas,
        List<ImagemPlanoEntity> imagens,
        GuindasteEntity guindaste,
        String fabricante
    ){}

    public void fechaZoom(){
        UIUtils.alternarMenu(caixaZoom,imagemFechaZoom,0,180);
    }

    @FXML private void clicarBotaoInicio(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            ContextoApp.getInstancia().finalizarVisualizacao();
        } else {
            ContextoApp.getInstancia().setSessaoPlano(null);
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void avancarSecao(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaEstudoEmpiricoPlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaEstudoEmpiricoPlano.fxml");
        });
    }

    @FXML private StackPane stack1;
    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoCapacidadeMax);
        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        Double capMax = ConversorNumericoUtils.formatarParaDouble(campoCapacidadeMax.getText());
        if ("chk_config_momento".equals(restricao) || "p0001".equals(restricao) || (capMax != null && capMax <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoCapacidadeMax);
        }
        if(campoVazio && equipamentoNull.isVisible()){
            UIUtils.alterarEstilo("barra_de_navegacao_borda_vermelho","barra_de_navegacao", stack1);
        }
        campoVazio |= UIUtils.checarCamposVazios(imagemTabelaColada, "borda_imagem_vermelho", "borda_imagem", bordaImage);
        return campoVazio;
    }

    @FXML private void resetaZoom(){
        sliderZoom.setValue(0.9);
        atualizarTamanhoCards();
    }

    @FXML private StackPane painelTabela;
    @FXML private Pane bordaImage;
    @FXML private Pane painelPrinc;
    @FXML private Pane paneFundo;
    private void clipImage(ImageView image, StackPane painel){
        UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
        Rectangle clip = new Rectangle();
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        clip.widthProperty().bind(painel.widthProperty());
        clip.heightProperty().bind(painel.heightProperty());
        painel.setClip(clip); 

        double widthOrig = painelPrinc.getWidth();
        double heightOrig = painelPrinc.getHeight();
        Image imagem = image.getImage();
        double widthImag = imagem.getWidth();
        double heightImag = imagem.getHeight();
        double imageProportionHeight = heightImag/widthImag;
        double newHeight = widthOrig*imageProportionHeight;
        double imageProportionWidth = widthImag/heightImag;
        double newWidth = heightOrig*imageProportionWidth;
        paneFundo.setPrefHeight(heightOrig);
        bordaImage.setPrefHeight(heightOrig);
        paneFundo.setPrefWidth(widthOrig);
        bordaImage.setPrefWidth(widthOrig);
        paneFundo.setTranslateX(0);
        bordaImage.setTranslateX(0);
        if(newHeight>heightOrig){
            paneFundo.setTranslateX((widthOrig-newWidth)/2);
            bordaImage.setTranslateX((widthOrig-newWidth)/2);
            paneFundo.setPrefWidth(newWidth);
            bordaImage.setPrefWidth(newWidth);
        }
        else{
            paneFundo.setPrefHeight(newHeight);
            bordaImage.setPrefHeight(newHeight);
        }
    }
        

    @FXML private void direcionarAbaTabelasCarga(){
        executarDepoisDeRenderizar(()->{
            salvarSecao();
            PlanoRiggingEntity plano = sessaoAtual.getPlano();
            Integer codGuindaste = plano.getCodGuind();
            if(codGuindaste!=null){
                GuindasteEntity guindaste = guindasteAtual;
                if(guindaste == null || !codGuindaste.equals(guindaste.getCodGuind())){
                    guindaste = guindDao.buscarPorId(codGuindaste);
                }
                if(guindaste != null){
                    String nomeFabricante = fabricanteGuindaste;
                    if(nomeFabricante == null){
                        nomeFabricante = fabDao.buscarPorId(guindaste.getCodFabric()).getNome();
                    }
                    GuindasteCardDTO guindasteDTO = new GuindasteCardDTO(codGuindaste, guindaste.getModelo(), guindaste.getNomeImag(), guindaste.getPeso(), guindaste.getCapacMax(), guindaste.getAlturaCapacMax(), guindaste.getLancaMax(), guindaste.getSapataLong(), guindaste.getSapataLater(), nomeFabricante);
                    ContextoApp.getInstancia().setGuindasteManipulado(guindasteDTO);    
                    ContextoApp.getInstancia().setEditarTabelaDeCarga(true);
                    ContextoApp.getInstancia().setVoltarParaPlano(true);
                    Navegador.trocarTela("gerenciamento/guindaste/MenuManipularGuindaste.fxml", "gerenciamento/guindaste/TelaManipularGuindaste.fxml");
                }
            }
        });
    }

    private void copiarTabelaDeCarga(){
        if (imagemSelecionada != null && imagemSelecionada.getImage() != null) {
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
            imagemTabelaColada.setImage(imagemSelecionada.getImage());
            clipImage(imagemTabelaColada,painelTabela);
            sessaoAtual.setImagemTabelaTemp(imagemSelecionada.getImage());     
        }
    }

    @FXML private void copiarParaAreaDeTransferencia(){
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putImage(imagemSelecionada.getImage());   
        clipboard.setContent(content);
    }

    @FXML private void colarTabelaDeArquivo(){

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecione a Tabela de Carga");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        Image imagem;
        File arquivoEscolhido = fileChooser.showOpenDialog(imagemTabelaColada.getScene().getWindow());

        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
            imagem = new Image(arquivoEscolhido.toURI().toString()); 
            imagemTabelaColada.setImage(imagem);
            clipImage(imagemTabelaColada,painelTabela);
            sessaoAtual.setImagemTabelaTemp(imagem);
        }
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

    @FXML private void direcionarAbaEquipamentos(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaEquipamentosPlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaEquipamentosPlano.fxml");
        });
    }

    @FXML private void colarTabelaDeCarga(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()) return;
        try {
            // aciona o motor clássico do java (AWT) para ler a memória do Windows
            java.awt.datatransfer.Clipboard awtClipboard = java.awt.Toolkit.getDefaultToolkit().getSystemClipboard();
            
            // verifica se o windows confirma que há uma imagem
            if (awtClipboard.isDataFlavorAvailable(java.awt.datatransfer.DataFlavor.imageFlavor)) {
                
                // extrai a imagem nos moldes clássicos
                java.awt.image.BufferedImage awtImage = (java.awt.image.BufferedImage) awtClipboard.getData(java.awt.datatransfer.DataFlavor.imageFlavor);
                
                if (awtImage != null) {
                    // traduz a imagem clássica (AWT) para a imagem moderna (JavaFX)
                    javafx.scene.image.Image fxImage = javafx.embed.swing.SwingFXUtils.toFXImage(awtImage, null);
                    
                    // joga a imagem traduzida na tela
                    UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
                    imagemTabelaColada.setImage(fxImage);
                    clipImage(imagemTabelaColada,painelTabela);
                    sessaoAtual.setImagemTabelaTemp(fxImage);
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao tentar colar: " + e.getMessage());
            e.printStackTrace();
            ExceptionHandler.setException(e);
        }
    }

    @FXML
    private void abrirAnotadorTabela() {
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) return;

        Image imagemParaAnotar = imagemTabelaColada.getImage();
        if (imagemParaAnotar == null && sessaoAtual != null) {
            imagemParaAnotar = sessaoAtual.getImagemTabelaTemp();
        }
        if (imagemParaAnotar == null) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Atenção",
                "Nenhuma tabela selecionada",
                "Selecione uma tabela de carga na lista acima, ou cole uma imagem antes de abrir a ferramenta de destaque."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/planos/ModalAnotadorTabela.fxml"));
            Parent root = loader.load();
            ModalAnotadorTabelaController modalCtrl = loader.getController();

            StackPane stackPanePrincipal = Navegador.getStackPanePrincipal();
            if (stackPanePrincipal != null) {
                modalCtrl.setOnFechar(() -> {
                    stackPanePrincipal.getChildren().remove(root);
                });
                modalCtrl.setOnAplicar(() -> {
                    if (modalCtrl.isConfirmado() && modalCtrl.getImagemFinalAnotada() != null) {
                        Image anotada = modalCtrl.getImagemFinalAnotada();
                        UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
                        imagemTabelaColada.setImage(anotada);
                        clipImage(imagemTabelaColada, painelTabela);
                        sessaoAtual.setImagemTabelaTemp(anotada);
                        if (sessaoAtual != null) sessaoAtual.setImagemTabelaOverride(true);
                    }
                });
                stackPanePrincipal.getChildren().add(root);
                modalCtrl.carregarImagem(imagemParaAnotar);
            } else {
                Stage dialogStage = new Stage();
                dialogStage.setTitle("Destacar / Anotar Tabela de Carga");
                dialogStage.initModality(Modality.APPLICATION_MODAL);
                if (main != null && main.getScene() != null && main.getScene().getWindow() != null) {
                    dialogStage.initOwner(main.getScene().getWindow());
                }
                Scene scene = new Scene(root);
                dialogStage.setScene(scene);
                dialogStage.setMinWidth(850);
                dialogStage.setMinHeight(600);
                modalCtrl.carregarImagem(imagemParaAnotar);
                dialogStage.showAndWait();

                if (modalCtrl.isConfirmado() && modalCtrl.getImagemFinalAnotada() != null) {
                    Image anotada = modalCtrl.getImagemFinalAnotada();
                    UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
                    imagemTabelaColada.setImage(anotada);
                    clipImage(imagemTabelaColada, painelTabela);
                    sessaoAtual.setImagemTabelaTemp(anotada);
                    if (sessaoAtual != null) sessaoAtual.setImagemTabelaOverride(true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Falha ao abrir ferramenta de destaque",
                "Ocorreu um erro ao inicializar o editor de imagem: " + e.getMessage()
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
        }
    }

    @FXML private void sairSemSalvar(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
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

    @Override
    public void salvarSecao(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()) return;
        ConfiguracaoPlanoEntity configPlano = sessaoAtual.getConfiguracao();
        configPlano.setMomentoMax((Double) ConversorNumericoUtils.formatarParaDouble(campoCapacidadeMax.getText()));
        sessaoAtual.setConfiguracao(configPlano);
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
        limparListener();
    }

    private void preencherTela(){
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        ConfiguracaoPlanoEntity configPlano = sessaoAtual.getConfiguracao();
        Double capacidadeMaxima = configPlano.getMomentoMax();
        double limiarSeguranca = 0;

        if (capacidadeMaxima != null && plano != null) {
            limiarSeguranca = MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(
                sessaoAtual.getEquipamentosPlano(), plano, capacidadeMaxima
            );
        }

        if (labelPesoTotalIcado != null && plano != null) {
            double pesoTotalIcado = MotorCalculoPlanoRigging.calcularPesoTotalIcado(sessaoAtual.getEquipamentosPlano(), plano);
            labelPesoTotalIcado.setText(ConversorNumericoUtils.formatarDoubleParaBr(pesoTotalIcado) + " kg");
        }

        campoCapacidadeMax.setText(ConversorNumericoUtils.formatarDoubleParaBr(capacidadeMaxima));
        labelLimiarSeguranca.setText(ConversorNumericoUtils.formatarDoubleParaBr(limiarSeguranca)+" %");

        if(sessaoAtual.getImagemTabelaTemp() == null){
            carregarImagemTabelaPadrao();
            if(imagemTabelaColada.getImage()!=null && sessaoAtual != null){
                sessaoAtual.setImagemTabelaOverride(true);
            }
        }
        else{
            UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
            imagemTabelaColada.setImage(sessaoAtual.getImagemTabelaTemp());
            clipImage(imagemTabelaColada,painelTabela);
        }

        if (tabelaSelecionada == null && tabelasCarregadas != null) {
            List<TabelaCargaEntity> comPontos = tabelasCarregadas.stream()
                .filter(t -> t.getDadosParametrizados() != null && !t.getDadosParametrizados().isBlank())
                .toList();
            if (comPontos.size() == 1) {
                tabelaSelecionada = comPontos.get(0);
            }
        }
        atualizarSugestaoEValidacaoTabela();
    }

    private void carregarImagemTabelaPadrao(){
        if(imagensPlanoCarregadas == null){
            return;
        }

        String caminho = GerenciadorArquivosUtils.CAMINHO_PLANOS.toString();

        for(ImagemPlanoEntity imagemPlano : imagensPlanoCarregadas){
            if(imagemPlano.getCategoria().equals("TABELA DE CARGA")){
                File arquivoImagem = new File(caminho, imagemPlano.getNomeImag());

                if(arquivoImagem.exists()){
                    UIUtils.alterarEstilo("borda_imagem", "borda_imagem_vermelho", bordaImage);
                    imagemTabelaColada.setImage(new Image(arquivoImagem.toURI().toString()));
                    clipImage(imagemTabelaColada,painelTabela);
                    break;
                }
            }
        }
    }

    private void limparListener(){
        if(weakListenerLimiar != null){
            campoCapacidadeMax.textProperty().removeListener(weakListenerLimiar);
        }

        this.weakListenerLimiar = null;
        this.listenerLimiar = null;

        if(weakListenerZoom != null){
            sliderZoom.valueProperty().removeListener(weakListenerZoom);
        }

        this.weakListenerZoom = null;
        this.listenerZoom = null;
    }

    private ChangeListener<Number> listenerZoom; 
    private WeakChangeListener<Number> weakListenerZoom;

    public void setZoomListener() {
        listenerZoom = (obs, oldValue, newValue) -> {
            atualizarTamanhoCards();
        };

        weakListenerZoom = new WeakChangeListener<>(listenerZoom);
        sliderZoom.valueProperty().addListener(weakListenerZoom);
    }

    private ChangeListener<String> listenerLimiar; 
    private WeakChangeListener<String> weakListenerLimiar;

    public void setLimiarListener() {
        listenerLimiar = (obs, oldValue, newValue) -> {
            PlanoRiggingEntity plano = sessaoAtual.getPlano();
            Double capacidadeMaxima = ConversorNumericoUtils.formatarParaDouble(campoCapacidadeMax.getText());
            Double limiarSeguranca = 0.0;
            if (capacidadeMaxima != null && plano != null) {
                limiarSeguranca = MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(
                    sessaoAtual.getEquipamentosPlano(), plano, capacidadeMaxima
                );
            }
            labelLimiarSeguranca.setText(ConversorNumericoUtils.formatarDoubleParaBr(limiarSeguranca)+" %");
            validarDivergenciaComTabela();
        };

        weakListenerLimiar = new WeakChangeListener<>(listenerLimiar);
        campoCapacidadeMax.textProperty().addListener(weakListenerLimiar);
    }

    private Pane criarCardVisual(TabelaCargaEntity tabela, File arquivoFisico){
        // base do card
        Pane bordaImagem = new Pane();
        bordaImagem.setPrefSize(larguraBase, alturaBase);
        bordaImagem.setMinSize(larguraBase, alturaBase);
        bordaImagem.setFocusTraversable(true);
        bordaImagem.requestFocus();
        bordaImagem.getStyleClass().add("tabela_carga_plano");

        ImageView imagem = new ImageView();
        imagem.setFitWidth(larguraBase-(imageOffset*2));
        imagem.setFitHeight(alturaBase-(imageOffset*2));
        imagem.setPreserveRatio(true);
        imagem.setTranslateX(imageOffset);
        imagem.setTranslateY(imageOffset);        

        Rectangle clip = new Rectangle(larguraBase-2*imageOffset, alturaBase-2*imageOffset);
        bordaImagem.getProperties().put("clip", clip);
        imagem.setClip(clip);

        // descrição da tabela de carga ao passar o mouse sobre o card
        String descricaoTabela = tabela.getDescricao();
        boolean temDescricao = descricaoTabela != null && !descricaoTabela.isBlank();
        javafx.scene.control.Tooltip dicaDescricao = new javafx.scene.control.Tooltip(
            temDescricao ? descricaoTabela.trim() : "Sem descrição cadastrada para esta tabela de carga.");
        dicaDescricao.setWrapText(true);
        dicaDescricao.setMaxWidth(420);
        dicaDescricao.setShowDelay(Duration.millis(250));
        dicaDescricao.setShowDuration(Duration.seconds(30));
        dicaDescricao.setStyle("-fx-font-size: 14px;");
        javafx.scene.control.Tooltip.install(bordaImagem, dicaDescricao);

        if (tabela.getNomeImag() != null && !tabela.getNomeImag().isEmpty()) {
            if(arquivoFisico != null && arquivoFisico.exists()){
                imagem.setImage(new Image(arquivoFisico.toURI().toString()));
            }
        }

        // evento de clique para selecionar o card
        bordaImagem.setOnMouseClicked(evento -> {
            evento.consume();
            if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()) return;

            // limpa a seleção do card anterior devolvendo a borda normal
            if (cardSelecionado != null) {
                cardSelecionado.getStyleClass().clear();
                cardSelecionado.getStyleClass().add("tabela_carga_plano");
            }
            
            // deixa a imagem em destaque
            bordaImagem.getStyleClass().clear();
            bordaImagem.getStyleClass().add("tabela_carga_plano_focado");
            
            // salva quem é o card e a imagem atual na "memória"
            cardSelecionado = bordaImagem;
            imagemSelecionada = imagem;
            tabelaSelecionada = tabela;
            copiarTabelaDeCarga();
            atualizarSugestaoEValidacaoTabela();
        });

        bordaImagem.getChildren().add(imagem);

        int qtdPontos = com.cranesystem.crane.services.GradeTabelaCargaService.desserializar(tabela.getDadosParametrizados()).size();
        if (qtdPontos > 0) {
            Label badgePts = new Label(qtdPontos + " pts");
            badgePts.setMouseTransparent(true);
            badgePts.setStyle(
                "-fx-background-color: rgba(53,161,255,0.92); -fx-text-fill: #ffffff;"
                + "-fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px;"
                + "-fx-padding: 3 8 3 8; -fx-background-radius: 6;"
            );
            badgePts.setLayoutX(14);
            badgePts.setLayoutY(14);
            bordaImagem.getChildren().add(badgePts);
        }

        bordaImagem.getProperties().put("imagem", imagem);
        
        return bordaImagem;
    }

    private void atualizarTamanhoCards(){
        escalaAtual = sliderZoom.getValue();
        Double largura = larguraBase * escalaAtual;
        Double altura = alturaBase * escalaAtual;

        for (Node node : flowPaneTabelasCarga.getChildren()) {
            if (!(node instanceof Pane bordaImagem)) {
                continue;
            }

            ImageView imagem = (ImageView) bordaImagem.getProperties().get("imagem");

            bordaImagem.setPrefSize(largura, altura);
            bordaImagem.setMinSize(largura, altura);

            imagem.setFitWidth(largura-(imageOffset*2));
            imagem.setFitHeight(altura-(imageOffset*2));

            Rectangle clip = (Rectangle) bordaImagem.getProperties().get("clip");

            if (clip != null) {
                clip.setWidth(largura - 2 * imageOffset);
                clip.setHeight(altura - 2 * imageOffset);
            }
        }

        flowPaneTabelasCarga.requestLayout();
    }

    private void carregarTabelasDoBanco(List<TabelaCargaEntity> tabelasDoBanco){
        flowPaneTabelasCarga.getChildren().clear();


        String pastaTabelas = GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA.toString();

        for (TabelaCargaEntity tab : tabelasDoBanco) {

            String nomeDaFoto = tab.getNomeImag();
            File arquivoFoto = new File(pastaTabelas + File.separator + nomeDaFoto);

            Pane card = criarCardVisual(tab, arquivoFoto);
            flowPaneTabelasCarga.getChildren().add(card);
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

    @FXML private void aplicarCapacidadeSugerida() {
        if (capacidadeSugeridaAtual != null && campoCapacidadeMax != null) {
            campoCapacidadeMax.setText(ConversorNumericoUtils.formatarDoubleParaBr(capacidadeSugeridaAtual));
        }
    }

    private void atualizarSugestaoEValidacaoTabela() {
        capacidadeSugeridaAtual = null;
        if (boxSugestaoTabela == null || labelSugestaoTabela == null) return;

        if (tabelaSelecionada == null || tabelaSelecionada.getDadosParametrizados() == null
                || tabelaSelecionada.getDadosParametrizados().isBlank()) {
            boxSugestaoTabela.setVisible(false);
            boxSugestaoTabela.setManaged(false);
            ocultarAvisoDivergencia();
            return;
        }

        List<com.cranesystem.crane.services.GradeTabelaCargaService.PontoCapacidade> pontos =
            com.cranesystem.crane.services.GradeTabelaCargaService.desserializar(tabelaSelecionada.getDadosParametrizados());
        if (pontos.isEmpty()) {
            boxSugestaoTabela.setVisible(false);
            boxSugestaoTabela.setManaged(false);
            ocultarAvisoDivergencia();
            return;
        }

        ConfiguracaoPlanoEntity cfg = sessaoAtual != null ? sessaoAtual.getConfiguracao() : null;
        Double compLanca = cfg != null ? cfg.getCompLanca() : null;
        Double raioOpMax = cfg != null ? cfg.getRaioOpMax() : null;

        var res = com.cranesystem.crane.services.GradeTabelaCargaService.consultarCapacidade(pontos, compLanca, raioOpMax);
        boxSugestaoTabela.setVisible(true);
        boxSugestaoTabela.setManaged(true);
        labelSugestaoTabela.setText(res.mensagemExplicativa());

        boolean temPonto = res.pontoEncontrado() != null && (sessaoAtual == null || !sessaoAtual.getEmVisualizacao());
        if (btnAplicarSugestao != null) {
            btnAplicarSugestao.setVisible(temPonto);
            btnAplicarSugestao.setManaged(temPonto);
        }

        if (res.pontoEncontrado() != null) {
            capacidadeSugeridaAtual = res.pontoEncontrado().getCapacidadeKg();
            boxSugestaoTabela.setStyle("-fx-background-color: rgba(53,161,255,0.14); -fx-border-color: #35a1ff; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 12 8 12;");
        } else if (res.tipo() == com.cranesystem.crane.services.GradeTabelaCargaService.TipoCruzamento.FORA_DA_FAIXA) {
            boxSugestaoTabela.setStyle("-fx-background-color: rgba(219,0,8,0.15); -fx-border-color: #db0008; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 12 8 12;");
        } else {
            boxSugestaoTabela.setStyle("-fx-background-color: rgba(128,128,128,0.15); -fx-border-color: #777777; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 12 8 12;");
        }

        validarDivergenciaComTabela();
    }

    private void validarDivergenciaComTabela() {
        if (labelAvisoDivergencia == null) return;
        if (capacidadeSugeridaAtual == null || campoCapacidadeMax == null) {
            ocultarAvisoDivergencia();
            return;
        }
        Double digitado = ConversorNumericoUtils.formatarParaDouble(campoCapacidadeMax.getText());
        if (digitado == null || digitado <= 0) {
            ocultarAvisoDivergencia();
            return;
        }

        if (digitado > capacidadeSugeridaAtual * 1.005) {
            labelAvisoDivergencia.setText(
                "⚠ Capacidade informada (" + ConversorNumericoUtils.formatarDoubleParaBr(digitado)
                + " kg) EXCEDE o limite parametrizado na tabela ("
                + ConversorNumericoUtils.formatarDoubleParaBr(capacidadeSugeridaAtual) + " kg)!"
            );
            labelAvisoDivergencia.setStyle(
                "-fx-background-color: rgba(219,0,8,0.18); -fx-text-fill: #ff4d4d;"
                + "-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 6 10 6 10; -fx-background-radius: 6;"
            );
            labelAvisoDivergencia.setVisible(true);
            labelAvisoDivergencia.setManaged(true);
        } else if (digitado < capacidadeSugeridaAtual * 0.98) {
            labelAvisoDivergencia.setText(
                "ℹ Valor abaixo da capacidade tabelada ("
                + ConversorNumericoUtils.formatarDoubleParaBr(capacidadeSugeridaAtual) + " kg)."
            );
            labelAvisoDivergencia.setStyle(
                "-fx-background-color: rgba(241,196,15,0.18); -fx-text-fill: #d4ac0d;"
                + "-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 6 10 6 10; -fx-background-radius: 6;"
            );
            labelAvisoDivergencia.setVisible(true);
            labelAvisoDivergencia.setManaged(true);
        } else {
            ocultarAvisoDivergencia();
        }
    }

    private void ocultarAvisoDivergencia() {
        if (labelAvisoDivergencia != null) {
            labelAvisoDivergencia.setVisible(false);
            labelAvisoDivergencia.setManaged(false);
        }
    }
}