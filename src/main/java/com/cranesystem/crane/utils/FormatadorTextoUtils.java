package com.cranesystem.crane.utils;

import javafx.scene.control.TextFormatter;

public class FormatadorTextoUtils {
    public static TextFormatter<String> criarFormatador(String regex){
        return new TextFormatter<>(change -> {
            if (change.isDeleted()){
                return change;
            }
            if (change.getControlNewText().matches(regex)){
                return change; // Permite a digitação
            }
            return null; // Impede a digitação
        });
    }

    public static TextFormatter<String> criarFormatadorNumeros(int antesDaVirgula, int depoisDaVirgula) {
        return new TextFormatter<>(change -> {
            if (!change.isContentChange()) {
                return change;
            }
            String textoAntigo = change.getControlText();
            String novoTexto = change.getControlNewText();
            if (novoTexto.isEmpty()) {
                return change;
            }
            if (!novoTexto.matches("[\\d.,]*")) {
                return null;
            }
            int caret = Math.max(0, Math.min(change.getCaretPosition(), novoTexto.length()));
            boolean digitacaoNumero =! change.getText().isEmpty() && change.getText().matches("\\d+");
            boolean exclusao = change.getText().isEmpty() && change.getRangeStart() != change.getRangeEnd();
            boolean insercaoVirgula = change.getText().equals(",") && change.getRangeStart() == change.getRangeEnd();
            if (insercaoVirgula) {
                String textoNormalizado = novoTexto.replace(".", "");
                if (!validarTextoNormalizado(textoNormalizado, antesDaVirgula, depoisDaVirgula)) {
                    return null;
                }
                String textoFormatado = formatarTextoNormalizado(textoNormalizado);
                int novoCaret = calcularCaret(novoTexto, textoFormatado, caret);
                return substituirTexto(change,textoAntigo, textoFormatado, novoCaret);
            }
            if (digitacaoNumero || exclusao) {
                String textoNormalizado = novoTexto.replace(".", "");
                if (!validarTextoNormalizado(textoNormalizado, antesDaVirgula, depoisDaVirgula)) {
                    return null;
                }
                String textoFormatado = formatarTextoNormalizado(textoNormalizado);
                int novoCaret = calcularCaret(novoTexto, textoFormatado, caret);
                return substituirTexto(change, textoAntigo, textoFormatado, novoCaret);
            }
            if (!validarEntradaManual(novoTexto, antesDaVirgula, depoisDaVirgula)) {
                return null;
            }
            String textoFormatado = formatarEntradaManual(novoTexto);
            int novoCaret = calcularCaret(novoTexto, textoFormatado, caret);
            return substituirTexto(change, textoAntigo, textoFormatado, novoCaret);
        });
    }

    private static boolean validarTextoNormalizado(String texto, int antesDaVirgula, int depoisDaVirgula){
        int posicaoVirgula = texto.indexOf(',');
        if (posicaoVirgula != texto.lastIndexOf(',')){
            return false;
        }
        String parteInteira;
        String parteDecimal;
        if (posicaoVirgula >= 0){
            parteInteira = texto.substring(0, posicaoVirgula);
            parteDecimal = texto.substring(posicaoVirgula + 1);
        } else {
            parteInteira = texto;
            parteDecimal = "";
        }
        if (!parteInteira.matches("\\d*") || !parteDecimal.matches("\\d*") || parteInteira.length() > antesDaVirgula || parteDecimal.length() > depoisDaVirgula){
            return false;
        }
        return true;
    }

    private static String formatarTextoNormalizado(String texto){
        int posicaoVirgula = texto.indexOf(',');
        String parteInteira;
        String parteDecimal;
        boolean possuiVirgula = posicaoVirgula >= 0;
        if (possuiVirgula){
            parteInteira = texto.substring(0, posicaoVirgula);
            parteDecimal = texto.substring(posicaoVirgula + 1);
        } else {
            parteInteira = texto;
            parteDecimal = "";
        }
        return formatarNumero(parteInteira, parteDecimal, possuiVirgula);
    }

