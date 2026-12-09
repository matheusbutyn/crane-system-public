package com.cranesystem.crane.dto;

import java.util.List;

import com.cranesystem.crane.entity.ConfiguracaoPlanoEntity;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.services.MotorCalculoPlanoRigging;

import javafx.scene.image.Image;

public class SessaoPlanoDTO {

    public static final String TELA_PADRAO = "planos/TelaIdentificacaoPlano.fxml";

    private PlanoRiggingEntity plano = new PlanoRiggingEntity();
    private ConfiguracaoPlanoEntity configuracao = new ConfiguracaoPlanoEntity();
    private RiggerEntity riggerTerceiro = new RiggerEntity();
    private List<PlanoEquipamentoEntity> equipamentosPlano;

    private String caminhoExportacaoPdf;
    private boolean incluirCabecalhoERodape = true;
    private Image imagemAereaTemp;
    private Image imagemFrontalTemp;
    private Image imagemLateralTemp;
    private Image imagem3DTemp;
    private Image imagemTabelaTemp;
    private boolean emEdicao;
    private boolean emVisualizacao;

    private String caminhoTelaAtual = TELA_PADRAO;
    private boolean imagemTabelaOverride = false;
    private boolean imagemVistaFOverride = false;
    private boolean imagemVistaLOverride = false;
    private boolean imagemVistaAOverride = false;
    private boolean imagemVista3Override = false;
    private String restricaoViolada = null;
    private String idRascunho = null;

    private boolean camposVaziosIdent = false;
    private boolean camposVaziosGuind = false;
    private boolean camposVaziosEquip = false;
    private boolean camposVaziosParam = false;
    private boolean camposVaziosMomen = false;
    private boolean camposVaziosEstud = false;
    private boolean camposVaziosAmarr = false;
    private boolean camposVaziosVista = false;

    public SessaoPlanoDTO() {}

    public PlanoRiggingEntity getPlano() {
        return this.plano;
    }

    public ConfiguracaoPlanoEntity getConfiguracao() {
        return this.configuracao;
    }

    public RiggerEntity getRiggerTerceiro() {
        return this.riggerTerceiro;
    }

    public List<PlanoEquipamentoEntity> getEquipamentosPlano() {
        return this.equipamentosPlano;
    }

    public String getCaminhoExportacaoPdf() {
        return this.caminhoExportacaoPdf;
    }

    public boolean getExibirCabecalhoERodape() {
        return this.incluirCabecalhoERodape;
    }

    public Image getImagemTabelaTemp() {
        return this.imagemTabelaTemp;
    }

    public boolean getEmEdicao() {
        return this.emEdicao;
    }

    public boolean getEmVisualizacao() {
        return this.emVisualizacao;
    }

    public Image getImagemAereaTemp() {
        return imagemAereaTemp;
    }

    public Image getImagemFrontalTemp() {
        return imagemFrontalTemp;
    }

    public Image getImagemLateralTemp() {
        return imagemLateralTemp;
    }

    public Image getImagem3DTemp() {
        return imagem3DTemp;
    }

    public void setImagem3DTemp(Image imagem3dTemp) {
        imagem3DTemp = imagem3dTemp;
    }

    public void setImagemLateralTemp(Image imagemLateralTemp) {
        this.imagemLateralTemp = imagemLateralTemp;
    }

    public void setImagemFrontalTemp(Image imagemFrontalTemp) {
        this.imagemFrontalTemp = imagemFrontalTemp;
    }

    public void setImagemAereaTemp(Image imagemAereaTemp) {
        this.imagemAereaTemp = imagemAereaTemp;
    }

    public void setPlano(PlanoRiggingEntity plano) {
        this.plano = plano;
    }

    public void setConfiguracao(ConfiguracaoPlanoEntity configuracao) {
        this.configuracao = configuracao;
    }

    public void setRiggerTerceiro(RiggerEntity riggerTerceiro) {
        this.riggerTerceiro = riggerTerceiro;
    }

    public void setEquipamentosPlano(List<PlanoEquipamentoEntity> equipamentosPlano) {
        this.equipamentosPlano = equipamentosPlano;
    }

    public void setCaminhoExportacaoPdf(String caminhoExportacaoPdf) {
        this.caminhoExportacaoPdf = caminhoExportacaoPdf;
    }

    public void setIncluirCabecalhoERodape(boolean incluirCabecalhoERodape) {
        this.incluirCabecalhoERodape = incluirCabecalhoERodape;
    }

    public void setImagemTabelaTemp(Image imagemTabelaTemp) {
        this.imagemTabelaTemp = imagemTabelaTemp;
    }

    public double calcularLimiarSegurancaAtual() {
        if (this.configuracao == null || this.plano == null) return 0.0;
        double capMax = this.configuracao.getMomentoMax() != null ? this.configuracao.getMomentoMax() : 0.0;
        return MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(
            this.equipamentosPlano, this.plano, capMax
        );
    }

    public String calcularStatusAutomatico() {
        double limiar = calcularLimiarSegurancaAtual();
        if (limiar > 100.0 || limiar <= 0.0) {
            return "Pendente";
        }
        return "Concluído";
    }

