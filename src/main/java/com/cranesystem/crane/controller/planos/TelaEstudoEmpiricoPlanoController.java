package com.cranesystem.crane.controller.planos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.TipoEquipamentoDAO;
import com.cranesystem.crane.dao.TipoSoloDAO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.TipoEquipamentoEntity;
import com.cranesystem.crane.entity.TipoSoloEntity;
import com.cranesystem.crane.services.MotorCalculoPlanoRigging;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class TelaEstudoEmpiricoPlanoController implements ITelaPlano{
    SessaoPlanoDTO sessaoAtual;
    
    @FXML private TextField campoQtdSapatas;
    @FXML private TextField campoResistenciaSolo; 
    @FXML private TextField campoDescricaoTipoSolo;
    @FXML private TextField campoResistenciaMin;
    @FXML private TextField campoResistenciaMax;
    @FXML private Label labelCargaSapata;
    @FXML private Label labelTensaoAdmissivel;
    @FXML private Label labelDimensoesMats;
    @FXML private Label labelAreaMats;
    @FXML private Label info;
    @FXML private VBox guindasteNull;
    @FXML private VBox equipamentoNull;
    @FXML private VBox sapatasNull;
    @FXML private VBox resistenciaNull;
    @FXML private VBox sapatasLancaParametrosNull;
    @FXML private VBox sapatasLancaParametrosNull1;
    @FXML private VBox momentoDeCargaNull;
    @FXML private VBox momentoDeCargaNull1;
    @FXML private Button botaoPreencherSapatas;
    @FXML private Label labelSapatas;
    @FXML private Label quantidadeSapatas;
    @FXML private Label cargaSapata;
    @FXML private Button preenchaSapatas;
    @FXML private Button preenchaSapatas1;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    private static final int LIMITE_TIPOS_SOLO = 15;

    @FXML private VBox painelNormalTipoSolo;
    @FXML private VBox painelInsercaoTipoSolo;
    @FXML private Button btnCriarTipoSolo;
    @FXML private Button btnEditarTipoSolo;
    private TipoSoloEntity tipoSoloEmEdicao;

    @FXML private SearchableComboBox<TipoSoloEntity> comboboxTipoSolo;

    TipoSoloDAO tiposoloDao = new TipoSoloDAO();
    EquipamentoDAO eqDao = new EquipamentoDAO();
    TipoEquipamentoDAO tipoeqDao = new TipoEquipamentoDAO();
    GuindasteDAO guindDao = new GuindasteDAO();

    private double contrapesoAdd;
    private Integer codTipoContrapesoAdd;

    private List<TipoSoloEntity> tiposSoloEncontrados = new ArrayList<>();
    private Map<Integer, TipoSoloEntity> mapaTipoSolo = new HashMap<>();
    private Map<Integer, EquipamentoEntity> mapaEquipamentos = new HashMap<>();

    private GuindasteEntity guindaste;
    private boolean dadosCarregados = false;

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private void initialize() {
        campoQtdSapatas.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",2));
        campoDescricaoTipoSolo.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",95));
        campoResistenciaSolo.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(2,2)); 
        campoResistenciaMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(2,2)); 
        campoResistenciaMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(2,2)); 
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setTelaPlanoAtiva(this);
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.ESTUDO);

        comboboxTipoSolo.setConverter(new StringConverter<TipoSoloEntity>() {
            @Override public String toString(TipoSoloEntity solo) {
                return solo == null ? "" : solo.toString();
            }
            @Override public TipoSoloEntity fromString(String string) {
                return null; 
            }
        });
        sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);
        setFisicaSoloListener();
        comboboxTipoSolo.setOnAction(event ->{
            event.consume();
            UIUtils.resetarCamposVazios(comboboxTipoSolo);
            atualizarTensaoAdimissivel();
        });

        if (btnEditarTipoSolo != null) {
            btnEditarTipoSolo.setDisable(true);
        }

        if(sessaoAtual != null){
            carregarDadosAsync();
        }
        else{
            atualizarVisibilidadeBotoesRedirecionamento();
            atualizarVisibilidadeBotoesFoco();
        }        
    }

    @FXML private StackPane matsStack;
    @FXML private StackPane sapatasStack;
    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoQtdSapatas);
        campoVazio |= UIUtils.checarCamposVazios(campoResistenciaSolo);
        campoVazio |= UIUtils.checarCamposVazios(comboboxTipoSolo);

        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        Integer qtdSapatas = ConversorNumericoUtils.formatarParaInt(campoQtdSapatas.getText());
        Double resisSolo = ConversorNumericoUtils.formatarParaDouble(campoResistenciaSolo.getText());
        TipoSoloEntity soloSelecionado = comboboxTipoSolo.getValue();
        boolean resisForaDoIntervalo = resisSolo != null && soloSelecionado != null
            && soloSelecionado.getResisPadraoMin() != null && soloSelecionado.getResisPadraoMax() != null
            && (resisSolo < soloSelecionado.getResisPadraoMin() || resisSolo > soloSelecionado.getResisPadraoMax());
        if ("chk_config_qtd_sapatas".equals(restricao) || (qtdSapatas != null && qtdSapatas <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoQtdSapatas);
        }
        if ("chk_plano_resis_solo".equals(restricao)
                || "chk_plano_resis_solo_intervalo".equals(restricao)
                || (resisSolo != null && resisSolo <= 0)
                || resisForaDoIntervalo) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoResistenciaSolo);
        }
        if ("fk_plano_tiposolo".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxTipoSolo);
        }
        if(momentoDeCargaNull.isVisible() || sapatasLancaParametrosNull1.isVisible() || equipamentoNull.isVisible() || guindasteNull.isVisible()){
            UIUtils.alterarEstilo("barra_de_navegacao_borda_vermelho","barra_de_navegacao", sapatasStack);
        }
        if(resistenciaNull.isVisible() || sapatasNull.isVisible() || momentoDeCargaNull1.isVisible() || sapatasLancaParametrosNull.isVisible()){
            UIUtils.alterarEstilo("barra_de_navegacao_borda_vermelho","barra_de_navegacao", matsStack);
        }
        return campoVazio;
    }

    private void carregarDadosAsync(){
        desativarParaTransicao();
        info.setText("Carregando...");
        Task<DadosTela> task = new Task<>() {
            @Override
            protected DadosTela call() {
                TipoEquipamentoDAO tipoeqDaoTask = new TipoEquipamentoDAO();
                TipoSoloDAO tiposoloDaoTask = new TipoSoloDAO();
                EquipamentoDAO eqDaoTask = new EquipamentoDAO();
                GuindasteDAO guindDaoTask = new GuindasteDAO();
                List<TipoSoloEntity> tiposSolo = tiposoloDaoTask.listarTodos();
                if(isCancelled()){
                    return null;
                }
                if(sessaoAtual != null && sessaoAtual.getPlano() != null && sessaoAtual.getPlano().getCodTipoSolo() != null){
                    Integer codSoloPlano = sessaoAtual.getPlano().getCodTipoSolo();
                    boolean presente = tiposSolo.stream().anyMatch(s -> codSoloPlano.equals(s.getCodTipoSolo()));
                    if (!presente) {
                        TipoSoloEntity soloInativo = tiposoloDaoTask.buscarPorId(codSoloPlano);
                        if (soloInativo != null) {
                            tiposSolo.add(soloInativo);
                        }
                    }
                }
                List<TipoEquipamentoEntity> tiposEquipamentos = tipoeqDaoTask.listarTodos();
                if(isCancelled()){
                    return null;
                }
                List<EquipamentoEntity> equipamentos = eqDaoTask.listarTodos();
                if(isCancelled()){
                    return null;
                }
                GuindasteEntity guindasteEncontrado = null;
                if(sessaoAtual.getPlano().getCodGuind() != null){
                    guindasteEncontrado = guindDaoTask.buscarPorId(
                        sessaoAtual.getPlano().getCodGuind()
                    );
                }
                return new DadosTela(
                    tiposSolo,
                    tiposEquipamentos,
                    equipamentos,
                    guindasteEncontrado
                );
            }
        };

        task.setOnSucceeded(event -> {
            DadosTela dados = task.getValue();
            if(dados == null){
                return;
            }
            tiposSoloEncontrados = dados.tiposSolo();
            guindaste = dados.guindaste();
            mapaTipoSolo.clear();
            mapaEquipamentos.clear();
            for(TipoSoloEntity tipoSolo : tiposSoloEncontrados){
                mapaTipoSolo.put(
                    tipoSolo.getCodTipoSolo(),
                    tipoSolo
                );
            }
            for(TipoEquipamentoEntity tipoEq : dados.tiposEquipamentos()){
                if(tipoEq.getDescricao().equals("CONTRAPESO ADICIONAL")){
                    codTipoContrapesoAdd = tipoEq.getCodTipoEq();
                    break;
                }
            }
            for(EquipamentoEntity equipamento : dados.equipamentos()){
                mapaEquipamentos.put(
                    equipamento.getCodEquip(),
                    equipamento
                );
            }
            preencherCaixaTipoSolo();
            calcularContrapesoAdicional();
            dadosCarregados = true;
            preencherTela();
            atualizarTensaoAdimissivel();
            recalcularFisicaDoSolo();
            atualizarVisibilidadeBotoesRedirecionamento();
            atualizarVisibilidadeBotoesFoco();
            info.setText("");
            if(sessaoAtual.getEmEdicao()){
                Platform.runLater(()->{
                    info.setText("Modo de Edição");
                });
            }
            if(sessaoAtual.getEmVisualizacao()){
            Platform.runLater(()->{
                info.setText("Modo de Visualização");
                btnSair.setText("VOLTAR");
            });
            }
            ativarAposTransicao();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosEstud()) {
                Platform.runLater(this::temCamposVazios);
            }
        });
        task.setOnFailed(event -> {
            info.setText("");
            if(task.getException() != null){
                task.getException().printStackTrace();
            }
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha ao carregar os dados!",
                "Erro ao buscar os dados no banco de dados"
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            ativarAposTransicao();
        });
        Thread thread = new Thread(task, "carregar-estudo-empirico");
        thread.setDaemon(true);
        thread.start();
    }

    private record DadosTela(
        List<TipoSoloEntity> tiposSolo,
        List<TipoEquipamentoEntity> tiposEquipamentos,
        List<EquipamentoEntity> equipamentos,
        GuindasteEntity guindaste
    ){}

    @FXML private void avancarSecao(){
        if (sessaoAtual != null) {
            sessaoAtual.setCaminhoTelaAtual("planos/TelaAmarracaoPlano.fxml");
        }
        salvarSecao();
        Navegador.trocarTela(null, "planos/TelaAmarracaoPlano.fxml");
    }

    @FXML private void clicarBotaoInicio(){
        ContextoApp.getInstancia().setSessaoPlano(null);
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void criarTipoSolo(){
        if (tiposSoloEncontrados != null && tiposSoloEncontrados.size() >= LIMITE_TIPOS_SOLO) {
            atualizarEstadoBotaoCriarTipoSolo();
            return;
        }
        this.tipoSoloEmEdicao = null;
        campoDescricaoTipoSolo.clear();
        campoResistenciaMin.clear();
        campoResistenciaMax.clear();
        painelNormalTipoSolo.setVisible(false);
        painelNormalTipoSolo.setManaged(false);
        painelInsercaoTipoSolo.setVisible(true);
        painelInsercaoTipoSolo.setManaged(true);
        campoDescricaoTipoSolo.requestFocus();
        configurarAcoesEnterTipoSolo();
    }

    @FXML private void editarTipoSolo(){
        if(comboboxTipoSolo.getValue() == null){
            return;
        }
        TipoSoloEntity solo = mapaTipoSolo.get(comboboxTipoSolo.getValue().getCodTipoSolo());
        if(solo == null){
            solo = comboboxTipoSolo.getValue();
        }
        this.tipoSoloEmEdicao = solo;

        campoDescricaoTipoSolo.setText(solo.getDescricao() != null ? solo.getDescricao() : "");
        campoResistenciaMin.setText(solo.getResisPadraoMin() != null ? ConversorNumericoUtils.formatarDoubleParaBr(solo.getResisPadraoMin()) : "");
        campoResistenciaMax.setText(solo.getResisPadraoMax() != null ? ConversorNumericoUtils.formatarDoubleParaBr(solo.getResisPadraoMax()) : "");

        painelNormalTipoSolo.setVisible(false);
        painelNormalTipoSolo.setManaged(false);
        painelInsercaoTipoSolo.setVisible(true);
        painelInsercaoTipoSolo.setManaged(true);
        campoDescricaoTipoSolo.requestFocus();
        configurarAcoesEnterTipoSolo();
    }

    private void configurarAcoesEnterTipoSolo() {
        campoDescricaoTipoSolo.setOnAction(event -> {
            event.consume();
            if(campoDescricaoTipoSolo.getText()!=null && !campoDescricaoTipoSolo.getText().isEmpty()){
                if(campoResistenciaMin.getText()==null || campoResistenciaMin.getText().isEmpty()){
                    campoResistenciaMin.requestFocus();
                }
                else if(campoResistenciaMax.getText()==null || campoResistenciaMax.getText().isEmpty()){
                    campoResistenciaMax.requestFocus();
                }
                else{
                    confirmarNovoTipoSolo();
                }
            }
        });
        campoResistenciaMin.setOnAction(event -> {
            event.consume();
            if(campoResistenciaMin.getText()!=null && !campoResistenciaMin.getText().isEmpty()){
                if(campoDescricaoTipoSolo.getText()==null || campoDescricaoTipoSolo.getText().isEmpty()){
                    campoDescricaoTipoSolo.requestFocus();
                }
                else if(campoResistenciaMax.getText()==null || campoResistenciaMax.getText().isEmpty()){
                    campoResistenciaMax.requestFocus();
                }
                else{
                    confirmarNovoTipoSolo();
                }
            }
        });
        campoResistenciaMax.setOnAction(event -> {
            event.consume();
            if(campoResistenciaMax.getText()!=null && !campoResistenciaMax.getText().isEmpty()){
                if(campoDescricaoTipoSolo.getText()==null || campoDescricaoTipoSolo.getText().isEmpty()){
                    campoDescricaoTipoSolo.requestFocus();
                }
                else if(campoResistenciaMin.getText()==null || campoResistenciaMin.getText().isEmpty()){
                    campoResistenciaMin.requestFocus();
                }
                else{
                    confirmarNovoTipoSolo();
                }
            }
        });
    }

    @FXML private void excluirTipoSolo(){
        if(comboboxTipoSolo.getValue() == null){
            return;
        }
        TipoSoloEntity tipoSolo = mapaTipoSolo.get(
            comboboxTipoSolo.getValue().getCodTipoSolo()
        );
        if(tipoSolo == null){
            tipoSolo = comboboxTipoSolo.getValue();
        }
        if(tipoSolo == null){
            return;
        }
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Tipo do Solo",
            "Tem certeza que deseja excluir este tipo do solo?",
            "Tipo do Solo:",
            null,
            null,
            tipoSolo.getDescricao(),
            null,
            null,
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            boolean sucesso = tiposoloDao.deletar(tipoSolo.getCodTipoSolo());
            if (sucesso) {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Sucesso",
                    "Tipo do solo excluído!",
                    tipoSolo.getDescricao()
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
                comboboxTipoSolo.setValue(null);
                carregarDadosAsync();
            } else {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Falha na exclusão!",
                    "Erro ao deletar no banco de dados."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            }
        }
    }

    @FXML private void confirmarNovoTipoSolo(){
        boolean ehEdicao = (this.tipoSoloEmEdicao != null);
        if (!ehEdicao && tiposSoloEncontrados != null && tiposSoloEncontrados.size() >= LIMITE_TIPOS_SOLO) {
            atualizarEstadoBotaoCriarTipoSolo();
            cancelarNovoTipoSolo();
            return;
        }
        boolean descricaoEstaCompleta = campoDescricaoTipoSolo.getText() != null && !campoDescricaoTipoSolo.getText().isEmpty();
        boolean resisMinEstaCompleta = campoResistenciaMin.getText() != null && !campoResistenciaMin.getText().isEmpty();
        boolean resisMaxEstaCompleta = campoResistenciaMax.getText() != null && !campoResistenciaMax.getText().isEmpty();
        if(!descricaoEstaCompleta || !resisMinEstaCompleta || !resisMaxEstaCompleta){
            UIUtils.checarCamposVazios(campoDescricaoTipoSolo);
            UIUtils.checarCamposVazios(campoResistenciaMin);
            UIUtils.checarCamposVazios(campoResistenciaMax);
            return;
        }

        Double rMin = ConversorNumericoUtils.formatarParaDouble(campoResistenciaMin.getText());
        Double rMax = ConversorNumericoUtils.formatarParaDouble(campoResistenciaMax.getText());
        if (rMin != null && rMin <= 0) {
            UIUtils.marcarCampoInvalido(campoResistenciaMin);
            return;
        }
        if (rMin != null && rMax != null && rMax < rMin) {
            UIUtils.marcarCampoInvalido(campoResistenciaMin);
            UIUtils.marcarCampoInvalido(campoResistenciaMax);
            return;
        }

        if (ehEdicao) {
            TipoSoloEntity existente = tiposoloDao.buscarPorDescricao(campoDescricaoTipoSolo.getText());
            if (existente != null && !existente.getCodTipoSolo().equals(tipoSoloEmEdicao.getCodTipoSolo())) {
                UIUtils.marcarCampoInvalido(campoDescricaoTipoSolo);
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Erro",
                    "Descrição duplicada!",
                    "Já existe outro tipo de solo com esta descrição."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
                return;
            }
            tipoSoloEmEdicao.setDescricao(campoDescricaoTipoSolo.getText());
            tipoSoloEmEdicao.setResisPadraoMin(rMin);
            tipoSoloEmEdicao.setResisPadraoMax(rMax);
            boolean atualizou = tiposoloDao.atualizar(tipoSoloEmEdicao);
            if (!atualizou) {
                UIUtils.marcarCampoInvalido(campoDescricaoTipoSolo);
                return;
            }
            Integer codSalvo = tipoSoloEmEdicao.getCodTipoSolo();
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Tipo do solo atualizado!",
                tipoSoloEmEdicao.getDescricao()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            finalizarFormularioTipoSolo(codSalvo);
        } else {
            TipoSoloEntity novoTipoSolo = new TipoSoloEntity();
            novoTipoSolo.setDescricao(campoDescricaoTipoSolo.getText());
            novoTipoSolo.setResisPadraoMin(rMin);
            novoTipoSolo.setResisPadraoMax(rMax);
            Integer codSolo = tiposoloDao.salvar(novoTipoSolo);
            if (codSolo == null) {
                UIUtils.marcarCampoInvalido(campoDescricaoTipoSolo);
                return;
            }
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Novo tipo do solo criado!",
                novoTipoSolo.getDescricao()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            finalizarFormularioTipoSolo(codSolo);
        }
    }

    private void finalizarFormularioTipoSolo(Integer codSoloSelecionar) {
        this.tipoSoloEmEdicao = null;
        carregarDadosAsync();
        if (codSoloSelecionar != null) {
            comboboxTipoSolo.setValue(tiposoloDao.buscarPorId(codSoloSelecionar));
        }
        atualizarTensaoAdimissivel();
        campoDescricaoTipoSolo.setOnAction(null);
        campoResistenciaMin.setOnAction(null);
        campoResistenciaMax.setOnAction(null);
        painelInsercaoTipoSolo.setVisible(false);
        painelInsercaoTipoSolo.setManaged(false);
        painelNormalTipoSolo.setVisible(true);
        painelNormalTipoSolo.setManaged(true);
        campoDescricaoTipoSolo.clear();
        campoResistenciaMin.clear();
        campoResistenciaMax.clear();
    }

    @FXML private void cancelarNovoTipoSolo(){
        this.tipoSoloEmEdicao = null;
        painelInsercaoTipoSolo.setVisible(false);
        painelInsercaoSoloSetManagedFalse();
        painelNormalTipoSolo.setVisible(true);
        painelNormalTipoSolo.setManaged(true);
        campoDescricaoTipoSolo.clear();
        campoResistenciaMin.clear();
        campoResistenciaMax.clear();
    }

    private void painelInsercaoSoloSetManagedFalse(){
        painelInsercaoTipoSolo.setManaged(false);
    }


    @Override
    public void salvarSecao(){
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        ConfiguracaoPlanoEntity configPlano = sessaoAtual.getConfiguracao();
        Double resisSolo = null;
        Integer qtdSapatas = null;
        if(campoResistenciaSolo.getText()!=null && !campoResistenciaSolo.getText().isEmpty()){
            resisSolo = ConversorNumericoUtils.formatarParaDouble(campoResistenciaSolo.getText());
        }
        if(campoQtdSapatas.getText()!=null && !campoQtdSapatas.getText().isEmpty()){
            qtdSapatas = ConversorNumericoUtils.formatarParaInt(campoQtdSapatas.getText());
        }
        Integer codTipoSolo = null;
        if(comboboxTipoSolo.getValue()!=null){
            codTipoSolo = comboboxTipoSolo.getValue().getCodTipoSolo();
        }
        plano.setResisSolo(resisSolo);
        plano.setCodTipoSolo(codTipoSolo);
        configPlano.setQtdSapatas(qtdSapatas);
        sessaoAtual.setConfiguracao(configPlano);
        sessaoAtual.setPlano(plano);
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
        limparListener();
    }

    @FXML private void atualizarVisibilidadeBotoesFoco(){
        if(campoQtdSapatas!=null && !campoQtdSapatas.getText().isEmpty()){
            UIUtils.fecharMenu(sapatasNull);
        }
        else{
            UIUtils.abrirMenu(sapatasNull);
        }
        if(campoResistenciaSolo!=null && !campoResistenciaSolo.getText().isEmpty()){
            UIUtils.fecharMenu(resistenciaNull);
        }
        else{
            UIUtils.abrirMenu(resistenciaNull);
        }
    }

    @FXML private boolean atualizarVisibilidadeBotoesRedirecionamento(){
        if(sessaoAtual == null){
            return false;
        }
        boolean isVisible = true;
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        ConfiguracaoPlanoEntity configuracaoPlano = sessaoAtual.getConfiguracao();
        if(configuracaoPlano.getAberturaSapatas()!=null && configuracaoPlano.getSapatasMedLateral() !=null && configuracaoPlano.getSapatasMedLongit() != null && configuracaoPlano.getLancaAnguloMax() != null && configuracaoPlano.getLancaAnguloMin()!=null&&configuracaoPlano.getRaioOpMax()!=null){
            UIUtils.fecharMenu(sapatasLancaParametrosNull);
            UIUtils.fecharMenu(sapatasLancaParametrosNull1);
        }
        else{
            UIUtils.abrirMenu(sapatasLancaParametrosNull);
            UIUtils.abrirMenu(sapatasLancaParametrosNull1);
            isVisible = false;
        }
        if(configuracaoPlano.getMomentoMax()!=null){
            UIUtils.fecharMenu(momentoDeCargaNull);
            UIUtils.fecharMenu(momentoDeCargaNull1);
        }
        else{
            UIUtils.abrirMenu(momentoDeCargaNull);
            UIUtils.abrirMenu(momentoDeCargaNull1);
            isVisible = false;
        }
        if(plano.getCodGuind()!=null){
            UIUtils.fecharMenu(guindasteNull);
        }
        else{
            UIUtils.abrirMenu(guindasteNull);
            isVisible = false;
        }
        if(plano.getQtdCarga()!= null && plano.getQtdCarga()>0 && plano.getPesoCarga()!=null && plano.getDescCarga()!=null && !plano.getDescCarga().isEmpty()){
            UIUtils.fecharMenu(equipamentoNull);
        }
        else{
            UIUtils.abrirMenu(equipamentoNull);
            isVisible = false;
        }
        return isVisible;
    }
    
    @FXML private void direcionarAbaGuindaste(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaGuindastePlano.fxml");
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaGuindastePlano.fxml");
        });
    }

    @FXML private void direcionarAbaEquipamentos(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaEquipamentosPlano.fxml");
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaEquipamentosPlano.fxml");
        });
    }

    @FXML private void direcionarAbaParametros(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaParametrosOperacionaisPlano.fxml");
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaParametrosOperacionaisPlano.fxml");
        });
    } 

    @FXML private void direcionarAbaMomento(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) sessaoAtual.setCaminhoTelaAtual("planos/TelaMomentoCargaPlano.fxml");
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaMomentoCargaPlano.fxml");
        });
    }

    @FXML private void focarQtdSapatas(){
        if(atualizarVisibilidadeBotoesRedirecionamento()){
            campoQtdSapatas.requestFocus();
        }
    }

    @FXML private void focarResistenciaEmpirica(){
        cancelarNovoTipoSolo();
        campoResistenciaSolo.requestFocus();
    }

    private void atualizarEstadoBotaoCriarTipoSolo() {
        if (btnCriarTipoSolo != null) {
            btnCriarTipoSolo.setDisable(tiposSoloEncontrados != null && tiposSoloEncontrados.size() >= LIMITE_TIPOS_SOLO);
        }
    }

    private void preencherCaixaTipoSolo(){
        ObservableList<TipoSoloEntity> lista = FXCollections.observableArrayList();
        for(TipoSoloEntity solo : tiposSoloEncontrados){
            lista.add(solo);
        }
        comboboxTipoSolo.setItems(lista);
        atualizarEstadoBotaoCriarTipoSolo();
        if(sessaoAtual != null && sessaoAtual.getPlano() != null){
            Integer codTipoSolo = sessaoAtual.getPlano().getCodTipoSolo();
            if(codTipoSolo != null){
                comboboxTipoSolo.setValue(
                    mapaTipoSolo.get(codTipoSolo)
                );
            }
        }
        if (btnEditarTipoSolo != null) {
            btnEditarTipoSolo.setDisable(comboboxTipoSolo.getValue() == null);
        }
    }

    private void preencherTela(){
        ConfiguracaoPlanoEntity configPlano = sessaoAtual.getConfiguracao();
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        Integer qtdSapatas = configPlano.getQtdSapatas();
        Double resisSolo = plano.getResisSolo();
        if(configPlano.getAberturaSapatas()!=null && configPlano.getAberturaSapatas().contains("Esteiras")){
            if(botaoPreencherSapatas.isVisible()) botaoPreencherSapatas.setText("Preencha a quantidade de esteiras acima");
            if(preenchaSapatas.isVisible()) preenchaSapatas.setText("Preencha as esteiras e lança na aba Parâmetros");
            if(preenchaSapatas1.isVisible())    preenchaSapatas1.setText("Preencha as esteiras e lança na aba Parâmetros");
            quantidadeSapatas.setText("Quantidade de Esteiras*");
            cargaSapata.setText("Carga na Esteira");
            labelSapatas.setText("ESTEIRAS");
            if(qtdSapatas==null) qtdSapatas = 2;
        }
        if(qtdSapatas!=null){
            campoQtdSapatas.setText(ConversorNumericoUtils.formatarIntParaBr(qtdSapatas));
        } 
        if(resisSolo!=null){
            campoResistenciaSolo.setText(ConversorNumericoUtils.formatarDoubleParaBr(resisSolo));
        }        
        if(plano.getCodTipoSolo() != null){
            comboboxTipoSolo.setValue(
                mapaTipoSolo.get(plano.getCodTipoSolo())
            );
        }
    }

    private void calcularContrapesoAdicional(){
        contrapesoAdd = 0;
        if(codTipoContrapesoAdd == null){
            return;
        }
        if(sessaoAtual.getEquipamentosPlano()!=null){
            for(PlanoEquipamentoEntity planoEquipamento : sessaoAtual.getEquipamentosPlano()){
                EquipamentoEntity equipamento = mapaEquipamentos.get(planoEquipamento.getCodEquip());
                if(equipamento == null){
                    continue;
                }
                if(equipamento.getCodTipoEq() == codTipoContrapesoAdd){
                    contrapesoAdd = planoEquipamento.getPesoAtribuido();
                    break;
                }
            }
        }
    }

    private void atualizarTensaoAdimissivel(){
        TipoSoloEntity solo = comboboxTipoSolo.getValue();
        if(solo != null){
            if(solo.getResisPadraoMin() != null && solo.getResisPadraoMax() != null &&
               Double.compare(solo.getResisPadraoMin(), solo.getResisPadraoMax()) == 0){
                labelTensaoAdmissivel.setText(ConversorNumericoUtils.formatarDoubleParaBr(solo.getResisPadraoMin())+" kgf/cm^2");
            }
            else{
                labelTensaoAdmissivel.setText(ConversorNumericoUtils.formatarDoubleParaBr(solo.getResisPadraoMin())+" a "+ConversorNumericoUtils.formatarDoubleParaBr(solo.getResisPadraoMax())+" kgf/cm^2");
            }
        }
        else{
            labelTensaoAdmissivel.setText("");
        }
        if (btnEditarTipoSolo != null) {
            btnEditarTipoSolo.setDisable(solo == null);
        }
    }

    private ChangeListener<String> listenerFisicaSolo;
    private WeakChangeListener<String> weakListenerFisicaSolo;

    private void setFisicaSoloListener() {
        // toda vez que a sapata ou o solo mudar, vai recalcular tudo
        listenerFisicaSolo = (obs, oldValue, newValue) -> {
            if (campoQtdSapatas.getText() != null && !campoQtdSapatas.getText().isEmpty()) {
                UIUtils.resetarCamposVazios(campoQtdSapatas);
            }
            if (campoResistenciaSolo.getText() != null && !campoResistenciaSolo.getText().isEmpty()) {
                UIUtils.resetarCamposVazios(campoResistenciaSolo);
            }
            recalcularFisicaDoSolo();
            if(campoQtdSapatas.getText() != null && !campoQtdSapatas.getText().isEmpty()){
                UIUtils.alterarEstilo("barra_de_navegacao","barra_de_navegacao_borda_vermelho", matsStack);
            }
        };
        weakListenerFisicaSolo = new WeakChangeListener<>(listenerFisicaSolo);
        campoQtdSapatas.textProperty().addListener(weakListenerFisicaSolo);
        campoResistenciaSolo.textProperty().addListener(weakListenerFisicaSolo);
    }

    private void recalcularFisicaDoSolo() {
        if(sessaoAtual == null || !dadosCarregados){
            return;
        }
        atualizarVisibilidadeBotoesRedirecionamento();
        atualizarVisibilidadeBotoesFoco();
        String txtQtdSapatas = campoQtdSapatas.getText();
        String txtResistencia = campoResistenciaSolo.getText();
        // para evitar que NullPointer e campos apagados afetem os calculos
        if (txtQtdSapatas == null || txtQtdSapatas.isEmpty() || 
            txtResistencia == null || txtResistencia.isEmpty()) {
            labelCargaSapata.setText("0,00 kg");
            labelAreaMats.setText("0,00 m^2");
            labelDimensoesMats.setText("0,00 cm x 0,00 cm");
            return;
        }

        Double qtdSapatas = ConversorNumericoUtils.formatarParaDouble(txtQtdSapatas);
        Double resistenciaSolo = ConversorNumericoUtils.formatarParaDouble(txtResistencia);

        // se tiver zeros e formatação inválida nada é feito

        ConfiguracaoPlanoEntity configPlano = sessaoAtual.getConfiguracao();
        Double capacidadeMax = configPlano.getMomentoMax();
        Double raioMax = configPlano.getRaioOpMax();
        Double aberturaLongit = configPlano.getSapatasMedLongit();
        Double aberturaLateral = configPlano.getSapatasMedLateral();
        if(capacidadeMax==null || raioMax==null || aberturaLongit == null || aberturaLateral == null){
            return;
        }
        if(guindaste == null){
            return;
        }
        double pesoGuindaste = guindaste.getPeso();
        // um cálculo alimenta o próximo de forma sequencial
        double cargaSapata = MotorCalculoPlanoRigging.calcularCargaNaSapata(
            capacidadeMax,
            raioMax,
            pesoGuindaste,
            aberturaLongit,
            aberturaLateral,
            qtdSapatas,
            contrapesoAdd
        );
        double areaMats = MotorCalculoPlanoRigging.calcularAreaMats(
            cargaSapata,
            resistenciaSolo
        );
        double dimensaoMats = MotorCalculoPlanoRigging.calcularDimensaoMats(
            areaMats
        );
        // entrega o resultado para a tela
        labelCargaSapata.setText(
            ConversorNumericoUtils.formatarDoubleParaBr(cargaSapata) + " kg"
        );
        labelAreaMats.setText(
            ConversorNumericoUtils.formatarDoubleParaBr(areaMats)+" m^2"
        );
        labelDimensoesMats.setText(
            ConversorNumericoUtils.formatarDoubleParaBr(dimensaoMats)+
            " cm x "+
            ConversorNumericoUtils.formatarDoubleParaBr(dimensaoMats)+
            " cm"
        );
    }

    private void limparListener(){
        if(weakListenerFisicaSolo != null){
            campoQtdSapatas.textProperty().removeListener(weakListenerFisicaSolo);
            campoResistenciaSolo.textProperty().removeListener(weakListenerFisicaSolo);
        }
        this.weakListenerFisicaSolo = null;
        this.listenerFisicaSolo = null;
    }

    @FXML private void sairSemSalvar(){
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
            ContextoApp.getInstancia().finalizarVisualizacao();
            Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
            return;
        }
        String cabecalho = "Tem certeza que deseja descartar esse plano?";
        String principal = "Todos os dados do plano serão perdidos";
        if(sessaoAtual.getEmEdicao() == true){
            cabecalho = "Tem certeza que deseja cancelar a edição?";
            principal = "Todas as modificações serão perdidas";
        }

        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Voltar ao Início",
            cabecalho,
            "AVISO:",
            null,
            null,
            principal,
            null,
            null,
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if(confirmacao){
            ContextoApp.getInstancia().setSessaoPlano(null);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    }

    public  void executarDepoisDeRenderizar(Runnable acao) {
        desativarParaTransicao();
        info.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> acao.run());
        pause.play();
    }

    @FXML private VBox barraNavegacao;
    @FXML private HBox botoesAvancar;
    public void desativarParaTransicao(){
        barraNavegacao.setMouseTransparent(true);
        botoesAvancar.setMouseTransparent(true);
        MenuElaborarPlanoController menuCtrlDesat = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlDesat != null && menuCtrlDesat.menuLateral != null) {
            menuCtrlDesat.menuLateral.setMouseTransparent(true);
        }
    }
    public void ativarAposTransicao(){
        barraNavegacao.setMouseTransparent(false);
        botoesAvancar.setMouseTransparent(false);
        MenuElaborarPlanoController menuCtrlAtiv = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlAtiv != null && menuCtrlAtiv.menuLateral != null) {
            menuCtrlAtiv.menuLateral.setMouseTransparent(false);
        }
    }
}