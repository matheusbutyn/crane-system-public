package com.cranesystem.crane.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.state.ContextoApp;

public class Navegador {

    // A variável estática que guarda a casca do sistema inteiro
    private static BorderPane painelPrincipal;
    private static StackPane stackPanePrincipal;
    private static String caminhoTelaAtual;

    // Passo A: O Menu Principal usa isso para se registrar no navegador
    public static void registrarCasca(BorderPane borderPane, StackPane stackPane) {
        painelPrincipal = borderPane;
        stackPanePrincipal = stackPane;
        if (stackPanePrincipal != null) {
            stackPanePrincipal.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == javafx.scene.input.KeyCode.F1) {
                    AjudaContextualUtils.abrirAjuda(caminhoTelaAtual);
                    event.consume();
                }
            });
        }
    }

    public static StackPane getStackPanePrincipal(){
        return stackPanePrincipal;
    }

    // Passo B: qualquer controlador do sistema chama isso para trocar de tela
    public static void trocarTela(String caminhoMenu, String caminhoTela) {
        try {
            // Se você quiser manter o mesmo menu, basta passar nulo ou o mesmo caminho
            // Carrega o menu primeiro para que seus controladores se registrem no contexto antes da tela
            if (caminhoMenu != null) {
                Parent novoMenu = FXMLLoader.load(Navegador.class.getResource("/view/" + caminhoMenu));
                UIUtils.configurarScrollSuave(novoMenu);
                UIUtils.configurarAtalhosBusca(novoMenu);
                UIUtils.configurarTooltipsIcones(novoMenu);
                painelPrincipal.setLeft(novoMenu);
            }
            if (caminhoTela != null) {
                caminhoTelaAtual = caminhoTela;
                Parent novaTela = FXMLLoader.load(Navegador.class.getResource("/view/" + caminhoTela));
                UIUtils.configurarScrollSuave(novaTela);
                UIUtils.configurarTooltipsIcones(novaTela);
                UIUtils.configurarVisibilidadeBadgesVazios(novaTela);
                AjudaContextualUtils.injetarBotaoAjuda(novaTela, caminhoTela);
                //stackPanePrincipal.getChildren().clear();
                painelPrincipal.setCenter(novaTela);
                if (ContextoApp.getInstancia().isModoVisualizacao()) {
                    javafx.application.Platform.runLater(() -> UIUtils.bloquearCamposParaVisualizacao(novaTela));
                }
            }
        } catch (IOException e) {
            System.out.println("Erro do navegador ao tentar carregar as telas!");
            e.printStackTrace();
            try{
                MenuElaborarPlanoController.resetCaminhoTelaAtual();
                ContextoApp.getInstancia().setControladorMenuElaborarPlano(null);
                ContextoApp.getInstancia().setTelaManipularAtiva(null);
                ContextoApp.getInstancia().setTelaPlanoAtiva(null);
                Parent novoMenu = FXMLLoader.load(Navegador.class.getResource("/view/" + "layout/MenuInicial.fxml"));
                painelPrincipal.setLeft(novoMenu);
                Parent novaTela = FXMLLoader.load(Navegador.class.getResource("/view/" + "layout/TelaInicial.fxml"));
                painelPrincipal.setCenter(novaTela);
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    ("ERRO CRÍTICO"),
                    ("Ocorreu um erro ao carregar a tela!"),
                    ("MENU: "+caminhoMenu+"\nTELA: "+caminhoTela+"\n"+e.getClass()+":\n"+e.getLocalizedMessage())
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);               
            }
            catch(IOException f){
                ContextoApp.getInstancia().limparInstancia();
                System.out.println("ERRO CRÍTICO: erro ao carregar as telas! Recuperação não foi possível.");
                e.printStackTrace();
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    ("ERRO CRÍTICO"),
                    ("Ocorreu um erro crítico ao carregar a tela!"),
                    ("A recuperação não foi possível!\nMENU: "+caminhoMenu+"\nTELA: "+caminhoTela+"\n"+f.getClass()+":\n"+f.getLocalizedMessage())
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }        
        }
    }
}
