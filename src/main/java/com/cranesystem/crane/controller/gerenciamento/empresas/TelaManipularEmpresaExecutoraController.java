package com.cranesystem.crane.controller.gerenciamento.empresas;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.CidadeDAO;
import com.cranesystem.crane.dao.EstadoDAO;
import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.entity.CidadeEntity;
import com.cranesystem.crane.entity.EstadoEntity;
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.LogUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.controller.gerenciamento.ITelaManipular;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class TelaManipularEmpresaExecutoraController  implements ITelaManipular{
    @FXML Label tituloTela;
    @FXML Label tituloBarra;

    @FXML private HBox bordaImagem;
    @FXML private TextField campoRazaoSocial;
    @FXML private TextField campoCNPJ;
    @FXML private TextField campoFone;
    @FXML private TextField campoEndereco;
    @FXML private TextField campoEmail;
    @FXML private TextField campoSite;
    @FXML private Button btnAnexar;
    @FXML private Label nomeImagem;
    @FXML Label nomeEmpresa;
    @FXML private ImageView imagemEmpresa;
    @FXML private SearchableComboBox<String> comboboxCidade;
    @FXML private SearchableComboBox<String> comboboxEstado;

    private Map<String, Integer> mapaCidadesReverse = new HashMap<>();
    private Map<String, String> mapaEstadosReverse = new HashMap<>();

    private ExecutorEntity empresaExecutora;
    private ExecutorDAO execDao = new ExecutorDAO();
    private CidadeDAO cidadeDao = new CidadeDAO();
    private EstadoDAO estadoDAO = new EstadoDAO();

    private File arquivoImgSelecionada;

    private String siglaEstadoSelecionada = null;

    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private ImageView icon4;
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
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setTelaManipularAtiva(this);
        preencherCaixaCidades();
        preencherCaixaEstados();
        if(ContextoApp.getInstancia().getEmpresaManipulada() == null){
            criarEmpresaExecutora();
        }
        else{
            editarEmpresaExecutora();
        }
        campoRazaoSocial.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s.&'/\\-()]*$",95));
        campoEndereco.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s.,ºª/\\-()]*$",145));
        campoEmail.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9+_.-]*(@[A-Za-z0-9.-]*)?",95));
        campoSite.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-z0-9:/._?&=%+\\-#]*$",145));
        Platform.runLater(this::setCaixaEstadoListener);
        Platform.runLater(this::setTituloListener);
        Platform.runLater(this::atualizaTitulo);
        Platform.runLater(this::setCNPJlistener);
        Platform.runLater(this::atualizarCampoCNPJ);
        Platform.runLater(this::setFoneListener);
        Platform.runLater(this::atualizarCampoFone);
        Platform.runLater(() -> estadoInicial = capturarEstado());
    }

    private String estadoInicial;

    private String capturarEstado(){
        String cnpj = campoCNPJ.getText() == null ? "" : FormatadorTextoUtils.formatarParaCNPJSimplificado(campoCNPJ.getText());
        String fone = campoFone.getText() == null ? "" : FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFone.getText());
        return String.join("|",
            Objects.toString(campoRazaoSocial.getText(), ""),
            cnpj,
            fone,
            Objects.toString(campoEndereco.getText(), ""),
            Objects.toString(comboboxEstado.getValue(), ""),
            Objects.toString(comboboxCidade.getValue(), ""),
            Objects.toString(campoEmail.getText(), ""),
            Objects.toString(campoSite.getText(), ""),
            arquivoImgSelecionada == null ? "" : arquivoImgSelecionada.getAbsolutePath()
        );
    }

    @Override
    public boolean temAlteracoes(){
        return estadoInicial != null && !estadoInicial.equals(capturarEstado());
    }

    @FXML private Button deletarBotao;
    @FXML private void clicarBotaoDeletar(){
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Empresa",
            "Tem certeza que deseja excluir esta empresa?",
            "Tipo:",
            "Razão Social:",
            "CNPJ:",
            cardEmpresa.getTipoEmpresa(),
            cardEmpresa.getRazaoSocial(),
            FormatadorTextoUtils.formatarParaCNPJ(cardEmpresa.getCnpj()),
            imagemCard
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if (confirmacao) {
            Integer codExec = cardEmpresa.getCod();
            boolean vinculado = execDao.estaVinculadoAPlano(codExec);
            String nomeImag = cardEmpresa.getNomeImag();           
            boolean deletou = execDao.deletar(codExec);
            if (deletou) {
                if (!vinculado) {
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeImag);
                }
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
            }
        }
    }

    public void limparListener(){
        if (FoneWeakListener != null) {
           campoFone.focusedProperty().removeListener(FoneWeakListener);
        }
        this.Fonelistener = null;
        this.FoneWeakListener = null;
        if (CNPJweakListener != null) {
           campoCNPJ.focusedProperty().removeListener(CNPJweakListener);
        }
        this.CNPJlistener = null;
        this.CNPJweakListener = null;
        if (weakListenerC != null) {
           campoRazaoSocial.textProperty().removeListener(weakListenerC);
        }
        this.listenerC = null;
        this.weakListenerC = null;
        if (weakListenerB != null) {
           comboboxEstado.valueProperty().removeListener(weakListenerB);
        }
        this.listenerB = null;
        this.weakListenerB = null;
    }

    private ChangeListener<Boolean> Fonelistener; 
    private WeakChangeListener<Boolean> FoneWeakListener;
    public void setFoneListener() {
        Fonelistener = (obs, oldValue, newValue) -> {
            atualizarCampoFone();
        };
        FoneWeakListener = new WeakChangeListener<>(Fonelistener);
        campoFone.focusedProperty().addListener(FoneWeakListener);
    }
    @FXML private void atualizarCampoFone(){
        if(!campoFone.isFocused()){
            campoFone.setTextFormatter(FormatadorTextoUtils.criarFormatador("[\\d +\\-()]*"));
            campoFone.setText(FormatadorTextoUtils.formatarParaNumeroTelefone(campoFone.getText()));
        }
        else{
            campoFone.setText(FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFone.getText()));              
            campoFone.setTextFormatter(FormatadorTextoUtils.criarFormatador("\\d*",11));
        }
    }

    private ChangeListener<Boolean> CNPJlistener; 
    private WeakChangeListener<Boolean> CNPJweakListener;
    public void setCNPJlistener() {
        CNPJlistener = (obs, oldValue, newValue) -> {
            atualizarCampoCNPJ();
        };
        CNPJweakListener = new WeakChangeListener<>(CNPJlistener);
        campoCNPJ.focusedProperty().addListener(CNPJweakListener);
    }
    @FXML private void atualizarCampoCNPJ(){
        if(!campoCNPJ.isFocused()){
            campoCNPJ.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9./-]*"));
            campoCNPJ.setText(FormatadorTextoUtils.formatarParaCNPJ(campoCNPJ.getText()));
        }
        else{
            campoCNPJ.setText(FormatadorTextoUtils.formatarParaCNPJSimplificado(campoCNPJ.getText()));              
            campoCNPJ.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9]*",14,true));
        }
    }

    private ChangeListener<String> listenerC; 
    private WeakChangeListener<String> weakListenerC;
    public void setTituloListener() {
        listenerC = (obs, oldValue, newValue) -> {
            atualizaTitulo();
        };
        weakListenerC = new WeakChangeListener<>(listenerC);
        campoRazaoSocial.textProperty().addListener(weakListenerC);
    }
    @FXML private void atualizaTitulo(){
        String nome = campoRazaoSocial.getText();
        if(nome != null){
            nomeEmpresa.setText(nome);
        }
    }

    @FXML private void mensagemAoSalvarEditar(){
        if(SQLstate.compareCodigoErroSQL("23505")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Essa empresa já existe!",
                campoRazaoSocial.getText()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);                   
        }
        else if(tituloTela.getText().equals("CRIAR EMPRESA EXECUTORA")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Nova empresa criada!",
                campoRazaoSocial.getText()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
        else{
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Empresa editada!",
                campoRazaoSocial.getText()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);            
        }
    }

    @FXML private void salvarEmpresaExecutora(){   
        if(temCamposVazios()){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha no salvamento!",
                "Preencha todos os campos obrigatórios antes de salvar."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados); 
            return;
        }
        String razaoSocial = campoRazaoSocial.getText();
        String cnpj = FormatadorTextoUtils.formatarParaCNPJSimplificado(campoCNPJ.getText());
        String fone = FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFone.getText());
        String endereco = campoEndereco.getText();
        Integer codCidade = obterCodigoCidadeCombobox();
        String email = campoEmail.getText();
        if (email != null && !email.isBlank() && !FormatadorTextoUtils.emailValido(email)) {
            UIUtils.marcarCampoInvalido(campoEmail);
            AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                "Erro",
                "E-mail inválido!",
                "Informe um e-mail no formato nome@dominio.com.br."
            ));
            return;
        }
        String site = campoSite.getText();
        empresaExecutora.setRazaoSocial(razaoSocial);
        empresaExecutora.setCnpj(cnpj);
        empresaExecutora.setFone(fone);
        empresaExecutora.setEndereco(endereco);
        empresaExecutora.setCodCidade(codCidade != null ? codCidade : 0);
        empresaExecutora.setEmail(email);
        empresaExecutora.setSite(site);

        String nomeImagAnterior = empresaExecutora.getNomeImag();
        String nomeImagNova = null;
        try{
            File arquivoFisico = getArquivoImgSelecionada();
            if (arquivoFisico != null) {
                // o nome da imagem é gerado como um UUID (nome aleatório)
                nomeImagNova = GerenciadorArquivosUtils.copiarImagemComNomeAleatorio(arquivoFisico, GerenciadorArquivosUtils.CAMINHO_EMPRESAS);
                // apenas o nome final é armazenado na entidade
                empresaExecutora.setNomeImag(nomeImagNova); 
            }
            if(tituloTela.getText().equals("CRIAR EMPRESA EXECUTORA")){
                Integer codExec = execDao.salvar(empresaExecutora);
                if(codExec == null){
                    empresaExecutora.setNomeImag(nomeImagAnterior);
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeImagNova);
                    return;
                }
                mensagemAoSalvarEditar();
            }
            else if(tituloTela.getText().equals("EDITAR EMPRESA EXECUTORA")){
                boolean atualizou = execDao.atualizar(empresaExecutora);
                if(!atualizou){
                    empresaExecutora.setNomeImag(nomeImagAnterior);
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeImagNova);
                    return;
                }
                if (nomeImagAnterior != null && !nomeImagAnterior.equals(empresaExecutora.getNomeImag())) {
                    GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeImagAnterior);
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
            empresaExecutora.setNomeImag(nomeImagAnterior);
            GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeImagNova);
            LogUtils.logger().warning("Erro ao salvar empresa executora: " + e);
            ExceptionHandler.setException(e);
        }
    }

    @FXML private void anexarImagemEmpresa(){
        // cria o file chooser, pra buscar arquivos
        File arquivoEscolhido = GerenciadorArquivosUtils.escolherImagem(btnAnexar.getScene().getWindow(), "Selecione a Foto da Empresa");

        // verifica se o usuário escolheu um arquivo ou se ele clicou pra cancelar a ação
        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            this.arquivoImgSelecionada = arquivoEscolhido;
            Image imagemVisual = new Image(arquivoEscolhido.toURI().toString());
            imagemEmpresa.setImage(imagemVisual);
            UIUtils.clipImage(imagemEmpresa, painel);
            nomeImagem.setText(arquivoImgSelecionada.getName());
            UIUtils.alterarEstilo("restaurar", bordaImagem);
        }
    }

    @FXML private StackPane painel;

    private EmpresaCardDTO cardEmpresa;
    private Image imagemCard;
    private void editarEmpresaExecutora(){
        cardEmpresa = ContextoApp.getInstancia().getEmpresaManipulada();
        if (cardEmpresa == null || cardEmpresa.getCod() == null) {
            return;
        }
        empresaExecutora = execDao.buscarPorId(cardEmpresa.getCod());
        if (empresaExecutora == null) {
            return;
        }
        EstadoEntity est = cardEmpresa.getSiglaEstado() != null ? estadoDAO.buscarPorId(cardEmpresa.getSiglaEstado()) : null;
        String nomeEstado = est != null ? est.getNome() : "";

        siglaEstadoSelecionada = cardEmpresa.getSiglaEstado();
        preencherCaixaCidades();
        comboboxCidade.setValue(cardEmpresa.getCidade());
        comboboxEstado.setValue(nomeEstado);
        campoRazaoSocial.setText(empresaExecutora.getRazaoSocial());
        campoCNPJ.setText(empresaExecutora.getCnpj());
        campoFone.setText(empresaExecutora.getFone());
        campoEndereco.setText(empresaExecutora.getEndereco());
        campoEmail.setText(empresaExecutora.getEmail());
        campoSite.setText(empresaExecutora.getSite());

        // pega a imagem específica
        String nomeDaFoto = empresaExecutora.getNomeImag();
        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(GerenciadorArquivosUtils.CAMINHO_EMPRESAS, nomeDaFoto);
        if (arquivoFoto != null) {
            imagemCard = new Image(arquivoFoto.toURI().toString());
            imagemEmpresa.setImage(imagemCard);
            UIUtils.clipImage(imagemEmpresa, painel);
            nomeImagem.setText("Imagem cadastrada");
        } else {
            nomeImagem.setText(nomeDaFoto != null && !nomeDaFoto.isBlank() ? "Imagem cadastrada" : "");
        }

        tituloTela.setText("EDITAR EMPRESA EXECUTORA");
        tituloBarra.setText("EDITAR EMPRESA EXECUTORA");
    }

    private void criarEmpresaExecutora(){
        empresaExecutora = new ExecutorEntity();
        UIUtils.fecharMenu(deletarBotao);
        tituloTela.setText("CRIAR EMPRESA EXECUTORA");
        tituloBarra.setText("CRIAR EMPRESA EXECUTORA");
    }

    private ChangeListener<String> listenerB; 
    private WeakChangeListener<String> weakListenerB;
    public void setCaixaEstadoListener() {
        listenerB = (obs, oldValue, newValue) -> {
            siglaEstadoSelecionada = mapaEstadosReverse.get(newValue);
            preencherCaixaCidades();
        };
        weakListenerB = new WeakChangeListener<>(listenerB);
        comboboxEstado.valueProperty().addListener(weakListenerB);
    }

    private void preencherCaixaEstados(){
        mapaEstadosReverse.clear(); 
        ObservableList<String> lista = FXCollections.observableArrayList();
        List<EstadoEntity> estadosEncontrados = estadoDAO.listarTodos();
        
        for (EstadoEntity estado : estadosEncontrados) {
            lista.add(estado.getNome());
            // guarda o mapa invertido, o nome do estado aponta pra sigla
            mapaEstadosReverse.put(estado.getNome(), estado.getSigla());
        }
        comboboxEstado.setItems(lista);
    }

    private void preencherCaixaCidades(){
        mapaCidadesReverse.clear();
        ObservableList<String> lista = FXCollections.observableArrayList();
        List<CidadeEntity> cidadesEncontradas = cidadeDao.listarTodos();
        for (CidadeEntity cidade : cidadesEncontradas) {
            if(siglaEstadoSelecionada == null || cidade.getSigla().equals(siglaEstadoSelecionada)){
                lista.add(cidade.getNome());
                // guarda o mapa invertido, o nome da cidade aponta pro ID
                mapaCidadesReverse.put(cidade.getNome(), cidade.getCodCidade());
            }
        }
        comboboxCidade.setItems(lista);
    }

    private Integer obterCodigoCidadeCombobox(){
        String cidade = comboboxCidade.getValue();
        return mapaCidadesReverse.get(cidade);
    }

    public File getArquivoImgSelecionada() {
        return this.arquivoImgSelecionada;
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
        arquivoImgSelecionada = null;
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setEmpresaManipulada(null);
    }

    @FXML private boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoRazaoSocial);
        campoVazio |= UIUtils.checarCamposVazios(campoCNPJ);
        campoVazio |= UIUtils.checarCamposVazios(campoFone);
        campoVazio |= UIUtils.checarCamposVazios(campoEndereco);
        campoVazio |= UIUtils.checarCamposVazios(comboboxCidade);
        campoVazio |= UIUtils.checarCamposVazios(comboboxEstado);
        campoVazio |= UIUtils.checarCamposVazios(nomeImagem, bordaImagem);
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
