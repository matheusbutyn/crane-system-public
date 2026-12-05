-- ============================================================================
-- V002: Linhagem de revisões de planos e tabelas de carga parametrizadas
-- ============================================================================

DO $$ BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'plano_rigging'
          AND column_name = 'cod_plano_origem'
    ) THEN
        ALTER TABLE Plano_Rigging
            ADD COLUMN cod_plano_origem INTEGER
            REFERENCES Plano_Rigging(cod_plano)
            ON DELETE SET NULL
            DEFERRABLE INITIALLY DEFERRED;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'plano_rigging'
          AND column_name = 'motivo_revisao'
    ) THEN
        ALTER TABLE Plano_Rigging ADD COLUMN motivo_revisao VARCHAR(200);
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'tabela_carga'
          AND column_name = 'dados_parametrizados'
    ) THEN
        ALTER TABLE Tabela_Carga ADD COLUMN dados_parametrizados TEXT;
    END IF;
END $$;

DO $$ BEGIN
    DROP INDEX IF EXISTS uq_plano_sigla_plano;
    IF NOT EXISTS (
        SELECT 1 FROM Plano_Rigging
        GROUP BY UPPER(sigla_plano), revisao_int, revisao_ext
        HAVING COUNT(*) > 1
    ) THEN
        CREATE UNIQUE INDEX IF NOT EXISTS uq_plano_sigla_plano
            ON Plano_Rigging (UPPER(sigla_plano), revisao_int, revisao_ext);
    END IF;
END $$;
