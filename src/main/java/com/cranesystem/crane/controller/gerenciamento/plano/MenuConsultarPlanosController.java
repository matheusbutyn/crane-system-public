package com.cranesystem.crane.controller.gerenciamento.plano;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.PlanoRiggingDAO;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dto.PlanoCardDTO;
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuConsultarPlanosController {

    private class DadosFiltros {
        List<String> modelos;
        List<ExecutorEntity> executores;
        List<SolicitanteEntity> solicitantes;
    }

    @FXML private SearchableComboBox<String> caixaModelo;
    @FXML private VBox vboxDatas;
    @FXML private VBox vboxCheckboxStatus;
    @FXML private Group iconeModelo;
    @FXML private Group iconeData;
    @FXML private Group iconeEmpresaExec;
    @FXML private Group iconeEmpresaSolicit;
    @FXML private Group iconeStatus;
    @FXML private ImageView flechaModelo;
    @FXML private ImageView flechaData;
    @FXML private ImageView flechaEmpresaExec;
    @FXML private ImageView flechaEmpresaSolicit;
    @FXML private ImageView flechaStatus;
    @FXML private CheckBox checkboxConcluido;
    @FXML private CheckBox checkboxPendente;
    @FXML  private VBox menuGestaoPlanos;

    @FXML private SearchableComboBox<String> caixaEmpresaExec;
    @FXML private SearchableComboBox<String> caixaEmpresaSolicit;

    @FXML private DatePicker caixaDataMin;
    @FXML private DatePicker caixaDataMax;

    @FXML private Button btnBuscar;
    @FXML private Button btnLimpar;

    private GuindasteDAO guindDao = new GuindasteDAO();
    private ExecutorDAO execDao = new ExecutorDAO();
    private SolicitanteDAO solicDao = new SolicitanteDAO();
    private PlanoRiggingDAO planoDao = new PlanoRiggingDAO();

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    
    @FXML private void initialize(){
        menuGestaoPlanos.getStylesheets().remove(UIUtils.lightTheme);
        menuGestaoPlanos.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            menuGestaoPlanos.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);    
            UIUtils.inverterCor(flechaModelo, true);  
            UIUtils.inverterCor(flechaData, true);  
            UIUtils.inverterCor(flechaEmpresaExec, true);  
            UIUtils.inverterCor(flechaEmpresaSolicit, true);  
            UIUtils.inverterCor(flechaStatus, true);         
        }
        else{
            menuGestaoPlanos.getStylesheets().add(UIUtils.lightTheme);
        }

        flechaModelo.setImage(CacheImagensUtils.FLECHA);
        flechaData.setImage(CacheImagensUtils.FLECHA);
        flechaEmpresaExec.setImage(CacheImagensUtils.FLECHA);
        flechaEmpresaSolicit.setImage(CacheImagensUtils.FLECHA);
        flechaStatus.setImage(CacheImagensUtils.FLECHA);

        Platform.runLater(this::clicarFiltroModelo);
        Platform.runLater(this::carregarFiltros);
        Platform.runLater(this::limparFiltros);
        Platform.runLater(this::buscarPlanos);
    }

    @FXML private void clicarFiltroModelo() { UIUtils.alternarMenu(caixaModelo, iconeModelo); }
    @FXML private void clicarFiltroData() { UIUtils.alternarMenu(vboxDatas, iconeData); }
    @FXML private void clicarFiltroEmpresaExec() { UIUtils.alternarMenu(caixaEmpresaExec, iconeEmpresaExec); }
    @FXML private void clicarFiltroEmpresaSolicit() { UIUtils.alternarMenu(caixaEmpresaSolicit, iconeEmpresaSolicit); }
    @FXML private void clicarFiltroStatus() { UIUtils.alternarMenu(vboxCheckboxStatus, iconeStatus); }

    private void carregarFiltros() {
        Task<DadosFiltros> tarefaDeCarga = new Task<>() {
            @Override
            protected DadosFiltros call() throws Exception {
                DadosFiltros dados = new DadosFiltros();
                dados.modelos = guindDao.listarModelosPorFabricantes(null);
                dados.executores = execDao.listarTodos();
                dados.solicitantes = solicDao.listarTodos();
                return dados;
            }
        };

        tarefaDeCarga.setOnSucceeded(event -> {
            DadosFiltros dados = tarefaDeCarga.getValue();

            ObservableList<String> listaModelos = FXCollections.observableArrayList();
            listaModelos.add("TODOS");
            if (dados.modelos != null) {
                for (String modelo : dados.modelos) {
                    if (modelo != null && !modelo.isBlank() && !listaModelos.contains(modelo.trim())) {
                        listaModelos.add(modelo.trim());
                    }
                }
            }
            caixaModelo.setItems(listaModelos);
            caixaModelo.setValue("TODOS");

            ObservableList<String> listaExec = FXCollections.observableArrayList();
            listaExec.add("TODAS");
            if (dados.executores != null) {
                for (ExecutorEntity exec : dados.executores) {
                    if (exec.getRazaoSocial() != null && !exec.getRazaoSocial().isBlank()) {
                        listaExec.add(exec.getRazaoSocial());
                    }
                }
            }
            caixaEmpresaExec.setItems(listaExec);
            caixaEmpresaExec.setValue("TODAS");

            ObservableList<String> listaSolic = FXCollections.observableArrayList();
            listaSolic.add("TODAS");
            if (dados.solicitantes != null) {
                for (SolicitanteEntity solic : dados.solicitantes) {
                    if (solic.getNome() != null && !solic.getNome().isBlank()) {
                        listaSolic.add(solic.getNome());
                    }
                }
            }
            caixaEmpresaSolicit.setItems(listaSolic);
            caixaEmpresaSolicit.setValue("TODAS");
        });

        tarefaDeCarga.setOnFailed(event -> {
            tarefaDeCarga.getException().printStackTrace();
        });

        Thread threadCarga = new Thread(tarefaDeCarga);
        threadCarga.setDaemon(true);
        threadCarga.start();
    }

    @FXML private void buscarPlanos() {
        TelaConsultarPlanosController tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (tela != null) {
            tela.informarBusca("BUSCANDO");
        }
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);

        List<String> modelosSelecionados = new ArrayList<>();
        String modeloSel = caixaModelo != null ? caixaModelo.getValue() : null;
        if (modeloSel != null && !modeloSel.isBlank() && !"TODOS".equalsIgnoreCase(modeloSel.trim())) {
            modelosSelecionados.add(modeloSel.trim());
        }

        LocalDate dataMin = caixaDataMin.getValue();
        LocalDate dataMax = caixaDataMax.getValue();

        String empresaExec = caixaEmpresaExec.getValue();
        if (empresaExec != null && "TODAS".equalsIgnoreCase(empresaExec.trim())) {
            empresaExec = null;
        }

        String empresaSolic = caixaEmpresaSolicit.getValue();
        if (empresaSolic != null && "TODAS".equalsIgnoreCase(empresaSolic.trim())) {
            empresaSolic = null;
        }

        String statusFinal = null;
        boolean concluido = checkboxConcluido.isSelected();
        boolean pendente = checkboxPendente.isSelected();
        if (concluido && !pendente) {
            statusFinal = "Concluído";
        } else if (pendente && !concluido) {
            statusFinal = "Pendente";
        }

        final String finalExec = empresaExec;
        final String finalSolic = empresaSolic;
        final String finalStatus = statusFinal;

        Task<List<PlanoCardDTO>> tarefaDeBusca = new Task<>() {
            @Override
            protected List<PlanoCardDTO> call() throws Exception {
                return planoDao.listarPorFiltro(modelosSelecionados, dataMin, dataMax, finalExec, finalSolic, finalStatus);
            }
        };

        tarefaDeBusca.setOnSucceeded(event -> {
            List<PlanoCardDTO> listaPlanos = tarefaDeBusca.getValue();
            if (tela != null) {
                tela.atualizarLista(listaPlanos);
            }
            btnBuscar.setDisable(false);
            btnLimpar.setDisable(false);
        });

        tarefaDeBusca.setOnFailed(event -> {
            if (tela != null) {
                tela.informarBusca("FALHA");
            }
            btnBuscar.setDisable(false);
            btnLimpar.setDisable(false);
            tarefaDeBusca.getException().printStackTrace();
        });

        Thread threadBusca = new Thread(tarefaDeBusca);
        threadBusca.setDaemon(true);
        threadBusca.start();
    }

    @FXML private void limparFiltros() {
        if (caixaModelo != null && caixaModelo.getItems() != null && !caixaModelo.getItems().isEmpty()) {
            caixaModelo.setValue("TODOS");
        }
        caixaDataMin.setValue(null);
        caixaDataMax.setValue(null);
        if (caixaEmpresaExec.getItems() != null && !caixaEmpresaExec.getItems().isEmpty()) {
            caixaEmpresaExec.setValue("TODAS");
        }
        if (caixaEmpresaSolicit.getItems() != null && !caixaEmpresaSolicit.getItems().isEmpty()) {
            caixaEmpresaSolicit.setValue("TODAS");
        }
        checkboxConcluido.setSelected(false);
        checkboxPendente.setSelected(false);
        buscarPlanos();
    }

    @FXML public void clicarBotaoInicio() {
        var tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (tela != null) {
            tela.fecharTela();
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML public void clicarBotaoVoltar() {
        var tela = ContextoApp.getInstancia().getControladorTelaConsultarPlanos();
        if (tela != null) {
            tela.fecharTela();
        }
        if (ContextoApp.getInstancia().getSessaoPlano() != null || ContextoApp.getInstancia().getSessaoPlanoEmPausa() != null) {
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", ContextoApp.getInstancia().getCaminhoTelaPlanoAtual());
            return;
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
}
