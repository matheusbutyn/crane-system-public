package com.cranesystem.crane.controller.gerenciamento.guindaste;

import java.io.IOException;
import java.util.List;

import com.cranesystem.crane.controller.card.CardGuindasteController;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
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
import javafx.util.Duration;

public class TelaGerenciarGuindasteController {
    @FXML private Label resultadoBusca;
    @FXML private ListView<GuindasteCardDTO> guindastesEncontrados;

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private VBox main;
    
    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
        emEdicao = false;
        labelVisible.set(false);
        ContextoApp.getInstancia().setControladorGuindaste(this);
        guindastesEncontrados.setCellFactory(listView -> new ListCell<GuindasteCardDTO>() {
        
        private Node cardNode;
        private CardGuindasteController controller;

        // roda uma ÚNICA vez quando a célula nasce (contendo poucos cards)
        {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoGuindaste.fxml"));
                cardNode = loader.load();
                controller = loader.getController(); // controlador guardado para usar depois
            } catch (IOException e) {
                e.printStackTrace();
                ExceptionHandler.setException(e);
            }
        }

        // roda dezenas de vezes por segundo, com leveza
        @Override
        protected void updateItem(GuindasteCardDTO guindaste, boolean empty) {
            super.updateItem(guindaste, empty);

            if (empty || guindaste == null) {
                setText(null);
                setGraphic(null);
            } else {
                // sem FXMLLoader, apenas os dados novos são enviados para o card que já existe
                controller.preencherDados(guindaste);
                
                // exibe o card reciclado na tela
                setGraphic(cardNode);
            }
        }
    });
    }

    @FXML private void criarGuindaste(){
        resultadoBusca.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            fecharTela();            
            Navegador.trocarTela("gerenciamento/guindaste/MenuManipularGuindaste.fxml", "gerenciamento/guindaste/TelaManipularGuindaste.fxml");
        });
        pause.play(); 
    }

    private void atualizarQtdEncontrados(int qtdEncontrada){
        if(qtdEncontrada <= 1){
            if(qtdEncontrada == 0){
                resultadoBusca.setText("Nenhum guindaste foi encontrado.");
            }
            else{
                resultadoBusca.setText("1 guindaste foi encontrado.");
            }
        }
        else{
            resultadoBusca.setText(qtdEncontrada+" guindastes foram encontrados.");
        }
    }

    public void atualizarLista(List<GuindasteCardDTO> lista){
        ObservableList<GuindasteCardDTO> observableList = FXCollections.observableArrayList(lista);
        guindastesEncontrados.setItems(observableList);
        int qtdEncontrada = observableList.size();
        atualizarQtdEncontrados(qtdEncontrada);
    }

    public void informarBusca(String status){
        if(status.equals("BUSCANDO")){
            resultadoBusca.setText("Buscando...");
        }
        else if(status.equals("FALHA")){
            resultadoBusca.setText("Falha de comunicação com o banco de dados.");
        }
    }

    public void removerGuindasteDaTela(GuindasteCardDTO guind) {
        guindastesEncontrados.getItems().remove(guind);
        atualizarQtdEncontrados(guindastesEncontrados.getItems().size());
    }

    public void setResultadoBusca(String texto){
        resultadoBusca.setText(texto);
    }

    @FXML public void clicarBotaoInicio() {
        fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }  
    @FXML public void clicarBotaoBarraGestao() {
        fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml","layout/TelaGestaoPlanos.fxml");
    }  

    private BooleanProperty labelVisible = new SimpleBooleanProperty(true);
    public BooleanProperty labelVisibleProperty() {
        return labelVisible;
    }

    @FXML private Button btnEditar;
    @FXML private ImageView icone;
    private boolean emEdicao = false;
    @FXML private void iniciarEdicao(){
        if(resultadoBusca.getText().equals("BUSCANDO...") || resultadoBusca.getText().equals("Carregando...")){
            return;
        }
        if(emEdicao == false){
            UIUtils.alternarBotao("/images/check.png", "botao_confirmar", btnEditar, icone);
            emEdicao = true;
            labelVisible.set(true);
        }
        else{
            UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
            emEdicao = false;
            labelVisible.set(false);
        }  
        if ((guindastesEncontrados.getItems() == null || guindastesEncontrados.getItems().isEmpty()) && emEdicao == true) {
            UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
            emEdicao = false;
            labelVisible.set(false);
        }
    }
    public boolean getEmEdicao(){
        if(resultadoBusca.getText().equals("BUSCANDO...") || resultadoBusca.getText().equals("Carregando...")){
            return false;
        }
        return emEdicao;
    }

    public void fecharTela(){
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setGuindasteManipulado(null);
        ContextoApp.getInstancia().setControladorGuindaste(null);        
    }

    @FXML private void importarGuindaste() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Importar Guindaste Avulso");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Pacote de Guindaste (*.crane-rig)", "*.crane-rig"));

        javafx.stage.Stage stage = (javafx.stage.Stage) main.getScene().getWindow();
        java.io.File arquivo = fc.showOpenDialog(stage);
        if (arquivo == null) return;

        UIUtils.mostrarCarregamento("Importando guindaste...");
        Thread t = new Thread(() -> {
            try {
                var res = com.cranesystem.crane.services.PacoteAvulsoService.importarPacote(arquivo);
                javafx.application.Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    com.cranesystem.crane.utils.AlertaUtils.getInstancia().alertaGenerico(
                        new com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados(
                            "Sucesso",
                            "Guindaste Importado!",
                            res.resumo()
                        )
                    );
                    fecharTela();
                    Navegador.trocarTela("gerenciamento/guindaste/MenuGerenciarGuindaste.fxml", "gerenciamento/guindaste/TelaGerenciarGuindaste.fxml");
                });
            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    com.cranesystem.crane.utils.AlertaUtils.getInstancia().alertaGenerico(
                        new com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados(
                            "Erro",
                            "Falha ao Importar Guindaste",
                            "Não foi possível importar o pacote: " + e.getMessage()
                        )
                    );
                });
            }
        }, "Crane-ImportRig");
        t.setDaemon(true);
        t.start();
    }
}
