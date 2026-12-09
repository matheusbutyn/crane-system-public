package com.cranesystem.crane.controller.gerenciamento.guindaste.abas;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.Group;

import com.cranesystem.crane.dao.TabelaCargaDAO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.entity.TabelaCargaEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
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

public class AbaTabelasDeCargaController {
    @FXML private Group imagemFechaZoom;
    @FXML private HBox caixaZoom;
    @FXML private FlowPane flowPaneTabelasCarga;
    @FXML private Slider sliderZoom;

    private List<TabelaCargaEntity> listaExclusao = new ArrayList<>();
    public List<TabelaCargaEntity> getListaDeExclusao(){
        return listaExclusao;
    }

    
    private double escalaAtual = 0.9;

    private final int larguraBase = 410;
    private final int alturaBase = 231;
    private int imageOffset = 5;

    public void fechaZoom(){
        UIUtils.alternarMenu(caixaZoom,imagemFechaZoom,0,180);
    }

    private ChangeListener<Number> listenerB; 
    private WeakChangeListener<Number> weakListenerB;
    public void setZoomListener() {
        listenerB = (obs, oldValue, newValue) -> {
            atualizarTamanhoCards();
        };
        weakListenerB = new WeakChangeListener<>(listenerB);
        sliderZoom.valueProperty().addListener(weakListenerB);
    }

    @FXML private void resetaZoom(){
        sliderZoom.setValue(0.9);
        atualizarTamanhoCards();
    }

    public static double opacidade=1;
    private void atualizarTamanhoCards() {        
        escalaAtual = sliderZoom.getValue();
        double largura = larguraBase * escalaAtual;
        double altura = alturaBase * escalaAtual;
        for (Node node : flowPaneTabelasCarga.getChildren()) {
            if (!(node instanceof VBox card)) {
                continue;
            }
            StackPane parteSuperior = (StackPane) card.getProperties().get("parteSuperior");
            Pane bordaImagem = (Pane) card.getProperties().get("bordaImagem");
            ImageView imagem = (ImageView) card.getProperties().get("imagem");
            VBox parteInferior = (VBox) card.getProperties().get("parteInferior");
            HBox parteCampo = (HBox) card.getProperties().get("parteCampo");
            Label labelDescricao = (Label) card.getProperties().get("labelDescricao");
            TextField campoDescricao = (TextField) card.getProperties().get("campoTexto");
            double larguraCard = largura + 30;
            double alturaCard = altura + 120;
            card.setPrefSize(larguraCard, alturaCard);
            parteSuperior.setPrefSize(largura, altura);
            bordaImagem.setPrefSize(largura, altura);
            bordaImagem.setMinSize(largura, altura);
            imagem.setFitWidth(largura-(imageOffset*2));
            imagem.setFitHeight(altura-(imageOffset*2));
            parteInferior.setPrefWidth(largura);
            parteCampo.setPrefWidth(largura);
            labelDescricao.setPrefWidth(largura);
            if(escalaAtual>=0.8){
                campoDescricao.setPrefWidth(largura);
                campoDescricao.setPromptText("EX: TABELA CONTRAPESO 78.000 KG");
            }
            else{campoDescricao.setPromptText("...");}     
            Rectangle clip = (Rectangle) card.getProperties().get("clip");
            if (clip != null) {
                clip.setWidth(largura - 2 * imageOffset);
                clip.setHeight(altura - 2 * imageOffset);
            }
            if(escalaAtual>=0.9 && escalaAtual<2.2){
                opacidade=(2.2-escalaAtual)/1.3;
            }
            else if(escalaAtual<0.9){
                opacidade=1;
            }
            else{
                opacidade=0;                
            }
            Button anexar = (Button) parteSuperior.getProperties().get("anexar");
            anexar.setOpacity(opacidade);
            if(opacidade<=0){
                anexar.setMouseTransparent(true);
            }else{anexar.setMouseTransparent(false);}
        }
        flowPaneTabelasCarga.requestLayout();
    }

