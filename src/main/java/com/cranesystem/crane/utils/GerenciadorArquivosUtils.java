package com.cranesystem.crane.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import com.cranesystem.crane.config.CriacaoDeConexoes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.UUID;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

public class GerenciadorArquivosUtils {

    private static Path resolverCaminhoBase() {
        String custom = System.getProperty("crane.user.dir");
        if (custom != null && !custom.trim().isEmpty()) {
            return Paths.get(custom.trim());
        }
        String raiz = System.getProperty("user.home");
        Path localPadrao = Paths.get(raiz, "Documents", "craneSystem");

        // No Linux, respeita instalação já existente em ~/Documents/craneSystem;
        // em instalação nova, verifica XDG_DOCUMENTS_DIR (ex.: ~/Documentos) para não criar pasta paralela em inglês.
        String os = System.getProperty("os.name", "").toLowerCase();
        Path local = localPadrao;
        if (!os.contains("win") && !os.contains("mac") && !Files.isDirectory(localPadrao)) {
            Path xdgDocs = resolverXdgDocumentsLinux(raiz);
            if (xdgDocs != null && Files.isDirectory(xdgDocs)) {
                local = xdgDocs.resolve("craneSystem");
            }
        }

        Path[] legados = new Path[] {
            Paths.get(raiz, "OneDrive", "Documents", "craneSystem"),
            Paths.get(raiz, "OneDrive", "Documentos", "craneSystem")
        };
        for (Path legado : legados) {
            if (Files.isDirectory(legado) && (!Files.exists(local.resolve("configs")) || !Files.exists(local.resolve("imagens")))) {
                try {
                    migrarConteudoSeAusente(legado, local);
                } catch (Exception ignored) {
                }
                break;
            }
        }
        return local;
    }

