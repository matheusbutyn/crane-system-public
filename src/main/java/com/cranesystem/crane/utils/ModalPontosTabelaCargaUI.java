package com.cranesystem.crane.utils;

import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.entity.TabelaCargaEntity;
import com.cranesystem.crane.services.GradeTabelaCargaService;
import com.cranesystem.crane.services.GradeTabelaCargaService.PontoCapacidade;
import com.cranesystem.crane.state.ContextoApp;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Modal nativo para cadastrar, editar ou colar em lote os pontos numéricos
 * (Lança × Raio → Capacidade em kg) de uma Tabela de Carga.
 */
public final class ModalPontosTabelaCargaUI {

    private ModalPontosTabelaCargaUI() {}

    public static void abrir(TabelaCargaEntity tabela, Runnable aoSalvar) {
        StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null || tabela == null) return;

        List<PontoCapacidade> pontosEditaveis = new ArrayList<>(
            GradeTabelaCargaService.desserializar(tabela.getDadosParametrizados())
        );

        boolean dark = ContextoApp.darkTheme;
        String bgCard = dark ? "#242424" : "#ffffff";
        String bgItem = dark ? "#2f2f2f" : "#f4f6fb";
        String inputBg = dark ? "#1e1e1e" : "#ffffff";
        String borderCol = dark ? "#5a5a5a" : "#cfd6e0";
        String textMain = dark ? "#e6e6e6" : "#1e1e1e";
        String textMuted = dark ? "#b8b8b8" : "#4a5568";

        VBox modal = new VBox(12);
        modal.setMaxWidth(680);
        modal.setMaxHeight(580);
        modal.setPadding(new Insets(20, 22, 18, 22));
        modal.setStyle(
            "-fx-background-color: " + bgCard + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
        );

        String desc = (tabela.getDescricao() != null && !tabela.getDescricao().isBlank())
            ? tabela.getDescricao()
            : "Tabela sem descrição";

        Label lblTitulo = new Label("Pontos Parametrizados — " + desc);
        lblTitulo.setWrapText(true);
        lblTitulo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 16.5px; -fx-text-fill: " + textMain + ";");

        Label lblDica = new Label("Cadastre os pares Lança (m) × Raio (m) → Capacidade (kg) para sugestão e validação automática na Etapa 5.");
        lblDica.setWrapText(true);
        lblDica.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");

