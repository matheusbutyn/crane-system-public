-- ============================================================================
-- V003: Funções PL/pgSQL e Triggers de integridade operacional
-- ============================================================================

CREATE OR REPLACE FUNCTION calcular_limiar_seguranca(p_cod_plano INT)
RETURNS NUMERIC AS $$
DECLARE
    v_peso_carga NUMERIC;
    v_qtd_carga INT;
    v_momento_max NUMERIC;
    v_peso_equip NUMERIC;
    v_peso_total NUMERIC;
    v_comp_cabo NUMERIC;
    v_peso_por_comp_cabo NUMERIC;
    v_desc_cabo TEXT;
    v_diam_cabo NUMERIC;
    v_pernas_cabo INT;
    v_peso_cabo NUMERIC := 0.0;
BEGIN
    SELECT p.peso_carga, p.qtd_carga, c.momento_max,
           p.comp_cabo, p.peso_por_comp_cabo, p.desc_cabo, p.diam_cabo, p.pernas_cabo
    INTO v_peso_carga, v_qtd_carga, v_momento_max,
         v_comp_cabo, v_peso_por_comp_cabo, v_desc_cabo, v_diam_cabo, v_pernas_cabo
    FROM Plano_Rigging p
    LEFT JOIN Configuracao_Plano c ON p.cod_config = c.cod_config
    WHERE p.cod_plano = p_cod_plano;

    IF v_momento_max IS NULL OR v_momento_max <= 0 THEN
        RETURN 0.0;
    END IF;

    IF v_comp_cabo IS NOT NULL AND v_comp_cabo > 0
       AND v_peso_por_comp_cabo IS NOT NULL AND v_peso_por_comp_cabo > 0
       AND v_desc_cabo IS NOT NULL AND TRIM(v_desc_cabo) != ''
       AND v_diam_cabo IS NOT NULL AND v_diam_cabo > 0
       AND v_pernas_cabo IS NOT NULL AND v_pernas_cabo > 0 THEN
        v_peso_cabo := v_comp_cabo * v_peso_por_comp_cabo;
    END IF;

    SELECT COALESCE(SUM(COALESCE(peso_atribuido, 0) * COALESCE(qtd, 0)), 0)
    INTO v_peso_equip
    FROM Plano_Equipamento
    WHERE cod_plano = p_cod_plano AND compoe_icamento = true;

    v_peso_total := (COALESCE(v_peso_carga, 0) * COALESCE(v_qtd_carga, 1)) + v_peso_cabo + v_peso_equip;
    RETURN ROUND((v_peso_total / v_momento_max) * 100, 2);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION trg_atualizar_data_modificacao()
RETURNS TRIGGER AS $$
BEGIN
    NEW.data_modificacao := CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_plano_data_modificacao ON Plano_Rigging;
CREATE TRIGGER trigger_plano_data_modificacao
BEFORE UPDATE ON Plano_Rigging
FOR EACH ROW
EXECUTE FUNCTION trg_atualizar_data_modificacao();

CREATE OR REPLACE FUNCTION trg_validar_status_concluido()
RETURNS TRIGGER AS $$
DECLARE
    v_limiar NUMERIC;
BEGIN
    IF NEW.status_plano = 'Concluído' THEN
        v_limiar := calcular_limiar_seguranca(NEW.cod_plano);
        IF v_limiar > 100.0 THEN
            RAISE EXCEPTION 'Não é permitido concluir um Plano de Rigging com Limiar de Segurança acima de 100%% (Limiar calculado: % %%)', v_limiar;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_validar_conclusao_plano ON Plano_Rigging;
CREATE CONSTRAINT TRIGGER trigger_validar_conclusao_plano
AFTER INSERT OR UPDATE ON Plano_Rigging
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW
EXECUTE FUNCTION trg_validar_status_concluido();

CREATE OR REPLACE FUNCTION trg_validar_resistencia_solo_plano()
RETURNS TRIGGER AS $$
DECLARE
    v_min NUMERIC;
    v_max NUMERIC;
BEGIN
    IF NEW.cod_tipo_solo IS NOT NULL AND NEW.resis_solo IS NOT NULL THEN
        SELECT resis_padrao_min, resis_padrao_max
        INTO v_min, v_max
        FROM Tipo_Solo
        WHERE cod_tipo_solo = NEW.cod_tipo_solo;

        IF FOUND AND (NEW.resis_solo < v_min OR NEW.resis_solo > v_max) THEN
            RAISE EXCEPTION 'A resistência empírica do solo (% kgf/cm²) deve estar dentro do intervalo permitido para o tipo de solo selecionado (% a % kgf/cm²).',
                NEW.resis_solo, v_min, v_max
                USING ERRCODE = '23514', CONSTRAINT = 'chk_plano_resis_solo_intervalo';
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_validar_resistencia_solo_plano ON Plano_Rigging;
CREATE TRIGGER trigger_validar_resistencia_solo_plano
BEFORE INSERT OR UPDATE ON Plano_Rigging
FOR EACH ROW
EXECUTE FUNCTION trg_validar_resistencia_solo_plano();

CREATE OR REPLACE FUNCTION trg_limitar_qtd_tipos_solo()
RETURNS TRIGGER AS $$
DECLARE
    v_qtd INT;
BEGIN
    SELECT COUNT(*) INTO v_qtd FROM Tipo_Solo WHERE (ativo = true OR ativo IS NULL);
    IF v_qtd >= 15 THEN
        RAISE EXCEPTION 'O limite máximo de 15 tipos de solo suportados pelo modelo do plano já foi atingido.'
            USING ERRCODE = '23514', CONSTRAINT = 'chk_tiposolo_limite_max';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_limitar_qtd_tipos_solo ON Tipo_Solo;
CREATE TRIGGER trigger_limitar_qtd_tipos_solo
BEFORE INSERT ON Tipo_Solo
FOR EACH ROW
EXECUTE FUNCTION trg_limitar_qtd_tipos_solo();
