package com.cranesystem.crane.controller.gerenciamento.guindaste.abas;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AbaDescricoesAdicionaisController {
    
    public static final int MAX_DESCRICOES = 3;
    public static final int MAX_CARACTERES_CATEGORIA = 45;
    public static final int MAX_CARACTERES_DESCRICAO = 50;
    public static final int MAX_CARACTERES_TOTAL_BANCO = 300;

    @FXML private Group imagemFechaCaixa;
    @FXML private ListView<HBox> listViewDescAdicional;
    @FXML private HBox caixaCriar;

    @FXML private void fechaCaixa(){UIUtils.alternarMenu(caixaCriar, imagemFechaCaixa,0,180);}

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
        listViewDescAdicional.getItems().add(criarHeader());
    }
    
    public void carregarGuindaste(GuindasteEntity guindaste){
        if(guindaste != null){
            carregarDescricoes(guindaste.getDescAdic());
        }
    }
    
    private HBox criarHeader(){
        int size = 64;
        HBox card = new HBox(10);
        card.setPrefHeight(size);
        card.setMinHeight(size);
        card.setMaxHeight(size);
        return card;
    }

    private long contarDescricoesAtuais() {
        return listViewDescAdicional.getItems().stream()
            .filter(card -> card != null && card.getProperties().containsKey("refCampoCat"))
            .count();
    }

    @FXML private void novaDescAdicional() {
        if (contarDescricoesAtuais() < MAX_DESCRICOES) {
            listViewDescAdicional.getItems().add(criarCardVisual("Categoria", "Descrição"));
        } else {
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Bloqueado",
                "Número máximo de descrições!",
                "Você atingiu o número máximo de " + MAX_DESCRICOES + " descrições adicionais para este guindaste."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
    }

    private HBox criarCardVisual(String textoCategoria, String textoDescricao) {
        // base do card (HBox)
        HBox card = new HBox(14);
        card.setAlignment(Pos.BOTTOM_LEFT);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.getStyleClass().add("cards_telas");
        card.setMaxWidth(Double.MAX_VALUE);

        // parte esquerda (Tipo da Descrição)
        VBox parteEsq = new VBox(6);
        parteEsq.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(parteEsq, Priority.ALWAYS);
        Label labelCategoria = new Label(textoCategoria);
        labelCategoria.getStyleClass().add("titulo_filtro");
        labelCategoria.setMaxWidth(Double.MAX_VALUE);
        labelCategoria.setAlignment(Pos.CENTER_LEFT);

        TextField campoCategoria = new TextField();
        campoCategoria.setPromptText("EX: DIÂMETRO CABO DE AÇO");
        campoCategoria.getStyleClass().add("caixa_texto");
        campoCategoria.setMaxWidth(Double.MAX_VALUE);
        campoCategoria.setMinHeight(42);
        campoCategoria.setPrefHeight(42);
        campoCategoria.setAlignment(Pos.CENTER_LEFT);
        parteEsq.getChildren().addAll(labelCategoria, campoCategoria);

        // parte direita (Texto da Descrição)
        VBox parteDir = new VBox(6);
        parteDir.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(parteDir, Priority.ALWAYS);
        Label labelDescricao = new Label(textoDescricao);
        labelDescricao.getStyleClass().add("titulo_filtro");
        labelDescricao.setMaxWidth(Double.MAX_VALUE);
        labelDescricao.setAlignment(Pos.CENTER_LEFT);

        TextField campoDescricao = new TextField();
        campoDescricao.setPromptText("EX: 18 MM");
        campoDescricao.getStyleClass().add("caixa_texto");
        campoDescricao.setMaxWidth(Double.MAX_VALUE);
        campoDescricao.setMinHeight(42);
        campoDescricao.setPrefHeight(42);
        campoDescricao.setAlignment(Pos.CENTER_LEFT);
        parteDir.getChildren().addAll(labelDescricao, campoDescricao);

        // botão de excluir alinhado à base dos campos
        Button btnExcluir = new Button();
        btnExcluir.getStyleClass().add("botao_excluir");
        btnExcluir.setMinSize(42, 42);
        btnExcluir.setPrefSize(42, 42);
        btnExcluir.setMaxSize(42, 42);
        ImageView iconeExcluir = new ImageView(CacheImagensUtils.LIXEIRA);
        iconeExcluir.setFitWidth(20);
        iconeExcluir.setFitHeight(20);
        btnExcluir.setGraphic(iconeExcluir);

        // botão remove o próprio card da tela
        btnExcluir.setOnAction(event -> {
            listViewDescAdicional.getItems().remove(card);
        });

        card.getChildren().addAll(parteEsq, parteDir, btnExcluir);

        // Aceita letras, acentos, números e todos os caracteres especiais técnicos (ex: °, º, ª, ², ³, %, +, -, /, *, &, ", ', etc.),
        // exceto apenas ~ e | que são utilizados como delimitadores de serialização no banco.
        campoCategoria.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[^~|]*$", MAX_CARACTERES_CATEGORIA));
        campoDescricao.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[^~|]*$", MAX_CARACTERES_DESCRICAO));

        // a referência dos TextField são armazenados dentro do próprio card
        card.getProperties().put("refCampoCat", campoCategoria);
        card.getProperties().put("refCampoDesc", campoDescricao);

        return card;
    }

    public String extrairDados() {
        StringBuilder dadosFinais = new StringBuilder();
        int contador = 0;
        for (HBox card : listViewDescAdicional.getItems()) {
            if (contador >= MAX_DESCRICOES) {
                break;
            }
            // puxa as caixas de texto do card usando as referências
            if(card != null && card.getProperties().get("refCampoCat") != null && card.getProperties().get("refCampoDesc") != null){
                TextField campoCat = (TextField) card.getProperties().get("refCampoCat");
                TextField campoDesc = (TextField) card.getProperties().get("refCampoDesc");
                String textoCat = campoCat.getText() != null ? campoCat.getText().trim() : "";
                String textoDesc = campoDesc.getText() != null ? campoDesc.getText().trim() : "";            
                // só adiciona se o usuário digitou alguma coisa, ignorando cards vazios
                if (!textoCat.isEmpty() || !textoDesc.isEmpty()) {
                    if (dadosFinais.length() > 0) {
                        dadosFinais.append("~"); // ~, utilizado como separador de Linhas
                    }
                    dadosFinais.append(textoCat).append("|").append(textoDesc); // |, utilizado como separador de Colunas
                    contador++;
                }
            }
        }
        String resultado = dadosFinais.toString();
        if (resultado.length() > MAX_CARACTERES_TOTAL_BANCO) {
            resultado = resultado.substring(0, MAX_CARACTERES_TOTAL_BANCO);
        }
        return resultado;
    }

    public void carregarDescricoes(String dadosDoBanco) {
        listViewDescAdicional.getItems().clear();
        listViewDescAdicional.getItems().add(criarHeader());
        // se o guindaste não tiver descrições, sai do método
        if (dadosDoBanco == null || dadosDoBanco.trim().isEmpty()) {
            return;
        }

        // as linhas são separadas usando til (~)
        String[] linhas = dadosDoBanco.split("~");
        int limite = Math.min(linhas.length, MAX_DESCRICOES);

        for (int i = 0; i < limite; i++) {
            String linha = linhas[i];
            // separa a categoria e descrição pelo pipe (|)
            // como o | é especial no regex, então o \\| tem que ser usado para dar split
            String[] partes = linha.split("\\|"); 
            
            String categoria = partes.length > 0 ? partes[0] : "";
            String descricao = partes.length > 1 ? partes[1] : "";

            // cria o card visual
            HBox novoCard = criarCardVisual("Categoria", "Descrição");
            
            // as caixas de texto do card novo são preenchidas com os dados do banco
            TextField campoCat = (TextField) novoCard.getProperties().get("refCampoCat");
            TextField campoDesc = (TextField) novoCard.getProperties().get("refCampoDesc");
            campoCat.setText(categoria);
            campoDesc.setText(descricao);
            listViewDescAdicional.getItems().add(novoCard);
        }
    }

    public String capturarEstado() {
        StringBuilder sb = new StringBuilder();
        for (HBox card : listViewDescAdicional.getItems()) {
            if (card != null && card.getProperties().get("refCampoCat") != null && card.getProperties().get("refCampoDesc") != null) {
                TextField campoCat = (TextField) card.getProperties().get("refCampoCat");
                TextField campoDesc = (TextField) card.getProperties().get("refCampoDesc");
                sb.append("[").append(campoCat.getText()).append("|").append(campoDesc.getText()).append("]");
            }
        }
        return sb.toString();
    }
}
