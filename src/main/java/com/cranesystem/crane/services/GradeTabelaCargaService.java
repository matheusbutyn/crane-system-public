package com.cranesystem.crane.services;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.cranesystem.crane.utils.ConversorNumericoUtils;

/**
 * Serviço para serialização, importação em lote e cruzamento conservador de pontos
 * parametrizados de Tabelas de Carga (Comprimento de Lança × Raio → Capacidade Nominal em kg).
 */
public final class GradeTabelaCargaService {

    private static final double TOLERANCIA = 0.05;
    private static final Gson GSON = new Gson();
    private static final Type TIPO_LISTA = new TypeToken<List<PontoCapacidade>>() {}.getType();

    private GradeTabelaCargaService() {}

    public static final class PontoCapacidade {
        private double lanca;
        private double raio;
        private double capacidadeKg;

        public PontoCapacidade() {}

        public PontoCapacidade(double lanca, double raio, double capacidadeKg) {
            this.lanca = lanca;
            this.raio = raio;
            this.capacidadeKg = capacidadeKg;
        }

        public double getLanca() { return lanca; }
        public void setLanca(double lanca) { this.lanca = lanca; }

        public double getRaio() { return raio; }
        public void setRaio(double raio) { this.raio = raio; }

        public double getCapacidadeKg() { return capacidadeKg; }
        public void setCapacidadeKg(double capacidadeKg) { this.capacidadeKg = capacidadeKg; }
    }

    public enum TipoCruzamento {
        SEM_PONTOS,
        PARAMETROS_AUSENTES,
        EXATO,
        DEGRAU_CONSERVADOR,
        FORA_DA_FAIXA
    }

    public record ResultadoCruzamento(
        TipoCruzamento tipo,
        PontoCapacidade pontoEncontrado,
        String mensagemExplicativa
    ) {}

