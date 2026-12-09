package com.cranesystem.crane.entity;

public class PlanoEquipamentoEntity {
    private Integer codPlanoEq;
    private Integer qtd;
    private Double pesoAtribuido;
    private boolean compoeLevantTotal;
    private boolean compoeIcamento;
    private boolean compoeMassaEslinga;
    private Integer codPlano;
    private Integer codEquip;

    public PlanoEquipamentoEntity(){};

    public PlanoEquipamentoEntity(Integer codPlanoEq, Integer qtd, Double pesoAtribuido, boolean compoeLevantTotal, boolean compoeIcamento,
        boolean compoeMassaEslinga, Integer codPlano, Integer codEquip){
            this.codPlanoEq = codPlanoEq;
            this.qtd = qtd;
            this.pesoAtribuido = pesoAtribuido;
            this.compoeLevantTotal= compoeLevantTotal;
            this.compoeIcamento = compoeIcamento;
            this.compoeMassaEslinga = compoeMassaEslinga;
            this.codPlano = codPlano;
            this.codEquip = codEquip;
         }

    public Integer getCodPlanoEq() {
        return this.codPlanoEq;
    }
    public Integer getQtd() {
        return this.qtd;
    }
    public Double getPesoAtribuido() {
        return this.pesoAtribuido;
    }
    public boolean getCompoeLevantTotal() {
        return this.compoeLevantTotal;
    }
    public boolean getCompoeIcamento() {
        return this.compoeIcamento;
    }
    public boolean getCompoeMassaEslinga() {
        return this.compoeMassaEslinga;
    }
    public Integer getCodPlano() {
        return this.codPlano;
    }
    public Integer getCodEquip() {
        return this.codEquip;
    }

    public void setCodPlanoEq(Integer codPlanoEq) {
        this.codPlanoEq = codPlanoEq;
    }
    public void setQtd(Integer qtd) {
        this.qtd = qtd;
    }
    public void setPesoAtribuido(Double pesoAtribuido) {
        this.pesoAtribuido = pesoAtribuido;
    }
    public void setCompoeLevantTotal(boolean compoeLevantTotal) {
        this.compoeLevantTotal = compoeLevantTotal;
    }
    public void setCompoeIcamento(boolean compoeIcamento) {
        this.compoeIcamento = compoeIcamento;
    }
    public void setCompoeMassaEslinga(boolean compoeMassaEslinga) {
        this.compoeMassaEslinga = compoeMassaEslinga;
    }
    public void setCodPlano(Integer codPlano) {
        this.codPlano = codPlano;
    }
    public void setCodEquip(Integer codEquip) {
        this.codEquip = codEquip;
    }
}
