#!/usr/bin/env python3
"""
Auditoria automática baseada nos critérios da Avaliação Manual de PO (5.5 valores)
e nas regras Checkstyle/auditoria da disciplina.
"""

import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ERP_DIR = ROOT / "erp"

CONCRETE_COLLECTIONS = [
    "ArrayList", "LinkedList", "HashMap", "TreeMap", "LinkedHashMap",
    "HashSet", "TreeSet", "LinkedHashSet", "Vector", "Hashtable"
]

FORBIDDEN_GENERIC_TYPES = [
    r"\bcatch\s*\([^)]*\b(Exception|RuntimeException|Throwable|Error)\b",
    r"\bthrows\b[^;{]*\b(Exception|RuntimeException|Throwable|Error)\b",
]


def strip_comments_and_strings(code: str) -> str:
    # Remove block comments, line comments, and string literals preserving line count
    def repl(m):
        text = m.group(0)
        if text.startswith('"') or text.startswith("'"):
            return '""' if text.startswith('"') else "''"
        return "\n" * text.count("\n")

    pattern = re.compile(
        r'//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'',
        re.MULTILINE,
    )
    return pattern.sub(repl, code)


def collect_java_files():
    return sorted(ERP_DIR.rglob("*.java"))


def print_section(title: str, findings: list):
    print(f"\n#### {title}\n")
    if not findings:
        print("Nada a assinalar")
    else:
        for f in findings:
            print(f)