    @FXML private VBox main;
    @FXML private void initialize(){    
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);            
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }    
        if(ContextoApp.getInstancia().getGuindasteManipulado() != null){
            GuindasteCardDTO cardGuindaste = ContextoApp.getInstancia().getGuindasteManipulado();
            if (cardGuindaste.getCodGuind() != null) {
                TabelaCargaDAO tabDao = new TabelaCargaDAO();
                List<TabelaCargaEntity> listaTabelas = tabDao.buscarTabelasPorGuindasteId(cardGuindaste.getCodGuind());
                carregarTabelasDoBanco(listaTabelas);            
                atualizarTamanhoCards();
            }
        }
        setZoomListener();
    }

    @FXML public void criarNovaTabela(){
        // cria um card vazio e joga na tela
        VBox cardNovo = criarCardVisual(new TabelaCargaEntity(), null);
        flowPaneTabelasCarga.getChildren().add(cardNovo);
        atualizarTamanhoCards();
        cardNovo.setFocusTraversable(true);
        cardNovo.requestFocus();

    }

    private VBox criarCardVisual(TabelaCargaEntity tabela, File arquivoFisico){
        // base do card (VBox)
        VBox card = new VBox(10); 
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        
        // estilização do card
        card.getStyleClass().add("cards_telas");
        card.setPrefSize(390, 300);

        // parte superior
        StackPane parteSuperior = new StackPane();
        parteSuperior.setPrefSize(larguraBase, alturaBase);
        //parteSuperior.setMaxSize(largura, altura);
        Pane bordaImagem = new Pane();
        bordaImagem.setPrefSize(larguraBase, alturaBase);
        bordaImagem.setMinSize(larguraBase, alturaBase);
        //bordaImagem.setMaxSize(largura, altura);
        bordaImagem.getStyleClass().add("tabela_carga_guindaste");
        ImageView imagem = new ImageView();
        imagem.setPreserveRatio(true);
        imagem.setFitWidth(larguraBase-(imageOffset*2));
        imagem.setFitHeight(alturaBase-(imageOffset*2));
        imagem.setTranslateX(imageOffset);
        imagem.setTranslateY(imageOffset);        
        Rectangle clip = new Rectangle(larguraBase-2*imageOffset, alturaBase-2*imageOffset);
        card.getProperties().put("clip", clip);
        imagem.setClip(clip);
        

        if (arquivoFisico != null) {
            // se o card foi criado já com um arquivo selecionado na hora
            imagem.setImage(new Image(arquivoFisico.toURI().toString()));
        } else if (tabela.getNomeImag() != null && !tabela.getNomeImag().isEmpty()) {
            // se o card veio do banco de dados
            
            String pastaDestino = GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA.toString();
            File arquivoSalvo = new File(pastaDestino, tabela.getNomeImag());
            
            if (arquivoSalvo.exists()) {
                imagem.setImage(new Image(arquivoSalvo.toURI().toString()));
            }
        }

        bordaImagem.getChildren().add(imagem);

        // botão anexar
        Button btnAnexar = new Button();
        btnAnexar.getStyleClass().add("button_anexar");
        btnAnexar.setPrefSize(40, 40);
        ImageView iconePasta = new ImageView(CacheImagensUtils.PASTA);
        if(ContextoApp.darkTheme){
            UIUtils.inverterCor(iconePasta, true);
        }
        else{
            UIUtils.inverterCor(iconePasta, false);
        }
        iconePasta.setFitWidth(20);
        iconePasta.setFitHeight(20);
        btnAnexar.setGraphic(iconePasta);
        StackPane.setAlignment(btnAnexar, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(btnAnexar, new Insets(0, 10, 10, 0));    

        parteSuperior.getChildren().addAll(bordaImagem, btnAnexar);
        parteSuperior.getProperties().put("anexar", btnAnexar);

        // parte inferior (Label + TextField)
        VBox parteInferior = new VBox(5);
        HBox parteCampo = new HBox(10);
        Label labelDescricao = new Label("Descrição");
        parteInferior.setAlignment(Pos.CENTER);
        parteInferior.setPrefSize(larguraBase, 60);
        parteCampo.setAlignment(Pos.CENTER);
        parteCampo.setPrefSize(larguraBase, 60);
        labelDescricao.getStyleClass().add("titulo_filtro");
        labelDescricao.setPrefWidth(larguraBase);
        labelDescricao.setAlignment(Pos.CENTER_LEFT);
        TextField campoDescricao = new TextField();
        campoDescricao.setPromptText("EX: TABELA CONTRAPESO 78.000 KG");
        campoDescricao.getStyleClass().add("caixa_texto");
        campoDescricao.setPrefSize(larguraBase, 50);
        campoDescricao.setMinHeight(50);
        campoDescricao.setAlignment(Pos.CENTER);

        if (tabela.getDescricao() != null && !tabela.getDescricao().isEmpty()) {
            campoDescricao.setText(tabela.getDescricao());
        }

        parteCampo.getChildren().add(campoDescricao);
        parteInferior.getChildren().addAll(labelDescricao, parteCampo);

        // botão de pontos parametrizados (Lança x Raio -> Capacidade)
        Button btnPontos = new Button();
        btnPontos.getStyleClass().add("button_acao");
        btnPontos.setMinHeight(42);
        btnPontos.setPrefHeight(42);
        btnPontos.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        btnPontos.setStyle("-fx-font-size: 11px; -fx-padding: 0 10 0 10;");
        btnPontos.setTooltip(new javafx.scene.control.Tooltip("Parametrizar pontos numéricos (Lança × Raio → Capacidade)"));
        Runnable atualizarTextoBtnPontos = () -> {
            int qtd = com.cranesystem.crane.services.GradeTabelaCargaService.desserializar(tabela.getDadosParametrizados()).size();
            btnPontos.setText(qtd > 0 ? "PONTOS (" + qtd + ")" : "PONTOS");
        };
        atualizarTextoBtnPontos.run();
        btnPontos.setOnAction(event -> {
            tabela.setDescricao(campoDescricao.getText().trim());
            com.cranesystem.crane.utils.ModalPontosTabelaCargaUI.abrir(tabela, atualizarTextoBtnPontos);
        });

        // botão de excluir
        Button btnExcluir = new Button();
        btnExcluir.getStyleClass().add("botao_excluir");
        btnExcluir.setMinSize(42, 42);
        ImageView iconeExcluir = new ImageView(CacheImagensUtils.LIXEIRA);
        iconeExcluir.setFitWidth(20);
        iconeExcluir.setFitHeight(20);
        btnExcluir.setGraphic(iconeExcluir);
        parteCampo.getChildren().addAll(btnPontos, btnExcluir);
        
        btnAnexar.setOnAction(event -> {
            File arquivoEscolhido = GerenciadorArquivosUtils.escolherImagem(imagem.getScene().getWindow(), "Selecione a Tabela de Carga");
        
            if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
                // atualiza o visual
                imagem.setImage(new Image(arquivoEscolhido.toURI().toString()));
            
                // atualiza a mochila com o novo arquivo
                card.getProperties().put("arquivoFisico", arquivoEscolhido);
            }
        });

        // botão remove o próprio card da tela
        btnExcluir.setOnAction(event -> {
            flowPaneTabelasCarga.getChildren().remove(card);

            if (tabela.getCodTabCar() != null) {
                // se tem ID, então precisa ser excluído
                listaExclusao.add(tabela);
            }
        });

        card.getChildren().addAll(parteSuperior, parteInferior);

        campoDescricao.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s(),;:%°ºª+\\-./]*$",145));

        card.getProperties().put("entidade", tabela);
        card.getProperties().put("arquivoFisico", arquivoFisico);
        card.getProperties().put("campoTexto", campoDescricao);
        card.getProperties().put("imagem", imagem);
        card.getProperties().put("bordaImagem", bordaImagem);
        card.getProperties().put("labelDescricao", labelDescricao);
        card.getProperties().put("parteSuperior", parteSuperior);
        card.getProperties().put("parteInferior", parteInferior);
        card.getProperties().put("parteCampo", parteCampo);
        
        return card;
    }

    public void carregarTabelasDoBanco(List<TabelaCargaEntity> tabelasDoBanco) {
        flowPaneTabelasCarga.getChildren().clear();
        listaExclusao.clear(); // limpa a lista ao abrir a tela

        for (TabelaCargaEntity tab : tabelasDoBanco) {
            // se veio do banco, tem chave
            // descobre a raiz do usuário

            // monta o caminho dinâmico até a pasta do sistema
            String pastaTabelas = GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA.toString();

            // pega a imagem específica
            String nomeDaFoto = tab.getNomeImag();
            File arquivoFoto = new File(pastaTabelas + File.separator + nomeDaFoto);

            VBox card = criarCardVisual(tab, arquivoFoto);
            flowPaneTabelasCarga.getChildren().add(card);
        }
    }

    public List<Map<String, Object>> extrairTabelasDaTela(){
        List<Map<String, Object>> tabelasFinais = new ArrayList<>();
        
        for (Node node : flowPaneTabelasCarga.getChildren()) {
            VBox card = (VBox) node;
            
            // pega as informações armazenadas no card
            TabelaCargaEntity entidade = (TabelaCargaEntity) card.getProperties().get("entidade");
            TextField campoDesc = (TextField) card.getProperties().get("campoTexto");
            File arquivo = (File) card.getProperties().get("arquivoFisico");
            
            // atualiza a descrição com o que o usuário digitou por último
            entidade.setDescricao(campoDesc.getText().trim());
            
            // envia tudo empacotado pra tela principal
            Map<String, Object> pacote = new HashMap<>();
            pacote.put("entidade", entidade);
            pacote.put("arquivo", arquivo);
            tabelasFinais.add(pacote);
        }
        return tabelasFinais;
    }

    public List<TabelaCargaEntity> getListaExclusao(){
        return this.listaExclusao;
    }

    public String capturarEstado() {
        StringBuilder sb = new StringBuilder();
        sb.append("excl:").append(listaExclusao.size()).append(";");
        for (Node node : flowPaneTabelasCarga.getChildren()) {
            if (node instanceof VBox card) {
                TabelaCargaEntity entidade = (TabelaCargaEntity) card.getProperties().get("entidade");
                TextField campoDesc = (TextField) card.getProperties().get("campoTexto");
                File arquivo = (File) card.getProperties().get("arquivoFisico");
                sb.append("[")
                  .append(entidade != null ? entidade.getCodTabCar() : "null").append("|")
                  .append(campoDesc != null ? campoDesc.getText() : "").append("|")
                  .append(arquivo != null ? arquivo.getAbsolutePath() : "").append("|")
                  .append(entidade != null && entidade.getDadosParametrizados() != null ? entidade.getDadosParametrizados() : "")
                  .append("]");
            }
        }
        return sb.toString();
    }
    
}
