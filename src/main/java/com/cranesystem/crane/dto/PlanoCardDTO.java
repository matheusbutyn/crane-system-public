package com.cranesystem.crane.dto;

import java.time.LocalDateTime;

public class PlanoCardDTO {
    private Integer codPlano;
    private Integer codConfig;
    private String descricaoPlano;
    private String nomeEmpresaExec;
    private String nomeGuindaste;
    private Double limiarSeguranca;
    private String statusPlano;
    private String siglaPlano;
    private LocalDateTime dataAbertura;
    private Integer revisaoInt = 0;
    private Integer revisaoExt = 0;
    private Integer codPlanoOrigem;
    private String motivoRevisao;
    private Integer totalRevisoes = 1;

    public PlanoCardDTO(Integer codPlano, Integer codConfig, String descricaoPlano, LocalDateTime dataAbertura){
        this.codPlano = codPlano;
        this.codConfig = codConfig;
        this.descricaoPlano = descricaoPlano;
        this.dataAbertura = dataAbertura;
    };

    public PlanoCardDTO(Integer codPlano, Integer codConfig, String descricaoPlano, String nomeEmpresaExec, String nomeGuindaste, Double limiarSeguranca,
        String statusPlano, String siglaPlano, LocalDateTime dataAbertura){
            this.codPlano = codPlano;
            this.codConfig = codConfig;
            this.descricaoPlano = descricaoPlano;
            this.nomeEmpresaExec = nomeEmpresaExec;
            this.nomeGuindaste = nomeGuindaste;
            this.limiarSeguranca = limiarSeguranca;
            this.statusPlano = statusPlano;
            this.siglaPlano = siglaPlano;
            this.dataAbertura = dataAbertura;
    }

    public void setCodPlano(Integer codPlano){
        this.codPlano = codPlano;
    }
    public void setCodConfig(Integer codConfig){
        this.codConfig = codConfig;
    }
    public void setDescricaoPlano(String descricaoPlano){
        this.descricaoPlano = descricaoPlano;
    }
    public void setNomeEmpresaExec(String nomeEmpresaExec){
        this.nomeEmpresaExec = nomeEmpresaExec;
    }
    public void setNomeGuindaste(String nomeGuindaste){
        this.nomeGuindaste = nomeGuindaste;
    }
    public void setLimiarSeguranca(Double limiarSeguranca){
        this.limiarSeguranca = limiarSeguranca;
    }
    public void setStatusPlano(String statusPlano){
        this.statusPlano = statusPlano;
    }
    public void setSiglaPlano(String siglaPlano){
        this.siglaPlano = siglaPlano;
    }
    public void setDataAbertura(LocalDateTime dataAbertura){
        this.dataAbertura = dataAbertura;
    }

    public Integer getCodPlano(){
        return this.codPlano;
    }
    public Integer getCodConfig(){
        return this.codConfig;
    }
    public String getDescricaoPlano(){
        return this.descricaoPlano;
    }
    public String getNomeEmpresaExec(){
        return this.nomeEmpresaExec;
    }
    public String getNomeGuindaste(){
        return this.nomeGuindaste;
    }
    public Double getLimiarSeguranca(){
        return this.limiarSeguranca;
    }
    public String getStatusPlano(){
        return this.statusPlano;
    }
    public String getSiglaPlano(){
        return this.siglaPlano;
    }
    public LocalDateTime getDataAbertura(){
        return this.dataAbertura;
    }

    public Integer getRevisaoInt() {
        return revisaoInt;
    }

    public void setRevisaoInt(Integer revisaoInt) {
        this.revisaoInt = revisaoInt;
    }

    public Integer getRevisaoExt() {
        return revisaoExt;
    }

    public void setRevisaoExt(Integer revisaoExt) {
        this.revisaoExt = revisaoExt;
    }

    public Integer getCodPlanoOrigem() {
        return codPlanoOrigem;
    }

    public void setCodPlanoOrigem(Integer codPlanoOrigem) {
        this.codPlanoOrigem = codPlanoOrigem;
    }

    public String getMotivoRevisao() {
        return motivoRevisao;
    }

    public void setMotivoRevisao(String motivoRevisao) {
        this.motivoRevisao = motivoRevisao;
    }

    public Integer getTotalRevisoes() {
        return totalRevisoes;
    }

    public void setTotalRevisoes(Integer totalRevisoes) {
        this.totalRevisoes = totalRevisoes;
    }
}
