package com.cranesystem.crane.utils;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.cranesystem.crane.state.ContextoApp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Exibe ajuda contextual nativa para cada tela do sistema a partir de /ajuda/ajuda_telas.json,
 * mantendo acesso ao manual HTML completo quando o usuário desejar.
 */
public final class AjudaContextualUtils {

    private static final String ID_BOTAO_AJUDA = "craneBtnAjudaTela";
    private static final String ID_OVERLAY_AJUDA = "craneOverlayAjuda";

    private static Map<String, AjudaTela> cacheAjuda;

    private AjudaContextualUtils() {}

    public static final class AjudaTela {
        public String titulo;
        public String resumo;
        public List<String> topicos;
    }

    /**
     * Injeta um botão discreto "?" ao lado do título da página (.titulo_da_pagina) quando presente.
     */
    public static void injetarBotaoAjuda(Parent tela, String caminhoTela) {
        if (tela == null) return;
        if (tela.lookup("#" + ID_BOTAO_AJUDA) != null) return;

        Label titulo = encontrarTituloPagina(tela);
        if (titulo == null || !(titulo.getParent() instanceof HBox cabecalho)) {
            return;
        }

        Button btnAjuda = new Button("?");
        btnAjuda.setId(ID_BOTAO_AJUDA);
        btnAjuda.setCursor(Cursor.HAND);
        btnAjuda.setFocusTraversable(false);
        btnAjuda.setMinSize(32, 32);
        btnAjuda.setPrefSize(32, 32);
        btnAjuda.setMaxSize(32, 32);
        btnAjuda.setTooltip(new Tooltip("Ajuda desta tela (F1)"));
        aplicarEstiloBotaoAjuda(btnAjuda);
        btnAjuda.setOnAction(e -> abrirAjuda(caminhoTela));

        int idx = cabecalho.getChildren().indexOf(titulo);
        HBox.setMargin(btnAjuda, new Insets(0, 0, 0, 8));
        cabecalho.getChildren().add(idx + 1, btnAjuda);
    }

    /**
     * Abre (ou fecha, se já estiver aberto) o modal de ajuda contextual da tela informada.
     */
    public static void abrirAjuda(String caminhoTela) {
        StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null) return;

        if (fecharAjudaSeAberta(stack)) {
            return;
        }

        AjudaTela dados = obterDadosTela(caminhoTela);
        boolean dark = ContextoApp.darkTheme;

        String bgCard = dark ? "#242424" : "#ffffff";
        String bgTopic = dark ? "#2f2f2f" : "#f4f6fb";
        String borderCol = dark ? "#5a5a5a" : "#d0d7e2";
        String textMain = dark ? "#e6e6e6" : "#1e1e1e";
        String textMuted = dark ? "#b8b8b8" : "#4a5568";

        VBox modal = new VBox(14);
        modal.setMaxWidth(640);
        modal.setMaxHeight(520);
        modal.setPadding(new Insets(20, 22, 18, 22));
        modal.setStyle(
            "-fx-background-color: " + bgCard + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
        );

        // Cabeçalho
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label(dados.titulo != null ? dados.titulo : "Ajuda da Tela");
        lblTitulo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 18px; -fx-text-fill: " + textMain + ";");
        lblTitulo.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badgeF1 = new Label("F1");
        badgeF1.setStyle(
            "-fx-background-color: " + (dark ? "#3a3a3a" : "#e8edf5") + ";"
            + "-fx-text-fill: " + textMuted + ";"
            + "-fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px;"
            + "-fx-padding: 3 8 3 8; -fx-background-radius: 6;"
        );

