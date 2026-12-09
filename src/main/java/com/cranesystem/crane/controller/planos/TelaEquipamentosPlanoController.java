package com.cranesystem.crane.controller.planos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.controlsfx.control.SearchableComboBox;
import org.controlsfx.control.ToggleSwitch;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.TipoEquipamentoDAO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.TipoEquipamentoEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.application.Platform;

public class TelaEquipamentosPlanoController implements ITelaPlano{
    private static final int LIMITE_EQUIPAMENTOS_LISTA = 8;
    private static final int LIMITE_MASSA_TOTAL = 8;
    private static final int LIMITE_MASSA_ICADA_SEM_CABO = 7;
    private static final int LIMITE_MASSA_ICADA_COM_CABO = 6;
    private static final int LIMITE_MASSA_ESLINGA = 3;

    SessaoPlanoDTO sessaoAtual;

    @FXML private VBox vboxEquipamentos;
    @FXML private Button btnAdicionarEquip;
    @FXML private Button btnCriarEquip;
    @FXML private TextField campoDescCarga;
    @FXML private TextField campoPesoCarga;
    @FXML private TextField campoQtdCarga;
    @FXML private TextField campoDescCabo;
    @FXML private TextField campoCompCabo;
    @FXML private TextField campoPesoCabo;
    @FXML private TextField campoPernasCabo;
    @FXML private TextField campoDiametroCabo;
    @FXML private Label info;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    @FXML private List<VBox> listaEquipamentos = new ArrayList<>();

    private List<TipoEquipamentoEntity> tiposEncontrados = new ArrayList<>();
    private List<EquipamentoEntity> equipamentosEncontrados = new ArrayList<>();
    private Set<Integer> codGuindRecomendados = new HashSet<>();

    Map<String, Integer> mapaTipoReverse = new HashMap<>();
    Map<String, Integer> mapaEquipamentoReverse = new HashMap<>();

    private Map<Integer, EquipamentoEntity> mapaEquipamentos = new HashMap<>();
    private Map<Integer, TipoEquipamentoEntity> mapaTipos = new HashMap<>();

    private boolean dadosCarregados = false;

    @FXML public VBox main;
    @FXML private ImageView icon1;

    private boolean atualizandoOpcoesEquipamento = false;
    private boolean atualizandoLimitesEquipamento = false;

