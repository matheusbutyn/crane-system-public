package com.cranesystem.crane.utils;

import java.sql.SQLException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import com.cranesystem.crane.controller.alerta.AlertaGenericoController.AlertaGenericoDados;

/**
 * Converte erros de restrição de integridade do PostgreSQL (SQLState classe 23)
 * e exceções levantadas por triggers (P0001) em mensagens amigáveis e individuais para o usuário.
 */
public final class TradutorErrosBD {

    private TradutorErrosBD() {}

    // mensagens específicas por nome de restrição (CHECK e UNIQUE)
    private static final Map<String, String> MENSAGENS_RESTRICOES = Map.ofEntries(
        // ==================== CHECK: Executor ====================
        Map.entry("chk_executor_cnpj",
            "O CNPJ da empresa executora deve conter 14 dígitos (sem pontuação) ou 18 caracteres (com pontuação)."),

        // ==================== CHECK: Guindaste ====================
        Map.entry("chk_guindaste_peso",
            "O peso do guindaste deve ser maior que zero."),
        Map.entry("chk_guindaste_capac_max",
            "A capacidade máxima do guindaste deve ser maior que zero."),
        Map.entry("chk_guindaste_cp_total",
            "O contrapeso total do guindaste não pode ser negativo."),
        Map.entry("chk_guindaste_lanca_max",
            "O comprimento máximo da lança do guindaste deve ser maior que zero."),
        Map.entry("chk_guindaste_jib_max",
            "O comprimento máximo do JIB do guindaste não pode ser negativo."),
        Map.entry("chk_guindaste_altura_capac_max",
            "A altura na capacidade máxima do guindaste deve ser maior que zero."),
        Map.entry("chk_guindaste_sapata_long",
            "A medida longitudinal da sapata do guindaste deve ser maior que zero."),
        Map.entry("chk_guindaste_sapata_later",
            "A medida lateral da sapata do guindaste deve ser maior que zero."),
        Map.entry("chk_guindaste_raio_min",
            "O raio mínimo do guindaste não pode ser negativo."),
        Map.entry("chk_guindaste_raio_max",
            "O raio máximo do guindaste não pode ser negativo."),
        Map.entry("chk_guindaste_raios_intervalo",
            "O raio máximo do guindaste deve ser maior ou igual ao raio mínimo."),

        // ==================== CHECK: Tipo_Solo ====================
        Map.entry("chk_tiposolo_resis_min",
            "A resistência padrão mínima do tipo de solo deve ser maior que zero."),
        Map.entry("chk_tiposolo_resis_intervalo",
            "A resistência padrão máxima do tipo de solo deve ser maior ou igual à resistência mínima."),
        Map.entry("chk_tiposolo_limite_max",
            "O limite máximo de 15 tipos de solo suportados pelo modelo do plano já foi atingido."),

        // ==================== CHECK: Configuracao_Plano ====================
        Map.entry("chk_config_momento",
            "O momento máximo da configuração do plano deve ser maior que zero."),
        Map.entry("chk_config_comp_lanca",
            "O comprimento da lança na configuração do plano deve ser maior que zero."),
        Map.entry("chk_config_lanca_ang_min",
            "O ângulo mínimo da lança deve ser maior que 0°."),
        Map.entry("chk_config_lanca_ang_max",
            "O ângulo máximo da lança não pode ultrapassar 85°."),
        Map.entry("chk_config_lanca_ang_intervalo",
            "O ângulo mínimo da lança deve ser menor ou igual ao ângulo máximo."),
        Map.entry("chk_config_comp_jib",
            "O comprimento do JIB na configuração do plano não pode ser negativo."),
        Map.entry("chk_config_offset_jib",
            "O offset do JIB na configuração do plano não pode ser negativo."),
        Map.entry("chk_config_raio_op_max",
            "O raio máximo de operação deve ser maior que zero."),
        Map.entry("chk_config_vento_max",
            "A velocidade máxima do vento não pode ser negativa."),
        Map.entry("chk_config_qtd_sapatas",
            "A quantidade de sapatas na configuração do plano deve ser maior que zero."),
        Map.entry("chk_config_sapatas_longit",
            "A medida longitudinal das sapatas na configuração do plano deve ser maior que zero."),
        Map.entry("chk_config_sapatas_lateral",
            "A medida lateral das sapatas na configuração do plano deve ser maior que zero."),

        // ==================== CHECK: Plano_Rigging ====================
        Map.entry("chk_plano_peso_carga",
            "O peso da carga deve ser maior que zero."),
        Map.entry("chk_plano_qtd_carga",
            "A quantidade de cargas deve ser de no mínimo 1."),
        Map.entry("chk_plano_qtd_pts_pega",
            "A quantidade de pontos de pega deve ser de no mínimo 1."),
        Map.entry("chk_plano_resis_solo",
            "A resistência do solo no plano deve ser maior que zero."),
        Map.entry("chk_plano_resis_solo_intervalo",
            "A resistência empírica do solo deve estar entre a resistência mínima e máxima do tipo de solo selecionado."),
        Map.entry("chk_plano_revisao_int",
            "O número da revisão interna não pode ser negativo."),
        Map.entry("chk_plano_revisao_ext",
            "O número da revisão externa não pode ser negativo."),
        Map.entry("chk_plano_datas",
            "A data de modificação não pode ser anterior à data de abertura do plano."),
        Map.entry("chk_plano_pernas_cabo",
            "A quantidade de pernas de cabo deve ser de no mínimo 1."),
        Map.entry("chk_plano_diam_cabo",
            "O diâmetro do cabo deve ser maior que zero."),
        Map.entry("chk_plano_comp_cabo",
            "O comprimento do cabo deve ser maior que zero."),
        Map.entry("chk_plano_peso_por_comp_cabo",
            "O peso por metro do cabo deve ser maior que zero."),
        Map.entry("chk_plano_comp_eslinga",
            "O comprimento da eslinga deve ser maior que zero."),
        Map.entry("chk_plano_cateto_b_positivo",
            "O valor do cateto adjacente B não pode ser negativo."),
        Map.entry("chk_plano_cateto_b_eslinga",
            "O comprimento da eslinga deve ser maior ou igual ao cateto adjacente B."),
        Map.entry("chk_plano_cateto_c_positivo",
            "O valor do cateto adjacente C não pode ser negativo."),
        Map.entry("chk_plano_cateto_c_eslinga",
            "O comprimento da eslinga deve ser maior ou igual ao cateto adjacente C."),
        Map.entry("chk_plano_raio_eslinga",
            "O raio da eslinga não pode ser negativo."),

        // ==================== CHECK: Equipamento e Plano_Equipamento ====================
        Map.entry("chk_equip_peso",
            "O peso do equipamento não pode ser negativo."),
        Map.entry("chk_planoeq_qtd",
            "A quantidade do equipamento no plano deve ser de no mínimo 1."),
        Map.entry("chk_planoeq_peso_atribuido",
            "O peso atribuído ao equipamento no plano não pode ser negativo."),

        // ==================== UNIQUE ====================
        Map.entry("estado_pkey",
            "Já existe um estado cadastrado com esta sigla."),
        Map.entry("estado_nome_key",
            "Já existe um estado cadastrado com este nome."),
        Map.entry("unique_cidade_em_estado",
            "Esta cidade já está cadastrada neste estado."),
        Map.entry("solicitante_nome_key",
            "Já existe uma empresa solicitante cadastrada com este nome."),
        Map.entry("executor_razao_social_key",
            "Já existe uma empresa executora cadastrada com esta razão social."),
        Map.entry("executor_cnpj_key",
            "Já existe uma empresa executora cadastrada com este CNPJ."),
        Map.entry("fabricante_nome_key",
            "Já existe um fabricante cadastrado com este nome."),
        Map.entry("uq_plano_sigla_plano",
            "Já existe um plano cadastrado com esta sigla e este mesmo número de revisão (interna/externa). Informe outra sigla ou incremente a revisão."),
        Map.entry("unique_dados_guindaste",
            "Já existe um guindaste cadastrado com exatamente os mesmos dados."),
        Map.entry("rigger_registro_key",
            "Já existe um rigger cadastrado com este número de registro."),
        Map.entry("engenheiro_registro_key",
            "Já existe um engenheiro cadastrado com este número de registro."),
        Map.entry("tipo_solo_descricao_key",
            "Já existe um tipo de solo cadastrado com esta descrição."),
        Map.entry("tipo_equipamento_descricao_key",
            "Já existe um tipo de equipamento cadastrado com esta descrição."),
        Map.entry("uq_descricao_peso",
            "Já existe um equipamento deste tipo com a mesma descrição e peso."),
        Map.entry("guindaste_equipamento_pkey",
            "Este equipamento já está vinculado a este guindaste.")
    );

