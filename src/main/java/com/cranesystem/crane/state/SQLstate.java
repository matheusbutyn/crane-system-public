package com.cranesystem.crane.state;

import java.sql.SQLException;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;
import com.cranesystem.crane.utils.AlertaUtils;
import com.cranesystem.crane.utils.TradutorErrosBD;

import javafx.application.Platform;
import javafx.fxml.FXML;

public class SQLstate {
    private static boolean overrideSQLerrorMessage = false;
    private static String operationCodeSQL = "";
    private static SQLException exception;
    // evita empilhar vários alertas de conexão quando diversas consultas falham ao mesmo tempo
    private static volatile boolean alertaConexaoAberto = false;

    @FXML private static void mensagemDeErro(){
        // captura os valores agora: o runLater executa depois e o estado estático pode ter mudado
        final String codigo = operationCodeSQL;
        final SQLException erro = exception;
        final boolean ehErroConexao = codigo != null && codigo.startsWith("08"); // classe 08 = connection exception

        if (ehErroConexao) {
            if (alertaConexaoAberto) {
                return; // já existe um alerta de conexão na tela
            }
            alertaConexaoAberto = true;
        }

        Platform.runLater(()->{
            System.out.printf("SQL ERRO: "+codigo+"\n");
            AlertaGenericoDados alertaGenericoDados;
            if (ehErroConexao) {
                // mesma mensagem que antes era exibida pelo CriacaoDeConexoes
                alertaGenericoDados = new AlertaGenericoDados(
                    "Erro",
                    "Falha ao conectar com o Banco de Dados!",
                    "Houve falha no banco ou em permissões de firewall.\nO aplicativo será encerrado."
                );
            } else if (TradutorErrosBD.ehErroTratavel(codigo)) {
                // restrições de integridade (classe 23) e RAISE EXCEPTION de triggers (P0001)
                alertaGenericoDados = TradutorErrosBD.traduzir(erro);
                if (erro != null) {
                    System.err.println("Detalhe técnico: " + erro.getMessage());
                }
            } else {
                alertaGenericoDados = null;
            }
            if (alertaGenericoDados == null) {
                alertaGenericoDados = new AlertaGenericoDados(
                    "ERRO",
                    "Ocorreu um erro durante esta operação!",
                    "Código: " + codigo + "\n" + (erro != null ? erro.getLocalizedMessage() : "")
                );
            }
            try {
                AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
            } finally {
                clearException();
            }
            if (ehErroConexao) {
                // sem banco o sistema não tem utilidade: encerra após o usuário confirmar o alerta.
                // alertaConexaoAberto continua true para bloquear novos alertas durante o encerramento
                encerrarAplicacao();
            }
        });
    }

    private static void encerrarAplicacao() {
        System.err.println("Encerrando aplicação: banco de dados indisponível.");
        Platform.exit();   // finaliza o JavaFX (chama Application.stop())
        System.exit(1);    // garante que threads de Tasks em andamento não mantenham a JVM viva
    }

    public static void setException(SQLException currentExeption){
        exception = currentExeption;
        operationCodeSQL = currentExeption.getSQLState() != null ? currentExeption.getSQLState() : "";
        if(!operationCodeSQL.equals("") && !overrideSQLerrorMessage){
            mensagemDeErro();
        }
    }
    public static SQLException getSQLexception(){
        return exception;
    }

    public static void clearException(){
        overrideSQLerrorMessage = false;
        operationCodeSQL = "";
        exception = null;
    }

    public static final void setOverrideErrorMessage(Boolean valor){
        overrideSQLerrorMessage = valor;
    }

    public static final Boolean compareCodigoErroSQL(String codigoTratado){
        overrideSQLerrorMessage = false;
        String code = operationCodeSQL;
        if(code.equals(codigoTratado)){
            clearException();
            return true;
        }
        return false;
    }

    public static final String getCodigoErroSQL(){
        overrideSQLerrorMessage = false;
        if(operationCodeSQL.equals("")){
            return null;
        }
        return operationCodeSQL;
    }

    public static final boolean mostrarErroCasoExista(){
        if(!operationCodeSQL.equals("")){
            mensagemDeErro();
            return true;
        }
        return false;
    }
}
