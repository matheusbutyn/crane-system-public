package com.cranesystem.crane.controller.planos;

public interface ITelaPlano {
    void salvarSecao();
    void executarDepoisDeRenderizar(Runnable acao);
    void desativarParaTransicao();
    void ativarAposTransicao();
}
