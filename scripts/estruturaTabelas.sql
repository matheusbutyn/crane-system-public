-- ============================================================================
-- V001: Estrutura base de tabelas, tipos enumerados e restrições de integridade
-- Fonte única versionada executada por MigradorSchemaBD
-- ============================================================================

CREATE TABLE IF NOT EXISTS Estado (
    sigla CHAR(2) PRIMARY KEY,
    nome VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Cidade (
    cod_cidade SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    sigla CHAR(2) NOT NULL,
    CONSTRAINT unique_cidade_em_estado UNIQUE (nome, sigla),
    CONSTRAINT fk_cidade_estado FOREIGN KEY (sigla) REFERENCES Estado (sigla)
);

CREATE TABLE IF NOT EXISTS Solicitante (
    cod_solicit SERIAL PRIMARY KEY,
    nome VARCHAR(100) UNIQUE NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Executor (
    cod_exec SERIAL PRIMARY KEY,
    razao_social VARCHAR(100) UNIQUE NOT NULL,
    endereco VARCHAR(150) NOT NULL,
    cnpj VARCHAR(18) UNIQUE NOT NULL,
    fone VARCHAR(15) NOT NULL,
    email VARCHAR(100),
    site VARCHAR(150),
    nome_imag VARCHAR(255) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL,
    cod_cidade INTEGER NOT NULL,
    CONSTRAINT fk_executor_cidade FOREIGN KEY (cod_cidade) REFERENCES Cidade (cod_cidade)
);

CREATE TABLE IF NOT EXISTS Fabricante (
    cod_fabric SERIAL PRIMARY KEY,
    nome VARCHAR(60) UNIQUE NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Guindaste (
    cod_guind SERIAL PRIMARY KEY,
    modelo VARCHAR(30) NOT NULL,
    descricao VARCHAR(70) NOT NULL,
    desc_adic VARCHAR(300),
    nome_imag VARCHAR(255) NOT NULL,
    peso NUMERIC(8,2) NOT NULL,
    capac_max NUMERIC(8,2) NOT NULL,
    cp_total NUMERIC(8,2),
    lanca_max NUMERIC(6,2) NOT NULL,
    jib_max NUMERIC(6,2),
    altura_capac_max NUMERIC(6,2) NOT NULL,
    raio_min NUMERIC(6,2),
    raio_max NUMERIC(6,2),
    sapata_long NUMERIC(5,2) NOT NULL,
    sapata_later NUMERIC(5,2) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL,
    cod_fabric INTEGER NOT NULL,
    CONSTRAINT fk_guindaste_fabricante FOREIGN KEY (cod_fabric) REFERENCES Fabricante (cod_fabric),
    CONSTRAINT unique_dados_guindaste UNIQUE NULLS NOT DISTINCT (
        modelo, descricao, desc_adic, peso, capac_max, cp_total,
        lanca_max, jib_max, altura_capac_max, raio_min, raio_max,
        sapata_long, sapata_later, cod_fabric
    )
);

CREATE TABLE IF NOT EXISTS Rigger (
    cod_rigger SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    registro VARCHAR(20) UNIQUE NOT NULL,
    fone VARCHAR(15) NOT NULL,
    email VARCHAR(150) NOT NULL,
    eh_terceiro BOOLEAN DEFAULT false NOT NULL,
    nome_imag VARCHAR(255),
    ativo BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Engenheiro (
    cod_eng SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    registro VARCHAR(20) UNIQUE NOT NULL,
    nome_imag VARCHAR(255),
    ativo BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Tipo_Solo (
    cod_tipo_solo SERIAL PRIMARY KEY,
    descricao VARCHAR(100) UNIQUE NOT NULL,
    resis_padrao_min NUMERIC(4,2) NOT NULL,
    resis_padrao_max NUMERIC(4,2) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL
);

DO $$
BEGIN
    CREATE TYPE tipos_giro AS ENUM('Frontal', 'Traseiro', 'Lateral', 'Lateral/Traseiro', '360º');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$
BEGIN
    CREATE TYPE tipos_tambor AS ENUM('Principal', 'Auxiliar', 'Terciário', 'Outro');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$
BEGIN
    CREATE TYPE tipos_sapatas AS ENUM('Esteiras', 'Fechadas', '50% Abertas', '100% Abertas');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

CREATE TABLE IF NOT EXISTS Configuracao_Plano (
    cod_config SERIAL PRIMARY KEY,
    momento_max NUMERIC(8,2) NOT NULL,
    comp_lanca NUMERIC(6,2) NOT NULL,
    lanca_angulo_min NUMERIC(5,2) NOT NULL,
    lanca_angulo_max NUMERIC(5,2) NOT NULL,
    comp_jib NUMERIC(6,2),
    offset_jib SMALLINT,
    raio_op_max NUMERIC(6,2) NOT NULL,
    tambor tipos_tambor NOT NULL,
    vento_max NUMERIC(5,2) NOT NULL,
    giro_quad_ini tipos_giro NOT NULL,
    giro_quad_fin tipos_giro NOT NULL,
    qtd_sapatas SMALLINT NOT NULL,
    abertura_sapatas tipos_sapatas NOT NULL,
    sapatas_med_longit NUMERIC(6,2) NOT NULL,
    sapatas_med_lateral NUMERIC(6,2) NOT NULL
);

DO $$
BEGIN
    CREATE TYPE tipos_status AS ENUM('Pendente', 'Concluído');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

CREATE TABLE IF NOT EXISTS Plano_Rigging (
    cod_plano SERIAL PRIMARY KEY,
    data_abertura TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_modificacao TIMESTAMP,
    status_plano tipos_status NOT NULL,
    revisao_int SMALLINT DEFAULT 0 NOT NULL,
    revisao_ext SMALLINT DEFAULT 0 NOT NULL,
    sigla_plano VARCHAR(20) NOT NULL,
    sigla_form VARCHAR(11) NOT NULL,
    desc_objeto VARCHAR(80) NOT NULL,
    desc_marg_objeto VARCHAR(50) NOT NULL,
    desc_carga VARCHAR(60) NOT NULL,
    qtd_carga SMALLINT NOT NULL,
    peso_carga NUMERIC(8,2) NOT NULL,
    desc_cabo VARCHAR(60),
    comp_cabo NUMERIC(5,2),
    peso_por_comp_cabo NUMERIC(8,2),
    pernas_cabo SMALLINT,
    diam_cabo NUMERIC(5,2),
    comp_eslinga NUMERIC(6,3) NOT NULL,
    cateto_adj_b NUMERIC(6,3),
    cateto_adj_c NUMERIC(6,3),
    raio_eslinga NUMERIC(6,3),
    qtd_pts_pega SMALLINT NOT NULL,
    local VARCHAR(150) NOT NULL,
    resis_solo NUMERIC(4,2) NOT NULL,
    cod_solicit INTEGER NOT NULL,
    cod_exec INTEGER NOT NULL,
    cod_guind INTEGER NOT NULL,
    cod_rigger INTEGER NOT NULL,
    cod_eng INTEGER NOT NULL,
    cod_config INTEGER NOT NULL,
    cod_tipo_solo INTEGER NOT NULL,
    CONSTRAINT fk_plano_solicitante FOREIGN KEY (cod_solicit) REFERENCES Solicitante (cod_solicit),
    CONSTRAINT fk_plano_executor FOREIGN KEY (cod_exec) REFERENCES Executor (cod_exec),
    CONSTRAINT fk_plano_guindaste FOREIGN KEY (cod_guind) REFERENCES Guindaste (cod_guind),
    CONSTRAINT fk_plano_rigger FOREIGN KEY (cod_rigger) REFERENCES Rigger (cod_rigger),
    CONSTRAINT fk_plano_engenheiro FOREIGN KEY (cod_eng) REFERENCES Engenheiro (cod_eng),
    CONSTRAINT fk_plano_configuracao FOREIGN KEY (cod_config) REFERENCES Configuracao_Plano (cod_config),
    CONSTRAINT fk_plano_tiposolo FOREIGN KEY (cod_tipo_solo) REFERENCES Tipo_Solo (cod_tipo_solo)
);

CREATE TABLE IF NOT EXISTS Tabela_Carga (
    cod_tabcar SERIAL PRIMARY KEY,
    descricao VARCHAR(150),
    nome_imag VARCHAR(255) NOT NULL,
    cod_guind INTEGER NOT NULL,
    CONSTRAINT fk_tabcarga_guindaste FOREIGN KEY (cod_guind) REFERENCES Guindaste (cod_guind) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Imagem_Plano (
    cod_imagpl SERIAL PRIMARY KEY,
    desc_adic VARCHAR(150),
    categoria VARCHAR(50) NOT NULL,
    nome_imag VARCHAR(255) NOT NULL,
    cod_plano INTEGER NOT NULL,
    CONSTRAINT fk_imagplano_plano FOREIGN KEY (cod_plano) REFERENCES Plano_Rigging (cod_plano) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Tipo_Equipamento (
    cod_tipoeq SERIAL PRIMARY KEY,
    descricao VARCHAR(100) UNIQUE NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Equipamento (
    cod_equip SERIAL PRIMARY KEY,
    descricao VARCHAR(150) NOT NULL,
    peso NUMERIC(8,2) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE NOT NULL,
    cod_tipoeq INTEGER NOT NULL,
    CONSTRAINT fk_equip_tipoeq FOREIGN KEY (cod_tipoeq) REFERENCES Tipo_Equipamento (cod_tipoeq) ON DELETE RESTRICT,
    CONSTRAINT uq_descricao_peso UNIQUE (cod_tipoeq, descricao, peso)
);

CREATE TABLE IF NOT EXISTS Plano_Equipamento (
    cod_planoeq SERIAL PRIMARY KEY,
    qtd SMALLINT NOT NULL,
    peso_atribuido NUMERIC(8,2),
    compoe_levant_total BOOLEAN DEFAULT false NOT NULL,
    compoe_icamento BOOLEAN DEFAULT false NOT NULL,
    compoe_massa_eslinga BOOLEAN DEFAULT false NOT NULL,
    cod_plano INTEGER NOT NULL,
    cod_equip INTEGER NOT NULL,
    CONSTRAINT fk_planoeq_plano FOREIGN KEY (cod_plano) REFERENCES Plano_Rigging (cod_plano) ON DELETE CASCADE,
    CONSTRAINT fk_planoeq_equip FOREIGN KEY (cod_equip) REFERENCES Equipamento (cod_equip)
);

CREATE TABLE IF NOT EXISTS Guindaste_Equipamento (
    cod_guind INTEGER REFERENCES Guindaste(cod_guind),
    cod_equip INTEGER REFERENCES Equipamento(cod_equip),
    PRIMARY KEY (cod_guind, cod_equip)
);

-- Compatibilidade com bancos legados: remove restrições agrupadas antigas e migra colunas
ALTER TABLE Guindaste DROP CONSTRAINT IF EXISTS chk_guindaste_dimensoes;
ALTER TABLE Guindaste DROP CONSTRAINT IF EXISTS chk_guindaste_raios;
ALTER TABLE Tipo_Solo DROP CONSTRAINT IF EXISTS chk_tiposolo_resis;
ALTER TABLE Configuracao_Plano DROP CONSTRAINT IF EXISTS chk_config_lanca;
ALTER TABLE Configuracao_Plano DROP CONSTRAINT IF EXISTS chk_config_jib;
ALTER TABLE Configuracao_Plano DROP CONSTRAINT IF EXISTS chk_config_operacional;
ALTER TABLE Plano_Rigging DROP CONSTRAINT IF EXISTS chk_plano_cargas;
ALTER TABLE Plano_Rigging DROP CONSTRAINT IF EXISTS chk_plano_revisoes;
ALTER TABLE Plano_Rigging DROP CONSTRAINT IF EXISTS chk_plano_eslingas;
ALTER TABLE Plano_Equipamento DROP CONSTRAINT IF EXISTS chk_planoeq_qtd_peso;
ALTER TABLE Configuracao_Plano DROP CONSTRAINT IF EXISTS chk_config_pernas_cabo;
ALTER TABLE Configuracao_Plano DROP CONSTRAINT IF EXISTS chk_config_diam_cabo;

ALTER TABLE Plano_Rigging ADD COLUMN IF NOT EXISTS desc_cabo VARCHAR(60);
ALTER TABLE Plano_Rigging ADD COLUMN IF NOT EXISTS comp_cabo NUMERIC(5,2);
ALTER TABLE Plano_Rigging ADD COLUMN IF NOT EXISTS peso_por_comp_cabo NUMERIC(8,2);
ALTER TABLE Plano_Rigging ADD COLUMN IF NOT EXISTS pernas_cabo SMALLINT;
ALTER TABLE Plano_Rigging ADD COLUMN IF NOT EXISTS diam_cabo NUMERIC(5,2);
ALTER TABLE Plano_Rigging ALTER COLUMN sigla_plano TYPE VARCHAR(20);
ALTER TABLE Plano_Rigging ALTER COLUMN peso_carga TYPE NUMERIC(8,2);

DO $$ BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'guindaste'
          AND column_name = 'desc_adic'
    ) THEN
        UPDATE Guindaste SET desc_adic = SUBSTRING(desc_adic, 1, 300) WHERE desc_adic IS NOT NULL AND LENGTH(desc_adic) > 300;
        ALTER TABLE Guindaste ALTER COLUMN desc_adic TYPE VARCHAR(300);
    END IF;
END $$;

DO $$ BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'configuracao_plano'
          AND column_name = 'pernas_cabo'
    ) THEN
        UPDATE Plano_Rigging p SET pernas_cabo = c.pernas_cabo, diam_cabo = c.diam_cabo
        FROM Configuracao_Plano c
        WHERE p.cod_config = c.cod_config AND p.pernas_cabo IS NULL AND p.diam_cabo IS NULL;
        ALTER TABLE Configuracao_Plano DROP COLUMN pernas_cabo;
        ALTER TABLE Configuracao_Plano DROP COLUMN diam_cabo;
    END IF;
END $$;

-- Suporte a Soft Delete e imagens de assinatura
ALTER TABLE Guindaste ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Guindaste SET ativo = TRUE WHERE ativo IS NULL;

ALTER TABLE Equipamento ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Equipamento SET ativo = TRUE WHERE ativo IS NULL;

ALTER TABLE Executor ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Executor SET ativo = TRUE WHERE ativo IS NULL;

ALTER TABLE Solicitante ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Solicitante SET ativo = TRUE WHERE ativo IS NULL;

ALTER TABLE Rigger ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Rigger SET ativo = TRUE WHERE ativo IS NULL;
ALTER TABLE Rigger ADD COLUMN IF NOT EXISTS nome_imag VARCHAR(255);
ALTER TABLE Rigger ALTER COLUMN nome_imag DROP NOT NULL;

ALTER TABLE Engenheiro ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Engenheiro SET ativo = TRUE WHERE ativo IS NULL;
ALTER TABLE Engenheiro ADD COLUMN IF NOT EXISTS nome_imag VARCHAR(255);
ALTER TABLE Engenheiro ALTER COLUMN nome_imag DROP NOT NULL;

ALTER TABLE Tipo_Solo ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Tipo_Solo SET ativo = TRUE WHERE ativo IS NULL;

ALTER TABLE Fabricante ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Fabricante SET ativo = TRUE WHERE ativo IS NULL;

ALTER TABLE Tipo_Equipamento ADD COLUMN IF NOT EXISTS ativo BOOLEAN DEFAULT TRUE;
UPDATE Tipo_Equipamento SET ativo = TRUE WHERE ativo IS NULL;

-- Restrições individuais de domínio
DO $$ BEGIN ALTER TABLE Executor ADD CONSTRAINT chk_executor_cnpj CHECK (LENGTH(cnpj) = 14 OR LENGTH(cnpj) = 18); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_peso CHECK (peso > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_capac_max CHECK (capac_max > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_cp_total CHECK (cp_total IS NULL OR cp_total >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_lanca_max CHECK (lanca_max > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_jib_max CHECK (jib_max IS NULL OR jib_max >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_altura_capac_max CHECK (altura_capac_max > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_sapata_long CHECK (sapata_long > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_sapata_later CHECK (sapata_later > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_raio_min CHECK (raio_min IS NULL OR raio_min >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_raio_max CHECK (raio_max IS NULL OR raio_max >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Guindaste ADD CONSTRAINT chk_guindaste_raios_intervalo CHECK (raio_max IS NULL OR raio_min IS NULL OR raio_max >= raio_min); EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN ALTER TABLE Tipo_Solo ADD CONSTRAINT chk_tiposolo_resis_min CHECK (resis_padrao_min > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Tipo_Solo ADD CONSTRAINT chk_tiposolo_resis_intervalo CHECK (resis_padrao_max >= resis_padrao_min); EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_momento CHECK (momento_max > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_comp_lanca CHECK (comp_lanca > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_lanca_ang_min CHECK (lanca_angulo_min > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_lanca_ang_max CHECK (lanca_angulo_max <= 85); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_lanca_ang_intervalo CHECK (lanca_angulo_min <= lanca_angulo_max); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_comp_jib CHECK (comp_jib IS NULL OR comp_jib >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_offset_jib CHECK (offset_jib IS NULL OR offset_jib >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_raio_op_max CHECK (raio_op_max > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_vento_max CHECK (vento_max >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_qtd_sapatas CHECK (qtd_sapatas > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_sapatas_longit CHECK (sapatas_med_longit > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Configuracao_Plano ADD CONSTRAINT chk_config_sapatas_lateral CHECK (sapatas_med_lateral > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_peso_carga CHECK (peso_carga > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_qtd_carga CHECK (qtd_carga >= 1); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_comp_cabo CHECK (comp_cabo IS NULL OR comp_cabo > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_peso_por_comp_cabo CHECK (peso_por_comp_cabo IS NULL OR peso_por_comp_cabo > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_pernas_cabo CHECK (pernas_cabo IS NULL OR pernas_cabo >= 1); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_diam_cabo CHECK (diam_cabo IS NULL OR diam_cabo > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_qtd_pts_pega CHECK (qtd_pts_pega >= 1); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_resis_solo CHECK (resis_solo > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_revisao_int CHECK (revisao_int >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_revisao_ext CHECK (revisao_ext >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_datas CHECK (data_modificacao IS NULL OR data_modificacao >= data_abertura); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_comp_eslinga CHECK (comp_eslinga > 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_cateto_b_positivo CHECK (cateto_adj_b IS NULL OR cateto_adj_b >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_cateto_b_eslinga CHECK (cateto_adj_b IS NULL OR comp_eslinga >= cateto_adj_b); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_cateto_c_positivo CHECK (cateto_adj_c IS NULL OR cateto_adj_c >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_cateto_c_eslinga CHECK (cateto_adj_c IS NULL OR comp_eslinga >= cateto_adj_c); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Rigging ADD CONSTRAINT chk_plano_raio_eslinga CHECK (raio_eslinga IS NULL OR raio_eslinga >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN ALTER TABLE Equipamento ADD CONSTRAINT chk_equip_peso CHECK (peso >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Equipamento ADD CONSTRAINT chk_planoeq_qtd CHECK (qtd >= 1); EXCEPTION WHEN duplicate_object THEN null; END $$;
DO $$ BEGIN ALTER TABLE Plano_Equipamento ADD CONSTRAINT chk_planoeq_peso_atribuido CHECK (peso_atribuido IS NULL OR peso_atribuido >= 0); EXCEPTION WHEN duplicate_object THEN null; END $$;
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
