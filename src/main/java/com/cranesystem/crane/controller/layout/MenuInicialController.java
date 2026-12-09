package com.cranesystem.crane.controller.layout;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.controller.backup.MenuBackupController;
import com.cranesystem.crane.controller.parametros.MenuParametrosEmissaoController;
import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.services.RascunhoPlanoService;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AjudaUtils;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class MenuInicialController {
    @FXML private Button btnNovoPlano;
    @FXML private ImageView novoPlanoImage;
    @FXML private ImageView icon;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private Button btnAjuda;
    @FXML private ImageView iconAjuda;
    @FXML private VBox main;

    @FXML private void initialize() {
        atualizarBotaoNovo();
        main.getStylesheets().remove(UIUtils.lightTheme);
        main.getStylesheets().remove(UIUtils.darkTheme);
        if (ContextoApp.darkTheme) {
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon, true);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
            UIUtils.inverterCor(icon3, true);
            if (iconAjuda != null) {
                UIUtils.inverterCor(iconAjuda, true);
            }
        } else {
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        if (btnAjuda != null) {
            btnAjuda.setTooltip(new javafx.scene.control.Tooltip("Ajuda e manual do usuário"));
        }
    }

    @FXML private void atualizarBotaoNovo() {
        if (ContextoApp.getInstancia().getSessaoPlano() != null || RascunhoPlanoService.existeRascunho()) {
            btnNovoPlano.setText("CONTINUAR PLANO");
            novoPlanoImage.setImage(CacheImagensUtils.CONTINUAR);
            if (ContextoApp.darkTheme) {
                UIUtils.inverterCor(novoPlanoImage, true);
            }
        } else {
            btnNovoPlano.setText("NOVO PLANO");
            novoPlanoImage.setImage(CacheImagensUtils.PLUS_PRETO);
            if (ContextoApp.darkTheme) {
                UIUtils.inverterCor(novoPlanoImage, true);
            }
        }
    }

    @FXML public void novoPlano() {
        com.cranesystem.crane.utils.GerenciadorRascunhosUI.abrirOuIniciarPlano(this::atualizarBotaoNovo);
    }

    @FXML public void clicarBotaoGestaoPlanos() {
        // carrega a tela de gestão de planos
        Navegador.trocarTela("layout/MenuGestaoPlanos.fxml", "layout/TelaGestaoPlanos.fxml");
    }

    @FXML public void clicarBotaoParametrosEmissao() {
        // carrega a tela de parametros de emissao
        MenuParametrosEmissaoController.resetarParaPrimeiraGuia();
        Navegador.trocarTela("parametros/MenuParametrosEmissao.fxml", "parametros/TelaLegendas.fxml");
    }

    @FXML public void clicarBotaoSegurancaDados() {
        // carrega a tela de segurança de dados
        MenuBackupController.resetarParaPrimeiraGuia();
        Navegador.trocarTela("backup/MenuBackup.fxml", "backup/TelaExportarBackup.fxml");
    }

    @FXML public void clicarBotaoConsultarPlanos() {
        Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
    }

    @FXML public void clicarBotaoEquipamento() {
        Navegador.trocarTela("gerenciamento/equipamento/MenuGerenciarEquipamento.fxml", "gerenciamento/equipamento/TelaGerenciarEquipamento.fxml");
    }

    @FXML public void clicarBotaoGuindaste() {
        Navegador.trocarTela("gerenciamento/guindaste/MenuGerenciarGuindaste.fxml", "gerenciamento/guindaste/TelaGerenciarGuindaste.fxml");
    }

    @FXML public void clicarBotaoEmpresas() {
        Navegador.trocarTela("gerenciamento/empresas/MenuGerenciarEmpresas.fxml", "gerenciamento/empresas/TelaGerenciarEmpresas.fxml");
    }

    @FXML public void clicarBotaoResponsavel() {
        Navegador.trocarTela("gerenciamento/responsavel/MenuGerenciarResponsavel.fxml", "gerenciamento/responsavel/TelaGerenciarResponsavel.fxml");
    }

    @FXML public void clicarBotaoAjuda() {
        AjudaUtils.abrirManualUsuario();
    }
}
