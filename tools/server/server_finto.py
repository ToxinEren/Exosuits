#!/usr/bin/env python3
"""Un server dedicato finto, per provare server.sh senza il gioco: lo avvia il "gradlew" finto di prova.sh come se fosse
"./gradlew --console=plain :<variante>:runServer". Lavora in versions/<variante>/run, scrive la console e latest.log
nelle forme del loader, crea il mondo e la config se mancano, legge il registro dei telai e crea le entita' che mancano
dopo un secondo, salva e rilegge le entita', e capisce i pochi comandi che server.sh manda.

FINTO=<difetto> gli fa sbagliare una cosa; i difetti che riguardano un solo avvio dicono quale (il primo avvio di un
mondo senza registro, quello in cui le entita' nascono, quello in cui si rileggono).
"""
import json
import os
import re
import signal
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.dirname(HERE))

import nbt  # noqa: E402
import telai  # noqa: E402

difetto = os.environ.get("FINTO", "")
variante = next(a for a in sys.argv[1:] if a.endswith(":runServer")).split(":")[1]
fabric = variante.endswith("-fabric")
os.chdir(os.path.join(os.environ["EXO_SERVER_ROOT"], "versions", variante, "run"))
for cartella in ("logs", "config"):
    os.makedirs(cartella, exist_ok=True)
registro = os.path.join("world", "data", telai.NOME)
avvio = "vecchio" if not os.path.exists(registro) else "rilegge" if os.path.exists("world/entita.json") else "nascono"
latest = open("logs/latest.log", "w", encoding="utf-8")


def scrivi(messaggio, livello="INFO", chi="Minecraft", dove="tutto"):
    giorno, ora = time.strftime("%d%b%Y %H:%M:%S").split()
    testa = f"[{ora}] [Server thread/{livello}] "
    corpo = f"({chi}) {messaggio}" if fabric else f"[{chi}/]: {messaggio}"
    if dove in ("tutto", "console"):
        print(testa + corpo, flush=True)
    if dove in ("tutto", "log"):
        datata = testa if fabric else f"[{giorno} {ora}.123] [Server thread/{livello}] "
        latest.write(datata + corpo + "\n")
        latest.flush()


print(f"> Task :{variante}:runServer", flush=True)
if difetto == "esce-prima":
    scrivi("Failed to start the minecraft server", "ERROR")
    sys.exit(1)

# la config: scritta se manca, mai riscritta
CONFIG = "config/redstone_exoframes.json"
if not os.path.exists(CONFIG):
    with open(os.path.join(os.environ["EXO_SERVER_ROOT"], "config-nuova.json"), encoding="utf-8") as f:
        testo = f.read()
    if difetto == "senza-heavy":
        testo = testo[:testo.index(",\n  \"heavy\"")] + "\n}"
    if difetto == "senza-tinte":
        testo = re.sub(r',\n    "\w+DyesPerRegion": 1', "", testo)
    if difetto == "una-tinta":
        testo = testo.replace(',\n    "presetDyesPerRegion": 1', "")
    if difetto == "predefinito-cambiato":
        testo = testo.replace('"exitHoldSeconds": 1', '"exitHoldSeconds": 2')
    if difetto == "pesante-cambiato":
        testo = testo.replace('"consumptionMultiplier": 3.0', '"consumptionMultiplier": 2.0')
    with open(CONFIG, "w", encoding="utf-8") as f:
        f.write(testo)
else:
    if difetto == "config-avviso":
        scrivi(f"Config file {CONFIG}: heavy: missing section, using the defaults", "WARN", "Redstone Exoframes")
    if difetto == "config-informa":
        scrivi(f"Config file {CONFIG}: read", "INFO", "Redstone Exoframes")
    if difetto == "config-riscritta":
        with open(CONFIG, "a", encoding="utf-8") as f:
            f.write("\n")
    if difetto == "config-cambiata":
        with open(CONFIG, encoding="utf-8") as f:
            testo = f.read()
        with open(CONFIG, "w", encoding="utf-8") as f:
            f.write(testo.replace('"exitHoldSeconds": 1', '"exitHoldSeconds": 2'))
    if difetto == "config-tronca":
        os.truncate(CONFIG, os.path.getsize(CONFIG) - 1)
    if difetto == "config-tolta":
        os.remove(CONFIG)
    if difetto == "config-temporaneo":
        open("config/redstone_exoframes.json-123.tmp", "w").close()

scrivi("Redstone Exoframes init (redstone_exoframes)", chi="Redstone Exoframes")
if fabric and difetto != "senza-correttore":
    for tipo in ("exoframe", "heavy_exoframe"):
        scrivi(f"No data fixer registered for {tipo}", "ERROR")
if difetto == "avviso-log":
    scrivi("Skipping corrupt placed frame x", "WARN", "Redstone Exoframes", "log")
if difetto == "avviso-console":
    scrivi("Skipping corrupt placed frame x", "WARN", "Redstone Exoframes", "console")
if difetto == "avviso-riletto" and avvio == "rilegge":
    scrivi("java.lang.IllegalStateException: at com.toxineren.exoframes.entity.ExoframeEntity", "ERROR")
if difetto == "senza-done":
    while True:
        time.sleep(1)

# il mondo: il punto di nascita in un chunk dalle coordinate negative
if not os.path.exists("world/level.dat"):
    os.makedirs("world", exist_ok=True)
    posto = {"SpawnX": -400, "SpawnY": 81, "SpawnZ": -304, "DataVersion": 3465 if "1.20.1" in variante else 3955}
    nbt.write("world/level.dat", {"Data": (nbt.COMPOUND, {k: (nbt.INT, n) for k, n in posto.items()})})


