package com.cranesystem.crane.controller.planos;

import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.controlsfx.control.SearchableComboBox;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.FabricanteDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.Navegador;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class TelaGuindastePlanoController implements ITelaPlano {
    private SessaoPlanoDTO sessaoAtual;

    public record GuindasteRec(Integer codGuind, String nomeGuind, boolean ativo){
        public GuindasteRec(Integer codGuind, String nomeGuind) {
            this(codGuind, nomeGuind, true);
        }
    }
    @FXML private SearchableComboBox<GuindasteRec> comboboxGuindaste;
    @FXML private ImageView imagemGuindaste;
    @FXML private Label info;
    @FXML private Button btnSair;
    @FXML private HBox hboxInformacoes;
    @FXML private Label labelSiglaCabecalho;
    @FXML private Label labelMarginalCabecalho;
    @FXML private Label labelDiaCabecalho;

    GuindasteDAO guindDao = new GuindasteDAO();
    FabricanteDAO fabDao = new FabricanteDAO();

    String fabricanteGuindaste;

    // Cache dos guindastes já carregados
    private final Map<Integer, GuindasteEntity> guindastesPorId = new HashMap<>();

    // Cache dos fabricantes
    private final Map<Integer, String> fabricantesPorId = new HashMap<>();

    @FXML private void editarGuindaste(){
        executarDepoisDeRenderizar(()->{
            if(comboboxGuindaste.getValue()==null){
                criarGuindaste();
                return;
            }
            salvarSecao();
            Integer codGuind = comboboxGuindaste.getValue().codGuind();
            if(codGuind!=null){
                GuindasteDAO guindDao = new GuindasteDAO();
                GuindasteEntity guind = guindDao.buscarPorId(codGuind);
            String nomeFabricante = fabricanteGuindaste;
                if(nomeFabricante == null){
                    nomeFabricante = fabDao.buscarPorId(guind.getCodFabric()).getNome();
                }
                GuindasteCardDTO guindasteDTO = new GuindasteCardDTO(codGuind, guind.getModelo(), guind.getNomeImag(), guind.getPeso(), guind.getCapacMax(), guind.getAlturaCapacMax(), guind.getLancaMax(), guind.getSapataLong(), guind.getSapataLater(), nomeFabricante);
                ContextoApp.getInstancia().setGuindasteManipulado(guindasteDTO);    
                ContextoApp.getInstancia().setVoltarParaPlano(true);
                Navegador.trocarTela("gerenciamento/guindaste/MenuManipularGuindaste.fxml", "gerenciamento/guindaste/TelaManipularGuindaste.fxml");
            }
        });
    }

    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVaziosNoAction(comboboxGuindaste);
        String restricao = sessaoAtual != null ? sessaoAtual.getRestricaoViolada() : null;
        if ("fk_plano_guindaste".equals(restricao)) {
            campoVazio |= UIUtils.marcarCampoInvalido(comboboxGuindaste);
        }
        return campoVazio;
    }

    @FXML private StackPane painel;

    @FXML public VBox main;
    @FXML private ImageView icon1;

    @FXML private void initialize() {
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        ContextoApp.getInstancia().setQualTelaPlano(ContextoApp.TipoDaTelaPlano.GUINDASTE);
        ContextoApp.getInstancia().setTelaPlanoAtiva(this);
        sessaoAtual = ContextoApp.getInstancia().getSessaoPlano();
        UIUtils.atualizarCabecalhoPlano(sessaoAtual, hboxInformacoes, labelSiglaCabecalho, labelMarginalCabecalho, labelDiaCabecalho);

        comboboxGuindaste.setConverter(new StringConverter<GuindasteRec>() {
            @Override public String toString(GuindasteRec guindaste) {
                if (guindaste == null) return "";
                return guindaste.nomeGuind() + (guindaste.ativo() ? "" : " (Inativo)"); 
            }
            @Override public GuindasteRec fromString(String string) {
                return null; 
            }
        });
        if(sessaoAtual.getPlano().getCodGuind()!=null){
            Integer guindasteCod = sessaoAtual.getPlano().getCodGuind();
            GuindasteDAO guinDao = new GuindasteDAO();
            GuindasteEntity guindaste = guinDao.buscarPorId(guindasteCod);
            if(guindaste!=null){
                GuindasteRec guinRec = new GuindasteRec(guindasteCod, guindaste.getModelo(), guindaste.isAtivo());
                comboboxGuindaste.setValue(guinRec);
            }
        }
        setCaixaGuindasteListener();
        carregarDadosAsync();
    }

    private void carregarDadosAsync(){
        desativarParaTransicao();
        info.setText("Carregando...");

        Task<DadosGuindaste> task = new Task<>() {
            @Override
            protected DadosGuindaste call() {
                GuindasteDAO guindDaoTask = new GuindasteDAO();
                FabricanteDAO fabDaoTask = new FabricanteDAO();

                List<GuindasteEntity> guindastesEncontrados = guindDaoTask.listarTodos();
                if (sessaoAtual != null && sessaoAtual.getPlano() != null && sessaoAtual.getPlano().getCodGuind() != null) {
                    Integer codGuindPlano = sessaoAtual.getPlano().getCodGuind();
                    boolean presente = guindastesEncontrados.stream().anyMatch(g -> codGuindPlano.equals(g.getCodGuind()));
                    if (!presente) {
                        GuindasteEntity guindInativo = guindDaoTask.buscarPorId(codGuindPlano);
                        if (guindInativo != null) {
                            guindastesEncontrados.add(guindInativo);
                        }
                    }
                }

                Map<Integer, String> fabricantes = new HashMap<>();

                for(GuindasteEntity guindaste : guindastesEncontrados){
                    if(!fabricantes.containsKey(guindaste.getCodFabric())){
                        fabricantes.put(
                            guindaste.getCodFabric(),
                            fabDaoTask.buscarPorId(guindaste.getCodFabric()).getNome()
                        );
                    }
                }
                return new DadosGuindaste(guindastesEncontrados, fabricantes);
            }
        };

        task.setOnSucceeded(event -> {
            DadosGuindaste dados = task.getValue();

            guindastesPorId.clear();
            fabricantesPorId.clear();

            fabricantesPorId.putAll(dados.fabricantes());

            ObservableList<GuindasteRec> lista = FXCollections.observableArrayList();

            for(GuindasteEntity guind : dados.guindastes()){
                guindastesPorId.put(guind.getCodGuind(), guind);
                lista.add(new GuindasteRec(guind.getCodGuind(), guind.getModelo(), guind.isAtivo()));
            }

            comboboxGuindaste.setItems(lista);

            if(sessaoAtual != null && sessaoAtual.getPlano() != null && sessaoAtual.getPlano().getCodGuind() != null){
                GuindasteEntity guindaste = guindastesPorId.get(sessaoAtual.getPlano().getCodGuind());
                if(guindaste != null){
                    GuindasteRec guinRec = new GuindasteRec(guindaste.getCodGuind(), guindaste.getModelo(), guindaste.isAtivo());
                    comboboxGuindaste.setValue(guinRec);
                    preencherInfosGuindaste(guindaste);
                }
            }
            info.setText("");
            if(sessaoAtual.getEmEdicao()){
                Platform.runLater(()->{
                    info.setText("Modo de Edição");
                });
            }
            if(sessaoAtual.getEmVisualizacao()){
            Platform.runLater(()->{
                info.setText("Modo de Visualização");
                btnSair.setText("VOLTAR");
            });
            }
            ativarAposTransicao();
            if (sessaoAtual != null && sessaoAtual.isCamposVaziosGuind()) {
                Platform.runLater(this::temCamposVazios);
            }
        });

        task.setOnFailed(event -> {
            info.setText("");

            if(task.getException() != null){
                task.getException().printStackTrace();
            }

            AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                "Erro",
                "Falha ao carregar os guindastes!",
                "Erro ao buscar os dados no banco de dados"
            );

            AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            ativarAposTransicao();
        });

        Thread thread = new Thread(task, "carregar-guindastes");
        thread.setDaemon(true);
        thread.start();
    }

    private record DadosGuindaste(
        List<GuindasteEntity> guindastes,
        Map<Integer, String> fabricantes
    ){}

    @FXML private void sairSemSalvar(){
        if (sessaoAtual != null && sessaoAtual.getEmVisualizacao()) {
            ContextoApp.getInstancia().finalizarVisualizacao();
            Navegador.trocarTela("gerenciamento/plano/MenuConsultarPlanos.fxml", "gerenciamento/plano/TelaConsultarPlanos.fxml");
            return;
        }
        String cabecalho = "Tem certeza que deseja descartar esse plano?";
        String principal = "Todos os dados do plano serão perdidos";
        if(sessaoAtual.getEmEdicao() == true){
            cabecalho = "Tem certeza que deseja cancelar a edição?";
            principal = "Todas as modificações serão perdidas";
        }

        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Voltar ao Início",
            cabecalho,
            "AVISO:",
            null,
            null,
            principal,
            null,
            null,
            null
        );

        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if(confirmacao){
            ContextoApp.getInstancia().setSessaoPlano(null);
            Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
        }
    }

    @FXML private void clicarBotaoInicio(){
        salvarSecao();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML private void avancarSecao(){
        executarDepoisDeRenderizar(()->{
            if (sessaoAtual != null) {
                sessaoAtual.setCaminhoTelaAtual("planos/TelaEquipamentosPlano.fxml");
            }
            salvarSecao();
            Navegador.trocarTela("planos/MenuElaborarPlano.fxml", "planos/TelaEquipamentosPlano.fxml");
        });
    }

    @FXML private void criarGuindaste(){
        executarDepoisDeRenderizar(()->{
            salvarSecao();
            ContextoApp.getInstancia().setVoltarParaPlano(true);
            Navegador.trocarTela("gerenciamento/guindaste/MenuManipularGuindaste.fxml", "gerenciamento/guindaste/TelaManipularGuindaste.fxml");
        });
    }
    
    @Override
    public void salvarSecao(){
        Integer codGuind = obterCodigoGuindasteCombobox();
        PlanoRiggingEntity plano = sessaoAtual.getPlano();
        plano.setCodGuind(codGuind);
        sessaoAtual.setPlano(plano);
        ContextoApp.getInstancia().setSessaoPlano(sessaoAtual);
    }

    private Integer obterCodigoGuindasteCombobox(){
        if(comboboxGuindaste.getValue()!=null){
            return comboboxGuindaste.getValue().codGuind();
        }
        return null;
    }

    @FXML private Label textoModelo;
    @FXML private Label textoFabricante;
    @FXML private Label textoCapacMax;
    @FXML private Label textoCompLanca;
    @FXML private Label textoSapatas;
    @FXML private Label textoPeso;
    @FXML private Label textoRaio;
    @FXML private Label textoJib;
    @FXML private Label textoContrapeso;
    @FXML private Label textoAdicional;

    @FXML private HBox textoRaioBox;
    @FXML private HBox textoJibBox;
    @FXML private HBox textoContrapesoBox;
    @FXML private HBox textoAdicionalBox;


    private void preencherInfosGuindaste(Integer codGuind){
        GuindasteEntity guindaste = guindastesPorId.get(codGuind);

        if(guindaste == null){
            return;
        }

        preencherInfosGuindaste(guindaste);
    }

    private void preencherInfosGuindaste(GuindasteEntity guindaste){
        fabricanteGuindaste = fabricantesPorId.get(guindaste.getCodFabric());

        textoModelo.setText(guindaste.isAtivo() ? guindaste.getModelo() : guindaste.getModelo() + " (Inativo)");
        textoFabricante.setText(fabricanteGuindaste);
        textoCapacMax.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCapacMax())+" KG A "+ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getAlturaCapacMax())+" M");
        textoCompLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getLancaMax())+" M");
        textoSapatas.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLong())+" M (LON) X "+ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLater())+" M (LAT)");
        textoPeso.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getPeso())+" KG");

        if(guindaste.getRaioMin()!=null && guindaste.getRaioMax()!=null){
            UIUtils.abrirMenu(textoRaioBox);
            textoRaio.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getRaioMin())+"/"+ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getRaioMax())+"M");
        }
        else{UIUtils.fecharMenu(textoRaioBox);}

        if(guindaste.getJibMax()!=null){
            UIUtils.abrirMenu(textoJibBox);
            textoJib.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getJibMax())+" M");
        }
        else{UIUtils.fecharMenu(textoJibBox);}

        if(guindaste.getCpTotal()!=null){
            UIUtils.abrirMenu(textoContrapesoBox);
            textoContrapeso.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCpTotal())+" KG\n");
        }
        else{UIUtils.fecharMenu(textoContrapesoBox);}

        if(guindaste.getDescAdic()!=null && !guindaste.getDescAdic().isEmpty()){
            UIUtils.abrirMenu(textoAdicionalBox);
            textoAdicional.setWrapText(true);
            textoAdicional.setText(formatarDescricoesAdicionais(guindaste.getDescAdic()));
        }
        else{UIUtils.fecharMenu(textoAdicionalBox);}

        Image imagem = getImagemGuindaste(guindaste);
        imagemGuindaste.setImage(imagem);
        UIUtils.clipImage(imagemGuindaste,painel);
    }

    private String formatarDescricoesAdicionais(String descricaoAdicional) {
        // se não tiver nada ou vazio, retorna null
        if (descricaoAdicional == null || descricaoAdicional.trim().isEmpty()) {
            return null;
        }

        StringBuilder textoFormatado = new StringBuilder();
        
        // as descrições estão separadas pelo til (~)
        String[] linhas = descricaoAdicional.split("~");

        // monta o texto de cada linha
        for (String linha : linhas) {
            String[] partes = linha.split("\\|"); 
            
            String categoria = partes.length > 0 ? partes[0].trim() : "Sem Categoria";
            String descricao = partes.length > 1 ? partes[1].trim() : "Sem Descrição";

            // Adiciona a categoria e a descrição
            textoFormatado.append(categoria).append(": ").append(descricao).append(";\n");
        }

        return textoFormatado.toString();
    }

    public void setCaixaGuindasteListener() {
        comboboxGuindaste.setOnAction(event ->{
            UIUtils.resetarCamposVazios(comboboxGuindaste); 
            if (comboboxGuindaste.getValue() == null) {
                textoModelo.setText("");
                textoFabricante.setText("");
                textoCapacMax.setText("");
                textoCompLanca.setText("");
                textoSapatas.setText("");
                textoPeso.setText("");
                textoRaio.setText("");
                textoJib.setText("");
                textoContrapeso.setText("");
                textoAdicional.setText("");
                UIUtils.abrirMenu(textoAdicionalBox);
                UIUtils.abrirMenu(textoContrapesoBox);
                UIUtils.abrirMenu(textoJibBox);
                UIUtils.abrirMenu(textoRaioBox);
                imagemGuindaste.setImage(null);
            }
            else{
                preencherInfosGuindaste(comboboxGuindaste.getValue().codGuind());
            }
        });
    }

    private Image getImagemGuindaste(GuindasteEntity guindaste){
        if (guindaste == null || guindaste.getNomeImag() == null || guindaste.getNomeImag().isBlank()){
            return null;
        }

        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(
            GerenciadorArquivosUtils.CAMINHO_GUINDASTES,
            guindaste.getNomeImag()
        );

        if (arquivoFoto != null && arquivoFoto.exists()) {
            return new Image(arquivoFoto.toURI().toString());
        }

        return null;
    }

    public  void executarDepoisDeRenderizar(Runnable acao) {
        desativarParaTransicao();
        info.setText("Carregando...");
        PauseTransition pause = new PauseTransition(Duration.millis(50));
        pause.setOnFinished(event -> acao.run());
        pause.play();
    }

    @FXML private VBox barraNavegacao;
    @FXML private HBox botoesAvancar;
    public void desativarParaTransicao(){
        barraNavegacao.setMouseTransparent(true);
        botoesAvancar.setMouseTransparent(true);
        MenuElaborarPlanoController menuCtrlDesat = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlDesat != null && menuCtrlDesat.menuLateral != null) {
            menuCtrlDesat.menuLateral.setMouseTransparent(true);
        }
    }
    public void ativarAposTransicao(){
        barraNavegacao.setMouseTransparent(false);
        botoesAvancar.setMouseTransparent(false);
        MenuElaborarPlanoController menuCtrlAtiv = ContextoApp.getInstancia().getControladorMenuElaborarPlano();
        if (menuCtrlAtiv != null && menuCtrlAtiv.menuLateral != null) {
            menuCtrlAtiv.menuLateral.setMouseTransparent(false);
        }
    }
}