package com.cranesystem.crane.entity;

public class ExecutorEntity {
    private boolean ativo = true;
    private Integer codExec;
    private String razaoSocial;
    private String endereco;
    private String cnpj;
    private String fone;
    private String email;
    private String site;
    private String nomeImag;
	private Integer codCidade;

    public ExecutorEntity(){};

    public ExecutorEntity(Integer codExec, String razaoSocial, String endereco, String cnpj, String fone, String email, String site, String nomeImag, Integer codCidade){
        this.codExec = codExec;
        this.razaoSocial = razaoSocial;
        this.endereco = endereco;
        this.cnpj = cnpj;
        this.fone = fone;
        this.email = email;
        this.site = site;
        this.nomeImag = nomeImag;
        this.codCidade = codCidade;
    }

    public Integer getCodExec(){
        return this.codExec;
    }
    public String getRazaoSocial(){
        return this.razaoSocial;
    }
    public String getEndereco(){
        return this.endereco;
    }
    public String getCnpj(){
        return this.cnpj;
    }
    public String getFone(){
        return this.fone;
    }
    public String getEmail(){
        return this.email;
    }
    public String getSite(){
        return this.site;
    }
    public String getNomeImag(){
        return this.nomeImag;
    }
    public Integer getCodCidade(){
        return this.codCidade;
    }

    public void setCodExec(Integer codExec){
        this.codExec = codExec;
    }
    public void setRazaoSocial(String razaoSocial){
        this.razaoSocial = razaoSocial;
    }
    public void setEndereco(String endereco){
        this.endereco = endereco;
    }
    public void setCnpj(String cnpj){
        this.cnpj = cnpj;
    }
    public void setFone(String fone){
        this.fone = fone;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public void setSite(String site){
        this.site = site;
    }
    public void setNomeImag(String nomeImag){
        this.nomeImag = nomeImag;
    }
    public void setCodCidade(Integer codCidade){
        this.codCidade = codCidade;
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