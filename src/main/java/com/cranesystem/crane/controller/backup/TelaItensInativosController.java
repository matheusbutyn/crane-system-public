package com.cranesystem.crane.controller.backup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.controller.alerta.AlertaPedirConfirmacaoController.AlertaPedirConfirmacaoDados;
import com.cranesystem.crane.dao.EngenheiroDAO;
import com.cranesystem.crane.dao.EquipamentoDAO;
import com.cranesystem.crane.dao.ExecutorDAO;
import com.cranesystem.crane.dao.FabricanteDAO;
import com.cranesystem.crane.dao.GuindasteDAO;
import com.cranesystem.crane.dao.RiggerDAO;
import com.cranesystem.crane.dao.SolicitanteDAO;
import com.cranesystem.crane.dao.TipoEquipamentoDAO;
import com.cranesystem.crane.dao.TipoSoloDAO;
import com.cranesystem.crane.dto.ItemInativoDTO;
import com.cranesystem.crane.dto.ItemInativoDTO.Categoria;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.entity.EquipamentoEntity;
import com.cranesystem.crane.entity.ExecutorEntity;
import com.cranesystem.crane.entity.FabricanteEntity;
import com.cranesystem.crane.entity.GuindasteEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.entity.SolicitanteEntity;
import com.cranesystem.crane.entity.TipoEquipamentoEntity;
import com.cranesystem.crane.entity.TipoSoloEntity;
import com.cranesystem.crane.state.ContextoApp;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.ConversorNumericoUtils;
import com.cranesystem.crane.utils.FormatadorTextoUtils;
import com.cranesystem.crane.utils.Navegador;
import com.cranesystem.crane.utils.UIUtils;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TelaItensInativosController {

    @FXML private VBox main;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;

    @FXML private Button btnFiltroTodos;
    @FXML private Button btnFiltroGuindaste;
    @FXML private Button btnFiltroEquipamento;
    @FXML private Button btnFiltroEmpresa;
    @FXML private Button btnFiltroResponsavel;
    @FXML private Button btnFiltroSolo;

    @FXML private TextField campoBusca;
    @FXML private Label labelContador;
    @FXML private Label labelAviso;
    @FXML private VBox containerCards;

    private Categoria categoriaAtiva = Categoria.TODOS;
    private final List<ItemInativoDTO> listaCompleta = new ArrayList<>();

    @FXML
    private void initialize() {
        MenuBackupController.exportar = false;
        MenuBackupController.restaurar = false;
        MenuBackupController.itensInativos = true;

        main.getStylesheets().remove(UIUtils.darkTheme);
        main.getStylesheets().remove(UIUtils.lightTheme);
        if (ContextoApp.darkTheme) {
            main.getStylesheets().add(UIUtils.darkTheme);
            UIUtils.inverterCor(icon1, true);
            UIUtils.inverterCor(icon2, true);
        } else {
            main.getStylesheets().add(UIUtils.lightTheme);
        }

        campoBusca.setPromptText("Buscar pelo nome ou modelo...");
        campoBusca.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        carregarDadosAsync();
    }

    private void carregarDadosAsync() {
        labelContador.setText("Carregando itens inativados...");
        containerCards.getChildren().clear();

        Task<List<ItemInativoDTO>> task = new Task<>() {
            @Override
            protected List<ItemInativoDTO> call() {
                List<ItemInativoDTO> itens = new ArrayList<>();

                // 1. Guindastes
                try {
                    GuindasteDAO guindDao = new GuindasteDAO();
                    FabricanteDAO fabDao = new FabricanteDAO();
                    Map<Integer, String> mapaFab = new HashMap<>();
                    for (FabricanteEntity f : fabDao.listarTodos()) {
                        mapaFab.put(f.getCodFabricante(), f.getNome());
                    }
                    for (GuindasteEntity g : guindDao.listarInativos()) {
                        String fab = mapaFab.getOrDefault(g.getCodFabric(), "Não informado");
                        itens.add(new ItemInativoDTO(
                            Categoria.GUINDASTE,
                            "Guindaste",
                            g.getCodGuind(),
                            g.getModelo(),
                            "Fabricante: " + fab + " | Capacidade Máx: " + ConversorNumericoUtils.formatarDoubleParaBr(g.getCapacMax()) + " kg",
                            "Lança Máx: " + ConversorNumericoUtils.formatarDoubleParaBr(g.getLancaMax()) + " m | Peso: " + ConversorNumericoUtils.formatarDoubleParaBr(g.getPeso()) + " kg",
                            () -> guindDao.reativar(g.getCodGuind())
                        ));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // 2. Equipamentos
                try {
                    EquipamentoDAO eqDao = new EquipamentoDAO();
                    TipoEquipamentoDAO tipoEqDao = new TipoEquipamentoDAO();
                    Map<Integer, String> mapaTipos = new HashMap<>();
                    for (TipoEquipamentoEntity te : tipoEqDao.listarTodos()) {
                        mapaTipos.put(te.getCodTipoEq(), te.getDescricao());
                    }
                    for (EquipamentoEntity eq : eqDao.listarInativos()) {
                        String tipoNome = mapaTipos.getOrDefault(eq.getCodTipoEq(), "Geral");
                        itens.add(new ItemInativoDTO(
                            Categoria.EQUIPAMENTO,
                            "Equipamento (" + tipoNome + ")",
                            eq.getCodEquip(),
                            eq.getDescricao(),
                            "Tipo: " + tipoNome,
                            "Peso Unitário: " + ConversorNumericoUtils.formatarDoubleParaBr(eq.getPeso()) + " kg",
                            () -> eqDao.reativar(eq.getCodEquip())
                        ));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // 3. Empresas (Executoras e Solicitantes)
                try {
                    ExecutorDAO execDao = new ExecutorDAO();
                    for (ExecutorEntity ex : execDao.listarInativos()) {
                        String cnpjFormatado = ex.getCnpj() != null ? FormatadorTextoUtils.formatarParaCNPJ(ex.getCnpj()) : "-";
                        itens.add(new ItemInativoDTO(
                            Categoria.EMPRESA,
                            "Empresa Executora",
                            ex.getCodExec(),
                            ex.getRazaoSocial(),
                            "CNPJ: " + cnpjFormatado,
                            "Telefone: " + (ex.getFone() != null && !ex.getFone().isBlank() ? ex.getFone() : "-"),
                            () -> execDao.reativar(ex.getCodExec())
                        ));
                    }
                    SolicitanteDAO solicDao = new SolicitanteDAO();
                    for (SolicitanteEntity sol : solicDao.listarInativos()) {
                        itens.add(new ItemInativoDTO(
                            Categoria.EMPRESA,
                            "Cliente / Solicitante",
                            sol.getCodSolicit(),
                            sol.getNome(),
                            "Tipo: Empresa Solicitante",
                            "",
                            () -> solicDao.reativar(sol.getCodSolicit())
                        ));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // 4. Responsáveis (Riggers e Engenheiros)
                try {
                    RiggerDAO rigDao = new RiggerDAO();
                    for (RiggerEntity r : rigDao.listarInativos()) {
                        itens.add(new ItemInativoDTO(
                            Categoria.RESPONSAVEL,
                            "Rigger",
                            r.getCodRigger(),
                            r.getNome(),
                            "Registro: " + (r.getRegistro() != null && !r.getRegistro().isBlank() ? r.getRegistro() : "-"),
                            "Email: " + (r.getEmail() != null && !r.getEmail().isBlank() ? r.getEmail() : "-"),
                            () -> rigDao.reativar(r.getCodRigger())
                        ));
                    }
                    EngenheiroDAO engDao = new EngenheiroDAO();
                    for (EngenheiroEntity eng : engDao.listarInativos()) {
                        itens.add(new ItemInativoDTO(
                            Categoria.RESPONSAVEL,
                            "Engenheiro",
                            eng.getCodEng(),
                            eng.getNome(),
                            "Registro CREA: " + (eng.getRegistro() != null && !eng.getRegistro().isBlank() ? eng.getRegistro() : "-"),
                            "",
                            () -> engDao.reativar(eng.getCodEng())
                        ));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // 5. Tipo de Solo
                try {
                    TipoSoloDAO soloDao = new TipoSoloDAO();
                    for (TipoSoloEntity s : soloDao.listarInativos()) {
                        String intervalo = (s.getResisPadraoMin() != null && s.getResisPadraoMax() != null)
                            ? ConversorNumericoUtils.formatarDoubleParaBr(s.getResisPadraoMin()) + " a " + ConversorNumericoUtils.formatarDoubleParaBr(s.getResisPadraoMax()) + " kgf/cm²"
                            : "-";
                        itens.add(new ItemInativoDTO(
                            Categoria.SOLO,
                            "Tipo de Solo",
                            s.getCodTipoSolo(),
                            s.getDescricao(),
                            "Resistência Padrão: " + intervalo,
                            "",
                            () -> soloDao.reativar(s.getCodTipoSolo())
                        ));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                return itens;
            }
        };

        task.setOnSucceeded(event -> {
            listaCompleta.clear();
            listaCompleta.addAll(task.getValue());
            aplicarFiltros();
        });

        task.setOnFailed(event -> {
            labelContador.setText("Erro ao carregar itens inativados.");
            if (task.getException() != null) {
                task.getException().printStackTrace();
            }
        });

        Thread th = new Thread(task, "carregar-inativos");
        th.setDaemon(true);
        th.start();
    }

    private void aplicarFiltros() {
        containerCards.getChildren().clear();

        String textoBusca = campoBusca.getText() != null ? campoBusca.getText().trim().toLowerCase() : "";

        List<ItemInativoDTO> filtrados = new ArrayList<>();
        for (ItemInativoDTO item : listaCompleta) {
            boolean categoriaOk = (categoriaAtiva == Categoria.TODOS) || (item.getCategoria() == categoriaAtiva);
            if (!categoriaOk) {
                continue;
            }

            if (!textoBusca.isEmpty()) {
                boolean matchTitulo = item.getTitulo() != null && item.getTitulo().toLowerCase().contains(textoBusca);
                if (!matchTitulo) {
                    continue;
                }
            }

            filtrados.add(item);
        }

        int total = filtrados.size();
        labelContador.setText(total + (total == 1 ? " registro inativo encontrado" : " registros inativos encontrados"));

        if (filtrados.isEmpty()) {
            VBox placeholder = new VBox(10);
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setPadding(new Insets(40, 20, 40, 20));
            Label msg = new Label("Nenhum item inativado encontrado.");
            msg.setStyle("-fx-font-size: 16px; -fx-text-fill: #888888; -fx-font-weight: bold;");
            Label subMsg = new Label("Quando itens vinculados a planos forem excluídos, eles aparecerão aqui para restauração.");
            subMsg.setStyle("-fx-font-size: 13px; -fx-text-fill: #aaaaaa;");
            placeholder.getChildren().addAll(msg, subMsg);
            containerCards.getChildren().add(placeholder);
            return;
        }

        for (ItemInativoDTO item : filtrados) {
            containerCards.getChildren().add(criarCardNode(item));
        }
    }

    private HBox criarCardNode(ItemInativoDTO item) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12, 18, 12, 18));
        card.getStyleClass().add("cards_telas");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        // Ícone da categoria
        ImageView icone = new ImageView();
        try {
            icone.setImage(new Image(getClass().getResourceAsStream(item.getCategoria().getIconePath())));
        } catch (Exception ignored) {}
        icone.setFitWidth(36);
        icone.setFitHeight(36);
        icone.setPreserveRatio(true);
        if (ContextoApp.darkTheme) {
            UIUtils.inverterCor(icone, true);
        }

        // VBox de textos
        VBox vboxTextos = new VBox(4);
        HBox.setHgrow(vboxTextos, Priority.ALWAYS);

        // Linha com Badge do tipo específico e Título
        HBox linhaTitulo = new HBox(10);
        linhaTitulo.setAlignment(Pos.CENTER_LEFT);

        Label badge = new Label(item.getTipoEspecifico().toUpperCase());
        badge.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #334155; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 4; -fx-font-size: 11;");
        if (ContextoApp.darkTheme) {
            badge.setStyle("-fx-background-color: #334155; -fx-text-fill: #CBD5E1; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 4; -fx-font-size: 11;");
        }

        Label labelTitulo = new Label(item.getTitulo());
        labelTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 15;");

        linhaTitulo.getChildren().addAll(badge, labelTitulo);

        // Subtítulo e detalhes
        String textoSub = item.getSubtitulo();
        if (item.getDetalheExtra() != null && !item.getDetalheExtra().isBlank()) {
            textoSub += "   •   " + item.getDetalheExtra();
        }
        Label labelSub = new Label(textoSub);
        labelSub.setStyle("-fx-font-size: 13; -fx-text-fill: #64748B;");

        vboxTextos.getChildren().addAll(linhaTitulo, labelSub);

        // Botão Reativar
        Button btnReativar = new Button("REATIVAR");
        btnReativar.getStyleClass().add("botao_salvar");
        btnReativar.setMinWidth(110);
        btnReativar.setPrefHeight(38);
        btnReativar.setPrefWidth(130);
        btnReativar.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12; -fx-cursor: hand; -fx-background-radius: 6;");

        ImageView icoReativar = new ImageView();
        try {
            icoReativar.setImage(new Image(getClass().getResourceAsStream("/images/restaurar.png")));
            icoReativar.setFitWidth(18);
            icoReativar.setFitHeight(18);
            UIUtils.inverterCor(icoReativar, true);
            btnReativar.setGraphic(icoReativar);
        } catch (Exception ignored) {}

        btnReativar.setOnAction(e -> reativarItem(item));

        card.getChildren().addAll(icone, vboxTextos, btnReativar);
        return card;
    }

    private void reativarItem(ItemInativoDTO item) {
        AlertaPedirConfirmacaoDados alerta = new AlertaPedirConfirmacaoDados(
            "Reativar Item",
            "Deseja reativar este item? O item voltará a ficar disponível\n para seleção em novos planos e na gestão do sistema.",
            "Item:",
            null,
            null,
            item.getTitulo() + " (" + item.getTipoEspecifico() + ")\n\n",
            null,
            null,
            null
        );

        boolean confirmou = AlertaUtils.getInstancia().pedirConfirmacao(alerta);
        if (confirmou) {
            try {
                item.getReativarAcao().run();
                AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                    "Sucesso",
                    "Item Reativado!",
                    "O item \"" + item.getTitulo() + "\" foi reativado com sucesso e agora está ativo novamente."
                ));
                carregarDadosAsync();
            } catch (Exception ex) {
                ex.printStackTrace();
                AlertaUtils.getInstancia().alertaGenerico(new AlertaGenericoDados(
                    "Erro",
                    "Falha ao Reativar!",
                    "Ocorreu um erro ao tentar reativar o item: " + ex.getMessage()
                ));
            }
        }
    }

    @FXML
    private void filtrarTodos() {
        atualizarCategoria(Categoria.TODOS, btnFiltroTodos);
    }

    @FXML
    private void filtrarGuindastes() {
        atualizarCategoria(Categoria.GUINDASTE, btnFiltroGuindaste);
    }

    @FXML
    private void filtrarEquipamentos() {
        atualizarCategoria(Categoria.EQUIPAMENTO, btnFiltroEquipamento);
    }

    @FXML
    private void filtrarEmpresas() {
        atualizarCategoria(Categoria.EMPRESA, btnFiltroEmpresa);
    }

    @FXML
    private void filtrarResponsaveis() {
        atualizarCategoria(Categoria.RESPONSAVEL, btnFiltroResponsavel);
    }

    @FXML
    private void filtrarSolos() {
        atualizarCategoria(Categoria.SOLO, btnFiltroSolo);
    }

    private void atualizarCategoria(Categoria cat, Button botaoAtivo) {
        this.categoriaAtiva = cat;

        Button[] todosBotoes = {btnFiltroTodos, btnFiltroGuindaste, btnFiltroEquipamento, btnFiltroEmpresa, btnFiltroResponsavel, btnFiltroSolo};
        for (Button b : todosBotoes) {
            b.getStyleClass().remove("botoes_menu_grande_selecionado");
            if (!b.getStyleClass().contains("botoes_menu_grande")) {
                b.getStyleClass().add("botoes_menu_grande");
            }
        }

        botaoAtivo.getStyleClass().remove("botoes_menu_grande");
        if (!botaoAtivo.getStyleClass().contains("botoes_menu_grande_selecionado")) {
            botaoAtivo.getStyleClass().add("botoes_menu_grande_selecionado");
        }

        switch (cat) {
            case GUINDASTE -> campoBusca.setPromptText("Buscar por modelo...");
            case EQUIPAMENTO -> campoBusca.setPromptText("Buscar por descrição do equipamento...");
            case EMPRESA -> campoBusca.setPromptText("Buscar por razão social ou nome...");
            case RESPONSAVEL -> campoBusca.setPromptText("Buscar por nome do responsável...");
            case SOLO -> campoBusca.setPromptText("Buscar por descrição do tipo de solo...");
            default -> campoBusca.setPromptText("Buscar pelo nome ou modelo...");
        }

        aplicarFiltros();
    }

    @FXML
    public void clicarBotaoInicio() {
        MenuBackupController.resetarParaPrimeiraGuia();
        Navegador.trocarTela("layout/MenuInicial.fxml", "layout/TelaInicial.fxml");
    }

    @FXML
    public void clicarBotaoConfiguracoes() {
        MenuBackupController.resetarParaPrimeiraGuia();
        Navegador.trocarTela("backup/MenuBackup.fxml", "backup/TelaExportarBackup.fxml");
    }
}