    @FXML private void initialize() { 
        campoDescCarga.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",55));
        campoPesoCarga.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
        campoQtdCarga.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",3));
        campoDescCabo.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",60));
        campoCompCabo.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        campoPesoCabo.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2));
        campoPernasCabo.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",3));
        campoDiametroCabo.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));

        campoDescCabo.textProperty().addListener((obs, oldVal, newVal) -> atualizarLimitesEquipamentos());
        campoPernasCabo.textProperty().addListener((obs, oldVal, newVal) -> atualizarLimitesEquipamentos());
        campoDiametroCabo.textProperty().addListener((obs, oldVal, newVal) -> atualizarLimitesEquipamentos());
        campoCompCabo.textProperty().addListener((obs, oldVal, newVal) -> atualizarLimitesEquipamentos());
        campoPesoCabo.textProperty().addListener((obs, oldVal, newVal) -> atualizarLimitesEquipamentos());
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
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.EQUIPAMENTO);

        sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);

        setCarregamentoInicialAsync();
    }

    private void setCarregamentoInicialAsync(){
        desativarParaTransicao();
        info.setText("Carregando...");
        Task<DadosTela> task = new Task<>() {
            @Override
            protected DadosTela call() {
                TipoEquipamentoDAO tipoDaoTask = new TipoEquipamentoDAO();
                EquipamentoDAO equipDaoTask = new EquipamentoDAO();
                GuindasteDAO guindDaoTask = new GuindasteDAO();
                List<TipoEquipamentoEntity> tipos = tipoDaoTask.listarTodos();
                if(isCancelled()){
                    return null;
                }
                List<EquipamentoEntity> equipamentos = equipDaoTask.listarTodos();
                if(isCancelled()){
                    return null;
                }
                if (sessaoAtual != null && sessaoAtual.getEquipamentosPlano() != null) {
                    for (PlanoEquipamentoEntity pe : sessaoAtual.getEquipamentosPlano()) {
                        if (pe.getCodEquip() != null && equipamentos.stream().noneMatch(e -> e.getCodEquip().equals(pe.getCodEquip()))) {
                            EquipamentoEntity inativo = equipDaoTask.buscarPorId(pe.getCodEquip());
                            if (inativo != null) {
                                equipamentos.add(inativo);
                                if (inativo.getCodTipoEq() != null && tipos.stream().noneMatch(t -> t.getCodTipoEq().equals(inativo.getCodTipoEq()))) {
                                    TipoEquipamentoEntity tipoInativo = tipoDaoTask.buscarPorId(inativo.getCodTipoEq());
                                    if (tipoInativo != null) {
                                        tipos.add(tipoInativo);
                                    }
                                }
                            }
                        }
                    }
                }
                Set<Integer> codigosRecomendados = new HashSet<>();
                if(sessaoAtual != null && sessaoAtual.getPlano() != null && sessaoAtual.getPlano().getCodGuind() != null){
                    List<EquipamentoEntity> equipamentosRecomendados = guindDaoTask.buscarEquipamentosDoGuindaste(sessaoAtual.getPlano().getCodGuind());                    
                    for(EquipamentoEntity equipamento : equipamentosRecomendados) {
                        codigosRecomendados.add(equipamento.getCodEquip());
                    }                    
                }
                return new DadosTela(
                    tipos,
                    equipamentos,
                    codigosRecomendados
                );
            }
        };

        task.setOnSucceeded(event -> {
            DadosTela dados = task.getValue();

            if(dados == null){
                return;
            }

            tiposEncontrados = dados.tipos();
            equipamentosEncontrados = dados.equipamentos();
            codGuindRecomendados = dados.codGuindRecomendados();

            preencherMapas();

            dadosCarregados = true;

            if(sessaoAtual != null){
                preencherTela();
            }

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
                    UIUtils.bloquearCamposParaVisualizacao(main);
                    if (btnAdicionarEquip != null) btnAdicionarEquip.setDisable(true);
                    if (btnCriarEquip != null) btnCriarEquip.setDisable(true);
                });
            }
            ativarAposTransicao();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosEquip()) {
                Platform.runLater(this::temCamposVazios);
            }
        });

        task.setOnFailed(event -> {
            info.setText("");

            if(task.getException() != null){
                task.getException().printStackTrace();
            }

            AlertaUtils.getInstancia().alertaGenerico(
                new com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados(
                    "Erro",
                    "Falha ao carregar os equipamentos!",
                    "Erro ao buscar os dados no banco de dados"
                )
            );
            ativarAposTransicao();
        });

        Thread thread = new Thread(task, "carregar-equipamentos-plano");
        thread.setDaemon(true);
        thread.start();
    }

    private record DadosTela(
        List<TipoEquipamentoEntity> tipos,
        List<EquipamentoEntity> equipamentos,
        Set<Integer> codGuindRecomendados
    ){}

    private void preencherMapas(){
        mapaTipoReverse.clear();
        mapaEquipamentoReverse.clear();
        mapaEquipamentos.clear();
        mapaTipos.clear();

        for(TipoEquipamentoEntity tipo : tiposEncontrados) {
            mapaTipoReverse.put(tipo.getDescricao(), tipo.getCodTipoEq());
            mapaTipos.put(tipo.getCodTipoEq(), tipo);
        }

        for(EquipamentoEntity equipamento : equipamentosEncontrados) {
            mapaEquipamentoReverse.put(equipamento.toString(), equipamento.getCodEquip());
            mapaEquipamentos.put(equipamento.getCodEquip(), equipamento);
        }
    }

    @FXML private void sairSemSalvar(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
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

    @FXML private void clicarBotaoInicio(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            ContextoApp.getInstancia().finalizarVisualizacao();
        } else {
            salvarSecao();
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void avancarSecao(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaParametrosOperacionaisPlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaParametrosOperacionaisPlano.fxml");
        });
    }

    @FXML private void adicionarEquipamento(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            return;
        }
        if(!dadosCarregados || contarCardsEquipamento() >= LIMITE_EQUIPAMENTOS_LISTA){
            return;
        }

        VBox card = criarCardEquipamento();
        vboxEquipamentos.getChildren().add(card);
        listaEquipamentos.add(card);
        atualizarLimitesEquipamentos();
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
            UIUtils.bloquearCamposParaVisualizacao(main);
            if (btnAdicionarEquip != null) btnAdicionarEquip.setDisable(true);
            if (btnCriarEquip != null) btnCriarEquip.setDisable(true);
        }
    }

    @FXML private void criarEquipamento(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            return;
        }
        executarDepoisDeRenderizar(()->{
            salvarSecao();
            ContextoApp.getInstancia().setVoltarParaPlano(true);
            Navegador.trocarTela("gerenciamento/equipamento/MenuManipularEquipamento.fxml", "gerenciamento/equipamento/TelaManipularEquipamento.fxml");
        });
    }

    private VBox criarCardEquipamento(){
        // base do card (VBox)
        VBox card = new VBox(5); 
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(10));
        

        // parte do tipo do equipamento
        card.setSpacing(12);
        card.setPadding(new Insets(14, 18, 16, 18));

        // Linha 1: Tipo do Equipamento (38%) + Equipamento (62%) com toggle de recomendações
        HBox linhaSelecao = new HBox(14);
        linhaSelecao.setAlignment(Pos.BOTTOM_LEFT);

        VBox vboxTipo = new VBox(4);
        vboxTipo.setPrefWidth(320);
        HBox.setHgrow(vboxTipo, Priority.ALWAYS);
        Label labelTipo = new Label("Tipo do Equipamento*");
        labelTipo.getStyleClass().add("titulo_filtro");
        SearchableComboBox<String> comboboxTipo = new SearchableComboBox<>();
        comboboxTipo.getStyleClass().add("caixa_texto");
        comboboxTipo.setMaxWidth(Double.MAX_VALUE);
        comboboxTipo.setPrefHeight(42);
        vboxTipo.getChildren().addAll(labelTipo, comboboxTipo);

        VBox vboxEquipamento = new VBox(4);
        vboxEquipamento.setPrefWidth(500);
        HBox.setHgrow(vboxEquipamento, Priority.ALWAYS);
        HBox topoEquip = new HBox(8);
        topoEquip.setAlignment(Pos.CENTER_LEFT);
        Label labelEquipamento = new Label("Equipamento*");
        labelEquipamento.getStyleClass().add("titulo_filtro");
        Region espacoTopo = new Region();
        HBox.setHgrow(espacoTopo, Priority.ALWAYS);
        ToggleSwitch interruptorRecomendacao = new ToggleSwitch("Apenas recomendados");
        interruptorRecomendacao.getStyleClass().add("interruptor");
        topoEquip.getChildren().addAll(labelEquipamento, espacoTopo, interruptorRecomendacao);

        SearchableComboBox<Object> comboboxEquipamento = new SearchableComboBox<>();
        comboboxEquipamento.getStyleClass().add("caixa_texto");
        comboboxEquipamento.setMaxWidth(Double.MAX_VALUE);
        comboboxEquipamento.setPrefHeight(42);
        vboxEquipamento.getChildren().addAll(topoEquip, comboboxEquipamento);

        linhaSelecao.getChildren().addAll(vboxTipo, vboxEquipamento);
        card.getChildren().add(linhaSelecao);

        // Linha 2: Quantidade + Peso Unitário + Checkboxes de composição de massa + Excluir
        HBox hboxQtdComPeso = new HBox(16);
        hboxQtdComPeso.setAlignment(Pos.CENTER_LEFT);

        VBox vboxQtd = new VBox(4);
        vboxQtd.setMinWidth(130);
        vboxQtd.setPrefWidth(155);
        Label labelQtd = new Label("Quantidade*");
        labelQtd.getStyleClass().add("titulo_filtro");
        TextField campoQtd = new TextField();
        campoQtd.getStyleClass().add("caixa_texto");
        campoQtd.setPromptText("Ex.: 1");
        campoQtd.setMaxWidth(Double.MAX_VALUE);
        campoQtd.setPrefHeight(42);
        campoQtd.setAlignment(Pos.CENTER_LEFT);
        campoQtd.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",3));
        vboxQtd.getChildren().addAll(labelQtd, campoQtd);

        VBox vboxPeso = new VBox(4);
        vboxPeso.setMinWidth(165);
        vboxPeso.setPrefWidth(195);
        Label labelPeso = new Label("Peso Unitário (kg)*");
        labelPeso.getStyleClass().add("titulo_filtro");
        TextField campoPeso = new TextField();
        campoPeso.getStyleClass().add("caixa_texto");
        campoPeso.setPromptText("Ex.: 125,00");
        campoPeso.setMaxWidth(Double.MAX_VALUE);
        campoPeso.setPrefHeight(42);
        campoPeso.setAlignment(Pos.CENTER_LEFT);
        campoPeso.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2));
        vboxPeso.getChildren().addAll(labelPeso, campoPeso);

        Button btnExcluir = new Button();
        btnExcluir.getStyleClass().add("botao_excluir");
        btnExcluir.setPrefSize(40, 40);
        btnExcluir.setMinSize(40, 40);
        ImageView iconeExcluir = new ImageView(CacheImagensUtils.LIXEIRA);
        iconeExcluir.setFitWidth(20);
        iconeExcluir.setFitHeight(20);
        btnExcluir.setGraphic(iconeExcluir);

        VBox vboxCheckboxes = new VBox(4);
        vboxCheckboxes.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(vboxCheckboxes, Priority.ALWAYS);
        Label labelTabelas = new Label("Compor tabelas de massa:");
        labelTabelas.getStyleClass().add("secao_formulario_titulo");
        CheckBox cbLevantMassaTotal = new CheckBox("Massa Total (Guindaste + Carga)");
        cbLevantMassaTotal.getStyleClass().add("titulo_filtro");
        CheckBox cbMassaTotalIcada = new CheckBox("Massa Total Içada (Limiar)");
        cbMassaTotalIcada.getStyleClass().add("titulo_filtro");
        CheckBox cbMassaIncidEslinga = new CheckBox("Massa Incidente nas Eslingas");
        cbMassaIncidEslinga.getStyleClass().add("titulo_filtro");
        vboxCheckboxes.getChildren().addAll(labelTabelas, cbLevantMassaTotal, cbMassaTotalIcada, cbMassaIncidEslinga);

        hboxQtdComPeso.getChildren().addAll(vboxQtd, vboxPeso, vboxCheckboxes, btnExcluir);
        card.getChildren().add(hboxQtdComPeso);

        cbLevantMassaTotal.selectedProperty().addListener((obs, valorAntigo, valorNovo) -> atualizarLimitesEquipamentos());
        cbMassaTotalIcada.selectedProperty().addListener((obs, valorAntigo, valorNovo) -> atualizarLimitesEquipamentos());
        cbMassaIncidEslinga.selectedProperty().addListener((obs, valorAntigo, valorNovo) -> atualizarLimitesEquipamentos());

        // botão remove o próprio card da tela
        btnExcluir.setOnAction(event -> {
            vboxEquipamentos.getChildren().remove(card);
            listaEquipamentos.remove(card);
            atualizarOpcoesOutrosCards(null);
            atualizarLimitesEquipamentos();
            if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
                UIUtils.bloquearCamposParaVisualizacao(main);
                if (btnAdicionarEquip != null) btnAdicionarEquip.setDisable(true);
                if (btnCriarEquip != null) btnCriarEquip.setDisable(true);
            }
        });

        // estilização do card
        card.getStyleClass().add("barra_de_navegacao");
        card.setStyle("-fx-border-width: 1.5;");

        // listener pra exibir os equipamentos de acordo com o tipo escolhido
        comboboxTipo.setOnAction(evento -> {  
            UIUtils.resetarCamposVazios(comboboxTipo); 
            if (atualizandoOpcoesEquipamento) {
                return;
            }
            Platform.runLater(() -> {
                String tipoSelecionado = comboboxTipo.getValue();
                if(comboboxTipo.getSelectionModel().getSelectedIndex() != -1 && tipoSelecionado != null && !tipoSelecionado.isBlank()){                             
                    boolean apenasRecomendados = interruptorRecomendacao.isSelected();
                    campoPeso.setText(null);
                    comboboxEquipamento.getSelectionModel().clearSelection();
                    comboboxEquipamento.setValue(null);
                    Integer codTipo = mapaTipoReverse.get(tipoSelecionado);
                    comboboxEquipamento.setItems(preencherCaixaEquipamento(codTipo, apenasRecomendados, card));
                }
                else{
                    comboboxEquipamento.getSelectionModel().clearSelection();
                    comboboxEquipamento.setValue(null);
                    comboboxEquipamento.getItems().clear();
                    campoPeso.setText(null);
                }
                atualizarOpcoesOutrosCards(card);
            });
        });
        // listener pra exibir os equipamentos de acordo com a recomendação
        interruptorRecomendacao.selectedProperty().addListener((obs, valorAntigo, valorNovo) -> {
            if (atualizandoOpcoesEquipamento) {
                return;
            }
            Platform.runLater(() -> {                  
                if(comboboxTipo.getSelectionModel().getSelectedIndex()!=-1){                        
                    comboboxEquipamento.getSelectionModel().clearSelection();                          
                    comboboxEquipamento.setValue(null);
                    campoPeso.clear();

                    String tipoSelecionado = comboboxTipo.getValue();
                    Integer codTipo = tipoSelecionado != null ? mapaTipoReverse.get(tipoSelecionado) : null;
                    apagarCaixaEquipamento(comboboxEquipamento, codTipo);
                    Platform.runLater(() -> {
                        comboboxEquipamento.setItems(preencherCaixaEquipamento(codTipo, valorNovo, card));
                        atualizarOpcoesOutrosCards(card);
                    });
                }   
            });
        });

        comboboxEquipamento.setOnAction(evento -> {
            UIUtils.resetarCamposVazios(comboboxEquipamento); 
            if (atualizandoOpcoesEquipamento) {
                return;
            }
            if(comboboxEquipamento.getSelectionModel().getSelectedIndex() != -1 && comboboxTipo.getSelectionModel().getSelectedIndex() != -1 && comboboxEquipamento.getValue()!=null){
                String equipamentoSelecionado = comboboxEquipamento.getValue().toString();
                if (equipamentoSelecionado != null && !equipamentoSelecionado.trim().isEmpty()) {
                    Integer codEquipamento = mapaEquipamentoReverse.get(equipamentoSelecionado);

                    if (codEquipamento != null && obterEquipamentosJaSelecionados(card).contains(codEquipamento)) {
                        Platform.runLater(() -> {
                            atualizandoOpcoesEquipamento = true;
                            try {
                                comboboxEquipamento.getSelectionModel().clearSelection();
                                comboboxEquipamento.setValue(null);
                                campoPeso.setText(null);
                            } finally {
                                atualizandoOpcoesEquipamento = false;
                            }
                            AlertaUtils.getInstancia().alertaGenerico(
                                new com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados(
                                    "Aviso",
                                    "Equipamento já selecionado!",
                                    "Este equipamento já foi adicionado ao plano."
                                )
                            );
                        });
                        return;
                    }
                    
                    // busca diretamente no mapa, sem consultar o banco
                    if (codEquipamento != null) {
                        EquipamentoEntity equipamento = mapaEquipamentos.get(codEquipamento);

                        if (equipamento != null) {
                            campoPeso.setText(ConversorNumericoUtils.formatarDoubleParaBr(equipamento.getPeso()));
                        }
                    } else {
                        campoPeso.setText(null);
                    }
                    atualizarOpcoesOutrosCards(card);
                }
            } else {
                campoPeso.setText(null);
                atualizarOpcoesOutrosCards(card);
            }
        });
        // listener pra preencher o peso de acordo com o equipamento escolhido
       
        comboboxTipo.getItems().setAll(preencherCaixaTipo());
        comboboxEquipamento.setItems(preencherCaixaEquipamento(null, false, card));

        // a referência dos valores são armazenados dentro do próprio card
        card.getProperties().put("refTipo", comboboxTipo); 
        card.getProperties().put("refEquip", comboboxEquipamento);
        card.getProperties().put("refRecomendacao", interruptorRecomendacao);
        card.getProperties().put("refQtd", campoQtd);
        card.getProperties().put("refPeso", campoPeso);
        card.getProperties().put("refLevantMassaTotal", cbLevantMassaTotal);
        card.getProperties().put("refMassaTotalIcada", cbMassaTotalIcada);
        card.getProperties().put("refMassaIncidEslinga", cbMassaIncidEslinga);

        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
            comboboxTipo.setDisable(true);
            comboboxEquipamento.setDisable(true);
            interruptorRecomendacao.setDisable(true);
            campoQtd.setEditable(false);
            campoQtd.setFocusTraversable(false);
            campoPeso.setEditable(false);
            campoPeso.setFocusTraversable(false);
            btnExcluir.setDisable(true);
            btnExcluir.setVisible(false);
            btnExcluir.setManaged(false);
            cbLevantMassaTotal.setDisable(true);
            cbMassaTotalIcada.setDisable(true);
            cbMassaIncidEslinga.setDisable(true);
            card.getStyleClass().add("modo_visualizacao");
        }

        return card;
    }

    @SuppressWarnings("unchecked")
    private Set<Integer> obterEquipamentosJaSelecionados(VBox cardIgnorado) {
        Set<Integer> selecionados = new HashSet<>();
        for (javafx.scene.Node node : vboxEquipamentos.getChildren()) {
            if (node != cardIgnorado && node.getProperties().containsKey("refEquip")) {
                SearchableComboBox<Object> comboEquip = (SearchableComboBox<Object>) node.getProperties().get("refEquip");
                if (comboEquip != null && comboEquip.getValue() != null) {
                    Integer codEquip;
                    if (comboEquip.getValue() instanceof EquipamentoEntity equipEntity) {
                        codEquip = equipEntity.getCodEquip();
                    } else {
                        codEquip = mapaEquipamentoReverse.get(comboEquip.getValue().toString());
                    }
                    if (codEquip != null) {
                        selecionados.add(codEquip);
                    }
                }
            }
        }
        return selecionados;
    }

    @SuppressWarnings("unchecked")
    private void atualizarOpcoesOutrosCards(VBox cardOrigem) {
        boolean estadoAnterior = atualizandoOpcoesEquipamento;
        atualizandoOpcoesEquipamento = true;
        try {
            for (javafx.scene.Node node : vboxEquipamentos.getChildren()) {
                if (node != cardOrigem && node.getProperties().containsKey("refEquip")) {
                    VBox outroCard = (VBox) node;
                    SearchableComboBox<String> comboTipo = (SearchableComboBox<String>) outroCard.getProperties().get("refTipo");
                    SearchableComboBox<Object> comboEquip = (SearchableComboBox<Object>) outroCard.getProperties().get("refEquip");
                    ToggleSwitch interruptor = (ToggleSwitch) outroCard.getProperties().get("refRecomendacao");

                    if (comboTipo != null && comboEquip != null && comboTipo.getValue() != null) {
                        Integer codTipo = mapaTipoReverse.get(comboTipo.getValue());
                        boolean apenasRecomendados = interruptor != null && interruptor.isSelected();
                        Object valorSelecionado = comboEquip.getValue();

                        ObservableList<Object> novaLista = preencherCaixaEquipamento(codTipo, apenasRecomendados, outroCard);
                        try {
                            comboEquip.setItems(novaLista);
                            if (valorSelecionado != null && novaLista.contains(valorSelecionado)) {
                                comboEquip.setValue(valorSelecionado);
                            }
                        } catch (IndexOutOfBoundsException ignored) {}
                    }
                }
            }
        } finally {
            atualizandoOpcoesEquipamento = estadoAnterior;
        }
    }

    @SuppressWarnings("rawtypes")
    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        for(javafx.scene.Node card : vboxEquipamentos.getChildren()){
            if(card.getProperties().containsKey("refEquip")){
                TextField campoQtdEq = (TextField)card.getProperties().get("refQtd");
                TextField campoPesoEq = (TextField)card.getProperties().get("refPeso");
                SearchableComboBox comboEquip = (SearchableComboBox)card.getProperties().get("refEquip");
                SearchableComboBox comboTipo = (SearchableComboBox)card.getProperties().get("refTipo");

                campoVazio |= UIUtils.checarCamposVazios(campoQtdEq);
                campoVazio |= UIUtils.checarCamposVazios(campoPesoEq);
                campoVazio |= UIUtils.checarCamposVaziosNoAction(comboEquip);
                campoVazio |= UIUtils.checarCamposVaziosNoAction(comboTipo);

                Integer qtdEq = ConversorNumericoUtils.formatarParaInt(campoQtdEq.getText());
                Double pesoEq = ConversorNumericoUtils.formatarParaDouble(campoPesoEq.getText());
                if (qtdEq != null && qtdEq < 1) {
                    campoVazio |= UIUtils.marcarCampoInvalido(campoQtdEq);
                }
                if (pesoEq != null && pesoEq < 0) {
                    campoVazio |= UIUtils.marcarCampoInvalido(campoPesoEq);
                }
                if ("fk_planoeq_equip".equals(restricao)) {
                    campoVazio |= UIUtils.marcarCampoInvalido(comboEquip);
                }
            }
        }
        campoVazio |= UIUtils.checarCamposVazios(campoDescCarga);
        campoVazio |= UIUtils.checarCamposVazios(campoPesoCarga);
        campoVazio |= UIUtils.checarCamposVazios(campoQtdCarga);

        Double pesoCarga = ConversorNumericoUtils.formatarParaDouble(campoPesoCarga.getText());
        Integer qtdCarga = ConversorNumericoUtils.formatarParaInt(campoQtdCarga.getText());
        if ("chk_plano_peso_carga".equals(restricao) || (pesoCarga != null && pesoCarga <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoPesoCarga);
        }
        if ("chk_plano_qtd_carga".equals(restricao) || (qtdCarga != null && qtdCarga < 1)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoQtdCarga);
        }
        // dados do cabo são opcionais, mas quando informados precisam respeitar as restrições do banco
        Double compCabo = ConversorNumericoUtils.formatarParaDouble(campoCompCabo.getText());
        Double pesoCabo = ConversorNumericoUtils.formatarParaDouble(campoPesoCabo.getText());
        Integer pernasCabo = ConversorNumericoUtils.formatarParaInt(campoPernasCabo.getText());
        Double diamCabo = ConversorNumericoUtils.formatarParaDouble(campoDiametroCabo.getText());
        if ("chk_plano_comp_cabo".equals(restricao) || (compCabo != null && compCabo <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoCompCabo);
        }
        if ("chk_plano_peso_por_comp_cabo".equals(restricao) || (pesoCabo != null && pesoCabo < 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoPesoCabo);
        }
        if ("chk_plano_pernas_cabo".equals(restricao) || (pernasCabo != null && pernasCabo < 1)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoPernasCabo);
        }
        if ("chk_plano_diam_cabo".equals(restricao) || (diamCabo != null && diamCabo <= 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoDiametroCabo);
        }
        return campoVazio;
    }

    @Override
    public void salvarSecao(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()) return;
        PlanoRiggingEntity plano = sessaoAtual.getPlano(); 

        // salvar dados da carga
        plano.setDescCarga(campoDescCarga.getText());
        plano.setQtdCarga(ConversorNumericoUtils.formatarParaInt(campoQtdCarga.getText()));
        plano.setPesoCarga(ConversorNumericoUtils.formatarParaDouble(campoPesoCarga.getText()));

        // salvar dados do cabo (opcionais: campo vazio vira null)
        String descCabo = campoDescCabo.getText();
        plano.setDescCabo(descCabo == null || descCabo.isBlank() ? null : descCabo);
        plano.setCompCabo(ConversorNumericoUtils.formatarParaDouble(campoCompCabo.getText()));
        plano.setPesoPorCompCabo(ConversorNumericoUtils.formatarParaDouble(campoPesoCabo.getText()));
        plano.setPernasCabo(ConversorNumericoUtils.formatarParaInt(campoPernasCabo.getText()));
        plano.setDiamCabo(ConversorNumericoUtils.formatarParaDouble(campoDiametroCabo.getText()));

        
        // cria uma nova lista em branco para substituir a antiga
        List<PlanoEquipamentoEntity> novosEquipamentos = new ArrayList<>();

        // percorre todos os filhos da tela 
        for(javafx.scene.Node node : vboxEquipamentos.getChildren()){
            
            // pra impedir o card de carga entrar aqui
            if(node.getProperties().containsKey("refEquip")){
                VBox card = (VBox) node;
                PlanoEquipamentoEntity planoEquipamento = new PlanoEquipamentoEntity();
                @SuppressWarnings("unchecked")
                SearchableComboBox<Object> comboEquip = (SearchableComboBox<Object>)card.getProperties().get("refEquip");
                String nomeEquipamento = null;
                if(comboEquip.getValue() != null){
                    nomeEquipamento = comboEquip.getValue().toString();
                }
                Integer codEquip = mapaEquipamentoReverse.get(nomeEquipamento);                    

                Integer qtd = ConversorNumericoUtils.formatarParaInt(
                    ((TextField)card.getProperties().get("refQtd")).getText()
                );

                Double peso = null;

                if(((TextField)card.getProperties().get("refPeso")).getText()!=null){
                    peso = ConversorNumericoUtils.formatarParaDouble(
                        ((TextField)card.getProperties().get("refPeso")).getText()
                    );
                }

                boolean compoeLevantTotal = ((CheckBox)card.getProperties().get("refLevantMassaTotal")).isSelected();
                boolean compoeIcamento = ((CheckBox)card.getProperties().get("refMassaTotalIcada")).isSelected();
                boolean compoeMassaEslinga = ((CheckBox)card.getProperties().get("refMassaIncidEslinga")).isSelected();


                planoEquipamento.setCodEquip(codEquip);
                planoEquipamento.setCodPlano(sessaoAtual.getPlano().getCodPlano());
                planoEquipamento.setQtd(qtd);
                planoEquipamento.setPesoAtribuido(peso);
                planoEquipamento.setCompoeLevantTotal(compoeLevantTotal);
                planoEquipamento.setCompoeIcamento(compoeIcamento);
                planoEquipamento.setCompoeMassaEslinga(compoeMassaEslinga);                
                novosEquipamentos.add(planoEquipamento);                
            }
        }

        sessaoAtual.setEquipamentosPlano(novosEquipamentos);
    }

    private ObservableList<String> preencherCaixaTipoLista(){
        ObservableList<String> lista = FXCollections.observableArrayList();
        
        for (TipoEquipamentoEntity tipo : tiposEncontrados) {
            lista.add(tipo.getDescricao());
        }
        
        return lista;
    }

    private ObservableList<String> preencherCaixaTipo(){
        return preencherCaixaTipoLista();
    }

    @FXML private void apagarCaixaEquipamento(SearchableComboBox<Object> comboboxEquipamento, Integer cod){
        Platform.runLater(()->{
            try{
                if(!comboboxEquipamento.getItems().isEmpty()){
                    ObservableList<Object> list = FXCollections.observableArrayList();
                    comboboxEquipamento.setItems(list);
                }        
            }
            catch(java.lang.IndexOutOfBoundsException e){}
        });
    }

    @FXML private ObservableList<Object> preencherCaixaEquipamento(Integer codTipoEquip, boolean apenasRecomendados){
        return preencherCaixaEquipamento(codTipoEquip, apenasRecomendados, null);
    }

    private ObservableList<Object> preencherCaixaEquipamento(Integer codTipoEquip, boolean apenasRecomendados, VBox cardAtual){
        ObservableList<Object> lista = FXCollections.observableArrayList();
        if ((apenasRecomendados && codGuindRecomendados.isEmpty()) || codTipoEquip == null) {
            return lista;
        }
        Set<Integer> jaSelecionados = obterEquipamentosJaSelecionados(cardAtual);
        Integer idSelecionadoNesteCard = null;
        if (cardAtual != null && cardAtual.getProperties().containsKey("refEquip")) {
            @SuppressWarnings("unchecked")
            SearchableComboBox<Object> combo = (SearchableComboBox<Object>) cardAtual.getProperties().get("refEquip");
            if (combo != null && combo.getValue() instanceof EquipamentoEntity eqAtual) {
                idSelecionadoNesteCard = eqAtual.getCodEquip();
            }
        }
        for (EquipamentoEntity equipamento : equipamentosEncontrados) {
            // verifica se o equipamento passa no filtro de tipo
            boolean tipoOk = equipamento.getCodTipoEq().equals(codTipoEquip);
            // se inativo, só exibe se já for o selecionado neste card
            boolean ativoOk = equipamento.isAtivo() || (idSelecionadoNesteCard != null && idSelecionadoNesteCard.equals(equipamento.getCodEquip()));
            // verifica se o equipamento passa no filtro de recomendação
            boolean recomendacaoOk = (!apenasRecomendados) || codGuindRecomendados.contains(equipamento.getCodEquip());
            // verifica se o equipamento já não foi selecionado em outro card
            boolean disponivel = !jaSelecionados.contains(equipamento.getCodEquip());

            // Se atende as regras, entra na lista visual!
            if (tipoOk && ativoOk && recomendacaoOk && disponivel) {
                lista.add(equipamento);
            }
        }
        return lista;        
    }

    private void preencherTela(){
        PlanoRiggingEntity plano = sessaoAtual.getPlano();

        if (plano != null) {
            if(plano.getDescCarga() != null){
                campoDescCarga.setText(plano.getDescCarga());
            }

            campoQtdCarga.setText(
                ConversorNumericoUtils.formatarIntParaBr(
                    plano.getQtdCarga()
                )
            );

            if(plano.getPesoCarga() != null){
                campoPesoCarga.setText(
                    ConversorNumericoUtils.formatarDoubleParaBr(
                        plano.getPesoCarga()
                    )
                );
            }

            if(plano.getDescCabo() != null){
                campoDescCabo.setText(plano.getDescCabo());
            }
            campoCompCabo.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getCompCabo()));
            campoPesoCabo.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getPesoPorCompCabo()));
            campoPernasCabo.setText(ConversorNumericoUtils.formatarIntParaBr(plano.getPernasCabo()));
            campoDiametroCabo.setText(ConversorNumericoUtils.formatarDoubleParaBr(plano.getDiamCabo()));
        }

        vboxEquipamentos.getChildren().removeIf(
            node -> node.getProperties().containsKey("refEquip")
        );

        listaEquipamentos.clear();

        if (sessaoAtual.getEquipamentosPlano() != null) {
            atualizandoOpcoesEquipamento = true;
            try {
                for (PlanoEquipamentoEntity eqPlano : sessaoAtual.getEquipamentosPlano()) {
                    VBox card = criarCardEquipamento();

                    // puxa as referências dos componentes visuais lá de dentro
                    @SuppressWarnings("unchecked")
                    SearchableComboBox<String> comboTipo =
                        (SearchableComboBox<String>) card.getProperties().get("refTipo");

                    @SuppressWarnings("unchecked")
                    SearchableComboBox<Object> comboEquip =
                        (SearchableComboBox<Object>) card.getProperties().get("refEquip");

                    TextField campoQtd =
                        (TextField) card.getProperties().get("refQtd");

                    TextField campoPeso =
                        (TextField) card.getProperties().get("refPeso");

                    CheckBox cbLevantMassaTotal =
                        (CheckBox) card.getProperties().get("refLevantMassaTotal");

                    CheckBox cbMassaTotalIcada =
                        (CheckBox) card.getProperties().get("refMassaTotalIcada");

                    CheckBox cbMassaIncidEslinga =
                        (CheckBox) card.getProperties().get("refMassaIncidEslinga");

                    // encontra diretamente no mapa, sem stream/filter
                    EquipamentoEntity equipamento =
                        mapaEquipamentos.get(eqPlano.getCodEquip());

                    if (equipamento != null) {
                        TipoEquipamentoEntity tipoEq =
                            mapaTipos.get(equipamento.getCodTipoEq());

                        if (tipoEq != null) {
                            comboTipo.setValue(tipoEq.getDescricao()); 
                        }                    
                        comboEquip.setValue(equipamento);
                    }

                    // preenche os textos e checkboxes
                    campoQtd.setText(
                        ConversorNumericoUtils.formatarIntParaBr(
                            eqPlano.getQtd()
                        )
                    );

                    campoPeso.setText(
                        ConversorNumericoUtils.formatarDoubleParaBr(
                            eqPlano.getPesoAtribuido()
                        )
                    );

                    cbLevantMassaTotal.setSelected(
                        eqPlano.getCompoeLevantTotal()
                    );

                    cbMassaTotalIcada.setSelected(
                        eqPlano.getCompoeIcamento()
                    );

                    cbMassaIncidEslinga.setSelected(
                        eqPlano.getCompoeMassaEslinga()
                    );

                    // adiciona o card totalmente preenchido na tela e na lista de controle
                    vboxEquipamentos.getChildren().add(card);
                    listaEquipamentos.add(card);
                }
                atualizarOpcoesOutrosCards(null);
            } finally {
                atualizandoOpcoesEquipamento = false;
            }
        }
        atualizarLimitesEquipamentos();
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
            UIUtils.bloquearCamposParaVisualizacao(main);
            if (btnAdicionarEquip != null) btnAdicionarEquip.setDisable(true);
            if (btnCriarEquip != null) btnCriarEquip.setDisable(true);
        }
    }

    private int contarCardsEquipamento() {
        int total = 0;
        for (javafx.scene.Node node : vboxEquipamentos.getChildren()) {
            if (node.getProperties().containsKey("refEquip")) {
                total++;
            }
        }
        return total;
    }

    private boolean dadosDoCaboEstaoPreenchidos() {
        return campoDescCabo != null && campoDescCabo.getText() != null && !campoDescCabo.getText().isBlank()
            && campoPernasCabo != null && ConversorNumericoUtils.formatarParaInt(campoPernasCabo.getText()) != null
            && campoDiametroCabo != null && ConversorNumericoUtils.formatarParaDouble(campoDiametroCabo.getText()) != null
            && campoCompCabo != null && ConversorNumericoUtils.formatarParaDouble(campoCompCabo.getText()) != null
            && campoPesoCabo != null && ConversorNumericoUtils.formatarParaDouble(campoPesoCabo.getText()) != null;
    }

    private void atualizarLimitesEquipamentos() {
        if (atualizandoLimitesEquipamento || vboxEquipamentos == null) {
            return;
        }
        atualizandoLimitesEquipamento = true;
        try {
            List<VBox> cards = new ArrayList<>();
            for (javafx.scene.Node node : vboxEquipamentos.getChildren()) {
                if (node.getProperties().containsKey("refEquip") && node instanceof VBox card) {
                    cards.add(card);
                }
            }

            if (sessaoAtual.getEmVisualizacao()) {
                if (btnAdicionarEquip != null) btnAdicionarEquip.setDisable(true);
                if (btnCriarEquip != null) btnCriarEquip.setDisable(true);
                return;
            }
            if (btnAdicionarEquip != null) {
                btnAdicionarEquip.setDisable(cards.size() >= LIMITE_EQUIPAMENTOS_LISTA);
            }

            int limiteMassaIcada = dadosDoCaboEstaoPreenchidos() ? LIMITE_MASSA_ICADA_COM_CABO : LIMITE_MASSA_ICADA_SEM_CABO;

            int selecionadosMassaTotal = 0;
            int selecionadosMassaIcada = 0;
            int selecionadosMassaEslinga = 0;

            for (VBox card : cards) {
                CheckBox cbTotal = (CheckBox) card.getProperties().get("refLevantMassaTotal");
                CheckBox cbIcada = (CheckBox) card.getProperties().get("refMassaTotalIcada");
                CheckBox cbEslinga = (CheckBox) card.getProperties().get("refMassaIncidEslinga");

                if (cbTotal != null && cbTotal.isSelected()) {
                    if (selecionadosMassaTotal < LIMITE_MASSA_TOTAL) {
                        selecionadosMassaTotal++;
                    } else {
                        cbTotal.setSelected(false);
                    }
                }
                if (cbIcada != null && cbIcada.isSelected()) {
                    if (selecionadosMassaIcada < limiteMassaIcada) {
                        selecionadosMassaIcada++;
                    } else {
                        cbIcada.setSelected(false);
                    }
                }
                if (cbEslinga != null && cbEslinga.isSelected()) {
                    if (selecionadosMassaEslinga < LIMITE_MASSA_ESLINGA) {
                        selecionadosMassaEslinga++;
                    } else {
                        cbEslinga.setSelected(false);
                    }
                }
            }

            for (VBox card : cards) {
                CheckBox cbTotal = (CheckBox) card.getProperties().get("refLevantMassaTotal");
                CheckBox cbIcada = (CheckBox) card.getProperties().get("refMassaTotalIcada");
                CheckBox cbEslinga = (CheckBox) card.getProperties().get("refMassaIncidEslinga");

                if (cbTotal != null) {
                    cbTotal.setDisable(!cbTotal.isSelected() && selecionadosMassaTotal >= LIMITE_MASSA_TOTAL);
                }
                if (cbIcada != null) {
                    cbIcada.setDisable(!cbIcada.isSelected() && selecionadosMassaIcada >= limiteMassaIcada);
                }
                if (cbEslinga != null) {
                    cbEslinga.setDisable(!cbEslinga.isSelected() && selecionadosMassaEslinga >= LIMITE_MASSA_ESLINGA);
                }
            }
        } finally {
            atualizandoLimitesEquipamento = false;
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
