package com.cranesystem.crane.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeNotNull;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import com.cranesystem.crane.config.ConfiguracaoBanco;
import com.cranesystem.crane.entity.PlanoEquipamentoEntity;
import com.cranesystem.crane.entity.PlanoRiggingEntity;

/**
 * Garante que a função SQL calcular_limiar_seguranca e o MotorCalculoPlanoRigging
 * (usado na tela e no PDF) retornam o mesmo limiar para todos os planos do banco.
 * É ignorado automaticamente quando o banco não está disponível.
 */
public class LimiarConsistenciaBancoTest {

    private static Connection conectar() {
        try {
            return DriverManager.getConnection(ConfiguracaoBanco.urlBanco(), ConfiguracaoBanco.usuario(), ConfiguracaoBanco.senha());
        } catch (Exception e) {
            return null;
        }
    }

    @Test
    public void limiarDoBancoIgualAoDoMotorParaTodosOsPlanos() throws Exception {
        Connection conn = conectar();
        assumeNotNull(conn);
        try (conn; Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(
                "SELECT p.cod_plano, p.peso_carga, p.qtd_carga, p.desc_cabo, p.comp_cabo, p.peso_por_comp_cabo, "
                + "p.pernas_cabo, p.diam_cabo, c.momento_max, calcular_limiar_seguranca(p.cod_plano) AS limiar_sql "
                + "FROM Plano_Rigging p LEFT JOIN Configuracao_Plano c ON p.cod_config = c.cod_config");
            while (rs.next()) {
                int cod = rs.getInt("cod_plano");
                Double momento = (Double) (rs.getObject("momento_max") == null ? null : rs.getDouble("momento_max"));
                if (momento == null || momento <= 0) continue;

                PlanoRiggingEntity plano = new PlanoRiggingEntity();
                plano.setPesoCarga(rs.getDouble("peso_carga"));
                plano.setQtdCarga(rs.getInt("qtd_carga"));
                plano.setDescCabo(rs.getString("desc_cabo"));
                plano.setCompCabo(rs.getObject("comp_cabo") == null ? null : rs.getDouble("comp_cabo"));
                plano.setPesoPorCompCabo(rs.getObject("peso_por_comp_cabo") == null ? null : rs.getDouble("peso_por_comp_cabo"));
                plano.setPernasCabo(rs.getObject("pernas_cabo") == null ? null : rs.getInt("pernas_cabo"));
                plano.setDiamCabo(rs.getObject("diam_cabo") == null ? null : rs.getDouble("diam_cabo"));

                List<PlanoEquipamentoEntity> equips = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT qtd, peso_atribuido, compoe_icamento FROM Plano_Equipamento WHERE cod_plano = ?")) {
                    ps.setInt(1, cod);
                    ResultSet re = ps.executeQuery();
                    while (re.next()) {
                        PlanoEquipamentoEntity e = new PlanoEquipamentoEntity();
                        e.setQtd(re.getInt("qtd"));
                        e.setPesoAtribuido(re.getObject("peso_atribuido") == null ? null : re.getDouble("peso_atribuido"));
                        e.setCompoeIcamento(re.getBoolean("compoe_icamento"));
                        equips.add(e);
                    }
                }

                double java = MotorCalculoPlanoRigging.calcularLimiarDeSeguranca(equips, plano, momento);
                double sql = rs.getDouble("limiar_sql");
                // a função SQL arredonda para 2 casas; a diferença máxima admitida é meio centésimo
                assertEquals("Plano " + cod + ": limiar SQL x Java divergente", sql, java, 0.0051);
            }
        }
    }
}

