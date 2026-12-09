package com.cranesystem.crane.controller.planos;

import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.controlsfx.control.SearchableComboBox;
import org.controlsfx.control.ToggleSwitch;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.CidadeDAO;
import com.cranesystem.crane.dao.EngenheiroDAO;
import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dao.PlanoRiggingDAO;
import com.cranesystem.crane.dao.RiggerDAO;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.dto.ResponsavelCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.CidadeEntity;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.concurrent.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class TelaIdentificacaoPlanoController implements ITelaPlano {
    private SessaoPlanoDTO sessaoAtual;
    @FXML private TextField campoLocal;
    @FXML private TextField campoRevisaoInt;
    @FXML private TextField campoRevisaoExt;
    @FXML private TextField campoMotivoRevisao;
    @FXML private TextField campoSiglaPlano;
    @FXML private TextField campoSiglaForm;
    @FXML private TextField campoDescMargObj;
    @FXML private TextField campoDescObj;
    @FXML private ToggleSwitch interruptorTerceiro;
    @FXML private TextField campoNomeTerceiro;
    @FXML private TextField campoRegistroTerceiro;
    @FXML private TextField campoFoneTerceiro;
    @FXML private TextField campoEmailTerceiro;
    @FXML private Label textoRegistroRig;
    @FXML private Label textoRegistroEng;
    @FXML private Label textoRegistroCNPJ;
    @FXML private SearchableComboBox<RigRecord> comboboxRigger;
    @FXML private SearchableComboBox<EngRecord> comboboxEngenheiro;
    @FXML private SearchableComboBox<ExecRecord> comboboxExecutora;
    @FXML private SearchableComboBox<SolicRecord> comboboxSolicitante;
    @FXML private VBox painelNormalRigger;
    @FXML private VBox painelTerceiroRigger;
    @FXML private Label info;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    public record RigRecord(Integer codRig, String nome, String registro, boolean ativo) {
        public RigRecord(Integer codRig, String nome, String registro) {
            this(codRig, nome, registro, true);
        }
        @Override
        public String toString() {
            String sufixo = ativo ? "" : " (Inativo)";
            if (registro != null && !registro.isBlank()) {
                return (nome != null ? nome : "") + sufixo + "  |  REG: " + registro;
            }
            return (nome != null ? nome : "") + sufixo;
        }
    }
    public record EngRecord(Integer codEng, String nome, String registro, boolean ativo) {
        public EngRecord(Integer codEng, String nome, String registro) {
            this(codEng, nome, registro, true);
        }
        @Override
        public String toString() {
            String sufixo = ativo ? "" : " (Inativo)";
            if (registro != null && !registro.isBlank()) {
                return (nome != null ? nome : "") + sufixo + "  |  REG: " + registro;
            }
            return (nome != null ? nome : "") + sufixo;
        }
    }
    public record SolicRecord(Integer codSolic, String nome, boolean ativo) {
        public SolicRecord(Integer codSolic, String nome) {
            this(codSolic, nome, true);
        }
        @Override
        public String toString() {
            return (nome != null ? nome : "") + (ativo ? "" : " (Inativo)");
        }
    }
    public record ExecRecord(Integer codExec, String nome, String cnpj, boolean ativo) {
        public ExecRecord(Integer codExec, String nome, String cnpj) {
            this(codExec, nome, cnpj, true);
        }
        @Override
        public String toString() {
            return (nome != null ? nome : "") + (ativo ? "" : " (Inativo)");
        }
    }

    private final Map<Integer, RiggerEntity> riggersPorId = new HashMap<>();
    private final Map<Integer, EngenheiroEntity> engenheirosPorId = new HashMap<>();
    private final Map<Integer, ExecutorEntity> executorasPorId = new HashMap<>();
    private final Map<Integer, SolicitanteEntity> solicitantesPorId = new HashMap<>();

    private ChangeListener<EngRecord> engChangeListener;
    private WeakChangeListener<EngRecord> engWeakChangeListener;
    private ChangeListener<RigRecord> rigChangeListener;
    private WeakChangeListener<RigRecord> rigWeakChangeListener;
    private ChangeListener<ExecRecord> empChangeListener;
    private WeakChangeListener<ExecRecord> empWeakChangeListener;
    private ChangeListener<Boolean> interruptorListener;
    private WeakChangeListener<Boolean> interruptorWeakListener;

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private void initialize() {
        campoSiglaPlano.setTextFormatter(FormatadorTextoUtils.criarFormatadorRegistro(false));
        campoSiglaForm.setTextFormatter(FormatadorTextoUtils.criarFormatadorRegistro(true));

        campoLocal.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",145));
        campoRevisaoInt.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",3));
        campoRevisaoExt.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[0-9]*$",3));
        if (campoMotivoRevisao != null) {
            campoMotivoRevisao.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/:;%+]*$", 195));
        }
        campoDescMargObj.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",50));
        campoDescObj.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",75));

        campoNomeTerceiro.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ\\s.\\-']*$",95));
        campoRegistroTerceiro.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9./\\- ]*",18,true));
        campoEmailTerceiro.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9+_.-]*(@[A-Za-z0-9.-]*)?",145));

        setFoneListener();
        
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        configurarConverters();
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.IDENTIFICACAO);
        ContextoApp.getInstancia().setTelaPlanoAtiva(this);
        trocarTipoRigger(false);
        configurarListeners();
        sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        if (sessaoAtual == null) {
            sessaoAtual = new SessaoPlanoDTO();
        }
        sessaoAtual.setCaminhoTelaAtual("planos/TelaIdentificacaoPlano.fxml");
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);
        campoSiglaPlano.textProperty().addListener((obs, oldVal, newVal) -> {
            if (labelSiglaCabecalho != null && hboxInformacoes != null && hboxInformacoes.isVisible()) {
                labelSiglaCabecalho.setText((newVal != null && !newVal.isBlank()) ? newVal : "-");
            }
        });
        campoDescMargObj.textProperty().addListener((obs, oldVal, newVal) -> {
            if (labelMarginalCabecalho != null && hboxInformacoes != null && hboxInformacoes.isVisible()) {
                labelMarginalCabecalho.setText((newVal != null && !newVal.isBlank()) ? newVal : "-");
            }
        });
        carregarDadosInicialAsync();
    }

    private ChangeListener<Boolean> listenerC; 
    private WeakChangeListener<Boolean> weakListenerC;
    public void setFoneListener() {
        listenerC = (obs, oldValue, newValue) -> {
            atualizarCampoFone();
        };
        weakListenerC = new WeakChangeListener<>(listenerC);
        campoFoneTerceiro.focusedProperty().addListener(weakListenerC);
    }

    @FXML private void atualizarCampoFone(){
        if(!campoFoneTerceiro.isFocused()){
            campoFoneTerceiro.setTextFormatter(FormatadorTextoUtils.criarFormatador("[\\d +\\-()]*"));
            campoFoneTerceiro.setText(FormatadorTextoUtils.formatarParaNumeroTelefone(campoFoneTerceiro.getText()));
        }
        else{
            campoFoneTerceiro.setText(FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFoneTerceiro.getText()));              
            campoFoneTerceiro.setTextFormatter(FormatadorTextoUtils.criarFormatador("\\d*",11));
        }
    }

    private void configurarConverters() {
        comboboxRigger.setConverter(new StringConverter<RigRecord>() {
            @Override
            public String toString(RigRecord rigger) {
                return rigger == null ? "" : rigger.toString();
            }
            @Override
            public RigRecord fromString(String string) {
                return null;
            }
        });
        comboboxEngenheiro.setConverter(new StringConverter<EngRecord>() {
            @Override
            public String toString(EngRecord engenheiro) {
                return engenheiro == null ? "" : engenheiro.toString();
            }
            @Override
            public EngRecord fromString(String string) {
                return null;
            }
        });
        comboboxExecutora.setConverter(new StringConverter<ExecRecord>() {
            @Override
            public String toString(ExecRecord executor) {
                return executor == null ? "" : executor.toString();
            }
            @Override
            public ExecRecord fromString(String string) {
                return null;
            }
        });
        comboboxSolicitante.setConverter(new StringConverter<SolicRecord>() {
            @Override
            public String toString(SolicRecord solicitante) {
                return solicitante == null ? "" : solicitante.toString();
            }
            @Override
            public SolicRecord fromString(String string) {
                return null;
            }
        });
    }

    private void configurarListeners() {
        setInterruptorListener();
        comboboxTriggers();
    }

    @FXML private void comboboxTriggers() {
        engChangeListener = (obs, oldValue, newValue) -> {
            atualizarEngenheiro();
        };
        engWeakChangeListener = new WeakChangeListener<>(engChangeListener);
        comboboxEngenheiro.valueProperty().addListener(engWeakChangeListener);
        rigChangeListener = (obs, oldValue, newValue) -> {
            atualizarRigger();
        };
        rigWeakChangeListener = new WeakChangeListener<>(rigChangeListener);
        comboboxRigger.valueProperty().addListener(rigWeakChangeListener);
        empChangeListener = (obs, oldValue, newValue) -> {
            atualizarEmpresa();
        };
        empWeakChangeListener = new WeakChangeListener<>(empChangeListener);
        comboboxExecutora.valueProperty().addListener(empWeakChangeListener);
    }

    private void setInterruptorListener() {
        interruptorListener = (obs, oldValue, newValue) -> {
            trocarTipoRigger(newValue);
        };
        interruptorWeakListener = new WeakChangeListener<>(interruptorListener);
        interruptorTerceiro.selectedProperty().addListener(interruptorWeakListener);
    }

    @FXML private void editarRigger(){
        executarDepoisDeRenderizar(()->{
            if(comboboxRigger.getValue()==null){
                criarRigger();
                return;
            }
            salvarSecao();
            Integer codigo = comboboxRigger.getValue().codRig();
            if(codigo!=null){
                RiggerDAO dao = new RiggerDAO();
                RiggerEntity entity = dao.buscarPorId(codigo);
                ResponsavelCardDTO dto = new ResponsavelCardDTO(codigo,entity.getNome(),entity.getRegistro(), ContextoApp.TipoDoResponsavel.RIGGER);
                ContextoApp.getInstancia().setTipoResponsavelManipulado(ContextoApp.TipoDoResponsavel.RIGGER);
                ContextoApp.getInstancia().setResponsavelManipulado(dto); 
                ContextoApp.getInstancia().setVoltarParaPlano(true);
                Navegador.trocarTela("gerenciamento/responsavel/MenuManipularResponsavel.fxml", "gerenciamento/responsavel/TelaManipularResponsavel.fxml");
            }
        });
    }
    @FXML private void editarEngenheiro(){
        executarDepoisDeRenderizar(()->{
            if(comboboxEngenheiro.getValue()==null){
                criarEngenheiro();
                return;
            }
            salvarSecao();
            Integer codigo = comboboxEngenheiro.getValue().codEng();
            if(codigo!=null){
                EngenheiroDAO dao = new EngenheiroDAO();
                EngenheiroEntity entity = dao.buscarPorId(codigo);
                ResponsavelCardDTO dto = new ResponsavelCardDTO(codigo,entity.getNome(),entity.getRegistro(), ContextoApp.TipoDoResponsavel.ENGENHEIRO);
                ContextoApp.getInstancia().setTipoResponsavelManipulado(ContextoApp.TipoDoResponsavel.ENGENHEIRO);
                ContextoApp.getInstancia().setResponsavelManipulado(dto); 
                ContextoApp.getInstancia().setVoltarParaPlano(true);
                Navegador.trocarTela("gerenciamento/responsavel/MenuManipularResponsavel.fxml", "gerenciamento/responsavel/TelaManipularResponsavel.fxml");
            }
        });
    }

    @FXML private void editarExecutora(){
        executarDepoisDeRenderizar(()->{
            if(comboboxExecutora.getValue()==null){
                criarEmpresaExecutora();
                return;
            }
            salvarSecao();
            Integer codigo = comboboxExecutora.getValue().codExec();
            if(codigo!=null){
                ExecutorDAO dao = new ExecutorDAO();
                ExecutorEntity entity = dao.buscarPorId(codigo);
                if (entity == null) {
                    return;
                }
                CidadeDAO cidao = new CidadeDAO();
                CidadeEntity cidade = entity.getCodCidade() != null ? cidao.buscarPorId(entity.getCodCidade()) : null;
                String nomeCidade = cidade != null ? cidade.getNome() : "";
                String siglaCidade = cidade != null ? cidade.getSigla() : "";
                EmpresaCardDTO dto = new EmpresaCardDTO(codigo,entity.getRazaoSocial(),entity.getEndereco(),entity.getCnpj(),entity.getFone(),entity.getNomeImag(),nomeCidade,siglaCidade);
                ContextoApp.getInstancia().setEmpresaManipulada(dto);
                ContextoApp.getInstancia().setVoltarParaPlano(true);
                Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaExecutora.fxml");
            }
        });
    }
    @FXML private void editarSolicitante(){
        executarDepoisDeRenderizar(()->{
            if(comboboxSolicitante.getValue()==null){
                criarEmpresaSolicitante();
                return;
            }
            salvarSecao();
            Integer codigo = comboboxSolicitante.getValue().codSolic();
            if(codigo!=null){
                SolicitanteDAO dao = new SolicitanteDAO();
                SolicitanteEntity entity = dao.buscarPorId(codigo);
                EmpresaCardDTO dto = new EmpresaCardDTO(codigo,entity.getNome());
                ContextoApp.getInstancia().setEmpresaManipulada(dto);
                ContextoApp.getInstancia().setVoltarParaPlano(true);
                Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaSolicitante.fxml");
            }
        });
        
    }

    private void carregarDadosInicialAsync() {
        desativarParaTransicao();
        info.setText("Carregando...");
        Task<DadosCarregados> task = new Task<>() {
            @Override
            protected DadosCarregados call() {
                RiggerDAO riggerDAO = new RiggerDAO();
                EngenheiroDAO engenheiroDAO = new EngenheiroDAO();
                ExecutorDAO executorDAO = new ExecutorDAO();
                SolicitanteDAO solicitanteDAO = new SolicitanteDAO();
                List<RiggerEntity> riggers = riggerDAO.listarTodos();
                if (isCancelled()) {
                    return null;
                }
                List<EngenheiroEntity> engenheiros = engenheiroDAO.listarTodos();
                if (isCancelled()) {
                    return null;
                }
                List<ExecutorEntity> executoras = executorDAO.listarTodos();
                if (isCancelled()) {
                    return null;
                }
                List<SolicitanteEntity> solicitantes = solicitanteDAO.listarTodos();

                if (sessaoAtual != null && sessaoAtual.getPlano() != null) {
                    PlanoRiggingEntity p = sessaoAtual.getPlano();
                    if (p.getCodRigger() != null && riggers.stream().noneMatch(r -> p.getCodRigger().equals(r.getCodRigger()))) {
                        RiggerEntity inativo = riggerDAO.buscarPorId(p.getCodRigger());
                        if (inativo != null) riggers.add(inativo);
                    }
                    if (p.getCodEng() != null && engenheiros.stream().noneMatch(e -> p.getCodEng().equals(e.getCodEng()))) {
                        EngenheiroEntity inativo = engenheiroDAO.buscarPorId(p.getCodEng());
                        if (inativo != null) engenheiros.add(inativo);
                    }
                    if (p.getCodExec() != null && executoras.stream().noneMatch(ex -> p.getCodExec().equals(ex.getCodExec()))) {
                        ExecutorEntity inativo = executorDAO.buscarPorId(p.getCodExec());
                        if (inativo != null) executoras.add(inativo);
                    }
                    if (p.getCodSolicit() != null && solicitantes.stream().noneMatch(s -> p.getCodSolicit().equals(s.getCodSolicit()))) {
                        SolicitanteEntity inativo = solicitanteDAO.buscarPorId(p.getCodSolicit());
                        if (inativo != null) solicitantes.add(inativo);
                    }
                }
                String sugestaoSiglaPlano = null;
                if (sessaoAtual == null || (!sessaoAtual.getEmEdicao() && !sessaoAtual.getEmVisualizacao())) {
                    PlanoRiggingDAO planoDAO = new PlanoRiggingDAO();
                    sugestaoSiglaPlano = planoDAO.sugerirProximaSiglaPlano();
                }
                return new DadosCarregados(riggers, engenheiros, executoras, solicitantes, sugestaoSiglaPlano);
            }
        };
        task.setOnSucceeded(event -> {
            info.setText("");
            if(sessaoAtual.getEmVisualizacao()){
                Platform.runLater(()->{
                    info.setText("Modo de Visualização");
                    btnSair.setText("VOLTAR");
                });
            } else if(sessaoAtual.getEmEdicao()){
                Platform.runLater(()->{
                    info.setText("Modo de Edição");
                });
            }
            DadosCarregados dados = task.getValue();
            if (dados == null) {
                return;
            }
            aplicarDadosCarregados(dados);
            ativarAposTransicao();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosIdent()) {
                Platform.runLater(this::temCamposVazios);
            }
        });

        task.setOnFailed(event -> {
            Throwable erro = task.getException();
            erro.printStackTrace();
            info.setText("");
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Falha ao carregar dados",
                "Não foi possível carregar os dados da tela."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            ativarAposTransicao();
        });
        task.setOnCancelled(event -> {
        });
        Thread thread = new Thread(task, "carregar-dados-plano");
        thread.setDaemon(true);
        thread.start();
    }

    private record DadosCarregados(List<RiggerEntity> riggers, List<EngenheiroEntity> engenheiros, List<ExecutorEntity> executoras, List<SolicitanteEntity> solicitantes, String sugestaoSiglaPlano) {}
    private void aplicarDadosCarregados(DadosCarregados dados) {
        riggersPorId.clear();
        engenheirosPorId.clear();
        executorasPorId.clear();
        solicitantesPorId.clear();
        preencherRiggers(dados.riggers());
        preencherEngenheiros(dados.engenheiros());
        preencherExecutoras(dados.executoras());
        preencherSolicitantes(dados.solicitantes());
        if (ContextoApp.getInstancia().getSessaoPlano() != null) {
            preencherTela();
            atualizarRigger();
            atualizarEngenheiro();
            atualizarEmpresa();
        }
        if (sessaoAtual == null || (!sessaoAtual.getEmEdicao() && !sessaoAtual.getEmVisualizacao())) {
            PlanoRiggingEntity plano = sessaoAtual != null ? sessaoAtual.getPlano() : null;
            if (plano == null || plano.getSiglaPlano() == null) {
                if (dados.sugestaoSiglaPlano() != null && (campoSiglaPlano.getText() == null || campoSiglaPlano.getText().isBlank())) {
                    campoSiglaPlano.setText(dados.sugestaoSiglaPlano());
                }
            }
            if (plano == null || plano.getSiglaForm() == null) {
                if (campoSiglaForm.getText() == null || campoSiglaForm.getText().isBlank()) {
                    campoSiglaForm.setText("FRL-SEG-001");
                }
            }
        }
    }
    private void preencherRiggers(List<RiggerEntity> riggers) {
        ObservableList<RigRecord> lista = FXCollections.observableArrayList();
        for (RiggerEntity rig : riggers) {
            riggersPorId.put(rig.getCodRigger(), rig);
            lista.add(new RigRecord(rig.getCodRigger(), rig.getNome(), rig.getRegistro(), rig.isAtivo()));
        }
        comboboxRigger.setItems(lista);
    }

    private void preencherEngenheiros(List<EngenheiroEntity> engenheiros) {
        ObservableList<EngRecord> lista = FXCollections.observableArrayList();
        for (EngenheiroEntity eng : engenheiros) {
            engenheirosPorId.put(eng.getCodEng(),eng);
            lista.add(new EngRecord(eng.getCodEng(), eng.getNome(), eng.getRegistro(), eng.isAtivo()));
        }
        comboboxEngenheiro.setItems(lista);
    }

    private void preencherExecutoras(List<ExecutorEntity> executoras) {
        ObservableList<ExecRecord> lista = FXCollections.observableArrayList();
        for (ExecutorEntity exec : executoras) {
            executorasPorId.put(exec.getCodExec(),exec);
            lista.add(new ExecRecord(exec.getCodExec(), exec.getRazaoSocial(), exec.getCnpj(), exec.isAtivo()));
        }
        comboboxExecutora.setItems(lista);
    }

    private void preencherSolicitantes(List<SolicitanteEntity> solicitantes) {
        ObservableList<SolicRecord> lista = FXCollections.observableArrayList();
        for (SolicitanteEntity solicitante : solicitantes) {
            solicitantesPorId.put(solicitante.getCodSolicit(), solicitante);
            lista.add(new SolicRecord(solicitante.getCodSolicit(), solicitante.getNome(), solicitante.isAtivo()));
        }
        comboboxSolicitante.setItems(lista);
    }

    @FXML private void atualizarRigger() {
        RigRecord rigger = comboboxRigger.getValue();
        if (rigger != null) {
            textoRegistroRig.setText(rigger.registro());
        }
        else{
            textoRegistroRig.setText("");
        }
    }
    @FXML private void atualizarEngenheiro() {
        EngRecord engenheiro = comboboxEngenheiro.getValue();
        if (engenheiro != null) {
            textoRegistroEng.setText(engenheiro.registro());
        }
        else{
            textoRegistroEng.setText("");
        }
    }
    @FXML private void atualizarEmpresa() {
        ExecRecord executor = comboboxExecutora.getValue();
        if (executor != null) {
            textoRegistroCNPJ.setText(FormatadorTextoUtils.formatarParaCNPJ(executor.cnpj()));
        }
        else{
            textoRegistroCNPJ.setText("");
        }
    }

    @FXML private void clicarBotaoInicio() {
        salvarSecao();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void avancarSecao() {
        executarDepoisDeRenderizar(() -> {
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaGuindastePlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaGuindastePlano.fxml");
        });
    }
    @FXML private void criarRigger() {
        executarDepoisDeRenderizar(() -> {
            ContextoApp.getInstancia().setResponsavelManipulado(null);
            ContextoApp.getInstancia().setTipoResponsavelManipulado(ContextoApp.TipoDoResponsavel.RIGGER);
            salvarSecao();
            ContextoApp.getInstancia().setVoltarParaPlano(true);
            Navegador.trocarTela("gerenciamento/responsavel/MenuManipularResponsavel.fxml", "gerenciamento/responsavel/TelaManipularResponsavel.fxml");
        });
    }

    @FXML private void criarEngenheiro() {
        executarDepoisDeRenderizar(() -> {
            ContextoApp.getInstancia().setResponsavelManipulado(null);
            ContextoApp.getInstancia().setTipoResponsavelManipulado(ContextoApp.TipoDoResponsavel.ENGENHEIRO);
            salvarSecao();
            ContextoApp.getInstancia().setVoltarParaPlano(true);
            Navegador.trocarTela("gerenciamento/responsavel/MenuManipularResponsavel.fxml","gerenciamento/responsavel/TelaManipularResponsavel.fxml");
        });
    }

    @FXML private void criarEmpresaExecutora() {
        executarDepoisDeRenderizar(() -> {
            salvarSecao();
            ContextoApp.getInstancia().setVoltarParaPlano(true);
            Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaExecutora.fxml");
        });
    }

    @FXML private void criarEmpresaSolicitante() {
        executarDepoisDeRenderizar(() -> {
            salvarSecao();
            ContextoApp.getInstancia().setVoltarParaPlano(true);
            Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml","gerenciamento/empresas/TelaManipularEmpresaSolicitante.fxml");
        });
    }

    @FunctionalInterface
    private interface OperacaoBanco {
        boolean executar();
    }

    @FXML private void sairSemSalvar() {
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
        if (confirmacao) {
            com.cranesystem.crane.services.RascunhoPlanoService.excluirRascunhoDaSessao(sessaoAtual);
            ContextoApp.getInstancia().setSessaoPlano(null);
            Navegador.trocarTela("layout/MenuInicial.fxml","layout/TelaInicial.fxml");
        }
    }

    private void trocarTipoRigger(boolean ehTerceiro) {
        painelNormalRigger.setVisible(!ehTerceiro);
        painelNormalRigger.setManaged(!ehTerceiro);
        painelTerceiroRigger.setVisible(ehTerceiro);
        painelTerceiroRigger.setManaged(ehTerceiro);
    }

    @Override
    public void salvarSecao() {
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) return;
        if (sessaoAtual == null) {
            sessaoAtual = new SessaoPlanoDTO();
        }
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        if (plano == null) {
            plano = new PlanoRiggingEntity();
            sessaoAtual.setPlano(plano);
        }
        String local = campoLocal.getText();
        Integer revisaoInt = ConversorNumericoUtils.formatarParaInt(campoRevisaoInt.getText());
        Integer revisaoExt = ConversorNumericoUtils.formatarParaInt(campoRevisaoExt.getText());
        String siglaPlano = campoSiglaPlano.getText();
        String siglaForm = campoSiglaForm.getText();
        String descMargObj = campoDescMargObj.getText();
        String descObj = campoDescObj.getText();
        Integer codEng = obterCodigoEngenheiroCombobox();
        Integer codExec = obterCodigoExecutoraCombobox();
        Integer codSolic = obterCodigoSolicitanteCombobox();
        Integer codRigger;
        RiggerEntity riggerTerceiro;
        plano.setLocal(local);
        plano.setRevisaoInt(revisaoInt);
        plano.setRevisaoExt(revisaoExt);
        if (campoMotivoRevisao != null) {
            String motivo = campoMotivoRevisao.getText() != null ? campoMotivoRevisao.getText().trim() : "";
            plano.setMotivoRevisao(motivo.isEmpty() ? null : motivo);
        }
        plano.setSiglaPlano(siglaPlano);
        plano.setSiglaForm(siglaForm);
        plano.setDescMargObjeto(descMargObj);
        plano.setDescObjeto(descObj);
        plano.setCodEng(codEng);
        plano.setCodExec(codExec);
        plano.setCodSolicit(codSolic);
        if (interruptorTerceiro.isSelected()) {
            codRigger = null;
            String nomeTerceiro = campoNomeTerceiro.getText();
            String registroTerceiro = campoRegistroTerceiro.getText();
            String foneTerceiro = FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFoneTerceiro.getText());
            String emailTerceiro = campoEmailTerceiro.getText();
            boolean ehTerceiro = true;
            riggerTerceiro = new RiggerEntity(codRigger, nomeTerceiro, registroTerceiro, foneTerceiro, emailTerceiro, ehTerceiro);
        }
        else{
            codRigger = obterCodigoRiggerCombobox();
            riggerTerceiro = null;
        }
        plano.setCodRigger(codRigger);
        sessaoAtual.setRiggerTerceiro(riggerTerceiro);
        sessaoAtual.setPlano(plano);
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
        limparListener();
    }

    private void preencherTela() {
        if (sessaoAtual == null) {
            return;
        }
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        if (plano == null) {
            return;
        }
        campoLocal.setText(plano.getLocal());
        campoRevisaoInt.setText(ConversorNumericoUtils.formatarIntParaBr(plano.getRevisaoInt()));
        campoRevisaoExt.setText(ConversorNumericoUtils.formatarIntParaBr(plano.getRevisaoExt()));
        if (campoMotivoRevisao != null) {
            campoMotivoRevisao.setText(plano.getMotivoRevisao() != null ? plano.getMotivoRevisao() : "");
        }
        campoSiglaPlano.setText(plano.getSiglaPlano());
        campoSiglaForm.setText(plano.getSiglaForm());
        campoDescMargObj.setText(plano.getDescMargObjeto());
        campoDescObj.setText(plano.getDescObjeto());
        if (plano.getCodEng() != null) {
            EngRecord engenheiro = criarEngRecordPorId(plano.getCodEng());
            comboboxEngenheiro.setValue(engenheiro);
        }
        if (plano.getCodExec() != null) {
            ExecRecord executora = criarExecRecordPorId(plano.getCodExec());
            comboboxExecutora.setValue(executora);
        }
        if (plano.getCodSolicit() != null) {
            SolicRecord solicitante = criarSolicRecordPorId(plano.getCodSolicit());
            comboboxSolicitante.setValue(solicitante);
        }
        RiggerEntity riggerTerceiro = sessaoAtual.getRiggerTerceiro();
        if (riggerTerceiro != null && riggerTerceiro.getEhTerceiro()) {
            trocarTipoRigger(true);
            interruptorTerceiro.setSelected(true);
            campoNomeTerceiro.setText(riggerTerceiro.getNome());
            campoRegistroTerceiro.setText(riggerTerceiro.getRegistro());
            campoFoneTerceiro.setText(riggerTerceiro.getFone());
            atualizarCampoFone();
            campoEmailTerceiro.setText(riggerTerceiro.getEmail());
        }
        else{
            trocarTipoRigger(false);
            interruptorTerceiro.setSelected(false);
            if (plano.getCodRigger() != null) {
                RigRecord rigger = criarRigRecordPorId(plano.getCodRigger());
                comboboxRigger.setValue(rigger);
            }
        }
    }

    private RigRecord criarRigRecordPorId(Integer id) {
        RiggerEntity entidade = riggersPorId.get(id);
        if (entidade == null) {
            return null;
        }
        return new RigRecord(entidade.getCodRigger(), entidade.getNome(), entidade.getRegistro(), entidade.isAtivo());
    }

    private EngRecord criarEngRecordPorId(Integer id) {
        EngenheiroEntity entidade = engenheirosPorId.get(id);
        if (entidade == null) {
            return null;
        }
        return new EngRecord(entidade.getCodEng(), entidade.getNome(), entidade.getRegistro(), entidade.isAtivo());
    }

    private ExecRecord criarExecRecordPorId(Integer id) {
        ExecutorEntity entidade = executorasPorId.get(id);
        if (entidade == null) {
            return null;
        }
        return new ExecRecord(entidade.getCodExec(), entidade.getRazaoSocial(), entidade.getCnpj(), entidade.isAtivo());
    }

    private SolicRecord criarSolicRecordPorId(Integer id) {
        SolicitanteEntity entidade = solicitantesPorId.get(id);
        if (entidade == null) {
            return null;
        }
        return new SolicRecord(entidade.getCodSolicit(), entidade.getNome(), entidade.isAtivo());
    }

    private Integer obterCodigoRiggerCombobox() {
        RigRecord riggerSelecionado = comboboxRigger.getValue();
        return riggerSelecionado == null ? null : riggerSelecionado.codRig();
    }

    private Integer obterCodigoEngenheiroCombobox() {
        EngRecord engenheiroSelecionado = comboboxEngenheiro.getValue();
        return engenheiroSelecionado == null ? null : engenheiroSelecionado.codEng();
    }

    private Integer obterCodigoExecutoraCombobox() {
        ExecRecord executorSelecionado = comboboxExecutora.getValue();
        return executorSelecionado == null ? null : executorSelecionado.codExec();
    }

    private Integer obterCodigoSolicitanteCombobox() {
        SolicRecord solicitanteSelecionado = comboboxSolicitante.getValue();
        return solicitanteSelecionado == null ? null : solicitanteSelecionado.codSolic();
    }

    public Image getImagemExecutora(ExecutorEntity empresaExecutora) {
        if (empresaExecutora == null) {
            return null;
        }
        String pastaEmpresas = GerenciadorArquivosUtils.CAMINHO_EMPRESAS.toString();
        String nomeDaFoto = empresaExecutora.getNomeImag();
        if (nomeDaFoto == null || nomeDaFoto.isBlank()) {
            return null;
        }
        File arquivoFoto = new File(pastaEmpresas + File.separator + nomeDaFoto);
        if (!arquivoFoto.exists()) {
            return null;
        }
        return new Image(arquivoFoto.toURI().toString());
    }

    public void executarDepoisDeRenderizar(Runnable acao) {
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

    private void limparListener() {
        if (interruptorWeakListener != null && interruptorTerceiro != null) {
            interruptorTerceiro.selectedProperty().removeListener(interruptorWeakListener);
        }
        if (engWeakChangeListener != null && comboboxEngenheiro != null) {
            comboboxEngenheiro.valueProperty().removeListener(engWeakChangeListener);
        }
        if (rigWeakChangeListener != null && comboboxRigger != null) {
            comboboxRigger.valueProperty().removeListener(rigWeakChangeListener);
        }
        if (empWeakChangeListener != null && comboboxExecutora != null) {
            comboboxExecutora.valueProperty().removeListener(empWeakChangeListener);
        }
        if (weakListenerC != null && campoFoneTerceiro != null) {
            campoFoneTerceiro.focusedProperty().removeListener(weakListenerC);
        }
        interruptorListener = null;
        interruptorWeakListener = null;
        engChangeListener = null;
        engWeakChangeListener = null;
        rigChangeListener = null;
        rigWeakChangeListener = null;
        empChangeListener = null;
        empWeakChangeListener = null;
        listenerC = null;
        weakListenerC = null;
    }

    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoLocal);
        campoVazio |= UIUtils.checarCamposVazios(campoRevisaoInt);
        campoVazio |= UIUtils.checarCamposVazios(campoRevisaoExt);
        campoVazio |= UIUtils.checarCamposVazios(campoSiglaPlano);
        campoVazio |= UIUtils.checarCamposVazios(campoSiglaForm);
        campoVazio |= UIUtils.checarCamposVazios(campoDescMargObj);
        campoVazio |= UIUtils.checarCamposVazios(campoDescObj);
        UIUtils.resetarCamposVazios(campoNomeTerceiro);
        UIUtils.resetarCamposVazios(campoRegistroTerceiro);
        UIUtils.resetarCamposVazios(campoFoneTerceiro);
        UIUtils.resetarCamposVazios(campoEmailTerceiro);
        UIUtils.resetarCamposVazios(comboboxRigger);
        if(interruptorTerceiro.isSelected()){
            campoVazio |= UIUtils.checarCamposVazios(campoNomeTerceiro);
            campoVazio |= UIUtils.checarCamposVazios(campoRegistroTerceiro);
            campoVazio |= UIUtils.checarCamposVazios(campoFoneTerceiro);
            campoVazio |= UIUtils.checarCamposVazios(campoEmailTerceiro);
            if (campoEmailTerceiro.getText() != null && !campoEmailTerceiro.getText().isEmpty()
                    && !FormatadorTextoUtils.emailValido(campoEmailTerceiro.getText())) {
                campoVazio |= UIUtils.marcarCampoInvalido(campoEmailTerceiro);
            }
        }
        else{
            campoVazio |= UIUtils.checarCamposVazios(comboboxRigger);
        }        
        campoVazio |= UIUtils.checarCamposVazios(comboboxEngenheiro);
        campoVazio |= UIUtils.checarCamposVazios(comboboxExecutora);
        campoVazio |= UIUtils.checarCamposVazios(comboboxSolicitante);

        // destaca também o campo caso tenha violado alguma restrição de integridade do banco
        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        Integer revInt = ConversorNumericoUtils.formatarParaInt(campoRevisaoInt.getText());
        Integer revExt = ConversorNumericoUtils.formatarParaInt(campoRevisaoExt.getText());
        if ("chk_plano_revisao_int".equals(restricao) || (revInt != null && revInt < 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoRevisaoInt);
        }
        if ("chk_plano_revisao_ext".equals(restricao) || (revExt != null && revExt < 0)) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoRevisaoExt);
        }
        if ("rigger_registro_key".equals(restricao) && interruptorTerceiro.isSelected()) {
            campoVazio |= UIUtils.marcarCampoInvalido(campoRegistroTerceiro);
        }
        if ("fk_plano_rigger".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxRigger);
        }
        if ("fk_plano_engenheiro".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxEngenheiro);
        }
        if ("fk_plano_executor".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxExecutora);
        }
        if ("fk_plano_solicitante".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxSolicitante);
        }
        return campoVazio;
    }
}