#!/usr/bin/env python3
"""Static consistency checks for Segue's LaTeX paper sources.

Checks citation keys against the shared bibliography and cross-reference uses
against labels in the main paper and supplement. This deliberately does not
verify publisher metadata or whether a citation substantively supports a claim.
"""
from __future__ import annotations

import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "paper"
SOURCE_FILES = (ROOT / "segue_tmc.tex", ROOT / "segue_supplement.tex")
BIB_FILE = ROOT / "segue_refs.tex"

CITE_RE = re.compile(r"\\cite[A-Za-z*]*\s*(?:\[[^]]*\]\s*)*\{([^}]+)\}")
LABEL_RE = re.compile(r"\\label\s*\{([^}]+)\}")
REF_RE = re.compile(r"\\(?:ref|eqref|autoref|pageref)\s*\{([^}]+)\}")
BIB_RE = re.compile(r"\\bibitem(?:\[[^]]*\])?\s*\{([^}]+)\}")


def csv_keys(matches: list[re.Match[str]]) -> list[str]:
    return [key.strip() for match in matches for key in match.group(1).split(",") if key.strip()]


def main() -> int:
    missing_files = [str(path) for path in (*SOURCE_FILES, BIB_FILE) if not path.is_file()]
    if missing_files:
        print("Missing source files:", *missing_files, sep="\n  ", file=sys.stderr)
        return 2

    sources = {path.name: path.read_text(encoding="utf-8") for path in SOURCE_FILES}
    bibliography = BIB_FILE.read_text(encoding="utf-8")

    cites = []
    labels = []
    references = []
    for text in sources.values():
        cites.extend(csv_keys(list(CITE_RE.finditer(text))))
        labels.extend(csv_keys(list(LABEL_RE.finditer(text))))
        references.extend(csv_keys(list(REF_RE.finditer(text))))

    bib_keys = csv_keys(list(BIB_RE.finditer(bibliography)))
    cite_set, label_set, bib_set = set(cites), set(labels), set(bib_keys)

    missing_cites = sorted(cite_set - bib_set)
    missing_refs = sorted(set(references) - label_set)
    # These labels are deliberately reused in mutually exclusive \longonly and
    # \shortonly replacements for the same logical section. Each PDF build
    # includes exactly one definition.
    conditional_variant_labels = {"sec:impl", "sec:hw"}
    duplicate_labels = sorted(
        k for k, n in Counter(labels).items() if n > 1 and k not in conditional_variant_labels
    )
    observed_variant_labels = sorted(
        k for k, n in Counter(labels).items() if n > 1 and k in conditional_variant_labels
    )
    unexpected_variant_labels = sorted(
        k for k in conditional_variant_labels if Counter(labels)[k] != 2
    )
    duplicate_bib = sorted(k for k, n in Counter(bib_keys).items() if n > 1)
    unused_bib = sorted(bib_set - cite_set)

    print(f"Unique citation keys: {len(cite_set)}")
    print(f"Bibliography entries: {len(bib_set)}")
    print(f"Labels: {len(label_set)}")
    print(f"Cross-reference uses: {len(references)}")
    print(f"Missing citations: {len(missing_cites)}")
    print(f"Missing cross-references: {len(missing_refs)}")
    print(f"Duplicate labels (excluding intentional variants): {len(duplicate_labels)}")
    print(f"Intentional conditional-variant labels: {', '.join(observed_variant_labels) or 'none'}")
    print(f"Unexpected variant-label multiplicities: {len(unexpected_variant_labels)}")
    print(f"Duplicate bibliography keys: {len(duplicate_bib)}")
    print(f"Uncited bibliography entries: {len(unused_bib)}")

    errors = {
        "Citation keys missing from bibliography": missing_cites,
        "Cross-references without labels": missing_refs,
        "Duplicate labels": duplicate_labels,
        "Conditional labels that do not occur exactly twice": unexpected_variant_labels,
        "Duplicate bibliography keys": duplicate_bib,
        "Uncited bibliography entries": unused_bib,
    }
    failed = False
    for label, items in errors.items():
        if items:
            failed = True
            print(f"{label}: {', '.join(items)}", file=sys.stderr)

    if failed:
        return 1
    print("Paper citation and cross-reference consistency checks passed.")
    print("Note: publisher metadata, retraction status, and substantive citation support require separate review.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
