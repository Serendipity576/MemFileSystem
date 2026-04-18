#!/usr/bin/env bash
set -u

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
OUT_DIR="$PROJECT_DIR/out"
TEST_DIR="$PROJECT_DIR/test"
INPUT_DIR="$TEST_DIR/input"
EXPECTED_DIR="$TEST_DIR/expected"
ACTUAL_DIR="$TEST_DIR/actual"
TOTAL=0
FAILED=0
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

mkdir -p "$ACTUAL_DIR"
find "$ACTUAL_DIR" -type f -name '*.out' -delete

while IFS= read -r input_file; do
    case_name="$(basename "${input_file%.in}")"
    expected_file="$EXPECTED_DIR/$case_name.out"
    actual_file="$ACTUAL_DIR/$case_name.out"
    expected_norm_file="$ACTUAL_DIR/$case_name.expected.norm"
    actual_norm_file="$ACTUAL_DIR/$case_name.actual.norm"

    TOTAL=$((TOTAL + 1))

    if [ ! -f "$expected_file" ]; then
        printf "${RED}[FAIL]${NC} %s\n" "$case_name"
        echo "missing expected file: $expected_file"
        FAILED=$((FAILED + 1))
        continue
    fi

    java -cp "$OUT_DIR" Main < "$input_file" > "$actual_file" 2>/dev/null

    # Normalize line endings, then compare content ignoring trailing newline style.
    tr -d '\r' < "$expected_file" > "$expected_norm_file"
    tr -d '\r' < "$actual_file" > "$actual_norm_file"

    expected_content="$(cat "$expected_norm_file")"
    actual_content="$(cat "$actual_norm_file")"

    if [ "$expected_content" = "$actual_content" ]; then
        printf "${GREEN}[PASS]${NC} %s\n" "$case_name"
        rm -f "$expected_norm_file" "$actual_norm_file"
    else
        printf "${RED}[FAIL]${NC} %s\n" "$case_name"
        FAILED=$((FAILED + 1))
        diff -u "$expected_norm_file" "$actual_norm_file" || true
    fi
done < <(find "$INPUT_DIR" -type f -name '*.in' | sort)

echo
echo "Passed $((TOTAL - FAILED))/$TOTAL tests."

if [ "$FAILED" -ne 0 ]; then
    exit 1
fi
