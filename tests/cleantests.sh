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

# Conta quantos ficheiros existem antes de apagar
count=$(find "$TARGET_DIR" -maxdepth 1 \( -name "*.diff" -o -name "*.outhyp" \) | wc -l | tr -d ' ')

# Apaga os ficheiros .diff e .outhyp
rm -f "$TARGET_DIR"/*.diff "$TARGET_DIR"/*.outhyp

echo "Limpeza concluída em $TARGET_DIR ($count ficheiros removidos)."