    private static boolean validarEntradaManual(String texto, int antesDaVirgula, int depoisDaVirgula){
        if (texto.isEmpty()){
            return true;
        }
        int posicaoVirgula = texto.indexOf(',');
        if (posicaoVirgula != texto.lastIndexOf(',')){
            return false;
        }
        String parteInteira = posicaoVirgula >= 0 ? texto.substring(0, posicaoVirgula) : texto;
        String parteDecimal = posicaoVirgula >= 0 ? texto.substring(posicaoVirgula + 1) : "";
        if (parteDecimal.contains(".")){
            return false;
        }
        if (posicaoVirgula > 0 && texto.charAt(posicaoVirgula - 1) == '.'){
            return false;
        }
        if (posicaoVirgula == 0){
            return false;
        }
        if (!parteDecimal.matches("\\d*")){
            return false;
        }
        if (parteDecimal.length() > depoisDaVirgula){
            return false;
        }
        if (!parteInteira.contains(".")){
            if (!parteInteira.matches("\\d*")){
                return false;
            }
            return parteInteira.length() <= antesDaVirgula;
        }
        if (!validarParteInteiraComPontos(parteInteira)){
            return false;
        }
        String digitos = parteInteira.replace(".", "");
        return digitos.length() <= antesDaVirgula;
    }

    private static boolean validarParteInteiraComPontos(String parteInteira){
        if (parteInteira.isEmpty()){
            return false;
        }
        if (parteInteira.startsWith(".") || parteInteira.endsWith(".") || parteInteira.contains("..")){
            return false;
        }
        String[] grupos = parteInteira.split("\\.", -1);
        if (!grupos[0].matches("\\d{1,3}")){
            return false;
        }
        for (int i = 1; i < grupos.length; i++){
            if (!grupos[i].matches("\\d{3}")){
                return false;
            }
        }
        return true;
    }

    private static String formatarEntradaManual(String texto){
        int posicaoVirgula = texto.indexOf(',');
        if (posicaoVirgula >= 0){
            String parteInteira = texto.substring(0, posicaoVirgula);
            String parteDecimal = texto.substring(posicaoVirgula + 1);
            String digitos = parteInteira.replace(".", "");
            return formatarNumero(digitos, parteDecimal, true);
        }
        String digitos = texto.replace(".", "");
        return formatarNumero( digitos, "", false);
    }

    private static String formatarNumero(String parteInteira, String parteDecimal, boolean possuiVirgula){
        if (parteInteira.isEmpty()){
            return possuiVirgula ? "0," + parteDecimal : "";
        }
        StringBuilder resultado = new StringBuilder();
        int inicio = parteInteira.length() % 3;
        if (inicio == 0){
            inicio = 3;
        }
        resultado.append(parteInteira, 0, inicio);
        for (int i = inicio; i < parteInteira.length(); i += 3){
            resultado.append('.');
            resultado.append(parteInteira, i, i + 3);
        }
        if (possuiVirgula){
            resultado.append(',');
            resultado.append(parteDecimal);
        }
        return resultado.toString();
    }

    private static int calcularCaret(String textoAntigo, String textoNovo, int caret){
        caret = Math.max( 0, Math.min(caret, textoAntigo.length()));
        String textoAntesDoCaret = textoAntigo.substring(0, caret);
        int posicaoVirgulaAntiga = textoAntigo.indexOf(',');
        if (posicaoVirgulaAntiga >= 0 && caret > posicaoVirgulaAntiga){
            int posicaoVirgulaNova = textoNovo.indexOf(',');
            if (posicaoVirgulaNova < 0){
                return textoNovo.length();
            }
            int digitosDecimaisAntes = contarDigitos(textoAntigo.substring(posicaoVirgulaAntiga + 1, caret));
            if (digitosDecimaisAntes == 0){
                return posicaoVirgulaNova + 1;
            }
            int encontrados = 0;
            for (int i = posicaoVirgulaNova + 1; i < textoNovo.length(); i++){
                if (Character.isDigit( textoNovo.charAt(i))){
                    encontrados++;
                    if (encontrados == digitosDecimaisAntes){
                        return i + 1;
                    }
                }
            }
            return textoNovo.length();
        }
        int digitosAntes = contarDigitos(textoAntesDoCaret);
        if (digitosAntes == 0){
            return 0;
        }
        boolean estavaDepoisDePonto = caret > 0 && caret <= textoAntigo.length() && textoAntigo.charAt(caret - 1) == '.';
        if (estavaDepoisDePonto){
            int digitosAntesDoPonto = contarDigitos(textoAntigo.substring(0, caret - 1));
            int digitosEncontrados = 0;
            for (int i = 0; i < textoNovo.length(); i++){
                char c = textoNovo.charAt(i);
                if (Character.isDigit(c)){
                    digitosEncontrados++;
                }
                if (digitosEncontrados == digitosAntesDoPonto && i + 1 < textoNovo.length() && textoNovo.charAt(i + 1) == '.'){
                    return i + 2;
                }
            }
        }
        int encontrados = 0;
        for (int i = 0; i < textoNovo.length(); i++){
            if (Character.isDigit(textoNovo.charAt(i))){
                encontrados++;
                if (encontrados == digitosAntes){
                    return i + 1;
                }
            }
        }
        return textoNovo.length();
    }

