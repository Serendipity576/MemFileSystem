#!/usr/bin/env bash
set -u

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
OUT_DIR="$PROJECT_DIR/out"
TOTAL=0
FAILED=0
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

while IFS= read -r input_file; do
    expected_file="${input_file%.in}.out"
    case_name="${input_file#$PROJECT_DIR/test/}"
    actual_file="$(mktemp)"

    TOTAL=$((TOTAL + 1))

    if [ ! -f "$expected_file" ]; then
        printf "${RED}[FAIL]${NC} %s\n" "$case_name"
        echo "missing expected file: $expected_file"
        FAILED=$((FAILED + 1))
        rm -f "$actual_file"
        continue
    fi

    java -cp "$OUT_DIR" Main < "$input_file" > "$actual_file" 2>/dev/null

    if diff -q "$expected_file" "$actual_file" >/dev/null; then
        printf "${GREEN}[PASS]${NC} %s\n" "$case_name"
    else
        printf "${RED}[FAIL]${NC} %s\n" "$case_name"
        FAILED=$((FAILED + 1))
    fi

    rm -f "$actual_file"
done < <(find "$PROJECT_DIR/test" -type f -name '*.in' | sort)

echo
echo "Passed $((TOTAL - FAILED))/$TOTAL tests."

if [ "$FAILED" -ne 0 ]; then
    exit 1
fi
