#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

M2_REPO="${M2_REPO:-$HOME/.m2/repository}"
JAVAC_BIN="${JAVAC_BIN:-javac}"

if [[ ! -d "$M2_REPO" ]]; then
    echo "ERRO: Repositório Maven não encontrado em '$M2_REPO'." >&2
    exit 1
fi

mkdir -p target/classes

JARS="$(find "$M2_REPO" -name "*.jar" \
    ! -path "*/org/apache/maven/*" \
    ! -path "*/org/codehaus/plexus/*" \
    ! -path "*/org/sonatype/*" \
    ! -path "*/com/thoughtworks/*" \
    ! -path "*/commons-io/2.5/*" \
    | paste -sd ":" -)"

CP="target/classes:${JARS}"

mapfile -t JAVA_FILES < <(find src/main/java -name "*.java" | sort)

"$JAVAC_BIN" -encoding UTF-8 --release 21 -cp "$CP" -d target/classes "${JAVA_FILES[@]}"

if [[ -d src/main/resources ]]; then
    cp -rf src/main/resources/. target/classes/
fi

echo "COMPILATION SUCCESSFUL!"
