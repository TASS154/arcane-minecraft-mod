#!/usr/bin/env python3
"""Gera src/main/java/com/arcane/discovery/DiscoveryColumns.java a partir de docs/PLANILHA_DESCOBERTA.md.

Fonte unica: a planilha de descoberta (QA rodada 5, item 1). Cada efeito cai em uma coluna:
  SEEN    -> "Só vendo"
  OTHERS  -> "Afetando os outros"
  SELF    -> "Afetando você mesmo"

Sem dependencias externas. Uso: python tools/gen_discovery.py
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PLANILHA = ROOT / "docs" / "PLANILHA_DESCOBERTA.md"
SAIDA = ROOT / "src" / "main" / "java" / "com" / "arcane" / "discovery" / "DiscoveryColumns.java"

SECOES = {
    "## Só vendo": "SEEN",
    "## Afetando os outros": "OTHERS",
    "## Afetando você mesmo": "SELF",
}

LINHA = re.compile(r"^\|\s*[^|]+\|\s*`([a-z_]+)`\s*\|")


def lerColunas(texto: str) -> dict[str, list[str]]:
    colunas: dict[str, list[str]] = {"SEEN": [], "OTHERS": [], "SELF": []}
    atual = None
    for linha in texto.splitlines():
        if linha.startswith("## "):
            atual = SECOES.get(linha.strip())
            continue
        if atual is None:
            continue
        m = LINHA.match(linha)
        if m:
            colunas[atual].append(m.group(1))
    return colunas


def main() -> int:
    colunas = lerColunas(PLANILHA.read_text(encoding="utf-8"))
    ids = [i for c in colunas.values() for i in c]
    if len(ids) != len(set(ids)):
        dup = sorted({i for i in ids if ids.count(i) > 1})
        print("ids repetidos na planilha:", dup, file=sys.stderr)
        return 1
    linhas = [
        "package com.arcane.discovery;",
        "",
        "/**",
        " * GERADO por tools/gen_discovery.py a partir de docs/PLANILHA_DESCOBERTA.md. Nao edite a mao.",
        " * Em qual coluna cada efeito cai: quem descobre um glifo de efeito depende disso (QA rodada 5).",
        " */",
        "public final class DiscoveryColumns {",
        "  private DiscoveryColumns() {}",
        "",
        "  public enum Column { SEEN, OTHERS, SELF }",
        "",
        "  /** Coluna do efeito (id sem o namespace), ou null se a planilha nao o classificou. */",
        "  public static Column of(String effectPath) {",
        "    return switch (effectPath) {",
    ]
    for coluna in ("SEEN", "OTHERS", "SELF"):
        for i in colunas[coluna]:
            linhas.append(f'      case "{i}" -> Column.{coluna};')
    linhas += [
        "      default -> null;",
        "    };",
        "  }",
        "",
        f"  /** Quantos efeitos a planilha classifica (conferido por teste). */",
        f"  public static final int COUNT = {len(ids)};",
        "}",
        "",
    ]
    SAIDA.write_text("\n".join(linhas), encoding="utf-8")
    print(f"ok: {len(ids)} efeitos ({', '.join(f'{k}={len(v)}' for k, v in colunas.items())})")
    return 0


if __name__ == "__main__":
    sys.exit(main())
