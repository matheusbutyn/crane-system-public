package com.cranesystem.crane.controller.backup;

import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.ThemeHandler;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuBackupController {
    @FXML private Button btnExportarBackup;
    @FXML private Button btnRestaurarBackup;
    @FXML private Button btnItensInativos;
    @FXML private Button btnConexaoRede;
    @FXML private Button btnMudarTema;
    @FXML private ImageView icoExportar;
    @FXML private ImageView icoRestaurar;
    @FXML private ImageView icoItensInativos;
    @FXML private ImageView icoRede;
    @FXML private ImageView icon;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private VBox menuBackup;
    public static boolean exportar = true;
    public static boolean restaurar = false;
    public static boolean itensInativos = false;

    
    @FXML private void initialize(){
        atualizarTela();
    }

    @FXML private void atualizarTela(){
        icon.setImage(CacheImagensUtils.SOL);
        btnMudarTema.setText("TEMA: CLARO");
        menuBackup.getStylesheets().remove(UIUtils.darkTheme);
        menuBackup.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            menuBackup.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon, true);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icoExportar, true);
            UIUtils.inverterCor(icoRestaurar, true);
            UIUtils.inverterCor(icoItensInativos, true);
            if (icoRede != null) {
                UIUtils.inverterCor(icoRede, true);
            }
            icon.setImage(CacheImagensUtils.LUA);
            btnMudarTema.setText("TEMA: ESCURO");
        }
        else{
            menuBackup.getStylesheets().add(UIUtils.lightTheme);
        }
        menuBackup.applyCss();
        atualizarBotoes();
    }

    private void atualizarBotoes(){
        boolean dark = ContextoApp.darkTheme;
        if(exportar){
            UIUtils.alterarEstilo("botoes_menu_grande_selecionado", btnExportarBackup, icoExportar, true);
            UIUtils.alterarEstilo("botoes_menu_grande", btnRestaurarBackup, icoRestaurar, dark);
            UIUtils.alterarEstilo("botoes_menu_grande", btnItensInativos, icoItensInativos, dark);
        } else if(restaurar){
            UIUtils.alterarEstilo("botoes_menu_grande", btnExportarBackup, icoExportar, dark);
            UIUtils.alterarEstilo("botoes_menu_grande_selecionado", btnRestaurarBackup, icoRestaurar, true);
            UIUtils.alterarEstilo("botoes_menu_grande", btnItensInativos, icoItensInativos, dark);
        } else if(itensInativos){
            UIUtils.alterarEstilo("botoes_menu_grande", btnExportarBackup, icoExportar, dark);
            UIUtils.alterarEstilo("botoes_menu_grande", btnRestaurarBackup, icoRestaurar, dark);
            UIUtils.alterarEstilo("botoes_menu_grande_selecionado", btnItensInativos, icoItensInativos, true);
        }
    }

    @FXML private void clicarBotaoMudarTema(){
        if(ContextoApp.darkTheme){
            ContextoApp.darkTheme=false;
        }
        else{
            ContextoApp.darkTheme=true;
        }
        ThemeHandler.editarConfigJson(ThemeHandler.arquivoConfigPath);
        atualizarTela();
        if(exportar){
            Navegador.trocarTela("backup/MenuBackup.fxml","backup/TelaExportarBackup.fxml");
        }
        else if(restaurar){
            Navegador.trocarTela("backup/MenuBackup.fxml","backup/TelaRestaurarBackup.fxml");
        }
        else if(itensInativos){
            Navegador.trocarTela("backup/MenuBackup.fxml","backup/TelaItensInativos.fxml");
        }
    }

    @FXML public void clicarBotaoRestaurarBackup(){
        exportar = false;
        restaurar = true;
        itensInativos = false;
        Navegador.trocarTela("backup/MenuBackup.fxml","backup/TelaRestaurarBackup.fxml");
    }
    @FXML public void clicarBotaoExportarBackup(){
        exportar = true;
        restaurar = false;
        itensInativos = false;
        Navegador.trocarTela("backup/MenuBackup.fxml","backup/TelaExportarBackup.fxml");
    }
    @FXML public void clicarBotaoItensInativos(){
        exportar = false;
        restaurar = false;
        itensInativos = true;
        Navegador.trocarTela("backup/MenuBackup.fxml","backup/TelaItensInativos.fxml");
    }

    @FXML public void clicarBotaoConexaoRede() {
        com.cranesystem.crane.utils.ModalConfiguracaoRedeUI.abrirOverlay();
    }
    public static void resetarParaPrimeiraGuia() {
        exportar = true;
        restaurar = false;
        itensInativos = false;
    }

    @FXML public void clicarBotaoInicio() {
        resetarParaPrimeiraGuia();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML public void clicarBotaoVoltar() {
        resetarParaPrimeiraGuia();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    
}
