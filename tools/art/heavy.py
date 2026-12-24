#!/usr/bin/env python3
"""Genera la grafica del telaio pesante: geometria, atlante e maschera luminosa (design exoframe pesante §14).

Uso, dalla radice del repository (serve numpy, versione in tools/art/requirements.txt):
    python3 -I tools/art/heavy.py --out <dir>
        scrive <dir>/geo/exoframe_heavy.geo.json, <dir>/textures/entity/exoframe_heavy.png e
        <dir>/textures/entity/exoframe_heavy_glowmask.png

`--out` e' obbligatorio. I tre file del gioco si rigenerano con --out src/main/resources/assets/redstone_exoframes.

Forma, atlante e pittura stanno nel pacchetto heavy_design. Il programma stampa tre righe, `atlante`, `maschera` e
`ossa`, con le prime 16 cifre di un'impronta SHA-256: dei pixel delle due texture (RGBA, riga per riga, non del file
PNG) e delle ossa della geometria (JSON con le chiavi in ordine e senza spazi). Dicono se un cambio del generatore ha
cambiato il disegno.

Costruisce la forma, la controlla, la dipinge, controlla la pittura (heavy_design/checks.py) e solo allora scrive. Se
qualcosa non va esce con 1 senza scrivere nulla, con un messaggio per problema; una forma sbagliata non si dipinge. Esce
con 2 se gli argomenti non vanno.
"""
import argparse
import hashlib
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

from exo import dumps_json, write_png, write_text  # noqa: E402
from heavy_design import build  # noqa: E402
from heavy_design.checks import check, check_paint  # noqa: E402
from heavy_design.export import geometry  # noqa: E402
from heavy_design.paint import paint  # noqa: E402

GEO = os.path.join('geo', 'exoframe_heavy.geo.json')
TEXTURE = os.path.join('textures', 'entity', 'exoframe_heavy.png')
GLOWMASK = os.path.join('textures', 'entity', 'exoframe_heavy_glowmask.png')


def generate():
    """La geometria, l'atlante e la maschera. Se qualcosa non va lancia ValueError, con un argomento per problema."""
    model = build()
    problems = check(model)
    if problems:
        raise ValueError(*problems)
    atlas, mask = paint(model)
    problems = check_paint(model, atlas)
    if problems:
        raise ValueError(*problems)
    return geometry(model), atlas, mask


def digest(data):
    return hashlib.sha256(data).hexdigest()[:16]


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument('--out', required=True, help='cartella delle risorse (la struttura di assets/redstone_exoframes)')
    args = ap.parse_args()
    try:
        geo, atlas, mask = generate()
    except ValueError as e:
        for problem in e.args:
            print('FAIL:', problem, file=sys.stderr)
        sys.exit(1)
    # tutto calcolato prima di scrivere: un errore non lascia file a meta'
    out, text = os.path.normpath(args.out), dumps_json(geo)
    write_text(os.path.join(out, GEO), text)
    write_png(os.path.join(out, TEXTURE), atlas)
    write_png(os.path.join(out, GLOWMASK), mask)
    bones = json.loads(text)['minecraft:geometry'][0]['bones']
    print('atlante', digest(atlas.tobytes()))
    print('maschera', digest(mask.tobytes()))
    print('ossa', digest(json.dumps(bones, sort_keys=True, separators=(',', ':')).encode()))


if __name__ == '__main__':
    main()
