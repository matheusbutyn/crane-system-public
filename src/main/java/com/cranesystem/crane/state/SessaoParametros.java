package com.cranesystem.crane.state;

public class SessaoParametros {

    public enum TipoTexto {
        CONSIDERACOES,
        DIREITOS_AUTORAIS
    }

    public static TipoTexto tipoAtual = TipoTexto.CONSIDERACOES;
}
