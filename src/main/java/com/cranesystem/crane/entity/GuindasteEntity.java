package com.cranesystem.crane.entity;

import java.util.List;

public class GuindasteEntity {
    private boolean ativo = true;
    private Integer codGuind;
    private String modelo;
    private String descricao;
    private String descAdic;
    private String nomeImag;
    private Double peso;
    private Double capacMax;
    private Double cpTotal;
    private Double lancaMax; 
    private Double jibMax;
    private Double alturaCapacMax;
    private Double raioMin;
    private Double raioMax;
    private Double sapataLong;
    private Double sapataLater;
    private Integer codFabric;
    private List<EquipamentoEntity> equipamentos;

    public GuindasteEntity(){};

    public GuindasteEntity(Integer codGuind, String modelo, String descricao, String descAdic, String nomeImag, Double peso, Double capacMax,
        Double cpTotal, Double lancaMax, Double jibMax, Double alturaCapacMax, Double raioMin, Double raioMax, Double sapataLong, Double sapataLater, Integer codFabric,
        List<EquipamentoEntity> equipamentos){
        this.codGuind = codGuind;
        this.modelo = modelo;
        this.descricao = descricao;
        this.descAdic = descAdic;
        this.nomeImag = nomeImag;
        this.peso = peso;
        this.capacMax = capacMax;
        this.cpTotal = cpTotal;
        this.lancaMax = lancaMax;
        this.jibMax = jibMax;
        this.alturaCapacMax = alturaCapacMax;
        this.raioMin = raioMin;
        this.raioMax = raioMax;
        this.sapataLong = sapataLong;
        this.sapataLater = sapataLater;
        this.codFabric = codFabric;
        this.equipamentos = equipamentos;
    }

    public void setCodGuind(Integer codGuind) {
        this.codGuind = codGuind;
    }
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    public void setDescAdic(String descAdic) {
        this.descAdic = descAdic;
    }
    public void setNomeImag(String NomeImag) {
        this.nomeImag = NomeImag;
    }
    public void setPeso(Double peso) {
        this.peso = peso;
    }
    public void setCapacMax(Double capacMax) {
        this.capacMax = capacMax;
    }
    public void setCpTotal(Double cpTotal) {
        this.cpTotal = cpTotal;
    }
    public void setLancaMax(Double lancaMax) {
        this.lancaMax = lancaMax;
    }
    public void setJibMax(Double jibMax) {
        this.jibMax = jibMax;
    }
    public void setAlturaCapacMax(Double alturaCapacMax) {
        this.alturaCapacMax = alturaCapacMax;
    }
    public void setRaioMin(Double raioMin) {
        this.raioMin = raioMin;
    }
    public void setRaioMax(Double raioMax) {
        this.raioMax = raioMax;
    }
    public void setSapataLong(Double sapataLong) {
        this.sapataLong = sapataLong;
    }
    public void setSapataLater(Double sapataLater) {
        this.sapataLater = sapataLater;
    }
    public void setCodFabric(Integer codFabric) {
        this.codFabric = codFabric;
    }
    public void setEquipamentos(List<EquipamentoEntity> equipamentos){
        this.equipamentos = equipamentos;
    }

    public Integer getCodGuind() {
        return this.codGuind;
    }
    public String getModelo() {
        return this.modelo;
    }
    public String getDescricao(){
        return this.descricao;
    }
    public String getDescAdic() {
        return this.descAdic;
    }
    public String getNomeImag() {
        return this.nomeImag;
    }
    public Double getPeso() {
        return this.peso;
    }
    public Double getCapacMax() {
        return this.capacMax;
    }
    public Double getCpTotal() {
        return this.cpTotal;
    }
    public Double getLancaMax() {
        return this.lancaMax;
    }
    public Double getJibMax() {
        return this.jibMax;
    }
    public Double getAlturaCapacMax() {
        return this.alturaCapacMax;
    }
    public Double getRaioMin() {
        return this.raioMin;
    }
    public Double getRaioMax() {
        return this.raioMax;
    }
    public Double getSapataLong() {
        return this.sapataLong;
    }
    public Double getSapataLater() {
        return this.sapataLater;
    }
    public Integer getCodFabric() {
        return this.codFabric;
    }
    public List<EquipamentoEntity> getEquipamentos(){
        return this.equipamentos;
    };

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