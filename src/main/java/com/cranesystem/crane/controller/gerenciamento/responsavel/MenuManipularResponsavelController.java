package com.cranesystem.crane.controller.gerenciamento.responsavel;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuManipularResponsavelController {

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
    }
    @FXML public void clicarBotaoInicio() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Voltar ao Início",
            "Tem certeza que deseja sair da tela sem salvar?",
            "AVISO:",
            null,
            null,
            "Todos os dados inseridos serão perdidos",
            null,
            null,
            null
        );
        var telaAtiva = ContextoApp.getInstancia().getTelaManipularAtiva();
        boolean pedirConfirmacao = telaAtiva == null || telaAtiva.temAlteracoes();
        boolean confirmacao = !pedirConfirmacao || AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            ContextoApp.getInstancia().setResponsavelManipulado(null);
            ContextoApp.getInstancia().setVoltarParaPlano(false);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    } 
    @FXML
    public void clicarBotaoVoltar() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Voltar ao Início",
            "Tem certeza que deseja sair da tela sem salvar?",
            "AVISO:",
            null,
            null,
            "Todos os dados inseridos serão perdidos",
            null,
            null,
            null
        );
        var telaAtiva = ContextoApp.getInstancia().getTelaManipularAtiva();
        boolean pedirConfirmacao = telaAtiva == null || telaAtiva.temAlteracoes();
        boolean confirmacao = !pedirConfirmacao || AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
            ContextoApp.getInstancia().setResponsavelManipulado(null);
            ContextoApp.getInstancia().setVoltarParaPlano(false);        
            if(voltarParaPlano && telaAtiva != null){
                telaAtiva.textoCarregando();
            }
            else{
                Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
            }
        }
    }
}
