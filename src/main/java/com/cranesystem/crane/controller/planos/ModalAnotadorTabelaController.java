package com.cranesystem.crane.controller.planos;

import java.util.ArrayList;
import java.util.List;

import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Controlador da ferramenta de anotação e destaque direto da tabela de carga (Mini-Paint).
 * Permite ao rigger/engenheiro destacar células de capacidade diretamente na aplicação,
 * com navegação livre (pan), zoom preciso e integração direta na tela principal.
 */
public class ModalAnotadorTabelaController {

    @FXML private VBox rootContainer;
    @FXML private ScrollPane scrollPaneCanvas;
    @FXML private StackPane contentPane;
    @FXML private Group canvasGroup;
    @FXML private Canvas canvasPrincipal;

    @FXML private ToggleButton btnFerramentaPan;
    @FXML private ToggleButton btnFerramentaRetangulo;
    @FXML private ToggleButton btnFerramentaMarcaTexto;
    @FXML private ToggleButton btnFerramentaCaneta;
    @FXML private ToggleGroup grupoFerramentas1;

    @FXML private Button btnDesfazer;
    @FXML private Button btnLimpar;
    @FXML private Slider sliderZoom;
    @FXML private Label labelZoom;
    @FXML private Label labelDica;

    @FXML private Button btnCancelar;
    @FXML private Button btnAplicar;

    private Image imagemOriginal;
    private Image imagemFinalAnotada;
    private boolean confirmado = false;

    private Runnable onFechar;
    private Runnable onAplicar;

    private enum TipoFerramenta {
        MOVER_PAN,
        RETANGULO_VERMELHO,
        RETANGULO_AZUL,
        CANETA_LIVRE
    }

    private TipoFerramenta ferramentaAtiva = TipoFerramenta.RETANGULO_VERMELHO;

    private interface AcaoDesenho {
        void renderizar(GraphicsContext gc);
    }

    private static class RetanguloAcao implements AcaoDesenho {
        final double x, y, largura, altura;
        final Color corContorno;
        final Color corPreenchimento;
        final double espessura;

        RetanguloAcao(double x, double y, double largura, double altura, Color corContorno, Color corPreenchimento, double espessura) {
            this.x = x;
            this.y = y;
            this.largura = largura;
            this.altura = altura;
            this.corContorno = corContorno;
            this.corPreenchimento = corPreenchimento;
            this.espessura = espessura;
        }

        @Override
        public void renderizar(GraphicsContext gc) {
            if (corPreenchimento != null) {
                gc.setFill(corPreenchimento);
                gc.fillRect(x, y, largura, altura);
            }
            if (corContorno != null) {
                gc.setStroke(corContorno);
                gc.setLineWidth(espessura);
                gc.strokeRect(x, y, largura, altura);
            }
        }
    }

    private static class TracoLivreAcao implements AcaoDesenho {
        final List<Point2D> pontos;
        final Color cor;
        final double espessura;

        TracoLivreAcao(List<Point2D> pontos, Color cor, double espessura) {
            this.pontos = new ArrayList<>(pontos);
            this.cor = cor;
            this.espessura = espessura;
        }

        @Override
        public void renderizar(GraphicsContext gc) {
            if (pontos.size() < 2) return;
            gc.setStroke(cor);
            gc.setLineWidth(espessura);
            gc.beginPath();
            gc.moveTo(pontos.get(0).getX(), pontos.get(0).getY());
            for (int i = 1; i < pontos.size(); i++) {
                gc.lineTo(pontos.get(i).getX(), pontos.get(i).getY());
            }
            gc.stroke();
        }
    }

    private final List<AcaoDesenho> historicoAcoes = new ArrayList<>();
    private double pontoInicialX;
    private double pontoInicialY;
    private boolean desenhando = false;
    private final List<Point2D> pontosTracoAtual = new ArrayList<>();

    // Controle de pan (navegação e arrasto da imagem)
    private boolean arrastandoPan = false;
    private double panStartX;
    private double panStartY;
    private double panStartHValue;
    private double panStartVValue;

