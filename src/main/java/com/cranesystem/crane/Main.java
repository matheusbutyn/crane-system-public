package com.cranesystem.crane;
import com.cranesystem.crane.config.InicializadorBD;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.text.Font;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;


public class Main extends Application {
    // resultado da verificação do banco feita antes do JavaFX iniciar
    private static boolean bancoDisponivel = true;

    @Override
    public void init() throws Exception {
        // carrega as fontes do sistema em memória por stream
        carregarFonte("/fonts/Montserrat-Bold.ttf");
        carregarFonte("/fonts/Montserrat-Regular.ttf");
        
        // carrega fonte condensada open-source para pré-carregamento
        carregarFonte("/templates/pdf/assets/fonts/LiberationSansNarrow-Regular.ttf");
    }

    @Override
    public void start(Stage stage) throws Exception {

        // carrega o icone a partir da pasta de recursos
        Image icone = new Image(getClass().getResourceAsStream("/images/icone_janela.png"));

        // Carrega o tema do usuário antes de inflar qualquer tela ou menu
        com.cranesystem.crane.utils.ThemeHandler.lerConfigJson(com.cranesystem.crane.utils.ThemeHandler.arquivoConfigPath);

        // sem banco o sistema permite configurar a conexão antes de encerrar
        while (!bancoDisponivel) {
            boolean tentouReconfigurar = mostrarErroBancoOuConfigurar(icone);
            if (!tentouReconfigurar) {
                Platform.exit();
                return;
            }
            bancoDisponivel = InicializadorBD.inicializar();
            if (bancoDisponivel) {
                com.cranesystem.crane.services.BackupService.agendarVerificacaoBackupAutomatico();
            }
        }

        // carrega a tela do menu principal
        Parent root = FXMLLoader.load(getClass().getResource("/view/layout/InterfacePrincipal.fxml"));
        
        // define o icone no Stage
        stage.getIcons().add(icone);
        
        Scene scene = new Scene(root, 1280, 720);
        stage.setTitle("Crane System");
        stage.setScene(scene);

        // mostra a janela primeiro para o SO renderizar as bordas
        stage.show(); 

        // trava o tamanho mínimo com base no que já está na tela
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }

    @Override
    public void stop() throws Exception {
        com.cranesystem.crane.config.GerenciadorPostgresEmbutido.encerrarSeIniciado();
        super.stop();
    }

    private boolean mostrarErroBancoOuConfigurar(Image icone) {
        javafx.scene.control.ButtonType btnConfig = new javafx.scene.control.ButtonType("Configurar Conexão...");
        javafx.scene.control.ButtonType btnEncerrar = new javafx.scene.control.ButtonType("Encerrar", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(AlertType.ERROR,
            "Não foi possível conectar ao PostgreSQL (" + com.cranesystem.crane.config.ConfiguracaoBanco.host() + ":"
            + com.cranesystem.crane.config.ConfiguracaoBanco.porta() + ").\n\n"
            + "Você pode configurar o endereço do servidor em rede ou alternar para o modo local.",
            btnConfig, btnEncerrar
        );
        alerta.setTitle("Crane System");
        alerta.setHeaderText("Falha ao conectar com o Banco de Dados!");
        ((Stage) alerta.getDialogPane().getScene().getWindow()).getIcons().add(icone);
        var escolha = alerta.showAndWait();
        if (escolha.isPresent() && escolha.get() == btnConfig) {
            return com.cranesystem.crane.utils.ModalConfiguracaoRedeUI.abrirJanelaRecuperacaoInicial(icone);
        }
        return false;
    }

    public static void main(String[] args) {
        com.cranesystem.crane.utils.LogUtils.iniciar();
        com.cranesystem.crane.utils.ThemeHandler.lerConfigJson(com.cranesystem.crane.utils.ThemeHandler.arquivoConfigPath);
        com.cranesystem.crane.config.GerenciadorPostgresEmbutido.iniciarSeDisponivel();
        bancoDisponivel = InicializadorBD.inicializar();
        if (bancoDisponivel) {
            com.cranesystem.crane.services.BackupService.agendarVerificacaoBackupAutomatico();
        }
        launch(args);
    }

    private void carregarFonte(String caminhoRecurso) {
        try (var fonte = getClass().getResourceAsStream(caminhoRecurso)) {
            if (fonte != null) {
                Font.loadFont(fonte, 14);
            }
        } catch (Exception e) {
            System.err.println("Aviso: Falha ao pré-carregar fonte: " + caminhoRecurso);
        }
    }
}