    private static Path resolverXdgDocumentsLinux(String userHome) {
        try {
            Path configXdg = Paths.get(userHome, ".config", "user-dirs.dirs");
            if (Files.isRegularFile(configXdg)) {
                for (String linha : Files.readAllLines(configXdg, java.nio.charset.StandardCharsets.UTF_8)) {
                    String t = linha.trim();
                    if (t.startsWith("XDG_DOCUMENTS_DIR=")) {
                        String valor = t.substring("XDG_DOCUMENTS_DIR=".length()).trim();
                        if (valor.startsWith("\"") && valor.endsWith("\"") && valor.length() >= 2) {
                            valor = valor.substring(1, valor.length() - 1);
                        }
                        valor = valor.replace("$HOME", userHome);
                        if (!valor.isEmpty()) {
                            return Paths.get(valor);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static Path resolverRaizImagens(Path baseLocal) {
        try {
            Path arqProps = baseLocal.resolve("configs").resolve("banco.properties");
            if (Files.isRegularFile(arqProps)) {
                java.util.Properties props = new java.util.Properties();
                try (var in = Files.newInputStream(arqProps)) {
                    props.load(in);
                }
                boolean modoRede = Boolean.parseBoolean(props.getProperty("modo_rede", "false").trim());
                String pastaCompartilhada = props.getProperty("pasta_imagens", "").trim();
                if (modoRede && !pastaCompartilhada.isEmpty()) {
                    Path rede = Paths.get(pastaCompartilhada);
                    Files.createDirectories(rede);
                    return rede;
                }
            }
        } catch (Exception e) {
            System.err.println("Aviso: não foi possível acessar pasta de imagens em rede, usando pasta local: " + e.getMessage());
        }
        return baseLocal.resolve("imagens");
    }

    private static void migrarConteudoSeAusente(Path origem, Path destino) {
        try {
            if (!Files.isDirectory(origem)) return;
            Files.createDirectories(destino);
            try (var stream = Files.walk(origem)) {
                stream.forEach(fonte -> {
                    try {
                        Path relativo = origem.relativize(fonte);
                        Path alvo = destino.resolve(relativo);
                        if (Files.isDirectory(fonte)) {
                            Files.createDirectories(alvo);
                        } else if (!Files.exists(alvo)) {
                            Files.copy(fonte, alvo);
                        }
                    } catch (Exception ignored) {
                    }
                });
            }
        } catch (Exception ignored) {
        }
    }

    public static final Path CAMINHO_BASE = resolverCaminhoBase();
    public static final Path RAIZ_IMAGENS = resolverRaizImagens(CAMINHO_BASE);
    
    public static final Path CAMINHO_EMPRESAS = RAIZ_IMAGENS.resolve("empresas");
    public static final Path CAMINHO_GUINDASTES = RAIZ_IMAGENS.resolve("guindastes");
    public static final Path CAMINHO_PLANOS = RAIZ_IMAGENS.resolve("planos");
    public static final Path CAMINHO_TABELAS_DE_CARGA = RAIZ_IMAGENS.resolve("tabelas_de_carga");
    public static final Path CAMINHO_ASSINATURAS = RAIZ_IMAGENS.resolve("assinaturas");

    static {
        try {
            Files.createDirectories(CAMINHO_EMPRESAS);
            Files.createDirectories(CAMINHO_GUINDASTES);
            Files.createDirectories(CAMINHO_PLANOS);
            Files.createDirectories(CAMINHO_TABELAS_DE_CARGA);
            Files.createDirectories(CAMINHO_ASSINATURAS);
        } catch (Exception ignored) {
        }
    }

    public static final int LIMITE_UPLOAD_MB = 15;
    public static final long LIMITE_UPLOAD_BYTES = LIMITE_UPLOAD_MB * 1024L * 1024L;
    private static final int MAX_DIMENSAO_PX = 1920;
    private static final float QUALIDADE_JPEG = 0.90f;

    /**
     * Valida se o arquivo de imagem selecionado respeita o limite máximo de tamanho (15 MB).
     * Exibe um alerta ao usuário caso o arquivo seja inválido ou exceda o limite.
     */
    public static boolean validarTamanhoImagem(File arquivo) {
        if (arquivo == null || !arquivo.exists()) {
            return false;
        }
        long tamanhoBytes = arquivo.length();
        if (tamanhoBytes <= 0) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Arquivo Inválido!",
                "O arquivo de imagem selecionado está vazio ou corrompido."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return false;
        }
        if (tamanhoBytes > LIMITE_UPLOAD_BYTES) {
            String tamanhoFormatado = String.format("%.2f MB", tamanhoBytes / (1024.0 * 1024.0)).replace('.', ',');
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Imagem Muito Pesada!",
                "O arquivo selecionado possui " + tamanhoFormatado + ", ultrapassando o limite máximo permitido de " + LIMITE_UPLOAD_MB + " MB.\n\nPor favor, escolha uma imagem mais leve."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return false;
        }
        if (!imagemEhLegivel(arquivo)) {
            AlertaGenericoDados alerta = new AlertaGenericoDados(
                "Erro",
                "Formato Não Suportado!",
                "Não foi possível ler a imagem \"" + arquivo.getName() + "\".\n\nUse um arquivo PNG ou JPG válido "
                + "(arquivos de outros formatos renomeados para .png não funcionam)."
            );
            AlertaUtils.getInstancia().alertaGenerico(alerta);
            return false;
        }
        return true;
    }

    private static boolean imagemEhLegivel(File arquivo) {
        try {
            if (ImageIO.read(arquivo) != null) {
                return true;
            }
        } catch (Exception ignored) {
        }
        Image imagemFx = new Image(arquivo.toURI().toString());
        return !imagemFx.isError() && imagemFx.getWidth() > 0;
    }

    /**
     * Abre o seletor de imagens (PNG/JPG/JPEG) e retorna o arquivo escolhido, ou null se o usuario cancelar.
     */
    public static File escolherImagem(javafx.stage.Window janela, String titulo) {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle(titulo);
        fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter("Arquivos de Imagem", "*.png", "*.jpg", "*.jpeg")
        );
        return fileChooser.showOpenDialog(janela);
    }

    /**
     * Remove um arquivo de imagem da pasta indicada sem lançar exceção caso não exista.
     */
    public static void apagarImagemSilenciosamente(Path pasta, String nomeImagem) {
        if (pasta == null || nomeImagem == null || nomeImagem.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(pasta.resolve(nomeImagem.trim()));
        } catch (Exception e) {
            LogUtils.logger().warning("Não foi possível excluir imagem '" + nomeImagem + "' em " + pasta + ": " + e.getMessage());
        }
    }

    /**
     * Resolve e retorna o {@link File} existente dentro da pasta indicada, ou {@code null} se não existir.
     * Caso o arquivo não esteja na pasta indicada mas exista no pacote padrão da aplicação (scripts/imagens),
     * realiza a sincronização automática copiando-o para a pasta de destino e o retorna.
     */
    public static File obterArquivoImagemExistente(Path pasta, String nomeImagem) {
        if (pasta == null || nomeImagem == null || nomeImagem.isBlank()) {
            return null;
        }
        String nome = nomeImagem.trim();
        File arquivo = pasta.resolve(nome).toFile();
        if (arquivo.exists()) {
            return arquivo;
        }

        // Fallback: verificar se o arquivo existe na pasta padrão da aplicação
        String subpasta = pasta.getFileName() != null ? pasta.getFileName().toString() : "";
        Path fallbackApp = resolverArquivoAplicacao("scripts", "imagens", subpasta, nome);
        if (Files.isRegularFile(fallbackApp)) {
            try {
                Files.createDirectories(pasta);
                Path dest = pasta.resolve(nome);
                if (!Files.exists(dest)) {
                    Files.copy(fallbackApp, dest);
                    return dest.toFile();
                }
            } catch (Exception ignored) {
            }
            return fallbackApp.toFile();
        }

        Path fallbackDireto = resolverArquivoAplicacao("scripts", "imagens", nome);
        if (Files.isRegularFile(fallbackDireto)) {
            try {
                Files.createDirectories(pasta);
                Path dest = pasta.resolve(nome);
                if (!Files.exists(dest)) {
                    Files.copy(fallbackDireto, dest);
                    return dest.toFile();
                }
            } catch (Exception ignored) {
            }
            return fallbackDireto.toFile();
        }

        return null;
    }

    // método que será chamado pela classe InicializadorBD
    public static void inicializarPastas() {
        criarPastaSeNaoExistir(CAMINHO_EMPRESAS);
        criarPastaSeNaoExistir(CAMINHO_GUINDASTES);
        criarPastaSeNaoExistir(CAMINHO_PLANOS);
        criarPastaSeNaoExistir(CAMINHO_TABELAS_DE_CARGA);
        criarPastaSeNaoExistir(CAMINHO_ASSINATURAS);
        if (deveCarregarDadosDeTeste()) {
            copiarImagensPadraoSeExistirem();
        }
    }

    public static Path obterDiretorioAplicacao() {
        try {
            String propAppDir = System.getProperty("crane.app.dir");
            if (propAppDir != null && !propAppDir.isBlank()) {
                Path p = Paths.get(propAppDir).toAbsolutePath().normalize();
                if (Files.isDirectory(p)) {
                    return p;
                }
            }
            String jpackagePath = System.getProperty("jpackage.app-path");
            if (jpackagePath != null && !jpackagePath.isBlank()) {
                Path exePath = Paths.get(jpackagePath).toAbsolutePath().normalize();
                if (exePath.getParent() != null) {
                    return exePath.getParent();
                }
            }
            var codeSource = GerenciadorArquivosUtils.class.getProtectionDomain().getCodeSource();
            if (codeSource != null && codeSource.getLocation() != null) {
                Path loc = Paths.get(codeSource.getLocation().toURI()).toAbsolutePath().normalize();
                Path dir = Files.isDirectory(loc) ? loc : loc.getParent();
                if (dir != null) {
                    if (dir.getFileName() != null && "app".equalsIgnoreCase(dir.getFileName().toString()) && dir.getParent() != null) {
                        return dir.getParent();
                    }
                    if (dir.getFileName() != null && "classes".equalsIgnoreCase(dir.getFileName().toString())
                            && dir.getParent() != null && dir.getParent().getParent() != null) {
                        return dir.getParent().getParent();
                    }
                    return dir;
                }
            }
        } catch (Exception ignored) {
        }
        return Paths.get("").toAbsolutePath().normalize();
    }

    public static Path resolverArquivoAplicacao(String primeiro, String... mais) {
        Path relativo = Paths.get(primeiro, mais);
        Path noDirAtual = relativo.toAbsolutePath().normalize();
        if (Files.exists(noDirAtual)) {
            return noDirAtual;
        }
        Path baseApp = obterDiretorioAplicacao();
        Path naBaseApp = baseApp.resolve(relativo).normalize();
        if (Files.exists(naBaseApp)) {
            return naBaseApp;
        }
        Path naPastaApp = baseApp.resolve("app").resolve(relativo).normalize();
        if (Files.exists(naPastaApp)) {
            return naPastaApp;
        }
        return naBaseApp;
    }

    public static boolean deveCarregarDadosDeTeste() {
        try {
            Path configInstalacao = resolverArquivoAplicacao("config", "instalacao.properties");
            if (!Files.isRegularFile(configInstalacao)) {
                configInstalacao = CAMINHO_BASE.resolve("configs").resolve("instalacao.properties");
            }
            if (Files.isRegularFile(configInstalacao)) {
                java.util.Properties props = new java.util.Properties();
                try (var in = Files.newInputStream(configInstalacao)) {
                    props.load(in);
                }
                String val = props.getProperty("carregar_dados_teste");
                if (val != null && !val.isBlank()) {
                    return Boolean.parseBoolean(val.trim());
                }
            }
        } catch (Exception e) {
            System.err.println("Aviso ao ler configuracao de carga de teste: " + e.getMessage());
        }
        return true;
    }

    // imagens somente para carga de teste
    public static void copiarImagensPadraoSeExistirem() {
        Path pastaOrigem = resolverArquivoAplicacao("scripts", "imagens");
        if (!Files.exists(pastaOrigem)) {
            return;
        }
        copiarArquivosSeNaoExistirem(pastaOrigem.resolve("empresas"), CAMINHO_EMPRESAS);
        copiarArquivosSeNaoExistirem(pastaOrigem.resolve("guindastes"), CAMINHO_GUINDASTES);
        copiarArquivosSeNaoExistirem(pastaOrigem.resolve("planos"), CAMINHO_PLANOS);
        copiarArquivosSeNaoExistirem(pastaOrigem.resolve("tabelas_de_carga"), CAMINHO_TABELAS_DE_CARGA);
        copiarArquivosSeNaoExistirem(pastaOrigem.resolve("assinaturas"), CAMINHO_ASSINATURAS);
    }

    private static void copiarArquivosSeNaoExistirem(Path origem, Path destino) {
        if (!Files.exists(origem) || !Files.isDirectory(origem)) {
            return;
        }
        try (var stream = Files.list(origem)) {
            stream.forEach(arquivo -> {
                try {
                    Path dest = destino.resolve(arquivo.getFileName());
                    if (!Files.exists(dest)) {
                        Files.copy(arquivo, dest);
                    }
                } catch (IOException e) {
                    System.err.println("Aviso: Falha ao copiar imagem padrão: " + arquivo.getFileName());
                }
            });
        } catch (IOException e) {
            System.err.println("Aviso: Falha ao ler pasta de imagens padrão: " + origem);
        }
    }

    private static void criarPastaSeNaoExistir(Path caminho) {
        File pasta = caminho.toFile();
        if (!pasta.exists()) {
            boolean criou = pasta.mkdirs(); // mkdirs() cria todas as pastas pai junto se precisar
            if (criou) {
                System.out.println("Pasta criada com sucesso: " + pasta.getAbsolutePath());
            } else {
                System.err.println("Falha ao criar a pasta: " + pasta.getAbsolutePath());
            }
        }
    }

    public static String copiarImagemComNomeAleatorio(File arquivoOriginal, Path caminho) throws Exception {
        if (!Files.exists(caminho)) {
            Files.createDirectories(caminho);
        }

        BufferedImage bImage = ImageIO.read(arquivoOriginal);
        if (bImage == null) {
            // Fallback: tenta decodificar com o JavaFX (suporta formatos que o ImageIO não lê)
            Image imagemFx = new Image(arquivoOriginal.toURI().toString());
            if (!imagemFx.isError() && imagemFx.getWidth() > 0) {
                bImage = SwingFXUtils.fromFXImage(imagemFx, null);
            }
            if (bImage == null) {
                // Não copia mais o arquivo bruto com extensão .png: isso gerava imagens ilegíveis na tela
                throw new IOException("Formato de imagem não suportado ou arquivo corrompido: " + arquivoOriginal.getName());
            }
        }

        boolean precisouRedimensionar = bImage.getWidth() > MAX_DIMENSAO_PX || bImage.getHeight() > MAX_DIMENSAO_PX;
        ResultadoCompressao resultado = comprimirBufferedImage(bImage);
        bImage.flush();

        long tamanhoOriginal = arquivoOriginal.length();
        // Se não precisou redimensionar e o arquivo original já era menor que o comprimido, preserva os bytes originais
        if (!precisouRedimensionar && tamanhoOriginal > 0 && tamanhoOriginal <= resultado.bytes().length) {
            String extOriginal = obterExtensaoArquivo(arquivoOriginal.getName());
            String nomeFinal = gerarNomeUnico(caminho, extOriginal);
            Files.copy(arquivoOriginal.toPath(), caminho.resolve(nomeFinal), StandardCopyOption.REPLACE_EXISTING);
            return nomeFinal;
        }

        String nomeNovoFinal = gerarNomeUnico(caminho, resultado.extensao());
        Files.write(caminho.resolve(nomeNovoFinal), resultado.bytes());
        return nomeNovoFinal;
    }
    
    public static String salvarImagemComNomeAleatorio(Image imagem, Path caminho) throws IOException {
        if (!Files.exists(caminho)) {
            Files.createDirectories(caminho);
        }
        BufferedImage bImage = SwingFXUtils.fromFXImage(imagem, null);
        if (bImage == null) {
            throw new IOException("Não foi possível converter a imagem para salvamento.");
        }

        ResultadoCompressao resultado = comprimirBufferedImage(bImage);
        bImage.flush();

        String nomeNovoFinal = gerarNomeUnico(caminho, resultado.extensao());
        Files.write(caminho.resolve(nomeNovoFinal), resultado.bytes());
        return nomeNovoFinal;
    }

    private record ResultadoCompressao(byte[] bytes, String extensao) {}

    private static ResultadoCompressao comprimirBufferedImage(BufferedImage original) throws IOException {
        boolean temTransparencia = possuiTransparenciaReal(original);
        BufferedImage processada = redimensionarSeNecessario(original, temTransparencia);

        if (temTransparencia) {
            byte[] pngBytes = codificarPngOtimizado(processada);
            if (processada != original) processada.flush();
            return new ResultadoCompressao(pngBytes, ".png");
        } else {
            BufferedImage rgbImage = garantirFormatoRGB(processada);
            byte[] jpgBytes = codificarJpegAltaQualidade(rgbImage, QUALIDADE_JPEG);
            byte[] pngBytes = codificarPngOtimizado(rgbImage);
            if (rgbImage != processada) rgbImage.flush();
            if (processada != original) processada.flush();

            // Escolhe o formato que entregou o menor tamanho mantendo a qualidade
            if (pngBytes.length <= jpgBytes.length) {
                return new ResultadoCompressao(pngBytes, ".png");
            } else {
                return new ResultadoCompressao(jpgBytes, ".jpg");
            }
        }
    }

    private static BufferedImage redimensionarSeNecessario(BufferedImage img, boolean comAlpha) {
        int w = img.getWidth();
        int h = img.getHeight();
        if (w <= MAX_DIMENSAO_PX && h <= MAX_DIMENSAO_PX) {
            return img;
        }

        double escala = Math.min((double) MAX_DIMENSAO_PX / w, (double) MAX_DIMENSAO_PX / h);
        int novaLargura = Math.max(1, (int) Math.round(w * escala));
        int novaAltura = Math.max(1, (int) Math.round(h * escala));

        int tipo = comAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage redimensionada = new BufferedImage(novaLargura, novaAltura, tipo);
        Graphics2D g2d = redimensionada.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!comAlpha) {
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, novaLargura, novaAltura);
        }
        g2d.drawImage(img, 0, 0, novaLargura, novaAltura, null);
        g2d.dispose();
        return redimensionada;
    }

    private static BufferedImage garantirFormatoRGB(BufferedImage img) {
        if (img.getType() == BufferedImage.TYPE_INT_RGB) {
            return img;
        }
        BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return rgb;
    }

    private static boolean possuiTransparenciaReal(BufferedImage img) {
        if (!img.getColorModel().hasAlpha()) {
            return false;
        }
        int w = img.getWidth();
        int h = img.getHeight();
        int passo = Math.max(1, Math.min(w, h) / 200);
        for (int y = 0; y < h; y += passo) {
            for (int x = 0; x < w; x += passo) {
                int alpha = (img.getRGB(x, y) >>> 24) & 0xFF;
                if (alpha < 250) {
                    return true;
                }
            }
        }
        return false;
    }

    private static byte[] codificarJpegAltaQualidade(BufferedImage rgbImage, float qualidade) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) {
            ImageIO.write(rgbImage, "jpg", baos);
            return baos.toByteArray();
        }
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(qualidade);
            }
            writer.write(null, new IIOImage(rgbImage, null, null), param);
        } finally {
            writer.dispose();
        }
        return baos.toByteArray();
    }

    private static byte[] codificarPngOtimizado(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("png");
        if (!writers.hasNext()) {
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        }
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                // No PNGImageWriter do Java, 0.0f aplica nível máximo de compressão Deflate (sem perda de qualidade)
                param.setCompressionQuality(0.0f);
            }
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
        return baos.toByteArray();
    }

    private static String gerarNomeUnico(Path pasta, String extensao) {
        String nome;
        Path destino;
        do {
            nome = UUID.randomUUID().toString() + extensao;
            destino = pasta.resolve(nome);
        } while (Files.exists(destino));
        return nome;
    }

    private static String obterExtensaoArquivo(String nomeArquivo) {
        int idx = nomeArquivo.lastIndexOf('.');
        if (idx > 0 && idx < nomeArquivo.length() - 1) {
            return nomeArquivo.substring(idx).toLowerCase();
        }
        return ".png";
    }

    /**
     * Remove todos os arquivos de imagens locais em Documents/craneSystem/imagens/
     * (chamado quando o banco é recriado do zero, evitando que imagens de bases antigas
     * permaneçam no disco sem vínculo algum).
     */
    public static void limparTodasImagensLocais() {
        limparArquivosDaPasta(CAMINHO_EMPRESAS);
        limparArquivosDaPasta(CAMINHO_GUINDASTES);
        limparArquivosDaPasta(CAMINHO_PLANOS);
        limparArquivosDaPasta(CAMINHO_TABELAS_DE_CARGA);
        limparArquivosDaPasta(CAMINHO_ASSINATURAS);
        LogUtils.logger().info("Diretórios locais de imagens limpos após criação de nova base de dados.");
    }

    private static void limparArquivosDaPasta(Path pasta) {
        if (!Files.exists(pasta)) return;
        try (var stream = Files.list(pasta)) {
            stream.filter(Files::isRegularFile).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    /**
     * Realiza uma varredura cruzada entre o banco de dados e o sistema de arquivos local,
     * identificando e excluindo imagens órfãs (arquivos em disco que não estão referenciados
     * em nenhuma tabela ativa: Executor, Guindaste, Imagem_Plano e Tabela_Carga).
     * @return quantidade de arquivos órfãos excluídos.
     */
    public static int limparImagensOrfas() {
        int arquivosExcluidos = 0;
        try (Connection conn = CriacaoDeConexoes.obterConexao()) {
            Set<String> imagensEmpresas = coletarNomesImagensBanco(conn, "SELECT nome_imag FROM Executor WHERE nome_imag IS NOT NULL");
            Set<String> imagensGuindastes = coletarNomesImagensBanco(conn, "SELECT nome_imag FROM Guindaste WHERE nome_imag IS NOT NULL");
            Set<String> imagensPlanos = coletarNomesImagensBanco(conn, "SELECT nome_imag FROM Imagem_Plano WHERE nome_imag IS NOT NULL");
            Set<String> imagensTabelas = coletarNomesImagensBanco(conn, "SELECT nome_imag FROM Tabela_Carga WHERE nome_imag IS NOT NULL");
            Set<String> imagensAssinaturas = coletarNomesImagensBanco(conn, "SELECT nome_imag FROM Rigger WHERE nome_imag IS NOT NULL UNION SELECT nome_imag FROM Engenheiro WHERE nome_imag IS NOT NULL");

            arquivosExcluidos += expurgarArquivosNaoReferenciados(CAMINHO_EMPRESAS, imagensEmpresas);
            arquivosExcluidos += expurgarArquivosNaoReferenciados(CAMINHO_GUINDASTES, imagensGuindastes);
            arquivosExcluidos += expurgarArquivosNaoReferenciados(CAMINHO_PLANOS, imagensPlanos);
            arquivosExcluidos += expurgarArquivosNaoReferenciados(CAMINHO_TABELAS_DE_CARGA, imagensTabelas);
            arquivosExcluidos += expurgarArquivosNaoReferenciados(CAMINHO_ASSINATURAS, imagensAssinaturas);

            if (arquivosExcluidos > 0) {
                LogUtils.logger().info("Limpeza de imagens órfãs concluída: " + arquivosExcluidos + " arquivos obsoletos removidos do disco.");
            }
        } catch (SQLException e) {
            // Se o banco estiver indisponível, não realiza expurgo para evitar remoções incorretas
            LogUtils.logger().warning("Não foi possível verificar imagens órfãs: banco de dados inacessível (" + e.getMessage() + ").");
        }
        return arquivosExcluidos;
    }

    private static Set<String> coletarNomesImagensBanco(Connection conn, String sql) {
        Set<String> nomes = new HashSet<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String nome = rs.getString(1);
                if (nome != null && !nome.isBlank()) {
                    nomes.add(nome.trim());
                }
            }
        } catch (SQLException e) {
            LogUtils.logger().warning("Falha ao coletar referências de imagens: " + e.getMessage());
        }
        return nomes;
    }

    private static int expurgarArquivosNaoReferenciados(Path pasta, Set<String> nomesValidos) {
        if (!Files.exists(pasta)) return 0;
        int excluidos = 0;
        try (var stream = Files.list(pasta)) {
            for (Path arquivo : stream.filter(Files::isRegularFile).toList()) {
                String nomeArquivo = arquivo.getFileName().toString();
                if (!nomesValidos.contains(nomeArquivo) && !nomeArquivo.startsWith(".")) {
                    try {
                        Files.deleteIfExists(arquivo);
                        excluidos++;
                    } catch (Exception e) {
                        LogUtils.logger().warning("Não foi possível excluir arquivo órfão " + arquivo + ": " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            LogUtils.logger().warning("Erro ao listar pasta para expurgo de imagens: " + pasta + " - " + e.getMessage());
        }
        return excluidos;
    }

    /**
     * Abre um arquivo local (ex.: PDF temporário) no visualizador padrão do sistema operacional.
     */
    public static void abrirArquivoNoSistema(File arquivo) throws IOException {
        if (arquivo == null || !arquivo.exists()) {
            throw new IOException("Arquivo não encontrado para abertura: " + arquivo);
        }
        String caminho = arquivo.getAbsolutePath();
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            new ProcessBuilder("cmd", "/c", "start", "\"\"", caminho).start();
        } else if (os.contains("mac")) {
            new ProcessBuilder("open", caminho).start();
        } else {
            new ProcessBuilder("xdg-open", caminho).start();
        }
    }
}
