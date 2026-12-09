package com.cranesystem.crane.controller.gerenciamento.empresas;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.dao.CidadeDAO;
import com.cranesystem.crane.dao.EstadoDAO;
import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.entity.CidadeEntity;
import com.cranesystem.crane.entity.EstadoEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuGerenciarEmpresaController {
    @FXML private VBox caixaTipo;
    @FXML private VBox vboxFiltroCidade;
    @FXML private VBox vboxFiltroEstado;
    @FXML private VBox vboxFiltroRazaoSocial;
    @FXML private VBox vboxFiltroCnpj;
    @FXML private SearchableComboBox<String> caixaEstado;
    @FXML private SearchableComboBox<String> caixaCidade;
    @FXML private Group iconeTipo;
    @FXML private Group iconeEstado;
    @FXML private Group iconeCidade;
    @FXML private Group iconeRazaoSocial;
    @FXML private Group iconeCNPJ;
    @FXML private TextField campoRazaoSocial;
    @FXML private TextField campoCNPJ;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpar;
    @FXML private Button btnFiltroTipoTodos;
    @FXML private Button btnFiltroTipoExecutora;
    @FXML private Button btnFiltroTipoSolicitante;

    private Map<String, String> mapaEstadosReverse = new HashMap<>();
    private Map<String, Integer> mapaCidadesReverse = new HashMap<>();
    EstadoDAO estadoDao = new EstadoDAO();
    CidadeDAO cidadeDao = new CidadeDAO();
    ExecutorDAO execDao = new ExecutorDAO();
    SolicitanteDAO solicDao = new SolicitanteDAO();
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView flecha1;
    @FXML private ImageView flecha2;
    @FXML private ImageView flecha3;
    @FXML private ImageView flecha4;
    @FXML private ImageView flecha5;
    @FXML private VBox main;


    String siglaEstadoSelecionada = null;

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(flecha1, true);
            UIUtils.inverterCor(flecha2, true);
            UIUtils.inverterCor(flecha3, true);
            UIUtils.inverterCor(flecha4, true);
            UIUtils.inverterCor(flecha5,true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        campoRazaoSocial.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s.&'/\\-()]*$",95));
        campoCNPJ.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9]*",14,true));

        Platform.runLater(this::carregarFiltros);
        Platform.runLater(this::limparFiltros);
        Platform.runLater(this::buscarEmpresas);
        Platform.runLater(this::setCaixaEstadoListener);
        Platform.runLater(() -> {
            TelaGerenciarEmpresaController tela = ContextoApp.getInstancia().getControladorTelaEmpresa();
            if (tela != null) {
                tela.setMenuController(this);
            }
        });
    }

    @FXML private void clicarFiltroTipo() {UIUtils.alternarMenu(caixaTipo,iconeTipo);}
    @FXML private void clicarFiltroEstado() {UIUtils.alternarMenu(caixaEstado,iconeEstado);}
    @FXML private void clicarFiltroCidade() {UIUtils.alternarMenu(caixaCidade,iconeCidade);}
    @FXML private void clicarFiltroRazaoSocial() {UIUtils.alternarMenu(campoRazaoSocial,iconeRazaoSocial);}
    @FXML private void clicarFiltroCNPJ() {UIUtils.alternarMenu(campoCNPJ,iconeCNPJ);}

    @FXML private void clicarBotaoInicio() {
        ContextoApp.getInstancia().getControladorTelaEmpresa().fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");}
    @FXML private void clicarBotaoVoltar() {
        ContextoApp.getInstancia().getControladorTelaEmpresa().fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml", "layout/TelaGestaoPlanos.fxml");}
    
    boolean filtrarPorExecutora = true;
    boolean filtrarPorSolicitante = true;
    @FXML private void clicarFiltroTipoTodos(){
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoExecutora);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoSolicitante);
        selecionarFiltrosExibidos(true);
        filtrarPorExecutora = true;
        filtrarPorSolicitante = true;
        String cidade = caixaCidade.getValue();
        String estado = caixaEstado.getValue();
        if((cidade != null && !"TODOS".equals(cidade)) || (estado != null && !"TODOS".equals(estado))){
            caixaCidade.setValue("TODOS");
            caixaEstado.setValue("TODOS");
        }
        buscarEmpresas();
    }
    @FXML private void clicarFiltroTipoExecutora(){
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoExecutora);        
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoSolicitante);
        selecionarFiltrosExibidos(true);
        filtrarPorExecutora = true;
        filtrarPorSolicitante = false;
        buscarEmpresas();
    }
    @FXML private void clicarFiltroTipoSolicitante(){
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoExecutora);
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoSolicitante);  
        selecionarFiltrosExibidos(false);
        filtrarPorExecutora = false;
        filtrarPorSolicitante = true;     
        buscarEmpresas();   
    }

    @FXML private void buscarEmpresas(){
        TelaGerenciarEmpresaController tela = ContextoApp.getInstancia().getControladorTelaEmpresa();
        tela.informarBusca("BUSCANDO");
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);
        if(filtrarPorSolicitante == true && filtrarPorExecutora == false){
            caixaCidade.setValue("TODOS");
            caixaEstado.setValue("TODOS");
        }
        String cidade = caixaCidade.getValue();
        String estado = caixaEstado.getValue();
        String razaoSocial = campoRazaoSocial.getText();
        String cnpj = campoCNPJ.getText();
        if((cidade != null && !"TODOS".equals(cidade)) || (estado != null && !"TODOS".equals(estado))){
            UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoTodos);
            UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoExecutora);        
            UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoSolicitante);
            selecionarFiltrosExibidos(true);
            filtrarPorExecutora = true;
            filtrarPorSolicitante = false;
        }

        Task<List<EmpresaCardDTO>> tarefaDeBusca = new Task<>() {
            @Override
            protected List<EmpresaCardDTO> call() throws Exception {
                List<EmpresaCardDTO> lista = new ArrayList<>();
                
                if(filtrarPorSolicitante){
                    lista = solicDao.listarPorFiltro(razaoSocial);
                    if(filtrarPorExecutora){
                        lista.addAll(execDao.listarPorFiltro(null, null, razaoSocial, null));
                    }
                }
                else{
                    Integer codCidade = (cidade != null && !"TODOS".equalsIgnoreCase(cidade.trim())) ? mapaCidadesReverse.get(cidade) : null;
                    String sigla = (estado != null && !"TODOS".equalsIgnoreCase(estado.trim())) ? mapaEstadosReverse.get(estado) : null;
                    lista = execDao.listarPorFiltro(codCidade, sigla, razaoSocial, cnpj);
                }

                return lista;
            }
        };

        // se a thread for bem sucedida
        tarefaDeBusca.setOnSucceeded(event -> {
            // a lista é devolvida pronta
            List<EmpresaCardDTO> listaEmpresas = tarefaDeBusca.getValue();
            if (tela != null) {
                tela.atualizarLista(listaEmpresas);
            }
            btnBuscar.setDisable(false);
            btnLimpar.setDisable(false);
        });

        // se o banco cair durante a busca
        tarefaDeBusca.setOnFailed(event -> {
            tela.informarBusca("FALHA");
            btnBuscar.setDisable(false);
            btnLimpar.setDisable(false);
            tarefaDeBusca.getException().printStackTrace();
        });

        // instanciação da thread buscadora
        Thread threadBusca = new Thread(tarefaDeBusca);
        threadBusca.setDaemon(true); // garante que essa thread morra se o usuário fechar o programa no meio da busca
        threadBusca.start();
    }

    @FXML private void limparFiltros(){
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoExecutora);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoSolicitante);
        selecionarFiltrosExibidos(true);
        filtrarPorExecutora = true;
        filtrarPorSolicitante = true;
        String cidade = caixaCidade.getValue();
        String estado = caixaEstado.getValue();
        if((cidade != null && !"TODOS".equals(cidade)) || (estado != null && !"TODOS".equals(estado))){
            caixaCidade.setValue("TODOS");
            caixaEstado.setValue("TODOS");
        }
        caixaCidade.setValue("TODOS");
        caixaEstado.setValue("TODOS");
        campoRazaoSocial.clear();
        campoCNPJ.clear();
        buscarEmpresas();
    }

    private void carregarFiltros() {
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);

        Runnable tarefaPreencherCaixas = () -> {
            try{
                preencherEstados();            
                preencherCidades();
                btnBuscar.setDisable(false);
                btnLimpar.setDisable(false);
            }
            catch(Exception e){
                e.printStackTrace();
                ExceptionHandler.setException(e);
                btnBuscar.setDisable(false);
                btnLimpar.setDisable(false);
            }
        };

        Thread thread = new Thread(tarefaPreencherCaixas);
        thread.setDaemon(true);
        thread.start();
    }
     
    private ChangeListener<String> listenerB; 
    private WeakChangeListener<String> weakListenerB;
    public void setCaixaEstadoListener() {
        listenerB = (obs, oldValue, newValue) -> {
            siglaEstadoSelecionada = (newValue != null && !"TODOS".equalsIgnoreCase(newValue.trim())) ? mapaEstadosReverse.get(newValue) : null;
            preencherCidades();
        };
        weakListenerB = new WeakChangeListener<>(listenerB);
        caixaEstado.valueProperty().addListener(weakListenerB);
    }

    public void limparListener(){
        if (weakListenerB != null) {
           caixaEstado.valueProperty().removeListener(weakListenerB);
        }
        this.listenerB = null;
        this.weakListenerB = null;
    }

    private void preencherEstados(){
        mapaEstadosReverse.clear(); 
        ObservableList<String> lista = FXCollections.observableArrayList();
        List<EstadoEntity> estados = estadoDao.listarEstadosComEmpresas();
        
        lista.add("TODOS");
        // Se escolher "TODOS", a sigla que vai pro DAO é null
        mapaEstadosReverse.put("TODOS", null); 
        
        for (EstadoEntity estado : estados) {
            lista.add(estado.getNome());
            // guarda o mapa invertido, o nome do estado aponta pra sigla
            mapaEstadosReverse.put(estado.getNome(), estado.getSigla());
        }
        
        caixaEstado.setItems(lista);
        caixaEstado.setValue("TODOS");
    }

    private void preencherCidades(){
        mapaCidadesReverse.clear();
        ObservableList<String> lista = FXCollections.observableArrayList();
        List<CidadeEntity> cidades = cidadeDao.listarCidadesComEmpresas();
        
        lista.add("TODOS");
        // se escolher "TODOS", o ID que vai pro DAO é null
        mapaCidadesReverse.put("TODOS", null); 
        
        for (CidadeEntity cidade : cidades) {
            if(siglaEstadoSelecionada == null || cidade.getSigla().equals(siglaEstadoSelecionada)){
                lista.add(cidade.getNome());
                // guarda o mapa invertido, o nome da cidade aponta pro ID
                mapaCidadesReverse.put(cidade.getNome(), cidade.getCodCidade());
            }
        }
        
        caixaCidade.setItems(lista);
        caixaCidade.setValue("TODOS");
        
    }

    private void selecionarFiltrosExibidos(boolean ehSomenteExecutor){
        vboxFiltroCidade.setVisible(ehSomenteExecutor);
        vboxFiltroCidade.setManaged(ehSomenteExecutor);
        vboxFiltroEstado.setVisible(ehSomenteExecutor);
        vboxFiltroEstado.setManaged(ehSomenteExecutor);
        vboxFiltroCnpj.setVisible(ehSomenteExecutor);
        vboxFiltroCnpj.setManaged(ehSomenteExecutor);
        vboxFiltroRazaoSocial.setVisible(true);
        vboxFiltroRazaoSocial.setManaged(true);
    }
}
