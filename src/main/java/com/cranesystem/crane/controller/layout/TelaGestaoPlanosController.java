package com.cranesystem.crane.controller.layout;

import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class TelaGestaoPlanosController {
    @FXML private VBox main;
    @FXML private ImageView icon;

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().limparInstancia();
    }
    
    @FXML public void clicarBotaoInicio() {
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }  
    @FXML public void clicarBotaoEquipamento() {
        Navegador.trocarTela("gerenciamento/equipamento/MenuGerenciarEquipamento.fxml", "gerenciamento/equipamento/TelaGerenciarEquipamento.fxml");
    }

    @FXML public void clicarBotaoGuindaste() {
        Navegador.trocarTela("gerenciamento/guindaste/MenuGerenciarGuindaste.fxml", "gerenciamento/guindaste/TelaGerenciarGuindaste.fxml");
    }

    @FXML public void clicarBotaoEmpresas() {
        Navegador.trocarTela("gerenciamento/empresas/MenuGerenciarEmpresa.fxml", "gerenciamento/empresas/TelaGerenciarEmpresa.fxml");
    }

    @FXML public void clicarBotaoResponsavel() {
        Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
    }

}
