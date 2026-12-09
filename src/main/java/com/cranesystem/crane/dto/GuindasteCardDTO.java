package com.cranesystem.crane.dto;

public class GuindasteCardDTO {
    private boolean ativo = true;
    private Integer codGuind;
    private String modelo;
    private String dirImag;
    private double peso;
    private double capacMax;
    private double alturaCapacMax;
    private double lancaMax;
    private double sapataLong;
    private double sapataLater;
    private String fabricante;

    public GuindasteCardDTO(Integer codGuind, String modelo, String dirImag, double peso, double capacMax, double alturaCapacMax, double lancaMax, double sapataLong,
        double sapataLater, String fabricante){
        this.codGuind = codGuind;
        this.modelo = modelo;
        this.dirImag = dirImag;
        this.peso = peso;
        this.capacMax = capacMax;
        this.alturaCapacMax = alturaCapacMax;
        this.lancaMax = lancaMax;
        this.sapataLong = sapataLong;
        this.sapataLater = sapataLater;
        this.fabricante = fabricante;
    }

    public void setCodGuind(Integer codGuind) {
        this.codGuind = codGuind;
    }
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    public void setDirImag(String dirImag) {
        this.dirImag = dirImag;
    }
    public void setPeso(double peso) {
        this.peso = peso;
    }
    public void setCapacMax(double capacMax) {
        this.capacMax = capacMax;
    }
    public void setLancaMax(double lancaMax) {
        this.lancaMax = lancaMax;
    }
    public void setAlturaCapacMax(double alturaCapacMax) {
        this.alturaCapacMax = alturaCapacMax;
    }
    public void setSapataLong(double sapataLong) {
        this.sapataLong = sapataLong;
    }
    public void setSapataLater(double sapataLater) {
        this.sapataLater = sapataLater;
    }
    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }

    public Integer getCodGuind() {
        return this.codGuind;
    }
    public String getModelo() {
        return this.modelo;
    }
    public String getNomeImag() {
        return this.dirImag;
    }
    public double getPeso() {
        return this.peso;
    }
    public double getCapacMax() {
        return this.capacMax;
    }
    public double getLancaMax() {
        return this.lancaMax;
    }
    public double getAlturaCapacMax() {
        return this.alturaCapacMax;
    }
    public double getSapataLong() {
        return this.sapataLong;
    }
    public double getSapataLater() {
        return this.sapataLater;
    }
    public String getFabricante() {
        return this.fabricante;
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