    // mensagens de chave estrangeira quando o registro ainda está em uso (exclusão/alteração bloqueada)
    private static final Map<String, String> MENSAGENS_FK_EM_USO = Map.ofEntries(
        Map.entry("fk_cidade_estado",
            "Este estado não pode ser excluído porque possui cidades vinculadas."),
        Map.entry("fk_executor_cidade",
            "Esta cidade não pode ser excluída porque está vinculada a uma ou mais empresas executoras."),
        Map.entry("fk_guindaste_fabricante",
            "Este fabricante não pode ser excluído porque possui guindastes vinculados."),
        Map.entry("fk_plano_solicitante",
            "Esta empresa solicitante não pode ser excluída porque está vinculada a um ou mais Planos de Rigging."),
        Map.entry("fk_plano_executor",
            "Esta empresa executora não pode ser excluída porque está vinculada a um ou mais Planos de Rigging."),
        Map.entry("fk_plano_guindaste",
            "Este guindaste não pode ser excluído porque está vinculado a um ou mais Planos de Rigging."),
        Map.entry("fk_plano_rigger",
            "Este rigger não pode ser excluído porque está vinculado a um ou mais Planos de Rigging."),
        Map.entry("fk_plano_engenheiro",
            "Este engenheiro não pode ser excluído porque está vinculado a um ou mais Planos de Rigging."),
        Map.entry("fk_plano_configuracao",
            "Esta configuração não pode ser excluída porque está vinculada a um Plano de Rigging."),
        Map.entry("fk_plano_tiposolo",
            "Este tipo de solo não pode ser excluído porque está vinculado a um ou mais Planos de Rigging."),
        Map.entry("fk_equip_tipoeq",
            "Este tipo de equipamento não pode ser excluído porque possui equipamentos vinculados."),
        Map.entry("fk_planoeq_equip",
            "Este equipamento não pode ser excluído porque está sendo utilizado em um ou mais Planos de Rigging."),
        Map.entry("guindaste_equipamento_cod_guind_fkey",
            "Este guindaste não pode ser excluído porque possui equipamentos vinculados."),
        Map.entry("guindaste_equipamento_cod_equip_fkey",
            "Este equipamento não pode ser excluído porque está vinculado a um ou mais guindastes.")
    );