    @FXML
    private void initialize() {
        rootContainer.getStylesheets().remove(UIUtils.lightTheme);
        rootContainer.getStylesheets().remove(UIUtils.darkTheme);
        if (ContextoApp.darkTheme) {
            rootContainer.getStylesheets().add(UIUtils.darkTheme);
        } else {
            rootContainer.getStylesheets().add(UIUtils.lightTheme);
        }

        if (grupoFerramentas1 == null) {
            grupoFerramentas1 = new ToggleGroup();
            if (btnFerramentaPan != null) btnFerramentaPan.setToggleGroup(grupoFerramentas1);
            btnFerramentaRetangulo.setToggleGroup(grupoFerramentas1);
            btnFerramentaMarcaTexto.setToggleGroup(grupoFerramentas1);
            btnFerramentaCaneta.setToggleGroup(grupoFerramentas1);
        }
        btnFerramentaRetangulo.setSelected(true);

        grupoFerramentas1.selectedToggleProperty().addListener((obs, antigo, novo) -> {
            if (novo == null) {
                btnFerramentaRetangulo.setSelected(true);
                return;
            }
            atualizarEstilosBotoesFerramenta(novo);
            if (novo == btnFerramentaPan) {
                ferramentaAtiva = TipoFerramenta.MOVER_PAN;
                atualizarDica("Mover (Pan): Clique e arraste para navegar livremente pela tabela.");
            } else if (novo == btnFerramentaRetangulo) {
                ferramentaAtiva = TipoFerramenta.RETANGULO_VERMELHO;
                atualizarDica("Caixa Vermelha: Clique e arraste para contornar em vermelho sem preenchimento (ou botão direito para mover).");
            } else if (novo == btnFerramentaMarcaTexto) {
                ferramentaAtiva = TipoFerramenta.RETANGULO_AZUL;
                atualizarDica("Caixa Azul: Clique e arraste para contornar em azul sem preenchimento (ou botão direito para mover).");
            } else if (novo == btnFerramentaCaneta) {
                ferramentaAtiva = TipoFerramenta.CANETA_LIVRE;
                atualizarDica("Caneta Livre: Desenhe anotações ou setas sobre a tabela (ou botão direito para mover).");
            }
            atualizarCursorFerramenta();
        });

        sliderZoom.valueProperty().addListener((obs, antigo, novo) -> {
            double fator = novo.doubleValue();
            atualizarTamanhoContainerZoom(fator);
            labelZoom.setText(String.format("%d%%", Math.round(fator * 100)));
        });

        // Atualiza tamanho do container quando a janela mudar de tamanho
        scrollPaneCanvas.viewportBoundsProperty().addListener((obs, antigo, novo) -> {
            if (novo != null && sliderZoom != null) {
                atualizarTamanhoContainerZoom(sliderZoom.getValue());
            }
        });

        // Zoom suave com Ctrl + Roda do Mouse, centrado na posição do cursor
        scrollPaneCanvas.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.isControlDown()) {
                event.consume();
                double zoomAtual = sliderZoom.getValue();
                double zoomDelta = event.getDeltaY() > 0 ? 0.08 : -0.08;
                double novoZoom = Math.max(sliderZoom.getMin(), Math.min(sliderZoom.getMax(), zoomAtual + zoomDelta));
                if (novoZoom == zoomAtual) return;
                zoomMantendoPonto(event.getSceneX(), event.getSceneY(), zoomAtual, novoZoom);
            }
        });

        // Atalho ESC para cancelar / voltar
        rootContainer.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                cancelar();
            }
        });

        // Listeners de mouse no Canvas
        canvasPrincipal.setOnMousePressed(this::aoPressionarMouse);
        canvasPrincipal.setOnMouseDragged(this::aoArrastarMouse);
        canvasPrincipal.setOnMouseReleased(this::aoSoltarMouse);

        // Listeners de mouse no fundo (contentPane) para permitir pan ao clicar fora do canvas
        contentPane.setOnMousePressed(this::aoPressionarFundo);
        contentPane.setOnMouseDragged(this::aoArrastarMouse);
        contentPane.setOnMouseReleased(this::aoSoltarMouse);

        atualizarCursorFerramenta();

        // sem foco o atalho ESC não dispara quando a tela está acoplada na janela principal
        rootContainer.setFocusTraversable(true);
        Platform.runLater(rootContainer::requestFocus);
    }

    /**
     * Aplica o novo zoom mantendo fixo, na tela, o ponto da imagem que está sob o cursor.
     * Os cálculos são analíticos (não dependem de um novo layout) e o scroll é ajustado
     * logo depois que o ScrollPane recalcula as barras de rolagem.
     */
    private void zoomMantendoPonto(double sceneX, double sceneY, double zoomAntigo, double zoomNovo) {
        double larguraCanvas = canvasPrincipal.getWidth();
        double alturaCanvas = canvasPrincipal.getHeight();
        double viewportW = scrollPaneCanvas.getViewportBounds().getWidth();
        double viewportH = scrollPaneCanvas.getViewportBounds().getHeight();

        Point2D cursor = contentPane.sceneToLocal(sceneX, sceneY);
        double contentWAntigo = Math.max(larguraCanvas * zoomAntigo + 80.0, viewportW);
        double contentHAntigo = Math.max(alturaCanvas * zoomAntigo + 80.0, viewportH);

        double esquerdaAntiga = scrollPaneCanvas.getHvalue() * Math.max(0, contentWAntigo - viewportW);
        double topoAntigo = scrollPaneCanvas.getVvalue() * Math.max(0, contentHAntigo - viewportH);
        double cursorNaViewX = cursor.getX() - esquerdaAntiga;
        double cursorNaViewY = cursor.getY() - topoAntigo;

        // ponto da imagem (em pixels do canvas) sob o cursor
        double imgX = (cursor.getX() - (contentWAntigo - larguraCanvas * zoomAntigo) / 2.0) / zoomAntigo;
        double imgY = (cursor.getY() - (contentHAntigo - alturaCanvas * zoomAntigo) / 2.0) / zoomAntigo;

        double contentWNovo = Math.max(larguraCanvas * zoomNovo + 80.0, viewportW);
        double contentHNovo = Math.max(alturaCanvas * zoomNovo + 80.0, viewportH);
        double novoCursorX = (contentWNovo - larguraCanvas * zoomNovo) / 2.0 + imgX * zoomNovo;
        double novoCursorY = (contentHNovo - alturaCanvas * zoomNovo) / 2.0 + imgY * zoomNovo;

        double rolavelW = contentWNovo - viewportW;
        double rolavelH = contentHNovo - viewportH;
        double novoH = rolavelW > 0 ? (novoCursorX - cursorNaViewX) / rolavelW : 0.0;
        double novoV = rolavelH > 0 ? (novoCursorY - cursorNaViewY) / rolavelH : 0.0;

        sliderZoom.setValue(zoomNovo);
        Platform.runLater(() -> {
            scrollPaneCanvas.setHvalue(Math.max(0.0, Math.min(1.0, novoH)));
            scrollPaneCanvas.setVvalue(Math.max(0.0, Math.min(1.0, novoV)));
        });
    }

    private void atualizarEstilosBotoesFerramenta(Toggle selecionado) {
        ToggleButton[] botoes = { btnFerramentaPan, btnFerramentaRetangulo, btnFerramentaMarcaTexto, btnFerramentaCaneta };
        for (ToggleButton btn : botoes) {
            if (btn == null) continue;
            btn.getStyleClass().removeAll("button_elaborar", "botao_editar");
            if (btn == selecionado) {
                btn.getStyleClass().add("button_elaborar");
            } else {
                btn.getStyleClass().add("botao_editar");
            }
        }
    }

    private void atualizarCursorFerramenta() {
        if (ferramentaAtiva == TipoFerramenta.MOVER_PAN) {
            canvasPrincipal.setCursor(Cursor.OPEN_HAND);
            contentPane.setCursor(Cursor.OPEN_HAND);
        } else {
            canvasPrincipal.setCursor(Cursor.CROSSHAIR);
            contentPane.setCursor(Cursor.DEFAULT);
        }
    }

    private void atualizarDica(String texto) {
        if (labelDica != null) {
            labelDica.setText(texto);
        }
    }

    /**
     * Ajusta o container interno do ScrollPane para que o canvas escalado
     * tenha espaço garantido e as barras de rolagem permitam alcançar 100% da imagem.
     */
    private void atualizarTamanhoContainerZoom(double fator) {
        if (canvasPrincipal == null || contentPane == null || scrollPaneCanvas == null) return;
        double larguraCanvas = canvasPrincipal.getWidth();
        double alturaCanvas = canvasPrincipal.getHeight();
        if (larguraCanvas <= 0 || alturaCanvas <= 0) return;

        canvasGroup.setScaleX(fator);
        canvasGroup.setScaleY(fator);

        double larguraScaled = larguraCanvas * fator;
        double alturaScaled = alturaCanvas * fator;

        double viewportW = scrollPaneCanvas.getViewportBounds() != null && scrollPaneCanvas.getViewportBounds().getWidth() > 0
            ? scrollPaneCanvas.getViewportBounds().getWidth()
            : 900.0;
        double viewportH = scrollPaneCanvas.getViewportBounds() != null && scrollPaneCanvas.getViewportBounds().getHeight() > 0
            ? scrollPaneCanvas.getViewportBounds().getHeight()
            : 500.0;

        // Adiciona margem de 80px para garantir respiro e que nenhum canto fique colado ou inalcançável
        double containerW = Math.max(larguraScaled + 80.0, viewportW);
        double containerH = Math.max(alturaScaled + 80.0, viewportH);

        contentPane.setMinWidth(containerW);
        contentPane.setMinHeight(containerH);
        contentPane.setPrefWidth(containerW);
        contentPane.setPrefHeight(containerH);
    }

    /**
     * Inicializa com a imagem da tabela de carga atual.
     */
    public void carregarImagem(Image imagem) {
        this.imagemOriginal = imagem;
        if (imagem != null && imagem.getWidth() > 0 && imagem.getHeight() > 0) {
            canvasPrincipal.setWidth(imagem.getWidth());
            canvasPrincipal.setHeight(imagem.getHeight());
            redesenharCompleto();

            Platform.runLater(() -> {
                double viewportW = scrollPaneCanvas.getViewportBounds() != null && scrollPaneCanvas.getViewportBounds().getWidth() > 0
                    ? scrollPaneCanvas.getViewportBounds().getWidth() - 80.0
                    : 900.0;
                double viewportH = scrollPaneCanvas.getViewportBounds() != null && scrollPaneCanvas.getViewportBounds().getHeight() > 0
                    ? scrollPaneCanvas.getViewportBounds().getHeight() - 80.0
                    : 500.0;
                double escalaLargura = viewportW / imagem.getWidth();
                double escalaAltura = viewportH / imagem.getHeight();
                double escalaIdeal = Math.min(escalaLargura, escalaAltura);
                if (escalaIdeal > 1.0) escalaIdeal = 1.0;
                if (escalaIdeal < 0.2) escalaIdeal = 0.2;

                sliderZoom.setValue(escalaIdeal);
                atualizarTamanhoContainerZoom(escalaIdeal);

                // Centraliza inicialmente o scroll
                scrollPaneCanvas.setHvalue(0.5);
                scrollPaneCanvas.setVvalue(0.5);
            });
        }
    }

    private void aoPressionarFundo(MouseEvent e) {
        // Ao clicar no fundo com qualquer botão, inicia pan
        arrastandoPan = true;
        panStartX = e.getSceneX();
        panStartY = e.getSceneY();
        panStartHValue = scrollPaneCanvas.getHvalue();
        panStartVValue = scrollPaneCanvas.getVvalue();
        contentPane.setCursor(Cursor.CLOSED_HAND);
        canvasPrincipal.setCursor(Cursor.CLOSED_HAND);
        e.consume();
    }

    private void aoPressionarMouse(MouseEvent e) {
        // Pan ativo se: ferramenta MOVER_PAN OU botão direito OU botão do meio
        if (e.getButton() == MouseButton.SECONDARY || e.getButton() == MouseButton.MIDDLE || ferramentaAtiva == TipoFerramenta.MOVER_PAN) {
            arrastandoPan = true;
            panStartX = e.getSceneX();
            panStartY = e.getSceneY();
            panStartHValue = scrollPaneCanvas.getHvalue();
            panStartVValue = scrollPaneCanvas.getVvalue();
            canvasPrincipal.setCursor(Cursor.CLOSED_HAND);
            contentPane.setCursor(Cursor.CLOSED_HAND);
            e.consume();
            return;
        }

        // Desenho com botão esquerdo
        if (e.getButton() == MouseButton.PRIMARY) {
            desenhando = true;
            pontoInicialX = e.getX();
            pontoInicialY = e.getY();
            pontosTracoAtual.clear();
            pontosTracoAtual.add(new Point2D(pontoInicialX, pontoInicialY));
            e.consume();
        }
    }

    private void aoArrastarMouse(MouseEvent e) {
        if (arrastandoPan) {
            double deltaX = e.getSceneX() - panStartX;
            double deltaY = e.getSceneY() - panStartY;

            double contentW = contentPane.getWidth();
            double contentH = contentPane.getHeight();
            double viewportW = scrollPaneCanvas.getViewportBounds().getWidth();
            double viewportH = scrollPaneCanvas.getViewportBounds().getHeight();

            double scrollableW = contentW - viewportW;
            double scrollableH = contentH - viewportH;

            if (scrollableW > 0) {
                double newH = panStartHValue - (deltaX / scrollableW);
                scrollPaneCanvas.setHvalue(Math.max(0.0, Math.min(1.0, newH)));
            }
            if (scrollableH > 0) {
                double newV = panStartVValue - (deltaY / scrollableH);
                scrollPaneCanvas.setVvalue(Math.max(0.0, Math.min(1.0, newV)));
            }
            e.consume();
            return;
        }

        if (!desenhando) return;
        double atualX = e.getX();
        double atualY = e.getY();

        if (ferramentaAtiva == TipoFerramenta.CANETA_LIVRE) {
            pontosTracoAtual.add(new Point2D(atualX, atualY));
            redesenharCompleto();
            GraphicsContext gc = canvasPrincipal.getGraphicsContext2D();
            gc.setStroke(Color.rgb(211, 47, 47, 0.60));
            gc.setLineWidth(3.0);
            gc.beginPath();
            gc.moveTo(pontosTracoAtual.get(0).getX(), pontosTracoAtual.get(0).getY());
            for (int i = 1; i < pontosTracoAtual.size(); i++) {
                gc.lineTo(pontosTracoAtual.get(i).getX(), pontosTracoAtual.get(i).getY());
            }
            gc.stroke();
        } else {
            redesenharCompleto();
            GraphicsContext gc = canvasPrincipal.getGraphicsContext2D();

            double xMin = Math.min(pontoInicialX, atualX);
            double yMin = Math.min(pontoInicialY, atualY);
            double largura = Math.abs(atualX - pontoInicialX);
            double altura = Math.abs(atualY - pontoInicialY);

            if (ferramentaAtiva == TipoFerramenta.RETANGULO_VERMELHO) {
                gc.setStroke(Color.rgb(229, 57, 53, 1.0));
                gc.setLineWidth(3.0);
                gc.strokeRect(xMin, yMin, largura, altura);
            } else if (ferramentaAtiva == TipoFerramenta.RETANGULO_AZUL) {
                gc.setStroke(Color.rgb(25, 118, 210, 1.0));
                gc.setLineWidth(3.0);
                gc.strokeRect(xMin, yMin, largura, altura);
            }
        }
        e.consume();
    }

    private void aoSoltarMouse(MouseEvent e) {
        if (arrastandoPan) {
            arrastandoPan = false;
            atualizarCursorFerramenta();
            e.consume();
            return;
        }

        if (!desenhando) return;
        desenhando = false;
        double finalX = e.getX();
        double finalY = e.getY();

        if (ferramentaAtiva == TipoFerramenta.CANETA_LIVRE) {
            pontosTracoAtual.add(new Point2D(finalX, finalY));
            if (pontosTracoAtual.size() >= 2) {
                historicoAcoes.add(new TracoLivreAcao(pontosTracoAtual, Color.rgb(211, 47, 47, 0.85), 3.0));
            }
        } else {
            double xMin = Math.min(pontoInicialX, finalX);
            double yMin = Math.min(pontoInicialY, finalY);
            double largura = Math.abs(finalX - pontoInicialX);
            double altura = Math.abs(finalY - pontoInicialY);

            if (largura > 4 && altura > 4) {
                if (ferramentaAtiva == TipoFerramenta.RETANGULO_VERMELHO) {
                    historicoAcoes.add(new RetanguloAcao(
                        xMin, yMin, largura, altura,
                        Color.rgb(229, 57, 53, 1.0),
                        null,
                        3.0
                    ));
                } else if (ferramentaAtiva == TipoFerramenta.RETANGULO_AZUL) {
                    historicoAcoes.add(new RetanguloAcao(
                        xMin, yMin, largura, altura,
                        Color.rgb(25, 118, 210, 1.0),
                        null,
                        3.0
                    ));
                }
            }
        }
        pontosTracoAtual.clear();
        redesenharCompleto();
        e.consume();
    }

    private void redesenharCompleto() {
        GraphicsContext gc = canvasPrincipal.getGraphicsContext2D();
        gc.clearRect(0, 0, canvasPrincipal.getWidth(), canvasPrincipal.getHeight());

        if (imagemOriginal != null) {
            gc.drawImage(imagemOriginal, 0, 0, canvasPrincipal.getWidth(), canvasPrincipal.getHeight());
        }

        for (AcaoDesenho acao : historicoAcoes) {
            acao.renderizar(gc);
        }
    }

    @FXML
    private void desfazer() {
        if (!historicoAcoes.isEmpty()) {
            historicoAcoes.remove(historicoAcoes.size() - 1);
            redesenharCompleto();
        }
    }

    @FXML
    private void limpar() {
        historicoAcoes.clear();
        redesenharCompleto();
    }

    @FXML
    private void resetaZoom() {
        sliderZoom.setValue(1.0);
        scrollPaneCanvas.setHvalue(0.5);
        scrollPaneCanvas.setVvalue(0.5);
    }

    @FXML
    private void ajustarAoTamanho() {
        if (imagemOriginal == null || scrollPaneCanvas == null) return;
        double viewportW = scrollPaneCanvas.getViewportBounds() != null && scrollPaneCanvas.getViewportBounds().getWidth() > 0
            ? scrollPaneCanvas.getViewportBounds().getWidth() - 80.0
            : 900.0;
        double viewportH = scrollPaneCanvas.getViewportBounds() != null && scrollPaneCanvas.getViewportBounds().getHeight() > 0
            ? scrollPaneCanvas.getViewportBounds().getHeight() - 80.0
            : 500.0;
        if (viewportW <= 0 || viewportH <= 0) return;

        double escalaLargura = viewportW / imagemOriginal.getWidth();
        double escalaAltura = viewportH / imagemOriginal.getHeight();
        double escalaIdeal = Math.min(escalaLargura, escalaAltura);
        if (escalaIdeal > 2.5) escalaIdeal = 2.5;
        if (escalaIdeal < 0.2) escalaIdeal = 0.2;

        sliderZoom.setValue(escalaIdeal);
        scrollPaneCanvas.setHvalue(0.5);
        scrollPaneCanvas.setVvalue(0.5);
    }

    @FXML
    private void aplicar() {
        redesenharCompleto();

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage snap = new WritableImage((int) canvasPrincipal.getWidth(), (int) canvasPrincipal.getHeight());
        canvasPrincipal.snapshot(params, snap);

        this.imagemFinalAnotada = snap;
        this.confirmado = true;
        if (onAplicar != null) {
            onAplicar.run();
        }
        fecharJanela();
    }

    @FXML
    private void cancelar() {
        // evita perder marcações por clique/ESC acidental
        if (!historicoAcoes.isEmpty()) {
            AlertaPedirConfirmacaoDados dados = new AlertaPedirConfirmacaoDados(
                "Marcações não aplicadas",
                "Existem marcações que ainda não foram aplicadas na tabela.",
                "AVISO:",
                null,
                null,
                "Se sair agora, todas as marcações feitas serão perdidas.",
                null,
                null,
                null,
                "CONTINUAR EDITANDO",
                "DESCARTAR MARCAÇÕES"
            );
            boolean continuarEditando = AlertaUtils.getInstancia().pedirConfirmacao(dados);
            if (continuarEditando) {
                return;
            }
        }
        this.confirmado = false;
        fecharJanela();
    }

    private void fecharJanela() {
        if (onFechar != null) {
            onFechar.run();
        } else {
            Stage stage = (Stage) rootContainer.getScene().getWindow();
            if (stage != null) {
                stage.close();
            }
        }
    }

    public void setOnFechar(Runnable onFechar) {
        this.onFechar = onFechar;
    }

    public void setOnAplicar(Runnable onAplicar) {
        this.onAplicar = onAplicar;
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public Image getImagemFinalAnotada() {
        return imagemFinalAnotada;
    }
}
