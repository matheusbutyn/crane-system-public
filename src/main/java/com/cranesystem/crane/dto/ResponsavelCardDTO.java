package com.cranesystem.crane.dto;

import com.cranesystem.crane.state.ContextoApp;

public class ResponsavelCardDTO {
    private Integer codResp;
    private String nome;
    private String registro;
    private ContextoApp.TipoDoResponsavel tipo;

    public ResponsavelCardDTO(){};

    public ResponsavelCardDTO(Integer codResp, String nome, String registro, ContextoApp.TipoDoResponsavel tipo){
        this.codResp = codResp;
        this.nome = nome;
        this.registro = registro;
        this.tipo = tipo;
    }

    public Integer getCodResp(){
        return this.codResp;
    }
    public String getNome(){
        return this.nome;
    }
    public String getRegistro(){
        return this.registro;
    }
    public ContextoApp.TipoDoResponsavel getTipo(){
        return this.tipo;
    }

    public void setCodResp(Integer codResp){
        this.codResp = codResp;
    }
    public void setNome(String nome){
        this.nome = nome;
    }
    public void setRegistro(String registro){
        this.registro = registro;
    }
    public void setTipo(ContextoApp.TipoDoResponsavel tipo){
        this.tipo = tipo;
    }
}