    // mensagens de chave estrangeira quando a referência informada não existe no banco (inserção/atualização)
    private static final Map<String, String> MENSAGENS_FK_REFERENCIA_INVALIDA = Map.ofEntries(
        Map.entry("fk_cidade_estado",
            "O estado selecionado para a cidade não foi encontrado no banco de dados."),
        Map.entry("fk_executor_cidade",
            "A cidade selecionada para a empresa executora não foi encontrada no banco de dados."),
        Map.entry("fk_guindaste_fabricante",
            "O fabricante selecionado para o guindaste não foi encontrado no banco de dados."),
        Map.entry("fk_plano_solicitante",
            "A empresa solicitante selecionada no plano não existe mais no banco de dados."),
        Map.entry("fk_plano_executor",
            "A empresa executora selecionada no plano não existe mais no banco de dados."),
        Map.entry("fk_plano_guindaste",
            "O guindaste selecionado no plano não existe mais no banco de dados."),
        Map.entry("fk_plano_rigger",
            "O rigger selecionado no plano não existe mais no banco de dados."),
        Map.entry("fk_plano_engenheiro",
            "O engenheiro selecionado no plano não existe mais no banco de dados."),
        Map.entry("fk_plano_configuracao",
            "A configuração vinculada ao plano não foi encontrada no banco de dados."),
        Map.entry("fk_plano_tiposolo",
            "O tipo de solo selecionado no plano não existe mais no banco de dados."),
        Map.entry("fk_tabcarga_guindaste",
            "O guindaste referente à tabela de carga não foi encontrado no banco de dados."),
        Map.entry("fk_imagplano_plano",
            "O Plano de Rigging referente à imagem não foi encontrado no banco de dados."),
        Map.entry("fk_equip_tipoeq",
            "O tipo de equipamento selecionado não foi encontrado no banco de dados."),
        Map.entry("fk_planoeq_plano",
            "O Plano de Rigging referente aos equipamentos não foi encontrado no banco de dados."),
        Map.entry("fk_planoeq_equip",
            "Um dos equipamentos selecionados no plano não existe mais no banco de dados."),
        Map.entry("guindaste_equipamento_cod_guind_fkey",
            "O guindaste informado para vínculo de equipamento não foi encontrado no banco de dados."),
        Map.entry("guindaste_equipamento_cod_equip_fkey",
            "Um dos equipamentos selecionados para o guindaste não existe mais no banco de dados.")
    );

