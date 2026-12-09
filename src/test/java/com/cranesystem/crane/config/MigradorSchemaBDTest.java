package com.cranesystem.crane.config;

import static org.junit.Assert.*;

import java.util.List;

import org.junit.Test;

import com.cranesystem.crane.config.MigradorSchemaBD.MigracaoSQL;

public class MigradorSchemaBDTest {

    @Test
    public void migracoesEmbarcadasDevemEstarOrdenadasECarregarDoClasspathComChecksumValido() throws Exception {
        List<MigracaoSQL> migracoes = MigradorSchemaBD.listarMigracoesEmbarcadas();
        assertEquals(3, migracoes.size());

        int versaoAnterior = 0;
        for (MigracaoSQL mig : migracoes) {
            assertTrue("Versões devem ser estritamente crescentes", mig.versao() > versaoAnterior);
            versaoAnterior = mig.versao();

            String sql = MigradorSchemaBD.carregarSqlRecurso(mig.caminhoRecurso());
            assertNotNull(sql);
            assertFalse("SQL não pode estar vazio: " + mig.caminhoRecurso(), sql.isBlank());

            String sha = MigradorSchemaBD.calcularSha256(sql);
            assertEquals(64, sha.length());
            // Normalização CRLF -> LF deve gerar exatamente o mesmo hash
            assertEquals(sha, MigradorSchemaBD.calcularSha256(sql.replace("\n", "\r\n")));
        }

        String v1 = MigradorSchemaBD.carregarSqlRecurso(migracoes.get(0).caminhoRecurso());
        String v2 = MigradorSchemaBD.carregarSqlRecurso(migracoes.get(1).caminhoRecurso());
        String v3 = MigradorSchemaBD.carregarSqlRecurso(migracoes.get(2).caminhoRecurso());

        assertTrue(v1.contains("CREATE TABLE IF NOT EXISTS Plano_Rigging"));
        assertTrue(v2.contains("cod_plano_origem"));
        assertTrue(v2.contains("dados_parametrizados"));
        assertTrue(v3.contains("calcular_limiar_seguranca"));
        assertTrue(v3.contains("trg_validar_status_concluido"));
    }
}
