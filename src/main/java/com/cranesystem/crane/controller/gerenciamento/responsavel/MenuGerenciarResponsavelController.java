package com.cranesystem.crane.controller.gerenciamento.responsavel;

import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.dao.EngenheiroDAO;
import com.cranesystem.crane.dao.RiggerDAO;
import com.cranesystem.crane.dto.ResponsavelCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuGerenciarResponsavelController {
    private RiggerDAO riggerDao = new RiggerDAO();
    private EngenheiroDAO engenheiroDao = new EngenheiroDAO();

    @FXML private VBox caixaTipo;

    @FXML private Group iconeTipo;
    @FXML private Group iconeRegistro;
    @FXML private Group iconeNome;

    @FXML private TextField campoRegistro;
    @FXML private TextField campoNome;

    @FXML private Button btnBuscar;
    @FXML private Button btnLimpar;
    @FXML private Button btnFiltroTipoTodos;
    @FXML private Button btnFiltroTipoRigger;
    @FXML private Button btnFiltroTipoEngenheiro;

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private ImageView icon4;
    @FXML private ImageView icon5;
    @FXML private VBox main;
        

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
            UIUtils.inverterCor(icon4, true);
            UIUtils.inverterCor(icon5, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        Platform.runLater(this::limparFiltros);
        campoNome.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ\\s]*$",95));
        campoRegistro.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9./\\- ]*",18, true));
    }

    @FXML private void clicarFiltroTipo() {UIUtils.alternarMenu(caixaTipo,iconeTipo);}
    @FXML private void clicarFiltroRegistro() {UIUtils.alternarMenu(campoRegistro,iconeRegistro);}
    @FXML private void clicarFiltroNome() {UIUtils.alternarMenu(campoNome,iconeNome);}

    @FXML private void clicarBotaoInicio() {
        ContextoApp.getInstancia().getControladorTelaResponsavel().fecharTela();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML private void clicarBotaoVoltar() {
        ContextoApp.getInstancia().getControladorTelaResponsavel().fecharTela();
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml", "layout/TelaGestaoPlanos.fxml");
    }
    
    boolean filtrarPorRigger = true;
    boolean filtrarPorEngenheiro = true;
    @FXML private void clicarFiltroTipoTodos(){
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoRigger);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoEngenheiro);
        filtrarPorRigger = true;
        filtrarPorEngenheiro = true;
        buscarResponsavel();
    }
    @FXML private void clicarFiltroTipoRigger(){
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoRigger);        
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoEngenheiro);
        filtrarPorRigger = true;
        filtrarPorEngenheiro = false;
        buscarResponsavel();
    }
    @FXML private void clicarFiltroTipoEngenheiro(){
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoTodos);
        UIUtils.alterarEstilo("filtro_selecionavel",btnFiltroTipoRigger);
        UIUtils.alterarEstilo("filtro_selecionavel_selecionado",btnFiltroTipoEngenheiro);  
        filtrarPorRigger = false;
        filtrarPorEngenheiro = true;    
        buscarResponsavel();    
    }

    @FXML private void buscarResponsavel(){
        TelaGerenciarResponsavelController tela = ContextoApp.getInstancia().getControladorTelaResponsavel();
        tela.informarBusca("BUSCANDO");
        btnBuscar.setDisable(true);
        btnLimpar.setDisable(true);
        
        Task<List<ResponsavelCardDTO>> tarefaDeBusca = new Task<>() {
            @Override
            protected List<ResponsavelCardDTO> call() throws Exception {
                if(filtrarPorRigger && filtrarPorEngenheiro){
                    List<ResponsavelCardDTO> riggerList = riggerDao.listarPorFiltro(campoNome.getText(),campoRegistro.getText());
                    List<ResponsavelCardDTO> engenheiroList = engenheiroDao.listarPorFiltro(campoNome.getText(),campoRegistro.getText());
                    List<ResponsavelCardDTO> listaFinal = new ArrayList<>(riggerList.size() + engenheiroList.size());
                    listaFinal.addAll(riggerList);
                    listaFinal.addAll(engenheiroList);
                    return listaFinal;
                }
                else if(filtrarPorRigger){
                    return riggerDao.listarPorFiltro(campoNome.getText(),campoRegistro.getText());
                }
                else{
                    return engenheiroDao.listarPorFiltro(campoNome.getText(),campoRegistro.getText());                
                }
            }
        };

        // se a thread for bem sucedida
        tarefaDeBusca.setOnSucceeded(event -> {
            // a lista é devolvida pronta
            List<ResponsavelCardDTO> listaResponsaveis = tarefaDeBusca.getValue();
            if (tela != null) {
                tela.atualizarLista(listaResponsaveis);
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
        clicarFiltroTipoTodos();
        campoRegistro.clear();
        campoNome.clear();
        buscarResponsavel();
    }
}
