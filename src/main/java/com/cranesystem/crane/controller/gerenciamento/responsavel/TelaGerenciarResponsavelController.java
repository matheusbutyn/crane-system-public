package com.cranesystem.crane.controller.gerenciamento.responsavel;

import java.io.IOException;
import java.util.List;

import com.cranesystem.crane.controller.card.CardResponsavelController;
import com.cranesystem.crane.dto.ResponsavelCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.scene.Node;
import javafx.animation.PauseTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TelaGerenciarResponsavelController {
    @FXML private Label resultadoBusca;
    @FXML private VBox caixaEscolhaCriar;
    @FXML private ListView<ResponsavelCardDTO> responsaveisEncontrados;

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
        if(caixaEscolhaCriar.isVisible())UIUtils.alternarMenu(caixaEscolhaCriar);
        ContextoApp.getInstancia().setControladorResponsavel(this);
        responsaveisEncontrados.setCellFactory(listView -> new ListCell<ResponsavelCardDTO>() {
            private Node cardNode;
            private CardResponsavelController controller;
            {
                try {                 
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoResponsavel.fxml"));
                    cardNode = loader.load();
                    controller = loader.getController(); // controlador guardado para usar depois
                } catch (IOException e) {
                    e.printStackTrace();
                    ExceptionHandler.setException(e);
                }
            }
            @Override
            protected void updateItem(ResponsavelCardDTO responsavel, boolean empty) {
                super.updateItem(responsavel, empty);     
                if (empty || responsavel == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    controller.preencherDados(responsavel);
                    setGraphic(cardNode);            
                }   
            }
        });    
    }

    @FXML public void clicarBotaoInicio() {
        ContextoApp.getInstancia().getControladorTelaResponsavel().fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }  
    @FXML public void clicarBotaoBarraGestao() {
        ContextoApp.getInstancia().getControladorTelaResponsavel().fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml","layout/TelaGestaoPlanos.fxml");
    }  

    @FXML private void criarResponsavel(){
        if(emEdicao == true){
            iniciarEdicao();
        }
        UIUtils.alternarMenu(caixaEscolhaCriar);
    }

    @FXML private void criarResponsavelRigger(){
        ContextoApp.getInstancia().setResponsavelManipulado(null);
        ContextoApp.getInstancia().setTipoResponsavelManipulado(ContextoApp.TipoDoResponsavel.RIGGER);
        irParaCriacao();
    }
    @FXML private void criarResponsavelEngenheiro(){
        ContextoApp.getInstancia().setResponsavelManipulado(null);
        ContextoApp.getInstancia().setTipoResponsavelManipulado(ContextoApp.TipoDoResponsavel.ENGENHEIRO);
        irParaCriacao();
    }

    @FXML private void irParaCriacao(){
        resultadoBusca.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            ContextoApp.getInstancia().getControladorTelaResponsavel().fecharTela();
            Navegador.trocarTela("gerenciamento/responsavel/MenuManipularResponsavel.fxml", "gerenciamento/responsavel/TelaManipularResponsavel.fxml");
        });
        pause.play(); 
    }

    private void atualizarQtdEncontrados(int qtdEncontrada){
        if(qtdEncontrada <= 1){
            if(qtdEncontrada == 0){
                resultadoBusca.setText("Nenhum responsável foi encontrado.");
            }
            else{
                resultadoBusca.setText("1 responsável foi encontrado.");
            }
        }
        else{
            resultadoBusca.setText(qtdEncontrada+" responsáveis foram encontrados.");
        }
    }

    public void atualizarLista(List<ResponsavelCardDTO> lista){    
        ObservableList<ResponsavelCardDTO> observableList = FXCollections.observableArrayList(lista);
        responsaveisEncontrados.setItems(observableList);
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

    
    public void removerResponsavelDaTela(ResponsavelCardDTO responsavel) {
        responsaveisEncontrados.getItems().remove(responsavel);
        atualizarQtdEncontrados(responsaveisEncontrados.getItems().size());
    }
    

    public void setResultadoBusca(String texto){
        resultadoBusca.setText(texto);
    }

    private final BooleanProperty labelVisible = new SimpleBooleanProperty(true);
    public BooleanProperty labelVisibleProperty() {
        return labelVisible;
    }

    private boolean emEdicao = false;
    @FXML private Button btnEditar;
    @FXML private ImageView icone;    
    @FXML private void iniciarEdicao(){
        if(resultadoBusca.getText().equals("BUSCANDO...") || resultadoBusca.getText().equals("Carregando...")){
            return;
        }
        if(caixaEscolhaCriar.isVisible()){
            UIUtils.alternarMenu(caixaEscolhaCriar);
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
        if ((responsaveisEncontrados.getItems() == null || responsaveisEncontrados.getItems().isEmpty()) && emEdicao == true) {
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
        ContextoApp.getInstancia().setResponsavelManipulado(null);
        ContextoApp.getInstancia().setControladorResponsavel(null);
    }
}