    public void setEmEdicao(boolean emEdicao) {
        this.emEdicao = emEdicao;
    }

    public void setEmVisualizacao(boolean emVisualizacao) {
        this.emVisualizacao = emVisualizacao;
    }

    public String getCaminhoTelaAtual() {
        return (caminhoTelaAtual == null || caminhoTelaAtual.isBlank()) ? TELA_PADRAO : caminhoTelaAtual;
    }

    public void setCaminhoTelaAtual(String caminhoTelaAtual) {
        this.caminhoTelaAtual = (caminhoTelaAtual == null || caminhoTelaAtual.isBlank())
            ? TELA_PADRAO
            : caminhoTelaAtual;
    }

    public boolean isImagemTabelaOverride() {
        return imagemTabelaOverride;
    }

    public void setImagemTabelaOverride(boolean imagemTabelaOverride) {
        this.imagemTabelaOverride = imagemTabelaOverride;
    }

    public boolean isImagemVistaFOverride() {
        return imagemVistaFOverride;
    }

    public void setImagemVistaFOverride(boolean imagemVistaFOverride) {
        this.imagemVistaFOverride = imagemVistaFOverride;
    }

    public boolean isImagemVistaLOverride() {
        return imagemVistaLOverride;
    }

    public void setImagemVistaLOverride(boolean imagemVistaLOverride) {
        this.imagemVistaLOverride = imagemVistaLOverride;
    }

    public boolean isImagemVistaAOverride() {
        return imagemVistaAOverride;
    }

    public void setImagemVistaAOverride(boolean imagemVistaAOverride) {
        this.imagemVistaAOverride = imagemVistaAOverride;
    }

    public boolean isImagemVista3Override() {
        return imagemVista3Override;
    }

    public void setImagemVista3Override(boolean imagemVista3Override) {
        this.imagemVista3Override = imagemVista3Override;
    }

    public String getRestricaoViolada() {
        return restricaoViolada;
    }

    public void setRestricaoViolada(String restricaoViolada) {
        this.restricaoViolada = restricaoViolada;
    }

    public String getIdRascunho() {
        return idRascunho;
    }

    public void setIdRascunho(String idRascunho) {
        this.idRascunho = idRascunho;
    }

    public boolean isCamposVaziosIdent() { return camposVaziosIdent; }
    public void setCamposVaziosIdent(boolean camposVaziosIdent) { this.camposVaziosIdent = camposVaziosIdent; }

    public boolean isCamposVaziosGuind() { return camposVaziosGuind; }
    public void setCamposVaziosGuind(boolean camposVaziosGuind) { this.camposVaziosGuind = camposVaziosGuind; }

    public boolean isCamposVaziosEquip() { return camposVaziosEquip; }
    public void setCamposVaziosEquip(boolean camposVaziosEquip) { this.camposVaziosEquip = camposVaziosEquip; }

    public boolean isCamposVaziosParam() { return camposVaziosParam; }
    public void setCamposVaziosParam(boolean camposVaziosParam) { this.camposVaziosParam = camposVaziosParam; }

    public boolean isCamposVaziosMomen() { return camposVaziosMomen; }
    public void setCamposVaziosMomen(boolean camposVaziosMomen) { this.camposVaziosMomen = camposVaziosMomen; }

    public boolean isCamposVaziosEstud() { return camposVaziosEstud; }
    public void setCamposVaziosEstud(boolean camposVaziosEstud) { this.camposVaziosEstud = camposVaziosEstud; }

    public boolean isCamposVaziosAmarr() { return camposVaziosAmarr; }
    public void setCamposVaziosAmarr(boolean camposVaziosAmarr) { this.camposVaziosAmarr = camposVaziosAmarr; }

    public boolean isCamposVaziosVista() { return camposVaziosVista; }
    public void setCamposVaziosVista(boolean camposVaziosVista) { this.camposVaziosVista = camposVaziosVista; }

    public boolean possuiCamposObrigatoriosVazios() {
        return camposVaziosAmarr || camposVaziosEquip || camposVaziosEstud
            || camposVaziosGuind || camposVaziosIdent || camposVaziosMomen || camposVaziosParam;
    }

    /** Limpa apenas os marcadores de campos vazios antes de uma nova revalidação, preservando overrides de imagens. */
    public void limparFlagsValidacao() {
        camposVaziosIdent = false;
        camposVaziosGuind = false;
        camposVaziosEquip = false;
        camposVaziosParam = false;
        camposVaziosMomen = false;
        camposVaziosEstud = false;
        camposVaziosAmarr = false;
        camposVaziosVista = false;
    }

    /** Reinicia completamente o estado de validação, restrições e overrides de imagem ao iniciar/carregar sessão. */
    public void resetarEstadoValidacaoENavegacao() {
        limparFlagsValidacao();
        restricaoViolada = null;
        imagemTabelaOverride = false;
        imagemVistaFOverride = false;
        imagemVistaLOverride = false;
        imagemVistaAOverride = false;
        imagemVista3Override = false;
        caminhoTelaAtual = TELA_PADRAO;
    }
}
