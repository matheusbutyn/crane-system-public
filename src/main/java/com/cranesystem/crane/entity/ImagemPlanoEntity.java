package com.cranesystem.crane.entity;

public class ImagemPlanoEntity {
    private Integer codImagPl;
    private String descAdic;
    private String categoria;
    private String nomeImag;
    private Integer codPlano;

    public ImagemPlanoEntity(){};

    public ImagemPlanoEntity(Integer codImagPl, String descAdic, String categoria, String nomeImag, Integer codPlano){
        this.codImagPl = codImagPl;
        this.descAdic = descAdic;
        this.categoria = categoria;
        this.nomeImag = nomeImag;
        this.codPlano = codPlano;
    }

    public Integer getCodImagPl(){
        return this.codImagPl;
    }
    public String getDescAdic(){
        return this.descAdic;
    }
    public String getCategoria(){
        return this.categoria;
    }
    public String getNomeImag(){
        return this.nomeImag;
    }
    public Integer getCodPlano(){
        return this.codPlano;
    }

    public void setCodImagPl(Integer codImagPl){
        this.codImagPl = codImagPl;
    }
    public void setDescAdic(String descAdic){
        this.descAdic = descAdic;
    }
    public void setCategoria(String categoria){
        this.categoria = categoria;
    }
    public void setNomeImag(String nomeImag){
        this.nomeImag = nomeImag;
    }
    public void setCodPlano(Integer codPlano){
        this.codPlano = codPlano;
    }
}
