package com.cranesystem.crane.state;

import com.cranesystem.crane.controller.gerenciamento.ITelaManipular;
import com.cranesystem.crane.controller.gerenciamento.empresas.TelaGerenciarEmpresaController;
import com.cranesystem.crane.controller.gerenciamento.equipamento.TelaGerenciarEquipamentoController;
import com.cranesystem.crane.controller.gerenciamento.guindaste.TelaGerenciarGuindasteController;
import com.cranesystem.crane.controller.gerenciamento.plano.TelaConsultarPlanosController;
import com.cranesystem.crane.controller.gerenciamento.responsavel.TelaGerenciarResponsavelController;
import com.cranesystem.crane.controller.planos.ITelaPlano;
import com.cranesystem.crane.controller.planos.MenuElaborarPlanoController;
import com.cranesystem.crane.dto.EmpresaCardDTO;
import com.cranesystem.crane.dto.EquipamentoCardDTO;
import com.cranesystem.crane.dto.GuindasteCardDTO;
import com.cranesystem.crane.dto.PlanoCardDTO;
import com.cranesystem.crane.dto.ResponsavelCardDTO;
import com.cranesystem.crane.dto.SessaoPlanoDTO;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

public class ContextoApp {
    // Preferência visual global de tema
    public static boolean darkTheme = true;
    private static ContextoApp instancia;

    private ITelaManipular telaManipularAtiva;
    private ITelaPlano telaPlanoAtiva;
    private SessaoPlanoDTO sessaoPlano;
    private SessaoPlanoDTO sessaoPlanoEmPausa;
    private PlanoCardDTO planoManipulado;
    private boolean voltarParaPlano = false;
    private boolean editarTabelaDeCarga = false;
    private Boolean desativarMenuLateral = false;
    private TelaGerenciarEquipamentoController controladorTelaEquipamento;
    private TelaGerenciarGuindasteController controladorTelaGuindaste;
    private TelaGerenciarResponsavelController controladorTelaResponsavel;
    private TelaGerenciarEmpresaController controladorTelaEmpresa;
    private MenuElaborarPlanoController controladorMenuElaborarPlano;
    private TelaConsultarPlanosController controladorTelaConsultarPlanos;

    private EquipamentoCardDTO equipamentoManipulado;
    private GuindasteCardDTO guindasteManipulado;
    private ResponsavelCardDTO responsavelManipulado;
    private TipoDoResponsavel tipoResponsavelManipulado;
    private EmpresaCardDTO empresaManipulada;

    private ContextoApp() {}

    public enum TipoDoResponsavel {
        RIGGER(0),
        ENGENHEIRO(1);

        private final int code;
        TipoDoResponsavel(int code) { this.code = code; }
        public int getCode() { return code; }
    }

    public enum TipoDaTelaPlano {
        IDENTIFICACAO(0),
        GUINDASTE(1),
        EQUIPAMENTO(2),
        PARAMETROS(3),
        MOMENTO(4),
        ESTUDO(5),
        AMARRACAO(6),
        VISTAS(7),
        FINALIZACAO(8);
        private final int code;
        TipoDaTelaPlano(int code) { this.code = code; }
        public int getCode() { return code; }
    }

    private final ObjectProperty<TipoDaTelaPlano> qualTelaPlano =
        new SimpleObjectProperty<>(this, "qualTelaPlano", TipoDaTelaPlano.IDENTIFICACAO);

    public final void setQualTelaPlano(TipoDaTelaPlano valor) {
        this.qualTelaPlano.set(valor);
    }

    public final TipoDaTelaPlano getQualTelaPlano() {
        return this.qualTelaPlano.get();
    }

    public ObjectProperty<TipoDaTelaPlano> qualTelaPlanoProperty() {
        return this.qualTelaPlano;
    }

    public ITelaManipular getTelaManipularAtiva() {
        return telaManipularAtiva;
    }

    public void setTelaManipularAtiva(ITelaManipular telaManipularAtiva) {
        this.telaManipularAtiva = telaManipularAtiva;
    }

    public ITelaPlano getTelaPlanoAtiva() {
        return telaPlanoAtiva;
    }

    public void setTelaPlanoAtiva(ITelaPlano telaPlanoAtiva) {
        this.telaPlanoAtiva = telaPlanoAtiva;
    }

    public final void setVoltarParaPlano(boolean voltarParaPlano) {
        this.voltarParaPlano = voltarParaPlano;
    }

    public final boolean getVoltarParaPlano() {
        return voltarParaPlano;
    }

    public final void setEditarTabelaDeCarga(boolean editarTabelaDeCarga) {
        this.editarTabelaDeCarga = editarTabelaDeCarga;
    }

    public final boolean getEditarTabelaDeCarga() {
        return editarTabelaDeCarga;
    }

    public final void setDesativarMenuLateral(Boolean desativarMenuLateral) {
        this.desativarMenuLateral = desativarMenuLateral;
    }

    public final Boolean getDesativarMenuLateral() {
        return desativarMenuLateral;
    }

    public PlanoCardDTO getPlanoManipulado() {
        return planoManipulado;
    }

    public void setPlanoManipulado(PlanoCardDTO planoManipulado) {
        this.planoManipulado = planoManipulado;
    }

    public static ContextoApp getInstancia() {
        if (instancia == null) {
            instancia = new ContextoApp();
        }
        return instancia;
    }