def leggi_registro():
    if not os.path.exists(registro):
        return None
    radice = nbt.read(registro)
    dati = radice["data"][1]
    if "frames" in dati:  # le voci dello schema 1 diventano telai indossati: il file si riscrive
        for giocatore, voce in dati.pop("frames")[1].items():
            dati["worn"][1][giocatore] = (nbt.COMPOUND, {"id": (nbt.INT_ARRAY, (1, 2, 3, 4)), "state": voce})
        if difetto == "pezzo-perso" or difetto == "pezzo-perso-dopo" and avvio == "rilegge":
            primo = sorted(dati["placed"][1])[0]
            del dati["placed"][1][primo][1]["state"][1]["pieces"][1]["helmet"]
        if difetto != "non-riscrive":
            nbt.write(registro, radice)
    return dati


dati = leggi_registro()
entita = []
if avvio == "rilegge":
    with open("world/entita.json", encoding="utf-8") as f:
        entita = json.load(f)
    if difetto in ("telaio-perso", "telaio-rifatto"):
        entita = [e for e in entita if e["tipo"] != "heavy_exoframe"]
    if difetto == "telaio-doppio":
        entita.append(dict(entita[0], identita=[9, 9, 9, 9]))
    if difetto == "telaio-spostato":
        entita[0]["posto"][1] += 1
partenza = time.time()


def riallinea():
    """Le entita' che mancano nascono dal registro, dopo un secondo."""
    if dati is None or time.time() - partenza < 1:
        return
    for chiave, (_, record) in dati["placed"][1].items():
        tipo = "heavy_exoframe" if "build" in record["state"][1] else "exoframe"
        identita = list(telai.interi(telai.uuid.UUID(chiave)))
        if any(e["identita"] == identita for e in entita):
            continue
        if difetto == "telaio-mai" and tipo == "heavy_exoframe" or difetto == "telaio-perso" and avvio == "rilegge":
            continue
        entita.append({"tipo": tipo, "identita": identita, "posto": list(record["pos"][1][1]), "etichette": []})


def scegli(selettore):
    voci = dict(p.split("=", 1) for p in re.findall(r"(?:[^,{\[]|\{[^}]*\})+", selettore))
    trovate = [e for e in entita if voci["type"] == "redstone_exoframes:" + e["tipo"]]
    if "x" in voci:
        trovate = [e for e in trovate if e["posto"] == [float(voci[k]) for k in "xyz"]]
    if "tag" in voci:
        trovate = [e for e in trovate if voci["tag"] in e["etichette"]]
    if "nbt" in voci:
        numeri = [int(n) for n in re.search(r"\[I;([-0-9,]+)\]", voci["nbt"]).group(1).split(",")]
        trovate = [e for e in trovate if e["identita"] == numeri]
    return trovate


scrivi("Done (1.234s)! For help, type \"help\"", chi="Minecraft" if fabric else "minecraft/DedicatedServer")
if difetto == "crolla" and avvio == "vecchio":
    # come il gioco: l'eccezione di un tick, il rapporto, il salvataggio, e l'uscita e' 0
    scrivi("Encountered an unexpected exception", "ERROR")
    for riga in ("net.minecraft.ReportedException: Exception ticking world",
                 "\tat net.minecraft.server.MinecraftServer.tickChildren",
                 "Caused by: java.lang.OutOfMemoryError: Java heap space"):
        print(riga, flush=True)
        latest.write(riga + "\n")
    scrivi("This crash report has been saved to: crash-reports/crash-server.txt", "ERROR")
    scrivi("Stopping server")
    scrivi("ThreadedAnvilChunkStorage: All dimensions are saved")
    sys.exit(0)
if difetto == "sordo":
    signal.signal(signal.SIGTERM, signal.SIG_IGN)
for riga in sys.stdin:
    riga = riga.strip()
    riallinea()
    if difetto == "sordo" or difetto == "muto" and riga != "stop":
        continue
    if riga == "stop":
        scrivi("Stopping the server")
        break
    if riga == "save-all flush":
        scrivi("Saving the game (this may take a moment!)")
        scrivi("Unable to save the game (is there enough disk space?)" if difetto == "non-salva" else "Saved the game")
    elif riga == "time query gametime":  # un secondo vale 400 tick
        scrivi(f"The time is {0 if difetto == 'tempo-fermo' else int(400 * (time.time() - partenza))}")
    elif m := re.fullmatch(r"execute if entity @e\[(.*)\]", riga):
        n = len(scegli(m.group(1)))
        scrivi(f"Test passed, count: {n}" if n else "Test failed")
    elif m := re.fullmatch(r"tag @e\[(.*)\] add (\w+)", riga):
        for e in (scelte := scegli(m.group(1))):
            if difetto != "etichetta-persa":
                e["etichette"].append(m.group(2))
        scrivi(f"Added tag '{m.group(2)}' to Exoframe" if scelte else "No entity was found")
    else:
        scrivi(f"Unknown or incomplete command, see below for error: {riga}")
if dati is not None:
    with open("world/entita.json", "w", encoding="utf-8") as f:
        json.dump(entita, f)
scrivi("ThreadedAnvilChunkStorage: All dimensions are saved")
sys.exit(1 if difetto == "uscita-1" else 0)
