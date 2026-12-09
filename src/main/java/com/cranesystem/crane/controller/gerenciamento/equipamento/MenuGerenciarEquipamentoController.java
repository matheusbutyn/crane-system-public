package com.cranesystem.crane.controller.gerenciamento.equipamento;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.controlsfx.control.SearchableComboBox;
import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.TipoEquipamentoDAO;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.TipoEquipamentoEntity;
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
import javafx.scene.layout.VBox;

public class MenuGerenciarEquipamentoController {
    private class DadosFiltros {
        List<TipoEquipamentoEntity> tipos;
        List<GuindasteEntity> guindastes;
    }

    @FXML private VBox vboxCheckboxTipo;
    @FXML private HBox caixasDePeso;
    @FXML private SearchableComboBox<String> caixaGuindAssociado;
    @FXML private Group iconeTipo;
    @FXML private Group iconePeso;
    @FXML private Group iconeGuindAssociado;
    @FXML private ImageView flechaTipo;
    @FXML private ImageView flechaPeso;
    @FXML private ImageView flechaGuindAssociado;
    @FXML private Button btnBuscar;
    @FXML private Button btnLimpar;
    @FXML private TextField campoPesoMin;
    @FXML private TextField campoPesoMax;
    @FXML private Button btnFiltroPeso;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private VBox main;

