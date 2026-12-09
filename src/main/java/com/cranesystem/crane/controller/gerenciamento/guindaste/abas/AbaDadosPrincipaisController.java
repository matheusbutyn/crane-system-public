package com.cranesystem.crane.controller.gerenciamento.guindaste.abas;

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
import com.cranesystem.crane.entity.FabricanteEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.state.SQLstate;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.GerenciadorArquivosUtils;
import com.cranesystem.crane.utils.UIUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class AbaDadosPrincipaisController {
    @FXML private TextField campoModelo;
    @FXML private TextField campoPeso;
    @FXML private TextField campoDescricao;
    @FXML private TextField campoDigitarFab;
    @FXML private TextField campoCapacMax;
    @FXML private TextField campoAlturaCapac;
    @FXML private TextField campoCompLanca;
    @FXML private TextField campoAbertLongit;
    @FXML private TextField campoAbertLater;
    @FXML private TextField campoCompJib;
    @FXML private TextField campoCpTotal;
    @FXML private TextField campoRaioMin;
    @FXML private TextField campoRaioMax;
    @FXML private HBox painelInsercao;
    @FXML private HBox painelNormal;
    @FXML private HBox hboxImagemGuindaste;
    @FXML private Button btnAnexar;
    @FXML private Label nomeImagem;
    @FXML private ImageView imagemGuindaste;
    @FXML private SearchableComboBox<String> comboboxFabricante;

    private File arquivoImgSelecionada;

    private Map<Integer, String> mapaFabricantes = new HashMap<>();
    private FabricanteDAO fabDao = new FabricanteDAO();
    private GuindasteDAO guindDao = new GuindasteDAO();

    private GuindasteEntity guindaste;

    public TextField getModeloGuindaste(){
        return campoModelo;
    }

    public void carregarGuindaste(GuindasteEntity guindaste){
        if(guindaste != null){
            this.guindaste=guindaste;
        }
    }

    @FXML private StackPane painel;


    @FXML private VBox main;
    @FXML private ImageView icon1;
    @FXML private void initialize(){
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        preencherCaixaFabricantes();

        if(ContextoApp.getInstancia().getGuindasteManipulado() != null){
            editarGuindaste();
        }
        else{
            guindaste = new GuindasteEntity();
        }

        // campo modelo permite letras, numeros, espaços, hífen e ponto
        campoModelo.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s.-]*$",30));
        // campo peso só aceita numeros, ponto e virgula
        campoPeso.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
        // campo descricao só aceita letras, espaços, numeros, parentesis, ponto e traço
        campoDescricao.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s()\\-.,/]*$",65));
        // campo de novo fabricante só aceita letras, números, espaços, ponto, "e" comercial, hífen e apóstrofo
        campoDigitarFab.setTextFormatter(FormatadorTextoUtils.criarFormatador("^[A-Za-zÀ-ÿ0-9\\s.&'-]*$",55));
        // campo de capacidade máxima só aceita numeros, ponto e virgula
        campoCapacMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
        // campo da altura da capacidade máxima só aceita numeros e virgula
        campoAlturaCapac.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        // campo do comprimento máximo da lança só aceita numeros e virgula
        campoCompLanca.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        // campo da abertura longitudinal da sapata só aceita numeros e virgula
        campoAbertLongit.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
        // campo da abertura lateral da sapata só aceita numeros e virgula
        campoAbertLater.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(3,2)); 
        // campo do comprimento máximo do jib só aceita numeros e virgula
        campoCompJib.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        // campo do contrapeso total só aceita numeros, ponto e virgula
        campoCpTotal.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(6,2)); 
        // campo do raio mínimo só aceita numeros e virgula
        campoRaioMin.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
        // campo do raio máximo só aceita numeros e virgula
        campoRaioMax.setTextFormatter(FormatadorTextoUtils.criarFormatadorNumeros(4,2)); 
    }
    @FXML private void criarFabricante(){
        painelNormal.setVisible(false);
        painelNormal.setManaged(false);
        painelInsercao.setVisible(true);
        painelInsercao.setManaged(true);
        campoDigitarFab.requestFocus();
        campoDigitarFab.setOnAction(event -> {
            event.consume();
            confirmarNovoFabricante();
            campoDigitarFab.setOnAction(null);
        });
    }
    @FXML private void excluirFabricante(){
        FabricanteEntity fabricante = new FabricanteEntity();
        fabricante = fabDao.buscarPorId(obterCodigoFabricanteCombobox());
        if(fabricante==null){
            return;
        }
        AlertaPedirConfirmacaoDados alertaDados = new AlertaPedirConfirmacaoDados(
            "Excluir Fabricante",
            "Tem certeza que deseja excluir este fabricante?",
            "Fabricante:",
            null,
            null,
            fabricante.getNome(),
            null,
            null,
            null
        );
        boolean confirmacao = AlertaUtils.getInstancia().pedirConfirmacao(alertaDados);
        if(confirmacao){
            boolean deletou = fabDao.deletar(fabricante.getCodFabricante());
            if(deletou){
                preencherCaixaFabricantes();
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Fabricante deletado!",
                    "O fabricante foi deletado com sucesso"
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }
        }
    }
    @FXML private void confirmarNovoFabricante(){
        if(campoDigitarFab.getText() != null && !campoDigitarFab.getText().isEmpty()){
            FabricanteEntity novoFabricante = new FabricanteEntity();
            novoFabricante.setNome(campoDigitarFab.getText()); 
            SQLstate.setOverrideErrorMessage(true);
            Integer codFab = fabDao.salvar(novoFabricante);
            if(SQLstate.compareCodigoErroSQL("23505") || codFab == null){
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Erro",
                    "Esse fabricante já existe!",
                    novoFabricante.getNome()
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
                UIUtils.marcarCampoInvalido(campoDigitarFab);
                return;
            }
            else{
                AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
                    "Sucesso",
                    "Novo fabricante criado!",
                    novoFabricante.getNome()
                );
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            }
            preencherCaixaFabricantes();
            comboboxFabricante.setValue(campoDigitarFab.getText());
        }
        painelInsercao.setVisible(false);
        painelInsercao.setManaged(false);
        painelNormal.setVisible(true);
        painelNormal.setManaged(true);
        campoDigitarFab.clear();
        
    }
    @FXML private void anexarImagemGuind(){
        // cria o file chooser, pra buscar arquivos
        File arquivoEscolhido = GerenciadorArquivosUtils.escolherImagem(btnAnexar.getScene().getWindow(), "Selecione a Foto do Guindaste");

        // verifica se o usuário escolheu um arquivo ou se ele clicou pra cancelar a ação
        if (arquivoEscolhido != null && GerenciadorArquivosUtils.validarTamanhoImagem(arquivoEscolhido)) {
            this.arquivoImgSelecionada = arquivoEscolhido;
            Image imagemVisual = new Image(arquivoEscolhido.toURI().toString());
            imagemGuindaste.setImage(imagemVisual);
            UIUtils.clipImage(imagemGuindaste,painel);
            nomeImagem.setText(arquivoImgSelecionada.getName());
            UIUtils.alterarEstilo("restaurar", hboxImagemGuindaste);
        }
    }
    private void preencherCaixaFabricantes(){
        ObservableList<String> listaTipos = FXCollections.observableArrayList();
        comboboxFabricante.setItems(listaTipos);
        List<FabricanteEntity> fabricantesEncontrados = fabDao.listarTodos();
        int indice = 0;
        for(FabricanteEntity fabricante : fabricantesEncontrados){
            int cod = fabricante.getCodFabricante();
            String nome = fabricante.getNome();
            comboboxFabricante.getItems().add(nome);
            mapaFabricantes.put(cod, nome);
            if(indice == 0){
                comboboxFabricante.setValue(nome);
            }
            indice++;
        }
    }
    private int obterCodigoFabricanteCombobox(){
        if (comboboxFabricante == null || comboboxFabricante.getValue() == null) {
            return -1;
        }
        String valor = comboboxFabricante.getValue();
        for(Map.Entry<Integer, String> entrySCB : mapaFabricantes.entrySet()){
            int codEncontrado = entrySCB.getKey();
            String tipo = entrySCB.getValue();
            if(valor.equals(tipo)){
                return codEncontrado;
            }
        }
        return -1;
    }
    private void editarGuindaste(){
        GuindasteCardDTO cardGuindaste = ContextoApp.getInstancia().getGuindasteManipulado();
        if (cardGuindaste == null || cardGuindaste.getCodGuind() == null) {
            return;
        }
        guindaste = guindDao.buscarPorId(cardGuindaste.getCodGuind());
        if (guindaste == null) {
            return;
        }
        FabricanteEntity fab = guindaste.getCodFabric() != null ? fabDao.buscarPorId(guindaste.getCodFabric()) : null;
        String nomeFabricante = fab != null ? fab.getNome() : "";

        campoModelo.setText(guindaste.getModelo());
        campoPeso.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getPeso()));
        campoDescricao.setText(guindaste.getDescricao());
        comboboxFabricante.setValue(nomeFabricante);
        campoCapacMax.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCapacMax()));
        campoAlturaCapac.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getAlturaCapacMax()));
        campoCompLanca.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getLancaMax()));
        campoAbertLongit.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLong()));
        campoAbertLater.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getSapataLater()));
        campoCompJib.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getJibMax()));
        campoCpTotal.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getCpTotal()));
        campoRaioMin.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getRaioMin()));
        campoRaioMax.setText(ConversorNumericoUtils.formatarDoubleParaBr(guindaste.getRaioMax()));

        // pega a imagem específica
        String nomeDaFoto = guindaste.getNomeImag();
        File arquivoFoto = GerenciadorArquivosUtils.obterArquivoImagemExistente(GerenciadorArquivosUtils.CAMINHO_GUINDASTES, nomeDaFoto);
        if (arquivoFoto != null) {
            Image imagem = new Image(arquivoFoto.toURI().toString());
            imagemGuindaste.setImage(imagem);
            UIUtils.clipImage(imagemGuindaste, painel);
            nomeImagem.setText("Imagem cadastrada");
        } else {
            nomeImagem.setText(nomeDaFoto != null && !nomeDaFoto.isBlank() ? "Imagem cadastrada" : "");
        }
    }

    @FXML public boolean temCamposVazios(){
        boolean campoVazio = false;
        campoVazio |= UIUtils.checarCamposVazios(campoModelo);
        campoVazio |= UIUtils.checarCamposVazios(campoPeso);
        campoVazio |= UIUtils.checarCamposVazios(campoDescricao);
        campoVazio |= UIUtils.checarCamposVazios(comboboxFabricante);
        campoVazio |= UIUtils.checarCamposVazios(campoCapacMax);
        campoVazio |= UIUtils.checarCamposVazios(campoAlturaCapac);
        campoVazio |= UIUtils.checarCamposVazios(campoCompLanca);
        campoVazio |= UIUtils.checarCamposVazios(campoAbertLongit);
        campoVazio |= UIUtils.checarCamposVazios(campoAbertLater);
        campoVazio |= UIUtils.checarCamposVazios(nomeImagem, hboxImagemGuindaste);
        return campoVazio;
    }

    public GuindasteEntity extrairDados() {
        String modelo = campoModelo.getText();
        double peso = ConversorNumericoUtils.formatarParaDouble(campoPeso.getText());
        String descricao = campoDescricao.getText();
        int codFabric = obterCodigoFabricanteCombobox();
        double capacMax = ConversorNumericoUtils.formatarParaDouble(campoCapacMax.getText());
        double alturaCapac = ConversorNumericoUtils.formatarParaDouble(campoAlturaCapac.getText());
        double lancaMax = ConversorNumericoUtils.formatarParaDouble(campoCompLanca.getText());
        double sapataLong = ConversorNumericoUtils.formatarParaDouble(campoAbertLongit.getText());
        double sapataLater = ConversorNumericoUtils.formatarParaDouble(campoAbertLater.getText());
        Double jibMax = ConversorNumericoUtils.formatarParaDouble(campoCompJib.getText());
        Double cpTotal = ConversorNumericoUtils.formatarParaDouble(campoCpTotal.getText());
        Double raioMin = ConversorNumericoUtils.formatarParaDouble(campoRaioMin.getText());
        Double raioMax = ConversorNumericoUtils.formatarParaDouble(campoRaioMax.getText());

        guindaste.setModelo(modelo);
        guindaste.setPeso(peso);
        guindaste.setDescricao(descricao);
        guindaste.setCodFabric(codFabric);
        guindaste.setCapacMax(capacMax);
        guindaste.setAlturaCapacMax(alturaCapac);
        guindaste.setLancaMax(lancaMax);
        guindaste.setSapataLong(sapataLong);
        guindaste.setSapataLater(sapataLater);
        guindaste.setJibMax(jibMax);
        guindaste.setCpTotal(cpTotal);
        guindaste.setRaioMin(raioMin);
        guindaste.setRaioMax(raioMax);
        
        return guindaste;
    }

    public File getArquivoImgSelecionada() {
        return this.arquivoImgSelecionada;
    }

    @FXML private void cancelarNovoFabricante(){
        campoDigitarFab.clear();
        painelInsercao.setVisible(false);
        painelInsercao.setManaged(false);
        painelNormal.setVisible(true);
        painelNormal.setManaged(true);
    }

    public String capturarEstado() {
        return String.join("|",
            campoModelo.getText() == null ? "" : campoModelo.getText(),
            campoPeso.getText() == null ? "" : campoPeso.getText(),
            campoDescricao.getText() == null ? "" : campoDescricao.getText(),
            comboboxFabricante.getValue() == null ? "" : comboboxFabricante.getValue(),
            campoCapacMax.getText() == null ? "" : campoCapacMax.getText(),
            campoAlturaCapac.getText() == null ? "" : campoAlturaCapac.getText(),
            campoCompLanca.getText() == null ? "" : campoCompLanca.getText(),
            campoAbertLongit.getText() == null ? "" : campoAbertLongit.getText(),
            campoAbertLater.getText() == null ? "" : campoAbertLater.getText(),
            campoCompJib.getText() == null ? "" : campoCompJib.getText(),
            campoCpTotal.getText() == null ? "" : campoCpTotal.getText(),
            campoRaioMin.getText() == null ? "" : campoRaioMin.getText(),
            campoRaioMax.getText() == null ? "" : campoRaioMax.getText(),
            campoDigitarFab.getText() == null ? "" : campoDigitarFab.getText(),
            arquivoImgSelecionada == null ? "" : arquivoImgSelecionada.getAbsolutePath()
        );
    }
}
