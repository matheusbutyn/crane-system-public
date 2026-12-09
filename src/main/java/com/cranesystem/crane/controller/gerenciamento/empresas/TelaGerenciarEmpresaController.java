package com.cranesystem.crane.controller.gerenciamento.empresas;

import java.io.IOException;
import java.util.List;

import com.cranesystem.crane.controller.card.CardEmpresaController;
import com.cranesystem.crane.dto.EmpresaCardDTO;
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

public class TelaGerenciarEmpresaController {
    @FXML private Label resultadoBusca;
    @FXML private VBox caixaEscolhaCriar;
    @FXML private ListView<EmpresaCardDTO> empresasEncontradas;
    @FXML private Button btnEditar;
    @FXML private ImageView icone;

    private MenuGerenciarEmpresaController menuController;
    private boolean emEdicao = false;
    
    public void setMenuController(MenuGerenciarEmpresaController menuController){
        this.menuController = menuController;
    }

    public void setResultadoBusca(String texto){
        resultadoBusca.setText(texto);
    }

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
        UIUtils.alternarMenu(caixaEscolhaCriar);
        ContextoApp.getInstancia().setControladorEmpresa(this);
        empresasEncontradas.setCellFactory(listView -> new ListCell<EmpresaCardDTO>() {
            private Node cardNode;
            private CardEmpresaController controller;

            // roda uma ÚNICA vez quando a célula nasce (contendo poucos cards)
            {
                try {                 
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoEmpresa.fxml"));
                    cardNode = loader.load();
                    controller = loader.getController(); // controlador guardado para usar depois
                } catch (IOException e) {
                    e.printStackTrace();
                    ExceptionHandler.setException(e);
                }
            }
            // roda dezenas de vezes por segundo, com leveza
            @Override
            protected void updateItem(EmpresaCardDTO empresa, boolean empty) {
                super.updateItem(empresa, empty);     
                if (empty || empresa == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // sem FXMLLoader, apenas os dados novos são enviados para o card que já existe
                    controller.preencherDados(empresa);
                    
                    // exibe o card reciclado na tela
                    setGraphic(cardNode);  
                                
                }   
            }
        });
    }

    @FXML public void clicarBotaoInicio() {
        fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }  
    @FXML public void clicarBotaoBarraGestao() {
        fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml","layout/TelaGestaoPlanos.fxml");
    }  

    @FXML private void criarEmpresa(){
        if(emEdicao == true){
            iniciarEdicao();
        }
        UIUtils.alternarMenu(caixaEscolhaCriar);
    }

    @FXML private void criarEmpresaSolicitante(){
        resultadoBusca.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            fecharTela();
            Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaSolicitante.fxml");
        });
        pause.play();
    }

    @FXML private void criarEmpresaExecutora(){
        resultadoBusca.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            fecharTela();
            Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaExecutora.fxml");
        });
        pause.play();
    }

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
        if ((empresasEncontradas.getItems() == null || empresasEncontradas.getItems().isEmpty()) && emEdicao == true) {
            UIUtils.alternarBotao("/images/pencil.png", "botao_editar", btnEditar, icone);
            emEdicao = false;
            labelVisible.set(false);
        }
    }

    private void atualizarQtdEncontrados(int qtdEncontrada){
        if(qtdEncontrada <= 1){
            if(qtdEncontrada == 0){
                resultadoBusca.setText("Nenhuma empresa foi encontrada.");
            }
            else{
                resultadoBusca.setText("1 empresa foi encontrada.");
            }
        }
        else{
            resultadoBusca.setText(qtdEncontrada+" empresas foram encontradas.");
        }
    }

    public void atualizarLista(List<EmpresaCardDTO> lista){    
        ObservableList<EmpresaCardDTO> observableList = FXCollections.observableArrayList(lista);
        empresasEncontradas.setItems(observableList);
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

    public void removerEmpresaDaTela(EmpresaCardDTO equip) {
        empresasEncontradas.getItems().remove(equip);
        atualizarQtdEncontrados(empresasEncontradas.getItems().size());
    }

    private final BooleanProperty labelVisible = new SimpleBooleanProperty(true);
    public BooleanProperty labelVisibleProperty() {
        return labelVisible;
    }

    public boolean getEmEdicao(){
        if(resultadoBusca.getText().equals("BUSCANDO...") || resultadoBusca.getText().equals("Carregando...")){
            return false;
        }
        return emEdicao;
    }

    public void fecharTela(){
        menuController.limparListener();
        menuController = null;
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setEmpresaManipulada(null);
        ContextoApp.getInstancia().setControladorEmpresa(null);
    }
}
