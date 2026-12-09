package com.cranesystem.crane.controller.alerta;

import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class AlertaPedirConfirmacaoController{
    @FXML private Label titulo;
    @FXML private Label cabecalho;
    @FXML private Label descricao;
    @FXML private Label descricao1;
    @FXML private Label descricao2;
    @FXML private Label preDescricao;
    @FXML private Label preDescricao1;
    @FXML private Label preDescricao2;
    @FXML private Pane caixaDaImagem;
    @FXML private ImageView imagem;
    @FXML private Button fechar;
    @FXML private Button confirmar;
    @FXML private Button cancelar;
    @FXML private VBox main;

    private Object chaveDeEspera;
    private boolean confirmacao = false;
    private boolean fechouNoX = false;

    public record AlertaPedirConfirmacaoDados(
        String tituloAlerta,
        String cabecalhoDoAlerta,
        String prePrincipal,
        String preDesc1,
        String preDesc2,
        String principal,
        String desc1,
        String desc2,
        Image foto,
        String textoConfirmar,
        String textoCancelar,
        String estiloConfirmar,
        String estiloCancelar
    ) {
        public AlertaPedirConfirmacaoDados(String tituloAlerta, String cabecalhoDoAlerta, String prePrincipal, String preDesc1, String preDesc2, String principal, String desc1, String desc2, Image foto) {
            this(tituloAlerta, cabecalhoDoAlerta, prePrincipal, preDesc1, preDesc2, principal, desc1, desc2, foto, "SIM", "NÃO", null, null);
        }

        public AlertaPedirConfirmacaoDados(String tituloAlerta, String cabecalhoDoAlerta, String prePrincipal, String preDesc1, String preDesc2, String principal, String desc1, String desc2, Image foto, String textoConfirmar, String textoCancelar) {
            this(tituloAlerta, cabecalhoDoAlerta, prePrincipal, preDesc1, preDesc2, principal, desc1, desc2, foto, textoConfirmar, textoCancelar, null, null);
        }
    }

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        AlertaUtils.getInstancia().setPedirConfirmacaoController(this);
        main.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                fecharJanela();
                event.consume();
            }
        });
        Platform.runLater(this::fecharFoco);
    }

    @FXML private void fecharFoco(){
        fechar.requestFocus();
    }

    @FXML private StackPane painel;

    @FXML public void preencherDadosAlerta (AlertaPedirConfirmacaoDados alertaDados, Object chaveDeEspera){    
        this.chaveDeEspera = chaveDeEspera;    
        titulo.setText(alertaDados.tituloAlerta());
        cabecalho.setText(alertaDados.cabecalhoDoAlerta());
        preDescricao.setText(alertaDados.prePrincipal());
        descricao.setText(alertaDados.principal());
        if(alertaDados.desc1() == null || alertaDados.preDesc1() == null){
            UIUtils.fecharMenu(descricao1);
            UIUtils.fecharMenu(preDescricao1);
        }
        else{  
            preDescricao1.setText(alertaDados.preDesc1());
            descricao1.setText(alertaDados.desc1());
        }
        if(alertaDados.desc2() == null || alertaDados.preDesc2() == null){
            UIUtils.fecharMenu(descricao2);
            UIUtils.fecharMenu(preDescricao2);
        }
        else{
            preDescricao2.setText(alertaDados.preDesc2());
            descricao2.setText(alertaDados.desc2());
        }
        if(alertaDados.foto() == null){
            UIUtils.fecharMenu(caixaDaImagem);
            descricao.setMaxWidth(770);
            descricao1.setMaxWidth(770);
            descricao2.setMaxWidth(770);
            descricao.setMinWidth(770);
            descricao1.setMinWidth(770);
            descricao2.setMinWidth(770);
        }
        else{
            imagem.setImage(alertaDados.foto());
            UIUtils.clipImage(imagem,painel);
        }

        if (confirmar != null) {
            String txtConf = (alertaDados.textoConfirmar() != null && !alertaDados.textoConfirmar().isEmpty())
                ? alertaDados.textoConfirmar() : "SIM";
            confirmar.setText(txtConf);
            if (txtConf.length() > 4) {
                confirmar.setPrefWidth(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
                confirmar.setMinWidth(170);
                confirmar.setStyle("-fx-font-size: 15px; -fx-padding: 10 20 10 20;");
            } else {
                confirmar.setPrefWidth(130);
                confirmar.setStyle("-fx-font-size: 25px;");
            }
            if (alertaDados.estiloConfirmar() != null && !alertaDados.estiloConfirmar().isEmpty()) {
                confirmar.getStyleClass().clear();
                confirmar.getStyleClass().addAll("button", alertaDados.estiloConfirmar());
            }
        }
        if (cancelar != null) {
            String txtCanc = (alertaDados.textoCancelar() != null && !alertaDados.textoCancelar().isEmpty())
                ? alertaDados.textoCancelar() : "NÃO";
            cancelar.setText(txtCanc);
            if (txtCanc.length() > 4) {
                cancelar.setPrefWidth(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
                cancelar.setMinWidth(170);
                cancelar.setStyle("-fx-font-size: 15px; -fx-padding: 10 20 10 20;");
            } else {
                cancelar.setPrefWidth(130);
                cancelar.setStyle("-fx-font-size: 25px;");
            }
            if (alertaDados.estiloCancelar() != null && !alertaDados.estiloCancelar().isEmpty()) {
                cancelar.getStyleClass().clear();
                cancelar.getStyleClass().addAll("button", alertaDados.estiloCancelar());
            } else if (txtCanc.toUpperCase().contains("DESCARTAR") || txtCanc.toUpperCase().contains("EXCLUIR")) {
                cancelar.getStyleClass().clear();
                cancelar.getStyleClass().addAll("button", "botao_excluir");
            }
        }
    }

    @FXML private void fecharJanela(){
        fechouNoX = true;
        confirmacao = false;
        Platform.exitNestedEventLoop(chaveDeEspera,null);
    }

    @FXML private void cancelar(){
        fechouNoX = false;
        confirmacao = false;
        Platform.exitNestedEventLoop(chaveDeEspera,null);
    }

    @FXML private void confirmar(){
        fechouNoX = false;
        confirmacao = true;
        Platform.exitNestedEventLoop(chaveDeEspera,null);
    }

    public boolean getEscolhaDoUsuario(){
        return confirmacao;
    }

    public boolean isFechouNoX() {
        return fechouNoX;
    }
}