    public static List<PontoCapacidade> desserializar(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            List<PontoCapacidade> lista = GSON.fromJson(json, TIPO_LISTA);
            if (lista == null) return new ArrayList<>();
            return normalizarEOrdenar(lista);
        } catch (Exception e) {
            System.err.println("Aviso: falha ao ler pontos parametrizados da tabela de carga: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static String serializar(List<PontoCapacidade> pontos) {
        if (pontos == null || pontos.isEmpty()) {
            return null;
        }
        List<PontoCapacidade> limpos = normalizarEOrdenar(pontos);
        return limpos.isEmpty() ? null : GSON.toJson(limpos);
    }

    public static List<PontoCapacidade> normalizarEOrdenar(List<PontoCapacidade> entrada) {
        if (entrada == null) return new ArrayList<>();
        Map<String, PontoCapacidade> unicos = new LinkedHashMap<>();
        for (PontoCapacidade p : entrada) {
            if (p == null || p.getLanca() <= 0 || p.getRaio() <= 0 || p.getCapacidadeKg() <= 0) {
                continue;
            }
            double l = Math.round(p.getLanca() * 100.0) / 100.0;
            double r = Math.round(p.getRaio() * 100.0) / 100.0;
            double c = Math.round(p.getCapacidadeKg() * 100.0) / 100.0;
            String chave = String.format("%.2f|%.2f", l, r);
            unicos.put(chave, new PontoCapacidade(l, r, c));
        }
        List<PontoCapacidade> resultado = new ArrayList<>(unicos.values());
        resultado.sort(Comparator.comparingDouble(PontoCapacidade::getLanca)
            .thenComparingDouble(PontoCapacidade::getRaio));
        return resultado;
    }

    /**
     * Interpreta múltiplas linhas coladas (ex.: de Excel/CSV) no formato:
     * Lança ; Raio ; Capacidade  (separadas por TAB, ';', '|' ou espaço).
     */
    public static List<PontoCapacidade> importarLinhasTexto(String textoBruto) {
        List<PontoCapacidade> importados = new ArrayList<>();
        if (textoBruto == null || textoBruto.isBlank()) {
            return importados;
        }
        String[] linhas = textoBruto.split("\\r?\\n");
        for (String linha : linhas) {
            String l = linha.trim();
            if (l.isEmpty()) continue;
            String[] partes = l.contains("\t") ? l.split("\t+")
                : l.contains(";") ? l.split(";+")
                : l.contains("|") ? l.split("\\|+")
                : l.split("\\s+");
            if (partes.length < 3) continue;

            Double lanca = ConversorNumericoUtils.formatarParaDouble(partes[0].trim());
            Double raio = ConversorNumericoUtils.formatarParaDouble(partes[1].trim());
            Double cap = ConversorNumericoUtils.formatarParaDouble(partes[2].trim());
            if (lanca != null && raio != null && cap != null && lanca > 0 && raio > 0 && cap > 0) {
                importados.add(new PontoCapacidade(lanca, raio, cap));
            }
        }
        return normalizarEOrdenar(importados);
    }

    /**
     * Cruza Comprimento de Lança e Raio Operacional contra os pontos parametrizados seguindo
     * a norma conservadora de Rigging:
     *  - Se houver ponto exato (tolerância 0,05m), retorna EXATO.
     *  - Caso contrário, seleciona o menor comprimento de lança tabelado >= compLanca
     *    e, para essa lança, o menor raio tabelado >= raioOpMax (DEGRAU_CONSERVADOR).
     *  - Se compLanca ou raioOpMax ultrapassarem os limites tabelados, retorna FORA_DA_FAIXA.
     */
    public static ResultadoCruzamento consultarCapacidade(List<PontoCapacidade> pontos, Double compLanca, Double raioOpMax) {
        if (pontos == null || pontos.isEmpty()) {
            return new ResultadoCruzamento(TipoCruzamento.SEM_PONTOS, null, "");
        }
        if (compLanca == null || compLanca <= 0 || raioOpMax == null || raioOpMax <= 0) {
            return new ResultadoCruzamento(
                TipoCruzamento.PARAMETROS_AUSENTES,
                null,
                "Tabela possui " + pontos.size() + " ponto(s) parametrizado(s). Preencha Lança e Raio na etapa 4 para sugerir a capacidade."
            );
        }

        List<PontoCapacidade> ordenados = normalizarEOrdenar(pontos);

        // 1. Tenta ponto exato (dentro de tolerância de 0,05m)
        for (PontoCapacidade p : ordenados) {
            if (Math.abs(p.getLanca() - compLanca) <= TOLERANCIA && Math.abs(p.getRaio() - raioOpMax) <= TOLERANCIA) {
                String msg = "Valor exato tabelado (Lança " + ConversorNumericoUtils.formatarDoubleParaBr(p.getLanca())
                    + " m × Raio " + ConversorNumericoUtils.formatarDoubleParaBr(p.getRaio()) + " m): "
                    + ConversorNumericoUtils.formatarDoubleParaBr(p.getCapacidadeKg()) + " kg";
                return new ResultadoCruzamento(TipoCruzamento.EXATO, p, msg);
            }
        }

        // 2. Encontra o menor comprimento de lança tabelado >= compLanca - TOLERANCIA
        Double lancaEscolhida = null;
        for (PontoCapacidade p : ordenados) {
            if (p.getLanca() + TOLERANCIA >= compLanca) {
                lancaEscolhida = p.getLanca();
                break;
            }
        }

        if (lancaEscolhida == null) {
            double maiorLanca = ordenados.get(ordenados.size() - 1).getLanca();
            return new ResultadoCruzamento(
                TipoCruzamento.FORA_DA_FAIXA,
                null,
                "Atenção: a lança operacional (" + ConversorNumericoUtils.formatarDoubleParaBr(compLanca)
                    + " m) excede a maior lança parametrizada nesta tabela ("
                    + ConversorNumericoUtils.formatarDoubleParaBr(maiorLanca) + " m)."
            );
        }

        // 3. Para a lança escolhida, encontra o menor raio tabelado >= raioOpMax - TOLERANCIA
        final double lAlvo = lancaEscolhida;
        PontoCapacidade melhorPonto = null;
        double maiorRaioNaLanca = 0.0;
        for (PontoCapacidade p : ordenados) {
            if (Math.abs(p.getLanca() - lAlvo) <= TOLERANCIA) {
                if (p.getRaio() > maiorRaioNaLanca) {
                    maiorRaioNaLanca = p.getRaio();
                }
                if (p.getRaio() + TOLERANCIA >= raioOpMax) {
                    melhorPonto = p;
                    break;
                }
            }
        }

        if (melhorPonto == null) {
            return new ResultadoCruzamento(
                TipoCruzamento.FORA_DA_FAIXA,
                null,
                "Atenção: o raio operacional (" + ConversorNumericoUtils.formatarDoubleParaBr(raioOpMax)
                    + " m) excede o raio máximo parametrizado (" + ConversorNumericoUtils.formatarDoubleParaBr(maiorRaioNaLanca)
                    + " m) para lança de " + ConversorNumericoUtils.formatarDoubleParaBr(lAlvo) + " m."
            );
        }

        String msg = "Degrau conservador (Lança " + ConversorNumericoUtils.formatarDoubleParaBr(melhorPonto.getLanca())
            + " m × Raio " + ConversorNumericoUtils.formatarDoubleParaBr(melhorPonto.getRaio()) + " m): "
            + ConversorNumericoUtils.formatarDoubleParaBr(melhorPonto.getCapacidadeKg()) + " kg";
        return new ResultadoCruzamento(TipoCruzamento.DEGRAU_CONSERVADOR, melhorPonto, msg);
    }
}
