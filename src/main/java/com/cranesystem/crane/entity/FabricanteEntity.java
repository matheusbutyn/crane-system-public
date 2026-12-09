package com.cranesystem.crane.entity;

public class FabricanteEntity {
    private Integer codFabricante;
    private String nome;

    public FabricanteEntity(){};

    public FabricanteEntity(Integer codFabricante, String nome){
        this.codFabricante = codFabricante;
        this.nome = nome;
    }

    public Integer getCodFabricante(){
        return this.codFabricante;
    }
    public String getNome(){
        return this.nome;
    }

    public void setCodFabricante(Integer codFabricante){
        this.codFabricante = codFabricante;
    }
    public void setNome(String nome){
        this.nome = nome;
    }
}
