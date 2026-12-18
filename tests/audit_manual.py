#!/usr/bin/env python3
"""
Auditoria automática completa baseada na grelha da Avaliação Manual de PO (5.5 valores).
Uso: python3 tests/audit_manual.py [caminho_para_proj.jar]
"""

import os
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ERP_DIR = ROOT / "erp"

CONCRETE_COLLECTIONS = (
    "ArrayList|LinkedList|HashMap|TreeMap|LinkedHashMap|"
    "HashSet|TreeSet|LinkedHashSet|Vector|Hashtable"
)
COLLECTION_TYPES = r"(?:List|Set|Map|Collection|NavigableMap|NavigableSet|\w+\[\])"
SKELETON_APP_FILES = {
    "App.java", "Label.java", "Prompt.java", "Message.java",
    "Menu.java", "BasketCommand.java",
}
SKELETON_CORE_EXCEPTIONS = {
    "ImportFileException.java", "MissingFileAssociationException.java",
    "UnavailableFileException.java", "UnrecognizedEntryException.java",
}


def is_skeleton(rel_str: str, name: str) -> bool:
    if "erp/app/exception/" in rel_str or "erp/app/main/DoOpenMenu" in rel_str:
        return True
    return "erp/app/" in rel_str and name in SKELETON_APP_FILES


def strip_comments_and_strings(code: str) -> str:
    def repl(m):
        text = m.group(0)
        if text.startswith('"') or text.startswith("'"):
            return '""' if text.startswith('"') else "''"
        return "\n" * text.count("\n")

    pat = r'//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'';
    return re.sub(pat, repl, code, flags=re.MULTILINE)


def print_section(title: str, findings: list) -> None:
    print(f"\n#### {title}\n")
    print("\n".join(findings) if findings else "Nada a assinalar")


def check_jar(jar_path: Path, junk_files: list) -> int:
    if not jar_path.is_file():
        return 0
    errors = 0
    with zipfile.ZipFile(jar_path, "r") as zf:
        for entry in zf.namelist():
            if entry.endswith("/") or entry.startswith("META-INF/"):
                continue
            if not entry.startswith("erp/") or not entry.endswith(".java"):
                junk_files.append(f"[ERROR] {jar_path.name}: Lixo no JAR: {entry}")
                errors += 1
    return errors


def check_javadoc(findings: list) -> int:
    javadoc_bin = shutil.which("javadoc") or "/opt/homebrew/opt/openjdk/bin/javadoc"
    if not Path(javadoc_bin).is_file():
        findings.append("[WARN] javadoc não encontrado no PATH; verificação ignorada.")
        return 1
    warns = 0
    with tempfile.TemporaryDirectory() as tmpdir:
        cmd = [
            javadoc_bin, "-package", "-d", tmpdir, "-sourcepath", str(ROOT),
            "-cp", str(ROOT / "po-uilib.jar"), str(ERP_DIR / "core" / "Erp.java"),
        ]
        res = subprocess.run(cmd, capture_output=True, text=True, check=False)
        for line in (res.stdout + "\n" + res.stderr).splitlines():
            if "warning:" in line or "error:" in line:
                findings.append(f"[WARN] javadoc: {line.strip()}")
                warns += 1
    return warns


def check_inbound_privacy(clean: str, rel: Path, privacy: list) -> int:
    warns = 0
    sig_pat = re.compile(
        r'(?:public|protected)?\s*(?:void\s+\w+|[A-Z]\w*)\s*\(([^)]*)\)\s*\{([^}]*)\}',
        re.MULTILINE,
    )
    param_pat = re.compile(COLLECTION_TYPES + r'(?:<[^>]+>)?\s+(\w+)')
    for m in sig_pat.finditer(clean):
        params, body = m.group(1), m.group(2)
        for pm in param_pat.finditer(params):
            pname = pm.group(1)
            if re.search(rf'\b(?:this\.)?_\w+\s*=\s*{re.escape(pname)}\s*;', body):
                ln = clean[:m.start()].count("\n") + 1
                privacy.append(
                    f"[WARN] {rel}:{ln}: Possível fuga de privacidade na entrada ao guardar '{pname}' sem cópia defensiva."
                )
                warns += 1
    return warns


