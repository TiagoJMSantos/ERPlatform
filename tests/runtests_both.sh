#!/bin/bash

# Garante que o script corre sempre a partir da pasta tests/
cd "$(dirname "$0")"

# Cores para o terminal
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m' # Sem cor (Reset)

total=0
correct=0
failures=""

# Regista o tempo inicial (em segundos)
start_time=$SECONDS

now_ns() {
    date +%s%N
}

echo -e "${CYAN}${BOLD}========================================${NC}"
echo -e "${CYAN}${BOLD}       A EXECUTAR TESTES PÚBLICOS       ${NC}"
echo -e "${CYAN}${BOLD}========================================${NC}"

for x in public/*.in; do
    # Evita erro caso a pasta public esteja vazia
    [ -e "$x" ] || continue

    test_name=$(basename "${x%.in}")
    test_started=$(now_ns)

    if [ -e "${x%.in}.import" ]; then
        java -cp ../po-uilib.jar:../obj -Dimport="${x%.in}.import" -Din="$x" -DwriteInput=true -Dout="${x%.in}.outhyp" erp.app.App
    else
        java -cp ../po-uilib.jar:../obj -Din="$x" -DwriteInput=true -Dout="${x%.in}.outhyp" erp.app.App
    fi

    test_finished=$(now_ns)
    test_elapsed_ms=$(( (test_finished - test_started) / 1000000 ))

    diff -cwB "${x%.in}.out" "${x%.in}.outhyp" > "${x%.in}.diff"

    if [ -s "${x%.in}.diff" ]; then
        echo -e "  ${RED}✘ FAIL${NC}  ${test_name} (${test_elapsed_ms} ms)"
        failures="${failures}  ${RED}•${NC} ${test_name} -> ver ${YELLOW}tests/${x%.in}.diff${NC}\n"
    else
        ((correct++))
        echo -e "  ${GREEN}✔ PASS${NC}  ${test_name} (${test_elapsed_ms} ms)"
        rm -f "${x%.in}.diff" "${x%.in}.outhyp"
    fi
    ((total++))
done

# Limpa ficheiros temporários de gravação
rm -f saved* ../saved*

# Calcula o tempo total decorrido
elapsed=$((SECONDS - start_time))

# Calcula a percentagem com segurança (evita divisão por zero)
if [ "$total" -gt 0 ]; then
    res=$((100 * correct / total))
else
    res=0
fi

# Define a cor da percentagem final
if [ "$res" -eq 100 ]; then
    score_color=$GREEN
elif [ "$res" -ge 50 ]; then
    score_color=$YELLOW
else
    score_color=$RED
fi

echo -e "${CYAN}${BOLD}========================================${NC}"
echo -e "${BOLD}Resumo:${NC}"
echo -e "  Testes executados : ${BOLD}${total}${NC}"
echo -e "  Passaram          : ${GREEN}${BOLD}${correct}${NC}"
echo -e "  Falharam          : ${RED}${BOLD}$((total - correct))${NC}"
echo -e "  Taxa de sucesso   : ${score_color}${BOLD}${res}%${NC}"
echo -e "  Tempo total       : ${CYAN}${elapsed}s${NC}"
echo -e "${CYAN}${BOLD}========================================${NC}"

if [ -n "$failures" ]; then
    echo -e "\n${RED}${BOLD}Detalhes das falhas:${NC}"
    echo -e "$failures"
fi
