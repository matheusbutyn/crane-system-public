package com.cranesystem.crane.controller.layout;

import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.ThemeHandler;

import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public class InterfacePrincipalController {

    @FXML private BorderPane painelPrincipal;
    @FXML private StackPane stackPanePrincipal;

    @FXML public void initialize() {
        // Garante que a preferência de tema do usuário esteja carregada antes do primeiro menu e tela
        ThemeHandler.lerConfigJson(ThemeHandler.arquivoConfigPath);

        // O controlador maestro entrega o painel para o controlador navegador
        Navegador.registrarCasca(painelPrincipal, stackPanePrincipal);

        // O maestro usa o próprio Navegador para carregar a tela inicial
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
}