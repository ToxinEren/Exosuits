#!/usr/bin/env python3
"""Il file dei preset di colori, data/redstone_exoframes_presets.dat dell'overworld (design M4 §21.5, punto 5): ne
scrive uno per una prova nel client vero, e legge quello che la prova lascia. client_shot.sh lo mette nel mondo prima
che il server parta, e alla fine lo riporta fra gli scatti (EXO_SHOT_PRESET_FILE).

    python3 -I tools/client/preset_file.py write <file> <variante> <giocatore> <preset>:<primario>/<secondario>...
        un file con i preset dati, da 1 a 3, di quel solo giocatore. I due colori, sei cifre esadecimali, sono gli
        stessi sui sei slot; - e' il colore del livello. Per esempio 3:3C44AA/- e' il preset 3 con il solo primario
    python3 -I tools/client/preset_file.py read <file> <giocatore>
        tre righe, una per preset: "1 helmet=80C71F/- torso=80C71F/- ...", con gli slot che il preset ha, oppure
        "1 empty", anche se il file non ha quel giocatore

Il giocatore e' il suo nome: la chiave nel file e' l'UUID che gli da' un server che non autentica, come quello di
client_shot.sh. La variante dice la versione dei dati del gioco, che il file porta con se'. Le chiavi sono scritte qui
per esteso, e la lettura rifiuta cio' che quel formato non ha (un'altra voce, un altro schema, un colore oltre 24 bit):
un nome cambiato nel mod farebbe perdere i preset gia' salvati, e qui si vedrebbe.

Uscite: 0; 1 se il file non si scrive, non si legge o non ha quella forma; 2 per un uso sbagliato. Ogni errore stampa su
stderr una riga "ERRORE: ...". Solo libreria standard di Python 3.
"""
import hashlib
import os
import re
import sys
import uuid

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

import nbt  # noqa: E402

SCHEMA = 1
DATA_VERSIONS = {"1.20.1-forge": 3465, "1.20.1-fabric": 3465, "1.21.1-fabric": 3955, "1.21.1-neoforge": 3955}
PRESETS = ("p1", "p2", "p3")
SLOTS = ("helmet", "torso", "left_arm", "right_arm", "left_leg", "right_leg")
COLOURS = ("color_primary", "color_secondary")
TIER = "-"  # il colore del livello: nel file la chiave non c'e'
NOTHING = (nbt.COMPOUND, {})
USAGE = ("uso: python3 -I tools/client/preset_file.py write <file> <variante> <giocatore> "
         "<preset>:<primario>/<secondario>...  oppure  read <file> <giocatore>")


def fail(message, code):
    print(f"ERRORE: {message}", file=sys.stderr)
    sys.exit(code)


def offline_uuid(player):
    """L'UUID di un giocatore su un server che non autentica: l'MD5 di "OfflinePlayer:<nome>", in versione 3."""
    digest = hashlib.md5(f"OfflinePlayer:{player}".encode(), usedforsecurity=False).digest()
    return str(uuid.UUID(bytes=digest, version=3))


def write(path, variant, player, *specs):
    if variant not in DATA_VERSIONS:
        fail(f"variante sconosciuta '{variant}' (varianti: {' '.join(DATA_VERSIONS)})", 2)
    presets = {}
    for spec in specs:
        match = re.fullmatch(r"([1-3]):([0-9A-Fa-f]{6}|-)/([0-9A-Fa-f]{6}|-)", spec)
        if not match:
            fail(f"preset '{spec}': si scrive <1, 2 o 3>:<RRGGBB o ->/<RRGGBB o ->, per esempio 3:3C44AA/-", 2)
        name = PRESETS[int(match[1]) - 1]
        if name in presets:
            fail(f"il preset {match[1]} e' dato due volte", 2)
        pair = {key: (nbt.INT, int(rgb, 16)) for key, rgb in zip(COLOURS, match.groups()[1:]) if rgb != TIER}
        presets[name] = (nbt.COMPOUND, {slot: (nbt.COMPOUND, pair) for slot in SLOTS})
    nbt.write(path, {
        "data": (nbt.COMPOUND, {
            "schema": (nbt.INT, SCHEMA),
            "players": (nbt.COMPOUND, {offline_uuid(player): (nbt.COMPOUND, presets)})}),
        "DataVersion": (nbt.INT, DATA_VERSIONS[variant])})


def entries(tag, where, known=None):
    """Le voci di un compound, che non ne deve avere altre oltre a quelle note, se si dicono."""
    if tag is None or tag[0] != nbt.COMPOUND:
        raise ValueError(f"{where} manca, o non e' un compound")
    others = sorted(set(tag[1]) - set(known)) if known else []
    if others:
        raise ValueError(f"{where} ha voci che il formato non ha: {' '.join(others)}")
    return tag[1]


def colour(tag, where):
    """Un colore come lo si scrive: sei cifre esadecimali, o TIER se la chiave non c'e'."""
    if tag is None:
        return TIER
    if tag[0] != nbt.INT or not 0 <= tag[1] <= 0xFFFFFF:
        raise ValueError(f"{where} non e' un colore, un intero di 24 bit: {tag}")
    return f"{tag[1]:06X}"


def preset_line(number, preset, where):
    """La riga di un preset: gli slot che ha, nell'ordine di SLOTS, ognuno con i suoi due colori."""
    slots = entries(preset, where, SLOTS)
    pairs = []
    for slot in SLOTS:
        if slot in slots:
            pair = entries(slots[slot], f"{where}.{slot}", COLOURS)
            pairs.append(f"{slot}=" + "/".join(colour(pair.get(key), f"{where}.{slot}.{key}") for key in COLOURS))
    return f"{number} {' '.join(pairs) or 'empty'}"


def read(path, player):
    where = f"{path}: data"
    data = entries(nbt.read(path).get("data"), where, ("schema", "players"))
    if data.get("schema") != (nbt.INT, SCHEMA):
        raise ValueError(f"{where}.schema non e' {SCHEMA}: {data.get('schema')}")
    players = entries(data.get("players"), f"{where}.players")
    key = offline_uuid(player)
    where += f".players.{key}"
    presets = entries(players.get(key, NOTHING), where, PRESETS)
    lines = [preset_line(n, presets.get(name, NOTHING), f"{where}.{name}") for n, name in enumerate(PRESETS, 1)]
    print("\n".join(lines))


def main(args):
    if len(args) >= 5 and args[0] == "write":
        action = write
    elif len(args) == 3 and args[0] == "read":
        action = read
    else:
        fail(USAGE, 2)
    try:
        action(*args[1:])
    except (OSError, ValueError) as problem:
        fail(problem, 1)


if __name__ == "__main__":
    main(sys.argv[1:])
