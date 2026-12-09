package com.cranesystem.crane.entity;

public class EstadoEntity {
    private String sigla;
    private String nome;

    public EstadoEntity(){};

    public EstadoEntity(String sigla, String nome){
        this.sigla = sigla;
        this.nome = nome;
    }

    public String getSigla(){
        return this.sigla;
    }
    public String getNome(){
        return this.nome;
    }

    public void setSigla(String sigla){
        this.sigla = sigla;
    }
    public void setNome(String nome){
        this.nome = nome;
    }
}