    // nomes amigáveis de tabelas
    private static final Map<String, String> NOMES_TABELAS = Map.ofEntries(
        Map.entry("estado", "Estado"),
        Map.entry("cidade", "Cidade"),
        Map.entry("solicitante", "Empresa Solicitante"),
        Map.entry("executor", "Empresa Executora"),
        Map.entry("fabricante", "Fabricante"),
        Map.entry("guindaste", "Guindaste"),
        Map.entry("rigger", "Rigger"),
        Map.entry("engenheiro", "Engenheiro"),
        Map.entry("tipo_solo", "Tipo de Solo"),
        Map.entry("configuracao_plano", "Configuração do Plano"),
        Map.entry("plano_rigging", "Plano de Rigging"),
        Map.entry("tabela_carga", "Tabela de Carga"),
        Map.entry("imagem_plano", "Imagem do Plano"),
        Map.entry("tipo_equipamento", "Tipo de Equipamento"),
        Map.entry("equipamento", "Equipamento"),
        Map.entry("plano_equipamento", "Equipamento do Plano"),
        Map.entry("guindaste_equipamento", "Equipamento do Guindaste")
    );

    // nomes amigáveis de colunas (as demais são exibidas com "_" trocado por espaço)
    private static final Map<String, String> NOMES_COLUNAS = Map.ofEntries(
        Map.entry("nome", "Nome"),
        Map.entry("cnpj", "CNPJ"),
        Map.entry("razao_social", "Razão Social"),
        Map.entry("endereco", "Endereço"),
        Map.entry("registro", "Registro"),
        Map.entry("descricao", "Descrição"),
        Map.entry("desc_adic", "Descrição Adicional"),
        Map.entry("email", "E-mail"),
        Map.entry("fone", "Telefone"),
        Map.entry("site", "Site"),
        Map.entry("modelo", "Modelo"),
        Map.entry("sigla", "Sigla"),
        Map.entry("peso", "Peso"),
        Map.entry("capac_max", "Capacidade Máxima"),
        Map.entry("cp_total", "Contrapeso Total"),
        Map.entry("lanca_max", "Lança Máxima"),
        Map.entry("jib_max", "JIB Máximo"),
        Map.entry("altura_capac_max", "Altura na Capacidade Máxima"),
        Map.entry("raio_min", "Raio Mínimo"),
        Map.entry("raio_max", "Raio Máximo"),
        Map.entry("sapata_long", "Sapata Longitudinal"),
        Map.entry("sapata_later", "Sapata Lateral"),
        Map.entry("resis_padrao_min", "Resistência Padrão Mínima"),
        Map.entry("resis_padrao_max", "Resistência Padrão Máxima"),
        Map.entry("momento_max", "Momento Máximo"),
        Map.entry("comp_lanca", "Comprimento da Lança"),
        Map.entry("lanca_angulo_min", "Ângulo Mínimo da Lança"),
        Map.entry("lanca_angulo_max", "Ângulo Máximo da Lança"),
        Map.entry("comp_jib", "Comprimento do JIB"),
        Map.entry("offset_jib", "Offset do JIB"),
        Map.entry("raio_op_max", "Raio Máximo de Operação"),
        Map.entry("desc_cabo", "Descrição do Cabo"),
        Map.entry("comp_cabo", "Comprimento do Cabo"),
        Map.entry("peso_por_comp_cabo", "Peso por Metro do Cabo"),
        Map.entry("pernas_cabo", "Pernas de Cabo"),
        Map.entry("diam_cabo", "Diâmetro do Cabo"),
        Map.entry("tambor", "Tambor"),
        Map.entry("vento_max", "Vento Máximo"),
        Map.entry("giro_quad_ini", "Quadrante Inicial de Giro"),
        Map.entry("giro_quad_fin", "Quadrante Final de Giro"),
        Map.entry("qtd_sapatas", "Quantidade de Sapatas"),
        Map.entry("abertura_sapatas", "Abertura das Sapatas"),
        Map.entry("sapatas_med_longit", "Medida Longitudinal das Sapatas"),
        Map.entry("sapatas_med_lateral", "Medida Lateral das Sapatas"),
        Map.entry("sigla_plano", "Sigla do Plano"),
        Map.entry("sigla_form", "Sigla do Formulário"),
        Map.entry("desc_objeto", "Descrição do Objeto"),
        Map.entry("desc_marg_objeto", "Descrição da Margem do Objeto"),
        Map.entry("desc_carga", "Descrição da Carga"),
        Map.entry("qtd_carga", "Quantidade de Cargas"),
        Map.entry("peso_carga", "Peso da Carga"),
        Map.entry("comp_eslinga", "Comprimento da Eslinga"),
        Map.entry("cateto_adj_b", "Cateto Adjacente B"),
        Map.entry("cateto_adj_c", "Cateto Adjacente C"),
        Map.entry("raio_eslinga", "Raio da Eslinga"),
        Map.entry("qtd_pts_pega", "Quantidade de Pontos de Pega"),
        Map.entry("local", "Local"),
        Map.entry("resis_solo", "Resistência do Solo"),
        Map.entry("qtd", "Quantidade"),
        Map.entry("peso_atribuido", "Peso Atribuído")
    );

