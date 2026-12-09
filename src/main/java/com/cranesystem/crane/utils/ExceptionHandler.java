package com.cranesystem.crane.utils;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;

public class ExceptionHandler {
    private static Exception currentException = null;

    public static void setException(Exception exception){
        currentException = exception;
        LogUtils.logger().log(java.util.logging.Level.SEVERE, "Erro exibido ao usuário", exception);
        AlertaGenericoDados alertaGenericoDados = new AlertaGenericoDados(
            ("ERRO CRÍTICO"),
            ("Ocorreu um erro!"),
            (currentException.getClass()+":\n"+currentException.getLocalizedMessage())
        );
        AlertaUtils.getInstancia().alertaGenerico(alertaGenericoDados);
    }

    public static Exception getException(){
        return currentException;
    }    
}
