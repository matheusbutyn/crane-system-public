package com.cranesystem.crane.controller.card;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.gerenciamento.equipamento.TelaGerenciarEquipamentoController;
import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

public class CardEquipamentoController {
    @FXML private Label cardTipoEquipamento;
    @FXML private Label cardNomeEquipamento;
    @FXML private Label cardPesoEquipamento;
    @FXML private HBox layoutCard;
    @FXML private ImageView iconeEditar;
    @FXML private ImageView iconeExcluir;
    @FXML private HBox botoesEdicao;

    private EquipamentoCardDTO equipamento;
    private EquipamentoDAO equipDao = new EquipamentoDAO();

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
        var controlador = ContextoApp.getInstancia().getControladorTelaEquipamento();
        if (controlador != null) {
            botoesEdicao.visibleProperty().bind(controlador.labelVisibleProperty());
        }
    }

    public void preencherDados(EquipamentoCardDTO equipamento) {
        this.equipamento = equipamento;
        cardTipoEquipamento.setText(equipamento.getTipoEquip());
        cardNomeEquipamento.setText(equipamento.getDescricao());
        cardPesoEquipamento.setText(ConversorNumericoUtils.formatarDoubleParaBr(equipamento.getPeso())+" kg");
    }

    @FXML public void editarEquipamento(){
        TelaGerenciarEquipamentoController tela = ContextoApp.getInstancia().getControladorTelaEquipamento();
        tela.setResultadoBusca("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            ContextoApp.getInstancia().getControladorTelaEquipamento().fecharTela();
            ContextoApp.getInstancia().setEquipamentoManipulado(equipamento);
            Navegador.trocarTela("gerenciamento/equipamento/MenuManipularEquipamento.fxml", "gerenciamento/equipamento/TelaManipularEquipamento.fxml");
        });
        pause.play(); 
    }

    @FXML public void excluirEquipamento() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Equipamento",
            "Tem certeza que deseja excluir este equipamento?",
            "Tipo:",
            "Descrição:",
            "Peso:",
            equipamento.getTipoEquip(), 
            equipamento.getDescricao(), 
            equipamento.getPeso()+" kg",
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (!confirmacao) {
            return;
        }

        Integer codEquip = equipamento.getCodEquip();

        // 2. Verifica se está vinculado a Guindastes e pede confirmação para desvincular
        if (equipDao.estaVinculadoAGuindaste(codEquip)) {
            AlertaPedirConfirmacaoDados alertaDadosGuindaste = new AlertaPedirConfirmacaoDados(
                "Equipamento Vinculado",
                "Esse equipamento está vinculado a um ou mais guindastes!",
                "Aviso:",
                null,
                null,
                "Esse equipamento será desvinculado e deletado. Continuar?", 
                null, 
                null,
                null
            );
            boolean confirmacaoGuindastes = AlertaUtils.getInstancia().pedirConfirmacao(alertaDadosGuindaste);
            if (!confirmacaoGuindastes) {
                return;
            }
            equipDao.desvincularDeGuindastes(codEquip);
        }

        // 3. Efetua a exclusão do equipamento
        boolean deletou = equipDao.deletar(codEquip);
        if (deletou) {
            TelaGerenciarEquipamentoController tela = ContextoApp.getInstancia().getControladorTelaEquipamento();
            tela.removerEquipamentoDaTela(equipamento);
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Equipamento deletado!",
                "O equipamento foi deletado com sucesso"
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);    
        }
    }
}
