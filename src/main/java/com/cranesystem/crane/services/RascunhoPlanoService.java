package com.cranesystem.crane.services;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

public class RascunhoPlanoService {

    public static final String ID_LEGADO = "legado";
    private static Path pastaBaseCustomizada = null;

    public static synchronized void setPastaBaseCustomizada(Path pasta) {
        pastaBaseCustomizada = pasta;
    }

    public static Path getPastaRascunhos() {
        if (pastaBaseCustomizada != null) {
            return pastaBaseCustomizada;
        }
        return Paths.get(GerenciadorArquivosUtils.CAMINHO_BASE.toString(), "rascunhos");
    }

    public static Path getArquivoRascunhoLegado() {
        return getPastaRascunhos().resolve("rascunho_plano.json");
    }

    public static Path getArquivoRascunho(String id) {
        if (id == null || id.isBlank() || ID_LEGADO.equals(id)) {
            return getArquivoRascunhoLegado();
        }
        String seguro = id.replaceAll("[^a-zA-Z0-9_-]", "");
        return getPastaRascunhos().resolve("rascunho_" + seguro + ".json");
    }

    public static Path getPastaImagensRascunho(String id) {
        if (id == null || id.isBlank() || ID_LEGADO.equals(id)) {
            return getPastaRascunhos().resolve("imagens");
        }
        String seguro = id.replaceAll("[^a-zA-Z0-9_-]", "");
        return getPastaRascunhos().resolve("imagens").resolve(seguro);
    }

    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .setPrettyPrinting()
        .create();

    public record ResumoRascunho(
        String id,
        String descricao,
        String etapaLegivel,
        String telaAtual,
        LocalDateTime dataHoraSalvo
    ) {}

