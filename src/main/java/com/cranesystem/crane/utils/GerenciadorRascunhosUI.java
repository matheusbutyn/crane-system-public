package com.cranesystem.crane.utils;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.services.RascunhoPlanoService;
import com.cranesystem.crane.services.RascunhoPlanoService.ResumoRascunho;
import com.cranesystem.crane.state.ContextoApp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Gerenciador visual nativo para listar, retomar ou excluir múltiplos rascunhos de Planos de Rigging,
 * além de permitir iniciar um novo plano em branco sem descartar os rascunhos existentes.
 */
public final class GerenciadorRascunhosUI {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private GerenciadorRascunhosUI() {}

    /**
     * Salva silenciosamente eventual sessão ativa relevante em rascunho para permitir abrir outro plano sem bloqueio.
     */
    public static void pausarSessaoAtivaEmRascunhoSeNecessario() {
        SessaoPlanoDTO atual = ContextoApp.getInstancia().getSessaoPlano();
        if (atual != null && !atual.getEmVisualizacao() && RascunhoPlanoService.temDadosRelevantes(atual)) {
            RascunhoPlanoService.salvarRascunho(atual, atual.getCaminhoTelaAtual());
        }
        ContextoApp.getInstancia().setSessaoPlano(null);
    }

    /**
     * Se não houver rascunhos salvos, inicia imediatamente um novo plano em branco.
     * Caso existam rascunhos, abre o modal permitindo escolher qual retomar, excluir ou criar novo plano.
     */
    public static void abrirOuIniciarPlano(Runnable aoAtualizarEstadoBotoes) {
        SessaoPlanoDTO emMemoria = ContextoApp.getInstancia().getSessaoPlano();
        if (emMemoria != null && !emMemoria.getEmVisualizacao() && RascunhoPlanoService.temDadosRelevantes(emMemoria)) {
            RascunhoPlanoService.salvarRascunho(emMemoria, emMemoria.getCaminhoTelaAtual());
        }

        List<ResumoRascunho> rascunhos = RascunhoPlanoService.listarRascunhos();
        if (rascunhos.isEmpty()) {
            iniciarNovoPlanoEmBranco();
            return;
        }

        StackPane stack = Navegador.getStackPanePrincipal();
        if (stack == null) {
            iniciarNovoPlanoEmBranco();
            return;
        }

        boolean dark = ContextoApp.darkTheme;
        String bgCard = dark ? "#242424" : "#ffffff";
        String bgItem = dark ? "#2f2f2f" : "#f4f6fb";
        String borderCol = dark ? "#5a5a5a" : "#d0d7e2";
        String textMain = dark ? "#e6e6e6" : "#1e1e1e";
        String textMuted = dark ? "#b8b8b8" : "#4a5568";

        VBox modal = new VBox(14);
        modal.setMaxWidth(660);
        modal.setMaxHeight(520);
        modal.setPadding(new Insets(20, 22, 18, 22));
        modal.setStyle(
            "-fx-background-color: " + bgCard + ";"
            + "-fx-background-radius: 12;"
            + "-fx-border-color: " + borderCol + ";"
            + "-fx-border-radius: 12;"
            + "-fx-border-width: 1.5;"
        );

        Label lblTitulo = new Label("Rascunhos em Andamento");
        lblTitulo.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 18px; -fx-text-fill: " + textMain + ";");

        Label lblSub = new Label();
        lblSub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + ";");

        VBox lista = new VBox(8);
        StackPane overlay = new StackPane();
        Runnable fecharModal = () -> stack.getChildren().remove(overlay);

