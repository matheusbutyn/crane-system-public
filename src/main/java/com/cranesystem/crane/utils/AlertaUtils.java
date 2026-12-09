package com.cranesystem.crane.utils;

import java.io.IOException;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController;
import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.state.SQLstate;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public class AlertaUtils{
    private final Object chaveDeEspera = new Object();
    private static AlertaUtils instancia;
    private AlertaPedirConfirmacaoController pedirConfirmacaoController;
    private AlertaGenericoController alertaGenericoController;
    private boolean fechouNoX = false;

    private AlertaUtils() {}

    public static AlertaUtils getInstancia() {
        if (instancia == null) {
            instancia = new AlertaUtils();
        }
        return instancia;
    }

    public boolean foiFechadoNoX() {
        return fechouNoX;
    }

    @FXML public static void criarAlerta(String caminhoAlerta) {
        StackPane stackPanePrincipal = Navegador.getStackPanePrincipal();
        try {
            Parent alerta = FXMLLoader.load(Navegador.class.getResource("/view/alerta/" + caminhoAlerta));
            stackPanePrincipal.getChildren().add(alerta);
        } 
        catch (IOException e) {
            e.printStackTrace();      
            instancia=null;
        }
    }

    @FXML public static void fecharAlerta() {
        StackPane stackPanePrincipal = Navegador.getStackPanePrincipal();
        if (stackPanePrincipal.getChildren().size() > 1) {
            stackPanePrincipal.getChildren().remove(stackPanePrincipal.getChildren().size() - 1);
        }
    }

    @FXML public static void forceFecharAlerta() {
        try{
            Platform.exitNestedEventLoop(AlertaUtils.getInstancia().chaveDeEspera, null);
        }
        catch(IllegalArgumentException e){
            System.out.print(e.getLocalizedMessage());
        }
        fecharAlerta();
        AlertaUtils.getInstancia().alertaGenericoController = null;
        AlertaUtils.getInstancia().pedirConfirmacaoController = null;
        instancia = null;
    }

    public void setPedirConfirmacaoController(AlertaPedirConfirmacaoController pedirConfirmacaoController) {
        this.pedirConfirmacaoController = pedirConfirmacaoController;
    }
    public void setAlertaGenericoController(AlertaGenericoController alertaGenericoController) {
        this.alertaGenericoController = alertaGenericoController;
    }

    public AlertaPedirConfirmacaoController getPedirConfirmacaoController() {
        return pedirConfirmacaoController;
    }
    public AlertaGenericoController getAlertaGenericoController() {
        return alertaGenericoController;
    }

    @FXML public void alertaGenerico(AlertaGenericoDados alertaDados) {
        // proteção: componentes de UI só podem ser manipulados na FX Application Thread
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> alertaGenerico(alertaDados));
            return;
        }
        if(alertaGenericoController==null){
            criarAlerta("AlertaGenerico.fxml");
            alertaGenericoController.preencherDadosAlerta(alertaDados, chaveDeEspera);
            Platform.enterNestedEventLoop(chaveDeEspera); 
            fecharAlerta();
            alertaGenericoController = null;
            instancia = null;
        }
        else{
            try{
                Platform.exitNestedEventLoop(chaveDeEspera,null);
            }
            catch(IllegalArgumentException e){
                SQLstate.clearException();
                AlertaUtils.getInstancia().alertaGenericoController = null;
                AlertaUtils.getInstancia().pedirConfirmacaoController = null;
                instancia = null;
            }
        }
    }   
    
    // perguntas de sim ou não
    @FXML public boolean pedirConfirmacao(AlertaPedirConfirmacaoDados alertaDados) {
        boolean escolhaUsuario = false;
        fechouNoX = false;
        if(pedirConfirmacaoController==null){
            criarAlerta("PedirConfirmacao.fxml");
            pedirConfirmacaoController.preencherDadosAlerta(alertaDados, chaveDeEspera);
            Platform.enterNestedEventLoop(chaveDeEspera); 
            fecharAlerta();
            escolhaUsuario = pedirConfirmacaoController.getEscolhaDoUsuario();
            fechouNoX = pedirConfirmacaoController.isFechouNoX();
            pedirConfirmacaoController = null;
            instancia = null;            
        }
        else{
            Platform.exitNestedEventLoop(chaveDeEspera,null);
        }
        return escolhaUsuario;
    }
}
