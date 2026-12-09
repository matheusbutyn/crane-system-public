package com.cranesystem.crane.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.cranesystem.crane.utils.GerenciadorArquivosUtils;

public class InicializadorBD {

    /**
     * Cria o banco/tabelas e aplica migrações versionadas caso necessário.
     * @return false se o servidor PostgreSQL estiver inacessível (erro de conexão, SQLState 08xxx);
     *         true nos demais casos (inclusive outros erros, que apenas são registrados no log).
     */
    public static boolean inicializar() {
        try (Connection connMestre = DriverManager.getConnection(
                ConfiguracaoBanco.urlMestre(), ConfiguracaoBanco.usuario(), ConfiguracaoBanco.senha());
             Statement stmtMestre = connMestre.createStatement()) {

            String nomeBancoEscapado = ConfiguracaoBanco.nomeBanco().replace("'", "''");
            ResultSet rs = stmtMestre.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + nomeBancoEscapado + "'");

            if (!rs.next()) {
                System.out.println("Banco de dados não encontrado. Criando " + ConfiguracaoBanco.nomeBanco() + "...");
                stmtMestre.executeUpdate("CREATE DATABASE \"" + ConfiguracaoBanco.nomeBanco().replace("\"", "\"\"") + "\"");
            } else {
                System.out.println("Banco " + ConfiguracaoBanco.nomeBanco() + " já existe. Verificando migrações de schema...");
            }
        } catch (Exception e) {
            System.err.println("Erro ao checar/criar o banco de dados: " + e.getMessage());
            return !ehErroConexao(e);
        }

        try (Connection conn = CriacaoDeConexoes.obterConexao();
             Statement stmt = conn.createStatement()) {

            int qtdAplicadas = MigradorSchemaBD.aplicarMigracoesPendentes(conn);
            if (qtdAplicadas == 0) {
                System.out.println("Schema do banco já está na versão mais recente.");
            }

            executarCargaInicialSeNecessario(stmt);
            GerenciadorArquivosUtils.inicializarPastas();
        } catch (Exception e) {
            System.err.println("Erro ao inicializar banco de dados: " + e.getMessage());
            return !ehErroConexao(e);
        }
        return true;
    }

    private static void executarCargaInicialSeNecessario(Statement stmt) {
        try {
            boolean carregarTeste = GerenciadorArquivosUtils.deveCarregarDadosDeTeste();
            int qtdGuindastes = 0;
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Guindaste")) {
                if (rs.next()) {
                    qtdGuindastes = rs.getInt(1);
                }
            }
            int qtdEstados = 0;
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Estado")) {
                if (rs.next()) {
                    qtdEstados = rs.getInt(1);
                }
            }

            Path scriptPath = GerenciadorArquivosUtils.resolverArquivoAplicacao("scripts", "cargaDeTeste.sql");
            if (!Files.isRegularFile(scriptPath)) {
                return;
            }

            if (carregarTeste && qtdGuindastes == 0 && qtdEstados == 0) {
                System.out.println("Executando carga de dados de teste a partir de: " + scriptPath);
                String sqlCompleto = Files.readString(scriptPath, StandardCharsets.UTF_8);
                stmt.execute(sqlCompleto);
                System.out.println("Carga de dados de teste concluída com sucesso!");
            } else if (!carregarTeste && qtdEstados == 0) {
                System.out.println("Populando tabelas básicas de Estado e Cidade...");
                String sqlCompleto = Files.readString(scriptPath, StandardCharsets.UTF_8);
                int idxInicio = sqlCompleto.indexOf("INSERT INTO Estado (sigla, nome) VALUES");
                int idxFim = sqlCompleto.indexOf("INSERT INTO Executor", idxInicio);
                if (idxInicio >= 0 && idxFim > idxInicio) {
                    String sqlEstadosCidades = sqlCompleto.substring(idxInicio, idxFim);
                    stmt.execute(sqlEstadosCidades);
                    System.out.println("Estados e Cidades populados com sucesso!");
                }
            }
        } catch (Exception e) {
            System.err.println("Aviso ao executar carga inicial: " + e.getMessage());
        }
    }

    // SQLState da classe 08 = falha de conexão (servidor desligado, porta errada, firewall...)
    private static boolean ehErroConexao(Exception e) {
        return e instanceof SQLException sqlE
            && sqlE.getSQLState() != null
            && sqlE.getSQLState().startsWith("08");
    }
}
