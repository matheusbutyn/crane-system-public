package com.cranesystem.crane.entity;

public class TipoEquipamentoEntity {
    private Integer codTipoEq;
    private String descricao;

    public TipoEquipamentoEntity(){};

    public TipoEquipamentoEntity(Integer codTipoEq, String descricao){
        this.codTipoEq = codTipoEq;
        this.descricao = descricao;
    }

    public Integer getCodTipoEq(){
        return this.codTipoEq;
    }
    public String getDescricao(){
        return this.descricao;
    }

    public void setCodTipoEq(Integer codTipoEq){
        this.codTipoEq = codTipoEq;
    }
    public void setDescricao(String descricao){
        this.descricao = descricao;
    }
}
