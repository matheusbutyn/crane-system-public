package com.cranesystem.crane.entity;

public class CidadeEntity {
    private Integer codCidade;
    private String nome;
    private String sigla;

    public CidadeEntity(){};

    public CidadeEntity(Integer codCidade, String nome, String sigla){
        this.nome = nome;
        this.codCidade = codCidade;
        this.sigla = sigla;
    }

    public String getNome(){
        return this.nome;
    }
    public Integer getCodCidade(){
        return this.codCidade;
    }
    public String getSigla(){
        return this.sigla;
    }

    public void setNome(String nome){
        this.nome = nome;
    }
    public void setCodCidade(Integer codCidade){
        this.codCidade = codCidade;
    }
    public void setSigla(String sigla){
        this.sigla = sigla;
    }
}
