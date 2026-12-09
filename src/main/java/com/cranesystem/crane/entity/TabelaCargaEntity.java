package com.cranesystem.crane.entity;

public class TabelaCargaEntity {
    private Integer codTabCar;
    private String descricao;
    private String nomeImag;
    private Integer codGuind;
    private String dadosParametrizados;

    public TabelaCargaEntity(){};

    public TabelaCargaEntity(Integer codTabCar, String descricao, String nomeImag, Integer codGuind){
        this.codTabCar = codTabCar;
        this.descricao = descricao;
        this.nomeImag = nomeImag;
        this.codGuind = codGuind;
    }

    public Integer getCodTabCar(){
        return this.codTabCar;
    }
    public String getDescricao(){
        return this.descricao;
    }
    public String getNomeImag(){
        return this.nomeImag;
    }
    public Integer getCodGuind(){
        return this.codGuind;
    }

    public void setCodTabCar(Integer codTabCar){
        this.codTabCar = codTabCar;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
    public void setNomeImag(String nomeImag){
        this.nomeImag = nomeImag;
    }
    public void setCodGuind(Integer codGuind){
        this.codGuind = codGuind;
    }
    public String getDadosParametrizados() {
        return this.dadosParametrizados;
    }
    public void setDadosParametrizados(String dadosParametrizados) {
        this.dadosParametrizados = dadosParametrizados;
    }
}
