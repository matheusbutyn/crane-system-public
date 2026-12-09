package com.cranesystem.crane.dto;

public class EquipamentoCardDTO {
    private boolean ativo = true;
    private Integer codEquip;
    private String descricao;
    private String tipoEquip;
    private double peso;

    public EquipamentoCardDTO(){};

  public EquipamentoCardDTO(Integer codEquip, String descricao, String tipoEquip, double peso){
        this.codEquip = codEquip;
        this.descricao = descricao;
        this.tipoEquip = tipoEquip;
        this.peso = peso;
    }

    public Integer getCodEquip(){
        return this.codEquip;
    }
    public String getDescricao(){
        return this.descricao;
    }
    public String getTipoEquip(){
        return this.tipoEquip;
    }
    public double getPeso(){
        return this.peso;
    }

    public void setCodEquip(Integer codEquip){
        this.codEquip = codEquip;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
    public void setTipoEquip(String tipoEquip){
        this.tipoEquip = tipoEquip;
    }
    public void setPeso(double peso){
        this.peso = peso;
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