    private static int contarDigitos(String texto){
        return (int) texto.chars().filter(Character::isDigit).count();
    }

    private static TextFormatter.Change substituirTexto(TextFormatter.Change change, String textoAntigo, String textoNovo, int caret){
        change.setRange(0, textoAntigo.length());
        change.setText(textoNovo);
        caret = Math.max( 0, Math.min( caret, textoNovo.length()));
        change.setCaretPosition(caret);
        change.setAnchor(caret);
        return change;
    }
       

    public static TextFormatter<String> criarFormatador(String regex, int maxCaracteres){
        return new TextFormatter<>(change -> {
            String novoTexto = change.getControlNewText();
            if (change.isDeleted()){
                return change;
            }
            if (novoTexto.length() <= maxCaracteres && novoTexto.matches(regex)){
                return change;
            }
            return null;
        });
    }

    public static TextFormatter<String> criarFormatador(String regex, int maxCaracteres, boolean forceUpperCase){
        return new TextFormatter<>(change -> {
            if (change.isDeleted()){
                return change;
            }
            if (forceUpperCase && change.isAdded()){
                change.setText(change.getText().toUpperCase());
            }         
            String novoTexto = change.getControlNewText();
            String regexFinal = forceUpperCase ? "(?i)" + regex : regex;
            if (novoTexto.length() <= maxCaracteres && novoTexto.matches(regexFinal)){
                return change;
            }
            return null;
        });
    }

    public static String formatarParaCNPJ(String cnpj){
        if (cnpj == null || cnpj.isBlank()) {
            return "";
        }
        String apenasDigitos = cnpj.replaceAll("\\D", "");
        if (apenasDigitos.length() == 14) {
            StringBuilder sb = new StringBuilder(apenasDigitos);
            sb.insert(12, "-");
            sb.insert(8, "/");
            sb.insert(5, ".");
            sb.insert(2, ".");
            return sb.toString();
        }
        return cnpj;
    }

    public static String formatarParaCNPJSimplificado(String cnpj){
        String numeroFormatado = cnpj.replace("-", ""); 
        numeroFormatado = numeroFormatado.replace("/", ""); 
        numeroFormatado = numeroFormatado.replace(".", ""); 
        return numeroFormatado;
    }

    public static String formatarParaNumeroTelefone(String numero){
        if (numero == null || numero.isBlank()) {
            return "";
        }
        String apenasDigitos = numero.replaceAll("\\D", "");
        if (apenasDigitos.startsWith("55") && (apenasDigitos.length() == 12 || apenasDigitos.length() == 13)) {
            apenasDigitos = apenasDigitos.substring(2);
        }
        int tamanhoNumero = apenasDigitos.length();
        if(tamanhoNumero == 11 || tamanhoNumero == 10){
            int offset = 0;
            if(tamanhoNumero == 10)offset = 1;
            StringBuilder sb = new StringBuilder(apenasDigitos);
            sb.insert(7-offset, "-");
            sb.insert(2, ") ");
            sb.insert(0, "+55 (");
            return sb.toString();
        }
        return numero;
    }

    public static String formatarParaNumeroTelefoneSimplificado(String numero){
        String numeroFormatado = numero.replace(" ", ""); 
        numeroFormatado = numeroFormatado.replace("+55(", ""); 
        numeroFormatado = numeroFormatado.replace(")", ""); 
        numeroFormatado = numeroFormatado.replace("-", ""); 
        return numeroFormatado;
    }

    public static String formatarParaTitleCase(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        String[] palavras = texto.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        java.util.Set<String> minusculas = java.util.Set.of("de", "da", "do", "das", "dos", "e");

        for (int i = 0; i < palavras.length; i++) {
            String p = palavras[i];
            if (p.isEmpty()) continue;
            if (i > 0) sb.append(" ");

            String lower = p.toLowerCase();
            if (i > 0 && minusculas.contains(lower)) {
                sb.append(lower);
            } else {
                sb.append(Character.toUpperCase(p.charAt(0)));
                if (p.length() > 1) {
                    sb.append(p.substring(1).toLowerCase());
                }
            }
        }
        return sb.toString();
    }


