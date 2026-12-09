package com.cranesystem.crane.controller.parametros;

import com.cranesystem.crane.model.TextosPadrao;
import com.cranesystem.crane.services.TextosPadraoServices;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SessaoParametros;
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

public class TelaParametrosGeralController {
    @FXML
    private Label tituloTela;
    @FXML
    private TextArea areaTexto;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Label badgeModo;
    @FXML
    private Label subtituloDica;
    @FXML
    private ImageView icone;

    private String textoOriginal = "";
    

    private Image novoIcone;
    private TextosPadraoServices servico = new TextosPadraoServices();
    private TextosPadrao configuracoes;

    @FXML private ImageView icon1;
    @FXML private VBox main;

    @FXML
    public void initialize() {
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
        String textoJunto = "";

        if (SessaoParametros.tipoAtual == SessaoParametros.TipoTexto.CONSIDERACOES) {
            tituloTela.setText("CONSIDERAÇÕES GERAIS DE SEGURANÇA");
            if (subtituloDica != null) {
                subtituloDica.setText("Exibido na seção de Considerações Gerais do PDF. Cada linha representa um tópico.");
            }
            textoJunto = String.join("\n", configuracoes.getConsideracoes()); // por ser List<String>, tudo é juntado com uma quebra de linha
            
        } else if (SessaoParametros.tipoAtual == SessaoParametros.TipoTexto.DIREITOS_AUTORAIS) {
            tituloTela.setText("DIREITOS AUTORAIS");
            if (subtituloDica != null) {
                subtituloDica.setText("Exibido no rodapé/seção de Direitos Autorais do PDF. Cada linha representa um parágrafo.");
            }
            textoJunto = String.join("\n", configuracoes.getDirAutorais()); // por ser List<String>, tudo é juntado com uma quebra de linha
        }
        areaTexto.setText(textoJunto);
        atualizarEstadoEdicao(false, false);
    }

    @FXML
    public void editarTexto() {
        textoOriginal = areaTexto.getText();
        UIUtils.alternarModoEdicao("/images/check.png", "botao_confirmar", true, () -> clicarSalvar(), novoIcone, btnEditar, icone, areaTexto);
        atualizarEstadoEdicao(true, false);
        areaTexto.requestFocus();
    }

    @FXML
    public void cancelarEdicao() {
        areaTexto.setText(textoOriginal);
        UIUtils.alternarModoEdicao("/images/pencil.png", "botao_editar", false, () -> editarTexto(), novoIcone, btnEditar, icone, areaTexto);
        atualizarEstadoEdicao(false, false);
    }

    @FXML
    public void clicarSalvar() {
        String textoParametro = areaTexto.getText();

        if (SessaoParametros.tipoAtual == SessaoParametros.TipoTexto.CONSIDERACOES) {
            configuracoes.setConsideracoes(Arrays.asList(textoParametro.split("\n"))); // transforma o texto do TextArea de volta para List<String> quebrando pelas linhas
            
        } else if (SessaoParametros.tipoAtual == SessaoParametros.TipoTexto.DIREITOS_AUTORAIS) {
            configuracoes.setDirAutorais(Arrays.asList(textoParametro.split("\n")));   // transforma o texto do TextArea de volta para List<String> quebrando pelas linhas
        }

        servico.salvarTudo(configuracoes); // manda o serviço salvar o objeto inteiro no JSON

        UIUtils.alternarModoEdicao("/images/pencil.png", "botao_editar", false, () -> editarTexto(), novoIcone, btnEditar, icone, areaTexto);
        atualizarEstadoEdicao(false, true);
    }

    private void atualizarEstadoEdicao(boolean editando, boolean salvoAgora) {
        if (areaTexto != null) {
            areaTexto.getStyleClass().remove("parametros_caixa_de_texto_editando");
            if (editando) {
                areaTexto.getStyleClass().add("parametros_caixa_de_texto_editando");
            }
            javafx.scene.Cursor cursor = editando ? javafx.scene.Cursor.TEXT : javafx.scene.Cursor.DEFAULT;
            areaTexto.setCursor(cursor);
            javafx.scene.Node content = areaTexto.lookup(".content");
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
            btnEditar.setTooltip(new javafx.scene.control.Tooltip(editando ? "Salvar alterações" : "Editar texto"));
        }
    }
    @FXML public void clicarBotaoInicio() {
        MenuParametrosEmissaoController.resetarParaPrimeiraGuia();
        ContextoApp.getInstancia().setVoltarParaPlano(false);
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }
}
