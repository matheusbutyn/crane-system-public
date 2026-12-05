#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

M2_REPO="${M2_REPO:-$HOME/.m2/repository}"
JAVAC_BIN="${JAVAC_BIN:-javac}"
JAVA_BIN="${JAVA_BIN:-java}"

"$SCRIPT_DIR/compile.sh"

mkdir -p target/test-classes

JARS="$(find "$M2_REPO" -name "*.jar" \
    ! -path "*/org/apache/maven/*" \
    ! -path "*/org/codehaus/plexus/*" \
    ! -path "*/org/sonatype/*" \
    ! -path "*/com/thoughtworks/*" \
    ! -path "*/commons-io/2.5/*" \
    | paste -sd ":" -)"

CP="target/classes:target/test-classes:${JARS}"

mapfile -t TEST_FILES < <(find src/test/java -name "*.java" | sort)

"$JAVAC_BIN" -encoding UTF-8 --release 21 -cp "$CP" -d target/test-classes "${TEST_FILES[@]}"

"$JAVA_BIN" --enable-native-access=ALL-UNNAMED -cp "$CP" org.junit.runner.JUnitCore \
    com.moove.crane.AppTest \
    com.moove.crane.config.ConfiguracaoBancoTest \
    com.moove.crane.config.MigradorSchemaBDTest \
    com.moove.crane.controller.CardTest \
    com.moove.crane.controller.DescricoesAdicionaisGuindasteTest \
    com.moove.crane.controller.TipoSoloEIdentificacaoTest \
    com.moove.crane.entity.AssinaturaResponsavelTest \
    com.moove.crane.services.BackupEPacoteAvulsoTest \
    com.moove.crane.services.GradeTabelaCargaServiceTest \
    com.moove.crane.services.LimiarConsistenciaBancoTest \
    com.moove.crane.services.MotorCalculoPlanoRiggingTest \
    com.moove.crane.services.RascunhoPlanoServiceTest \
    com.moove.crane.services.pdf.PlanoPdfMapperTest \
    com.moove.crane.state.SessaoPlanoIsolamentoTest \
    com.moove.crane.utils.ConversorNumericoUtilsTest \
    com.moove.crane.utils.FormatadorTextoUtilsTest
