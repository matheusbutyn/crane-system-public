package com.moove.crane.controller.card;

import com.moove.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.moove.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.moove.crane.controller.gerenciamento.responsavel.TelaGerenciarResponsavelController;
import com.moove.crane.dao.EngenheiroDAO;
import com.moove.crane.dao.RiggerDAO;
import com.moove.crane.dto.ResponsavelCardDTO;
import com.moove.crane.state.ContextoApp;
import com.moove.crane.utils.AlertaUtils;
import com.moove.crane.utils.CacheImagensUtils;
import com.moove.crane.utils.Navegador;
import com.moove.crane.utils.UIUtils;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class CardResponsavelController {
    @FXML private Label cardTipoResponsavel;
    @FXML private Label cardNomeResponsavel;
    @FXML private Label cardRegistroResponsavel;
    @FXML private HBox layoutCard;
    @FXML private ImageView iconeEditar;
    @FXML private ImageView iconeExcluir;
    @FXML private HBox botoesEdicao;

    private ResponsavelCardDTO responsavel;

    RiggerDAO riggerDao = new RiggerDAO();
    EngenheiroDAO engenheiroDao = new EngenheiroDAO();

    @FXML private void initialize(){
        layoutCard.getStylesheets().remove(UIUtils.lightTheme);
        layoutCard.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            layoutCard.getStylesheets().add(UIUtils.darkTheme);
        }
        else{
            layoutCard.getStylesheets().add(UIUtils.lightTheme);
        }
        iconeExcluir.setImage(CacheImagensUtils.LIXEIRA);
        iconeEditar.setImage(CacheImagensUtils.LAPIS); 
        setControllerB();
    }

    public void setControllerB() {
        var controlador = ContextoApp.getInstancia().getControladorTelaResponsavel();
        if (controlador != null) {
            botoesEdicao.visibleProperty().bind(controlador.labelVisibleProperty());
        }
    }

    public void preencherDados(ResponsavelCardDTO responsavel) {
        this.responsavel = responsavel;
        if(responsavel.getTipo() == ContextoApp.TipoDoResponsavel.RIGGER){
            cardTipoResponsavel.setText("RIGGER");
        }
        else if(responsavel.getTipo() == ContextoApp.TipoDoResponsavel.ENGENHEIRO){
            cardTipoResponsavel.setText("ENGENHEIRO");
        }        
        cardNomeResponsavel.setText(responsavel.getNome());
        cardRegistroResponsavel.setText(responsavel.getRegistro());
    }

    @FXML public void editarResponsavel(){
        TelaGerenciarResponsavelController tela = ContextoApp.getInstancia().getControladorTelaResponsavel();
        tela.setResultadoBusca("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            ContextoApp.getInstancia().getControladorTelaResponsavel().fecharTela();
            ContextoApp.getInstancia().setResponsavelManipulado(responsavel);
            ContextoApp.getInstancia().setTipoResponsavelManipulado(responsavel.getTipo());
            Navegador.trocarTela("gerenciamento/responsavel/MenuManipularResponsavel.fxml", "gerenciamento/responsavel/TelaManipularResponsavel.fxml");
        });
        pause.play(); 
    }

    @FXML public void excluirResponsavel() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Responsável",
            "Tem certeza que deseja excluir este responsável?",
            "Ocupação:",
            "Nome:",
            "Registro:",
            cardTipoResponsavel.getText(),
            responsavel.getNome(),
            responsavel.getRegistro(),
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if (confirmacao) {
            if(responsavel.getTipo() == ContextoApp.TipoDoResponsavel.RIGGER){
                boolean deletou = riggerDao.deletar(responsavel.getCodResp());
                if (deletou) {
                    TelaGerenciarResponsavelController tela = ContextoApp.getInstancia().getControladorTelaResponsavel();
                    tela.removerResponsavelDaTela(responsavel);
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Sucesso",
                        "Rigger deletado!",
                        "O rigger foi deletado com sucesso"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                } else {
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Erro",
                        "Falha na exclusão!",
                        "Erro ao deletar no banco de dados"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                }
            }
            else if(responsavel.getTipo() == ContextoApp.TipoDoResponsavel.ENGENHEIRO){
                boolean deletou = engenheiroDao.deletar(responsavel.getCodResp());
                if (deletou) {
                    TelaGerenciarResponsavelController tela = ContextoApp.getInstancia().getControladorTelaResponsavel();
                    tela.removerResponsavelDaTela(responsavel);
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Sucesso",
                        "Engenheiro deletado!",
                        "O engenheiro foi deletado com sucesso"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                } else {
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Erro",
                        "Falha na exclusão!",
                        "Erro ao deletar no banco de dados"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                }
            }
        }
    }
}
