#!/bin/bash

# Executa os testes pessoais independentes em tests/personal_tests_independent.
set -u

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
TEST_DIR="$SCRIPT_DIR/personal_tests_independent"
PROJECT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

if [ ! -d "$TEST_DIR" ]; then
    echo "Erro: pasta de testes não encontrada: $TEST_DIR"
    exit 1
fi

total=0
correct=0
failures=()
start_time=$SECONDS

now_ns() {
    date +%s%N
}

echo "========================================"
echo "       A EXECUTAR TESTES PESSOAIS       "
echo "========================================"

for input_file in "$TEST_DIR"/*.in; do
    [ -e "$input_file" ] || continue

    test_name="$(basename "${input_file%.in}")"
    output_file="$TEST_DIR/$test_name.outhyp"
    expected_file="$TEST_DIR/$test_name.expect"
    import_file="$TEST_DIR/$test_name.import"
    test_started=$(now_ns)

    if [ -e "$import_file" ]; then
        java -cp "$PROJECT_DIR/po-uilib.jar:$PROJECT_DIR/obj" \
            -Dimport="$import_file" \
            -Din="$input_file" \
            -DwriteInput=true \
            -Dout="$output_file" \
            erp.app.App
    else
        java -cp "$PROJECT_DIR/po-uilib.jar:$PROJECT_DIR/obj" \
            -Din="$input_file" \
            -DwriteInput=true \
            -Dout="$output_file" \
            erp.app.App
    fi

    test_finished=$(now_ns)
    test_elapsed_ms=$(( (test_finished - test_started) / 1000000 ))

    test_ok=1
    diff_file="$TEST_DIR/$test_name.diff"
    : > "$diff_file"
    while IFS= read -r expectation || [ -n "$expectation" ]; do
        [ -n "$expectation" ] || continue
        marker="${expectation:0:1}"
        pattern="${expectation:1}"
        if [ "$marker" = "+" ]; then
            if ! grep -Fq -- "$pattern" "$output_file"; then
                test_ok=0
                printf '+ MISSING: %s\n' "$pattern" >> "$diff_file"
            fi
        elif [ "$marker" = "-" ]; then
            if grep -Fq -- "$pattern" "$output_file"; then
                test_ok=0
                printf -- '- UNEXPECTED: %s\n' "$pattern" >> "$diff_file"
            fi
        elif [ "$marker" = "@" ] && [[ "$expectation" == @ORDER:* ]]; then
            order="${expectation#@ORDER:}"
            first="${order%%<<<*}"
            second="${order#*<<<}"
            first_line=$(grep -n -F -- "$first" "$output_file" | head -n 1 | cut -d: -f1)
            second_line=$(grep -n -F -- "$second" "$output_file" | head -n 1 | cut -d: -f1)
            if [ -z "$first_line" ] || [ -z "$second_line" ] || [ "$first_line" -ge "$second_line" ]; then
                test_ok=0
                printf '@ ORDER FAILED: %s before %s\n' "$first" "$second" >> "$diff_file"
            fi
        fi
    done < "$expected_file"

    if [ "$test_ok" -eq 1 ]; then
        echo "  PASS  $test_name (${test_elapsed_ms} ms)"
        correct=$((correct + 1))
        rm -f "$diff_file"
    else
        echo "  FAIL  $test_name (${test_elapsed_ms} ms)"
        failures+=("$test_name")
        cp "$output_file" "/private/tmp/erplatform-$test_name.outhyp"
    fi
    rm -f "$output_file"
    total=$((total + 1))
done

# Remove only artefacts created by these tests.
rm -f "$TEST_DIR"/personal-save-*.dat "$TEST_DIR"/saved*

failed=$((total - correct))
elapsed=$((SECONDS - start_time))
if [ "$total" -gt 0 ]; then
    percentage=$((100 * correct / total))
else
    percentage=0
fi

echo "========================================"
echo "Resumo:"
echo "  Testes executados : $total"
echo "  Passaram          : $correct"
echo "  Falharam          : $failed"
echo "  Taxa de sucesso   : $percentage%"
echo "  Tempo total       : ${elapsed}s"
echo "========================================"

if [ "$failed" -gt 0 ]; then
    echo "Testes com falhas:"
    for test_name in "${failures[@]}"; do
        echo "  - $test_name"
    done
    exit 1
fi