def main():
    java_files = collect_java_files()
    total_errors = 0
    total_warns = 0

    generic_exc = []
    empty_catches = []
    instanceof_ocp = []
    concrete_types = []
    core_app_dep = []
    static_members = []
    non_private_fields = []
    naming_conventions = []
    serialization_check = []
    privacy_leaks = []
    junk_files = []

    # 1. Check junk files inside erp/
    for p in sorted(ERP_DIR.rglob("*")):
        if p.is_file() and p.suffix != ".java":
            junk_files.append(f"[ERROR] {p.relative_to(ROOT)}: Ficheiro não-Java dentro de erp/")
            total_errors += 1

    # 2. Check package naming conventions (lowercase only)
    for d in sorted(ERP_DIR.rglob("*")):
        if d.is_dir() and any(c.isupper() for c in d.name):
            naming_conventions.append(
                f"[WARN] {d.relative_to(ROOT)}: Nome de package com maiúsculas (convenção Java exige minúsculas)."
            )
            total_warns += 1

    for jf in java_files:
        rel = jf.relative_to(ROOT)
        raw = jf.read_text(encoding="utf-8", errors="replace")
        clean = strip_comments_and_strings(raw)
        lines = clean.splitlines()
        is_core = "erp/core/" in str(rel)
        is_app = "erp/app/" in str(rel)
        is_skeleton_ui = jf.name in ("Prompt.java", "Message.java", "Label.java")

        # Generic exceptions
        for idx, line in enumerate(lines, 1):
            for pat in FORBIDDEN_GENERIC_TYPES:
                if re.search(pat, line):
                    generic_exc.append(f"[ERROR] {rel}:{idx}: Uso de exceção genérica: {line.strip()}")
                    total_errors += 1

        # Empty catch blocks
        for m in re.finditer(r'\bcatch\s*\([^)]*\)\s*\{\s*\}', clean):
            line_no = clean[:m.start()].count("\n") + 1
            empty_catches.append(f"[ERROR] {rel}:{line_no}: EmptyCatchBlock: Evitar blocos catch vazios.")
            total_errors += 1

        # instanceof
        for idx, line in enumerate(lines, 1):
            if re.search(r'\binstanceof\b', line):
                instanceof_ocp.append(f"[ERROR] {rel}:{idx}: Uso de instanceof: {line.strip()}")
                total_errors += 1

        # Core -> App or uilib dependency
        if is_core:
            for idx, line in enumerate(lines, 1):
                if re.search(r'^\s*import\s+(erp\.app|pt\.tecnico\.uilib)\b', line):
                    core_app_dep.append(f"[ERROR] {rel}:{idx}: Dependência proibida de core para app/uilib: {line.strip()}")
                    total_errors += 1

        # Serialization stream locations
        for idx, line in enumerate(lines, 1):
            if re.search(r'\bnew\s+Object(Input|Output)Stream\b', line):
                tag = "[INFO]" if is_core else "[ERROR]"
                if not is_core:
                    total_errors += 1
                serialization_check.append(f"{tag} {rel}:{idx}: {line.strip()}")

        # Program to supertype: fields/params/return types using concrete collections
        col_pat = r'(?<!new\s)\b(' + '|'.join(CONCRETE_COLLECTIONS) + r')\s*<'
        for idx, line in enumerate(lines, 1):
            stripped = line.strip()
            lhs = stripped.split("=")[0] if "=" in stripped else stripped
            if re.search(col_pat, lhs):
                concrete_types.append(
                    f"[WARN] {rel}:{idx}: Programar para o supertipo (tipo concreto em declaração): {stripped}"
                )
                total_warns += 1

        # Static members in core (excluding serialVersionUID and static final constants)
        if is_core:
            for idx, line in enumerate(lines, 1):
                stripped = line.strip()
                if re.search(r'\bstatic\b', stripped):
                    if "serialVersionUID" in stripped:
                        continue
                    if re.search(r'\bstatic\s+final\b', stripped) and "(" not in stripped:
                        continue
                    if "import static" in stripped:
                        continue
                    static_members.append(f"[ERROR] {rel}:{idx}: Membro estático não recomendável: {stripped}")
                    total_errors += 1

        # Non-private fields in core (excluding enums & constants)
        if is_core and "enum " not in clean:
            brace_depth = 0
            for idx, line in enumerate(lines, 1):
                stripped = line.strip()
                if brace_depth == 1 and re.match(r'^(public|protected)\s+[^({=;]+(=[^;]+)?;', stripped):
                    if "serialVersionUID" not in stripped and "static final" not in stripped:
                        non_private_fields.append(f"[ERROR] {rel}:{idx}: Atributo não-private: {stripped}")
                        total_errors += 1
                brace_depth += line.count("{") - line.count("}")

        # Direct getter returning mutable internal field of collection/array in core
        if is_core:
            for m in re.finditer(r'public\s+(?:List|Set|Map|Collection|NavigableMap|NavigableSet|\w+\[\])\s+\w+\s*\([^)]*\)\s*\{\s*return\s+(?:this\.)?(_\w+)\s*;\s*\}', clean):
                line_no = clean[:m.start()].count("\n") + 1
                privacy_leaks.append(
                    f"[WARN] {rel}:{line_no}: Possível fuga de privacidade ao devolver '{m.group(1)}' diretamente."
                )
                total_warns += 1

        # Check missing serialVersionUID on Serializable classes
        if is_core and re.search(r'\bimplements\b[^{]*\bSerializable\b', clean):
            if "serialVersionUID" not in raw:
                serialization_check.append(f"[WARN] {rel}: Classe Serializable sem serialVersionUID.")
                total_warns += 1

    print("============================================================")
    print("   AUDITORIA DE AVALIAÇÃO MANUAL (PO - ERPlatform)")
    print("============================================================")
    print_section("1. Exceções demasiado genéricas (Exception, RuntimeException, Throwable, Error)", generic_exc)
    print_section("2. Blocos catch vazios (EmptyCatchBlock)", empty_catches)
    print_section("3. Princípio Aberto/Fechado — instanceof", instanceof_ocp)
    print_section("4. Programar para o Supertipo (coleções concretas em declarações)", concrete_types)
    print_section("5. Dependências proibidas (core -> app / uilib)", core_app_dep)
    print_section("6. Processo de Serialização", serialization_check)
    print_section("7. Membros estáticos no core (POStaticMember)", static_members)
    print_section("8. Encapsulamento de atributos no core", non_private_fields)
    print_section("9. Fugas de privacidade em getters de coleções/vetores", privacy_leaks)
    print_section("10. Convenções de codificação (packages)", naming_conventions)
    print_section("11. Ficheiros lixo dentro de erp/", junk_files)

    print("\n============================================================")
    print(f"Resumo da Auditoria: {total_errors} erros, {total_warns} avisos.")
    print("============================================================")
    sys.exit(1 if total_errors > 0 else 0)


if __name__ == "__main__":
    main()
