package com.cranesystem.crane.config;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gerenciador de conexões com Pool leve e nativo em Java puro (zero dependências externas).
 * Reutiliza conexões ativas com verificação de integridade antes da entrega e sanitização
 * de estado (autoCommit e warnings) no fechamento de cada transação.
 */
public class CriacaoDeConexoes {
    private static final int MAX_POOL_SIZE = 10;
    private static final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(MAX_POOL_SIZE);
    private static final AtomicInteger conexoesCriadas = new AtomicInteger(0);
    private static volatile boolean encerrando = false;

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(CriacaoDeConexoes::fecharPool, "Crane-PoolShutdown"));
    }

    private CriacaoDeConexoes() {} // para impedir que seja instanciado

    public static Connection obterConexao() throws SQLException {
        if (encerrando) {
            throw new SQLException("O pool de conexões já foi encerrado.");
        }

        Connection fisica = null;

        while (fisica == null) {
            Connection candidata = pool.poll();
            if (candidata != null) {
                try {
                    if (!candidata.isClosed() && candidata.isValid(1)) {
                        fisica = candidata;
                    } else {
                        descartarConexaoFisica(candidata);
                    }
                } catch (SQLException e) {
                    descartarConexaoFisica(candidata);
                }
            } else {
                if (conexoesCriadas.get() < MAX_POOL_SIZE) {
                    fisica = criarConexaoFisica();
                } else {
                    try {
                        candidata = pool.poll(5, TimeUnit.SECONDS);
                        if (candidata != null) {
                            if (!candidata.isClosed() && candidata.isValid(1)) {
                                fisica = candidata;
                            } else {
                                descartarConexaoFisica(candidata);
                            }
                        } else {
                            // Timeout esgotado: cria uma conexão sob demanda
                            fisica = criarConexaoFisica();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new SQLException("Interrupção enquanto aguardava conexão do pool.", e);
                    }
                }
            }
        }

        return envolverConexao(fisica);
    }

    private static Connection criarConexaoFisica() throws SQLException {
        try {
            Connection c = DriverManager.getConnection(ConfiguracaoBanco.urlBanco(), ConfiguracaoBanco.usuario(), ConfiguracaoBanco.senha());
            conexoesCriadas.incrementAndGet();
            return c;
        } catch (SQLException e) {
            System.err.println("CRÍTICO: Falha ao conectar com o Banco de Dados!");
            System.err.println("Motivo: " + e.getMessage());
            throw e;
        }
    }

    private static void descartarConexaoFisica(Connection c) {
        try {
            if (c != null && !c.isClosed()) {
                c.close();
            }
        } catch (SQLException ignored) {
        } finally {
            conexoesCriadas.decrementAndGet();
        }
    }

    private static Connection envolverConexao(Connection fisica) {
        return (Connection) Proxy.newProxyInstance(
            Connection.class.getClassLoader(),
            new Class<?>[]{Connection.class},
            new InvocationHandler() {
                private boolean fechada = false;

                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    String nomeMetodo = method.getName();

                    if ("close".equals(nomeMetodo)) {
                        if (!fechada) {
                            fechada = true;
                            devolverAoPool(fisica);
                        }
                        return null;
                    }

                    if ("isClosed".equals(nomeMetodo)) {
                        return fechada || fisica.isClosed();
                    }

                    if (fechada) {
                        throw new SQLException("Esta conexão já foi fechada.");
                    }

                    try {
                        return method.invoke(fisica, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
            }
        );
    }

    private static void devolverAoPool(Connection fisica) {
        if (encerrando) {
            descartarConexaoFisica(fisica);
            return;
        }

        try {
            if (fisica.isClosed()) {
                descartarConexaoFisica(fisica);
                return;
            }

            if (!fisica.getAutoCommit()) {
                try {
                    fisica.rollback();
                } catch (SQLException ignored) {}
                fisica.setAutoCommit(true);
            }
            fisica.clearWarnings();

            if (!pool.offer(fisica)) {
                descartarConexaoFisica(fisica);
            }
        } catch (SQLException e) {
            descartarConexaoFisica(fisica);
        }
    }

    public static synchronized void fecharPool() {
        encerrando = true;
        Connection c;
        while ((c = pool.poll()) != null) {
            try {
                if (!c.isClosed()) {
                    c.close();
                }
            } catch (SQLException ignored) {}
            conexoesCriadas.decrementAndGet();
        }
    }
}