    public static TextFormatter<String> criarFormatadorRegistro(Boolean isFormulario) {
        return new TextFormatter<>(change -> {
            String regex = "[A-Za-z0-9.]*";
            String separator = ".";
            if(isFormulario){
                regex = "[A-Za-z0-9-]*";
                separator = "-";
            }
            if (!change.isContentChange()) {
                return change;
            }
            String textoAntigo = change.getControlText();
            String novoTexto = change.getControlNewText();
            if (novoTexto.isEmpty()) {
                return change;
            }
            if (!novoTexto.matches(regex)) {
                return null;
            }
            boolean excluindoSeparador = change.isDeleted() && change.getRangeStart() != change.getRangeEnd() && textoAntigo.substring(change.getRangeStart(), change.getRangeEnd()).equals(separator);
            String textoNormalizado =novoTexto.replace(separator, "").toUpperCase();
            if (excluindoSeparador && !textoNormalizado.isEmpty()) {
                textoNormalizado = textoNormalizado.substring(0, textoNormalizado.length() - 1);
            }
            if (!validarRegistro(textoNormalizado,isFormulario)) {
                return null;
            }
            if (!validarPontosRegistro(novoTexto,isFormulario)) {
                return null;
            }
            String textoFormatado = formatarRegistro(textoNormalizado, isFormulario);
            int caret = Math.max(0, Math.min(change.getCaretPosition(), novoTexto.length()));
            int caretReal = contarCaracteresReaisRegistro(novoTexto.substring(0, caret), isFormulario);
            if (excluindoSeparador) {
                caretReal = Math.max(0, caretReal - 1);
            }
            int novoCaret = converterPosicaoRealParaVisualRegistro(textoFormatado, caretReal, isFormulario);
            return substituirTextoRegistro(change, textoAntigo, textoFormatado, novoCaret);
        });
    }

    private static boolean validarRegistro(String texto, Boolean isFormulario) {
        int val = 3;
        int max = 10;
        if(isFormulario){
            val = 6;
            max = 9;
        }
        if (texto.length() > max) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (i < val) {
                if (!Character.isLetter(c)) {
                    return false;
                }
            } else if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private static boolean validarPontosRegistro(String texto, Boolean isFormulario) {
        char separator = '.';
        if(isFormulario){
            separator = '-';
        }
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) != separator) {
                continue;
            }
            if(isFormulario){
                if (i != 3 && i != 7) {
                    return false;
                }
            }
            else{
                if (i != 3 && i != 8) {
                    return false;
                }
            }
        }
        return true;
    }

    private static String formatarRegistro(String texto, Boolean isFormulario) {
        StringBuilder resultado = new StringBuilder();
        int val = 7;
        char separator = '.';
        if(isFormulario){
            val = 6;
            separator = '-';
        }
        for (int i = 0; i < texto.length(); i++) {
            if (i == 3 || i == val) {
                resultado.append(separator);
            }
            resultado.append(texto.charAt(i));
        }
        if (texto.length() == 3 || texto.length() == val) {
            resultado.append(separator);
        }
        return resultado.toString();
    }

    private static int contarCaracteresReaisRegistro(String texto, Boolean isFormulario) {
        int quantidade = 0;
        char separator = '.';
        if(isFormulario){
            separator = '-';
        }
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) != separator) {
                quantidade++;
            }
        }
        return quantidade;
    }

    private static int converterPosicaoRealParaVisualRegistro(String texto, int posicaoReal, Boolean isFormulario) {
        char separator = '.';
        if(isFormulario){
            separator = '-';
        }
        posicaoReal = Math.max(0, Math.min(posicaoReal, contarCaracteresReaisRegistro(texto, isFormulario)));
        int reaisEncontrados = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == separator) {
                if (reaisEncontrados == posicaoReal) {
                    return i + 1;
                }
                continue;
            }
            if (reaisEncontrados == posicaoReal) {
                return i;
            }
            reaisEncontrados++;
        }
        return texto.length();
    }

    private static TextFormatter.Change substituirTextoRegistro(TextFormatter.Change change, String textoAntigo, String textoNovo, int caret) {
        change.setRange(0, textoAntigo.length());
        change.setText(textoNovo);
        caret = Math.max(0, Math.min(caret, textoNovo.length()));
        change.setCaretPosition(caret);
        change.setAnchor(caret);
        return change;
    }

    /** Valida o formato final de um e-mail (ex.: nome@dominio.com.br). */
    public static boolean emailValido(String email) {
        return email != null && email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    }
}
