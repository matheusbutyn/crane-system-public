package com.cranesystem.crane.controller.gerenciamento.responsavel;

import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.EngenheiroDAO;
import com.cranesystem.crane.dao.RiggerDAO;
import com.cranesystem.crane.dto.ResponsavelCardDTO;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.LogUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.controller.gerenciamento.ITelaManipular;

import java.io.File;
import java.util.Objects;
import javafx.beans.value.ChangeListener;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.WeakChangeListener;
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

public class TelaManipularResponsavelController  implements ITelaManipular{
    @FXML Label tituloTela;
    @FXML Label tituloBarra;
    @FXML Label nomeResponsavelTitulo;
    @FXML TextField campoNome;
    @FXML TextField campoRegistro;
    @FXML TextField campoFoneRigger;
    @FXML TextField campoEmailRigger;
    @FXML HBox caixaDeInformacoesParaRigger;
    @FXML private HBox bordaImagem;
    @FXML private Label nomeAssinatura;
    @FXML private Button btnAnexar;
    @FXML private ImageView icon4;
    @FXML private ImageView imagemAssinatura;
    @FXML private StackPane painel;
    
    private File arquivoImgSelecionada;

    RiggerEntity rigger;
    EngenheiroEntity engenheiro;

    RiggerDAO riggerDao = new RiggerDAO();
    EngenheiroDAO engenheiroDao = new EngenheiroDAO();
    
