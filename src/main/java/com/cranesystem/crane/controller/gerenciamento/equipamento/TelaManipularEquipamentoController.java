package com.cranesystem.crane.controller.gerenciamento.equipamento;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dao.TipoEquipamentoDAO;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.entity.TipoEquipamentoEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.controller.gerenciamento.ITelaManipular;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TelaManipularEquipamentoController implements ITelaManipular{
    @FXML Label tituloTela;
    @FXML Label tituloBarra;
    @FXML TextField campoDescricao;
    @FXML TextField campoPeso;
    @FXML TextField campoDigitarTipo;
    @FXML SearchableComboBox<String> comboboxTipo;
    @FXML HBox painelNormal;
    @FXML HBox painelInsercao;

    private Map<Integer, String> mapaTipos = new HashMap<>();

    EquipamentoEntity equipamento;
    EquipamentoDAO eqDao = new EquipamentoDAO();
    TipoEquipamentoDAO tipoDao = new TipoEquipamentoDAO();
    @FXML private Label tipoEquipamento;

    private ChangeListener<String> listenerB; 
    private WeakChangeListener<String> weakListenerB;
    public void setTituloListener() {
        listenerB = (obs, oldValue, newValue) -> {
            atualizaTitulo();
        };
        weakListenerB = new WeakChangeListener<>(listenerB);
        comboboxTipo.valueProperty().addListener(weakListenerB);
    }
    
    public void limparListener(){
        if (weakListenerB != null) {
            comboboxTipo.valueProperty().removeListener(weakListenerB);
        }
        this.listenerB = null;
        this.weakListenerB = null;
    }

    @FXML private void atualizaTitulo(){
        String tipoString = comboboxTipo != null ? comboboxTipo.getValue() : null;
        if(tipoString != null && !tipoString.isBlank()){
            tipoEquipamento.setText(tipoString);
        } else {
            tipoEquipamento.setText("");
        }
    }

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private VBox main;

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setTelaManipularAtiva(this);
        if(ContextoApp.getInstancia().getEquipamentoManipulado() == null){
            criarEquipamento();
        }
        else{
            editarEquipamento();
        }
        // campo peso só aceita numeros, ponto e virgula
        campoPeso.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2));
        // campo descricao só aceita letras, espaços, numeros, parentesis, ponto e traço
        campoDescricao.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9Øø.,()\\-:/\"\\s]*$",145));
        // campo de novo tipo de equipamento, só aceita letras e espaços
        campoDigitarTipo.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ\\s]*$",95));
        Platform.runLater(this::setTituloListener);
        Platform.runLater(this::atualizaTitulo);
        Platform.runLater(() -> estadoInicial = capturarEstado());
    }

    private String estadoInicial;

    private String capturarEstado(){
        return String.join("|",
            campoDescricao.getText() == null ? "" : campoDescricao.getText(),
            campoPeso.getText() == null ? "" : campoPeso.getText(),
            comboboxTipo.getValue() == null ? "" : comboboxTipo.getValue(),
            campoDigitarTipo.getText() == null ? "" : campoDigitarTipo.getText()
        );
    }

    @Override
    public boolean temAlteracoes(){
        return estadoInicial != null && !estadoInicial.equals(capturarEstado());
    }
    
    @FXML private boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoDescricao);
        campoVazio |= UIUtils.checarCamposVazios(campoPeso);
        campoVazio |= UIUtils.checarCamposVazios(comboboxTipo);
        return campoVazio;
    }

    @FXML private void mensagemAoSalvarEditar(){
        if(SQLstate.compareCodigoErroSQL("23505")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Esse equipamento já existe!",
                equipamento.getDescricao()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);                   
        }
        else if(tituloTela.getText().equals("CRIAR EQUIPAMENTO")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Novo equipamento criado!",
                equipamento.getDescricao()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
        else{
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Equipamento editado!",
                equipamento.getDescricao()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
    }

    @FXML private void salvarEquipamento(){
        Double peso = ConversorNumericoUtils.formatarParaDouble(campoPeso.getText());
        if(peso == null){
            campoPeso.setText(null);
        }
        if(temCamposVazios()){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha no salvamento!",
                "Preencha todos os campos obrigatórios antes de salvar."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);      
            return;      
        }
        String descricao = campoDescricao.getText();       
        int codTipoEq = obterCodigoTipoCombobox();
        equipamento.setDescricao(descricao);
        equipamento.setPeso(peso);
        equipamento.setCodTipoEq(codTipoEq);
        if(tituloTela.getText().equals("CRIAR EQUIPAMENTO")){
            Integer codEquip = eqDao.salvar(equipamento);
            if(codEquip == null){
                return;
            }
            mensagemAoSalvarEditar();
        }
        else if(tituloTela.getText().equals("EDITAR EQUIPAMENTO")){
            boolean atualizou = eqDao.atualizar(equipamento);
            if(!atualizou){
                return;
            }
            mensagemAoSalvarEditar();
        }        
        boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
        fecharTela();
        if(voltarParaPlano){
            textoCarregando();
        }
        else{
            Navegador.trocarTela("gerenciamento/equipamento/MenuGerenciarEquipamento.fxml", "gerenciamento/equipamento/TelaGerenciarEquipamento.fxml");
        }
    }
    @FXML private void criarTipo(){
        painelNormal.setVisible(false);
        painelNormal.setManaged(false);
        painelInsercao.setVisible(true);
        painelInsercao.setManaged(true);
        campoDigitarTipo.requestFocus();
        campoDigitarTipo.setOnAction(event -> {
            event.consume();
            confirmarNovoTipo();
            campoDigitarTipo.setOnAction(null);
        });
    }
    @FXML private void excluirTipo(){
        TipoEquipamentoEntity tipoEq = new TipoEquipamentoEntity();
        tipoEq = tipoDao.buscarPorId(obterCodigoTipoCombobox());
        if(tipoEq==null){
            return;
        }
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Tipo de Equipamento",
            "Tem certeza que deseja excluir este tipo de equipamento?",
            "Tipo:",
            null,
            null,
            tipoEq.getDescricao(),
            null,
            null,
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if(confirmacao){
            boolean deletou = tipoDao.deletar(tipoEq.getCodTipoEq());
            if(deletou){
                preencherCaixaTipos();
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Tipo de equipamento deletado!",
                    "O tipo de equipamento foi deletado com sucesso"
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }
        }
    }

    @FXML private void cancelarNovoTipo(){
        campoDigitarTipo.clear();
        painelInsercao.setVisible(false);
        painelInsercao.setManaged(false);
        painelNormal.setVisible(true);
        painelNormal.setManaged(true);
    }
    
    @FXML private void confirmarNovoTipo(){
        campoDigitarTipo.setOnAction(null);
        if(campoDigitarTipo.getText() != null && !campoDigitarTipo.getText().isEmpty()){
            TipoEquipamentoEntity novoTipo = new TipoEquipamentoEntity();
            novoTipo.setDescricao(campoDigitarTipo.getText()); 
            SQLstate.setOverrideErrorMessage(true);
            Integer codTipo = tipoDao.salvar(novoTipo);
            if(SQLstate.compareCodigoErroSQL("23505") || codTipo == null){
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Erro",
                    "Esse tipo de equipamento já existe!",
                    novoTipo.getDescricao()
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                UIUtils.marcarCampoInvalido(campoDigitarTipo);
                return;
            }
            else{
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Novo tipo de equipamento criado!",
                    novoTipo.getDescricao()
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }
            preencherCaixaTipos();
            comboboxTipo.setValue(campoDigitarTipo.getText());
        }
        campoDigitarTipo.clear();
        painelInsercao.setVisible(false);
        painelInsercao.setManaged(false);
        painelNormal.setVisible(true);
        painelNormal.setManaged(true);
        campoDigitarTipo.clear();
    }
    private int obterCodigoTipoCombobox(){
        if (comboboxTipo == null || comboboxTipo.getValue() == null) {
            return -1;
        }
        String valor = comboboxTipo.getValue();
        for(Map.Entry<Integer, String> entrySCB : mapaTipos.entrySet()){
            int codEncontrado = entrySCB.getKey();
            String tipo = entrySCB.getValue();
            if(valor.equals(tipo)){
                return codEncontrado;
            }
        }
        return -1;
    }


    @FXML private Button deletarBotao;
    @FXML private void clicarBotaoDeletar(){
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Equipamento",
            "Tem certeza que deseja excluir este equipamento?",
            "Tipo:",
            "Descrição:",
            "Peso:",
            cardEquipamento.getTipoEquip(), 
            cardEquipamento.getDescricao(), 
            cardEquipamento.getPeso()+" kg",
            null
        );
        boolean confirmacaoExclusao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (!confirmacaoExclusao) {
            return;
        }

        Integer codEquip = equipamento.getCodEquip();

        // Verifica se está vinculado a Guindastes e pede confirmação para desvincular
        if (eqDao.estaVinculadoAGuindaste(codEquip)) {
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
            eqDao.desvincularDeGuindastes(codEquip);
        }

        // 3. Efetua a exclusão do equipamento
        boolean deletou = eqDao.deletar(codEquip);
        if (deletou) {
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Equipamento deletado!",
                "O equipamento foi deletado com sucesso"
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
            fecharTela();
            if (voltarParaPlano) { 
                textoCarregando();
            } else {
                Navegador.trocarTela("gerenciamento/equipamento/MenuGerenciarEquipamento.fxml", "gerenciamento/equipamento/TelaGerenciarEquipamento.fxml");
            }    
        }
    }
    

    private void criarEquipamento(){
        equipamento = new EquipamentoEntity();
        UIUtils.fecharMenu(deletarBotao);
        tituloTela.setText("CRIAR EQUIPAMENTO");
        tituloBarra.setText("CRIAR EQUIPAMENTO");
        preencherCaixaTipos();
    }

    private EquipamentoCardDTO cardEquipamento;
    private void editarEquipamento(){
        cardEquipamento = ContextoApp.getInstancia().getEquipamentoManipulado();
        if (cardEquipamento == null || cardEquipamento.getCodEquip() == null) {
            return;
        }
        equipamento = eqDao.buscarPorId(cardEquipamento.getCodEquip());
        if (equipamento == null) {
            return;
        }
        TipoEquipamentoEntity tipo = equipamento.getCodTipoEq() != null ? tipoDao.buscarPorId(equipamento.getCodTipoEq()) : null;
        String descricaoTipo = tipo != null ? tipo.getDescricao() : "";
        tituloTela.setText("EDITAR EQUIPAMENTO");
        tituloBarra.setText("EDITAR EQUIPAMENTO");
        campoDescricao.setText(equipamento.getDescricao());
        campoPeso.setText(ConversorNumericoUtils.formatarDoubleParaBr(equipamento.getPeso()));
        preencherCaixaTipos();
        comboboxTipo.setValue(descricaoTipo);
    }

    private void preencherCaixaTipos(){
        ObservableList<String> listaTipos = FXCollections.observableArrayList();
        comboboxTipo.setItems(listaTipos);
        List<TipoEquipamentoEntity> tiposEncontrados = tipoDao.listarTodos();
        int indice = 0;
        for(TipoEquipamentoEntity tipo : tiposEncontrados){
            int cod = tipo.getCodTipoEq();
            String descricao = tipo.getDescricao();
            comboboxTipo.getItems().add(descricao);
            mapaTipos.put(cod, descricao);
            if(indice == 0){
                comboboxTipo.setValue(descricao);
            }
            indice++;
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
        boolean confirmacao = !temAlteracoes() || AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            fecharTela();
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    }  
    @FXML public void clicarBotaoBarraGestao() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Sair sem Salvar",
            "Tem certeza que deseja sair da tela sem salvar?",
            "AVISO:",
            null,
            null,
            "Todos os dados inseridos serão perdidos",
            null,
            null,
            null
        );
        boolean confirmacao = !temAlteracoes() || AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            fecharTela();
            Navegador.trocarTela("layout/MenuGestaoPlanos.fxml","layout/TelaGestaoPlanos.fxml");
        }
    }   
    @FXML public void clicarBotaoBarraGerenciar() {
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Sair sem Salvar",
            "Tem certeza que deseja sair da tela sem salvar?",
            "AVISO:",
            null,
            null,
            "Todos os dados inseridos serão perdidos",
            null,
            null,
            null
        );
        boolean confirmacao = !temAlteracoes() || AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            fecharTela();
            Navegador.trocarTela("gerenciamento/equipamento/MenuGerenciarEquipamento.fxml", "gerenciamento/equipamento/TelaGerenciarEquipamento.fxml");
        }
    }
    @FXML public void clicarBotaoX(){
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Sair sem Salvar",
            "Tem certeza que deseja sair da tela sem salvar?",
            "AVISO:",
            null,
            null,
            "Todos os dados inseridos serão perdidos",
            null,
            null,
            null
        );
        boolean confirmacao = !temAlteracoes() || AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
            fecharTela();
            if(voltarParaPlano){
                textoCarregando();
            }
            else{            
                Navegador.trocarTela("gerenciamento/equipamento/MenuGerenciarEquipamento.fxml", "gerenciamento/equipamento/TelaGerenciarEquipamento.fxml");
            }
        }
    }

    public void textoCarregando(){
        tipoEquipamento.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
        });
        pause.play();
    }
    
    
    public void fecharTela(){
        limparListener();
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setEquipamentoManipulado(null);
    }
}
