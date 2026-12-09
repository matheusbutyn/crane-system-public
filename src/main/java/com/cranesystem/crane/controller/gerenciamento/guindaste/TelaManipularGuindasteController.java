package com.cranesystem.crane.controller.gerenciamento.guindaste;

import java.io.File;
import java.util.List;
import java.util.Map;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.gerenciamento.guindaste.abas.AbaDadosPrincipaisController;
import com.cranesystem.crane.controller.gerenciamento.guindaste.abas.AbaDescricoesAdicionaisController;
import com.cranesystem.crane.controller.gerenciamento.guindaste.abas.AbaEquipamentosVinculadosController;
import com.cranesystem.crane.controller.gerenciamento.guindaste.abas.AbaTabelasDeCargaController;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.TabelaCargaDAO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.TabelaCargaEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.LogUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.controller.gerenciamento.ITelaManipular;

import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;

public class TelaManipularGuindasteController implements ITelaManipular{
    @FXML private Label tituloBarra;
    @FXML private Label tituloTela;
    @FXML private AbaDadosPrincipaisController dadosPrincipaisController;
    @FXML private AbaDescricoesAdicionaisController descAdicionaisController;
    @FXML private AbaTabelasDeCargaController tabelasDeCargaController;
    @FXML private AbaEquipamentosVinculadosController equipVinculadosController;
    @FXML private Label nomeGuindaste;
    @FXML private TabPane tabPaneGuia;
    @FXML private Tab dadosPrincipaisTab;
    @FXML private Tab tabelasDeCargaTab;

    private GuindasteEntity guindaste;
    private GuindasteDAO guindDao = new GuindasteDAO();
    private TabelaCargaDAO tabDao = new TabelaCargaDAO();

