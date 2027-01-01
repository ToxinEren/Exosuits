#!/usr/bin/env python3
"""I file di config delle versioni prima, fatti da quello che il gioco scrive adesso: lo stesso testo senza cio' che
ogni versione ha aggiunto. Con quei file server.sh avvia il server: chi aggiorna la mod tiene il suo, e il gioco prende
i predefiniti di cio' che manca, senza una riga nel log e senza riscriverlo (design exoframe pesante §12.4, design M4
§21.6, design moduli §6).

    python3 -I tools/server/config_vecchia.py <file nuovo> <cartella>

Toglie le voci di VERSIONI, con la virgola che le precede, e non tocca altro. I file che ne vengono li scrive nella
cartella, uno per versione, e ognuno deve essere, byte per byte, quello con lo stesso nome accanto a questo script:
quello non viene da qui, lo ha scritto da se' un server dedicato con il codice di quella versione.

Se e' cosi' stampa una riga ed esce con 0. Esce con 1, e lo dice, se il file nuovo non ha una voce, se una non ha la
forma attesa (Gson, due spazi di rientro), se cio' che resta, riletto come JSON, non e' il file nuovo senza quelle voci,
o se uno dei file non e' quello che deve essere.
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))

# Le versioni prima, dalla piu' vicina: il file che il gioco scriveva, e le voci che la versione dopo ha aggiunto, con
# il percorso nel JSON e la forma nel testo, virgola davanti compresa. Chi aggiunge una voce alla config mette in cima
# il file che il gioco scriveva fino ad allora, con quella voce.
VERSIONI = (
    ("config-4b2.json", {"station.buildCosts": r',\n    "buildCosts": \{\}'}),
    ("config-4p3.json", {
        "station.paintDyesPerRegion": r',\n    "paintDyesPerRegion": [^\n,]+',
        "station.presetDyesPerRegion": r',\n    "presetDyesPerRegion": [^\n,]+'}),
    ("config-4b1.json", {"heavy": r',\n  "heavy": \{\n(?:    [^\n]*\n)+  \}'}),
)


def leggi(file):
    with open(file, encoding="utf-8", newline="") as f:
        return f.read()


def togli(testo, voci):
    atteso = json.loads(testo)
    for voce, forma in voci.items():
        *sopra, chiave = voce.split(".")
        dentro = atteso
        for passo in sopra:
            dentro = dentro.get(passo, {})
        if chiave not in dentro:
            sys.exit(f"KO: il file nuovo non ha {voce}")
        del dentro[chiave]
        trovate = re.findall(forma, testo)
        if len(trovate) != 1:
            sys.exit(f"KO: {voce}, nella forma attesa, nel file nuovo c'e' {len(trovate)} volte, non una")
        testo = testo.replace(trovate[0], "", 1)
    if json.loads(testo) != atteso:
        sys.exit(f"KO: tolto {' e '.join(voci)}, il JSON non e' quello di prima senza quelle voci")
    return testo


def main(nuovo, cartella):
    testo = leggi(nuovo)
    uguali, diversi = [], []
    for nome, voci in VERSIONI:
        testo = togli(testo, voci)
        giusto = leggi(os.path.join(HERE, nome))
        with open(os.path.join(cartella, nome), "w", encoding="utf-8", newline="") as f:
            f.write(testo)
        senza = f"senza {'anche ' if uguali or diversi else ''}{' e '.join(voci)}"
        if testo == giusto:
            uguali.append(f"{senza} e' {nome}")
        else:
            diversi.append(f"{senza} non e' {nome}")
    if diversi:
        sys.exit("KO: il file nuovo " + "; ".join(diversi))
    print("il file nuovo " + ", ".join(uguali) + ", byte per byte")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit("uso: python3 -I tools/server/config_vecchia.py <file nuovo> <cartella>")
    main(*sys.argv[1:])