    // captura o(s) campo(s) do detalhe: "Key (cnpj)=(...)" ou "Chave (cnpj)=(...)"
    private static final Pattern PADRAO_CHAVE = Pattern.compile("\\((.+?)\\)=");

    /** Indica se o erro é tratado por este tradutor. */
    public static boolean ehErroTratavel(String sqlState) {
        return sqlState != null && (sqlState.startsWith("23") || sqlState.equals("P0001"));
    }

    /** Retorna os dados do alerta personalizado, ou null se o erro não for de integridade. */
    public static AlertaGenericoDados traduzir(SQLException e) {
        if (e == null || !ehErroTratavel(e.getSQLState())) {
            return null;
        }

        // em executeBatch() o erro real (com nome da restrição) vem encadeado em getNextException()
        ServerErrorMessage servidor = extrairMensagemServidor(e);
        String restricao = servidor != null && servidor.getConstraint() != null
            ? servidor.getConstraint().toLowerCase() : null;
        String tabela    = servidor != null ? servidor.getTable() : null;
        String coluna    = servidor != null ? servidor.getColumn() : null;
        String detalhe   = servidor != null ? servidor.getDetail() : null;

        // mensagem específica cadastrada para a restrição tem prioridade
        String especifica = restricao != null ? MENSAGENS_RESTRICOES.get(restricao) : null;

        switch (e.getSQLState()) {
            case "23505": // unique_violation
                return alerta("Registro duplicado!", especifica != null ? especifica
                    : "Já existe um cadastro em " + nomeTabela(tabela) + " com o mesmo valor em: "
                        + camposDoDetalhe(detalhe) + ".");

            case "23503": // foreign_key_violation
                if (detalhe != null && detalhe.toLowerCase().contains("referenc")) {
                    // tentativa de excluir/alterar um registro que ainda é usado por outro
                    String msgEmUso = restricao != null ? MENSAGENS_FK_EM_USO.get(restricao) : null;
                    return alerta("Registro em uso!", msgEmUso != null ? msgEmUso
                        : "Este registro não pode ser excluído ou alterado porque está sendo utilizado em: "
                            + nomeTabela(tabela) + ".");
                }
                String msgRefInvalida = restricao != null ? MENSAGENS_FK_REFERENCIA_INVALIDA.get(restricao) : null;
                return alerta("Referência inválida!", msgRefInvalida != null ? msgRefInvalida
                    : "O item selecionado em " + camposDoDetalhe(detalhe)
                        + " não existe mais. Atualize a tela e selecione novamente.");

            case "23502": // not_null_violation
                return alerta("Campo obrigatório!",
                    "O campo \"" + nomeColuna(coluna) + "\" de " + nomeTabela(tabela) + " deve ser preenchido.");

            case "23514": // check_violation
                return alerta("Dados inválidos!", especifica != null ? especifica
                    : "Um ou mais valores informados em " + nomeTabela(tabela) + " são inválidos.");

            case "P0001": // RAISE EXCEPTION em trigger/função (mensagem já escrita para o usuário)
                return alerta("Operação não permitida!",
                    servidor != null && servidor.getMessage() != null ? servidor.getMessage() : e.getMessage());

            default: // demais violações da classe 23
                return alerta("Violação de integridade!", especifica != null ? especifica
                    : "A operação viola uma regra do banco de dados.");
        }
    }