        // Linha de adição rápida
        TextField txtLanca = criarCampoNumerico("Lança (m)", inputBg, textMain, borderCol);
        TextField txtRaio = criarCampoNumerico("Raio (m)", inputBg, textMain, borderCol);
        TextField txtCap = criarCampoNumerico("Capacidade (kg)", inputBg, textMain, borderCol);
        txtLanca.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4, 2));
        txtRaio.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4, 2));
        txtCap.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(7, 2));

        Button btnAdd = new Button("+ ADICIONAR");
        btnAdd.setCursor(Cursor.HAND);
        btnAdd.setMinWidth(Region.USE_PREF_SIZE);
        btnAdd.setStyle(
            "-fx-background-color: #35a1ff; -fx-background-radius: 6;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11.5px;"
            + "-fx-padding: 8 14 8 14;"
        );

        HBox barraAdicionar = new HBox(8, txtLanca, txtRaio, txtCap, btnAdd);
        barraAdicionar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(txtLanca, Priority.ALWAYS);
        HBox.setHgrow(txtRaio, Priority.ALWAYS);
        HBox.setHgrow(txtCap, Priority.ALWAYS);

        // Área retrátil de colagem em lote (Excel / CSV)
        VBox boxLote = new VBox(6);
        boxLote.setVisible(false);
        boxLote.setManaged(false);
        boxLote.setPadding(new Insets(10));
        boxLote.setStyle("-fx-background-color: " + bgItem + "; -fx-background-radius: 8;");

        Label lblLote = new Label("Cole linhas no formato:  Lança ; Raio ; Capacidade(kg)   (aceita TAB do Excel, ';' ou espaço):");
        lblLote.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

        TextArea areaLote = new TextArea();
        areaLote.setPromptText("32,0\t12,0\t28500\n32,0\t14,0\t24500\n40,0\t16,0\t18200");
        areaLote.setPrefRowCount(4);
        areaLote.setStyle("-fx-control-inner-background: " + inputBg + "; -fx-text-fill: " + textMain + "; -fx-font-size: 12.5px;");

        Button btnImportarTexto = new Button("Importar Linhas");
        btnImportarTexto.setCursor(Cursor.HAND);
        btnImportarTexto.setStyle(
            "-fx-background-color: #5344DF; -fx-background-radius: 6;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11.5px; -fx-padding: 6 12 6 12;"
        );
        HBox rodapeLote = new HBox(btnImportarTexto);
        rodapeLote.setAlignment(Pos.CENTER_RIGHT);
        boxLote.getChildren().addAll(lblLote, areaLote, rodapeLote);

        // Lista de pontos cadastrados
        VBox listaVisual = new VBox(6);
        Label lblContador = new Label();
        lblContador.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

        Runnable renderizarLista = () -> {
            List<PontoCapacidade> ordenados = GradeTabelaCargaService.normalizarEOrdenar(pontosEditaveis);
            pontosEditaveis.clear();
            pontosEditaveis.addAll(ordenados);

            listaVisual.getChildren().clear();
            lblContador.setText(pontosEditaveis.size() + " ponto(s) cadastrado(s)");

            if (pontosEditaveis.isEmpty()) {
                Label vazio = new Label("Nenhum ponto numérico cadastrado ainda.");
                vazio.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + "; -fx-padding: 12;");
                listaVisual.getChildren().add(vazio);
                return;
            }

            for (PontoCapacidade p : new ArrayList<>(pontosEditaveis)) {
                HBox linha = new HBox(12);
                linha.setAlignment(Pos.CENTER_LEFT);
                linha.setPadding(new Insets(7, 12, 7, 12));
                linha.setStyle("-fx-background-color: " + bgItem + "; -fx-background-radius: 6;");

                Label l1 = new Label("Lança: " + ConversorNumericoUtils.formatarDoubleParaBr(p.getLanca()) + " m");
                l1.setMinWidth(130);
                l1.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12.5px; -fx-text-fill: " + textMain + ";");

                Label l2 = new Label("Raio: " + ConversorNumericoUtils.formatarDoubleParaBr(p.getRaio()) + " m");
                l2.setMinWidth(120);
                l2.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12.5px; -fx-text-fill: " + textMain + ";");

                Label l3 = new Label("Capacidade: " + ConversorNumericoUtils.formatarDoubleParaBr(p.getCapacidadeKg()) + " kg");
                l3.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12.5px; -fx-text-fill: #35a1ff;");
                HBox.setHgrow(l3, Priority.ALWAYS);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Button btnRem = new Button("✕");
                btnRem.setCursor(Cursor.HAND);
                btnRem.setStyle("-fx-background-color: transparent; -fx-text-fill: #db0008; -fx-font-weight: bold; -fx-padding: 2 6 2 6;");
                btnRem.setOnAction(ev -> {
                    pontosEditaveis.remove(p);
                    listaVisual.getChildren().remove(linha);
                    lblContador.setText(pontosEditaveis.size() + " ponto(s) cadastrado(s)");
                });

                linha.getChildren().addAll(l1, l2, l3, sp, btnRem);
                listaVisual.getChildren().add(linha);
            }
        };

        Runnable acaoAdicionar = () -> {
            Double l = ConversorNumericoUtils.formatarParaDouble(txtLanca.getText());
            Double r = ConversorNumericoUtils.formatarParaDouble(txtRaio.getText());
            Double c = ConversorNumericoUtils.formatarParaDouble(txtCap.getText());
            if (l == null || r == null || c == null || l <= 0 || r <= 0 || c <= 0) {
                return;
            }
            pontosEditaveis.add(new PontoCapacidade(l, r, c));
            txtRaio.clear();
            txtCap.clear();
            renderizarLista.run();
            txtRaio.requestFocus();
        };

        btnAdd.setOnAction(e -> acaoAdicionar.run());
        txtCap.setOnAction(e -> acaoAdicionar.run());

        btnImportarTexto.setOnAction(e -> {
            List<PontoCapacidade> novos = GradeTabelaCargaService.importarLinhasTexto(areaLote.getText());
            if (!novos.isEmpty()) {
                pontosEditaveis.addAll(novos);
                areaLote.clear();
                boxLote.setVisible(false);
                boxLote.setManaged(false);
                renderizarLista.run();
            }
        });

        HBox barraFerramentasLista = new HBox(10);
        barraFerramentasLista.setAlignment(Pos.CENTER_LEFT);

        Button btnToggleLote = new Button("Colar do Excel / Lote");
        btnToggleLote.setCursor(Cursor.HAND);
        btnToggleLote.setStyle(
            "-fx-background-color: transparent; -fx-border-color: #35a1ff; -fx-border-width: 1.2; -fx-border-radius: 6;"
            + "-fx-text-fill: #35a1ff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px; -fx-padding: 4 10 4 10;"
        );
        btnToggleLote.setOnAction(e -> {
            boolean vis = !boxLote.isVisible();
            boxLote.setVisible(vis);
            boxLote.setManaged(vis);
        });

        Button btnLimparTudo = new Button("Limpar Todos");
        btnLimparTudo.setCursor(Cursor.HAND);
        btnLimparTudo.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #db0008; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px; -fx-padding: 4 8 4 8;"
        );
        btnLimparTudo.setOnAction(e -> {
            pontosEditaveis.clear();
            renderizarLista.run();
        });

        Region espLista = new Region();
        HBox.setHgrow(espLista, Priority.ALWAYS);
        barraFerramentasLista.getChildren().addAll(lblContador, espLista, btnToggleLote, btnLimparTudo);

        renderizarLista.run();

        ScrollPane scroll = new ScrollPane(listaVisual);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        UIUtils.configurarScrollSuave(scroll);

        // Rodapé
        StackPane overlay = new StackPane();
        Runnable fecharModal = () -> stack.getChildren().remove(overlay);

        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);

        Button btnCancelar = new Button("CANCELAR");
        btnCancelar.setCursor(Cursor.HAND);
        btnCancelar.setStyle(
            "-fx-background-color: transparent; -fx-border-color: " + borderCol + ";"
            + "-fx-border-width: 1.5; -fx-border-radius: 8;"
            + "-fx-text-fill: " + textMain + "; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 8 16 8 16;"
        );
        btnCancelar.setOnAction(e -> fecharModal.run());

        Button btnSalvar = new Button("CONCLUIR PONTOS");
        btnSalvar.setCursor(Cursor.HAND);
        btnSalvar.setStyle(
            "-fx-background-color: #5344DF; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 8 18 8 18;"
        );
        btnSalvar.setOnAction(e -> {
            tabela.setDadosParametrizados(GradeTabelaCargaService.serializar(pontosEditaveis));
            fecharModal.run();
            if (aoSalvar != null) aoSalvar.run();
        });

        footer.getChildren().addAll(btnCancelar, btnSalvar);
        modal.getChildren().addAll(lblTitulo, lblDica, new Separator(), barraAdicionar, barraFerramentasLista, boxLote, scroll, new Separator(), footer);

        overlay.getChildren().add(modal);
        overlay.setId("craneModalPontosTabela");
        overlay.setPadding(new Insets(24));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.50);");
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) fecharModal.run();
        });
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fecharModal.run();
                e.consume();
            }
        });

        stack.getChildren().add(overlay);
        Platform.runLater(txtLanca::requestFocus);
    }

    private static TextField criarCampoNumerico(String prompt, String bg, String fg, String border) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color: " + bg + ";"
            + "-fx-text-fill: " + fg + ";"
            + "-fx-border-color: " + border + ";"
            + "-fx-border-radius: 6; -fx-background-radius: 6;"
            + "-fx-padding: 7 10 7 10; -fx-font-size: 12.5px;"
        );
        return tf;
    }
}
