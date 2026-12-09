package com.cranesystem.crane.entity;

public class EngenheiroEntity {
    private boolean ativo = true;
    private Integer codEng;
    private String nome;
    private String registro;
    private String nomeImag;

    public EngenheiroEntity(){};

    public EngenheiroEntity(Integer codEng, String nome, String registro){
        this.codEng = codEng;
        this.nome = nome;
        this.registro = registro;
    }

    public EngenheiroEntity(Integer codEng, String nome, String registro, String nomeImag){
        this.codEng = codEng;
        this.nome = nome;
        this.registro = registro;
        this.nomeImag = nomeImag;
    }

    public Integer getCodEng(){
        return this.codEng;
    }
    public String getNome(){
        return this.nome;
    }
    public String getRegistro(){
        return this.registro;
    }
    public String getNomeImag(){
        return this.nomeImag;
    }

    public void setCodEng(Integer codEng){
        this.codEng = codEng;
    }
    public void setNome(String nome){
        this.nome = nome;
    }
    public void setRegistro(String registro){
        this.registro = registro;
    }
    public void setNomeImag(String nomeImag){
        this.nomeImag = nomeImag;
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

    @Override
    public String toString() {
        if (registro != null && !registro.isBlank()) {
            return (nome != null ? nome : "") + "  |  REG: " + registro;
        }
        return nome != null ? nome : "";
    }
}
