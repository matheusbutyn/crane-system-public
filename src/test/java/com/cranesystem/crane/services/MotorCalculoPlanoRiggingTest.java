package com.cranesystem.crane.services;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.junit.Test;

import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;

/**
 * Testes dos cálculos de rigging (críticos para segurança).
 * Os valores esperados foram escolhidos com triângulos/valores exatos para conferência manual.
 */
public class MotorCalculoPlanoRiggingTest {

    private static final double TOL = 1e-6;

    private static PlanoEquipamentoEntity equip(Integer qtd, Double peso, boolean icamento, boolean massaEslinga) {
        PlanoEquipamentoEntity e = new PlanoEquipamentoEntity();
        e.setQtd(qtd);
        e.setPesoAtribuido(peso);
        e.setCompoeIcamento(icamento);
        e.setCompoeMassaEslinga(massaEslinga);
        return e;
    }

    // ---------- ângulo mínimo da lança ----------
    @Test
    public void anguloMinimoLanca_raioMetadeDaLanca_da60Graus() {
        assertEquals(60.0, MotorCalculoPlanoRigging.calcularAnguloMinimoLanca(10, 5), TOL);
    }

    @Test
    public void anguloMinimoLanca_entradasInvalidas_retornaZero() {
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularAnguloMinimoLanca(10, 10), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularAnguloMinimoLanca(5, 10), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularAnguloMinimoLanca(0, 0), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularAnguloMinimoLanca(10, -1), TOL);
    }

    @Test
    public void converterParaMetrosPorSegundo_36kmhSao10ms() {
        assertEquals(10.0, MotorCalculoPlanoRigging.converterParaMetrosPorSegundo(36), TOL);
    }

    // ---------- limiar de segurança ----------
    @Test
    public void limiar_somaCargaMaisEquipamentosQueCompoemIcamento() {
        // 1000 x 2 + 100 x 3 = 2300 ; capacidade 4600 -> 50%
        List<PlanoEquipamentoEntity> lista = List.of(
            equip(3, 100.0, true, false),
            equip(5, 999.0, false, true)); // não compõe içamento: ignorado
        assertEquals(50.0, MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(lista, 1000, 2, 4600), TOL);
    }

    @Test
    public void limiar_capacidadeZeroOuQtdNula_retornaZero() {
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(List.of(), 1000, 1, 0), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(List.of(), 1000, null, 5000), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(null, 1000, 1, 5000), TOL);
    }

    @Test
    public void limiar_equipamentoComQtdOuPesoNulos_naoLancaExcecao() {
        List<PlanoEquipamentoEntity> lista = List.of(
            equip(null, 100.0, true, false),
            equip(2, null, true, false));
        assertEquals(10.0, MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(lista, 1000, 1, 10000), TOL);
    }

    @Test
    public void limiar_comCaboDesenrolado_incluiPesoDoCaboNoCalculo() {
        // Carga: 9212.38 kg, Cabo: 246.60 kg, Total: 9458.98 kg, Capacidade: 12800.00 kg
        // Sem cabo: 9212.38 / 12800 = 71.9717%
        // Com cabo: 9458.98 / 12800 = 73.89828% (~73.90%)
        List<PlanoEquipamentoEntity> lista = List.of();
        double limiarComCabo = MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(lista, 9212.38, 1, 12800.0, 246.60);
        assertEquals(73.89828125, limiarComCabo, 1e-4);
    }

    @Test
    public void limiar_comPlanoRiggingEntity_calculaCorretamenteComCabo() {
        PlanoRiggingEntity plano = new PlanoRiggingEntity();
        plano.setPesoCarga(9212.38);
        plano.setQtdCarga(1);
        plano.setDescCabo("Cabo de Aço 19mm");
        plano.setDiamCabo(19.0);
        plano.setPernasCabo(4);
        plano.setCompCabo(60.0);
        plano.setPesoPorCompCabo(4.11); // 60 * 4.11 = 246.60

        List<PlanoEquipamentoEntity> lista = List.of();
        double pesoTotal = MotorCalculoPlanoRigging.calcularPesoTotalIcado(lista, plano);
        assertEquals(9458.98, pesoTotal, 1e-2);

        double limiar = MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(lista, plano, 12800.0);
        assertEquals(73.89828125, limiar, 1e-4);
    }

    // ---------- carga na sapata ----------
    @Test
    public void cargaNaSapata_triangulo3_4_5() {
        // catetos 3 e 4 -> hipotenusa 5 ; momento = 100*10/5 = 200 ; estático = 400/4 = 100 -> 300
        assertEquals(300.0, MotorCalculoPlanoRigging.calcularCargaNaSapata(100, 10, 400, 8, 6, 4, 0), TOL);
    }

    @Test
    public void cargaNaSapata_contrapesoAumentaACarga() {
        assertEquals(350.0, MotorCalculoPlanoRigging.calcularCargaNaSapata(100, 10, 400, 8, 6, 4, 200), TOL);
    }

    @Test
    public void cargaNaSapata_semSapatas_retornaZero() {
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularCargaNaSapata(100, 10, 400, 8, 6, 0, 0), TOL);
    }

    @Test
    public void cargaNaSapata_semAberturaNaoDividePorZero() {
        // hipotenusa 0 -> só a parcela estática (400 / 4)
        assertEquals(100.0, MotorCalculoPlanoRigging.calcularCargaNaSapata(100, 10, 400, 0, 0, 4, 0), TOL);
    }

    // ---------- mats ----------
    @Test
    public void areaMats_converteCm2ParaM2() {
        // 300 kgf / 2 kgf/cm2 = 150 cm2 = 0,015 m2
        assertEquals(0.015, MotorCalculoPlanoRigging.calcularAreaMats(300, 2), TOL);
    }

    @Test
    public void areaMats_resistenciaInvalida_retornaZero() {
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularAreaMats(300, 0), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularAreaMats(300, -1), TOL);
    }

    @Test
    public void dimensaoMats_ladoDoQuadrado() {
        assertEquals(10.0, MotorCalculoPlanoRigging.calcularDimensaoMats(0.01), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularDimensaoMats(0), TOL);
    }

    // ---------- tensão na eslinga ----------
    @Test
    public void tensaoEslinga_umPonto_eOPesoTotal() {
        assertEquals(1000.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(1, 5, 0, 0, List.of(), 1000, 1), TOL);
    }

    @Test
    public void tensaoEslinga_acessoriosDeMassaEslingaSomamNoPeso() {
        List<PlanoEquipamentoEntity> lista = List.of(
            equip(5, 10.0, false, true),    // +50
            equip(5, 500.0, true, false));  // não compõe massa da eslinga
        assertEquals(1050.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(1, 5, 0, 0, lista, 1000, 1), TOL);
    }

    @Test
    public void tensaoEslinga_doisPontos_triangulo3_4_5() {
        // A=5, B=3 -> altura 4 ; (1000/2) * 5/4 = 625
        assertEquals(625.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(2, 5, 3, 0, List.of(), 1000, 1), TOL);
    }

    @Test
    public void tensaoEslinga_quatroPontos() {
        // A=13, B=6, C=8 -> distância² = (36+64)/4 = 25 ; altura = sqrt(169-25) = 12 ; (1200/4) * 13/12 = 325
        assertEquals(325.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(4, 13, 6, 8, List.of(), 1200, 1), TOL);
    }

    @Test
    public void tensaoEslinga_tresOuMaisPontos() {
        // A=5, C=3 -> altura 4 ; (900/3) * 5/4 = 375
        assertEquals(375.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(3, 5, 0, 3, List.of(), 900, 1), TOL);
    }

    @Test
    public void tensaoEslinga_geometriaImpossivel_retornaZero() {
        // eslinga menor que o afastamento: não existe triângulo
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(2, 3, 5, 0, List.of(), 1000, 1), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(2, 5, 5, 0, List.of(), 1000, 1), TOL);
    }

    @Test
    public void tensaoEslinga_entradasInvalidas_retornaZero() {
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(0, 5, 3, 0, List.of(), 1000, 1), TOL);
        assertEquals(0.0, MotorCalculoPlanoRigging.calcularTensaoEslinga(2, 0, 3, 0, List.of(), 1000, 1), TOL);
    }
}

