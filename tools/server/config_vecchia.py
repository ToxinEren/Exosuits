#!/usr/bin/env python3
"""Il file di config di una versione prima, fatto da uno nuovo: lo stesso testo senza cio' che il gioco ha aggiunto da
allora. Con quel file server.sh avvia il server: chi aggiorna la mod tiene il suo, e il gioco prende i predefiniti di
cio' che manca, senza una riga nel log e senza riscriverlo (design exoframe pesante §12.4, design M4 §21.6).

    python3 -I tools/server/config_vecchia.py <file nuovo> <file vecchio da scrivere>

Toglie ogni voce di AGGIUNTE, con la virgola che la precede, e non tocca altro. Se il file nuovo non ne ha una, se una
non ha la forma attesa (Gson, due spazi di rientro), o se il risultato, riletto come JSON, non e' il nuovo senza quelle
voci, non scrive nulla ed esce con 1.

Il risultato deve essere config-4b1.json, byte per byte, e server.sh lo controlla: quel file non viene da qui, lo ha
scritto da se' un server dedicato con il codice della 4b-1, prima del telaio pesante.
"""
import json
import re
import sys

# Che cosa si toglie, tutto qui: come si chiama nei messaggi, il percorso nel JSON e la forma nel testo, con la virgola
# che la precede. Una voce che il gioco aggiunge alla config si aggiunge a questo elenco.
AGGIUNTE = (
    ('la sezione "heavy"', ("heavy",), r',\n  "heavy": \{\n(?:    [^\n]*\n)+  \}'),
)


def vecchia(testo):
    atteso = json.loads(testo)
    for nome, percorso, forma in AGGIUNTE:
        *sopra, chiave = percorso
        dentro = atteso
        for passo in sopra:
            dentro = dentro.get(passo, {})
        if chiave not in dentro:
            sys.exit(f"KO: il file nuovo non ha {nome}")
        del dentro[chiave]
        trovate = re.findall(forma, testo)
        if len(trovate) != 1:
            sys.exit(f"KO: {nome}, nella forma attesa, nel file nuovo c'e' {len(trovate)} volte, non una")
        testo = testo.replace(trovate[0], "", 1)
    if json.loads(testo) != atteso:
        sys.exit("KO: tolto cio' che si e' aggiunto, il JSON non e' quello nuovo senza quelle voci")
    return testo


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit("uso: python3 -I tools/server/config_vecchia.py <file nuovo> <file vecchio da scrivere>")
    with open(sys.argv[1], encoding="utf-8", newline="") as f:
        risultato = vecchia(f.read())
    with open(sys.argv[2], "w", encoding="utf-8", newline="") as f:
        f.write(risultato)
