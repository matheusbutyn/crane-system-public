package com.cranesystem.crane.entity;

public class RiggerEntity {
    private boolean ativo = true;
    private Integer codRigger;
    private String nome;
    private String registro;
    private String fone;
    private String email;
    private boolean ehTerceiro;
    private String nomeImag;

    public RiggerEntity(){};

    public RiggerEntity(Integer codRigger, String nome, String registro, String fone, String email, boolean ehTerceiro){
        this.codRigger = codRigger;
        this.nome = nome;
        this.registro = registro;
        this.fone = fone;
        this.email = email;
        this.ehTerceiro = ehTerceiro;
    }

    public RiggerEntity(Integer codRigger, String nome, String registro, String fone, String email, boolean ehTerceiro, String nomeImag){
        this.codRigger = codRigger;
        this.nome = nome;
        this.registro = registro;
        this.fone = fone;
        this.email = email;
        this.ehTerceiro = ehTerceiro;
        this.nomeImag = nomeImag;
    }

    public Integer getCodRigger(){
        return this.codRigger;
    }
    public String getNome(){
        return this.nome;
    }
    public String getRegistro(){
        return this.registro;
    }
    public String getFone(){
        return this.fone;
    }
    public String getEmail(){
        return this.email;
    }
    public boolean getEhTerceiro(){
        return this.ehTerceiro;
    }
    public String getNomeImag(){
        return this.nomeImag;
    }

    public void setCodRigger(Integer codRigger){
        this.codRigger = codRigger;
    }
    public void setNome(String nome){
        this.nome = nome;
    }
    public void setRegistro(String registro){
        this.registro = registro;
    }
    public void setFone(String fone){
        this.fone = fone;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public void setEhTerceiro(boolean ehTerceiro){
        this.ehTerceiro = ehTerceiro;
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
