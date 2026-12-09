package com.cranesystem.crane.entity;

public class SolicitanteEntity {
    private boolean ativo = true;
    private Integer codSolicit;
    private String nome;

    public SolicitanteEntity(){};

    public SolicitanteEntity(int codSolicit, String nome){
        this.codSolicit = codSolicit;
        this.nome = nome;
    }

    public int getCodSolicit(){
        return this.codSolicit;
    }
    public String getNome(){
        return this.nome;
    }

    public void setCodSolicit(int codSolicit){
        this.codSolicit = codSolicit;
    }
    public void setNome(String nome){
        this.nome = nome;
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