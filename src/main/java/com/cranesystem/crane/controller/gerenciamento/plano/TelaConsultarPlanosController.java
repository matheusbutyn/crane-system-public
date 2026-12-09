package com.cranesystem.crane.controller.gerenciamento.plano;

import java.io.IOException;
import java.util.List;

import com.cranesystem.crane.controller.card.CardPlanoController;
import com.cranesystem.crane.dto.PlanoCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class TelaConsultarPlanosController {
    @FXML private Label resultadoBusca;
    @FXML private ListView<PlanoCardDTO> planosEncontrados;

    @FXML private Button btnEditar;
    @FXML private ImageView icone;
    private boolean emEdicao = false;
    private BooleanProperty labelVisible = new SimpleBooleanProperty(false);

    @FXML private ImageView icon1;
    @FXML private VBox main;
    
    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
       
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);          
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
        emEdicao = false;
        labelVisible.set(false);
        ContextoApp.getInstancia().setControladorTelaConsultarPlanos(this);

        planosEncontrados.setCellFactory(listView -> new ListCell<PlanoCardDTO>() {
            private Node cardNode;
            private CardPlanoController controller;

            // roda uma ÚNICA vez quando a célula nasce
            {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoPlano.fxml"));
                    cardNode = loader.load();
                    controller = loader.getController();
                } catch (IOException e) {
                    e.printStackTrace();
                    ExceptionHandler.setException(e);
                }
            }

            // roda dezenas de vezes por segundo, com leveza
            @Override
            protected void updateItem(PlanoCardDTO plano, boolean empty) {
                super.updateItem(plano, empty);

                if (empty || plano == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    controller.preencherDados(plano);
                    setGraphic(cardNode);
                }
            }
        });
    }

    private void atualizarQtdEncontrados(int qtdEncontrada) {
        if (qtdEncontrada <= 1) {
            if (qtdEncontrada == 0) {
                resultadoBusca.setText("Nenhum plano foi encontrado.");
            } else {
                resultadoBusca.setText("1 plano foi encontrado.");
            }
        } else {
            resultadoBusca.setText(qtdEncontrada + " planos foram encontrados.");
        }
    }

    public void atualizarLista(List<PlanoCardDTO> lista) {
        ObservableList<PlanoCardDTO> observableList = FXCollections.observableArrayList(lista);
        planosEncontrados.setItems(observableList);
        int qtdEncontrada = observableList.size();
        atualizarQtdEncontrados(qtdEncontrada);
    }

    public void informarBusca(String status) {
        if ("BUSCANDO".equals(status)) {
            resultadoBusca.setText("Buscando...");
        } else if ("FALHA".equals(status)) {
            resultadoBusca.setText("Falha de comunicação com o banco de dados.");
        }
    }

    public void removerPlanoDaTela(PlanoCardDTO plano) {
        planosEncontrados.getItems().remove(plano);
        atualizarQtdEncontrados(planosEncontrados.getItems().size());
    }

    public void setResultadoBusca(String texto) {
        resultadoBusca.setText(texto);
    }

    @FXML public void clicarBotaoInicio() {
        fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    public BooleanProperty labelVisibleProperty() {
        return labelVisible;
    }

    @FXML private void iniciarEdicao() {
        if (!emEdicao) {
            UIUtils.alternarBotao("/images/check.png", "botao_confirmar", btnEditar, icone);
            emEdicao = true;
            labelVisible.set(true);
        } else {
            UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
            emEdicao = false;
            labelVisible.set(false);
        }

        if ((planosEncontrados.getItems() == null || planosEncontrados.getItems().isEmpty()) && emEdicao) {
            UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
            emEdicao = false;
            labelVisible.set(false);
        }
    }

    public boolean getEmEdicao() {
        return emEdicao;
    }

    public void fecharTela() {
        ContextoApp.getInstancia().setPlanoManipulado(null);
        ContextoApp.getInstancia().setControladorTelaConsultarPlanos(null);
    }

    @FXML private void importarPlanoAvulso() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Importar Plano de Rigging Avulso");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Pacote de Plano (*.crane-plan)", "*.crane-plan"));

        javafx.stage.Stage stage = (javafx.stage.Stage) main.getScene().getWindow();
        java.io.File arquivo = fc.showOpenDialog(stage);
        if (arquivo == null) return;

        UIUtils.mostrarCarregamento("Importando plano...");
        Thread t = new Thread(() -> {
            try {
                var res = com.cranesystem.crane.services.PacoteAvulsoService.importarPacote(arquivo);
                javafx.application.Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    com.cranesystem.crane.utils.AlertaUtils.getInstancia().alertaGenerico(
                        new com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados(
                            "Sucesso",
                            "Plano Importado!",
                            res.resumo()
                        )
                    );
                    fecharTela();
                    Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
                });
            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    com.cranesystem.crane.utils.AlertaUtils.getInstancia().alertaGenerico(
                        new com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados(
                            "Erro",
                            "Falha ao Importar Plano",
                            "Não foi possível importar o pacote: " + e.getMessage()
                        )
                    );
                });
            }
        }, "Crane-ImportPlan");
        t.setDaemon(true);
        t.start();
    }
}