        Button btnFecharX = new Button("✕");
        btnFecharX.setCursor(Cursor.HAND);
        btnFecharX.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + textMuted + ";"
            + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 2 8 2 8;"
        );
        btnFecharX.setOnAction(e -> fecharAjudaSeAberta(stack));

        header.getChildren().addAll(lblTitulo, spacer, badgeF1, btnFecharX);

        Label lblResumo = new Label(dados.resumo != null ? dados.resumo : "");
        lblResumo.setWrapText(true);
        lblResumo.setStyle("-fx-font-size: 13.5px; -fx-text-fill: " + textMuted + ";");

        VBox listaTopicos = new VBox(8);
        listaTopicos.setPadding(new Insets(4, 2, 4, 2));
        if (dados.topicos != null) {
            for (String topico : dados.topicos) {
                HBox item = new HBox(10);
                item.setAlignment(Pos.TOP_LEFT);
                item.setPadding(new Insets(10, 12, 10, 12));
                item.setStyle(
                    "-fx-background-color: " + bgTopic + ";"
                    + "-fx-background-radius: 8;"
                );

                Label bullet = new Label("•");
                bullet.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 15px; -fx-text-fill: #5344DF;");

                Label txt = new Label(topico);
                txt.setWrapText(true);
                txt.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMain + ";");
                HBox.setHgrow(txt, Priority.ALWAYS);

                item.getChildren().addAll(bullet, txt);
                listaTopicos.getChildren().add(item);
            }
        }

        ScrollPane scroll = new ScrollPane(listaTopicos);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        UIUtils.configurarScrollSuave(scroll);

        // Rodapé
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);

        Button btnManual = new Button("Abrir Manual Completo");
        btnManual.setCursor(Cursor.HAND);
        btnManual.setStyle(
            "-fx-background-color: transparent;"
            + "-fx-border-color: #35a1ff; -fx-border-width: 1.5; -fx-border-radius: 8;"
            + "-fx-text-fill: #35a1ff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 14 8 14;"
        );
        btnManual.setOnAction(e -> AjudaUtils.abrirManualUsuario());

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        Button btnOk = new Button("Fechar (ESC)");
        btnOk.setCursor(Cursor.HAND);
        btnOk.setStyle(
            "-fx-background-color: #5344DF; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 18 8 18;"
        );
        btnOk.setOnAction(e -> fecharAjudaSeAberta(stack));

        footer.getChildren().addAll(btnManual, footerSpacer, btnOk);

        modal.getChildren().addAll(header, new Separator(), lblResumo, scroll, new Separator(), footer);

        StackPane overlay = new StackPane(modal);
        overlay.setId(ID_OVERLAY_AJUDA);
        overlay.setPadding(new Insets(24));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.50);");
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) {
                fecharAjudaSeAberta(stack);
            }
        });
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.F1) {
                fecharAjudaSeAberta(stack);
                e.consume();
            }
        });

        stack.getChildren().add(overlay);
        btnOk.requestFocus();
    }

    public static boolean fecharAjudaSeAberta(StackPane stack) {
        if (stack == null) return false;
        return stack.getChildren().removeIf(node -> ID_OVERLAY_AJUDA.equals(node.getId()));
    }

    private static Label encontrarTituloPagina(Node raiz) {
        if (raiz instanceof Label lbl && lbl.getStyleClass().contains("titulo_da_pagina")) {
            return lbl;
        }
        if (raiz instanceof Parent parent) {
            for (Node filho : parent.getChildrenUnmodifiable()) {
                Label achado = encontrarTituloPagina(filho);
                if (achado != null) return achado;
            }
        }
        return null;
    }

    private static void aplicarEstiloBotaoAjuda(Button btn) {
        boolean dark = ContextoApp.darkTheme;
        String bg = dark ? "#2f2f2f" : "#ffffff";
        String fg = dark ? "#e0e0e0" : "#1e1e1e";
        String border = dark ? "#5a5a5a" : "#000000";
        btn.setStyle(
            "-fx-background-color: " + bg + ";"
            + "-fx-text-fill: " + fg + ";"
            + "-fx-border-color: " + border + ";"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 16;"
            + "-fx-background-radius: 16;"
            + "-fx-font-family: 'Montserrat Bold';"
            + "-fx-font-size: 14px;"
            + "-fx-padding: 0;"
        );
    }

    private static synchronized AjudaTela obterDadosTela(String caminhoTela) {
        if (cacheAjuda == null) {
            cacheAjuda = carregarMapa();
        }
        if (caminhoTela != null && cacheAjuda.containsKey(caminhoTela)) {
            return cacheAjuda.get(caminhoTela);
        }
        AjudaTela padrao = cacheAjuda.get("default");
        if (padrao != null) {
            return padrao;
        }
        AjudaTela fallback = new AjudaTela();
        fallback.titulo = "Ajuda da Tela";
        fallback.resumo = "Consulte o manual completo para mais detalhes.";
        fallback.topicos = List.of("Pressione F1 para abrir a ajuda contextual.");
        return fallback;
    }

    private static Map<String, AjudaTela> carregarMapa() {
        try (InputStream in = AjudaContextualUtils.class.getResourceAsStream("/ajuda/ajuda_telas.json")) {
            if (in != null) {
                Type tipo = new TypeToken<Map<String, AjudaTela>>() {}.getType();
                Map<String, AjudaTela> mapa = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), tipo);
                if (mapa != null) {
                    return mapa;
                }
            }
        } catch (Exception e) {
            System.err.println("[AjudaContextualUtils] Erro ao carregar ajuda_telas.json: " + e.getMessage());
        }
        return Map.of();
    }
}
