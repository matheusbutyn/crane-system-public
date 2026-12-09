package com.cranesystem.crane.controller.planos;

import java.io.File;

import org.controlsfx.control.ToggleSwitch;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.ConfiguracaoPlanoDAO;
import com.cranesystem.crane.dao.PlanoEquipamentoDAO;
import com.cranesystem.crane.dao.PlanoRiggingDAO;
import com.cranesystem.crane.dao.RiggerDAO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.services.GeradorPDF;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TelaFinalizacaoPlanoController implements ITelaPlano{
    SessaoPlanoDTO sessaoAtual;

    @FXML private ToggleSwitch interruptorCabecalhoRodape;
    @FXML private Button btnPreVisualizarPdf;
    @FXML private ImageView iconPreviewPdf;
    @FXML private Button btnGerarPdf;
    @FXML private Button btnSalvar;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    RiggerDAO riggerDao = new RiggerDAO();
    ConfiguracaoPlanoDAO configPlanoDao = new ConfiguracaoPlanoDAO();
    PlanoEquipamentoDAO planoEquipDao = new PlanoEquipamentoDAO();
    PlanoRiggingDAO planoDao = new PlanoRiggingDAO();

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private void initialize(){
        ContextoApp.getInstancia().setTelaPlanoAtiva(this);
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
            if (iconPreviewPdf != null) {
                UIUtils.inverterCor(iconPreviewPdf, true);
            }
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.FINALIZACAO);
        if(ContextoApp.getInstancia().getSessaoPlano() != null){      // se o plano está em edição ou se já foi instanciado a sessão do plano, só recupera os dados
            sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
            Platform.runLater(this::preencherTela); 
        }
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);
        if(sessaoAtual != null && sessaoAtual.getEmEdicao()){
            Platform.runLater(()->{
                info.setText("Modo de Edição");
            });
        }
    }

    @FXML private void sairSemSalvar(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            ContextoApp.getInstancia().finalizarVisualizacao();
            Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
            return;
        }
        String cabecalho = "Tem certeza que deseja descartar esse plano?";
        String principal = "Todos os dados do plano serão perdidos";
        if(sessaoAtual.getEmEdicao() == true){
            cabecalho = "Tem certeza que deseja cancelar a edição?";
            principal = "Todas as modificações serão perdidas";
        }

        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Voltar ao Início",
            cabecalho,
            "AVISO:",
            null,
            null,
            principal,
            null,
            null,
            null
        );

        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if(confirmacao){
            com.cranesystem.crane.services.RascunhoPlanoService.excluirRascunhoDaSessao(sessaoAtual);
            ContextoApp.getInstancia().setSessaoPlano(null);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    }

    @FXML private void clicarBotaoInicio(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            ContextoApp.getInstancia().finalizarVisualizacao();
        } else {
            ContextoApp.getInstancia().setSessaoPlano(null);
        }
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
    @FXML private void editarTextosConsideracoes(){
        com.cranesystem.crane.controller.parametros.MenuParametrosEmissaoController.resetarParaPrimeiraGuia();
        ContextoApp.getInstancia().setVoltarParaPlano(true);
        Navegador.trocarTela("parametros/MenuParametrosEmissao.fxml","parametros/TelaLegendas.fxml");
    }

    @FXML private void salvarPlanoRigging(){
        if(sessaoAtual != null && sessaoAtual.getEmVisualizacao()){
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Aviso",
                "Modo de Visualização",
                "Este plano está aberto apenas para visualização e não pode ser salvo."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return;
        }
        PlanoRiggingDAO planoDao = new PlanoRiggingDAO();
        if (sessaoAtual != null) sessaoAtual.setRestricaoViolada(null);
        salvarSecao();

        MenuElaborarPlanoController menuCtrl = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if(menuCtrl != null && menuCtrl.temCamposVazios()){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha no salvamento!",
                "Preencha todos os campos obrigatórios antes de salvar."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados); 
            return;
        }

        // Calcula o status automaticamente com base no limiar de segurança
        String statusCalculado = sessaoAtual.calcularStatusAutomatico();
        sessaoAtual.getPlano().setStatusPlano(statusCalculado);
        double limiar = sessaoAtual.calcularLimiarSegurancaAtual();

        try {
            planoDao.salvarPlanoCompleto(sessaoAtual);
            if (sessaoAtual != null) sessaoAtual.setRestricaoViolada(null);

            if ("Pendente".equals(statusCalculado)) {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Aviso",
                    "Plano Salvo como PENDENTE",
                    "O plano foi gravado com status 'Pendente' pois o Limiar de Segurança está em " +
                    ConversorNumericoUtils.formatarDoubleParaBr(limiar) + "% (acima de 100%). " +
                    "Ajuste a configuração da operação para poder concluir o plano."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            } else {
                AlertaGenericoDados alerta = new AlertaGenericoDados(
                    "Sucesso",
                    "Plano CONCLUÍDO com Sucesso!",
                    "O Plano de Rigging foi gravado com status 'Concluído' (Limiar seguro: " +
                    ConversorNumericoUtils.formatarDoubleParaBr(limiar) + "%)."
                );
                AlertaUtils.getInstancia().alertaGenerico(alerta);
            }

            com.cranesystem.crane.services.RascunhoPlanoService.excluirRascunhoDaSessao(sessaoAtual);
            ContextoApp.getInstancia().setSessaoPlano(null);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        } catch (Exception e) {
            e.printStackTrace();
            if (menuCtrl != null) {
                menuCtrl.destacarRestricaoViolada(e);
            }
        }
    }

    @FXML private void preVisualizarPdfPlanoRigging() {
        if (sessaoAtual == null) {
            return;
        }
        salvarSecao();

        String sigla = (sessaoAtual.getPlano() != null) ? sessaoAtual.getPlano().getSiglaPlano() : null;
        if (sigla == null || sigla.trim().isEmpty()) {
            sigla = "Plano_Rigging";
        } else {
            sigla = sigla.replaceAll("[^a-zA-Z0-9_.-]", "_");
        }

        Stage stage = (Stage) interruptorCabecalhoRodape.getScene().getWindow();
        String textoInfoAnterior = info != null ? info.getText() : "";

        if (btnPreVisualizarPdf != null) btnPreVisualizarPdf.setDisable(true);
        if (btnGerarPdf != null) btnGerarPdf.setDisable(true);
        if (info != null) info.setText("Gerando pré-visualização...");
        if (stage.getScene() != null) stage.getScene().setCursor(Cursor.WAIT);
        UIUtils.mostrarCarregamento("Gerando pré-visualização do PDF...");

        final String prefixoTemp = "Previa_" + sigla + "_";
        Thread threadPrevia = new Thread(() -> {
            try {
                File pdfTemp = java.nio.file.Files.createTempFile(prefixoTemp, ".pdf").toFile();
                pdfTemp.deleteOnExit();
                GeradorPDF.gerarPDF(sessaoAtual, pdfTemp);
                com.cranesystem.crane.utils.GerenciadorArquivosUtils.abrirArquivoNoSistema(pdfTemp);

                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnPreVisualizarPdf != null) btnPreVisualizarPdf.setDisable(false);
                    if (btnGerarPdf != null) btnGerarPdf.setDisable(false);
                    if (info != null) info.setText(textoInfoAnterior);
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnPreVisualizarPdf != null) btnPreVisualizarPdf.setDisable(false);
                    if (btnGerarPdf != null) btnGerarPdf.setDisable(false);
                    if (info != null) info.setText(textoInfoAnterior);
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Erro",
                        "Falha na Pré-visualização",
                        "Não foi possível gerar ou abrir a pré-visualização do PDF: " +
                        (e.getMessage() != null ? e.getMessage() : "Erro desconhecido.")
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
                });
            }
        });
        threadPrevia.setDaemon(true);
        threadPrevia.start();
    }

    @FXML private void gerarPdfPlanoRigging(){
        salvarSecao();
        if (sessaoAtual != null) sessaoAtual.setRestricaoViolada(null);
        MenuElaborarPlanoController menuCtrl = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if(menuCtrl != null && menuCtrl.temCamposVazios()){
            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha na geração!",
                "Preencha todos os campos obrigatórios antes de gerar o PDF."
            );
            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados); 
            return;
        }

        double limiar = sessaoAtual.calcularLimiarSegurancaAtual();
        if (limiar > 100.0) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Operação Insegura",
                "NÃO é permitido emitir o PDF!",
                "O Limiar de Segurança está em " + ConversorNumericoUtils.formatarDoubleParaBr(limiar) +
                "% (acima do limite máximo de 100%). Ajuste a configuração do guindaste antes de emitir o PDF."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return;
        }

        sessaoAtual.getPlano().setStatusPlano("Concluído");
        // Salva/valida o plano no banco antes de permitir a emissão do PDF.
        try {
            planoDao.salvarPlanoCompleto(sessaoAtual);
            if (sessaoAtual != null) sessaoAtual.setRestricaoViolada(null);
            if (sessaoAtual.getEmEdicao()) {
                info.setText("Modo de Edição");
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (menuCtrl != null) {
                menuCtrl.destacarRestricaoViolada(e);
            }
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar Plano de Rigging para PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documento PDF (*.pdf)", "*.pdf"));

        String sigla = (sessaoAtual != null && sessaoAtual.getPlano() != null) ? sessaoAtual.getPlano().getSiglaPlano() : null;
        if (sigla == null || sigla.trim().isEmpty()) {
            sigla = "Plano_Rigging";
        } else {
            sigla = "Plano_Rigging_" + sigla.replaceAll("[^a-zA-Z0-9_.-]", "_");
        }
        fileChooser.setInitialFileName(sigla + ".pdf");

        Stage stage = (Stage) interruptorCabecalhoRodape.getScene().getWindow();
        File destinoPdf = fileChooser.showSaveDialog(stage);

        if (destinoPdf == null) {
            return;
        }

        // feedback visual na interface durante a geração
        if (btnGerarPdf != null) {
            btnGerarPdf.setDisable(true);
            info.setText("Gerando PDF...");
        }
        if (stage.getScene() != null) {
            stage.getScene().setCursor(Cursor.WAIT);
        }
        UIUtils.mostrarCarregamento("Gerando PDF...");

        // Executa a geração em segundo plano para não congelar o JavaFX
        Thread threadGeracao = new Thread(() -> {
            try {
                GeradorPDF.gerarPDF(sessaoAtual, destinoPdf);
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnGerarPdf != null) {
                        btnGerarPdf.setDisable(false);
                        info.setText("");
                    }
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);                             
                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Sucesso",
                        "PDF Gerado com Sucesso!",
                        "Arquivo salvo em:\n" + destinoPdf.getAbsolutePath()
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
                    // Limpa o rascunho desta sessão e vai para o início apenas após o sucesso
                    com.cranesystem.crane.services.RascunhoPlanoService.excluirRascunhoDaSessao(sessaoAtual);
                    ContextoApp.getInstancia().setSessaoPlano(null);
                    Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");    
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnGerarPdf != null) {
                        btnGerarPdf.setDisable(false);
                        info.setText("");
                    }
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Erro",
                        "Falha ao Gerar PDF",
                        "Ocorreu um erro ao gerar o arquivo PDF: " + (e.getMessage() != null ? e.getMessage() : "Erro desconhecido.")
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
                });
            }
        });
        threadGeracao.setDaemon(true);
        threadGeracao.start();
    }

    @Override 
    public void salvarSecao(){
        sessaoAtual.setIncluirCabecalhoERodape(interruptorCabecalhoRodape.isSelected());
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
    }

    private void preencherTela(){
        interruptorCabecalhoRodape.setSelected(sessaoAtual.getExibirCabecalhoERodape());
    }

    @FXML private VBox barraNavegacao;
    @FXML private HBox botoesAvancar;
    public void desativarParaTransicao(){
        barraNavegacao.setMouseTransparent(true);
        botoesAvancar.setMouseTransparent(true);
        MenuElaborarPlanoController menuCtrlDesat = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlDesat != null && menuCtrlDesat.menuLateral != null) {
            menuCtrlDesat.menuLateral.setMouseTransparent(true);
        }
    }
    public void ativarAposTransicao(){
        barraNavegacao.setMouseTransparent(false);
        botoesAvancar.setMouseTransparent(false);
        MenuElaborarPlanoController menuCtrlAtiv = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlAtiv != null && menuCtrlAtiv.menuLateral != null) {
            menuCtrlAtiv.menuLateral.setMouseTransparent(false);
        }
    }
    @FXML private Label info;
    public void executarDepoisDeRenderizar(Runnable acao) {
        desativarParaTransicao();
        info.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> acao.run());
        pause.play();
    }
}
