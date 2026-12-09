package com.cranesystem.crane.controller;

import org.junit.Test;
import static org.junit.Assert.*;
import javafx.embed.swing.JFXPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.image.Image;
import com.cranesystem.crane.controller.card.CardGuindasteController;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import java.io.File;

public class CardTest {

    private static void inicializarJavaFXOuPularSeHeadless() {
        org.junit.Assume.assumeFalse(
            "Pulando teste visual JavaFX em ambiente headless",
            java.awt.GraphicsEnvironment.isHeadless()
        );
        try {
            new JFXPanel(); // inicializa runtime JavaFX
        } catch (UnsupportedOperationException | UnsatisfiedLinkError e) {
            org.junit.Assume.assumeNoException("Ambiente sem display X11/Wayland ativo", e);
        }
    }

    @Test
    public void testCardRenderWithDefaultImage() throws Exception {
        inicializarJavaFXOuPularSeHeadless();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoGuindaste.fxml"));
        Node cardNode = loader.load();
        assertNotNull("Nó do card não pode ser nulo", cardNode);

        CardGuindasteController controller = loader.getController();
        assertNotNull("Controlador não pode ser nulo", controller);

        // Guindaste padrão presente nos testes (guindaste_7.png)
        GuindasteCardDTO dto = new GuindasteCardDTO(1, "AC 155", "guindaste_7.png", 36000, 55000, 3.0, 40.0, 6.4, 6.75, "DEMAG");
        controller.preencherDados(dto);

        Image imagem = controller.getImagem();
        assertNotNull("A imagem do guindaste deve ser carregada mesmo em novos ambientes", imagem);
    }

    @Test
    public void testCardRenderWithNullOrEmptyImage() throws Exception {
        inicializarJavaFXOuPularSeHeadless();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/card/CardGerenciamentoGuindaste.fxml"));
        loader.load();
        CardGuindasteController controller = loader.getController();

        GuindasteCardDTO dtoVazio = new GuindasteCardDTO(2, "Sem Foto", "", 10000, 20000, 2.0, 20.0, 5.0, 5.0, "DEMAG");
        controller.preencherDados(dtoVazio);
        assertNull("Guindaste com nome de imagem vazio deve retornar imagem nula", controller.getImagem());

        GuindasteCardDTO dtoNulo = new GuindasteCardDTO(3, "Sem Foto", null, 10000, 20000, 2.0, 20.0, 5.0, 5.0, "DEMAG");
        controller.preencherDados(dtoNulo);
        assertNull("Guindaste com nome de imagem nulo deve retornar imagem nula", controller.getImagem());
    }

    @Test
    public void testObterArquivoImagemExistenteFallback() {
        File arquivo = GerenciadorArquivosUtils.obterArquivoImagemExistente(
            GerenciadorArquivosUtils.CAMINHO_GUINDASTES,
            "guindaste_demo_1.png"
        );
        assertNotNull("obterArquivoImagemExistente deve encontrar a imagem padrão via fallback", arquivo);
        assertTrue("Arquivo retornado deve existir no disco", arquivo.exists());
    }
}
