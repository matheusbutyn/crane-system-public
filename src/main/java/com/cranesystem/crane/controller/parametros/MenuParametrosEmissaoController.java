package com.cranesystem.crane.controller.parametros;

import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SessaoParametros;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuParametrosEmissaoController {
    @FXML private Button btnLegendas;
    @FXML private Button btnConsideracoesGerais;
    @FXML private Button btnDireitosAutorais;
    @FXML private ImageView icoLegendas;
    @FXML private ImageView icoConsideracoesGerais;
    @FXML private ImageView icoDireitosAutorais;
    public static boolean legenda = true;
    public static boolean consideracoes = false;
    public static boolean direitos = false;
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
        atualizarBotoes();
    }

    private void atualizarBotoes(){
        if(legenda){
            UIUtils.alterarEstilo("botoes_menu_grande_selecionado", btnLegendas, icoLegendas, true);
            UIUtils.alterarEstilo("botoes_menu_grande", btnConsideracoesGerais, icoConsideracoesGerais, ContextoApp.darkTheme);
            UIUtils.alterarEstilo("botoes_menu_grande", btnDireitosAutorais, icoDireitosAutorais, ContextoApp.darkTheme);
        }
        if(consideracoes){
            UIUtils.alterarEstilo("botoes_menu_grande", btnLegendas, icoLegendas, ContextoApp.darkTheme);
            UIUtils.alterarEstilo("botoes_menu_grande_selecionado", btnConsideracoesGerais, icoConsideracoesGerais, true);
            UIUtils.alterarEstilo("botoes_menu_grande", btnDireitosAutorais, icoDireitosAutorais, ContextoApp.darkTheme);
        }
        if(direitos){
            UIUtils.alterarEstilo("botoes_menu_grande", btnLegendas, icoLegendas, ContextoApp.darkTheme);
            UIUtils.alterarEstilo("botoes_menu_grande", btnConsideracoesGerais, icoConsideracoesGerais, ContextoApp.darkTheme);
            UIUtils.alterarEstilo("botoes_menu_grande_selecionado", btnDireitosAutorais, icoDireitosAutorais, true);
        }
    }

    @FXML public void clicarBotaoConsideracoesGerais(){
        legenda = false;
        consideracoes = true;
        direitos = false;
        SessaoParametros.tipoAtual = SessaoParametros.TipoTexto.CONSIDERACOES;
        Navegador.trocarTela("parametros/MenuParametrosEmissao.fxml","parametros/TelaParametrosGeral.fxml");
    }
    @FXML public void clicarBotaoLegendas(){
        legenda = true;
        consideracoes = false;
        direitos = false;
        Navegador.trocarTela("parametros/MenuParametrosEmissao.fxml","parametros/TelaLegendas.fxml");
    }
    @FXML public void clicarBotaoDireitosAutorais(){
        legenda = false;
        consideracoes = false;
        direitos = true;
        SessaoParametros.tipoAtual = SessaoParametros.TipoTexto.DIREITOS_AUTORAIS;
        Navegador.trocarTela("parametros/MenuParametrosEmissao.fxml","parametros/TelaParametrosGeral.fxml");
    }
    public static void resetarParaPrimeiraGuia() {
        legenda = true;
        consideracoes = false;
        direitos = false;
    }

    @FXML public void clicarBotaoTelaInicial() {
        resetarParaPrimeiraGuia();
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML public void clicarBotaoVoltar() {
        resetarParaPrimeiraGuia();
        if(ContextoApp.getInstancia().getVoltarParaPlano()){
            ContextoApp.getInstancia().setVoltarParaPlano(false);
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml",null);
        }
        else{
            ContextoApp.getInstancia().setVoltarParaPlano(false);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    }
}
