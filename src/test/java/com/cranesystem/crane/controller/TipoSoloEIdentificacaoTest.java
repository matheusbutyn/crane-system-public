package com.cranesystem.crane.controller;

import static org.junit.Assert.*;

import org.junit.Test;

import com.cranesystem.crane.controller.planos.TelaIdentificacaoPlanoController;
import com.cranesystem.crane.entity.EngenheiroEntity;
import com.cranesystem.crane.entity.RiggerEntity;
import com.cranesystem.crane.entity.TipoSoloEntity;

public class TipoSoloEIdentificacaoTest {

    @Test
    public void testTipoSoloToStringComIntervaloDiferente() {
        TipoSoloEntity solo = new TipoSoloEntity(1, "AREIA MÉDIA", 1.5, 2.5, true);
        String str = solo.toString();
        assertTrue("Deve conter a descrição do solo", str.startsWith("AREIA MÉDIA"));
        assertTrue("Deve conter o separador |", str.contains(" | "));
        assertTrue("Deve conter o valor mínimo formatado", str.contains("1,50"));
        assertTrue("Deve conter o valor máximo formatado", str.contains("2,50"));
        assertTrue("Deve conter a unidade kgf/cm²", str.contains("kgf/cm²"));
        assertFalse("Não deve conter indicador de inativo", str.contains("Inativo"));
    }

    @Test
    public void testTipoSoloToStringComIntervaloIgual() {
        TipoSoloEntity solo = new TipoSoloEntity(2, "ROCHA SÃ", 3.0, 3.0, true);
        String str = solo.toString();
        assertTrue("Deve conter a descrição do solo", str.startsWith("ROCHA SÃ"));
        assertTrue("Deve conter apenas o valor único de resistência", str.contains("3,00 kgf/cm²"));
        assertFalse("Não deve conter 'a' quando mínimo e máximo são iguais", str.contains(" a "));
    }

    @Test
    public void testTipoSoloToStringSoftDeleted() {
        TipoSoloEntity solo = new TipoSoloEntity(3, "ARGILA MOLE", 0.5, 1.0, false);
        String str = solo.toString();
        assertTrue("Deve conter a indicação de (Inativo)", str.contains("(Inativo)"));
        assertTrue("Deve manter o intervalo visível mesmo inativo", str.contains("0,50 a 1,00 kgf/cm²"));
    }

    @Test
    public void testRiggerToStringComRegistro() {
        RiggerEntity rigger = new RiggerEntity(10, "Carlos Silva", "RIG-9988", "11999999999", "carlos@test.com", false);
        String str = rigger.toString();
        assertEquals("Carlos Silva  |  REG: RIG-9988", str);
    }

    @Test
    public void testRiggerToStringSemRegistro() {
        RiggerEntity rigger = new RiggerEntity(11, "João Pereira", null, null, null, false);
        assertEquals("João Pereira", rigger.toString());

        rigger.setRegistro("   ");
        assertEquals("João Pereira", rigger.toString());
    }

    @Test
    public void testEngenheiroToStringComRegistro() {
        EngenheiroEntity eng = new EngenheiroEntity(20, "Dra. Maria Oliveira", "CREA 12345/SP");
        String str = eng.toString();
        assertEquals("Dra. Maria Oliveira  |  REG: CREA 12345/SP", str);
    }

    @Test
    public void testEngenheiroToStringSemRegistro() {
        EngenheiroEntity eng = new EngenheiroEntity(21, "Lucas Santos", "");
        assertEquals("Lucas Santos", eng.toString());
    }

    @Test
    public void testIdentificacaoRecordsToString() {
        TelaIdentificacaoPlanoController.RigRecord rigRec = new TelaIdentificacaoPlanoController.RigRecord(1, "Rigger Alpha", "REG-777");
        assertEquals("Rigger Alpha  |  REG: REG-777", rigRec.toString());

        TelaIdentificacaoPlanoController.RigRecord rigInativo = new TelaIdentificacaoPlanoController.RigRecord(1, "Rigger Alpha", "REG-777", false);
        assertEquals("Rigger Alpha (Inativo)  |  REG: REG-777", rigInativo.toString());

        TelaIdentificacaoPlanoController.EngRecord engRec = new TelaIdentificacaoPlanoController.EngRecord(2, "Engenheiro Beta", "CREA-888");
        assertEquals("Engenheiro Beta  |  REG: CREA-888", engRec.toString());

        TelaIdentificacaoPlanoController.EngRecord engInativo = new TelaIdentificacaoPlanoController.EngRecord(2, "Engenheiro Beta", "CREA-888", false);
        assertEquals("Engenheiro Beta (Inativo)  |  REG: CREA-888", engInativo.toString());

        TelaIdentificacaoPlanoController.ExecRecord execInativo = new TelaIdentificacaoPlanoController.ExecRecord(3, "Locadora Demo", "12.345.678/0001-90", false);
        assertEquals("Locadora Demo (Inativo)", execInativo.toString());

        TelaIdentificacaoPlanoController.SolicRecord solicInativo = new TelaIdentificacaoPlanoController.SolicRecord(4, "Cliente Delta", false);
        assertEquals("Cliente Delta (Inativo)", solicInativo.toString());
    }

    @Test
    public void testEquipamentoToStringInativo() {
        com.cranesystem.crane.entity.EquipamentoEntity eq = new com.cranesystem.crane.entity.EquipamentoEntity(100, "Moitão 50T", 1250.0, 1);
        eq.setAtivo(false);
        assertTrue("Equipamento inativo deve conter (Inativo)", eq.toString().contains("(Inativo)"));
        assertTrue("Equipamento deve exibir peso formatado", eq.toString().contains("1.250,00"));
    }

    @Test
    public void testItemInativoDTOCriacao() {
        com.cranesystem.crane.dto.ItemInativoDTO dto = new com.cranesystem.crane.dto.ItemInativoDTO(
            com.cranesystem.crane.dto.ItemInativoDTO.Categoria.GUINDASTE,
            "Guindaste",
            10,
            "LTM 11200",
            "Capacidade 1200t",
            "Peso 96000kg",
            () -> {}
        );
        assertEquals(com.cranesystem.crane.dto.ItemInativoDTO.Categoria.GUINDASTE, dto.getCategoria());
        assertEquals("LTM 11200", dto.getTitulo());
        assertEquals("Guindaste", dto.getTipoEspecifico());
    }
}