    public static class RascunhoDados {
        public String idRascunho;
        public LocalDateTime dataHoraSalvo;
        public String telaAtual;
        public PlanoRiggingEntity plano;
        public ConfiguracaoPlanoEntity configuracao;
        public RiggerEntity riggerTerceiro;
        public List<PlanoEquipamentoEntity> equipamentosPlano;
        public boolean emEdicao;
        public boolean imagemTabelaOverride;
        public boolean imagemVistaFOverride;
        public boolean imagemVistaLOverride;
        public boolean imagemVistaAOverride;
        public boolean imagemVista3Override;
        public boolean temImagemTabela;
        public boolean temImagemAerea;
        public boolean temImagemFrontal;
        public boolean temImagemLateral;
        public boolean temImagem3D;
    }

    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return src == null ? null : new JsonPrimitive(src.format(FORMATTER));
        }
        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return (json == null || json.getAsString().isBlank()) ? null : LocalDateTime.parse(json.getAsString(), FORMATTER);
        }
    }

    /**
     * Verifica se a sessão contém algum dado relevante preenchido pelo usuário,
     * evitando criar rascunhos em branco via auto-save recém-aberto.
     */
    public static boolean temDadosRelevantes(SessaoPlanoDTO sessao) {
        if (sessao == null || sessao.getEmVisualizacao()) return false;
        if (sessao.getIdRascunho() != null && !sessao.getIdRascunho().isBlank()) return true;
        PlanoRiggingEntity p = sessao.getPlano();
        if (p != null) {
            if (naoVazio(p.getLocal()) || naoVazio(p.getDescObjeto()) || naoVazio(p.getDescMargObjeto())
                    || naoVazio(p.getDescCarga()) || p.getCodGuind() != null
                    || p.getCodExec() != null || p.getCodSolicit() != null) {
                return true;
            }
        }
        return sessao.getEquipamentosPlano() != null && !sessao.getEquipamentosPlano().isEmpty();
    }

    private static boolean naoVazio(String s) {
        return s != null && !s.isBlank();
    }

    public static synchronized boolean salvarRascunho(SessaoPlanoDTO sessao, String telaAtual) {
        if (sessao == null || sessao.getEmVisualizacao()) {
            return false;
        }

        try {
            String id = sessao.getIdRascunho();
            if (id == null || id.isBlank()) {
                id = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
                sessao.setIdRascunho(id);
            }

            Path pastaRascunhos = getPastaRascunhos();
            Path pastaImagens = getPastaImagensRascunho(id);
            Files.createDirectories(pastaRascunhos);
            Files.createDirectories(pastaImagens);

            RascunhoDados dados = new RascunhoDados();
            dados.idRascunho = id;
            dados.dataHoraSalvo = LocalDateTime.now();
            String telaResolvida = (telaAtual != null && !telaAtual.isBlank()) ? telaAtual : sessao.getCaminhoTelaAtual();
            dados.telaAtual = telaResolvida;
            sessao.setCaminhoTelaAtual(telaResolvida);
            dados.plano = sessao.getPlano();
            dados.configuracao = sessao.getConfiguracao();
            dados.riggerTerceiro = sessao.getRiggerTerceiro();
            dados.equipamentosPlano = sessao.getEquipamentosPlano();
            dados.emEdicao = sessao.getEmEdicao();
            dados.imagemTabelaOverride = sessao.isImagemTabelaOverride();
            dados.imagemVistaFOverride = sessao.isImagemVistaFOverride();
            dados.imagemVistaLOverride = sessao.isImagemVistaLOverride();
            dados.imagemVistaAOverride = sessao.isImagemVistaAOverride();
            dados.imagemVista3Override = sessao.isImagemVista3Override();

            dados.temImagemTabela = salvarImagemTemporaria(sessao.getImagemTabelaTemp(), pastaImagens, "tabela_temp.png");
            dados.temImagemAerea = salvarImagemTemporaria(sessao.getImagemAereaTemp(), pastaImagens, "vista_aerea_temp.png");
            dados.temImagemFrontal = salvarImagemTemporaria(sessao.getImagemFrontalTemp(), pastaImagens, "vista_frontal_temp.png");
            dados.temImagemLateral = salvarImagemTemporaria(sessao.getImagemLateralTemp(), pastaImagens, "vista_lateral_temp.png");
            dados.temImagem3D = salvarImagemTemporaria(sessao.getImagem3DTemp(), pastaImagens, "vista_3d_temp.png");

            Path arquivoRascunho = getArquivoRascunho(id);
            try (Writer writer = new FileWriter(arquivoRascunho.toFile(), StandardCharsets.UTF_8)) {
                GSON.toJson(dados, writer);
            }
            return true;
        } catch (Exception e) {
            System.err.println("Erro ao salvar rascunho de plano: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private static boolean salvarImagemTemporaria(Image fxImage, Path pastaImagens, String nomeArquivo) {
        if (fxImage == null) {
            return false;
        }
        try {
            BufferedImage bImage = SwingFXUtils.fromFXImage(fxImage, null);
            if (bImage != null) {
                File destino = pastaImagens.resolve(nomeArquivo).toFile();
                return ImageIO.write(bImage, "png", destino);
            }
        } catch (Exception e) {
            System.err.println("Erro ao salvar imagem temporaria do rascunho (" + nomeArquivo + "): " + e.getMessage());
        }
        return false;
    }

    /**
     * Lista todos os rascunhos salvos em disco ordenados do mais recente para o mais antigo.
     */
    public static synchronized List<ResumoRascunho> listarRascunhos() {
        List<ResumoRascunho> lista = new ArrayList<>();
        Path pasta = getPastaRascunhos();
        if (!Files.isDirectory(pasta)) {
            return lista;
        }

        File[] arquivos = pasta.toFile().listFiles((dir, nome) -> nome.endsWith(".json") && nome.startsWith("rascunho_"));
        if (arquivos == null) {
            return lista;
        }

        for (File arq : arquivos) {
            if (arq.length() == 0) continue;
            String nome = arq.getName();
            String id;
            if ("rascunho_plano.json".equals(nome)) {
                id = ID_LEGADO;
            } else {
                id = nome.substring("rascunho_".length(), nome.length() - ".json".length());
            }
            RascunhoDados dados = lerDadosArquivo(arq.toPath());
            if (dados != null) {
                String idFinal = (dados.idRascunho != null && !dados.idRascunho.isBlank()) ? dados.idRascunho : id;
                String tela = (dados.telaAtual != null && !dados.telaAtual.isBlank()) ? dados.telaAtual : "planos/TelaIdentificacaoPlano.fxml";
                lista.add(new ResumoRascunho(
                    idFinal,
                    montarDescricao(dados),
                    traduzirEtapa(tela),
                    tela,
                    dados.dataHoraSalvo
                ));
            }
        }

        lista.sort(Comparator.comparing(
            (ResumoRascunho r) -> r.dataHoraSalvo() != null ? r.dataHoraSalvo() : LocalDateTime.MIN
        ).reversed());
        return lista;
    }

    public static synchronized boolean existeRascunho() {
        return !listarRascunhos().isEmpty();
    }

    private static RascunhoDados lerDadosArquivo(Path arquivo) {
        if (arquivo == null || !Files.isRegularFile(arquivo) || arquivo.toFile().length() == 0) {
            return null;
        }
        try (Reader reader = new FileReader(arquivo.toFile(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, RascunhoDados.class);
        } catch (Exception e) {
            System.err.println("Erro ao ler dados do rascunho (" + arquivo.getFileName() + "): " + e.getMessage());
            return null;
        }
    }

    public static synchronized RascunhoDados lerDadosRascunho() {
        List<ResumoRascunho> todos = listarRascunhos();
        if (todos.isEmpty()) {
            return null;
        }
        return lerDadosArquivo(getArquivoRascunho(todos.get(0).id()));
    }

    public static synchronized RascunhoDados lerDadosRascunho(String id) {
        return lerDadosArquivo(getArquivoRascunho(id));
    }

    public static synchronized SessaoPlanoDTO carregarRascunho() {
        List<ResumoRascunho> todos = listarRascunhos();
        if (todos.isEmpty()) {
            return null;
        }
        return carregarRascunho(todos.get(0).id());
    }

    public static synchronized SessaoPlanoDTO carregarRascunho(String id) {
        RascunhoDados dados = lerDadosArquivo(getArquivoRascunho(id));
        if (dados == null) {
            return null;
        }

        SessaoPlanoDTO sessao = new SessaoPlanoDTO();
        sessao.setIdRascunho((dados.idRascunho != null && !dados.idRascunho.isBlank()) ? dados.idRascunho : id);
        if (dados.plano != null) {
            sessao.setPlano(dados.plano);
        }
        if (dados.configuracao != null) {
            sessao.setConfiguracao(dados.configuracao);
        }
        if (dados.riggerTerceiro != null) {
            sessao.setRiggerTerceiro(dados.riggerTerceiro);
        }
        if (dados.equipamentosPlano != null) {
            sessao.setEquipamentosPlano(dados.equipamentosPlano);
        }
        sessao.setEmEdicao(dados.emEdicao);
        sessao.setCaminhoTelaAtual(dados.telaAtual);
        sessao.setImagemTabelaOverride(dados.imagemTabelaOverride);
        sessao.setImagemVistaFOverride(dados.imagemVistaFOverride);
        sessao.setImagemVistaLOverride(dados.imagemVistaLOverride);
        sessao.setImagemVistaAOverride(dados.imagemVistaAOverride);
        sessao.setImagemVista3Override(dados.imagemVista3Override);

        Path pastaImagens = getPastaImagensRascunho(id);
        if (dados.temImagemTabela) {
            sessao.setImagemTabelaTemp(carregarImagemTemporaria(pastaImagens, "tabela_temp.png"));
        }
        if (dados.temImagemAerea) {
            sessao.setImagemAereaTemp(carregarImagemTemporaria(pastaImagens, "vista_aerea_temp.png"));
        }
        if (dados.temImagemFrontal) {
            sessao.setImagemFrontalTemp(carregarImagemTemporaria(pastaImagens, "vista_frontal_temp.png"));
        }
        if (dados.temImagemLateral) {
            sessao.setImagemLateralTemp(carregarImagemTemporaria(pastaImagens, "vista_lateral_temp.png"));
        }
        if (dados.temImagem3D) {
            sessao.setImagem3DTemp(carregarImagemTemporaria(pastaImagens, "vista_3d_temp.png"));
        }

        return sessao;
    }

    private static Image carregarImagemTemporaria(Path pastaImagens, String nomeArquivo) {
        Path caminho = pastaImagens.resolve(nomeArquivo);
        if (Files.exists(caminho)) {
            try {
                return new Image(caminho.toUri().toString());
            } catch (Exception e) {
                System.err.println("Erro ao carregar imagem temporaria (" + nomeArquivo + "): " + e.getMessage());
            }
        }
        return null;
    }

    public static synchronized String obterTelaSalva() {
        RascunhoDados dados = lerDadosRascunho();
        if (dados != null && dados.telaAtual != null && !dados.telaAtual.isBlank()) {
            return dados.telaAtual;
        }
        return "planos/TelaIdentificacaoPlano.fxml";
    }

    public static synchronized String obterTelaSalva(String id) {
        RascunhoDados dados = lerDadosRascunho(id);
        if (dados != null && dados.telaAtual != null && !dados.telaAtual.isBlank()) {
            return dados.telaAtual;
        }
        return "planos/TelaIdentificacaoPlano.fxml";
    }

    public static synchronized LocalDateTime obterDataHoraRascunho() {
        RascunhoDados dados = lerDadosRascunho();
        return dados != null ? dados.dataHoraSalvo : null;
    }

    public static synchronized String obterDescricaoRascunho() {
        return montarDescricao(lerDadosRascunho());
    }

    private static String montarDescricao(RascunhoDados dados) {
        if (dados == null || dados.plano == null) {
            return "Plano em elaboração";
        }
        String sigla = dados.plano.getSiglaPlano();
        String descObjeto = dados.plano.getDescObjeto();
        String descCarga = dados.plano.getDescCarga();

        StringBuilder sb = new StringBuilder();
        if (sigla != null && !sigla.isBlank()) {
            sb.append(sigla.trim());
        }
        if (descObjeto != null && !descObjeto.isBlank()) {
            if (!sb.isEmpty()) sb.append(" - ");
            sb.append(descObjeto.trim());
        } else if (descCarga != null && !descCarga.isBlank()) {
            if (!sb.isEmpty()) sb.append(" - ");
            sb.append(descCarga.trim());
        }
        return sb.isEmpty() ? "Plano em elaboração" : sb.toString();
    }

    public static String traduzirEtapa(String caminhoTela) {
        if (caminhoTela == null) return "1. Identificação";
        if (caminhoTela.contains("TelaGuindastePlano")) return "2. Guindaste";
        if (caminhoTela.contains("TelaEquipamentosPlano")) return "3. Equipamentos";
        if (caminhoTela.contains("TelaParametrosOperacionaisPlano")) return "4. Parâmetros Operacionais";
        if (caminhoTela.contains("TelaMomentoCargaPlano")) return "5. Momento de Carga";
        if (caminhoTela.contains("TelaEstudoEmpiricoPlano")) return "6. Estudo Empírico";
        if (caminhoTela.contains("TelaAmarracaoPlano")) return "7. Amarração";
        if (caminhoTela.contains("TelaVistasPlano")) return "8. Vistas";
        if (caminhoTela.contains("TelaFinalizacaoPlano")) return "9. Finalização";
        return "1. Identificação";
    }

    public static synchronized void excluirRascunho(String id) {
        if (id == null || id.isBlank()) return;
        try {
            Files.deleteIfExists(getArquivoRascunho(id));
            Path pastaImagens = getPastaImagensRascunho(id);
            if (Files.isDirectory(pastaImagens)) {
                File[] arquivos = pastaImagens.toFile().listFiles();
                if (arquivos != null) {
                    for (File f : arquivos) {
                        if (f.isFile()) {
                            f.delete();
                        }
                    }
                }
                if (!ID_LEGADO.equals(id)) {
                    pastaImagens.toFile().delete();
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao excluir rascunho (" + id + "): " + e.getMessage());
        }
    }

    public static synchronized void excluirRascunhoDaSessao(SessaoPlanoDTO sessao) {
        if (sessao != null && sessao.getIdRascunho() != null) {
            excluirRascunho(sessao.getIdRascunho());
            sessao.setIdRascunho(null);
        }
    }

    public static synchronized void limparRascunho() {
        try {
            for (ResumoRascunho r : listarRascunhos()) {
                excluirRascunho(r.id());
            }
            Files.deleteIfExists(getArquivoRascunhoLegado());
        } catch (Exception e) {
            System.err.println("Erro ao limpar rascunhos de plano: " + e.getMessage());
        }
    }
}
