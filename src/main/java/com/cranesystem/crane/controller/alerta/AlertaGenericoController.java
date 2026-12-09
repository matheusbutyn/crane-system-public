package com.cranesystem.crane.controller.alerta;

import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class AlertaGenericoController{
    @FXML private Label titulo;
    @FXML private Label cabecalho;
    @FXML private Label descricao;
    @FXML private Button fechar;
    @FXML private VBox main;

    private Object chaveDeEspera;

    public record AlertaGenericoDados(String tituloAlerta, String cabecalhoDoAlerta, String descricaoAlerta) {}

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        AlertaUtils.getInstancia().setAlertaGenericoController(this);
        main.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE
                    || event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                cancelar();
                event.consume();
            }
        });
        Platform.runLater(this::fecharFoco);
    }

    @FXML private void fecharFoco(){
        fechar.requestFocus();
    }

    @FXML public void preencherDadosAlerta (AlertaGenericoDados alertaDados, Object chaveDeEspera){   
        this.chaveDeEspera = chaveDeEspera;     
        // os textos de erros SQL agora são montados pelo SQLstate e chegam prontos em alertaDados
        descricao.setWrapText(true);
        if(alertaDados.tituloAlerta().equals("ERRO CRÍTICO")){
            cabecalho.setWrapText(true);                        
        }
        titulo.setText(alertaDados.tituloAlerta());
        cabecalho.setText(alertaDados.cabecalhoDoAlerta());
        descricao.setText(alertaDados.descricaoAlerta());
    }

    @FXML private void cancelar(){
        try{
            Platform.exitNestedEventLoop(chaveDeEspera,null);
        }
        catch(IllegalArgumentException e){
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
            AlertaUtils.forceFecharAlerta();
            ExceptionHandler.setException(e);
        }
    }

    @FXML private void confirmar(){
        try{
            Platform.exitNestedEventLoop(chaveDeEspera,null);
        }
        catch(IllegalArgumentException e){
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
            AlertaUtils.forceFecharAlerta();
            ExceptionHandler.setException(e);
        }
    }


}
