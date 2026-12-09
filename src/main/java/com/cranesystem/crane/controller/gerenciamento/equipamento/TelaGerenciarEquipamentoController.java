package com.cranesystem.crane.controller.gerenciamento.equipamento;

import java.io.IOException;
import java.util.List;

import com.cranesystem.crane.controller.card.CardEquipamentoController;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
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

public class TelaGerenciarEquipamentoController {
    @FXML private Label resultadoBusca;
    @FXML private ListView<EquipamentoCardDTO> equipamentosEncontrados;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private VBox main;
    
    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
       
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
        ContextoApp.getInstancia().setControladorEquipamento(this);
        equipamentosEncontrados.setCellFactory(listView -> new ListCell<EquipamentoCardDTO>() {
        
        private Node cardNode;
        private CardEquipamentoController controller;

        // roda uma ÚNICA vez quando a célula nasce (contendo poucos cards)
        {
            try {                 
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoEquipamento.fxml"));
                cardNode = loader.load();
                controller = loader.getController(); // controlador guardado para usar depois
            } catch (IOException e) {
                e.printStackTrace();
                ExceptionHandler.setException(e);
            }
        }
        // roda dezenas de vezes por segundo, com leveza
        @Override
        protected void updateItem(EquipamentoCardDTO equipamento, boolean empty) {
            super.updateItem(equipamento, empty);     
            if (empty || equipamento == null) {
                setText(null);
                setGraphic(null);
            } else {
                // sem FXMLLoader, apenas os dados novos são enviados para o card que já existe
                controller.preencherDados(equipamento);
                
                // exibe o card reciclado na tela
                setGraphic(cardNode);  
                            
            }   
        }
    });
    }
    @FXML private void criarEquipamento(){
        resultadoBusca.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {            
            fecharTela();
            Navegador.trocarTela("gerenciamento/equipamento/MenuManipularEquipamento.fxml", "gerenciamento/equipamento/TelaManipularEquipamento.fxml");
        });
        pause.play(); 
    }
    private void atualizarQtdEncontrados(int qtdEncontrada){
        if(qtdEncontrada <= 1){
            if(qtdEncontrada == 0){
                resultadoBusca.setText("Nenhum equipamento foi encontrado.");
            }
            else{
                resultadoBusca.setText("1 equipamento foi encontrado.");
            }
        }
        else{
            resultadoBusca.setText(qtdEncontrada+" equipamentos foram encontrados.");
        }
    }
    public void atualizarLista(List<EquipamentoCardDTO> lista){
        ObservableList<EquipamentoCardDTO> observableList = FXCollections.observableArrayList(lista);
        equipamentosEncontrados.setItems(observableList);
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
        else{
            resultadoBusca.setText(status);
        }        
    }
    public void removerEquipamentoDaTela(EquipamentoCardDTO equip) {
        equipamentosEncontrados.getItems().remove(equip);
        atualizarQtdEncontrados(equipamentosEncontrados.getItems().size());
    }

    @FXML public void clicarBotaoInicio() {
        fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }  
    @FXML public void clicarBotaoBarraGestao() {
        fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml","layout/TelaGestaoPlanos.fxml");
    }  

    public void setResultadoBusca(String texto){
        resultadoBusca.setText(texto);
    }

    private final BooleanProperty labelVisible = new SimpleBooleanProperty(true);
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
        if ((equipamentosEncontrados.getItems() == null || equipamentosEncontrados.getItems().isEmpty()) && emEdicao == true) {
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
        ContextoApp.getInstancia().setEquipamentoManipulado(null);
        ContextoApp.getInstancia().setControladorEquipamento(null);
    }
}