    /** Extrai o nome da constraint violada (em minúsculas) ou "p0001" para erro de trigger. */
    public static String extrairIdentificadorRestricao(Throwable erro) {
        if (!(erro instanceof SQLException sqlE)) {
            return null;
        }
        ServerErrorMessage servidor = extrairMensagemServidor(sqlE);
        if (servidor != null && servidor.getConstraint() != null) {
            return servidor.getConstraint().toLowerCase();
        }
        if ("P0001".equals(sqlE.getSQLState())) {
            return "p0001";
        }
        return null;
    }

    private static ServerErrorMessage extrairMensagemServidor(SQLException e) {
        for (SQLException atual = e; atual != null; atual = atual.getNextException()) {
            if (atual instanceof PSQLException psql && psql.getServerErrorMessage() != null) {
                return psql.getServerErrorMessage();
            }
            if (atual.getCause() instanceof PSQLException causa && causa.getServerErrorMessage() != null) {
                return causa.getServerErrorMessage();
            }
        }
        return null;
    }

    private static AlertaGenericoDados alerta(String cabecalho, String descricao) {
        return new AlertaGenericoDados("ERRO", cabecalho, descricao);
    }

    private static String nomeTabela(String tabela) {
        if (tabela == null) return "outro cadastro";
        return NOMES_TABELAS.getOrDefault(tabela.toLowerCase(), tabela.replace('_', ' '));
    }

    private static String nomeColuna(String coluna) {
        if (coluna == null) return "?";
        return NOMES_COLUNAS.getOrDefault(coluna.toLowerCase(), coluna.replace('_', ' '));
    }

    private static String camposDoDetalhe(String detalhe) {
        if (detalhe == null) return "campo informado";
        Matcher m = PADRAO_CHAVE.matcher(detalhe);
        if (!m.find()) return "campo informado";
        StringBuilder sb = new StringBuilder();
        for (String campo : m.group(1).split(",")) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(nomeColuna(campo.trim()));
        }
        return sb.toString();
    }
}
