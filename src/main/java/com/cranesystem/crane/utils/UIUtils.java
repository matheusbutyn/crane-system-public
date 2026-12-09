package com.cranesystem.crane.utils;

import org.controlsfx.control.SearchableComboBox;

import javafx.beans.binding.Bindings;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class UIUtils {

    public final static String lightTheme = UIUtils.class.getResource("/view/styles.css").toExternalForm();
    public final static String darkTheme = UIUtils.class.getResource("/view/styles_dark.css").toExternalForm();

    public static void alternarModoEdicao(String dirIcone, String btnClasse, boolean editar, Runnable funcao, Image novoIcone, Button btnEditar, ImageView icone, TextArea... areasTexto){
        novoIcone = new Image(UIUtils.class.getResourceAsStream(dirIcone));
        btnEditar.getStyleClass().removeAll("botao_editar", "botao_confirmar");
        btnEditar.getStyleClass().add(btnClasse);
        icone.setImage(novoIcone);
        btnEditar.setOnAction(event -> funcao.run());
        for (TextArea area : areasTexto) {
            if (area != null) {
                area.setEditable(editar);
            }
        }
    }

    public static void clipImage(ImageView image, StackPane painel){
        if (image == null) return;
        if (painel != null) {
            double fallbackW = painel.getPrefWidth() > 0 ? painel.getPrefWidth() : (image.getFitWidth() > 0 ? image.getFitWidth() : 373);
            double fallbackH = painel.getPrefHeight() > 0 ? painel.getPrefHeight() : (image.getFitHeight() > 0 ? image.getFitHeight() : 210);
            if (painel.getPrefWidth() <= 0) painel.setPrefWidth(fallbackW);
            if (painel.getPrefHeight() <= 0) painel.setPrefHeight(fallbackH);

            Rectangle clip = new Rectangle();
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            clip.widthProperty().bind(
                Bindings.when(painel.widthProperty().greaterThan(0))
                        .then(painel.widthProperty())
                        .otherwise(fallbackW)
            );
            clip.heightProperty().bind(
                Bindings.when(painel.heightProperty().greaterThan(0))
                        .then(painel.heightProperty())
                        .otherwise(fallbackH)
            );
            painel.setClip(clip);
        }
        Image novaImg = image.getImage();
        if (novaImg != null) {
            Runnable ajustarViewport = () -> {
                double imgW = novaImg.getWidth();
                double imgH = novaImg.getHeight();
                if (imgW > 0 && imgH > 0) {
                    double targetAspect = 16.0 / 9.0;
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
            };
            if (novaImg.getWidth() > 0 && novaImg.getHeight() > 0) {
                ajustarViewport.run();
            } else {
                novaImg.widthProperty().addListener((obs, oldW, newW) -> {
                    if (newW != null && newW.doubleValue() > 0) {
                        ajustarViewport.run();
                    }
                });
            }
        } else {
            image.setViewport(null);
        }   
    }

    public static void clipImagePreserveRatio(ImageView image, StackPane painel){
        if (image == null) return;
        if (painel != null) {
            double fallbackW = painel.getPrefWidth() > 0 ? painel.getPrefWidth() : (image.getFitWidth() > 0 ? image.getFitWidth() : 373);
            double fallbackH = painel.getPrefHeight() > 0 ? painel.getPrefHeight() : (image.getFitHeight() > 0 ? image.getFitHeight() : 210);
            if (painel.getPrefWidth() <= 0) painel.setPrefWidth(fallbackW);
            if (painel.getPrefHeight() <= 0) painel.setPrefHeight(fallbackH);

            Rectangle clip = new Rectangle();
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            clip.widthProperty().bind(
                Bindings.when(painel.widthProperty().greaterThan(0))
                        .then(painel.widthProperty())
                        .otherwise(fallbackW)
            );
            clip.heightProperty().bind(
                Bindings.when(painel.heightProperty().greaterThan(0))
                        .then(painel.heightProperty())
                        .otherwise(fallbackH)
            );
            painel.setClip(clip);
        }
        image.setViewport(null);
        image.setPreserveRatio(true);
    }

    public static void alternarBotao(String dirIcone, String btnClasse, Button btnEditar, ImageView icone){
        Image novoIcone = new Image(UIUtils.class.getResourceAsStream(dirIcone));
        btnEditar.getStyleClass().removeAll("botao_editar", "botao_confirmar");
        btnEditar.getStyleClass().add(btnClasse);
        icone.setImage(novoIcone);
    }

    public static void alterarEstilo(String estilo, Button botao){
        botao.getStyleClass().clear();
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, String antigo, VBox botao){
        botao.getStyleClass().remove(antigo);
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, String antigo, StackPane botao){
        botao.getStyleClass().remove(antigo);
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, String antigo, TextField botao){
        botao.getStyleClass().remove(antigo);
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, String antigo, Pane botao){
        botao.getStyleClass().remove(antigo);
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, String antigo, @SuppressWarnings("rawtypes") SearchableComboBox botao){
        botao.getStyleClass().remove(antigo);
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, HBox botao){
        botao.getStyleClass().clear();
        botao.getStyleClass().add(estilo);
    }
    public static void alterarEstilo(String estilo, Button botao, ImageView imagem, boolean inverterCorParaBranco){
        botao.getStyleClass().clear();
        botao.getStyleClass().add(estilo);
        imagem.setEffect(null);        
        if(inverterCorParaBranco){
            ColorAdjust invertEffect = new ColorAdjust();
            invertEffect.setBrightness(1.0);
            imagem.setEffect(invertEffect);
        }
        else{
            ColorAdjust invertEffect = new ColorAdjust();
            invertEffect.setBrightness(-1.0);
            imagem.setEffect(invertEffect);
        }
    }

    public static void inverterCor(ImageView imagem, boolean inverterCorParaBranco){
        if(inverterCorParaBranco){
            ColorAdjust invertEffect = new ColorAdjust();
            invertEffect.setBrightness(1.0);
            imagem.setEffect(invertEffect);
        }
        else{
            ColorAdjust invertEffect = new ColorAdjust();
            invertEffect.setBrightness(-1.0);
            imagem.setEffect(invertEffect);
        }
    }
    public static void alterarImagem(ImageView view, Image imagem){
        view.setImage(imagem);
    }

    public static void alternarMenu(Node elemento) {
        if(elemento.isVisible()){
            elemento.setVisible(false); // invisível
            elemento.setManaged(false); // recolhe
        }
        else{
            elemento.setVisible(true); // visível
            elemento.setManaged(true); // expande
        }
    }
    public static void alternarMenu(Node elemento,  Group icone) {
        if(elemento.isVisible()){
            elemento.setVisible(false); // invisível
            elemento.setManaged(false); // recolhe
            icone.setRotate(-90);
        }
        else{
            elemento.setVisible(true); // visível
            elemento.setManaged(true); // expande
            icone.setRotate(90);
        }
    }
    public static void alternarMenu(Node elemento,  Group icone, int rotacaoAberto, int rotacaoFechado) {
        if(elemento.isVisible()){
            elemento.setVisible(false); // invisível
            elemento.setManaged(false); // recolhe
            icone.setRotate(rotacaoFechado);
        }
        else{
            elemento.setVisible(true); // visível
            elemento.setManaged(true); // expande
            icone.setRotate(rotacaoAberto);
        }
    }

    public static void fecharMenu(Node elemento) {
        if(elemento.isVisible()){
            elemento.setVisible(false); // invisível
            elemento.setManaged(false); // recolhe
            elemento.setDisable(true);
        }
    }
    public static void abrirMenu(Node elemento) {
        if(!elemento.isVisible()){
            elemento.setVisible(true);
            elemento.setManaged(true);
            elemento.setDisable(false);
        }
    }

    public static boolean checarCamposVazios(TextField field){
        alterarEstilo("caixa_texto", "caixa_texto_null", field);
        if(field.getText() == null || field.getText().isEmpty()){                      
            alterarEstilo("caixa_texto_null", "caixa_texto", field);
            field.setOnKeyPressed(event -> {
                event.consume();
                alterarEstilo("caixa_texto", "caixa_texto_null", field);
                field.setOnKeyPressed(null);
            });
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static boolean checarCamposVazios(@SuppressWarnings("rawtypes") SearchableComboBox field){
        if (field == null) return false;
        alterarEstilo("caixa_texto", "caixa_texto_null", field);
        if(field.getValue() == null){                      
            alterarEstilo("caixa_texto_null", "caixa_texto", field);
            javafx.beans.value.ChangeListener[] listenerHolder = new javafx.beans.value.ChangeListener[1];
            listenerHolder[0] = (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    alterarEstilo("caixa_texto", "caixa_texto_null", field);
                    field.valueProperty().removeListener(listenerHolder[0]);
                }
            };
            field.valueProperty().addListener(listenerHolder[0]);
            return true;
        }
        return false;
    }

    public static boolean checarCamposVaziosNoAction(@SuppressWarnings("rawtypes") SearchableComboBox field){
        alterarEstilo("caixa_texto", "caixa_texto_null", field);
        if(field.getValue() == null){                      
            alterarEstilo("caixa_texto_null", "caixa_texto", field);
            return true;
        }
        return false;
    }

    public static boolean checarCamposVazios(Label nomeImagem, HBox bordaImagem){
        if(nomeImagem==null || nomeImagem.getText().isEmpty()){
            alterarEstilo("restaurar_null", bordaImagem);
            return true;
        }
        return false;
    }

    public static boolean checarCamposVazios(ImageView imagem, String estilo, String antigo, Pane bordaImagem){
        if(imagem.getImage()==null){
            alterarEstilo(estilo, antigo, bordaImagem);
            return true;
        }
        return false;
    }

    public static void resetarCamposVazios(TextField field){
        alterarEstilo("caixa_texto", "caixa_texto_null", field);
    }
    public static void resetarCamposVazios(@SuppressWarnings("rawtypes") SearchableComboBox field){
        alterarEstilo("caixa_texto", "caixa_texto_null", field);
    }

    public static boolean marcarCampoInvalido(TextField field){
        if(field == null) return false;
        alterarEstilo("caixa_texto_null", "caixa_texto", field);
        field.setOnKeyPressed(event -> {
            alterarEstilo("caixa_texto", "caixa_texto_null", field);
            field.setOnKeyPressed(null);
        });
        return true;
    }

    @SuppressWarnings("unchecked")
    public static boolean marcarCampoInvalido(@SuppressWarnings("rawtypes") SearchableComboBox field){
        if(field == null) return false;
        alterarEstilo("caixa_texto_null", "caixa_texto", field);
        var acaoAnterior = field.getOnAction();
        field.setOnAction(event -> {
            alterarEstilo("caixa_texto", "caixa_texto_null", field);
            field.setOnAction(acaoAnterior);
            if (acaoAnterior != null) {
                acaoAnterior.handle(event);
            }
        });
        return true;
    }

    public static void aplicarBordasArredondadas(GridPane grid, double raio) {
        if (grid == null) return;
        
        Rectangle clip = new Rectangle();
        clip.setArcWidth(raio);
        clip.setArcHeight(raio);
        clip.widthProperty().bind(grid.widthProperty());
        clip.heightProperty().bind(grid.heightProperty());
        
        grid.setClip(clip);
    }

    public static void bloquearCamposParaVisualizacao(Parent root) {
        if (root == null) return;
        if (!root.getStyleClass().contains("modo_visualizacao")) {
            root.getStyleClass().add("modo_visualizacao");
        }
        bloquearNosRecursivo(root);
    }

    private static void bloquearNosRecursivo(Node node) {
        if (node == null) return;

        String id = node.getId();
        if ("barraNavegacao".equals(id) || "botoesAvancar".equals(id) ||
            "btnAvancar".equals(id) || "btnSair".equals(id) || "btnInicio".equals(id) ||
            "btnGerarPdf".equals(id) || "btnPreVisualizarPdf".equals(id) || "craneBtnAjudaTela".equals(id)) {
            return;
        }

        if (node instanceof javafx.scene.control.TextInputControl textInput) {
            textInput.setEditable(false);
            textInput.setFocusTraversable(false);
        } else if (node instanceof org.controlsfx.control.SearchableComboBox<?> combo) {
            combo.setDisable(true);
        } else if (node instanceof org.controlsfx.control.ToggleSwitch toggle) {
            toggle.setDisable(true);
        } else if (node instanceof javafx.scene.control.Button btn) {
            btn.setDisable(true);
        } else if (node instanceof javafx.scene.control.CheckBox check) {
            check.setDisable(true);
        } else if (node instanceof javafx.scene.control.RadioButton radio) {
            radio.setDisable(true);
        }

        if (node instanceof javafx.scene.control.ScrollPane scroll) {
            if (scroll.getContent() != null) {
                bloquearNosRecursivo(scroll.getContent());
            }
        } else if (node instanceof javafx.scene.Parent parent) {
            for (Node filho : parent.getChildrenUnmodifiable()) {
                bloquearNosRecursivo(filho);
            }
        }
    }

    public static void atualizarCabecalhoPlano(com.cranesystem.crane.dto.SessaoPlanoDTO sessao, HBox hboxInformacoes, Label labelSiglaCabecalho, Label labelMarginalCabecalho, Label labelDiaCabecalho) {
        if (hboxInformacoes == null) return;
        boolean exibir = sessao != null && (sessao.getEmEdicao() || sessao.getEmVisualizacao());
        hboxInformacoes.setVisible(exibir);
        hboxInformacoes.setManaged(exibir);
        if (!exibir) {
            return;
        }
        hboxInformacoes.setMinWidth(180.0);
        hboxInformacoes.setPrefWidth(360.0);
        hboxInformacoes.setMaxWidth(450.0);
        hboxInformacoes.setPrefHeight(40.0);
        hboxInformacoes.setSpacing(10.0);
        hboxInformacoes.setPadding(new javafx.geometry.Insets(0, 12, 0, 12));
        javafx.scene.layout.HBox.setHgrow(hboxInformacoes, javafx.scene.layout.Priority.SOMETIMES);

        com.cranesystem.crane.entity.PlanoRiggingEntity plano = sessao.getPlano();
        if (labelSiglaCabecalho != null) {
            String sigla = (plano != null && plano.getSiglaPlano() != null && !plano.getSiglaPlano().isBlank())
                ? plano.getSiglaPlano()
                : "-";
            labelSiglaCabecalho.setText(sigla);
            labelSiglaCabecalho.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        }
        if (labelMarginalCabecalho != null) {
            String marginal = (plano != null && plano.getDescMargObjeto() != null && !plano.getDescMargObjeto().isBlank())
                ? plano.getDescMargObjeto()
                : "-";
            labelMarginalCabecalho.setText(marginal);
            labelMarginalCabecalho.setTextOverrun(javafx.scene.control.OverrunStyle.ELLIPSIS);
            labelMarginalCabecalho.setTooltip(new javafx.scene.control.Tooltip(marginal));
        }
        if (labelDiaCabecalho != null) {
            String data = (plano != null && plano.getDataAbertura() != null)
                ? plano.getDataAbertura().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "-";
            labelDiaCabecalho.setText(data);
            labelDiaCabecalho.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        }
    }

    /**
     * Oculta automaticamente pílulas informativas (.caixa_resultado_da_busca) enquanto estiverem sem texto,
     * evitando blocos vazios renderizados na interface, e ajusta o tamanho da fonte caso venha grande do FXML.
     */
    public static void configurarVisibilidadeBadgesVazios(Node raiz) {
        if (raiz == null) return;
        if (raiz instanceof Label lbl && lbl.getStyleClass().contains("caixa_resultado_da_busca")) {
            if (!lbl.visibleProperty().isBound()) {
                lbl.visibleProperty().bind(javafx.beans.binding.Bindings.createBooleanBinding(
                    () -> lbl.getText() != null && !lbl.getText().trim().isEmpty(),
                    lbl.textProperty()
                ));
            }
            if (!lbl.managedProperty().isBound()) {
                lbl.managedProperty().bind(lbl.visibleProperty());
            }
            String st = lbl.getStyle();
            if (st != null && st.contains("-fx-font-size: 28")) {
                lbl.setStyle(st.replace("-fx-font-size: 28", "-fx-font-size: 15px"));
            }
        }
        if (raiz instanceof javafx.scene.Parent parent) {
            for (Node filho : parent.getChildrenUnmodifiable()) {
                configurarVisibilidadeBadgesVazios(filho);
            }
        }
        if (raiz instanceof javafx.scene.control.ScrollPane sp && sp.getContent() != null) {
            configurarVisibilidadeBadgesVazios(sp.getContent());
        }
    }

    /**
     * Melhora a velocidade de rolagem dos ScrollPanes em uma subárvore de interface,
     * mantendo a rolagem natural quando o conteúdo é menor que a área visível.
     */
    public static void configurarScrollSuave(Node raiz) {
        if (raiz == null) return;
        if (raiz instanceof javafx.scene.control.ScrollPane sp) {
            if (!Boolean.TRUE.equals(sp.getProperties().get("crane.scrollSuave"))
                    && !"scrollPaneCanvas".equals(sp.getId())) {
                sp.getProperties().put("crane.scrollSuave", Boolean.TRUE);
                sp.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, event -> {
                    if (event.getDeltaY() == 0 || event.isControlDown()) return;
                    Node content = sp.getContent();
                    if (content == null) return;
                    double contentHeight = content.getBoundsInLocal().getHeight();
                    double viewportHeight = sp.getViewportBounds().getHeight();
                    double scrollable = contentHeight - viewportHeight;
                    if (scrollable <= 0) return;

                    double deltaPixels = -event.getDeltaY() * 2.5;
                    double novoVvalue = sp.getVvalue() + (deltaPixels / scrollable);
                    sp.setVvalue(Math.max(0.0, Math.min(1.0, novoVvalue)));
                    event.consume();
                });
            }
        }
        if (raiz instanceof Parent parent) {
            for (Node filho : parent.getChildrenUnmodifiable()) {
                configurarScrollSuave(filho);
            }
        }
    }

    /**
     * Exibe um overlay modal com ProgressIndicator sobre a casca principal durante operações demoradas.
     */
    public static void mostrarCarregamento(String mensagem) {
        StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null) return;
        ocultarCarregamento();

        VBox caixa = new VBox(14);
        caixa.setAlignment(javafx.geometry.Pos.CENTER);
        caixa.setMinWidth(280);
        caixa.setMaxWidth(360);
        caixa.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        caixa.setStyle(
            "-fx-background-color: " + (com.cranesystem.crane.state.ContextoApp.darkTheme ? "#2b2b2b" : "#ffffff") + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + (com.cranesystem.crane.state.ContextoApp.darkTheme ? "#5a5a5a" : "#cccccc") + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
            + "-fx-padding: 20;"
        );

        javafx.scene.control.ProgressIndicator spinner = new javafx.scene.control.ProgressIndicator();
        spinner.setPrefSize(48, 48);

        Label texto = new Label(mensagem != null && !mensagem.isBlank() ? mensagem : "Processando...");
        texto.setStyle(
            "-fx-font-family: 'Montserrat Bold';"
            + "-fx-font-size: 14px;"
            + "-fx-text-fill: " + (com.cranesystem.crane.state.ContextoApp.darkTheme ? "#e0e0e0" : "#1e1e1e") + ";"
        );
        texto.setWrapText(true);
        texto.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        texto.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        texto.setAlignment(javafx.geometry.Pos.CENTER);

        caixa.getChildren().addAll(spinner, texto);

        StackPane overlay = new StackPane(caixa);
        overlay.setId("craneOverlayCarregamento");
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.45);");
        stack.getChildren().add(overlay);
    }

    /**
     * Remove o overlay de carregamento da casca principal, se estiver visível.
     */
    public static void ocultarCarregamento() {
        StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null) return;
        stack.getChildren().removeIf(node -> "craneOverlayCarregamento".equals(node.getId()));
    }

    /**
     * Permite acionar o botão #btnBuscar ao pressionar ENTER dentro de qualquer TextField do menu.
     */
    public static void configurarAtalhosBusca(Parent raiz) {
        if (raiz == null) return;
        Node alvo = raiz.lookup("#btnBuscar");
        if (alvo instanceof Button btnBuscar) {
            raiz.addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER
                        && event.getTarget() instanceof TextField) {
                    btnBuscar.fire();
                    event.consume();
                }
            });
        }
    }

    /**
     * Instala tooltips padrão em botões de ícone conhecidos que ainda não possuem tooltip.
     */
    public static void configurarTooltipsIcones(Node raiz) {
        if (raiz == null) return;
        if (raiz instanceof Button btn && btn.getTooltip() == null && btn.getId() != null) {
            String dica = switch (btn.getId()) {
                case "btnInicio" -> "Ir para a tela inicial";
                case "btnVoltar" -> "Voltar";
                case "btnEditar" -> "Editar";
                case "btnExcluir" -> "Excluir";
                case "btnDuplicarPlano" -> "Duplicar plano";
                default -> null;
            };
            if (dica != null) {
                btn.setTooltip(new javafx.scene.control.Tooltip(dica));
            }
        }
        if (raiz instanceof Parent parent) {
            for (Node filho : parent.getChildrenUnmodifiable()) {
                configurarTooltipsIcones(filho);
            }
        }
    }
}
