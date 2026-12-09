package com.cranesystem.crane.utils;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

import javafx.scene.control.TextField;

public class ConversorNumericoUtils {

    public static String formatarDoubleParaBr(Double numero){
       if(numero == null){
            return "";
       }
       Locale localeBR = Locale.forLanguageTag("pt-BR");
       return String.format(localeBR, "%,.2f", numero);
    }
    
    public static Double formatarParaDouble(String numeroBr){
        if(numeroBr == null || numeroBr.trim().isEmpty()){
            return null;
        }
        Locale localeBR = Locale.forLanguageTag("pt-BR");
        DecimalFormat df = (DecimalFormat) NumberFormat.getInstance(localeBR);
        df.setParseBigDecimal(true);
        df.setRoundingMode(RoundingMode.DOWN);
        df.setMaximumFractionDigits(2);
        try{
            return df.parse(numeroBr.trim()).doubleValue();  
        }
        catch(ParseException e){
            System.out.println("Erro: O formato do texto não é válido.");
            return null;
        }
    }

    public static String formatarIntParaBr(Integer numero) {
        if (numero == null) {
            return "";
        }
        Locale localeBR = Locale.forLanguageTag("pt-BR");
        return String.format(localeBR, "%,d", numero);
    }

    public static Integer formatarParaInt(String numeroTexto) {
        if (numeroTexto == null || numeroTexto.trim().isEmpty()) {
            return null; // protege contra campos vazios
        }
        try {
            // remove pontos que o usuário pode ter digitado para separar milhar
            String textoLimpo = numeroTexto.replace(".", "").trim();
            return Integer.valueOf(textoLimpo);
            
        } catch (NumberFormatException e) {
            System.out.println("Erro: O formato do inteiro não é válido.");
            return null;
        }
    }

    public record BundleSwap(Object valor1, Object valor2){}
    public static BundleSwap swapValor(Object valor1, Object valor2){
        Object valorTemp = valor1;
        valor1 = valor2;
        valor2 = valorTemp;
        return new BundleSwap(valor1,valor2);
    }

    public record BundleFiltroMinMax(double valorMin, double valorMax,String textoMin, String textoMax) {}
    public static BundleFiltroMinMax FormatarMinMaxFiltro(TextField campoMin, TextField campoMax, boolean multiplicarPorMil){
        double valorMin;
        String textoMin;
        double valorMax;
        String textoMax;
        int multiplicador;
        if(multiplicarPorMil){multiplicador=1000;}else{multiplicador=1;}
        final double valorMaximoBD = Double.MAX_VALUE; //Valor maximo que o Banco de dados suporta,   M U D A R   D E P O I S 
        if(campoMin.getText() == null || campoMin.getText().trim().isEmpty()){            
            valorMin = 0.0; textoMin = null;
        }    
        else{
            Double valorParsed = formatarParaDouble(campoMin.getText());
            double valor = valorParsed != null ? valorParsed : 0.0;
            if(valor>999990.0){
                valor = 999990.0;
            }
            String texto = formatarDoubleParaBr(valor);
            valorMin = valor * multiplicador;
            textoMin = texto;
        }
        if(campoMax.getText() == null || campoMax.getText().trim().isEmpty()){            
            valorMax = valorMaximoBD; textoMax = null;
        }    
        else{           
            Double valorParsed = formatarParaDouble(campoMax.getText());
            double valor = valorParsed != null ? valorParsed : valorMaximoBD;
            if(valor>999990.0){
                valor = 999990.0;
            }
            String texto = formatarDoubleParaBr(valor);
            valorMax = valor * multiplicador;
            textoMax = texto;
        }
        if(valorMin>valorMax){
            BundleSwap swap;
            swap = swapValor(valorMin,valorMax);
            valorMin = (double) swap.valor1();
            valorMax = (double) swap.valor2();
            swap = swapValor(textoMin,textoMax);
            textoMin = (String) swap.valor1();
            textoMax = (String) swap.valor2();            
        }
        if(valorMax>valorMaximoBD){
            valorMax = valorMaximoBD;
            if(multiplicarPorMil){textoMax = formatarDoubleParaBr(valorMax/1000);}
            else{textoMax = formatarDoubleParaBr(valorMax);}            
        }
        return new BundleFiltroMinMax(valorMin, valorMax, textoMin, textoMax);        
    }

    public static String alterarUnidadePeso(TextField campo, boolean converterParaToneladas){
        String texto;
        if(campo.getText() == null || campo.getText().trim().isEmpty()){            
            texto = null;
        } 
        else{
            Double valorParsed = formatarParaDouble(campo.getText());
            if(valorParsed == null){
                return null;
            }
            double valor = valorParsed;
            if(valor>999990.0){
                valor = 999990.0;
            }
            if(converterParaToneladas){valor = valor/1000;}
            else{valor = valor*1000;}
            texto = formatarDoubleParaBr(valor);           
        }
        return texto;
    }
}
