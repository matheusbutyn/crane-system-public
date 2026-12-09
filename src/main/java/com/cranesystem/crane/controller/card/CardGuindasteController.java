package com.cranesystem.crane.controller.card;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.gerenciamento.guindaste.TelaGerenciarGuindasteController;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.ExceptionHandler;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class CardGuindasteController {
    @FXML private Label textoModelo;
    @FXML private Label textoFabricante;
    @FXML private Label textoCapacMax;
    @FXML private Label textoCompLanca;
    @FXML private Label textoSapatas;
    @FXML private Label textoPeso;
    @FXML private HBox layoutCard;
    @FXML private ImageView imagemGuindaste;
    @FXML private ImageView iconeEditar;
    @FXML private ImageView iconeExcluir;
    @FXML private HBox botoesEdicao;
    @FXML private VBox main;

    private GuindasteCardDTO guindaste;
    private GuindasteDAO guindDao = new GuindasteDAO();
    @FXML private void initialize(){        
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        iconeExcluir.setImage(CacheImagensUtils.LIXEIRA);
        iconeEditar.setImage(CacheImagensUtils.LAPIS);
        setControllerB();
    }
    
    @FXML private StackPane painel;

    public void setControllerB() {
        var controlador = ContextoApp.getInstancia().getControladorTelaGuindaste();
        if (controlador != null) {
            botoesEdicao.visibleProperty().bind(controlador.labelVisibleProperty());
        }
    }


    public void preencherDados(GuindasteCardDTO guindaste) {
        this.guindaste = guindaste;
        textoModelo.setText(guindaste.getModelo());
        textoFabricante.setText(guindaste.getFabricante());
        textoCapacMax.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCapacMax())+" kg a "+
        ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getAlturaCapacMax())+" m");
        textoCompLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getLancaMax())+" m");
        textoSapatas.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLong())+" m (LONGIT) x "+
        ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLater())+" m (LATER)");
        textoPeso.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getPeso())+" kg");
        Image imagem = getImagem();
        if(imagem != null){
            imagemGuindaste.setImage(imagem);  
            UIUtils.clipImage(imagemGuindaste,painel);          
        } else {
            imagemGuindaste.setImage(null);
        }
    }

    public Image getImagem(){
        if (guindaste == null || guindaste.getNomeImag() == null || guindaste.getNomeImag().trim().isEmpty()) {
            return null;
        }
        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(
            GerenciadorArquivosUtils.CAMINHO_GUINDASTES,
            guindaste.getNomeImag()
        );
        if (arquivoFoto != null && arquivoFoto.exists()) {
            Image imagem = new Image(arquivoFoto.toURI().toString());
            return imagem;
        }
        return null;
    }

    @FXML public void editarGuindaste(){
        TelaGerenciarGuindasteController tela = ContextoApp.getInstancia().getControladorTelaGuindaste();
        if (tela != null) {
            tela.setResultadoBusca("Carregando...");
        }
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> {
            if (tela != null) {
                tela.fecharTela();
            }
            ContextoApp.getInstancia().setGuindasteManipulado(guindaste);            
            Navegador.trocarTela("gerenciamento/guindaste/MenuManipularGuindaste.fxml", "gerenciamento/guindaste/TelaManipularGuindaste.fxml");
        });
        pause.play(); 
    }

    @FXML public void excluirGuindaste() {

        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Guindaste",
            "Tem certeza que deseja excluir este guindaste?",
            "Modelo:",
            "Fabricante:",
            "Capacidade:",
            guindaste.getModelo(),
            guindaste.getFabricante(),
            (ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCapacMax())+"kg a "+ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getAlturaCapacMax())+" m"),
            getImagem()
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);

        if (confirmacao) {
            String nomeImag = guindaste.getNomeImag();
            boolean vinculado = guindDao.estaVinculadoAPlano(guindaste.getCodGuind());
            boolean deletou = guindDao.deletar(guindaste.getCodGuind());
            if (deletou) {
                // a tela principal apaga da memória
                TelaGerenciarGuindasteController tela = ContextoApp.getInstancia().getControladorTelaGuindaste();
                if (tela != null) {
                    tela.removerGuindasteDaTela(guindaste);
                }
                // exclusão da imagem na pasta (apenas quando excluído fisicamente)
                if (!vinculado && nomeImag != null && !nomeImag.trim().isEmpty()) {
                    Path caminho = Path.of(GerenciadorArquivosUtils.CAMINHO_GUINDASTES + "/" + nomeImag);
                    try {
                        Files.deleteIfExists(caminho);
                    } catch (IOException e) {
                        e.printStackTrace();
                        ExceptionHandler.setException(e);
                    }
                }
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Guindaste deletado!",
                    "O guindaste foi deletado com sucesso"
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

    @FXML public void exportarGuindaste() {
        if (guindaste == null || guindaste.getCodGuind() == null) return;
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle("Exportar Guindaste Avulso");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Pacote de Guindaste (*.crane-rig)", "*.crane-rig"));
        String modeloLimpo = (guindaste.getModelo() != null ? guindaste.getModelo() : "Guindaste").replaceAll("[^a-zA-Z0-9_.-]", "_");
        fc.setInitialFileName("Guindaste_" + modeloLimpo + ".crane-rig");

        javafx.stage.Stage stage = (javafx.stage.Stage) main.getScene().getWindow();
        File destino = fc.showSaveDialog(stage);
        if (destino == null) return;

        UIUtils.mostrarCarregamento("Exportando guindaste...");
        Thread t = new Thread(() -> {
            try {
                com.cranesystem.crane.services.PacoteAvulsoService.exportarGuindaste(guindaste.getCodGuind(), destino);
                javafx.application.Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                        "Sucesso",
                        "Guindaste Exportado!",
                        "Pacote salvo em:\n" + destino.getAbsolutePath()
                    ));
                });
            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                        "Erro",
                        "Falha ao Exportar Guindaste",
                        "Detalhes: " + e.getMessage()
                    ));
                });
            }
        }, "Crane-ExportRig");
        t.setDaemon(true);
        t.start();
    }
}
