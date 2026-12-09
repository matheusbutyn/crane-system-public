package com.cranesystem.crane.controller.layout;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.dao.PlanoRiggingDAO;
import com.cranesystem.crane.dto.PlanoCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.services.RascunhoPlanoService;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AjudaUtils;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.ThemeHandler;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TelaInicialController {
    @FXML private Button btnNovoPlano;
    @FXML private ImageView novoPlanoImage;
    @FXML private Button btnAjuda;
    @FXML private ImageView iconeAjuda;
    @FXML private ImageView icon;
    @FXML private VBox main;

    @FXML private Label labelDataPrimeiro;
    @FXML private Label labelDescricaoPrimeiro;
    @FXML private Button btnEditarPrimeiro;

    @FXML private Label labelDataSegundo;
    @FXML private Label labelDescricaoSegundo;
    @FXML private Button btnEditarSegundo;

    @FXML private Label labelDataTerceiro;
    @FXML private Label labelDescricaoTerceiro;
    @FXML private Button btnEditarTerceiro;

    @FXML private Label labelDataQuarto;
    @FXML private Label labelDescricaoQuarto;
    @FXML private Button btnEditarQuarto;

    @FXML private GridPane gridPlanos;

    private final PlanoRiggingDAO planoDao = new PlanoRiggingDAO();
    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static class LinhaPlanoRecente {
        final Label labelData;
        final Label labelDescricao;
        final Button btnEditar;

        LinhaPlanoRecente(Label labelData, Label labelDescricao, Button btnEditar) {
            this.labelData = labelData;
            this.labelDescricao = labelDescricao;
            this.btnEditar = btnEditar;
        }

        void limpar() {
            if (labelData != null) labelData.setText("");
            if (labelDescricao != null) labelDescricao.setText("");
            if (btnEditar != null) {
                btnEditar.setVisible(false);
                btnEditar.setDisable(true);
            }
        }

        void preencher(PlanoCardDTO plano, DateTimeFormatter formatador) {
            if (labelData != null) {
                if (plano.getDataAbertura() != null) {
                    labelData.setText(plano.getDataAbertura().format(formatador));
                } else {
                    labelData.setText("-");
                }
                labelData.setVisible(true);
            }
            if (labelDescricao != null) {
                labelDescricao.setText(plano.getDescricaoPlano() != null ? plano.getDescricaoPlano() : "");
                labelDescricao.setVisible(true);
            }
            if (btnEditar != null) {
                btnEditar.getProperties().put("plano", plano);
                btnEditar.setVisible(true);
                btnEditar.setDisable(false);
            }
        }
    }

    @FXML private void initialize(){
        ThemeHandler.lerConfigJson(ThemeHandler.arquivoConfigPath);
        ContextoApp.getInstancia().limparInstancia();
        atualizarBotaoNovo();
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        atribuirPlanoBotoes();
        UIUtils.aplicarBordasArredondadas(gridPlanos, 16);
    }

    @FXML private void atualizarBotaoNovo(){
        if(ContextoApp.getInstancia().getSessaoPlano() != null || RascunhoPlanoService.existeRascunho()){
            btnNovoPlano.setText("CONTINUAR PLANO");
            novoPlanoImage.setImage(CacheImagensUtils.CONTINUAR);
            UIUtils.inverterCor(novoPlanoImage,true);
        }
        else{
            btnNovoPlano.setText("NOVO PLANO");
            novoPlanoImage.setImage(CacheImagensUtils.PLUS_BRANCO);
        }
    }

    @FXML public void clicarBotaoElaborarPlano() {
        com.cranesystem.crane.utils.GerenciadorRascunhosUI.abrirOuIniciarPlano(this::atualizarBotaoNovo);
    }

    @FXML public void clicarBotaoGestaoPlanos() {
        // carrega a tela de gestão de planos
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml","layout/TelaGestaoPlanos.fxml");
    }

    @FXML public void consultarPlanos() {
        // carrega a tela de consulta de planos
        Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
    }

    private void atribuirPlanoBotoes(){
        List<LinhaPlanoRecente> linhas = List.of(
            new LinhaPlanoRecente(labelDataPrimeiro, labelDescricaoPrimeiro, btnEditarPrimeiro),
            new LinhaPlanoRecente(labelDataSegundo, labelDescricaoSegundo, btnEditarSegundo),
            new LinhaPlanoRecente(labelDataTerceiro, labelDescricaoTerceiro, btnEditarTerceiro),
            new LinhaPlanoRecente(labelDataQuarto, labelDescricaoQuarto, btnEditarQuarto)
        );

        // Inicializa todas as linhas limpas e oculta botões até carregar
        linhas.forEach(LinhaPlanoRecente::limpar);

        Task<List<PlanoCardDTO>> tarefaDeBusca = new Task<>() {
            @Override
            protected List<PlanoCardDTO> call() throws Exception {
                return planoDao.listarRecentes(4);
            }
        };

        tarefaDeBusca.setOnSucceeded(event -> {
            List<PlanoCardDTO> listaPlanos = tarefaDeBusca.getValue();
            if (listaPlanos == null || listaPlanos.isEmpty()) {
                if (labelDataPrimeiro != null) {
                    labelDataPrimeiro.setText("-");
                    labelDataPrimeiro.setVisible(true);
                }
                if (labelDescricaoPrimeiro != null) {
                    labelDescricaoPrimeiro.setText("Nenhum plano recente encontrado");
                    labelDescricaoPrimeiro.setVisible(true);
                }
                return;
            }

            for (int i = 0; i < linhas.size(); i++) {
                if (i < listaPlanos.size()) {
                    PlanoCardDTO plano = listaPlanos.get(i);
                    if (plano != null) {
                        linhas.get(i).preencher(plano, FORMATADOR_DATA);
                    } else {
                        linhas.get(i).limpar();
                    }
                } else {
                    linhas.get(i).limpar();
                }
            }
        });

        tarefaDeBusca.setOnFailed(event -> {
            if (tarefaDeBusca.getException() != null) {
                tarefaDeBusca.getException().printStackTrace();
            }
        });

        Thread threadBusca = new Thread(tarefaDeBusca);
        threadBusca.setDaemon(true);
        threadBusca.start();
    }

    @FXML public void editarPlano(ActionEvent event){
        Button botaoEditarAcionado = (Button) event.getSource();
        PlanoCardDTO plano = (PlanoCardDTO) botaoEditarAcionado.getProperties().get("plano");
        if (plano == null) return;

        Integer codigoPlano = plano.getCodPlano();

        if(ContextoApp.getInstancia().getSessaoPlano()!=null){
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Já existe um plano carregado",
                    "Termine o plano que está carregado antes de editar um novo"
                );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return;
        }
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(evento -> {
            SessaoPlanoDTO sessao = planoDao.carregarSessaoPlanoPorId(codigoPlano);
            if (sessao != null) {
                sessao.resetarEstadoValidacaoENavegacao();
                ContextoApp.getInstancia().setSessaoPlano(sessao);
                ContextoApp.getInstancia().setPlanoManipulado(plano);
                Navegador.trocarTela("planos/MenuElaborarPlano.fxml",null);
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

    @FXML
    public void abrirAjuda() {
        AjudaUtils.abrirManualUsuario();
    }
}
