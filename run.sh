#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

M2_REPO="${M2_REPO:-$HOME/.m2/repository}"
JAVA_BIN="${JAVA_BIN:-java}"

if [[ ! -d target/classes ]] || [[ -z "$(ls -A target/classes 2>/dev/null)" ]]; then
    "$SCRIPT_DIR/compile.sh"
fi

JARS="$(find "$M2_REPO" -name "*.jar" \
    ! -path "*/org/apache/maven/*" \
    ! -path "*/org/codehaus/plexus/*" \
    ! -path "*/org/sonatype/*" \
    ! -path "*/com/thoughtworks/*" \
    ! -path "*/commons-io/2.5/*" \
    ! -path "*/junit/*" \
    ! -path "*/org/hamcrest/*" \
    | paste -sd ":" -)"

CP="target/classes:${JARS}"

exec "$JAVA_BIN" --enable-native-access=ALL-UNNAMED -cp "$CP" com.cranesystem.crane.Launcher "$@"
