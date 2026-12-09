package com.cranesystem.crane.controller.backup;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.services.BackupService;
import com.cranesystem.crane.services.BackupService.BackupInfo;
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

public class TelaExportarBackupController {
    @FXML private ImageView icon1;
    @FXML private VBox main;
    @FXML private Label dataBackup;
    @FXML private Label horaBackup;
    @FXML private Label tamanhoBackup;
    @FXML private Button btnNovoBackup;
    @FXML private Button btnPastaAutoBackup;

    @FXML private void initialize(){
        MenuBackupController.exportar = true;
        MenuBackupController.restaurar = false;
        MenuBackupController.itensInativos = false;
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        carregarLabelsUltimoBackup();
    }

    private void carregarLabelsUltimoBackup() {
        BackupInfo info = BackupService.lerUltimoBackupInfo();
        if (dataBackup != null) dataBackup.setText(info.getData());
        if (horaBackup != null) horaBackup.setText(info.getHora());
        if (tamanhoBackup != null) tamanhoBackup.setText(info.getTamanho());
        if (btnPastaAutoBackup != null) {
            int qtdAuto = BackupService.listarArquivosRotativosOrdenados(BackupService.getPastaBackupsAutomaticos()).size();
            btnPastaAutoBackup.setText("BACKUPS AUTOMÁTICOS (" + qtdAuto + ")");
            btnPastaAutoBackup.setTooltip(new javafx.scene.control.Tooltip(
                "Abre a pasta com os backups automáticos rotativos (mantém os últimos " + BackupService.MAX_BACKUPS_ROTATIVOS + " arquivos)"
            ));
        }
    }

    @FXML public void abrirPastaBackupsAutomaticos() {
        try {
            java.nio.file.Path pasta = BackupService.getPastaBackupsAutomaticos();
            java.nio.file.Files.createDirectories(pasta);
            com.cranesystem.crane.utils.GerenciadorArquivosUtils.abrirArquivoNoSistema(pasta.toFile());
        } catch (Exception e) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Não foi possível abrir a pasta",
                "Caminho: " + BackupService.getPastaBackupsAutomaticos() + "\nDetalhes: " + e.getMessage()
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
        }
    }

    @FXML public void exportarBackup(){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Backup do Sistema");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivo de Backup Crane (*.crane)", "*.crane"),
            new FileChooser.ExtensionFilter("Arquivo Compactado Zip (*.zip)", "*.zip")
        );

        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"));
        fileChooser.setInitialFileName("backup_crane_" + dataHora + ".crane");

        Stage stage = (Stage) main.getScene().getWindow();
        File destino = fileChooser.showSaveDialog(stage);

        if (destino == null) {
            return;
        }

        if (btnNovoBackup != null) {
            btnNovoBackup.setDisable(true);
        }
        if (stage.getScene() != null) {
            stage.getScene().setCursor(Cursor.WAIT);
        }
        UIUtils.mostrarCarregamento("Exportando backup...");

        Thread thread = new Thread(() -> {
            try {
                BackupResultado resultado = BackupService.exportarBackup(destino);
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnNovoBackup != null) btnNovoBackup.setDisable(false);
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);
                    carregarLabelsUltimoBackup();

                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Sucesso",
                        "Backup Exportado com Sucesso!",
                        "Arquivo salvo em:\n" + destino.getAbsolutePath() + "\n\n" +
                        "Planos compactados: " + resultado.totalPlanos() + "\n" +
                        "Guindastes compactados: " + resultado.totalGuindastes() + "\n" +
                        "Imagens compactadas: " + resultado.totalImagens() + "\n" +
                        "Tamanho total: " + resultado.tamanhoFormatado()
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    UIUtils.ocultarCarregamento();
                    if (btnNovoBackup != null) btnNovoBackup.setDisable(false);
                    if (stage.getScene() != null) stage.getScene().setCursor(Cursor.DEFAULT);

                    AlertaGenericoDados alerta = new AlertaGenericoDados(
                        "Erro",
                        "Falha ao Exportar Backup!",
                        "Ocorreu um erro durante a exportação: " + e.getMessage()
                    );
                    AlertaUtils.getInstancia().alertaGenerico(alerta);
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
