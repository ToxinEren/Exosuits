#!/usr/bin/env python3
"""Due telai piazzati nel registro di un mondo, uno di oggi e uno pesante, con i sei pezzi, alcuni dipinti, e una cella;
e la prova che il server li ha letti per intero, colori compresi (design M4 §21.9). Il server deve essere fermo.

    python3 -I tools/server/telai.py scrivi <mondo>
        scrive data/redstone_exoframes_frames.dat e stampa una riga per telaio, "<tipo> <x> <y> <z> <UUID come
        nell'NBT>", per i selettori della console
    python3 -I tools/server/telai.py aggiungi <mondo>
        aggiunge al file che il server ha scritto un'altra voce dello schema 1, di un altro giocatore, senza toccare il
        resto, e stampa quante sono
    python3 -I tools/server/telai.py controlla <mondo> <n>
        esce con 0 se il file, riscritto dal server, ha gli stessi due record e le <n> voci dello schema 1 scritte
        finora sono telai indossati; stampa una riga per telaio, con le durabilita', i colori e la cella

Perche' il file e non un comando: dalla console un telaio non si piazza. "/exoframe debug place" vuole un giocatore, e
un'entita' evocata con "summon" senza un record nel registro si elimina al suo primo tick. Il registro e' la verita', e
l'entita' la sua vista: dal record la crea il riallineamento, entro dieci secondi.

I record hanno la forma di quelli che il mod scrive da se' (FrameStateCodec, PieceTags e FrameRegistryFormat). I valori
non sono i predefiniti: pezzi usati, colori, una cella a 7777 RE, un orientamento, cosi' un campo che il server non
legge si vede. Le chiavi sono scritte per esteso: un nome cambiato nel mod farebbe perdere i colori dei telai gia'
salvati, e qui si vedrebbe.

Il server riscrive il file solo se il registro e' cambiato, e qui nessuno lo cambia. Percio' c'e' anche una voce della
sezione "frames", lo stato per giocatore dello schema 1: il mod ne fa un telaio indossato con un'identita' nuova e segna
il registro da salvare. Il file che si controlla dopo e' allora scritto dal mod, da cio' che ha in memoria: la voce e'
diventata un telaio indossato, e i due piazzati devono essere quelli di prima. Vale per ogni avvio: prima del secondo
"aggiungi" mette un'altra voce, senno' il file che si controlla dopo sarebbe ancora quello del primo server, e non
direbbe nulla di cio' che il secondo ha letto.

I telai stanno nel chunk del punto di nascita del mondo, che il server tiene caricato senza giocatori: a mezz'aria o
dentro la pietra, non importa, un telaio non si muove e il suo posto lo decide il registro.
"""
import os
import struct
import sys
import uuid

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))

import nbt  # noqa: E402

NOME = "redstone_exoframes_frames.dat"
COLORI = ("color_primary", "color_secondary")
# I pezzi dipinti, con i due colori nell'ordine di COLORI; None e' una chiave assente, il colore del livello. Il telaio
# di oggi ne ha tre, in due colori; il pesante una gamba, con il solo secondario, che le gambe del telaio di oggi non
# hanno (design M4 §21.3). I colori sono tutti diversi, e uno e' 0, il nero, che non e' un colore assente.
DI_OGGI = {"helmet": (0x3A6EA5, 0xC86432), "torso": (0x000000, 0xFFFFFF), "left_arm": (0x1E7D4B, 0x5A2D82)}
PESANTE = {"left_leg": (None, 0xA53A6E)}
# (tipo dell'entita', identita', x e z nel chunk del punto di nascita, orientamento, corporatura scritta nello stato,
# pezzi dipinti)
TELAI = (
    ("exoframe", uuid.UUID("9a000000-0000-4000-8000-000000000001"), 4.5, 8.5, 90.0, None, DI_OGGI),
    ("heavy_exoframe", uuid.UUID("9a000000-0000-4000-8000-000000000002"), 11.5, 8.5, -45.0, "heavy", PESANTE),
)
# un giocatore che non esiste: il proprietario dei telai, e quello della prima voce dello schema 1
GIOCATORE = uuid.UUID("9a000000-0000-4000-8000-0000000000ff")


def altri(quante):
    """I giocatori delle prime <quante> voci dello schema 1: GIOCATORE e poi, contando all'indietro, uno per avvio."""
    return [str(uuid.UUID(int=GIOCATORE.int - n)) for n in range(quante)]


SLOT = ("helmet", "torso", "left_arm", "right_arm", "left_leg", "right_leg")


# --- i record ---------------------------------------------------------------------------------------------------------
def interi(u):
    return struct.unpack(">4i", u.bytes)


VUOTA = (nbt.LIST, (0, []))


def stato(corporatura, dipinti):
    pezzi = {}
    for n, slot in enumerate(SLOT):
        pezzo = {
            "tier": (nbt.STRING, "scrap"), "durability": (nbt.INT, 171 + n), "max_durability": (nbt.INT, 180),
            "modules": VUOTA, "carry_milli": (nbt.INT, 0)}
        for chiave, colore in zip(COLORI, dipinti.get(slot, ())):
            if colore is not None:
                pezzo[chiave] = (nbt.INT, colore)
        pezzi[slot] = (nbt.COMPOUND, pezzo)
    s = {
        "pieces": (nbt.COMPOUND, pezzi),
        "cell": (nbt.COMPOUND, {"energy": (nbt.INT, 7777), "capacity": (nbt.INT, 10000)}),
        "active": VUOTA, "reinforced": (nbt.BYTE, 0), "owner": (nbt.INT_ARRAY, interi(GIOCATORE)),
        "unlocked": (nbt.BYTE, 0)}
    if corporatura:
        s["build"] = (nbt.STRING, corporatura)
    return s


