package com.cranesystem.crane.entity;

import com.cranesystem.crane.utils.ConversorNumericoUtils;

public class TipoSoloEntity {
    private boolean ativo = true;
    private Integer codTipoSolo;
    private String descricao;
    private Double resisPadraoMin;
    private Double resisPadraoMax;

    public TipoSoloEntity(){};

    public TipoSoloEntity(Integer codTipoSolo, String descricao, Double resisPadraoMin, Double resisPadraoMax){
        this(codTipoSolo, descricao, resisPadraoMin, resisPadraoMax, true);
    }

    public TipoSoloEntity(Integer codTipoSolo, String descricao, Double resisPadraoMin, Double resisPadraoMax, boolean ativo){
        this.codTipoSolo = codTipoSolo;
        this.descricao = descricao;
        this.resisPadraoMin = resisPadraoMin;
        this.resisPadraoMax = resisPadraoMax;
        this.ativo = ativo;
    }

    public Integer getCodTipoSolo(){
        return this.codTipoSolo;
    }
    public String getDescricao(){
        return this.descricao;
    }
    public Double getResisPadraoMin(){
        return this.resisPadraoMin;
    }
    public Double getResisPadraoMax(){
        return this.resisPadraoMax;
    }

    public void setCodTipoSolo(Integer codTipoSolo){
        this.codTipoSolo = codTipoSolo;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
    public void setResisPadraoMin(Double resisPadraoMin){
        this.resisPadraoMin = resisPadraoMin;
    }
    public void setResisPadraoMax(Double resisPadraoMax){
        this.resisPadraoMax = resisPadraoMax;
    }

    public boolean isAtivo() {
        return this.ativo;
    }
    public boolean getAtivo() {
        return this.ativo;
    }
    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        String sufixoInativo = ativo ? "" : " (Inativo)";
        if (resisPadraoMin != null && resisPadraoMax != null) {
            String intervalo;
            if (Double.compare(resisPadraoMin, resisPadraoMax) == 0) {
                intervalo = ConversorNumericoUtils.formatarDoubleParaBr(resisPadraoMin) + " kgf/cm²";
            } else {
                intervalo = ConversorNumericoUtils.formatarDoubleParaBr(resisPadraoMin) + " a " + ConversorNumericoUtils.formatarDoubleParaBr(resisPadraoMax) + " kgf/cm²";
            }
            return (descricao != null ? descricao : "") + sufixoInativo + "  |  " + intervalo;
        }
        return (descricao != null ? descricao : "") + sufixoInativo;
    }
}