def check_file(jf: Path, buckets: dict) -> tuple[int, int]:
    errors = 0
    warns = 0
    rel = jf.relative_to(ROOT)
    rel_str = str(rel)
    raw = jf.read_text(encoding="utf-8", errors="replace")
    clean = strip_comments_and_strings(raw)
    lines = clean.splitlines()
    is_core = "erp/core/" in rel_str
    is_app = "erp/app/" in rel_str
    skeleton = is_skeleton(rel_str, jf.name)
    is_interface = bool(re.search(r'\binterface\s+\w+', clean))
    is_enum = bool(re.search(r'\benum\s+\w+', clean))

    # 1. Prohibited direct types: Object, Exception, Throwable, Error, RuntimeException
    exc_pat = r'\b(Exception|RuntimeException|Throwable|Error)\b'
    is_exc_class = bool(re.search(r'\bextends\s+\w*Exception\b', clean))
    for idx, line in enumerate(lines, 1):
        s = line.strip()
        if not skeleton and not s.startswith("import "):
            is_chaining_ctor = (
                is_exc_class
                and jf.name in SKELETON_CORE_EXCEPTIONS
                and re.search(rf'\b{re.escape(jf.stem)}\s*\(', s)
            )
            if re.search(exc_pat, s) and not re.search(r'\bextends\s+Exception\b', s) and not is_chaining_ctor:
                buckets["generic"].append(f"[ERROR] {rel}:{idx}: Tipo genérico proibido: {s}")
                errors += 1
            if re.search(r'\bObject\b', s) and not re.search(r'\bequals\s*\(\s*Object\b', s):
                buckets["generic"].append(f"[ERROR] {rel}:{idx}: Uso direto de Object: {s}")
                errors += 1

    # 2. Empty catch blocks & masked exceptions
    for m in re.finditer(r'\bcatch\s*\([^)]*\)\s*\{\s*(?:return(?:\s+null)?\s*;\s*)?\}', clean):
        ln = clean[:m.start()].count("\n") + 1
        buckets["catches"].append(f"[ERROR] {rel}:{ln}: Bloco catch vazio ou a mascarar exceção.")
        errors += 1

    # 3. OCP: instanceof & getClass() outside equals()
    equals_depth = 0
    for idx, line in enumerate(lines, 1):
        s = line.strip()
        if equals_depth == 0 and re.search(r'\bboolean\s+equals\s*\(', s):
            equals_depth = line.count("{") - line.count("}")
        elif equals_depth > 0:
            equals_depth += line.count("{") - line.count("}")
        if re.search(r'\binstanceof\b', s):
            buckets["ocp"].append(f"[ERROR] {rel}:{idx}: Uso de instanceof: {s}")
            errors += 1
        elif equals_depth == 0 and re.search(r'\bgetClass\s*\(\s*\)', s):
            buckets["ocp"].append(f"[WARN] {rel}:{idx}: Uso de getClass() fora de equals(): {s}")
            warns += 1

    # 4. Program to supertype (concrete collections in declarations)
    col_pat = r'(?<!new\s)\b(' + CONCRETE_COLLECTIONS + r')\b'
    for idx, line in enumerate(lines, 1):
        s = line.strip()
        if not s.startswith("import ") and re.search(col_pat, s.split("=")[0]):
            buckets["supertypes"].append(f"[WARN] {rel}:{idx}: Coleção concreta em declaração: {s}")
            warns += 1

    # 5. Core/App separation & Serialization
    for idx, line in enumerate(lines, 1):
        s = line.strip()
        if is_core and re.search(r'^import\s+(erp\.app|pt\.tecnico\.uilib)\b', s):
            buckets["separation"].append(f"[ERROR] {rel}:{idx}: Import proibido no core: {s}")
            errors += 1
        if is_core and re.search(r'\b(System\.(out|err)|printStackTrace\s*\()', s):
            buckets["separation"].append(f"[ERROR] {rel}:{idx}: I/O direto no core: {s}")
            errors += 1
        if is_app and not skeleton and re.search(r'\bSystem\.(out|err)\b', s):
            buckets["separation"].append(f"[ERROR] {rel}:{idx}: System.out/err direto na app: {s}")
            errors += 1
        if is_app and not skeleton and re.search(r'_display\.\w+\([^)]*\.getMessage\s*\(\s*\)', s):
            buckets["separation"].append(f"[WARN] {rel}:{idx}: Mensagem do core exposta na UI: {s}")
            warns += 1
        if re.search(r'\bnew\s+Object(Input|Output)Stream\b', s):
            tag = "[INFO]" if is_core else "[ERROR]"
            errors += 0 if is_core else 1
            buckets["serial"].append(f"{tag} {rel}:{idx}: {s}")

    if is_core and not is_interface and re.search(r'\bimplements\b[^{]*\bSerializable\b', clean):
        if "serialVersionUID" not in raw:
            buckets["serial"].append(f"[WARN] {rel}: Classe Serializable sem serialVersionUID.")
            warns += 1

    # 6. Privacy leaks (outbound getters & inbound constructors/setters)
    if is_core and not is_interface:
        out_pat = (
            r'(?:public|protected)?\s*' + COLLECTION_TYPES
            + r'(?:<[^>]+>)?\s+\w+\s*\([^)]*\)\s*\{\s*return\s+(?:this\.)?(_\w+)(?:\.(?:values|keySet|entrySet)\(\))?\s*;\s*\}'
        )
        for m in re.finditer(out_pat, clean):
            ln = clean[:m.start()].count("\n") + 1
            buckets["privacy"].append(f"[WARN] {rel}:{ln}: Possível fuga de privacidade na saída em '{m.group(1)}'.")
            warns += 1
        warns += check_inbound_privacy(clean, rel, buckets["privacy"])

    # 7 & 8. Static members, field encapsulation, and naming conventions
    if not skeleton and not is_interface and not is_enum:
        depth = 0
        for idx, line in enumerate(lines, 1):
            s = line.strip()
            if depth == 1:
                if re.search(r'\bstatic\b', s) and "serialVersionUID" not in s and "import static" not in s:
                    if not (re.search(r'\bstatic\s+final\b', s) and "(" not in s):
                        buckets["statics"].append(f"[ERROR] {rel}:{idx}: Membro static não autorizado: {s}")
                        errors += 1
                is_field = s.endswith(";") and "(" not in s.split("=")[0] and not s.startswith(("return ", "throw ", "import ", "package "))
                if is_field and "serialVersionUID" not in s:
                    if "static final" in s:
                        m_const = re.search(r'\bstatic\s+final\s+[\w<>\[\]]+\s+(\w+)', s)
                        if m_const and not re.match(r'^[A-Z][A-Z0-9_]*$', m_const.group(1)):
                            buckets["conventions"].append(f"[WARN] {rel}:{idx}: Constante sem UPPER_SNAKE_CASE: {m_const.group(1)}")
                            warns += 1
                    elif not s.startswith("private "):
                        buckets["fields"].append(f"[ERROR] {rel}:{idx}: Atributo não-private: {s}")
                        errors += 1
                m_meth = re.match(r'^(?:public|protected|private)?\s*(?:final\s+|abstract\s+)?[\w<>\[\], ?]+\s+([A-Z]\w*)\s*\(', s)
                if m_meth and m_meth.group(1) != jf.stem:
                    buckets["conventions"].append(f"[WARN] {rel}:{idx}: Método sem camelCase: {m_meth.group(1)}")
                    warns += 1
            depth += line.count("{") - line.count("}")

    # 9. Wildcard imports, PascalCase types, class Javadoc in core, FIXME/TODO
    if not skeleton:
        for idx, line in enumerate(lines, 1):
            s = line.strip()
            if re.match(r'^import\s+[\w.]+\.\*\s*;', s):
                buckets["conventions"].append(f"[WARN] {rel}:{idx}: Wildcard import: {s}")
                warns += 1
            m_cls = re.search(r'\b(?:class|interface|enum)\s+([a-z]\w*)', s)
            if m_cls:
                buckets["conventions"].append(f"[WARN] {rel}:{idx}: Tipo sem PascalCase: {m_cls.group(1)}")
                warns += 1
        if is_core and re.search(r'\bpublic\s+(?:abstract\s+)?(?:class|interface|enum)\b', raw) and "/**" not in raw:
            buckets["javadoc"].append(f"[WARN] {rel}: Tipo público no core sem comentário Javadoc.")
            warns += 1
        for idx, line in enumerate(raw.splitlines(), 1):
            if re.search(r'\b(FIXME|TODO)\b', line):
                buckets["junk"].append(f"[WARN] {rel}:{idx}: Marcador residual: {line.strip()}")
                warns += 1

    return errors, warns


