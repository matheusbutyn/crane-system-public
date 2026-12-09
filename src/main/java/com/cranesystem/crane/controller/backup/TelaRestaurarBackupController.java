package com.cranesystem.crane.controller.backup;

import java.io.File;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.services.BackupService;
import com.cranesystem.crane.services.BackupService.BackupResultado;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class TelaRestaurarBackupController {
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private VBox main;
    @FXML private Label backupAnexado;
    @FXML private Button btnAnexar;
    @FXML private Button btnRestaurarBackup;

    private File arquivoSelecionado;

    @FXML private void initialize(){
        MenuBackupController.exportar = false;
        MenuBackupController.restaurar = true;
        MenuBackupController.itensInativos = false;
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);        
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        if (backupAnexado != null) {
            backupAnexado.setText("Nenhum arquivo anexado");
        }
    }

    @FXML public void anexarBackup(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Arquivo de Backup para Restauração");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Backup Crane (*.crane, *.zip)", "*.crane", "*.zip"),
            new FileChooser.ExtensionFilter("Todos os Arquivos", "*.*")
        );

        Stage stage = (Stage) main.getScene().getWindow();
        File arquivo = fileChooser.showOpenDialog(stage);

        if (arquivo != null) {
            arquivoSelecionado = arquivo;
            if (backupAnexado != null) {
                backupAnexado.setText(arquivo.getName() + " (" + BackupService.formatarTamanho(arquivo.length()) + ")");
            }
        }
    }

    @FXML public void restaurarBackup(){
        if (arquivoSelecionado == null || !arquivoSelecionado.exists()) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Aviso",
                "Nenhum arquivo selecionado!",
                "Por favor, anexe um arquivo de backup (.crane ou .zip) antes de restaurar."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return;
        }

        AlertaPedirConfirmacaoDados alertaConfirma = new AlertaPedirConfirmacaoDados(
            "Restauração de Backup",
            "Deseja realmente sobrepor todos os dados?",
            "ATENÇÃO:",
            null,
            null,
            "Esta operação irá SUBSTITUIR TODOS os planos, guindastes,\nempresas e imagens atuais pelos dados contidos no\narquivo compactado.\n\nUm backup de segurança do estado atual será gerado\nautomaticamente antes da sobreposição.",
            null,
            null,
            null
        );

        boolean confirmou = AlertaUtils.getInstancia().pedirConfirmacao(alertaConfirma);
        if (!confirmou) {
            return;
        }

        Stage stage = (Stage) main.getScene().getWindow();
        if (stage.getScene() != null) stage.getScene().setCursor(Cursor.WAIT);
        if (btnRestaurarBackup != null) btnRestaurarBackup.setDisable(true);
        if (btnAnexar != null) btnAnexar.setDisable(true);
        UIUtils.mostrarCarregamento("Restaurando backup...");

        Thread thread = new Thread(() -> {
            try {
                BackupResultado resultado = BackupService.restaurarBackup(arquivoSelecionado);
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                    if (btnRestaurarBackup != null) btnRestaurarBackup.setDisable(false);
                    if (btnAnexar != null) btnAnexar.setDisable(false);

                    AlertaGenericoDados alertaSucesso = new AlertaGenericoDados(
                        "Sucesso",
                        "Backup Restaurado com Sucesso!",
                        "Todos os dados foram sobrepostos com êxito:\n\n" +
                        "Planos restaurados: " + resultado.totalPlanos() + "\n" +
                        "Guindastes restaurados: " + resultado.totalGuindastes() + "\n" +
                        "Imagens restauradas: " + resultado.totalImagens()
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaSucesso);

                    if (backupAnexado != null) {
                        backupAnexado.setText("Nenhum arquivo anexado");
                    }
                    arquivoSelecionado = null;
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                    if (btnRestaurarBackup != null) btnRestaurarBackup.setDisable(false);
                    if (btnAnexar != null) btnAnexar.setDisable(false);

                    AlertaGenericoDados alertaErro = new AlertaGenericoDados(
                        "Erro",
                        "Falha ao Restaurar Backup!",
                        "Ocorreu um erro durante a restauração: " + e.getMessage()
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alertaErro);
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    @FXML public void clicarBotaoInicio() {
        MenuBackupController.resetarParaPrimeiraGuia();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
}
