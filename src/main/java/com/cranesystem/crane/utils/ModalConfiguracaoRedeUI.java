package com.cranesystem.crane.utils;

import java.io.File;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import com.cranesystem.crane.config.ConfiguracaoBanco;
import com.cranesystem.crane.config.ConfiguracaoBanco.ResultadoTesteConexao;
import com.cranesystem.crane.config.GerenciadorPostgresEmbutido;
import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.state.ContextoApp;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Interface de configuração de Banco de Dados e Modo em Rede Local (Multiusuário),
 * utilizável tanto dentro do aplicativo (overlay) quanto na recuperação de falha de inicialização.
 */
public final class ModalConfiguracaoRedeUI {

    private ModalConfiguracaoRedeUI() {}

    public static void abrirOverlay() {
        StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null) return;

        StackPane overlay = new StackPane();
        Runnable fechar = () -> stack.getChildren().remove(overlay);

        VBox conteudo = construirPainel(
            stack.getScene() != null ? stack.getScene().getWindow() : null,
            fechar,
            () -> {
                fechar.run();
                AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                    "Configuração Salva",
                    "Parâmetros de Banco e Rede atualizados!",
                    "Reinicie o aplicativo para aplicar completamente a nova conexão e a pasta de imagens."
                ));
            }
        );

        overlay.getChildren().add(conteudo);
        overlay.setId("craneModalConfigRede");
        overlay.setPadding(new Insets(24));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.52);");
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) fechar.run();
        });
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fechar.run();
                e.consume();
            }
        });

        stack.getChildren().add(overlay);
    }

    /**
     * Exibe janela autônoma (bloqueante) durante a inicialização caso o banco padrão falhe.
     * @return true se o usuário salvou novas configurações para tentar reconectar.
     */
    public static boolean abrirJanelaRecuperacaoInicial(Image icone) {
        AtomicBoolean salvou = new AtomicBoolean(false);
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Crane System — Configurar Conexão de Banco / Rede");
        if (icone != null) {
            dialog.getIcons().add(icone);
        }

        VBox painel = construirPainel(
            dialog,
            dialog::close,
            () -> {
                salvou.set(true);
                dialog.close();
            }
        );

        StackPane root = new StackPane(painel);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: " + (ContextoApp.darkTheme ? "#1a1a1a" : "#eceff4") + ";");

        Scene scene = new Scene(root, 640, 560);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) dialog.close();
        });
        dialog.setScene(scene);
        dialog.showAndWait();
        return salvou.get();
    }

    private static VBox construirPainel(Window janelaPai, Runnable aoCancelar, Runnable aoSalvarComSucesso) {
        boolean dark = ContextoApp.darkTheme;
        String bgCard = dark ? "#242424" : "#ffffff";
        String bgBox = dark ? "#2f2f2f" : "#f4f6fb";
        String inputBg = dark ? "#1e1e1e" : "#ffffff";
        String borderCol = dark ? "#5a5a5a" : "#cfd6e0";
        String textMain = dark ? "#e6e6e6" : "#1e1e1e";
        String textMuted = dark ? "#b8b8b8" : "#4a5568";

        Properties salvas = ConfiguracaoBanco.obterPropriedadesSalvas();
        boolean modoRedeInicial = ConfiguracaoBanco.isModoRede();

        VBox modal = new VBox(12);
        modal.setMaxWidth(600);
        modal.setMaxHeight(Region.USE_PREF_SIZE);
        modal.setPadding(new Insets(20, 22, 18, 22));
        modal.setStyle(
            "-fx-background-color: " + bgCard + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
        );

        Label lblTitulo = new Label("Conexão do Banco de Dados e Rede Local");
        lblTitulo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 17px; -fx-text-fill: " + textMain + ";");

        Label lblSub = new Label("Alterne entre o banco local/portátil desta máquina ou um servidor PostgreSQL compartilhado em rede.");
        lblSub.setWrapText(true);
        lblSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");

        ToggleGroup grupoModo = new ToggleGroup();
        RadioButton rbLocal = new RadioButton("Modo Local / Portátil (padrão desta máquina)");
        rbLocal.setToggleGroup(grupoModo);
        rbLocal.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12.5px; -fx-text-fill: " + textMain + ";");

        RadioButton rbRede = new RadioButton("Servidor em Rede Local / Multiusuário");
        rbRede.setToggleGroup(grupoModo);
        rbRede.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12.5px; -fx-text-fill: " + textMain + ";");

        if (modoRedeInicial) rbRede.setSelected(true);
        else rbLocal.setSelected(true);

        VBox boxModo = new VBox(8, rbLocal, rbRede);
        boxModo.setPadding(new Insets(10, 12, 10, 12));
        boxModo.setStyle("-fx-background-color: " + bgBox + "; -fx-background-radius: 8;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        TextField txtHost = criarInput(salvas.getProperty("host", "localhost"), "Ex.: 192.168.1.100", inputBg, textMain, borderCol);
        TextField txtPorta = criarInput(salvas.getProperty("porta", "5432"), "5432", inputBg, textMain, borderCol);
        txtPorta.setPrefWidth(100);
        TextField txtBanco = criarInput(salvas.getProperty("banco", "banco_plano_rigging"), "banco_plano_rigging", inputBg, textMain, borderCol);
        TextField txtUsuario = criarInput(salvas.getProperty("usuario", "postgres"), "postgres", inputBg, textMain, borderCol);

        PasswordField txtSenha = new PasswordField();
        txtSenha.setText(salvas.getProperty("senha", "1234"));
        txtSenha.setStyle(
            "-fx-background-color: " + inputBg + "; -fx-text-fill: " + textMain + ";"
            + "-fx-border-color: " + borderCol + "; -fx-border-radius: 6; -fx-background-radius: 6;"
            + "-fx-padding: 7 10 7 10; -fx-font-size: 12.5px;"
        );

        TextField txtPastaImagens = criarInput(salvas.getProperty("pasta_imagens", ""), "Opcional: ex. /mnt/rede/crane_imagens", inputBg, textMain, borderCol);
        HBox.setHgrow(txtPastaImagens, Priority.ALWAYS);

        Button btnEscolherPasta = new Button("Pasta...");
        btnEscolherPasta.setCursor(Cursor.HAND);
        btnEscolherPasta.setMinWidth(Region.USE_PREF_SIZE);
        btnEscolherPasta.setStyle(
            "-fx-background-color: transparent; -fx-border-color: " + borderCol + "; -fx-border-width: 1.3; -fx-border-radius: 6;"
            + "-fx-text-fill: " + textMain + "; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11.5px; -fx-padding: 6 12 6 12;"
        );
        btnEscolherPasta.setOnAction(e -> {
            DirectoryChooser dc = new DirectoryChooser();
            dc.setTitle("Selecionar Pasta Compartilhada de Imagens");
            File escolhida = dc.showDialog(janelaPai);
            if (escolhida != null) {
                txtPastaImagens.setText(escolhida.getAbsolutePath());
            }
        });

        HBox linhaPasta = new HBox(8, txtPastaImagens, btnEscolherPasta);
        linhaPasta.setAlignment(Pos.CENTER_LEFT);

        GridPane.setHgrow(txtHost, Priority.ALWAYS);
        GridPane.setHgrow(txtBanco, Priority.ALWAYS);
        GridPane.setHgrow(txtUsuario, Priority.ALWAYS);
        GridPane.setHgrow(txtSenha, Priority.ALWAYS);
        GridPane.setHgrow(linhaPasta, Priority.ALWAYS);

        grid.add(criarLabelCampo("Host / IP:", textMain), 0, 0);
        grid.add(txtHost, 1, 0);
        grid.add(criarLabelCampo("Porta:", textMain), 2, 0);
        grid.add(txtPorta, 3, 0);

        grid.add(criarLabelCampo("Banco:", textMain), 0, 1);
        grid.add(txtBanco, 1, 1, 3, 1);

        grid.add(criarLabelCampo("Usuário:", textMain), 0, 2);
        grid.add(txtUsuario, 1, 2);
        grid.add(criarLabelCampo("Senha:", textMain), 2, 2);
        grid.add(txtSenha, 3, 2);

        grid.add(criarLabelCampo("Imagens Rede:", textMain), 0, 3);
        grid.add(linhaPasta, 1, 3, 3, 1);

        Runnable atualizarHabilitacaoCampos = () -> {
            boolean rede = rbRede.isSelected();
            grid.setDisable(!rede);
            grid.setOpacity(rede ? 1.0 : 0.55);
        };
        grupoModo.selectedToggleProperty().addListener((obs, o, n) -> atualizarHabilitacaoCampos.run());
        atualizarHabilitacaoCampos.run();

        Label lblStatusTeste = new Label();
        lblStatusTeste.setWrapText(true);
        lblStatusTeste.setVisible(false);
        lblStatusTeste.setManaged(false);

        Button btnTestar = new Button("TESTAR CONEXÃO");
        btnTestar.setCursor(Cursor.HAND);
        btnTestar.setStyle(
            "-fx-background-color: #35a1ff; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 8 14 8 14;"
        );
        btnTestar.setOnAction(e -> {
            btnTestar.setDisable(true);
            lblStatusTeste.setVisible(true);
            lblStatusTeste.setManaged(true);
            lblStatusTeste.setText("Testando conexão...");
            lblStatusTeste.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

            boolean rede = rbRede.isSelected();
            String h = rede ? txtHost.getText() : ConfiguracaoBanco.host();
            String p = rede ? txtPorta.getText() : ConfiguracaoBanco.porta();
            String b = rede ? txtBanco.getText() : ConfiguracaoBanco.nomeBanco();
            String u = rede ? txtUsuario.getText() : ConfiguracaoBanco.usuario();
            String s = rede ? txtSenha.getText() : ConfiguracaoBanco.senha();

            Thread t = new Thread(() -> {
                if (!rede) {
                    GerenciadorPostgresEmbutido.iniciarSeDisponivel();
                }
                ResultadoTesteConexao res = ConfiguracaoBanco.testarConexao(
                    rede ? h : ConfiguracaoBanco.host(),
                    rede ? p : ConfiguracaoBanco.porta(),
                    rede ? b : ConfiguracaoBanco.nomeBanco(),
                    rede ? u : ConfiguracaoBanco.usuario(),
                    rede ? s : ConfiguracaoBanco.senha()
                );
                Platform.runLater(() -> {
                    btnTestar.setDisable(false);
                    lblStatusTeste.setText((res.sucesso() ? "✓ " : "✕ ") + res.mensagem());
                    lblStatusTeste.setStyle(
                        "-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 6 10 6 10; -fx-background-radius: 6;"
                        + (res.sucesso()
                            ? "-fx-background-color: rgba(46,204,113,0.18); -fx-text-fill: #2ecc71;"
                            : "-fx-background-color: rgba(219,0,8,0.18); -fx-text-fill: #ff4d4d;")
                    );
                });
            }, "Crane-TestDB");
            t.setDaemon(true);
            t.start();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnCancelar = new Button("CANCELAR");
        btnCancelar.setCursor(Cursor.HAND);
        btnCancelar.setStyle(
            "-fx-background-color: transparent; -fx-border-color: " + borderCol + "; -fx-border-width: 1.5; -fx-border-radius: 8;"
            + "-fx-text-fill: " + textMain + "; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 8 16 8 16;"
        );
        btnCancelar.setOnAction(e -> {
            if (aoCancelar != null) aoCancelar.run();
        });

        Button btnSalvar = new Button("SALVAR");
        btnSalvar.setCursor(Cursor.HAND);
        btnSalvar.setStyle(
            "-fx-background-color: #5344DF; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-padding: 8 18 8 18;"
        );
        btnSalvar.setOnAction(e -> {
            try {
                ConfiguracaoBanco.salvarConfiguracao(
                    rbRede.isSelected(),
                    txtHost.getText(),
                    txtPorta.getText(),
                    txtBanco.getText(),
                    txtUsuario.getText(),
                    txtSenha.getText(),
                    txtPastaImagens.getText()
                );
                if (!rbRede.isSelected()) {
                    GerenciadorPostgresEmbutido.iniciarSeDisponivel();
                }
                if (aoSalvarComSucesso != null) aoSalvarComSucesso.run();
            } catch (Exception ex) {
                lblStatusTeste.setVisible(true);
                lblStatusTeste.setManaged(true);
                lblStatusTeste.setText("Erro ao salvar banco.properties: " + ex.getMessage());
                lblStatusTeste.setStyle("-fx-text-fill: #ff4d4d; -fx-font-size: 12px;");
            }
        });

        HBox footer = new HBox(10, btnTestar, spacer, btnCancelar, btnSalvar);
        footer.setAlignment(Pos.CENTER_LEFT);

        modal.getChildren().addAll(lblTitulo, lblSub, new Separator(), boxModo, grid, lblStatusTeste, new Separator(), footer);
        return modal;
    }

    private static Label criarLabelCampo(String texto, String cor) {
        Label l = new Label(texto);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px; -fx-text-fill: " + cor + ";");
        return l;
    }

    private static TextField criarInput(String valor, String prompt, String bg, String fg, String border) {
        TextField tf = new TextField(valor != null ? valor : "");
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color: " + bg + "; -fx-text-fill: " + fg + ";"
            + "-fx-border-color: " + border + "; -fx-border-radius: 6; -fx-background-radius: 6;"
            + "-fx-padding: 7 10 7 10; -fx-font-size: 12.5px;"
        );
        return tf;
    }
}