    private boolean carregandoGuindaste = false;

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private VBox main;

    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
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
        if(ContextoApp.getInstancia().getGuindasteManipulado() == null){
            criarGuindaste();
            estadoInicial = capturarEstado();
        }
        else{
            carregarGuindasteAsync();
        }
        setTituloListener();
        planoRedirecionadoCriarNovaTabelaDeCarga();
    }

    private String estadoInicial;

    private String capturarEstado(){
        return String.join("||",
            dadosPrincipaisController.capturarEstado(),
            descAdicionaisController.capturarEstado(),
            tabelasDeCargaController.capturarEstado(),
            equipVinculadosController.capturarEstado()
        );
    }

    @Override
    public boolean temAlteracoes(){
        return !carregandoGuindaste && estadoInicial != null && !estadoInicial.equals(capturarEstado());
    }

    private GuindasteCardDTO cardGuindaste;
    private void carregarGuindasteAsync(){
        cardGuindaste = ContextoApp.getInstancia().getGuindasteManipulado();

        if(cardGuindaste == null){
            return;
        }

        carregandoGuindaste = true;

        tituloTela.setText("EDITAR GUINDASTE");
        tituloBarra.setText("EDITAR GUINDASTE");
        nomeGuindaste.setText("Carregando...");

        Task<GuindasteEntity> task = new Task<>() {
            @Override
            protected GuindasteEntity call(){
                return guindDao.buscarPorId(cardGuindaste.getCodGuind());
            }
        };

        task.setOnSucceeded(event -> {
            guindaste = task.getValue();
            carregandoGuindaste = false;
            if(guindaste == null){
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Erro",
                    "Falha ao carregar o guindaste!",
                    "O guindaste não foi encontrado no banco de dados."
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                return;
            }
            carregarDadosNasAbas();
            atualizaTitulo();
            estadoInicial = capturarEstado();
        });

        task.setOnFailed(event -> {
            carregandoGuindaste = false;
            if(task.getException() != null){
                task.getException().printStackTrace();
            }
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha ao carregar o guindaste!",
                "Não foi possível buscar os dados no banco de dados."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        });

        Thread thread = new Thread(task, "carregar-guindaste");
        thread.setDaemon(true);
        thread.start();
    }

    private void carregarDadosNasAbas(){
        dadosPrincipaisController.carregarGuindaste(guindaste);
        descAdicionaisController.carregarGuindaste(guindaste);
        equipVinculadosController.setGuindaste(guindaste);
    }

    private ChangeListener<String> listenerB; 
    private WeakChangeListener<String> weakListenerB;

    public void setTituloListener() {
        if(listenerB != null){
            return;
        }
        listenerB = (obs, oldValue, newValue) -> {
            atualizaTitulo();
        };
        weakListenerB = new WeakChangeListener<>(listenerB);
        dadosPrincipaisController.getModeloGuindaste().textProperty().addListener(weakListenerB);
    }

    public void limparListener(){
        if (weakListenerB != null) {
            dadosPrincipaisController.getModeloGuindaste().textProperty().removeListener(weakListenerB);
        }

        this.listenerB = null;
        this.weakListenerB = null;
    }

    @FXML private void atualizaTitulo(){
        String modeloString = dadosPrincipaisController.getModeloGuindaste().getText();
        if(modeloString != null){
            nomeGuindaste.setText(modeloString);
        }
    }

    @FXML private void planoRedirecionadoCriarNovaTabelaDeCarga(){
        if(ContextoApp.getInstancia().getEditarTabelaDeCarga()){
            ContextoApp.getInstancia().setEditarTabelaDeCarga(false);
            tabPaneGuia.getSelectionModel().select(tabelasDeCargaTab);
            tabelasDeCargaController.criarNovaTabela();
        }
    }

    @FXML private void mensagemAoSalvarEditar(){
        if(SQLstate.compareCodigoErroSQL("23505")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Esse guindaste já existe!",
                guindaste.getModelo()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);                   
        }
        else if(tituloTela.getText().equals("CRIAR GUINDASTE")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Novo guindaste criado!",
                guindaste.getModelo()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
        else{
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Guindaste editado!",
                guindaste.getModelo()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
    }

    @FXML private void salvarGuindaste(){
        if(carregandoGuindaste){
            return;
        }

        dadosPrincipaisTab.setOnSelectionChanged(null);

        if(dadosPrincipaisController.temCamposVazios()){
            tabPaneGuia.getStyleClass().remove("guia_null");
            tabPaneGuia.getStyleClass().add("guia_null");
            tabPaneGuia.applyCss();
            tabPaneGuia.layout();

            dadosPrincipaisTab.setOnSelectionChanged(event ->{
                event.consume();

                if(!dadosPrincipaisController.temCamposVazios()){
                    tabPaneGuia.getStyleClass().remove("guia_null");
                    tabPaneGuia.applyCss();
                    tabPaneGuia.layout();
                    dadosPrincipaisTab.setOnSelectionChanged(null);
                }
            });

            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha no salvamento!",
                "Preencha todos os campos obrigatórios antes de salvar."
            );

            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados); 
            return;
        }

        String nomeImagAnterior = guindaste != null ? guindaste.getNomeImag() : null;
        String nomeImagNova = null;
        try{
            guindaste = dadosPrincipaisController.extrairDados();
            guindaste.setDescAdic(descAdicionaisController.extrairDados());
            guindaste.setEquipamentos(equipVinculadosController.extrairDados());

            File arquivoFisico = dadosPrincipaisController.getArquivoImgSelecionada();
            nomeImagAnterior = guindaste.getNomeImag();

            if (arquivoFisico != null) {
                // o nome da imagem é gerado como um UUID (nome aleatório)
                nomeImagNova = GerenciadorArquivosUtils.copiarImagemComNomeAleatorio(
                    arquivoFisico,
                    GerenciadorArquivosUtils.CAMINHO_GUINDASTES
                );

                // apenas o nome final é armazenado na entidade
                guindaste.setNomeImag(nomeImagNova); 
            }

            if(tituloTela.getText().equals("CRIAR GUINDASTE")){
                Integer codGuind = guindDao.salvar(guindaste);
                if(codGuind == null){
                    guindaste.setNomeImag(nomeImagAnterior);
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeImagNova);
                    return;
                }
                guindaste.setCodGuind(codGuind);
                mensagemAoSalvarEditar();

            }
            else if(tituloTela.getText().equals("EDITAR GUINDASTE")){
                boolean atualizou = guindDao.atualizar(guindaste);
                if(!atualizou){
                    guindaste.setNomeImag(nomeImagAnterior);
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeImagNova);
                    return;
                }
                if (nomeImagAnterior != null && !nomeImagAnterior.equals(guindaste.getNomeImag())) {
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeImagAnterior);
                }
                mensagemAoSalvarEditar();
            }

            // apaga as tabelas que o usuário jogou na lixeira
            for (TabelaCargaEntity tabExcluida : tabelasDeCargaController.getListaExclusao()) {
                if (tabExcluida.getCodTabCar() != null) {
                    if (tabDao.deletar(tabExcluida.getCodTabCar())) {
                        GerenciadorArquivosUtils.apagarImagemSilenciosamente(
                            GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                            tabExcluida.getNomeImag()
                        );
                    }
                }
            }

            // salva ou atualiza as tabelas que ficaram na tela
            for (Map<String, Object> pacote : tabelasDeCargaController.extrairTabelasDaTela()) {

                TabelaCargaEntity tabela = (TabelaCargaEntity) pacote.get("entidade");
                File arquivo = (File) pacote.get("arquivo");

                // as tabelas de carga estarão relacionadas com o guindaste salvo
                if(arquivo == null){
                    if (tabela.getCodTabCar() != null && tabDao.deletar(tabela.getCodTabCar())) {
                        GerenciadorArquivosUtils.apagarImagemSilenciosamente(
                            GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                            tabela.getNomeImag()
                        );
                    }
                }
                else{
                    tabela.setCodGuind(guindaste.getCodGuind());

                    if (tabela.getCodTabCar() == null) {
                        // se é uma tabela nova, copia o arquivo físico para a pasta
                        String nomeGerado = GerenciadorArquivosUtils.copiarImagemComNomeAleatorio(
                            arquivo,
                            GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA
                        );

                        tabela.setNomeImag(nomeGerado);

                        // o DAO insere a tabela nova; se falhar, desfaz o arquivo copiado
                        if (tabDao.salvar(tabela) == null) {
                            GerenciadorArquivosUtils.apagarImagemSilenciosamente(
                                GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                                nomeGerado
                            );
                        }

                    } else {
                        String nomeAnteriorTab = tabela.getNomeImag();
                        String nomeGerado = null;
                        // se a tabela já existia, a foto ou a descrição pode ter mudado
                        if (arquivo != null && !arquivo.getName().equals(nomeAnteriorTab)) {
                            nomeGerado = GerenciadorArquivosUtils.copiarImagemComNomeAleatorio(
                                arquivo,
                                GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA
                            );
                            tabela.setNomeImag(nomeGerado);
                        }

                        // o DAO atualiza a tabela de carga com as novas informações
                        if (tabDao.atualizar(tabela)) {
                            if (nomeGerado != null && nomeAnteriorTab != null && !nomeAnteriorTab.equals(nomeGerado)) {
                                GerenciadorArquivosUtils.apagarImagemSilenciosamente(
                                    GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                                    nomeAnteriorTab
                                );
                            }
                        } else if (nomeGerado != null) {
                            tabela.setNomeImag(nomeAnteriorTab);
                            GerenciadorArquivosUtils.apagarImagemSilenciosamente(
                                GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                                nomeGerado
                            );
                        }
                    }
                }
            }
            boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
            fecharTela();
            if(voltarParaPlano){
                textoCarregando();
            }
            else{
                Navegador.trocarTela(
                    "gerenciamento/guindaste/MenuGerenciarGuindaste.fxml",
                    "gerenciamento/guindaste/TelaGerenciarGuindaste.fxml"
                );
            }
        }
        catch(Exception e){
            if (guindaste != null) {
                guindaste.setNomeImag(nomeImagAnterior);
            }
            GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeImagNova);
            LogUtils.logger().warning("Erro ao salvar guindaste: " + e);
            ExceptionHandler.setException(e);
        }
    }
    public Image getImagem(){
        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(
            GerenciadorArquivosUtils.CAMINHO_GUINDASTES,
            cardGuindaste != null ? cardGuindaste.getNomeImag() : null
        );
        if (arquivoFoto != null) {
            return new Image(arquivoFoto.toURI().toString());
        }
        return null;
    }

    @FXML private Button deletarBotao;
    @FXML private void clicarBotaoDeletar(){
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Guindaste",
            "Tem certeza que deseja excluir este guindaste?",
            "Modelo:",
            "Fabricante:",
            "Capacidade:",
            cardGuindaste.getModelo(),
            cardGuindaste.getFabricante(),
            (ConversorNumericoUtils.formatarDoubleParaBr(cardGuindaste.getCapacMax())+"kg a "+ConversorNumericoUtils.formatarDoubleParaBr(cardGuindaste.getAlturaCapacMax())+" m"),
            getImagem()
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if (confirmacao) {
            Integer codGuind = cardGuindaste.getCodGuind();
            boolean vinculado = guindDao.estaVinculadoAPlano(codGuind);
            String nomeImag = cardGuindaste.getNomeImag();
            List<TabelaCargaEntity> tabelasVinculadas = !vinculado ? tabDao.buscarTabelasPorGuindasteId(codGuind) : List.of();
            boolean deletou = guindDao.deletar(codGuind);
            if (deletou) {
                // exclusão das imagens na pasta apenas quando houve deleção física (não vinculado a plano)
                if (!vinculado) {
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeImag);
                    if (tabelasVinculadas != null) {
                        for (TabelaCargaEntity tab : tabelasVinculadas) {
                            GerenciadorArquivosUtils.apagarImagemSilenciosamente(
                                GerenciadorArquivosUtils.CAMINHO_TABELAS_DE_CARGA,
                                tab.getNomeImag()
                            );
                        }
                    }
                }
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Guindaste deletado!",
                    "O guindaste foi deletado com sucesso"
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
                fecharTela();
                if(voltarParaPlano){ 
                    textoCarregando();
                }
                else{
                    Navegador.trocarTela("gerenciamento/guindaste/MenuGerenciarGuindaste.fxml","gerenciamento/guindaste/TelaGerenciarGuindaste.fxml");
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

    private void criarGuindaste(){
        guindaste = new GuindasteEntity();
        UIUtils.fecharMenu(deletarBotao);
        tituloTela.setText("CRIAR GUINDASTE");
        tituloBarra.setText("CRIAR GUINDASTE");

        dadosPrincipaisController.carregarGuindaste(guindaste);
        descAdicionaisController.carregarGuindaste(guindaste);
        equipVinculadosController.setGuindaste(guindaste);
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
            Navegador.trocarTela("gerenciamento/guindaste/MenuGerenciarGuindaste.fxml","gerenciamento/guindaste/TelaGerenciarGuindaste.fxml");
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
                Navegador.trocarTela("gerenciamento/guindaste/MenuGerenciarGuindaste.fxml","gerenciamento/guindaste/TelaGerenciarGuindaste.fxml");
            }
        }
    }
    
    public void fecharTela(){
        limparListener();

        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setGuindasteManipulado(null);
    }
    
    public void textoCarregando(){
        nomeGuindaste.setText("Carregando...");

        PauseTransition pause = new PauseTransition(Duration.millis(50));

        pause.setOnFinished(event -> {
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
        });

        pause.play();
    }
}
