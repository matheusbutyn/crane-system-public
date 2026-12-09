package com.cranesystem.crane.controller.gerenciamento.guindaste;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.dao.FabricanteDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.entity.FabricanteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils.BundleFiltroMinMax;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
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
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MenuGerenciarGuindasteController {

    private class DadosFiltros {
        List<FabricanteEntity> fabricantes;
    }

    @FXML private VBox vboxCheckboxFabricante;
    @FXML private SearchableComboBox<String> caixaModeloGuind;
    @FXML private HBox caixasDeCompLanca;
    @FXML private HBox caixasDeCapacidade;
    @FXML private HBox caixasDePeso;
    @FXML private Group iconeFabricante;
    @FXML private Group iconeModelo;
    @FXML private Group iconeCompLanca;
    @FXML private Group iconeCapacMax;
    @FXML private Group iconePeso;
    @FXML private ImageView flechaFabricante;
    @FXML private ImageView flechaModelo;
    @FXML private ImageView flechaCompLanca;
    @FXML private ImageView flechaCapacMax;
    @FXML private ImageView flechaPeso;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpar;
    @FXML private Button btnFiltroCapacMax;
    @FXML private Button btnFiltroPeso;

    @FXML private TextField campoPesoMin;
    @FXML private TextField campoPesoMax;
    @FXML private TextField capacidadeMin;
    @FXML private TextField capacidadeMax;
    @FXML private TextField compLancaMin;
    @FXML private TextField compLancaMax;

    private Map<Integer, CheckBox> mapaCheckBoxes = new HashMap<>();
    private GuindasteDAO guindDao = new GuindasteDAO();
    private FabricanteDAO fabricanteDao = new FabricanteDAO();

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private ImageView icon4;
    @FXML private VBox main;

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
            UIUtils.inverterCor(icon4, true);
            UIUtils.inverterCor(flechaFabricante, true);
            UIUtils.inverterCor(flechaModelo, true);
            UIUtils.inverterCor(flechaCompLanca, true);
            UIUtils.inverterCor(flechaCapacMax, true);
            UIUtils.inverterCor(flechaPeso, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }

        campoPesoMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        campoPesoMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        capacidadeMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        capacidadeMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
        compLancaMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2));
        compLancaMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2));

        flechaFabricante.setImage(CacheImagensUtils.FLECHA);
        flechaModelo.setImage(CacheImagensUtils.FLECHA);
        flechaCompLanca.setImage(CacheImagensUtils.FLECHA);
        flechaCapacMax.setImage(CacheImagensUtils.FLECHA);
        flechaPeso.setImage(CacheImagensUtils.FLECHA);
        Platform.runLater(this::clicarFiltroFabricante);
        Platform.runLater(this::carregarFiltros);
        Platform.runLater(this::limparFiltros);
        Platform.runLater(this::buscarGuindastes);
        Platform.runLater(this::alterarUnidadeCapacidade);
        Platform.runLater(this::alterarUnidadePeso);
    }

    @FXML private void clicarFiltroFabricante(){UIUtils.alternarMenu(vboxCheckboxFabricante,iconeFabricante);}
    @FXML private void clicarFiltroModelo(){UIUtils.alternarMenu(caixaModeloGuind,iconeModelo);}
    @FXML private void clicarFiltroCompLanca(){UIUtils.alternarMenu(caixasDeCompLanca,iconeCompLanca);}
    @FXML private void clicarFiltroCapacMax(){UIUtils.alternarMenu(caixasDeCapacidade,iconeCapacMax);}
    @FXML private void clicarFiltroPeso(){UIUtils.alternarMenu(caixasDePeso,iconePeso);}
    
    private boolean capacidadeEmToneladas = false;
    private boolean pesoEmToneladas = false;
    @FXML private void alterarUnidadeCapacidade(){
        if(!capacidadeEmToneladas){
            btnFiltroCapacMax.setText("CAPACIDADE (T)");
            capacidadeEmToneladas = true;
            capacidadeMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));
            capacidadeMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));     
        }
        else{          
            btnFiltroCapacMax.setText("CAPACIDADE (KG)");
            capacidadeEmToneladas = false;
            capacidadeMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
            capacidadeMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
        }
        capacidadeMin.setText(ConversorNumericoUtils.alterarUnidadePeso(capacidadeMin,capacidadeEmToneladas));
        capacidadeMax.setText(ConversorNumericoUtils.alterarUnidadePeso(capacidadeMax,capacidadeEmToneladas));

    }
    @FXML private void alterarUnidadePeso(){
        if(!pesoEmToneladas){
            btnFiltroPeso.setText("PESO (T)");
            pesoEmToneladas = true;
            campoPesoMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
            campoPesoMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2));         
        }
        else{       
            btnFiltroPeso.setText("PESO (KG)");
            pesoEmToneladas = false;
            campoPesoMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
            campoPesoMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
        
        }     
        campoPesoMin.setText(ConversorNumericoUtils.alterarUnidadePeso(campoPesoMin,pesoEmToneladas));
        campoPesoMax.setText(ConversorNumericoUtils.alterarUnidadePeso(campoPesoMax,pesoEmToneladas));
    }

    @FXML private void buscarGuindastes(){
        TelaGerenciarGuindasteController tela = ContextoApp.getInstancia().getControladorTelaGuindaste();
        tela.informarBusca("BUSCANDO");
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);
        
        List<Integer> listaCodFabric = new ArrayList<>();
        for(Map.Entry<Integer, CheckBox> entryCB : mapaCheckBoxes.entrySet()){
            Integer codFabric = entryCB.getKey();
            CheckBox cb = entryCB.getValue();
            if(cb.isSelected()){
                listaCodFabric.add(codFabric);
            }
        }

        BundleFiltroMinMax conteudoFormatado;

        conteudoFormatado = ConversorNumericoUtils.FormatarMinMaxFiltro(compLancaMin,compLancaMax,false);
        double compMin = conteudoFormatado.valorMin();
        compLancaMin.setText(conteudoFormatado.textoMin());
        double compMax = conteudoFormatado.valorMax();
        compLancaMax.setText(conteudoFormatado.textoMax());

        conteudoFormatado = ConversorNumericoUtils.FormatarMinMaxFiltro(capacidadeMin,capacidadeMax,capacidadeEmToneladas);
        double capacMin = conteudoFormatado.valorMin(); 
        capacidadeMin.setText(conteudoFormatado.textoMin());
        double capacMax = conteudoFormatado.valorMax();
        capacidadeMax.setText(conteudoFormatado.textoMax());

        conteudoFormatado = ConversorNumericoUtils.FormatarMinMaxFiltro(campoPesoMin,campoPesoMax,pesoEmToneladas);
        double pesoMin = conteudoFormatado.valorMin();
        campoPesoMin.setText(conteudoFormatado.textoMin());
        double pesoMax = conteudoFormatado.valorMax();
        campoPesoMax.setText(conteudoFormatado.textoMax());

        final String modelo = (caixaModeloGuind != null && caixaModeloGuind.getValue() != null && !"TODOS".equalsIgnoreCase(caixaModeloGuind.getValue().trim())) ? caixaModeloGuind.getValue() : null;
        
        Task<List<GuindasteCardDTO>> tarefaDeBusca = new Task<>() {
            @Override
            protected List<GuindasteCardDTO> call() throws Exception {
                return guindDao.listarPorFiltro(listaCodFabric, modelo, compMin, compMax, capacMin, capacMax, pesoMin, pesoMax);
            }
        };

        // se a thread for bem sucedida
        tarefaDeBusca.setOnSucceeded(event -> {
            // a lista é devolvida pronta
            List<GuindasteCardDTO> listaGuindaste = tarefaDeBusca.getValue();
            if (tela != null) {
                tela.atualizarLista(listaGuindaste);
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
        for(Map.Entry<Integer, CheckBox> entrySCB : mapaCheckBoxes.entrySet()){
            CheckBox cb = entrySCB.getValue();
            if(cb.isSelected()){
                cb.setSelected(false);
            }
        }
        caixaModeloGuind.setValue("TODOS");
        campoPesoMax.clear();
        campoPesoMin.clear();
        capacidadeMax.clear();
        capacidadeMin.clear();
        compLancaMax.clear();
        compLancaMin.clear();
        atualizarComboboxModelos();
        buscarGuindastes();
    }
    @FXML
    public void clicarBotaoTelaInicial() {
        ContextoApp.getInstancia().getControladorTelaGuindaste().fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    private void carregarFiltros(){
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);

        Task<DadosFiltros> tarefa = new Task<>() {
            @Override
            protected DadosFiltros call() throws Exception {
                DadosFiltros dados = new DadosFiltros();
                dados.fabricantes = fabricanteDao.listarTodos();
                guindDao.menorCapacMax();
                guindDao.maiorCapacMax();
                guindDao.menorCompLanca();
                guindDao.maiorCompLanca();
                guindDao.menorPeso();
                guindDao.maiorPeso();
                return dados;
            }
        };

        tarefa.setOnSucceeded(event -> {
            DadosFiltros dados = tarefa.getValue();
            exibirOpcoesFabricante(dados.fabricantes);
            atualizarComboboxModelos();
            btnBuscar.setDisable(false);
            btnLimpar.setDisable(false);
        });

        tarefa.setOnFailed(event -> {
            tarefa.getException().printStackTrace();
            btnBuscar.setDisable(false);
            btnLimpar.setDisable(false);
        });

        Thread thread = new Thread(tarefa);
        thread.setDaemon(true);
        thread.start();
    }
    private void exibirOpcoesFabricante(List<FabricanteEntity> listaFabricantes){
        for(FabricanteEntity fabricante : listaFabricantes){
            CheckBox checkbox = new CheckBox(fabricante.getNome());
            checkbox.setWrapText(true);
            checkbox.setMinHeight(Region.USE_PREF_SIZE); // permite que ele cresça para baixo ao quebrar a linha
            checkbox.setWrapText(false);
            Integer codFabricante = fabricante.getCodFabricante();
            vboxCheckboxFabricante.getChildren().add(checkbox);
            mapaCheckBoxes.put(codFabricante, checkbox);
            checkbox.setOnAction(event -> atualizarComboboxModelos());
        }
    }
    private void atualizarComboboxModelos() {
        List<Integer> fabricantesSelecionados = new ArrayList<>();
        
        for (Map.Entry<Integer, CheckBox> entry : mapaCheckBoxes.entrySet()) {
            if (entry.getValue().isSelected()) {
                fabricantesSelecionados.add(entry.getKey());
            }
        }
        
        // os modelos filtrados são requisitados
        List<String> modelosFiltrados = guindDao.listarModelosPorFabricantes(fabricantesSelecionados);
        Iterator<String> iterator = modelosFiltrados.iterator();
        Set<String> set = new HashSet<>();
        while (iterator.hasNext()) {
            String modelos = iterator.next();
            if (!set.add(modelos)) {
                iterator.remove();
            } 
        }
        ObservableList<String> observableModelos = FXCollections.observableArrayList(modelosFiltrados);
        caixaModeloGuind.setItems(observableModelos);
        caixaModeloGuind.getItems().add(0, "TODOS");
        caixaModeloGuind.setValue("TODOS"); // limpa se não tiver nenhum
    }

    @FXML public void clicarBotaoInicio() {
        ContextoApp.getInstancia().getControladorTelaGuindaste().fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML
    public void clicarBotaoVoltar() {
        ContextoApp.getInstancia().getControladorTelaGuindaste().fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml", "layout/TelaGestaoPlanos.fxml");
    }
}