def dipinti_di(pezzi):
    """I pezzi dipinti fra quelli di un record: "<slot>=<primario>/<secondario>", con - per un colore assente."""
    detti = []
    for slot, (_, pezzo) in pezzi.items():
        coppia = [f"{pezzo[chiave][1]:06X}" if chiave in pezzo else "-" for chiave in COLORI]
        if coppia != ["-", "-"]:
            detti.append(f"{slot}={'/'.join(coppia)}")
    return " ".join(sorted(detti))


def nascita(mondo):
    """x, y e z del punto di nascita e la versione dei dati, da level.dat."""
    dati = nbt.read(os.path.join(mondo, "level.dat"))["Data"][1]
    return [dati[k][1] for k in ("SpawnX", "SpawnY", "SpawnZ", "DataVersion")]


def piazzati(mondo):
    """I due record come vanno nella sezione "placed", e le righe da stampare."""
    x0, y, z0, _ = nascita(mondo)
    record, righe = {}, []
    for tipo, identita, dx, dz, giro, corporatura, dipinti in TELAI:
        posto = [(x0 >> 4) * 16 + dx, float(y), (z0 >> 4) * 16 + dz]
        record[str(identita)] = (nbt.COMPOUND, {
            "state": (nbt.COMPOUND, stato(corporatura, dipinti)), "stowed": VUOTA,
            "dim": (nbt.STRING, "minecraft:overworld"), "pos": (nbt.LIST, (nbt.DOUBLE, posto)),
            "yaw": (nbt.FLOAT, giro)})
        numeri = ",".join(map(str, interi(identita)))
        righe.append(f"{tipo} {posto[0]} {posto[1]} {posto[2]} [I;{numeri}]")
    return record, righe


def schema_1(giocatore):
    """La sezione "frames" con la voce di un giocatore, un telaio indossato senza pezzi."""
    voce = {"pieces": (nbt.COMPOUND, {}), "active": VUOTA, "reinforced": (nbt.BYTE, 0), "unlocked": (nbt.BYTE, 0)}
    return nbt.COMPOUND, {str(giocatore): (nbt.COMPOUND, voce)}


def comando_scrivi(mondo):
    file = os.path.join(mondo, "data", NOME)
    if os.path.exists(file):
        sys.exit(f"KO: {file} c'e' gia'")
    record, righe = piazzati(mondo)
    os.makedirs(os.path.dirname(file), exist_ok=True)
    nbt.write(file, {
        "data": (nbt.COMPOUND, {
            "schema": (nbt.INT, 2), "worn": (nbt.COMPOUND, {}), "placed": (nbt.COMPOUND, record),
            "frames": schema_1(GIOCATORE)}),
        "DataVersion": (nbt.INT, nascita(mondo)[3])})
    print("\n".join(righe))


def comando_aggiungi(mondo):
    file = os.path.join(mondo, "data", NOME)
    radice = nbt.read(file)
    dati = radice["data"][1]
    quante = len(dati["worn"][1]) + 1
    if "frames" in dati or set(dati["worn"][1]) != set(altri(quante - 1)):
        sys.exit(f"KO: {file} non e' come lo lascia un server di questa prova: {sorted(dati)}, "
                 f"{sorted(dati['worn'][1])}")
    dati["frames"] = schema_1(altri(quante)[-1])
    nbt.write(file, radice)
    print(quante)


def comando_controlla(mondo, quante):
    file = os.path.join(mondo, "data", NOME)
    if not os.path.exists(file):
        sys.exit(f"KO: {file} non c'e'")
    dati = nbt.read(file)["data"][1]
    problemi = []
    if "frames" in dati or set(dati["worn"][1]) != set(altri(int(quante))):
        problemi.append("il file non l'ha riscritto il server: la voce dello schema 1 non e' un telaio indossato")
    attesi = piazzati(mondo)[0]
    letti = dati["placed"][1]
    for chiave in sorted(set(attesi) | set(letti)):
        if chiave not in letti:
            problemi.append(f"manca il record piazzato {chiave}")
        elif chiave not in attesi:
            problemi.append(f"un record piazzato in piu': {chiave}")
        elif letti[chiave] != attesi[chiave]:
            problemi.append(f"il record piazzato {chiave} e' cambiato: {letti[chiave][1]}")
    if problemi:
        sys.exit("KO: " + "; ".join(problemi))
    for tipo, identita, *_ in TELAI:
        s = letti[str(identita)][1]["state"][1]
        pezzi = " ".join(f"{k}={p[1]['durability'][1]}" for k, p in sorted(s["pieces"][1].items()))
        print(f"{tipo}: {len(s['pieces'][1])} pezzi ({pezzi}), colori {dipinti_di(s['pieces'][1])}, "
              f"cella {s['cell'][1]['energy'][1]} RE")


if __name__ == "__main__":
    comando = {
        ("scrivi", 3): comando_scrivi, ("aggiungi", 3): comando_aggiungi, ("controlla", 4): comando_controlla,
    }.get((sys.argv[1] if len(sys.argv) > 1 else "", len(sys.argv)))
    if comando is None:
        sys.exit("uso: python3 -I tools/server/telai.py scrivi|aggiungi <mondo> oppure controlla <mondo> <quante voci>")
    comando(*sys.argv[2:])
