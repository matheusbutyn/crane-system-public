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
    com.cranesystem.crane.AppTest \
    com.cranesystem.crane.config.ConfiguracaoBancoTest \
    com.cranesystem.crane.config.MigradorSchemaBDTest \
    com.cranesystem.crane.controller.CardTest \
    com.cranesystem.crane.controller.DescricoesAdicionaisGuindasteTest \
    com.cranesystem.crane.controller.TipoSoloEIdentificacaoTest \
    com.cranesystem.crane.entity.AssinaturaResponsavelTest \
    com.cranesystem.crane.services.BackupEPacoteAvulsoTest \
    com.cranesystem.crane.services.GradeTabelaCargaServiceTest \
    com.cranesystem.crane.services.LimiarConsistenciaBancoTest \
    com.cranesystem.crane.services.MotorCalculoPlanoRiggingTest \
    com.cranesystem.crane.services.RascunhoPlanoServiceTest \
    com.cranesystem.crane.services.pdf.PlanoPdfMapperTest \
    com.cranesystem.crane.state.SessaoPlanoIsolamentoTest \
    com.cranesystem.crane.utils.ConversorNumericoUtilsTest \
    com.cranesystem.crane.utils.FormatadorTextoUtilsTest
