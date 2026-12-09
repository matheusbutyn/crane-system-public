package com.cranesystem.crane.controller.card;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.gerenciamento.plano.TelaConsultarPlanosController;
import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.dao.PlanoRiggingDAO;
import com.cranesystem.crane.dto.PlanoCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.services.GeradorPDF;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CardPlanoController {
    @FXML private Label textoDescricaoPlano;
    @FXML private Label textoEmpresaExec;
    @FXML private Label textoGuindaste;
    @FXML private Label textoLimiar;
    @FXML private Label textoStatus;
    @FXML private Label textoSigla;
    @FXML private Label textoData;
    @FXML private Button btnRevisaoCard;
    @FXML private Button btnNovaRevisaoPlano;
    @FXML private HBox botoesEdicao;
    @FXML private Button btnDuplicarPlano;
    @FXML private ImageView iconeDuplicar;
    @FXML private ImageView iconeEditar;
    @FXML private ImageView iconeExcluir;
    @FXML private VBox vboxCard;
    @FXML private Button btnGerarPdf;
    @FXML private Button btnVisualizarPlano;

    private PlanoCardDTO plano;
    private PlanoRiggingDAO planoDao = new PlanoRiggingDAO();
    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private void initialize() {
        vboxCard.getStylesheets().remove(UIUtils.lightTheme);
        vboxCard.getStylesheets().remove(UIUtils.darkTheme);
        if (ContextoApp.darkTheme) {
            vboxCard.getStylesheets().add(UIUtils.darkTheme);
        } else {
            vboxCard.getStylesheets().add(UIUtils.lightTheme);
        }
        if (iconeExcluir != null) {
            iconeExcluir.setImage(CacheImagensUtils.LIXEIRA);
        }
        if (iconeEditar != null) {
            iconeEditar.setImage(CacheImagensUtils.LAPIS);
        }
        if (iconeDuplicar != null) {
            iconeDuplicar.setImage(CacheImagensUtils.DUPLICAR);
        }
        setControllerB();
    }

    public void setControllerB() {
        var controlador = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (controlador != null) {
            botoesEdicao.visibleProperty().bind(controlador.labelVisibleProperty());
        }
    }

    public void preencherDados(PlanoCardDTO plano) {
        this.plano = plano;
        textoDescricaoPlano.setText(plano.getDescricaoPlano() != null ? plano.getDescricaoPlano() : "-");
        textoEmpresaExec.setText(plano.getNomeEmpresaExec() != null ? plano.getNomeEmpresaExec() : "-");
        textoGuindaste.setText(plano.getNomeGuindaste() != null ? plano.getNomeGuindaste() : "-");
        textoLimiar.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getLimiarSeguranca()) + " %");
        textoStatus.setText(plano.getStatusPlano() != null ? plano.getStatusPlano() : "-");
        textoSigla.setText(plano.getSiglaPlano() != null ? plano.getSiglaPlano() : "-");
        if (btnRevisaoCard != null) {
            int ri = plano.getRevisaoInt() != null ? plano.getRevisaoInt() : 0;
            int re = plano.getRevisaoExt() != null ? plano.getRevisaoExt() : 0;
            int total = plano.getTotalRevisoes() != null ? plano.getTotalRevisoes() : 1;
            String sufixoTotal = total > 1 ? " (" + total + " versões)" : "";
            btnRevisaoCard.setText("REV. INT " + ri + " | EXT " + re + sufixoTotal);
            String dica = "Clique para ver o histórico de revisões desta sigla";
            if (plano.getMotivoRevisao() != null && !plano.getMotivoRevisao().isBlank()) {
                dica = "Motivo: " + plano.getMotivoRevisao() + "\n(" + dica + ")";
            }
            btnRevisaoCard.setTooltip(new javafx.scene.control.Tooltip(dica));
        }
        if (btnNovaRevisaoPlano != null) {
            btnNovaRevisaoPlano.setTooltip(new javafx.scene.control.Tooltip("Gerar nova revisão mantendo a mesma sigla"));
        }
        if (plano.getDataAbertura() != null) {
            textoData.setText(plano.getDataAbertura().format(FORMATADOR_DATA));
        } else {
            textoData.setText("-");
        }
    }

    @FXML private void gerarPdfPlanoRigging() {
        if ("Pendente".equalsIgnoreCase(plano.getStatusPlano())) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Atenção",
                "Plano com Status PENDENTE",
                "Este plano possui pendências de segurança ou operacionais (limiar acima de 100% ou dados em aberto). NÃO é permitido gerar o PDF de um plano pendente."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return;
        }
        SessaoPlanoDTO sessaoAtual = planoDao.carregarSessaoPlanoPorId(plano.getCodPlano());
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar Plano de Rigging para PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documento PDF (*.pdf)", "*.pdf"));
        String sigla = (sessaoAtual != null && sessaoAtual.getPlano() != null) ? sessaoAtual.getPlano().getSiglaPlano() : null;
        if (sigla == null || sigla.trim().isEmpty()) {
            sigla = "Plano_Rigging";
        } else {
            sigla = "Plano_Rigging_" + sigla.replaceAll("[^a-zA-Z0-9_.-]", "_");
        }
        fileChooser.setInitialFileName(sigla + ".pdf");

        Stage stage = (Stage) btnGerarPdf.getScene().getWindow();
        File destinoPdf = fileChooser.showSaveDialog(stage);

        if (destinoPdf == null) {
            return;
        }
        if (btnGerarPdf != null) {
            btnGerarPdf.setDisable(true);
            btnGerarPdf.setText("Gerando PDF...");
        }
        if (stage.getScene() != null) {
            stage.getScene().setCursor(Cursor.WAIT);
        }
        UIUtils.mostrarCarregamento("Gerando PDF...");
        Thread threadGeracao = new Thread(() -> {
            try {
                GeradorPDF.gerarPDF(sessaoAtual, destinoPdf);
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnGerarPdf != null) {
                        btnGerarPdf.setDisable(false);
                        btnGerarPdf.setText("GERAR PDF");
                    }
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);                             
                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Sucesso",
                        "PDF Gerado com Sucesso!",
                        "Arquivo salvo em:\n" + destinoPdf.getAbsolutePath()
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnGerarPdf != null) {
                        btnGerarPdf.setDisable(false);
                        btnGerarPdf.setText("GERAR PDF");
                    }
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Erro",
                        "Falha ao Gerar PDF",
                        "Ocorreu um erro ao gerar o arquivo PDF: " + (e.getMessage() != null ? e.getMessage() : "Erro desconhecido.")
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
                });
            }
        });
        threadGeracao.setDaemon(true);
        threadGeracao.start();
    }

    @FXML public void duplicarPlano() {
        com.cranesystem.crane.utils.GerenciadorRascunhosUI.pausarSessaoAtivaEmRascunhoSeNecessario();

        AlertaPedirConfirmacaoDados alertaConfirmacao = new AlertaPedirConfirmacaoDados(
            "Duplicar Plano",
            "Deseja criar uma cópia deste plano de rigging?",
            "Plano:",
            "Guindaste:",
            "Status:",
            (plano.getDescricaoPlano() != null ? plano.getDescricaoPlano() : "Plano") + " (" + (plano.getSiglaPlano() != null ? plano.getSiglaPlano() : "-") + ")",
            plano.getNomeGuindaste() != null ? plano.getNomeGuindaste() : "-",
            plano.getStatusPlano() != null ? plano.getStatusPlano() : "-",
            null
        );

        boolean confirmou = AlertaUtils.getInstancia().pedirConfirmacao(alertaConfirmacao);
        if (!confirmou) {
            return;
        }

        TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (tela != null) {
            tela.setResultadoBusca("Duplicando plano...");
        }

        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            SessaoPlanoDTO sessao = planoDao.carregarSessaoPlanoPorId(plano.getCodPlano());
            if (sessao != null) {
                if (tela != null) {
                    tela.fecharTela();
                }

                // Desvincula IDs do banco para caracterizar novo plano
                if (sessao.getPlano() != null) {
                    sessao.getPlano().setCodPlano(null);
                    sessao.getPlano().setDataAbertura(LocalDateTime.now());
                    sessao.getPlano().setDataModificacao(LocalDateTime.now());
                    sessao.getPlano().setRevisaoInt(0);
                    sessao.getPlano().setRevisaoExt(0);
                    sessao.getPlano().setCodPlanoOrigem(null);
                    sessao.getPlano().setMotivoRevisao(null);
                    sessao.getPlano().setStatusPlano("Pendente");

                    // Sugere nova sigla sequencial única
                    String novaSigla = planoDao.sugerirProximaSiglaPlano();
                    sessao.getPlano().setSiglaPlano(novaSigla);

                    String desc = sessao.getPlano().getDescObjeto();
                    if (desc != null && !desc.endsWith("(Cópia)")) {
                        String sufixo = " (Cópia)";
                        int maxBaseLen = 80 - sufixo.length();
                        String baseDesc = desc.length() > maxBaseLen ? desc.substring(0, maxBaseLen).trim() : desc;
                        sessao.getPlano().setDescObjeto(baseDesc + sufixo);
                    }
                }

                if (sessao.getConfiguracao() != null) {
                    sessao.getConfiguracao().setCodConfig(null);
                }

                if (sessao.getEquipamentosPlano() != null) {
                    for (PlanoEquipamentoEntity eq : sessao.getEquipamentosPlano()) {
                        eq.setCodPlanoEq(null);
                        eq.setCodPlano(null);
                    }
                }

                sessao.setEmEdicao(false);
                sessao.setEmVisualizacao(false);

                sessao.resetarEstadoValidacaoENavegacao();
                ContextoApp.getInstancia().setSessaoPlano(sessao);
                ContextoApp.getInstancia().setPlanoManipulado(null);
                Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
            } else {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Falha ao duplicar plano",
                    "Não foi possível recuperar os dados do plano original."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            }
        });
        pause.play();
    }

    @FXML public void editarPlano() {
        TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        com.cranesystem.crane.utils.GerenciadorRascunhosUI.pausarSessaoAtivaEmRascunhoSeNecessario();
        if (tela != null) {
            tela.setResultadoBusca("Carregando...");
        }
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            SessaoPlanoDTO sessao = planoDao.carregarSessaoPlanoPorId(plano.getCodPlano());
            if (sessao != null) {
                if (tela != null) {
                    tela.fecharTela();
                }
                sessao.setEmEdicao(true);
                sessao.setEmVisualizacao(false);
                sessao.resetarEstadoValidacaoENavegacao();
                ContextoApp.getInstancia().setSessaoPlano(sessao);
                ContextoApp.getInstancia().setPlanoManipulado(plano);
                Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
            } else {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Falha ao carregar plano",
                    "Não foi possível recuperar os dados deste plano de rigging."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            }
        });
        pause.play();
    }

    @FXML public void excluirPlano() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Plano",
            "Tem certeza que deseja excluir este plano de rigging?",
            "Descrição:",
            "Guindaste:",
            "Data de Abertura:",
            plano.getDescricaoPlano() != null ? plano.getDescricaoPlano() : "-",
            plano.getNomeGuindaste() != null ? plano.getNomeGuindaste() : "-",
            plano.getDataAbertura() != null ? plano.getDataAbertura().format(FORMATADOR_DATA) : "-",
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if (confirmacao) {
            boolean deletou = planoDao.deletarPlanoCompleto(plano.getCodPlano());
            if (deletou) {
                TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
                if (tela != null) {
                    tela.removerPlanoDaTela(plano);
                }
            } else {
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Erro",
                    "Falha na exclusão!",
                    "Erro ao deletar no banco de dados"
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }
        }
    }

    @FXML private void visualizarPlanoRigging() {
        TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (tela != null) {
            tela.setResultadoBusca("Carregando plano para visualização...");
        }
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            SessaoPlanoDTO sessao = planoDao.carregarSessaoPlanoPorId(plano.getCodPlano());
            if (sessao != null) {
                if (tela != null) {
                    tela.fecharTela();
                }
                sessao.resetarEstadoValidacaoENavegacao();
                ContextoApp.getInstancia().iniciarVisualizacao(sessao);
                ContextoApp.getInstancia().setPlanoManipulado(plano);
                Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
            } else {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Falha ao carregar plano",
                    "Não foi possível recuperar os dados deste plano de rigging."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            }
        });
        pause.play();
    }

    @FXML public void gerarNovaRevisao() {
        com.cranesystem.crane.utils.GerenciadorRascunhosUI.pausarSessaoAtivaEmRascunhoSeNecessario();

        javafx.scene.layout.StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null || plano == null) return;

        int revIntAtual = plano.getRevisaoInt() != null ? plano.getRevisaoInt() : 0;
        int revExtAtual = plano.getRevisaoExt() != null ? plano.getRevisaoExt() : 0;
        String sigla = plano.getSiglaPlano() != null ? plano.getSiglaPlano() : "";

        int[] proxInt = planoDao.calcularProximaRevisao(sigla, revIntAtual, revExtAtual, false);
        int[] proxExt = planoDao.calcularProximaRevisao(sigla, revIntAtual, revExtAtual, true);

        boolean dark = ContextoApp.darkTheme;
        String bgCard = dark ? "#242424" : "#ffffff";
        String borderCol = dark ? "#5a5a5a" : "#d0d7e2";
        String textMain = dark ? "#e6e6e6" : "#1e1e1e";
        String textMuted = dark ? "#b8b8b8" : "#4a5568";
        String inputBg = dark ? "#1e1e1e" : "#f7f9fc";

        VBox modal = new VBox(14);
        modal.setMaxWidth(540);
        modal.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        modal.setPadding(new javafx.geometry.Insets(20, 22, 18, 22));
        modal.setStyle(
            "-fx-background-color: " + bgCard + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
        );

        Label lblTitulo = new Label("Gerar Nova Revisão — " + sigla);
        lblTitulo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 17px; -fx-text-fill: " + textMain + ";");
        lblTitulo.setWrapText(true);

        Label lblAtual = new Label("Versão base selecionada: Revisão Interna " + revIntAtual + " | Externa " + revExtAtual);
        lblAtual.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");

        javafx.scene.control.ToggleGroup grupo = new javafx.scene.control.ToggleGroup();
        javafx.scene.control.RadioButton rbInterna = new javafx.scene.control.RadioButton(
            "Revisão Interna (+1)  →  Int " + proxInt[0] + " | Ext " + proxInt[1]
        );
        rbInterna.setToggleGroup(grupo);
        rbInterna.setSelected(true);
        rbInterna.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 13px; -fx-text-fill: " + textMain + ";");

        javafx.scene.control.RadioButton rbExterna = new javafx.scene.control.RadioButton(
            "Revisão Externa (+1)  →  Int " + proxExt[0] + " | Ext " + proxExt[1]
        );
        rbExterna.setToggleGroup(grupo);
        rbExterna.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 13px; -fx-text-fill: " + textMain + ";");

        VBox boxOpcoes = new VBox(8, rbInterna, rbExterna);
        boxOpcoes.setPadding(new javafx.geometry.Insets(8, 12, 8, 12));
        boxOpcoes.setStyle("-fx-background-color: " + (dark ? "#2f2f2f" : "#f4f6fb") + "; -fx-background-radius: 8;");

        Label lblMotivo = new Label("Motivo da revisão (opcional):");
        lblMotivo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 12.5px; -fx-text-fill: " + textMain + ";");

        javafx.scene.control.TextField txtMotivo = new javafx.scene.control.TextField();
        txtMotivo.setPromptText("Ex.: Ajuste de raio operacional e dimensionamento de pranchadas");
        txtMotivo.setTextFormatter(com.cranesystem.crane.utils.FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/:;%+]*$", 195));
        txtMotivo.setStyle(
            "-fx-background-color: " + inputBg + ";"
            + "-fx-text-fill: " + textMain + ";"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 6; -fx-background-radius: 6;"
            + "-fx-padding: 8 10 8 10; -fx-font-size: 13px;"
        );

        HBox footer = new HBox(10);
        footer.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        Button btnCanc = new Button("CANCELAR");
        btnCanc.setCursor(javafx.scene.Cursor.HAND);
        btnCanc.setStyle(
            "-fx-background-color: transparent; -fx-border-color: " + borderCol + ";"
            + "-fx-border-width: 1.5; -fx-border-radius: 8;"
            + "-fx-text-fill: " + textMain + "; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 16 8 16;"
        );

        Button btnCriar = new Button("CRIAR REVISÃO");
        btnCriar.setCursor(javafx.scene.Cursor.HAND);
        btnCriar.setStyle(
            "-fx-background-color: #5344DF; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 18 8 18;"
        );

        footer.getChildren().addAll(btnCanc, btnCriar);
        modal.getChildren().addAll(lblTitulo, lblAtual, new javafx.scene.control.Separator(), boxOpcoes, lblMotivo, txtMotivo, new javafx.scene.control.Separator(), footer);

        javafx.scene.layout.StackPane overlay = new javafx.scene.layout.StackPane(modal);
        overlay.setId("craneModalNovaRevisao");
        overlay.setPadding(new javafx.geometry.Insets(24));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.50);");

        Runnable fecharModal = () -> stack.getChildren().remove(overlay);
        btnCanc.setOnAction(e -> fecharModal.run());
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) fecharModal.run();
        });

        Runnable confirmarCriacao = () -> {
            boolean externa = rbExterna.isSelected();
            int novaRevInt = externa ? proxExt[0] : proxInt[0];
            int novaRevExt = externa ? proxExt[1] : proxInt[1];
            String motivo = txtMotivo.getText() != null ? txtMotivo.getText().trim() : "";
            fecharModal.run();
            iniciarSessaoNovaRevisao(novaRevInt, novaRevExt, motivo.isEmpty() ? null : motivo);
        };

        btnCriar.setOnAction(e -> confirmarCriacao.run());
        txtMotivo.setOnAction(e -> confirmarCriacao.run());
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                fecharModal.run();
                e.consume();
            }
        });

        stack.getChildren().add(overlay);
        Platform.runLater(txtMotivo::requestFocus);
    }

    private void iniciarSessaoNovaRevisao(int novaRevInt, int novaRevExt, String motivoRevisao) {
        TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (tela != null) {
            tela.setResultadoBusca("Preparando nova revisão...");
        }

        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            SessaoPlanoDTO sessao = planoDao.carregarSessaoPlanoPorId(plano.getCodPlano());
            if (sessao != null) {
                if (tela != null) {
                    tela.fecharTela();
                }

                if (sessao.getPlano() != null) {
                    Integer codOrigem = plano.getCodPlano();
                    sessao.getPlano().setCodPlano(null);
                    sessao.getPlano().setCodPlanoOrigem(codOrigem);
                    sessao.getPlano().setMotivoRevisao(motivoRevisao);
                    sessao.getPlano().setDataAbertura(LocalDateTime.now());
                    sessao.getPlano().setDataModificacao(LocalDateTime.now());
                    sessao.getPlano().setRevisaoInt(novaRevInt);
                    sessao.getPlano().setRevisaoExt(novaRevExt);
                    sessao.getPlano().setStatusPlano("Pendente");
                }

                if (sessao.getConfiguracao() != null) {
                    sessao.getConfiguracao().setCodConfig(null);
                }

                if (sessao.getEquipamentosPlano() != null) {
                    for (PlanoEquipamentoEntity eq : sessao.getEquipamentosPlano()) {
                        eq.setCodPlanoEq(null);
                        eq.setCodPlano(null);
                    }
                }

                sessao.setEmEdicao(false);
                sessao.setEmVisualizacao(false);

                sessao.resetarEstadoValidacaoENavegacao();
                ContextoApp.getInstancia().setSessaoPlano(sessao);
                ContextoApp.getInstancia().setPlanoManipulado(null);
                Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
            } else {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Falha ao gerar revisão",
                    "Não foi possível recuperar os dados do plano de origem."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            }
        });
        pause.play();
    }

    @FXML public void abrirHistoricoRevisoes() {
        if (plano == null || plano.getSiglaPlano() == null) return;
        javafx.scene.layout.StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null) return;

        java.util.List<PlanoCardDTO> revisoes = planoDao.listarHistoricoRevisoes(plano.getSiglaPlano());
        boolean dark = ContextoApp.darkTheme;
        String bgCard = dark ? "#242424" : "#ffffff";
        String bgItem = dark ? "#2f2f2f" : "#f4f6fb";
        String borderCol = dark ? "#5a5a5a" : "#d0d7e2";
        String textMain = dark ? "#e6e6e6" : "#1e1e1e";
        String textMuted = dark ? "#b8b8b8" : "#4a5568";

        VBox modal = new VBox(12);
        modal.setMaxWidth(650);
        modal.setMaxHeight(520);
        modal.setPadding(new javafx.geometry.Insets(20, 22, 18, 22));
        modal.setStyle(
            "-fx-background-color: " + bgCard + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
        );

        Label lblTitulo = new Label("Histórico de Revisões — " + plano.getSiglaPlano());
        lblTitulo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 17px; -fx-text-fill: " + textMain + ";");

        Label lblSub = new Label(revisoes.size() + (revisoes.size() == 1 ? " versão encontrada" : " versões encontradas"));
        lblSub.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMuted + ";");

        javafx.scene.layout.StackPane overlay = new javafx.scene.layout.StackPane();
        Runnable fecharModal = () -> stack.getChildren().remove(overlay);

        VBox lista = new VBox(8);
        for (PlanoCardDTO item : revisoes) {
            boolean ehEsteCard = item.getCodPlano() != null && item.getCodPlano().equals(plano.getCodPlano());
            VBox linha = new VBox(5);
            linha.setPadding(new javafx.geometry.Insets(10, 12, 10, 12));
            linha.setStyle(
                "-fx-background-color: " + bgItem + ";"
                + "-fx-background-radius: 8;"
                + (ehEsteCard ? "-fx-border-color: #5344DF; -fx-border-width: 1.5; -fx-border-radius: 8;" : "")
            );

            HBox topo = new HBox(10);
            topo.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            int ri = item.getRevisaoInt() != null ? item.getRevisaoInt() : 0;
            int re = item.getRevisaoExt() != null ? item.getRevisaoExt() : 0;
            Label lblRev = new Label("REV. INT " + ri + " | EXT " + re + (ehEsteCard ? "  (SELECIONADO)" : ""));
            lblRev.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 13px; -fx-text-fill: " + textMain + ";");

            String dataStr = item.getDataAbertura() != null ? item.getDataAbertura().format(FORMATADOR_DATA) : "-";
            Label lblMeta = new Label(dataStr + "  •  " + (item.getStatusPlano() != null ? item.getStatusPlano() : "-")
                + "  •  Limiar: " + ConversorNumericoUtils.formatarDoubleParaBr(item.getLimiarSeguranca()) + "%");
            lblMeta.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

            javafx.scene.layout.Region esp = new javafx.scene.layout.Region();
            HBox.setHgrow(esp, javafx.scene.layout.Priority.ALWAYS);

            Button btnAbrirRev = new Button("Ver");
            btnAbrirRev.setCursor(javafx.scene.Cursor.HAND);
            btnAbrirRev.setStyle(
                "-fx-background-color: #35a1ff; -fx-background-radius: 6;"
                + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px;"
                + "-fx-padding: 4 12 4 12;"
            );
            btnAbrirRev.setOnAction(ev -> {
                fecharModal.run();
                SessaoPlanoDTO sessaoRev = planoDao.carregarSessaoPlanoPorId(item.getCodPlano());
                if (sessaoRev != null) {
                    TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
                    if (tela != null) tela.fecharTela();
                    sessaoRev.resetarEstadoValidacaoENavegacao();
                    ContextoApp.getInstancia().iniciarVisualizacao(sessaoRev);
                    ContextoApp.getInstancia().setPlanoManipulado(item);
                    Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
                }
            });

            topo.getChildren().addAll(lblRev, esp, btnAbrirRev);
            linha.getChildren().addAll(topo, lblMeta);

            if (item.getMotivoRevisao() != null && !item.getMotivoRevisao().isBlank()) {
                Label lblMot = new Label("Motivo: " + item.getMotivoRevisao());
                lblMot.setWrapText(true);
                lblMot.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + textMain + ";");
                linha.getChildren().add(lblMot);
            }
            lista.getChildren().add(linha);
        }

        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(lista);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, javafx.scene.layout.Priority.ALWAYS);
        UIUtils.configurarScrollSuave(scroll);

        HBox footer = new HBox();
        footer.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        Button btnFechar = new Button("Fechar (ESC)");
        btnFechar.setCursor(javafx.scene.Cursor.HAND);
        btnFechar.setStyle(
            "-fx-background-color: #5344DF; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 18 8 18;"
        );
        btnFechar.setOnAction(e -> fecharModal.run());
        footer.getChildren().add(btnFechar);

        modal.getChildren().addAll(lblTitulo, lblSub, new javafx.scene.control.Separator(), scroll, new javafx.scene.control.Separator(), footer);

        overlay.getChildren().add(modal);
        overlay.setId("craneModalHistoricoRevisoes");
        overlay.setPadding(new javafx.geometry.Insets(24));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.50);");
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) fecharModal.run();
        });
        overlay.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                fecharModal.run();
                e.consume();
            }
        });

        stack.getChildren().add(overlay);
        btnFechar.requestFocus();
    }

    @FXML public void exportarPlanoAvulso() {
        if (plano == null || plano.getCodPlano() == null) return;
        FileChooser fc = new FileChooser();
        fc.setTitle("Exportar Plano de Rigging Avulso");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Pacote de Plano (*.crane-plan)", "*.crane-plan"));
        String siglaLimpa = (plano.getSiglaPlano() != null ? plano.getSiglaPlano() : "Plano").replaceAll("[^a-zA-Z0-9_.-]", "_");
        fc.setInitialFileName("Plano_" + siglaLimpa + ".crane-plan");

        Stage stage = (Stage) vboxCard.getScene().getWindow();
        java.io.File destino = fc.showSaveDialog(stage);
        if (destino == null) return;

        UIUtils.mostrarCarregamento("Exportando pacote do plano...");
        Thread t = new Thread(() -> {
            try {
                com.cranesystem.crane.services.PacoteAvulsoService.exportarPlano(plano.getCodPlano(), destino);
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                        "Sucesso",
                        "Plano Exportado!",
                        "Pacote salvo em:\n" + destino.getAbsolutePath()
                    ));
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                        "Erro",
                        "Falha ao Exportar Plano",
                        "Detalhes: " + e.getMessage()
                    ));
                });
            }
        }, "Crane-ExportPlan");
        t.setDaemon(true);
        t.start();
    }
}