def main() -> None:
    buckets = {
        "generic": [], "catches": [], "ocp": [], "supertypes": [],
        "separation": [], "serial": [], "privacy": [], "statics": [],
        "fields": [], "conventions": [], "javadoc": [], "junk": [],
    }
    total_errors = 0
    total_warns = 0

    for p in sorted(ERP_DIR.rglob("*")):
        if p.is_file() and p.suffix != ".java":
            buckets["junk"].append(f"[ERROR] {p.relative_to(ROOT)}: Ficheiro não-Java dentro de erp/")
            total_errors += 1
        elif p.is_dir() and any(c.isupper() for c in p.name):
            buckets["conventions"].append(f"[WARN] {p.relative_to(ROOT)}: Package com maiúsculas.")
            total_warns += 1

    jar_arg = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "proj.jar"
    total_errors += check_jar(jar_arg, buckets["junk"])
    total_warns += check_javadoc(buckets["javadoc"])

    for jf in sorted(ERP_DIR.rglob("*.java")):
        e, w = check_file(jf, buckets)
        total_errors += e
        total_warns += w

    print("============================================================")
    print("   AUDITORIA DE AVALIAÇÃO MANUAL (PO - ERPlatform)")
    print("============================================================")
    print_section("1. Uso direto de Object, Exception, Throwable, Error, RuntimeException", buckets["generic"])
    print_section("2. Blocos catch vazios / mascaramento de exceções", buckets["catches"])
    print_section("3. Princípio Aberto/Fechado — instanceof / getClass()", buckets["ocp"])
    print_section("4. Programar para o Supertipo (coleções concretas)", buckets["supertypes"])
    print_section("5. Separação de responsabilidades (core vs app)", buckets["separation"])
    print_section("6. Processo de Serialização", buckets["serial"])
    print_section("7. Fugas de privacidade em coleções/mapas/vetores (entrada e saída)", buckets["privacy"])
    print_section("8. Membros estáticos não autorizados (core e app)", buckets["statics"])
    print_section("9. Encapsulamento de atributos (core e app)", buckets["fields"])
    print_section("10. Convenções de codificação Java", buckets["conventions"])
    print_section("11. Documentação Javadoc (Erp e tipos públicos do core)", buckets["javadoc"])
    print_section("12. Ficheiros lixo em erp/ ou no JAR e marcadores FIXME/TODO", buckets["junk"])

    print("\n============================================================")
    print(f"Resumo da Auditoria: {total_errors} erros, {total_warns} avisos.")
    print("============================================================")
    sys.exit(1 if total_errors > 0 else 0)


if __name__ == "__main__":
    main()