        Runnable recarregarLista = new Runnable() {
            @Override
            public void run() {
                lista.getChildren().clear();
                List<ResumoRascunho> atuais = RascunhoPlanoService.listarRascunhos();
                lblSub.setText(atuais.size() + (atuais.size() == 1
                    ? " rascunho salvo — retome de onde parou ou crie um novo plano."
                    : " rascunhos salvos — retome qualquer estudo ou crie um novo plano."));

                if (atuais.isEmpty()) {
                    Label vazio = new Label("Nenhum rascunho salvo no momento.");
                    vazio.setStyle("-fx-font-size: 13px; -fx-text-fill: " + textMuted + "; -fx-padding: 16;");
                    lista.getChildren().add(vazio);
                    if (aoAtualizarEstadoBotoes != null) aoAtualizarEstadoBotoes.run();
                    return;
                }

                for (ResumoRascunho item : atuais) {
                    HBox card = new HBox(12);
                    card.setAlignment(Pos.CENTER_LEFT);
                    card.setPadding(new Insets(12, 14, 12, 14));
                    card.setStyle("-fx-background-color: " + bgItem + "; -fx-background-radius: 8;");

                    VBox textos = new VBox(4);
                    HBox.setHgrow(textos, Priority.ALWAYS);

                    Label lblDesc = new Label(item.descricao());
                    lblDesc.setWrapText(true);
                    lblDesc.setStyle("-fx-font-family: 'Montserrat Bold'; -fx-font-size: 13.5px; -fx-text-fill: " + textMain + ";");

                    String dataStr = item.dataHoraSalvo() != null ? item.dataHoraSalvo().format(FMT_DATA) : "-";
                    Label lblMeta = new Label("Etapa: " + item.etapaLegivel() + "  •  Salvo em " + dataStr);
                    lblMeta.setStyle("-fx-font-size: 12px; -fx-text-fill: " + textMuted + ";");

                    textos.getChildren().addAll(lblDesc, lblMeta);

                    Button btnRetomar = new Button("RETOMAR");
                    btnRetomar.setCursor(Cursor.HAND);
                    btnRetomar.setMinWidth(Region.USE_PREF_SIZE);
                    btnRetomar.setStyle(
                        "-fx-background-color: #5344DF; -fx-background-radius: 6;"
                        + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11.5px;"
                        + "-fx-padding: 7 14 7 14;"
                    );
                    btnRetomar.setOnAction(ev -> {
                        fecharModal.run();
                        SessaoPlanoDTO sessao = RascunhoPlanoService.carregarRascunho(item.id());
                        if (sessao != null) {
                            ContextoApp.getInstancia().setSessaoPlano(sessao);
                            String tela = item.telaAtual() != null && !item.telaAtual().isBlank()
                                ? item.telaAtual()
                                : SessaoPlanoDTO.TELA_PADRAO;
                            sessao.limparFlagsValidacao();
                            sessao.setRestricaoViolada(null);
                            sessao.setCaminhoTelaAtual(tela);
                            MenuElaborarPlanoController.sincronizarQualTelaPlanoPorCaminho(tela);
                            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
                        }
                    });

                    Button btnExcluir = new Button("Excluir");
                    btnExcluir.setCursor(Cursor.HAND);
                    btnExcluir.setMinWidth(Region.USE_PREF_SIZE);
                    btnExcluir.setStyle(
                        "-fx-background-color: transparent; -fx-border-color: #db0008;"
                        + "-fx-border-width: 1.5; -fx-border-radius: 6;"
                        + "-fx-text-fill: #db0008; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11.5px;"
                        + "-fx-padding: 6 12 6 12;"
                    );
                    btnExcluir.setOnAction(ev -> {
                        SessaoPlanoDTO mem = ContextoApp.getInstancia().getSessaoPlano();
                        if (mem != null && item.id().equals(mem.getIdRascunho())) {
                            ContextoApp.getInstancia().setSessaoPlano(null);
                        }
                        RascunhoPlanoService.excluirRascunho(item.id());
                        if (aoAtualizarEstadoBotoes != null) aoAtualizarEstadoBotoes.run();
                        this.run();
                    });

                    card.getChildren().addAll(textos, btnRetomar, btnExcluir);
                    lista.getChildren().add(card);
                }
            }
        };
        recarregarLista.run();

        ScrollPane scroll = new ScrollPane(lista);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        UIUtils.configurarScrollSuave(scroll);

        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_RIGHT);

        Button btnNovoEmBranco = new Button("+ NOVO PLANO EM BRANCO");
        btnNovoEmBranco.setCursor(Cursor.HAND);
        btnNovoEmBranco.setStyle(
            "-fx-background-color: #35a1ff; -fx-background-radius: 8;"
            + "-fx-text-fill: #ffffff; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 16 8 16;"
        );
        btnNovoEmBranco.setOnAction(e -> {
            fecharModal.run();
            iniciarNovoPlanoEmBranco();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnFechar = new Button("Fechar (ESC)");
        btnFechar.setCursor(Cursor.HAND);
        btnFechar.setStyle(
            "-fx-background-color: transparent; -fx-border-color: " + borderCol + ";"
            + "-fx-border-width: 1.5; -fx-border-radius: 8;"
            + "-fx-text-fill: " + textMain + "; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 12px;"
            + "-fx-padding: 8 16 8 16;"
        );
        btnFechar.setOnAction(e -> fecharModal.run());

        footer.getChildren().addAll(btnNovoEmBranco, spacer, btnFechar);
        modal.getChildren().addAll(lblTitulo, lblSub, new Separator(), scroll, new Separator(), footer);

        overlay.getChildren().add(modal);
        overlay.setId("craneModalRascunhos");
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
        btnNovoEmBranco.requestFocus();
    }

    public static void iniciarNovoPlanoEmBranco() {
        ContextoApp.getInstancia().setSessaoPlano(null);
        ContextoApp.getInstancia().setPlanoManipulado(null);
        MenuElaborarPlanoController.limparStatusCamposVazios();
        MenuElaborarPlanoController.resetCaminhoTelaAtual();
        MenuElaborarPlanoController.sincronizarQualTelaPlanoPorCaminho("planos/TelaIdentificacaoPlano.fxml");
        Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
    }
}
