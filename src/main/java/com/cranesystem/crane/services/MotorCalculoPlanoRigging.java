package com.cranesystem.crane.services;

import java.util.List;

import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;

public class MotorCalculoPlanoRigging {

    public static double calcularAnguloMinimoLanca(double comprimentoLanca, double raioMaximo){
        if(comprimentoLanca > raioMaximo && comprimentoLanca > 0 && raioMaximo > 0){
            double resultado = raioMaximo/comprimentoLanca;
            // calcula o arco cosseno em radianos
            double resultadoRadianos = Math.acos(resultado);
            // converte o resultado para graus
            double resultadoGraus = Math.toDegrees(resultadoRadianos);
            return resultadoGraus;
        }
        return 0;
    }

    public static double converterParaMetrosPorSegundo(double velocidade){
        return velocidade/3.6;
    }

    public static boolean dadosDoCaboPreenchidos(PlanoRiggingEntity plano) {
        return plano != null
            && plano.getDescCabo() != null && !plano.getDescCabo().isBlank()
            && plano.getCompCabo() != null && plano.getCompCabo() > 0
            && plano.getPesoPorCompCabo() != null && plano.getPesoPorCompCabo() > 0
            && plano.getPernasCabo() != null && plano.getPernasCabo() > 0
            && plano.getDiamCabo() != null && plano.getDiamCabo() > 0;
    }

    public static double calcularPesoCaboDesenrolado(PlanoRiggingEntity plano) {
        if (dadosDoCaboPreenchidos(plano)) {
            return plano.getCompCabo() * plano.getPesoPorCompCabo();
        }
        return 0.0;
    }

    public static double calcularPesoTotalIcado(List<PlanoEquipamentoEntity> listaEquipamentosPlano, double pesoCarga, Integer qtdCarga, double pesoCabo) {
        double pesoTotalIcado = 0.0;
        if (qtdCarga != null) {
            pesoTotalIcado = pesoCarga * qtdCarga;
        }
        pesoTotalIcado += Math.max(0.0, pesoCabo);
        if (listaEquipamentosPlano != null) {
            for (PlanoEquipamentoEntity equipamentoPlano : listaEquipamentosPlano) {
                if (Boolean.TRUE.equals(equipamentoPlano.getCompoeIcamento()) && equipamentoPlano.getPesoAtribuido() != null) {
                    double peso = equipamentoPlano.getPesoAtribuido();
                    double qtd = equipamentoPlano.getQtd() != null ? equipamentoPlano.getQtd() : 0;
                    pesoTotalIcado += peso * qtd;
                }
            }
        }
        return pesoTotalIcado;
    }

    public static double calcularPesoTotalIcado(List<PlanoEquipamentoEntity> listaEquipamentosPlano, PlanoRiggingEntity plano) {
        if (plano == null) return 0.0;
        double pesoCarga = plano.getPesoCarga() != null ? plano.getPesoCarga() : 0.0;
        Integer qtdCarga = plano.getQtdCarga() != null ? plano.getQtdCarga() : 1;
        double pesoCabo = calcularPesoCaboDesenrolado(plano);
        return calcularPesoTotalIcado(listaEquipamentosPlano, pesoCarga, qtdCarga, pesoCabo);
    }

    public static double calcularLimiarDeSeguranca(List<PlanoEquipamentoEntity> listaEquipamentosPlano, double pesoCarga, Integer qtdCarga, double capacidadeMaxima) {
        return calcularLimiarDeSeguranca(listaEquipamentosPlano, pesoCarga, qtdCarga, capacidadeMaxima, 0.0);
    }

    public static double calcularLimiarDeSeguranca(List<PlanoEquipamentoEntity> listaEquipamentosPlano, double pesoCarga, Integer qtdCarga, double capacidadeMaxima, double pesoCabo) {
        if (capacidadeMaxima <= 0 || qtdCarga == null || listaEquipamentosPlano == null) {
            return 0.0;
        }
        double pesoTotalIcado = calcularPesoTotalIcado(listaEquipamentosPlano, pesoCarga, qtdCarga, pesoCabo);
        return (pesoTotalIcado / capacidadeMaxima) * 100.0;
    }

