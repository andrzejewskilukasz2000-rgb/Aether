"""Podglad pliku z archiwum ZIP: python3 tools/inspect.py outputs/lumen-client.zip gradle.properties"""
import sys, zipfile, os

zip_path = sys.argv[1]
member = sys.argv[2] if len(sys.argv) > 2 else None

with zipfile.ZipFile(zip_path) as z:
    names = z.namelist()
    if member is None:
        root = {n.split("/")[0] for n in names}
        print("Pozycje:", len(names), "| korzenie:", root)
        for n in sorted(names):
            print(f"  {z.getinfo(n).file_size:>7}  {n}")
    else:
        for n in names:
            if n.endswith(member):
                print(n)
                print(z.read(n).decode("utf-8"))
                break
        else:
            print("nie znaleziono:", member)