    boolean isRigger = ContextoApp.getInstancia().getTipoResponsavelManipulado() == ContextoApp.TipoDoResponsavel.RIGGER;
    boolean isEngenheiro = ContextoApp.getInstancia().getTipoResponsavelManipulado() == ContextoApp.TipoDoResponsavel.ENGENHEIRO;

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
        String nomeString = campoNome.getText();
        if(nomeString != null){
            nomeResponsavelTitulo.setText(nomeString);
        }
    }

    private ChangeListener<Boolean> listenerC; 
    private WeakChangeListener<Boolean> weakListenerC;
    public void setFoneListener() {
        listenerC = (obs, oldValue, newValue) -> {
            atualizarCampoFone();
        };
        weakListenerC = new WeakChangeListener<>(listenerC);
        campoFoneRigger.focusedProperty().addListener(weakListenerC);
    }
    @FXML private void atualizarCampoFone(){
        if(!campoFoneRigger.isFocused()){
            campoFoneRigger.setTextFormatter(FormatadorTextoUtils.criarFormatador("[\\d +\\-()]*"));
            campoFoneRigger.setText(FormatadorTextoUtils.formatarParaNumeroTelefone(campoFoneRigger.getText()));
        }
        else{
            campoFoneRigger.setText(FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFoneRigger.getText()));              
            campoFoneRigger.setTextFormatter(FormatadorTextoUtils.criarFormatador("\\d*",11));
        }
    }
    public void limparListener(){
        if (weakListenerB != null) {
           campoNome.textProperty().removeListener(weakListenerB);
        }
        this.listenerB = null;
        this.weakListenerB = null;
        if (weakListenerC != null) {
           campoFoneRigger.focusedProperty().removeListener(weakListenerC);
        }
        this.listenerC = null;
        this.weakListenerC = null;
    }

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
            UIUtils.inverterCor(icon4, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        
        ContextoApp.getInstancia().setTelaManipularAtiva(this);
        if(ContextoApp.getInstancia().getResponsavelManipulado() == null){        
            criarResponsavel();
        }
        else{
            editarResponsavel();
        }
        campoNome.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ\\s.\\-']*$",95));
        campoRegistro.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9./\\- ]*",18,true));
        campoEmailRigger.setTextFormatter(FormatadorTextoUtils.criarFormatador("[A-Za-z0-9+_.-]*(@[A-Za-z0-9.-]*)?",145));
        Platform.runLater(this::setTituloListener);
        Platform.runLater(this::atualizaTitulo);
        Platform.runLater(() -> estadoInicial = capturarEstado());
    }

    private String estadoInicial;

    /** Resumo dos dados editáveis da tela, usado para saber se o usuário alterou algo. */
    private String capturarEstado(){
        String fone = campoFoneRigger.getText() == null ? "" : FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFoneRigger.getText());
        return String.join("|",
            Objects.toString(campoNome.getText(), ""),
            Objects.toString(campoRegistro.getText(), ""),
            fone,
            Objects.toString(campoEmailRigger.getText(), ""),
            arquivoImgSelecionada == null ? "" : arquivoImgSelecionada.getAbsolutePath()
        );
    }

    @Override
    public boolean temAlteracoes(){
        return estadoInicial != null && !estadoInicial.equals(capturarEstado());
    }

    @FXML private boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoNome);
        campoVazio |= UIUtils.checarCamposVazios(campoRegistro);
        if(isRigger){  
            campoVazio |= UIUtils.checarCamposVazios(campoFoneRigger);
            campoVazio |= UIUtils.checarCamposVazios(campoEmailRigger);
        }
        return campoVazio;
    }

    @FXML private void mensagemAoSalvarEditarRigger(){
        if(SQLstate.compareCodigoErroSQL("23505")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Esse rigger já existe!",
                rigger.getNome()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);                   
        }
        else if(tituloTela.getText().equals("CRIAR RESPONSÁVEL")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Novo rigger criado!",
                rigger.getNome()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
        else{
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Rigger editado!",
                rigger.getNome()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
    }

    @FXML private void mensagemAoSalvarEditarEngenheiro(){
        if(SQLstate.compareCodigoErroSQL("23505")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Esse engenheiro já existe!",
                engenheiro.getNome()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);                   
        }
        else if(tituloTela.getText().equals("CRIAR RESPONSÁVEL")){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Novo engenheiro criado!",
                engenheiro.getNome()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
        else{
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Sucesso",
                "Engenheiro editado!",
                engenheiro.getNome()
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
        }
    }


    @FXML private void salvarResponsavel(){
        if(temCamposVazios()){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha no salvamento!",
                "Preencha todos os campos obrigatórios antes de salvar."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);      
            return;   
        }
        String nome = campoNome.getText();
        String registro = campoRegistro.getText();
        if(isRigger && !FormatadorTextoUtils.emailValido(campoEmailRigger.getText())){
            UIUtils.marcarCampoInvalido(campoEmailRigger);
            AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                "Erro",
                "E-mail inválido!",
                "Informe um e-mail no formato nome@dominio.com.br."
            ));
            return;
        }
        if(isRigger){
            String fone = FormatadorTextoUtils.formatarParaNumeroTelefoneSimplificado(campoFoneRigger.getText());
            String email = campoEmailRigger.getText();
            rigger.setNome(nome);
            rigger.setRegistro(registro);
            rigger.setFone(fone);
            rigger.setEmail(email);    
            rigger.setEhTerceiro(false); // somente riggers da empresa podem ser cadastrados/buscados na tela de responsaveis       
        }
        if(isEngenheiro){
            engenheiro.setNome(nome);
            engenheiro.setRegistro(registro);
        }
        String nomeAnterior = isRigger ? rigger.getNomeImag() : engenheiro.getNomeImag();
        String nomeNovo = null;
        try {
            if (arquivoImgSelecionada != null) {
                nomeNovo = GerenciadorArquivosUtils.copiarImagemComNomeAleatorio(
                    arquivoImgSelecionada, GerenciadorArquivosUtils.CAMINHO_ASSINATURAS
                );
                definirNomeImagemAssinatura(nomeNovo);
            }
            if(!persistirResponsavel()){
                // falhou no banco: desfaz a alteração em memória e não deixa arquivo órfão em disco
                definirNomeImagemAssinatura(nomeAnterior);
                GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeNovo);
                return;
            }
            // sucesso: a assinatura anterior (substituída ou removida) deixa de ser usada
            String nomeAtual = isRigger ? rigger.getNomeImag() : engenheiro.getNomeImag();
            if (nomeAnterior != null && !nomeAnterior.equals(nomeAtual)) {
                GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeAnterior);
            }
            boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
            fecharTela();
            if(voltarParaPlano){
                textoCarregando();
            }
            else{
                Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
            }
        } catch (Exception e) {
            definirNomeImagemAssinatura(nomeAnterior);
            GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeNovo);
            LogUtils.logger().warning("Erro ao salvar responsável: " + e);
            ExceptionHandler.setException(e);
        }
    }

    private void definirNomeImagemAssinatura(String nomeImag){
        if (isRigger) {
            rigger.setNomeImag(nomeImag);
        } else if (isEngenheiro) {
            engenheiro.setNomeImag(nomeImag);
        }
    }

    /** Grava (cria ou atualiza) o responsável e exibe a mensagem de resultado. Retorna false se o banco recusou. */
    private boolean persistirResponsavel(){
        boolean criando = tituloTela.getText().equals("CRIAR RESPONSÁVEL");
        if(isRigger){
            boolean ok = criando ? riggerDao.salvar(rigger) != null : riggerDao.atualizar(rigger);
            if(ok){ mensagemAoSalvarEditarRigger(); }
            return ok;
        }
        if(isEngenheiro){
            boolean ok = criando ? engenheiroDao.salvar(engenheiro) != null : engenheiroDao.atualizar(engenheiro);
            if(ok){ mensagemAoSalvarEditarEngenheiro(); }
            return ok;
        }
        return false;
    }

    @FXML private Button deletarBotao;
    @FXML private void clicarBotaoDeletar(){
        String tipoResponsavel;
        if(cardResponsavel.getTipo() == ContextoApp.TipoDoResponsavel.RIGGER){tipoResponsavel = "Rigger";}
        else{tipoResponsavel = "Engenheiro";}
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Responsável",
            "Tem certeza que deseja excluir este responsável?",
            "Ocupação:",
            "Nome:",
            "Registro:",
            tipoResponsavel,
            cardResponsavel.getNome(),
            cardResponsavel.getRegistro(),
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if (confirmacao) {
            if(cardResponsavel.getTipo() == ContextoApp.TipoDoResponsavel.RIGGER){
                Integer codRig = cardResponsavel.getCodResp();
                boolean vinculado = riggerDao.estaVinculadoAPlano(codRig);
                String nomeImag = rigger != null ? rigger.getNomeImag() : null;
                boolean deletou = riggerDao.deletar(codRig);
                if (deletou) {
                    if (!vinculado) {
                        GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeImag);
                    }
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Sucesso",
                        "Rigger deletado!",
                        "O rigger foi deletado com sucesso"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                    boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
                    fecharTela();
                    if(voltarParaPlano){
                        textoCarregando();
                    }
                    else{            
                        Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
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
            else if(cardResponsavel.getTipo() == ContextoApp.TipoDoResponsavel.ENGENHEIRO){
                Integer codEng = cardResponsavel.getCodResp();
                boolean vinculado = engenheiroDao.estaVinculadoAPlano(codEng);
                String nomeImag = engenheiro != null ? engenheiro.getNomeImag() : null;
                boolean deletou = engenheiroDao.deletar(codEng);
                if (deletou) {
                    if (!vinculado) {
                        GerenciadorArquivosUtils.apagarImagemSilenciosamente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeImag);
                    }
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Sucesso",
                        "Engenheiro deletado!",
                        "O engenheiro foi deletado com sucesso"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                    boolean voltarParaPlano = ContextoApp.getInstancia().getVoltarParaPlano();
                    fecharTela();
                    if(voltarParaPlano){
                        textoCarregando();
                    }
                    else{            
                        Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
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
    }

    private void criarResponsavel(){
        UIUtils.fecharMenu(deletarBotao);
        tituloTela.setText("CRIAR RESPONSÁVEL");
        tituloBarra.setText("CRIAR RESPONSÁVEL");
        nomeAssinatura.setText("");
        imagemAssinatura.setImage(null);
        arquivoImgSelecionada = null;
        if(isRigger){ 
            rigger = new RiggerEntity();
            if(!caixaDeInformacoesParaRigger.isVisible()){UIUtils.alternarMenu(caixaDeInformacoesParaRigger);}
            setFoneListener();
            atualizarCampoFone();
        }
        else if(isEngenheiro){ 
            engenheiro = new EngenheiroEntity();
            if(caixaDeInformacoesParaRigger.isVisible()){UIUtils.alternarMenu(caixaDeInformacoesParaRigger);}
        }
        else{            
            clicarBotaoBarraGerenciar();
        }        
    }
    private ResponsavelCardDTO cardResponsavel;
    private void editarResponsavel(){
        tituloTela.setText("EDITAR RESPONSÁVEL");
        tituloBarra.setText("EDITAR RESPONSÁVEL");
        arquivoImgSelecionada = null;
        if(isRigger){ 
            if(!caixaDeInformacoesParaRigger.isVisible()){UIUtils.alternarMenu(caixaDeInformacoesParaRigger);} 
            cardResponsavel = ContextoApp.getInstancia().getResponsavelManipulado();
            rigger = riggerDao.buscarPorId(cardResponsavel.getCodResp());
            campoNome.setText(rigger.getNome());
            campoRegistro.setText(rigger.getRegistro());
            campoFoneRigger.setText(rigger.getFone());
            campoEmailRigger.setText(rigger.getEmail());
            carregarAssinaturaVisual(rigger.getNomeImag());
            setFoneListener(); 
            atualizarCampoFone();
        }
        else if(isEngenheiro){ 
            if(caixaDeInformacoesParaRigger.isVisible()){UIUtils.alternarMenu(caixaDeInformacoesParaRigger);}
            cardResponsavel = ContextoApp.getInstancia().getResponsavelManipulado();
            engenheiro = engenheiroDao.buscarPorId(cardResponsavel.getCodResp());
            campoNome.setText(engenheiro.getNome());
            campoRegistro.setText(engenheiro.getRegistro());
            carregarAssinaturaVisual(engenheiro.getNomeImag());
        }
        else{            
            clicarBotaoBarraGerenciar();
        }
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
            Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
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
                Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
            }
        }
    }

    @FXML private void anexarAssinatura(){
        File arquivoEscolhido = GerenciadorArquivosUtils.escolherImagem(btnAnexar.getScene().getWindow(), "Selecione a Assinatura");

        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            this.arquivoImgSelecionada = arquivoEscolhido;
            Image imagemVisual = new Image(arquivoEscolhido.toURI().toString());
            imagemAssinatura.setImage(imagemVisual);
            UIUtils.clipImagePreserveRatio(imagemAssinatura, painel);
            nomeAssinatura.setText(arquivoImgSelecionada.getName());
            UIUtils.alterarEstilo("restaurar", bordaImagem);
        }
    }

    private void carregarAssinaturaVisual(String nomeFoto) {
        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(GerenciadorArquivosUtils.CAMINHO_ASSINATURAS, nomeFoto);
        if (arquivoFoto != null) {
            Image img = new Image(arquivoFoto.toURI().toString());
            imagemAssinatura.setImage(img);
            UIUtils.clipImagePreserveRatio(imagemAssinatura, painel);
            nomeAssinatura.setText("Assinatura cadastrada");
        } else {
            imagemAssinatura.setImage(null);
            nomeAssinatura.setText("");
        }
    }

    public void fecharTela(){
        limparListener();
        arquivoImgSelecionada = null;
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        ContextoApp.getInstancia().setResponsavelManipulado(null);
    }

    public void textoCarregando(){
        nomeResponsavelTitulo.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", null);
        });
        pause.play();
    }
}
