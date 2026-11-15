#!/bin/bash

# Garante que o script encontra a pasta tests/public independentemente de onde é executado
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

if [ -d "$SCRIPT_DIR/public" ]; then
    TARGET_DIR="$SCRIPT_DIR/public"
elif [ -d "$SCRIPT_DIR/tests/public" ]; then
    TARGET_DIR="$SCRIPT_DIR/tests/public"
else
    echo "Erro: Pasta tests/public não encontrada."
    exit 1
fi

# Cores para o terminal
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m'

# Procura todos os ficheiros .diff não vazios na pasta
diffs=()
while IFS= read -r -d '' file; do
    diffs+=("$file")
done < <(find "$TARGET_DIR" -maxdepth 1 -name "*.diff" -size +0c -print0 | sort -z)

if [ ${#diffs[@]} -eq 0 ]; then
    echo -e "${GREEN}${BOLD}✔ Nenhuma diferença encontrada! Todos os testes estão limpos.${NC}"
    exit 0
fi

echo -e "${RED}${BOLD}========================================${NC}"
echo -e "${RED}${BOLD}   TESTES COM DIFERENÇAS (${#diffs[@]} falhas)    ${NC}"
echo -e "${RED}${BOLD}========================================${NC}"

for diff_file in "${diffs[@]}"; do
    test_name=$(basename "${diff_file%.diff}")
    echo -e "
${YELLOW}${BOLD}▶ Teste: ${test_name}${NC} (${diff_file})"
    echo -e "${CYAN}----------------------------------------${NC}"
    
    # Mostra o conteúdo do diff colorido (+ a verde, - a vermelho)
    while IFS= read -r line; do
        if [[ "$line" == +* && "$line" != +++* ]]; then
            echo -e "${GREEN}${line}${NC}"
        elif [[ "$line" == -* && "$line" != ---* ]]; then
            echo -e "${RED}${line}${NC}"
        else
            echo "$line"
        fi
    done < "$diff_file"
    
    echo -e "${CYAN}----------------------------------------${NC}"
done