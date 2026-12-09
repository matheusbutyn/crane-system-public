package com.cranesystem.crane.controller.parametros;

import com.cranesystem.crane.model.TextosPadrao;
import com.cranesystem.crane.services.TextosPadraoServices;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import java.util.Arrays;

public class TelaLegendasController {
    @FXML
    private Label tituloTela;
    @FXML
    private TextArea areaVariaveis;
    @FXML
    private TextArea areaObservacoes;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Label badgeModo;
    @FXML
    private ImageView icone;

    private String variaveisOriginal = "";
    private String observacoesOriginal = "";
    

    private Image novoIcone;
    private TextosPadraoServices servico = new TextosPadraoServices();
    private TextosPadrao configuracoes;

    @FXML private ImageView icon1;
    @FXML private VBox main;

    @FXML
    public void initialize() {
        MenuParametrosEmissaoController.legenda = true;
        MenuParametrosEmissaoController.consideracoes = false;
        MenuParametrosEmissaoController.direitos = false;
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        configuracoes = servico.carregarTudo();
        String variaveisJuntas = String.join("\n", configuracoes.getLegVariaveis()); // por ser List<String>, tudo é juntado com uma quebra de linha
        areaVariaveis.setText(variaveisJuntas);
        String observacoesJuntas = String.join("\n", configuracoes.getLegObservacoes()); // por ser List<String>, tudo é juntado com uma quebra de linha
        areaObservacoes.setText(observacoesJuntas);
        atualizarEstadoEdicao(false, false);
    }

    @FXML
    public void editarTextos() {
        variaveisOriginal = areaVariaveis.getText();
        observacoesOriginal = areaObservacoes.getText();
        UIUtils.alternarModoEdicao("/images/check.png", "botao_confirmar", true, () -> clicarSalvar(),
            novoIcone, btnEditar, icone, areaVariaveis, areaObservacoes);
        atualizarEstadoEdicao(true, false);
        areaVariaveis.requestFocus();
    }

    @FXML
    public void cancelarEdicao() {
        areaVariaveis.setText(variaveisOriginal);
        areaObservacoes.setText(observacoesOriginal);
        UIUtils.alternarModoEdicao("/images/pencil.png", "botao_editar", false, () -> editarTextos(),
            novoIcone, btnEditar, icone, areaVariaveis, areaObservacoes);
        atualizarEstadoEdicao(false, false);
    }

    @FXML
    public void clicarSalvar() {
        String textoVariaveis = areaVariaveis.getText();
        String textoObservacoes = areaObservacoes.getText();
        configuracoes.setLegVariaveis(Arrays.asList(textoVariaveis.split("\n"))); // transforma o texto do TextArea de volta para List<String> quebrando pelas linhas
        configuracoes.setLegObservacoes(Arrays.asList(textoObservacoes.split("\n"))); // transforma o texto do TextArea de volta para List<String> quebrando pelas linhas

        servico.salvarTudo(configuracoes); // manda o serviço salvar o objeto inteiro no JSON

        UIUtils.alternarModoEdicao("/images/pencil.png", "botao_editar", false, () -> editarTextos(),
            novoIcone, btnEditar, icone, areaVariaveis, areaObservacoes);
        atualizarEstadoEdicao(false, true);
    }

    private void atualizarEstadoEdicao(boolean editando, boolean salvoAgora) {
        javafx.scene.Cursor cursor = editando ? javafx.scene.Cursor.TEXT : javafx.scene.Cursor.DEFAULT;
        for (TextArea area : new TextArea[] { areaVariaveis, areaObservacoes }) {
            if (area == null) continue;
            area.getStyleClass().remove("parametros_caixa_de_texto_editando");
            if (editando) {
                area.getStyleClass().add("parametros_caixa_de_texto_editando");
            }
            area.setCursor(cursor);
            javafx.scene.Node content = area.lookup(".content");
            if (content != null) {
                content.setCursor(cursor);
            }
        }
        if (btnCancelar != null) {
            btnCancelar.setVisible(editando);
            btnCancelar.setManaged(editando);
        }
        if (badgeModo != null) {
            if (editando) {
                badgeModo.setText("EDITANDO");
                badgeModo.setStyle("-fx-background-color: rgba(83,68,223,0.22); -fx-text-fill: #6c63ff; -fx-background-radius: 6; -fx-padding: 4 10 4 10; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px;");
            } else if (salvoAgora) {
                badgeModo.setText("ALTERAÇÕES SALVAS");
                badgeModo.setStyle("-fx-background-color: rgba(46,204,113,0.22); -fx-text-fill: #2ecc71; -fx-background-radius: 6; -fx-padding: 4 10 4 10; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px;");
            } else {
                badgeModo.setText("SOMENTE LEITURA");
                badgeModo.setStyle("-fx-background-color: rgba(128,128,128,0.18); -fx-background-radius: 6; -fx-padding: 4 10 4 10; -fx-font-family: 'Montserrat Bold'; -fx-font-size: 11px;");
            }
        }
        if (btnEditar != null) {
            btnEditar.setTooltip(new javafx.scene.control.Tooltip(editando ? "Salvar alterações" : "Editar legendas"));
        }
    }
    @FXML public void clicarBotaoInicio() {
        MenuParametrosEmissaoController.resetarParaPrimeiraGuia();
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
}
