package com.cranesystem.crane.entity;

import java.time.LocalDateTime;

public class PlanoRiggingEntity {
    private Integer codPlano;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataModificacao;
	private String statusPlano;
    private Integer revisaoInt;
    private Integer revisaoExt;
    private String siglaPlano;
    private String siglaForm;
    private String descObjeto;
    private String descMargObjeto;
	private String descCarga;
    private Integer qtdCarga;
    private Double pesoCarga;
    private String descCabo;
	private Double compCabo; 
	private	Double pesoPorCompCabo;
	private Integer pernasCabo;        
    private Double diamCabo;
    private Double compEslinga;
    private Double catetoAdjB;
    private Double catetoAdjC;
    private Double raioEslinga;
    private Integer qtdPtsPega;
	private String local;
    private Double resisSolo;
    private Integer codSolicit;
    private Integer codExec;
    private Integer codGuind;
    private Integer codRigger;
    private Integer codEng;
    private Integer codConfig;
    private Integer codTipoSolo;
    private Integer codPlanoOrigem;
    private String motivoRevisao;

    public PlanoRiggingEntity(){};

    public PlanoRiggingEntity(Integer codPlano, LocalDateTime dataAbertura, LocalDateTime dataModificacao, String statusPlano, Integer revisaoInt, Integer revisaoExt,
        String siglaPlano, String siglaForm, String descObjeto, String descMargObjeto, String descCarga, Integer qtdCarga, Double pesoCarga, String descCabo, Double compCabo,
        Double pesoPorCompCabo, Integer pernasCabo, Double diamCabo, Double compEslinga, Double catetoAdjB, Double catetoAdjC, Double raioEslinga, Integer qtdPtsPega, String local,
        Double resisSolo, Integer codSolicit, Integer codExec, Integer codGuind, Integer codRigger, Integer codEng, Integer codConfig, Integer codTipoSolo){
        this.codPlano = codPlano;
        this.dataAbertura = dataAbertura;
        this.dataModificacao = dataModificacao;
        this.statusPlano = statusPlano;
        this.revisaoInt = revisaoInt;
        this.revisaoExt = revisaoExt;
        this.siglaPlano = siglaPlano;
        this.siglaForm = siglaForm;
        this.descObjeto = descObjeto;
        this.descMargObjeto = descMargObjeto;
        this.descCarga = descCarga;
        this.qtdCarga = qtdCarga;
        this.pesoCarga = pesoCarga;
        this.descCabo = descCabo;
        this.compCabo = compCabo; 
        this.pesoPorCompCabo = pesoPorCompCabo;
        this.pernasCabo = pernasCabo;        
        this.diamCabo = diamCabo;
        this.compEslinga = compEslinga;
        this.catetoAdjB = catetoAdjB;
        this.catetoAdjC = catetoAdjC;
        this.raioEslinga = raioEslinga;
        this.qtdPtsPega = qtdPtsPega;
        this.local = local;
        this.resisSolo = resisSolo;
        this.codSolicit = codSolicit;
        this.codExec = codExec;
        this.codGuind = codGuind;
        this.codRigger = codRigger;
        this.codEng = codEng;
        this.codConfig = codConfig;
        this.codTipoSolo = codTipoSolo;
    }

    public Integer getCodPlano() {
        return this.codPlano;
    }
    public LocalDateTime getDataAbertura() {
        return this.dataAbertura;
    }
    public LocalDateTime getDataModificacao() {
        return this.dataModificacao;
    }
    public String getStatusPlano() {
        return this.statusPlano;
    }
    public Integer getRevisaoInt() {
        return this.revisaoInt;
    }
    public Integer getRevisaoExt() {
        return this.revisaoExt;
    }
    public String getSiglaPlano(){
        return this.siglaPlano;
    }
    public String getSiglaForm() {
        return this.siglaForm;
    }
    public String getDescObjeto() {
        return this.descObjeto;
    }
    public String getDescMargObjeto() {
        return this.descMargObjeto;
    }
    public String getDescCarga() {
        return this.descCarga;
    }
    public Integer getQtdCarga() {
        return this.qtdCarga;
    }
    public Double getPesoCarga() {
        return this.pesoCarga;
    }
    public String getDescCabo(){
        return this.descCabo;
    }
    public Double getCompCabo(){
        return this.compCabo; 
    }
    public Double getPesoPorCompCabo(){
        return this.pesoPorCompCabo;
    }
    public Integer getPernasCabo(){
        return this.pernasCabo;
    }
    public Double getDiamCabo(){
        return this.diamCabo;
    }        
    public Double getCompEslinga() {
        return this.compEslinga;
    }
    public Double getCatetoAdjB() {
        return this.catetoAdjB;
    }
    public Double getCatetoAdjC() {
        return this.catetoAdjC;
    }
    public Double getRaioEslinga() {
        return this.raioEslinga;
    }
    public Integer getQtdPtsPega() {
        return this.qtdPtsPega;
    }
    public String getLocal() {
        return this.local;
    }
    public Double getResisSolo(){
        return this.resisSolo;
    };
    public Integer getCodSolicit() {
        return this.codSolicit;
    }
    public Integer getCodExec() {
        return this.codExec;
    }
    public Integer getCodGuind() {
        return this.codGuind;
    }
    public Integer getCodRigger() {
        return this.codRigger;
    }
    public Integer getCodEng() {
        return this.codEng;
    }
    public Integer getCodConfig() {
        return this.codConfig;
    }
    public Integer getCodTipoSolo() {
        return this.codTipoSolo;
    }

