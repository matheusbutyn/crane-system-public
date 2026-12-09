package com.cranesystem.crane.controller.card;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.gerenciamento.empresas.TelaGerenciarEmpresaController;
import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class CardEmpresaController {
    @FXML private Label textoExecutor;
    @FXML private Label textoCnpj;
    @FXML private Label textoFone;
    @FXML private Label textoCidade;
    @FXML private Label textoEndereco;
    @FXML private Label cardNomeSolicitante;
    @FXML private HBox layoutCard;
    @FXML private VBox vboxCard;
    @FXML private ImageView imagemEmpresa;
    @FXML private ImageView iconeEditar;
    @FXML private ImageView iconeExcluir;
    @FXML private HBox botoesEdicao;
    @FXML private VBox painelExecutor;
    @FXML private HBox painelSolicitante;

    private EmpresaCardDTO empresa;
    private ExecutorDAO execDao = new ExecutorDAO();
    private SolicitanteDAO solicDao = new SolicitanteDAO();

     @FXML private void initialize(){
        vboxCard.getStylesheets().remove(UIUtils.lightTheme);
        vboxCard.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            vboxCard.getStylesheets().add(UIUtils.darkTheme);
        }
        else{
            vboxCard.getStylesheets().add(UIUtils.lightTheme);
        }
    }

    public void setControllerB() {
        var controlador = ContextoApp.getInstancia().getControladorTelaEmpresa();
        if (controlador != null) {
            botoesEdicao.visibleProperty().bind(controlador.labelVisibleProperty());
        }
    }

    public void preencherDados(EmpresaCardDTO empresa) {
        iconeExcluir.setImage(CacheImagensUtils.LIXEIRA);
        iconeEditar.setImage(CacheImagensUtils.LAPIS);
        this.empresa = empresa;
        setControllerB();
        if(empresa.getTipoEmpresa().equals("EXECUTORA")){
            painelSolicitante.setVisible(false);
            painelSolicitante.setManaged(false);
            painelExecutor.setVisible(true);
            painelExecutor.setManaged(true);
            textoExecutor.setText(empresa.getRazaoSocial());
            textoCnpj.setText(FormatadorTextoUtils.formatarParaCNPJ(empresa.getCnpj()));
            textoFone.setText(FormatadorTextoUtils.formatarParaNumeroTelefone(empresa.getFone()));
            textoCidade.setText(empresa.getCidade()+" - "+empresa.getSiglaEstado());
            textoEndereco.setText(empresa.getEndereco());
            Image imagem = getImagem();
            if(imagem != null){
                imagemEmpresa.setImage(imagem);
                UIUtils.clipImage(imagemEmpresa,painel);
            } else {
                imagemEmpresa.setImage(null);
            }
        }
        else if(empresa.getTipoEmpresa().equals("SOLICITANTE")){
            painelExecutor.setVisible(false);
            painelExecutor.setManaged(false);
            painelSolicitante.setVisible(true);
            painelSolicitante.setManaged(true);
            cardNomeSolicitante.setText(empresa.getRazaoSocial());
        }

    }

    public Image getImagem(){
        if (empresa == null || empresa.getNomeImag() == null || empresa.getNomeImag().trim().isEmpty()) {
            return null;
        }
        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(
            GerenciadorArquivosUtils.CAMINHO_EMPRESAS,
            empresa.getNomeImag()
        );
        if (arquivoFoto != null && arquivoFoto.exists()) {
            Image imagem = new Image(arquivoFoto.toURI().toString());
            return imagem;
        }
        return null;
    }

    @FXML private StackPane painel;


    @FXML public void editarEmpresa(){
        TelaGerenciarEmpresaController tela = ContextoApp.getInstancia().getControladorTelaEmpresa();
        if (tela != null) {
            tela.setResultadoBusca("Carregando...");
        }
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            if(empresa.getTipoEmpresa().equals("EXECUTORA")){
                if (tela != null) tela.fecharTela();
                ContextoApp.getInstancia().setEmpresaManipulada(empresa);
                Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaExecutora.fxml");
            }
            else if(empresa.getTipoEmpresa().equals("SOLICITANTE")){
                if (tela != null) tela.fecharTela();
                ContextoApp.getInstancia().setEmpresaManipulada(empresa);
                Navegador.trocarTela("gerenciamento/empresas/MenuManipularEmpresa.fxml", "gerenciamento/empresas/TelaManipularEmpresaSolicitante.fxml");
            }
        });
        pause.play(); 
    }

    @FXML public void excluirEmpresa() {
        if(empresa.getTipoEmpresa().equals("EXECUTORA")){
            AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
                "Excluir Empresa",
                "Tem certeza que deseja excluir esta empresa?",
                "Tipo:",
                "Razão Social:",
                "CNPJ:",
                empresa.getTipoEmpresa(),
                empresa.getRazaoSocial(),
                FormatadorTextoUtils.formatarParaCNPJ(empresa.getCnpj()),
                getImagem()
            );
            boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
            if (confirmacao) {
                String nomeImag = empresa.getNomeImag();
                boolean vinculado = execDao.estaVinculadoAPlano(empresa.getCod());
                boolean deletou = execDao.deletar(empresa.getCod());
                if (deletou) {
                    // a tela principal apaga da memória
                    TelaGerenciarEmpresaController tela = ContextoApp.getInstancia().getControladorTelaEmpresa();
                    if (tela != null) {
                        tela.removerEmpresaDaTela(empresa);
                    }
                    // exclusão da imagem na pasta (apenas quando excluída fisicamente)
                    if (!vinculado && nomeImag != null && !nomeImag.trim().isEmpty()) {
                        Path caminho = Path.of(GerenciadorArquivosUtils.CAMINHO_EMPRESAS + "/" + nomeImag);
                        try {
                            Files.deleteIfExists(caminho);
                        } catch (IOException e) {
                            e.printStackTrace();
                            ExceptionHandler.setException(e);
                        }
                    }
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Sucesso",
                        "Empresa deletada!",
                        "A empresa foi deletada com sucesso"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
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
        else if(empresa.getTipoEmpresa().equals("SOLICITANTE")){
            AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Empresa",
            "Tem certeza que deseja excluir esta empresa?",
            "Tipo:",
            "Razão Social:",
            null,
            empresa.getTipoEmpresa(),
            empresa.getRazaoSocial(),
            null,
            null
            );
            boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
            if (confirmacao) {
                boolean deletou = solicDao.deletar(empresa.getCod());
                if (deletou) {
                    // a tela principal apaga da memória
                    TelaGerenciarEmpresaController tela = ContextoApp.getInstancia().getControladorTelaEmpresa();
                    if (tela != null) {
                        tela.removerEmpresaDaTela(empresa);
                    }
                    AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                        "Sucesso",
                        "Empresa deletada!",
                        "A empresa foi deletada com sucesso"
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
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
}