    public static double calcularLimiarDeSeguranca(List<PlanoEquipamentoEntity> listaEquipamentosPlano, PlanoRiggingEntity plano, double capacidadeMaxima) {
        if (plano == null || capacidadeMaxima <= 0) return 0.0;
        double pesoCarga = plano.getPesoCarga() != null ? plano.getPesoCarga() : 0.0;
        Integer qtdCarga = plano.getQtdCarga() != null ? plano.getQtdCarga() : 1;
        double pesoCabo = calcularPesoCaboDesenrolado(plano);
        return calcularLimiarDeSeguranca(listaEquipamentosPlano, pesoCarga, qtdCarga, capacidadeMaxima, pesoCabo);
    }

    public static double calcularCargaNaSapata(double capacidadeMax, double raioMax, double pesoGuindaste, double aberturaLongit, double aberturaLateral, double qtdSapatas,
        double contrapesoAdd){
        // não se divide peso por zero sapatas
        if (qtdSapatas <= 0) return 0.0;

        double catetoA = aberturaLateral/2;
        double catetoB = aberturaLongit/2;
        double hipotenusaResultanteSapata = Math.sqrt((catetoA*catetoA) + (catetoB*catetoB));
        
        double momento = 0;
        if (hipotenusaResultanteSapata > 0) {
            momento = (capacidadeMax * raioMax) / hipotenusaResultanteSapata;
        }

        double cargaNaSapata = momento + ((pesoGuindaste + contrapesoAdd) / qtdSapatas);
        return cargaNaSapata;
    }

    public static double calcularAreaMats(double cargaNaSapata, double resistenciaSolo){
        // o solo não pode ter resistência zero ou negativa
        if (resistenciaSolo <= 0) return 0.0; 
        
        // área (cm²) = carga (kgf) / resistência (kgf/cm²)
        double areaCm2 = cargaNaSapata / resistenciaSolo;
        
        // converte cm² para m²
        return areaCm2 / 10000.0;
    }

    public static double calcularDimensaoMats(double areaMatsM2){
        if (areaMatsM2 <= 0) return 0.0;
        // converte m² para cm²
        return Math.sqrt(areaMatsM2*10000.0);
    }

   public static double calcularTensaoEslinga(double qtdPontosPega, double medidaA, double medidaB, double medidaC, List<PlanoEquipamentoEntity> listaEquipamentosPlano, double pesoCarga, double qtdCarga) {
        if (qtdPontosPega <= 0 || medidaA <= 0) {
            return 0;
        }
        double pesoTotalSobreEslinga = pesoCarga * qtdCarga;
        if (listaEquipamentosPlano != null) {
            for (PlanoEquipamentoEntity equipamentoPlano : listaEquipamentosPlano) {
                if (equipamentoPlano != null && equipamentoPlano.getCompoeMassaEslinga() && equipamentoPlano.getPesoAtribuido() != null) {
                    double peso = equipamentoPlano.getPesoAtribuido();
                    double qtd = equipamentoPlano.getQtd() != null ? equipamentoPlano.getQtd() : 0;
                    if (peso >= 0 && qtd > 0) {
                        pesoTotalSobreEslinga += peso * qtd;
                    }
                }
            }
        }
        if (qtdPontosPega == 1) {
            return pesoTotalSobreEslinga;
        }
        double alturaEslingaQuadrado;
        if (qtdPontosPega == 2) {
            alturaEslingaQuadrado = medidaA * medidaA - medidaB * medidaB;
        } else if (qtdPontosPega == 4) {
            double distanciaCentroQuadrado = (medidaB * medidaB + medidaC * medidaC) / 4.0;
            alturaEslingaQuadrado = medidaA * medidaA - distanciaCentroQuadrado;
        } else if (qtdPontosPega == 3 || qtdPontosPega >= 5) {
            alturaEslingaQuadrado = medidaA * medidaA - medidaC * medidaC;
        } else {
            return 0;
        }
        if (alturaEslingaQuadrado <= 0) {
            return 0;
        }
        double alturaEslinga = Math.sqrt(alturaEslingaQuadrado);
        double pesoPorPonto = pesoTotalSobreEslinga / qtdPontosPega;
        return pesoPorPonto * medidaA / alturaEslinga;
    }

}