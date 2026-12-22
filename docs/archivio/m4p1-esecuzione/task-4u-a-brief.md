# Task 4u-a: le prove della prima unione

Questo task non è una sezione del piano: lo scrive chi coordina dalla sezione "Se si divide in due unioni" del piano (`docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md`, in fondo), "La prima unione", e dagli Step 1-4 del Task 9. Chi coordina ha deciso di unire la 4p-1 a `main` in due metà, la prima dopo il Task 4 (design exoframe pesante §6.1, "Se il limite settimanale lo chiede"); il proprietario è d'accordo. Questo task fa le prove sulle quattro varianti che la prima unione vuole e gli scatti di riferimento; i documenti (la prima checklist, gli indici, i riporti) sono del Task 4u-b, dopo di questo.

Valgono i Global Constraints del piano e le sue sezioni generali, in particolare "Client vero" (una sola esecuzione di Gradle, del client vero o di un server dedicato alla volta; i comandi lunghi come dice l'incarico). Il piano senza le sezioni dei task sta in `/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/contesto-comune.md`.

Stato di partenza: i Task 1a-1d e 2-4 sono committati (il pesante si indossa e si piazza con il comando di debug, ha la sua grandezza sui due lati, il tipo `heavy_exoframe`, il riquadro, l'uscita, la morte, l'ingresso, la raccolta e l'oggetto `heavy_exoframe`); 462 JUnit e 295 test in mondo per variante. Nel Task 1d `m4p1_shots.sh`, `m3a_shots.sh` e `m4d_shots.sh` sono passati sulle quattro varianti a `381e2ff`; i valori misurati allora sono in `tools/client/README.md` (paragrafo di `m4p1_shots.sh`) e in testa allo script.

## Step 1: `m4p1_shots.sh` sulle quattro varianti

Una variante alla volta, nell'ordine 1.21.1-neoforge, 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric:

```bash
EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>
```

Expected: `OK <variante>` su ciascuna, ogni `execute` riuscito, `log-check.txt` vuoto (copre anche il modello dell'oggetto `heavy_exoframe`, che il gioco carica all'avvio e che nessuna esecuzione aveva ancora caricato: un modello mancante darebbe un avviso con l'id). Si confrontano i valori stampati (sagoma, indossato, cella, mosso) con quelli del README: un valore diverso si scrive nel rapporto. Le soglie e i riquadri non si cambiano: se un controllo non passa su una variante, il task si ferma (stato BLOCKED) con gli scatti, `rcon.log`, i log e il controllo che non passa, e decide chi coordina. Le cartelle stanno nel blocco appunti (mai nel repository).

## Step 2: le sequenze di oggi sulle quattro varianti

Design §2.6: il telaio di oggi è quello di prima. `m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a`, `m4b`, `m4c`, `m4d` (`tools/client/<nome>_shots.sh`), sulle quattro varianti, una esecuzione alla volta:

```bash
EXO_ACCEPT_EULA=true bash tools/client/<nome>_shots.sh <variante> <cartella>
```

Expected: `OK <variante>` su ciascuna, con le soglie di oggi; i loro scatti di riferimento non si rifanno. Durate dal README (circa): `m3a` 8,5-10 minuti, `m3b`, `m3c`, `m3c_rules` 2, `m3c2` 1,5, `m3d` 3,5, `m4a` 3, `m4b` poco più di 3, `m4c` 6, `m4d` 4. Una sequenza che non passa: si guarda perché (gli scatti, il controllo) e, se non è un caso già scritto nel README come innocuo, il task si ferma come nello Step 1.

## Step 3: il server dedicato

Sulle quattro varianti, una alla volta (Task 9, Step 3 del piano): `eula=true` in `versions/<v>/run/eula.txt` (l'accettazione dell'EULA di Minecraft per il server locale di prova); prima di ogni avvio `rm -rf versions/<v>/run/world` (fuori dal repository); nessun file di config (i predefiniti); `./gradlew --console=plain :<v>:runServer` fino a `Done (`, poi `stop`. Expected, letto dopo `stop`: `python3 -I tools/check_log.py client --variant <v> versions/<v>/run/logs/latest.log` non stampa nulla ed esce con 0; `grep -c 'InvalidInjectionException\|Mixin apply' versions/<v>/run/logs/latest.log` dà 0 (la configurazione di Fabric non ha mixin del server).

## Step 4: gli scatti di riferimento

Da `1.20.1-forge` e `1.21.1-neoforge`, dalle cartelle dello Step 1, gli scatti `piazzato-pesante`, `piazzato-oggi`, `indossato-pesante`, `cella-buio`, senza metadati:

```bash
convert <cartella>/<scatto>.png -strip -define png:exclude-chunks=date,time docs/test-in-gioco/m4p1-screenshot/<variante>-<scatto>.png
```

Otto file. Poi il controllo dei chunk, che non deve stampare nulla:

```bash
python3 -I -c 'import struct, sys
for f in sys.argv[1:]:
    d = open(f, "rb").read(); i = 8; kinds = []
    while i < len(d):
        n = struct.unpack(">I", d[i:i + 4])[0]; kinds.append(d[i + 4:i + 8]); i += 12 + n
    bad = [k for k in kinds if k in (b"tEXt", b"iTXt", b"zTXt", b"eXIf", b"tIME")]
    assert not bad, (f, bad)' docs/test-in-gioco/m4p1-screenshot/*.png
```

Si guardano uno per uno: il pesante grigio e intero (piazzato e indossato), il telaio di oggi più basso sugli stessi piedi, la cella rossa al buio; nessuna riga di chat negli scatti.

## Step 5: il commit

Se un valore misurato nello Step 1 è diverso da quello del README in modo che il README diventi falso, si corregge il paragrafo di `m4p1_shots.sh` in `tools/client/README.md` (con il valore e la variante); altrimenti il README non cambia. Poi:

```bash
git add docs/test-in-gioco/m4p1-screenshot
git commit -m "docs: gli scatti di riferimento della prima metà del pesante, dalle prove sulle quattro varianti"
```

(con `tools/client/README.md` aggiunto per nome solo se è cambiato). Nessun altro file cambia: niente codice, niente soglie, niente sequenze.

## Il rapporto

Per ogni esecuzione: la variante, l'uscita, la riga `OK`/`FAIL`, la durata, e per `m4p1_shots.sh` i valori dei quattro controlli; per il server le uscite di `check_log.py` e del `grep`; gli otto scatti guardati, con una riga su che cosa mostra ciascuno; ogni valore diverso da quello scritto nei README. Le uscite intere restano nel blocco appunti, con il percorso nel rapporto.