    private Map<Integer, CheckBox> mapaCheckBoxes = new HashMap<>();
    private Map<Integer, String> mapaGuindastes = new HashMap<>();
    private EquipamentoDAO equipDao = new EquipamentoDAO();
    private TipoEquipamentoDAO tipoDao = new TipoEquipamentoDAO();
    private GuindasteDAO guindDao = new GuindasteDAO();

    

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
            UIUtils.inverterCor(flechaTipo, true);
            UIUtils.inverterCor(flechaPeso, true);
            UIUtils.inverterCor(flechaGuindAssociado, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        // campo peso só aceita numeros, ponto e virgula
        campoPesoMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2));
        campoPesoMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2));
        flechaTipo.setImage(CacheImagensUtils.FLECHA);
        flechaPeso.setImage(CacheImagensUtils.FLECHA);
        flechaGuindAssociado.setImage(CacheImagensUtils.FLECHA);
        Platform.runLater(this::clicarFiltroTipo);
        Platform.runLater(this::carregarFiltros);
        Platform.runLater(this::limparFiltros);
        Platform.runLater(this::buscarEquipamentos);
        Platform.runLater(this::alterarUnidadePeso);
    }

    @FXML private void clicarFiltroTipo() {UIUtils.alternarMenu(vboxCheckboxTipo,iconeTipo);}
    @FXML private void clicarFiltroPeso() {UIUtils.alternarMenu(caixasDePeso,iconePeso);}
    @FXML private void clicarFiltroGuindasteAssociado() {UIUtils.alternarMenu(caixaGuindAssociado,iconeGuindAssociado);}
    @FXML private void clicarBotaoInicio() {
        ContextoApp.getInstancia().getControladorTelaEquipamento().fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML private void clicarBotaoVoltar() {
        ContextoApp.getInstancia().getControladorTelaEquipamento().fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml", "layout/TelaGestaoPlanos.fxml");
    }
    
    private boolean pesoEmToneladas = true;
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

    @FXML private void buscarEquipamentos(){
        TelaGerenciarEquipamentoController tela = ContextoApp.getInstancia().getControladorTelaEquipamento();
        tela.informarBusca("BUSCANDO");
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);
        
        List<Integer> listaCodTipos = new ArrayList<>();
        for(Map.Entry<Integer, CheckBox> entryCB : mapaCheckBoxes.entrySet()){
            Integer codTipo = entryCB.getKey();
            CheckBox cb = entryCB.getValue();
            if(cb.isSelected()){
                listaCodTipos.add(codTipo);
            }
        }

        BundleFiltroMinMax conteudoFormatado;

        conteudoFormatado = ConversorNumericoUtils.FormatarMinMaxFiltro(campoPesoMin, campoPesoMax, pesoEmToneladas);
        double pesoMin = conteudoFormatado.valorMin();
        campoPesoMin.setText(conteudoFormatado.textoMin());
        double pesoMax = conteudoFormatado.valorMax();
        campoPesoMax.setText(conteudoFormatado.textoMax());
        
        Task<List<EquipamentoCardDTO>> tarefaDeBusca = new Task<>() {
            @Override
            protected List<EquipamentoCardDTO> call() throws Exception {
                List<Integer> codGuindAssociado = new ArrayList<>(){};  
                List<EquipamentoCardDTO> equipList = equipDao.listarPorFiltro(listaCodTipos, pesoMin, pesoMax, null);
                if(caixaGuindAssociado.getValue()!=null && !"TODOS".equals(caixaGuindAssociado.getValue())){
                    GuindasteDAO guinDao = new GuindasteDAO();
                    Integer codGuind = guinDao.buscarIdPorModelo(caixaGuindAssociado.getValue());
                    if(codGuind != null){
                        codGuindAssociado.add(codGuind);
                        equipList = new ArrayList<>();
                    }
                }
                Set<EquipamentoCardDTO> set = new HashSet<>();
                for(Integer valor : codGuindAssociado){
                    equipList.addAll(equipDao.listarPorFiltro(listaCodTipos, pesoMin, pesoMax, valor));
                }
                Iterator<EquipamentoCardDTO> equipListIterator =  equipList.iterator();
                while (equipListIterator.hasNext()) {
                    EquipamentoCardDTO equip = equipListIterator.next();
                    if(!set.add(equip)){
                        equipListIterator.remove();
                    }
                }                                                              
                return equipList;
            }
        };

        // se a thread for bem sucedida
        tarefaDeBusca.setOnSucceeded(event -> {
            // a lista é devolvida pronta
            List<EquipamentoCardDTO> listaEquipamentos = tarefaDeBusca.getValue();
            if (tela != null) {
                tela.atualizarLista(listaEquipamentos);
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
        campoPesoMax.clear();
        campoPesoMin.clear();
        caixaGuindAssociado.setValue("TODOS");
        buscarEquipamentos();
    }

    private void carregarFiltros() {
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);

        Task<DadosFiltros> tarefa = new Task<>() {
            @Override
            protected DadosFiltros call() throws Exception {
                DadosFiltros dados = new DadosFiltros();
                dados.tipos = tipoDao.listarTodos();
                equipDao.menorPeso();
                equipDao.maiorPeso();
                dados.guindastes = guindDao.listarCaixaFiltro();
                return dados;
            }
        };

        tarefa.setOnSucceeded(event -> {
            DadosFiltros dados = tarefa.getValue();
            preencherTipos(dados.tipos);            
            preencherGuindastes(dados.guindastes);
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
    private void preencherTipos(List<TipoEquipamentoEntity> listaTipos) {
        vboxCheckboxTipo.getChildren().clear();
        mapaCheckBoxes.clear();
        for (TipoEquipamentoEntity tipoEq : listaTipos) {
            CheckBox checkbox = new CheckBox(tipoEq.getDescricao());
            checkbox.setWrapText(false);
            vboxCheckboxTipo.getChildren().add(checkbox);
            mapaCheckBoxes.put(tipoEq.getCodTipoEq(), checkbox);
        }
    }

    private void preencherGuindastes(List<GuindasteEntity> guindEncontrados) {
        mapaGuindastes.clear();
        ObservableList<String> lista = FXCollections.observableArrayList();
        lista.add("TODOS");
        mapaGuindastes.put(0, "TODOS");
        for (GuindasteEntity guind : guindEncontrados) {
            lista.add(guind.getModelo());
            mapaGuindastes.put(guind.getCodGuind(), guind.getModelo());
        }
        Iterator<String> iterator = lista.iterator();
        Set<String> set = new HashSet<>();
        while (iterator.hasNext()) {
            String modelos = iterator.next();
            if (!set.add(modelos)) {
                iterator.remove();
            } 
        }
        caixaGuindAssociado.setItems(lista);
        caixaGuindAssociado.setValue("TODOS");
    }
}
