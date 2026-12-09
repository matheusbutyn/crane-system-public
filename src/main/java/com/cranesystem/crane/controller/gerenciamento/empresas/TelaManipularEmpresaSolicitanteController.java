package com.cranesystem.crane.controller.gerenciamento.empresas;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.controller.gerenciamento.ITelaManipular;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TelaManipularEmpresaSolicitanteController  implements ITelaManipular{
    @FXML Label tituloTela;
    @FXML Label tituloBarra;
    @FXML Label nomeEmpresa;
    @FXML TextField campoNome;

    SolicitanteEntity empresaSolicitante;
    SolicitanteDAO solicDao = new SolicitanteDAO();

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
        if(ContextoApp.getInstancia().getEmpresaManipulada() == null){
            criarEmpresaSolicitante();
        }
        else{
            editarEmpresaSolicitante();
        }
        campoNome.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s.&'/\\-()]*$",95));
        Platform.runLater(this::setTituloListener);
        Platform.runLater(this::atualizaTitulo);
        Platform.runLater(() -> estadoInicial = capturarEstado());
    }

    private String estadoInicial;

    private String capturarEstado(){
        return campoNome.getText() == null ? "" : campoNome.getText();
    }

    @Override
    public boolean temAlteracoes(){
        return estadoInicial != null && !estadoInicial.equals(capturarEstado());
    }

    private ChangeListener<String> listenerB; 
    private WeakChangeListener<String> weakListenerB;
    public void setTituloListener() {
        listenerB = (obs, oldValue, newValue) -> {
            atualizaTitulo();
        };
        weakListenerB = new WeakChangeListener<>(listenerB);
        campoNome.textProperty().addListener(weakListenerB);
    }
    @FXML private void atualizaTitulo(){
        String nome = campoNome.getText();
        if(nome != null){
            nomeEmpresa.setText(nome);
        }
    }

    public void limparListener(){
        if (weakListenerB != null) {
           campoNome.textProperty().removeListener(weakListenerB);
        }
        this.listenerB = null;
        this.weakListenerB = null;
    }

    @FXML private void mensagemAoSalvarEditar(){
        if(SQLstate.compareCodigoErroSQL("23505")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Essa empresa já existe!",
                campoNome.getText()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);                   
        }
        else if(tituloTela.getText().equals("CRIAR EMPRESA SOLICITANTE")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Nova empresa criada!",
                campoNome.getText()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
        else{
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Empresa editada!",
                campoNome.getText()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);            
        }
    }

    @FXML private void salvarEmpresaSolicitante(){
        if(temCamposVazios()){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha no salvamento!",
                "Preencha todos os campos obrigatórios antes de salvar."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados); 
            return;
        }
        try{
            String nome = campoNome.getText();
            empresaSolicitante.setNome(nome);
            if(tituloTela.getText().equals("CRIAR EMPRESA SOLICITANTE")){
                Integer codSolic = solicDao.salvar(empresaSolicitante);
                if(codSolic == null){
                    return;
                }
                mensagemAoSalvarEditar();
            }
            else if(tituloTela.getText().equals("EDITAR EMPRESA SOLICITANTE")){
                boolean atualizou = solicDao.atualizar(empresaSolicitante);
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
                Navegador.trocarTela("gerenciamento/empresas/MenuGerenciarEmpresa.fxml", "gerenciamento/empresas/TelaGerenciarEmpresa.fxml");
            }
        }
        catch(Exception e){
            e.printStackTrace();
            ExceptionHandler.setException(e);
        }
    }

    @FXML private Button deletarBotao;
    @FXML private void clicarBotaoDeletar(){
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Empresa",
            "Tem certeza que deseja excluir esta empresa?",
            "Tipo:",
            "Razão Social:",
            null,
            cardEmpresa.getTipoEmpresa(),
            cardEmpresa.getRazaoSocial(),
            null,
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            boolean deletou = solicDao.deletar(cardEmpresa.getCod());
            if (deletou) {        
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Empresa deletada!",
                    "A empresa foi deletada com sucesso"
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
                fecharTela();
                if(voltarParaPlano){ 
                    textoCarregando();
                }
                else{
                    Navegador.trocarTela("gerenciamento/empresas/MenuGerenciarEmpresa.fxml", "gerenciamento/empresas/TelaGerenciarEmpresa.fxml");
                }
            } else {
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Erro",
                    "Falha na exclusão!",
                    "Erro ao deletar no banco de dados"
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }
        }
    }

    private void criarEmpresaSolicitante(){
        empresaSolicitante = new SolicitanteEntity();
        UIUtils.fecharMenu(deletarBotao);
        tituloTela.setText("CRIAR EMPRESA SOLICITANTE");
        tituloBarra.setText("CRIAR EMPRESA SOLICITANTE");
    }

    private EmpresaCardDTO cardEmpresa;
    private void editarEmpresaSolicitante(){
        cardEmpresa = ContextoApp.getInstancia().getEmpresaManipulada();
        if (cardEmpresa == null || cardEmpresa.getCod() == null) {
            return;
        }
        empresaSolicitante = solicDao.buscarPorId(cardEmpresa.getCod());
        if (empresaSolicitante == null) {
            return;
        }
        campoNome.setText(empresaSolicitante.getNome());
        tituloTela.setText("EDITAR EMPRESA SOLICITANTE");
        tituloBarra.setText("EDITAR EMPRESA SOLICITANTE");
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
            Navegador.trocarTela("gerenciamento/empresas/MenuGerenciarEmpresa.fxml", "gerenciamento/empresas/TelaGerenciarEmpresa.fxml");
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
                Navegador.trocarTela("gerenciamento/empresas/MenuGerenciarEmpresa.fxml", "gerenciamento/empresas/TelaGerenciarEmpresa.fxml");
            }
        }
    }
    
    private void fecharTela(){
        limparListener();
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setEmpresaManipulada(null);
    }

    @FXML private boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoNome);
        return campoVazio;
    }

    public void textoCarregando(){
        nomeEmpresa.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
        });
        pause.play();
    }
}