    public void setCodPlano(Integer codPlano) {
        this.codPlano = codPlano;
    }
    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }
    public void setDataModificacao(LocalDateTime dataModificacao) {
        this.dataModificacao = dataModificacao;
    }
    public void setStatusPlano(String statusPlano) {
        this.statusPlano = statusPlano;
    }
    public void setRevisaoInt(Integer revisaoInt) {
        this.revisaoInt = revisaoInt;
    }
    public void setRevisaoExt(Integer revisaoExt) {
        this.revisaoExt = revisaoExt;
    }
    public void setSiglaPlano(String siglaPlano) {
        this.siglaPlano = siglaPlano;
    }
    public void setSiglaForm(String siglaForm) {
        this.siglaForm = siglaForm;
    }
    public void setDescObjeto(String descObjeto) {
        this.descObjeto = descObjeto;
    }
    public void setDescMargObjeto(String descMargObjeto) {
        this.descMargObjeto = descMargObjeto;
    }
    public void setDescCarga(String descCarga) {
        this.descCarga = descCarga;
    }
    public void setQtdCarga(Integer qtdCarga) {
        this.qtdCarga = qtdCarga;
    }
    public void setPesoCarga(Double pesoCarga) {
        this.pesoCarga = pesoCarga;
    }
    public void setDescCabo(String descCabo){
        this.descCabo = descCabo;
    }
    public void setCompCabo(Double compCabo){
        this.compCabo = compCabo; 
    }
    public void setPesoPorCompCabo(Double pesoPorCompCabo){
        this.pesoPorCompCabo = pesoPorCompCabo;
    }
    public void setPernasCabo(Integer pernasCabo){
        this.pernasCabo = pernasCabo;
    }
    public void setDiamCabo(Double diamCabo){
        this.diamCabo = diamCabo;
    }    
    public void setCompEslinga(Double compEslinga) {
        this.compEslinga = compEslinga;
    }
    public void setCatetoAdjB(Double catetoAdjB) {
        this.catetoAdjB = catetoAdjB;
    }
    public void setCatetoAdjC(Double catetoAdjC) {
        this.catetoAdjC = catetoAdjC;
    }
    public void setRaioEslinga(Double raioEslinga) {
        this.raioEslinga = raioEslinga;
    }
    public void setQtdPtsPega(Integer qtdPtsPega) {
        this.qtdPtsPega = qtdPtsPega;
    }
    public void setLocal(String local) {
        this.local = local;
    }
    public void setResisSolo(Double resisSolo){
        this.resisSolo = resisSolo;
    }
    public void setCodSolicit(Integer codSolicit) {
        this.codSolicit = codSolicit;
    }
    public void setCodExec(Integer codExec) {
        this.codExec = codExec;
    }
    public void setCodGuind(Integer codGuind) {
        this.codGuind = codGuind;
    }
    public void setCodRigger(Integer codRigger) {
        this.codRigger = codRigger;
    }
    public void setCodEng(Integer codEng) {
        this.codEng = codEng;
    }
    public void setCodConfig(Integer codConfig) {
        this.codConfig = codConfig;
    }
    public void setCodTipoSolo(Integer codTipoSolo){
        this.codTipoSolo = codTipoSolo;
    }
    public Integer getCodPlanoOrigem() {
        return this.codPlanoOrigem;
    }
    public void setCodPlanoOrigem(Integer codPlanoOrigem) {
        this.codPlanoOrigem = codPlanoOrigem;
    }
    public String getMotivoRevisao() {
        return this.motivoRevisao;
    }
    public void setMotivoRevisao(String motivoRevisao) {
        this.motivoRevisao = motivoRevisao;
    }
}
