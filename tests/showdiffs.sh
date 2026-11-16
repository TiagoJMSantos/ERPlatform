#!/bin/sh

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
TARGET_DIR="$SCRIPT_DIR/public"

if [ ! -d "$TARGET_DIR" ]; then
    echo "Erro: Pasta tests/public não encontrada."
    exit 1
fi

GREEN='\033[0;32m'; RED='\033[0;31m'; YELLOW='\033[1;33m'; CYAN='\033[0;36m'; BOLD='\033[1m'; NC='\033[0m'
diff_count=$(find "$TARGET_DIR" -maxdepth 1 -name '*.diff' -size +0c | wc -l | tr -d ' ')
if [ "$diff_count" -eq 0 ]; then
    printf '%b\n' "${GREEN}${BOLD}✔ Nenhuma diferença encontrada! Todos os testes estão limpos.${NC}"
    exit 0
fi

printf '%b\n' "${RED}${BOLD}========================================${NC}"
printf '%b\n' "${RED}${BOLD}   TESTES COM DIFERENÇAS (${diff_count} falhas)    ${NC}"
printf '%b\n' "${RED}${BOLD}========================================${NC}"
find "$TARGET_DIR" -maxdepth 1 -name '*.diff' -size +0c -print | sort |
while IFS= read -r diff_file; do
    test_name=$(basename "$diff_file" .diff)
    printf '\n%b\n' "${YELLOW}${BOLD}▶ Teste: ${test_name}${NC} (${diff_file})"
    printf '%b\n' "${CYAN}----------------------------------------${NC}"
    while IFS= read -r line; do
        case "$line" in
            +++*|---*) printf '%s\n' "$line" ;;
            +*) printf '%b\n' "${GREEN}${line}${NC}" ;;
            -*) printf '%b\n' "${RED}${line}${NC}" ;;
            *) printf '%s\n' "$line" ;;
        esac
    done < "$diff_file"
    printf '%b\n' "${CYAN}----------------------------------------${NC}"
done
