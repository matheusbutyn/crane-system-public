package com.cranesystem.crane.dto;

public class EmpresaCardDTO {
    private boolean ativo = true;
    private Integer cod;
    private String razaoSocial;
    private String endereco;
    private String cnpj;
    private String fone;
    private String nomeImag;
	private String cidade;
    private String siglaEstado;
    private String tipoEmpresa;

    // construtor se for empresa executora
    public EmpresaCardDTO(Integer cod, String razaoSocial, String endereco, String cnpj, String fone, String nomeImag, String cidade, String siglaEstado){
        this.cod = cod;
        this.razaoSocial = razaoSocial;
        this.endereco = endereco;
        this.cnpj = cnpj;
        this.fone = fone;
        this.nomeImag = nomeImag;
        this.cidade = cidade;
        this.siglaEstado = siglaEstado;
        this.tipoEmpresa = "EXECUTORA";
    }

    // construtor se for empresa solicitante
    public EmpresaCardDTO(Integer cod, String razaoSocial){
        this.cod = cod;
        this.razaoSocial = razaoSocial;
        this.tipoEmpresa = "SOLICITANTE";
    }

    public Integer getCod(){
        return this.cod;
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
    public String getNomeImag(){
        return this.nomeImag;
    }
    public String getCidade(){
        return this.cidade;
    }
    public String getSiglaEstado(){
        return this.siglaEstado;
    }
    public String getTipoEmpresa(){
        return this.tipoEmpresa;
    }

    public void setCod(Integer cod){
        this.cod = cod;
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
    public void setNomeImag(String nomeImag){
        this.nomeImag = nomeImag;
    }
    public void setCidade(String cidade){
        this.cidade = cidade;
    }
    public void setSiglaEstado(String siglaEstado){
        this.siglaEstado = siglaEstado;
    }
    public void setTipoEmpresa(String tipoEmpresa){
        this.tipoEmpresa = tipoEmpresa;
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