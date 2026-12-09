package com.cranesystem.crane.model;

import java.util.ArrayList;
import java.util.List;

public class TextosPadrao {
    private List<String> consideracoesSeguranca = new ArrayList<>();
    private List<String> legendaVariaveis = new ArrayList<>();
    private List<String> legendaObservacoes = new ArrayList<>();
    private List<String> direitosAutorais = new ArrayList<>();

    public TextosPadrao() {
        
    }

    public TextosPadrao(List<String> consideracoesSeguranca, List<String> legendaVariaveis, List<String> legendaObservacoes, List<String> direitosAutorais){
        this.consideracoesSeguranca = consideracoesSeguranca;
        this.legendaVariaveis = legendaVariaveis;
        this.legendaObservacoes = legendaObservacoes;
        this.direitosAutorais = direitosAutorais;
    }

    public void setConsideracoes(List<String> consideracoesSeguranca){
        this.consideracoesSeguranca = consideracoesSeguranca;
    }

    public void setLegVariaveis(List<String> legendaVariaveis){
        this.legendaVariaveis = legendaVariaveis;
    }

    public void setLegObservacoes(List<String> legendaObservacoes){
        this.legendaObservacoes = legendaObservacoes;
    }

    public void setDirAutorais(List<String> direitosAutorais){
        this.direitosAutorais = direitosAutorais;
    }

    public List<String> getConsideracoes(){
        return this.consideracoesSeguranca;
    }

    public List<String> getLegVariaveis(){
        return this.legendaVariaveis;
    }

    public List<String> getLegObservacoes(){
        return this.legendaObservacoes;
    }

    public List<String> getDirAutorais(){
        return this.direitosAutorais;
    }
}
