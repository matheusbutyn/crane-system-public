package com.cranesystem.crane.entity;

import com.cranesystem.crane.utils.ConversorNumericoUtils;

public class EquipamentoEntity {
    private boolean ativo = true;
    private Integer codEquip;
    private String descricao;
    private double peso;
    private Integer codTipoEq;

    public EquipamentoEntity(){};

    public EquipamentoEntity(Integer codEquip, String descricao, double peso, Integer codTipoEq){
        this.codEquip = codEquip;
        this.descricao = descricao;
        this.peso = peso;
        this.codTipoEq = codTipoEq;
    }

    public Integer getCodEquip(){
        return this.codEquip;
    }
    public String getDescricao(){
        return this.descricao;
    }
    public double getPeso(){
        return this.peso;
    }
    public Integer getCodTipoEq(){
        return this.codTipoEq;
    }

    public void setCodEquip(Integer codEquip){
        this.codEquip = codEquip;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
    public void setPeso(double peso){
        this.peso = peso;
    }
    public void setCodTipoEq(Integer codTipoEq){
        this.codTipoEq = codTipoEq;
    }

    @Override 
    public String toString(){
        String sufixo = ativo ? "" : " (Inativo)";
        return (descricao != null ? descricao : "") + sufixo + "  |  PESO: " + ConversorNumericoUtils.formatarDoubleParaBr(peso);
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
}