    public void limparInstancia() {
        controladorTelaEquipamento = null;
        controladorTelaGuindaste = null;
        controladorTelaResponsavel = null;
        controladorTelaEmpresa = null;
        equipamentoManipulado = null;
        guindasteManipulado = null;
        responsavelManipulado = null;
        tipoResponsavelManipulado = null;
        empresaManipulada = null;
        voltarParaPlano = false;
        telaManipularAtiva = null;
        telaPlanoAtiva = null;
        editarTabelaDeCarga = false;
        desativarMenuLateral = false;
        sessaoPlanoEmPausa = null;
    }

    public void setControladorMenuElaborarPlano(MenuElaborarPlanoController controladorMenuElaborarPlano) {
        this.controladorMenuElaborarPlano = controladorMenuElaborarPlano;
    }

    public void setSessaoPlano(SessaoPlanoDTO sessaoPlano) {
        if (sessaoPlano == null && this.sessaoPlanoEmPausa != null) {
            this.sessaoPlano = this.sessaoPlanoEmPausa;
            this.sessaoPlanoEmPausa = null;
            return;
        }
        this.sessaoPlano = sessaoPlano;
    }

    public String getCaminhoTelaPlanoAtual() {
        if (this.sessaoPlano != null) {
            return this.sessaoPlano.getCaminhoTelaAtual();
        }
        if (this.sessaoPlanoEmPausa != null) {
            return this.sessaoPlanoEmPausa.getCaminhoTelaAtual();
        }
        return SessaoPlanoDTO.TELA_PADRAO;
    }

    public void setCaminhoTelaPlanoAtual(String caminhoTela) {
        if (this.sessaoPlano != null) {
            this.sessaoPlano.setCaminhoTelaAtual(caminhoTela);
        }
    }

    public void iniciarVisualizacao(SessaoPlanoDTO sessaoVisualizar) {
        if (this.sessaoPlano != null && !this.sessaoPlano.getEmVisualizacao()) {
            this.sessaoPlanoEmPausa = this.sessaoPlano;
        }
        sessaoVisualizar.setEmVisualizacao(true);
        sessaoVisualizar.setCaminhoTelaAtual(SessaoPlanoDTO.TELA_PADRAO);
        this.sessaoPlano = sessaoVisualizar;
    }

    public void finalizarVisualizacao() {
        if (this.sessaoPlanoEmPausa != null) {
            this.sessaoPlano = this.sessaoPlanoEmPausa;
            this.sessaoPlanoEmPausa = null;
        } else if (this.sessaoPlano != null && this.sessaoPlano.getEmVisualizacao()) {
            this.sessaoPlano = null;
        }
    }

    public boolean isModoVisualizacao() {
        return this.sessaoPlano != null && this.sessaoPlano.getEmVisualizacao();
    }

    public SessaoPlanoDTO getSessaoPlanoEmPausa() {
        return this.sessaoPlanoEmPausa;
    }

    public void setControladorEquipamento(TelaGerenciarEquipamentoController controlador) {
        this.controladorTelaEquipamento = controlador;
    }

    public void setControladorGuindaste(TelaGerenciarGuindasteController controlador) {
        this.controladorTelaGuindaste = controlador;
    }

    public void setControladorEmpresa(TelaGerenciarEmpresaController controlador) {
        this.controladorTelaEmpresa = controlador;
    }

    public void setEquipamentoManipulado(EquipamentoCardDTO equipamento) {
        this.equipamentoManipulado = equipamento;
    }

    public void setGuindasteManipulado(GuindasteCardDTO guindaste) {
        this.guindasteManipulado = guindaste;
    }

    public TelaConsultarPlanosController getControladorTelaConsultarPlanos() {
        return controladorTelaConsultarPlanos;
    }

    public void setControladorTelaConsultarPlanos(TelaConsultarPlanosController controladorTelaConsultarPlanos) {
        this.controladorTelaConsultarPlanos = controladorTelaConsultarPlanos;
    }

    public void setControladorResponsavel(TelaGerenciarResponsavelController controlador) {
        this.controladorTelaResponsavel = controlador;
    }

    public void setResponsavelManipulado(ResponsavelCardDTO responsavel) {
        this.responsavelManipulado = responsavel;
    }

    public void setTipoResponsavelManipulado(TipoDoResponsavel tipoResponsavel) {
        this.tipoResponsavelManipulado = tipoResponsavel;
    }

    public void setEmpresaManipulada(EmpresaCardDTO empresa) {
        this.empresaManipulada = empresa;
    }

    public SessaoPlanoDTO getSessaoPlano() {
        return this.sessaoPlano;
    }

    public TelaGerenciarEquipamentoController getControladorTelaEquipamento() {
        return this.controladorTelaEquipamento;
    }

    public EquipamentoCardDTO getEquipamentoManipulado() {
        return this.equipamentoManipulado;
    }

    public MenuElaborarPlanoController getControladorMenuElaborarPlano() {
        return controladorMenuElaborarPlano;
    }

    public TelaGerenciarGuindasteController getControladorTelaGuindaste() {
        return this.controladorTelaGuindaste;
    }

    public GuindasteCardDTO getGuindasteManipulado() {
        return this.guindasteManipulado;
    }

    public TelaGerenciarEmpresaController getControladorTelaEmpresa() {
        return this.controladorTelaEmpresa;
    }

    public TelaGerenciarResponsavelController getControladorTelaResponsavel() {
        return this.controladorTelaResponsavel;
    }

    public ResponsavelCardDTO getResponsavelManipulado() {
        return this.responsavelManipulado;
    }

    public TipoDoResponsavel getTipoResponsavelManipulado() {
        return this.tipoResponsavelManipulado;
    }

    public EmpresaCardDTO getEmpresaManipulada() {
        return this.empresaManipulada;
    }
}
