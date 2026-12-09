package com.cranesystem.crane.controller.layout;

import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuGestaoPlanosController {
    @FXML private ImageView icon;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private VBox menuGestaoPlanos;

    @FXML private void initialize(){
        menuGestaoPlanos.getStylesheets().remove(UIUtils.lightTheme);
        menuGestaoPlanos.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            menuGestaoPlanos.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon, true);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
        }
        else{
            menuGestaoPlanos.getStylesheets().add(UIUtils.lightTheme);
        }
    }

    @FXML public void clicarBotaoConsultarPlanos() {
        Navegador.trocarTela("planos/MenuConsultarPlanos.fxml", "planos/TelaConsultarPlanos.fxml");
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

    @FXML public void clicarBotaoInicio() {
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML public void clicarBotaoVoltar() {
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    
}
