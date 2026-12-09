package com.cranesystem.crane.controller.gerenciamento.guindaste.abas;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.CacheImagensUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.UIUtils;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class AbaEquipamentosVinculadosController {
    
    @FXML private Button btnVincular;
    @FXML private Button btnDesvincular;
    @FXML private Group flechaVincular;
    @FXML private Group flechaDesvincular;
    @FXML private ImageView iconeFlechaVincular;
    @FXML private ImageView iconeFlechaDesvincular;
    @FXML private TextField campoBusca;

    @FXML private ListView<HBox> listViewEquipDisponveis;
    @FXML private ListView<HBox> listViewEquipVinculados;

    private List<HBox> todosCardsDisponiveis = new ArrayList<>();
    private List<EquipamentoCardDTO> equipamentosVinculados = new ArrayList<>();

    GuindasteDAO guindDao = new GuindasteDAO();
    EquipamentoDAO equipDao = new EquipamentoDAO(); 

    @FXML private VBox main;
    @FXML private void initialize() {
        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if(ContextoApp.darkTheme){
            main.getStylesheets().add(UIUtils.darkTheme);    
            UIUtils.inverterCor(iconeFlechaVincular, true);
            UIUtils.inverterCor(iconeFlechaDesvincular, true);
        }
        else{
            main.getStylesheets().add(UIUtils.lightTheme);
        }
        iconeFlechaVincular.setImage(CacheImagensUtils.FLECHA);
        iconeFlechaDesvincular.setImage(CacheImagensUtils.FLECHA);
        flechaDesvincular.setRotate(180);

        listViewEquipDisponveis.getStyleClass().add("equipvinculados");
        listViewEquipDisponveis.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        listViewEquipVinculados.getStyleClass().add("equipvinculados");
        listViewEquipVinculados.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // duplo clique para vincular/desvincular direto na lista
        configurarDuploClique();
    }

    public void setGuindaste(GuindasteEntity guindaste){
        if(guindaste == null){
            return;
        }
        listarEquipamentosVinculados(guindaste);
        listarEquipamentosDisponiveis();
    }

    @FXML private void vincularEquipamento() {
        // cria uma nova lista (cópia) para evitar exceção por bug
        List<HBox> equipSelecionados = new ArrayList<>(listViewEquipDisponveis.getSelectionModel().getSelectedItems());
        
        for(HBox card : equipSelecionados){
            listViewEquipDisponveis.getItems().remove(card);
            listViewEquipVinculados.getItems().add(card);
            todosCardsDisponiveis.remove(card);
            
            EquipamentoCardDTO dto = (EquipamentoCardDTO) card.getProperties().get("refEquip");
            equipamentosVinculados.add(dto);
        }
        listViewEquipVinculados.getItems().sort(java.util.Comparator.comparing(c -> (String) c.getProperties().getOrDefault("refTexto", ""), String.CASE_INSENSITIVE_ORDER));
    }

    @FXML private void desvincularEquipamento() {
        // cria uma nova lista (cópia) para evitar exceção por bug
        List<HBox> equipSelecionados = new ArrayList<>(listViewEquipVinculados.getSelectionModel().getSelectedItems());
        
        for (HBox card : equipSelecionados) {
            // Remove da lista de vinculados
            listViewEquipVinculados.getItems().remove(card);
            // Adiciona novamente ao backup dos disponíveis
            if (!todosCardsDisponiveis.contains(card)) {
                todosCardsDisponiveis.add(card);
            }
            // Adiciona à lista visual de disponíveis
            listViewEquipDisponveis.getItems().add(card);
            // Remove dos equipamentos vinculados
            EquipamentoCardDTO dto = (EquipamentoCardDTO) card.getProperties().get("refEquip");
            equipamentosVinculados.removeIf(
                e -> e.getCodEquip().equals(dto.getCodEquip())
            );
        }
        java.util.Comparator<HBox> comp = java.util.Comparator.comparing(c -> (String) c.getProperties().getOrDefault("refTexto", ""), String.CASE_INSENSITIVE_ORDER);
        listViewEquipDisponveis.getItems().sort(comp);
        todosCardsDisponiveis.sort(comp);
    }
    @FXML private void buscarEquipamentos() {
        // pega o que o usuário digitou e deixa tudo em minúsculo
        String busca = campoBusca.getText().toLowerCase().trim();

        // limpa o visual da lista esquerda
        listViewEquipDisponveis.getItems().clear();

        // se a pesquisa foi apagada, volta com todos os cards do backup
        if (busca.isEmpty()) {
            listViewEquipDisponveis.getItems().addAll(todosCardsDisponiveis);
            return;
        }

        // se tem texto, a lista principal é varrida
        for (HBox card : todosCardsDisponiveis) {
            
            // o texto completo guardado no card é utilizado
            String textoDoCard = (String) card.getProperties().get("refTexto");

            // verifica se o texto contém o que o usuário digitou
            if (textoDoCard.toLowerCase().contains(busca)) {
                // o card é colocado na tela
                listViewEquipDisponveis.getItems().add(card);
            }
        }
    }

    private void listarEquipamentosVinculados(GuindasteEntity guindaste){
        if(guindaste.getCodGuind()!=null){
            equipamentosVinculados = guindDao.buscarCardsEquipVinculados(guindaste.getCodGuind());
            
            for(EquipamentoCardDTO equip : equipamentosVinculados){
                HBox card = criarCard(equip);
                listViewEquipVinculados.getItems().add(card);
            }
        }
    }

    private void listarEquipamentosDisponiveis(){
        List<EquipamentoCardDTO> equipDisponiveis = equipDao.listarPorFiltro(null, null, null, null);
        
        Set<Integer> idsVinculados = equipamentosVinculados.stream()
                .map(EquipamentoCardDTO::getCodEquip)
                .collect(Collectors.toSet());

        for(EquipamentoCardDTO equip : equipDisponiveis){
            // se o código desse equipamento já estiver nos vinculados, ele não vai pra esquerda
            if(!idsVinculados.contains(equip.getCodEquip())){
                HBox card = criarCard(equip);
                listViewEquipDisponveis.getItems().add(card);
                todosCardsDisponiveis.add(card);
            }
        }
    }

    private HBox criarCard(EquipamentoCardDTO equipCard){
        String texto = equipCard.getTipoEquip()+"  |  "+equipCard.getDescricao()+"  |  "+
                       ConversorNumericoUtils.formatarDoubleParaBr(equipCard.getPeso())+" kg";
        
        HBox card = new HBox(10); 
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("card_equipvinculados");
        card.setMaxSize(1100, 60);

        Label labelTexto = new Label(texto);
        labelTexto.getStyleClass().add("texto_equipvinculados");
        labelTexto.setMaxSize(1100, 60);
        labelTexto.setAlignment(Pos.CENTER_LEFT);
        labelTexto.setWrapText(true);
        card.getChildren().add(labelTexto);

        card.getProperties().put("refEquip", equipCard);
        card.getProperties().put("refTexto", texto);

        return card;
    }

    private void configurarDuploClique() {
        listViewEquipDisponveis.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) vincularEquipamento();
        });
        
        listViewEquipVinculados.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) desvincularEquipamento();
        });
    }

    public List<EquipamentoEntity> extrairDados(){
        if (equipamentosVinculados == null || equipamentosVinculados.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> ids = equipamentosVinculados.stream()
                .map(EquipamentoCardDTO::getCodEquip)
                .filter(Objects::nonNull)
                .toList();
        return equipDao.buscarPorListaIds(ids);
    }

    @FXML private void limparPesquisa(){
        campoBusca.clear();
        buscarEquipamentos();
    }

    public String capturarEstado() {
        if (equipamentosVinculados == null || equipamentosVinculados.isEmpty()) {
            return "";
        }
        return equipamentosVinculados.stream()
                .map(EquipamentoCardDTO::getCodEquip)
                .filter(Objects::nonNull)
                .sorted()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}