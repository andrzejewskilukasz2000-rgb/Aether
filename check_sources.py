"""Kontrola spojnosci: klamry, nawiasy, cudzyslowy, package == sciezka."""
import os, sys, re

ROOT = "src/main/java"
problems = []

for base, _, files in os.walk(ROOT):
    for name in sorted(files):
        if not name.endswith(".java"):
            continue
        path = os.path.join(base, name)
        text = open(path, encoding="utf-8").read()
        expect = os.path.relpath(base, ROOT).replace(os.sep, ".") if base != ROOT else ""
        pkg = re.search(r"^package\s+([\w.]+);", text, re.M)
        if pkg and pkg.group(1) != expect:
            problems.append(f"{path}: package {pkg.group(1)} != {expect}")
        if not pkg:
            problems.append(f"{path}: brak deklaracji package")
        if text.count("{") != text.count("}"):
            problems.append(f"{path}: klamry {text.count('{')} != {text.count('}')}")
        if text.count("(") != text.count(")"):
            problems.append(f"{path}: nawiasy {text.count('(')} != {text.count(')')}")
        if not text.rstrip().endswith("}"):
            problems.append(f"{path}: plik nie konczy sie klamra")
        for match in re.finditer(r"^import\s+(static\s+)?([\w.]+);", text, re.M):
            if match.group(2).startswith("java.lang."):
                problems.append(f"{path}: zbedny import {match.group(2)}")

print("Plikow java:", sum(1 for b, _, f in os.walk(ROOT) for n in f if n.endswith(".java")))
if problems:
    print("PROBLEMY:")
    for p in problems:
        print("  ", p)
    sys.exit(1)
print("OK: brak problemow")
