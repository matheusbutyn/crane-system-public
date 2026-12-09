package com.cranesystem.crane.entity;

public class ConfiguracaoPlanoEntity {
    Integer codConfig;
    Double momentoMax;    
    Double compLanca;     
    Double lancaAnguloMin;
    Double lancaAnguloMax;
    Double compJib;       
    Integer offsetJib;   
    Double raioOpMax;     
    String tambor;
    Double ventoMax;
    String giroQuadIni;
    String giroQuadFin;
    Integer qtdSapatas;
    String aberturaSapatas;
    Double sapatasMedLongit;
    Double sapatasMedLateral;
    
    public ConfiguracaoPlanoEntity(){};

    public ConfiguracaoPlanoEntity(Integer codConfig, Double momentoMax, Double compLanca, Double lancaAnguloMin, Double lancaAnguloMax, Double compJib, Integer offsetJib,
        Double raioOpMax, String tambor, Double ventoMax, String giroQuadIni, String giroQuadFin, Integer qtdSapatas, String aberturaSapatas,
        Double sapatasMedLongit, Double sapatasMedLateral){
        this.codConfig = codConfig;
        this.momentoMax = momentoMax;    
        this.compLanca = compLanca;
        this.lancaAnguloMin = lancaAnguloMin;
        this.lancaAnguloMax = lancaAnguloMax;
        this.compJib = compJib;       
        this.offsetJib = offsetJib;   
        this.raioOpMax = raioOpMax;     
        this.tambor = tambor;
        this.ventoMax = ventoMax;
        this.giroQuadIni = giroQuadIni;
        this.giroQuadFin = giroQuadFin;
        this.qtdSapatas = qtdSapatas;
        this.aberturaSapatas = aberturaSapatas;
        this.sapatasMedLongit = sapatasMedLongit;
        this.sapatasMedLateral = sapatasMedLateral;
    }

    public Integer getCodConfig() {
        return this.codConfig;
    }
    public Double getMomentoMax() {
        return this.momentoMax;
    }
    public Double getCompLanca() {
        return this.compLanca;
    }
    public Double getLancaAnguloMin() {
        return this.lancaAnguloMin;
    }
    public Double getLancaAnguloMax() {
        return this.lancaAnguloMax;
    }
    public Double getCompJib() {
        return this.compJib;
    }
    public Integer getOffsetJib() {
        return this.offsetJib;
    }
    public Double getRaioOpMax() {
        return this.raioOpMax;
    }
    public String getTambor() {
        return this.tambor;
    }
    public Double getVentoMax() {
        return this.ventoMax;
    }
    public String getGiroQuadIni() {
        return this.giroQuadIni;
    }
    public String getGiroQuadFin() {
        return this.giroQuadFin;
    }
    public Integer getQtdSapatas() {
        return this.qtdSapatas;
    }
    public String getAberturaSapatas() {
        return this.aberturaSapatas;
    }
    public Double getSapatasMedLongit() {
        return this.sapatasMedLongit;
    }
    public Double getSapatasMedLateral() {
        return this.sapatasMedLateral;
    }

    public void setCodConfig(Integer codConfig) {
        this.codConfig = codConfig;
    }
    public void setMomentoMax(Double momentoMax) {
        this.momentoMax = momentoMax;
    }
    public void setCompLanca(Double compLanca) {
        this.compLanca = compLanca;
    }
    public void setLancaAnguloMin(Double lancaAnguloMin) {
        this.lancaAnguloMin = lancaAnguloMin;
    }
    public void setLancaAnguloMax(Double lancaAnguloMax) {
        this.lancaAnguloMax = lancaAnguloMax;
    }
    public void setCompJib(Double compJib) {
        this.compJib = compJib;
    }
    public void setOffsetJib(Integer offsetJib) {
        this.offsetJib = offsetJib;
    }
    public void setRaioOpMax(Double raioOpMax) {
        this.raioOpMax = raioOpMax;
    }
    public void setTambor(String tambor) {
        this.tambor = tambor;
    }
    public void setVentoMax(Double ventoMax) {
        this.ventoMax = ventoMax;
    }
    public void setGiroQuadIni(String giroQuadIni) {
        this.giroQuadIni = giroQuadIni;
    }
    public void setGiroQuadFin(String giroQuadFin) {
        this.giroQuadFin = giroQuadFin;
    }
    public void setQtdSapatas(Integer qtdSapatas) {
        this.qtdSapatas = qtdSapatas;
    }
    public void setAberturaSapatas(String aberturaSapatas) {
        this.aberturaSapatas = aberturaSapatas;
    }
    public void setSapatasMedLongit(Double sapatasMedLongit) {
        this.sapatasMedLongit = sapatasMedLongit;
    }
    public void setSapatasMedLateral(Double sapatasMedLateral) {
        this.sapatasMedLateral = sapatasMedLateral;
    }
}
