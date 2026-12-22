# Rapporto: l'ondata di correzioni della prima unione della 4p-1

Stato: DONE_WITH_CONCERNS (tutte le voci fatte e provate; i dubbi, in fondo, sono scelte da guardare nella revisione e due frasi dello stesso tipo di `mosso` fuori dall'elenco). Ramo `m4p1-pesante`, BASE `32c0f7cff479b38e4790bd1403c7aedb30f71e75`, due commit sopra, non spinti:

- `52caa32` compat, frame, tools: i Javadoc del codec e del riallineamento, check_log.py con le righe datate,
  m4p1_shots.sh senza mosso (C1, C2, T1-T5: sette file);
- `8c3dada` docs: la checklist, il README e i riporti di design §11 dopo la revisione finale della prima metà della
  4p-1 (D1-D3: tre file).

Requisiti: `final-fix-brief.md` (questa cartella), con le sezioni dei revisori che cita. Nessun client avviato, nessun
push, nessun file in `graphify-out/` toccato, nessun `graphify update`. Le righe citate qui sotto sono quelle di
`8c3dada`.

## Codice (solo Javadoc)

- **C1.** `src/main/java/com/toxineren/exoframes/compat/impl/FrameStateCodec.java`:
  - `read` (`:105-108` del Javadoc): un `@throws IllegalArgumentException` per una corporatura (`NbtKeys#BUILD`) con un
    id che questa versione non conosce o con un valore che non e' una stringa (design exoframe pesante §2.3, §2.7): lo
    stato non nasce, e il registro conserva la voce grezza.
  - `readTrusted` (`:113-126`): la frase di prima ("cosi' un tag corrotto non fa lanciare `restoreModules`") ora dice
    che i moduli di un tag corrotto non fanno lanciare `restoreModules`, e subito dopo che una corporatura che non si
    legge fa lanciare anche questa lettura, come `read`; piu' lo stesso `@throws`, "come `read`".
  - Lo stile del `@throws` e' quello della casa (`ChargerBlockEntity`, `StationMenu`: la continuazione allineata sotto
    la descrizione); righe entro 120 colonne, apostrofi ASCII.
- **C2.** `src/main/java/com/toxineren/exoframes/frame/FrameRealign.java:30-32`, Javadoc della classe: dopo l'entita'
  senza record, "e cosi' quella del tipo sbagliato per il suo record, che il riallineamento poi ricrea come un'entita'
  che manca (il primo punto), del tipo della corporatura del record (design exoframe pesante §2.7)". Il meccanismo e'
  quello del codice: `ExoframeEntity.alignToRecord` (`:123-128`) si elimina con un tipo che non e' quello del record, e
  `check` la ricrea con `FramePlacement.spawnView` alla seconda verifica consecutiva, del tipo dal record.

## Strumenti

- **T1. `tools/check_log.py`.**
  - `:50-51`, `HEAD`: `^\[(?:[^\]\s]+ )?[0-9:.]+\] ` al posto di `^\[[0-9:.]+\] `, il resto della regola com'e'; il
    commento sopra (`:47-49`) dice la data facoltativa, una parola senza spazi in qualunque lingua.
  - `:52-54`, `LEVEL_LIKE` = `^\[[^\]]*\] \[[^\]]*/(TRACE|DEBUG|INFO|WARN|ERROR|FATAL)\]`; in `check` (`:152-156`) ogni
    record senza livello che ha quella forma e' un problema ("riga con livello in una forma che il controllo non legge:
    ..."), uno per riga, e il ciclo passa alla riga dopo. Una riga che comincia con `[` non e' mai una riga di traccia
    (`TRACE`), quindi arriva li' da sola. La guardia `recognised == 0` resta, con il messaggio che dice anche la data.
  - Docstring: `:11-18` le due forme del `latest.log` di Forge e NeoForge (le righe del lanciatore, all'inizio, con la
    sola ora; le altre con la data, per esempio `[18Dec2026 03:13:31.984]`, con il mese nella lingua della JVM; Fabric
    e l'uscita di Gradle solo l'ora); `:29-31` la guardia nuova.
  - I comandi, dalla radice del repository (`<t1>` = `<scratchpad>/final-fix/t1`, `<v>` la variante):
    - ogni log piantato e ogni `latest.log` pulito: `python3 -I tools/check_log.py client --variant <v> <log>`; per
      confronto `python3 -I <t1>/base/tools/check_log.py client --variant <v> <log>` (lo script e l'elenco della BASE,
      `git show 32c0f7c:tools/check_log.py` e `git show 32c0f7c:tools/log_allowlist.txt`);
    - i test in mondo: `python3 -I tools/check_log.py gametest --variant <v> versions/<v>/build/gametest/server.log`;
    - la console: `python3 -I tools/check_log.py client --variant <v> <log>` su `4u-a/server/<v>/gradle-runServer.txt`
      e su ogni `gradle-client.log` e `gradle-server.log` sotto `4u-a` (la variante presa dal percorso), con lo
      strumento nuovo e con quello della BASE, confrontando uscita e stampa;
    - ogni log piantato e' la copia pulita (`<t1>/logs/<v>-pulito.log`, da `4u-a/server/<v>/latest.log`) con una riga
      in fondo, quella stampata dopo il nome della prova qui sotto;
    - le righe datate nella console: `grep -h -c -E '^\[[^] ]+ [0-9:.]+\] '` sui log della console e sui quattro
      `server.log` dei test in mondo, sommate.
  - Le prove: script `prove.sh` nel blocco appunti (`<scratchpad>/final-fix/t1/`), copie dei quattro `latest.log` puliti
    del server dedicato del 4u-a con una riga piantata in fondo, il `check_log.py` del repository (che legge
    `tools/log_allowlist.txt` accanto a se') e, per confronto, quello della BASE con l'elenco della BASE accanto. Ambito
    e argomenti come nel passo del server dedicato del 4u-a (`client --variant <variante>`). Uscite (percorsi del blocco
    appunti accorciati in `<t1>`):

```
== 1.20.1-forge warn-datato: [18Dec2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.20.1-forge-warn-datato.log:146: riga non ammessa: [18Dec2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  base: uscita 0, 0 righe
== 1.20.1-forge warn-francese: [18déc.2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.20.1-forge-warn-francese.log:146: riga non ammessa: [18déc.2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  base: uscita 0, 0 righe
== 1.20.1-forge warn-tedesco: [18Dez.2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.20.1-forge-warn-tedesco.log:146: riga non ammessa: [18Dez.2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  base: uscita 0, 0 righe
== 1.20.1-forge solo-fabric: [18Dec2026 03:12:01.000] [main/ERROR] [net.minecraft.Util/]: No data fixer registered for heavy_exoframe
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.20.1-forge-solo-fabric.log: 1 volte la riga ammessa esattamente 0 volte: client | fabric=1,forge=0,neoforge=0 | No data fixer registered for heavy_exoframe | avvio del server e del client su Fabri
  base: uscita 0, 0 righe
== 1.20.1-forge forma-sconosciuta: [2026-12-18 03:12:01,000] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Starting minecraft server
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.20.1-forge-forma-sconosciuta.log:146: riga con livello in una forma che il controllo non legge: [2026-12-18 03:12:01,000] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Starting min
  base: uscita 0, 0 righe
== 1.20.1-forge forma-lanciatore: [03:12:01] [Server thread/INFO]: Starting minecraft server version 1.20.1
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.20.1-forge-forma-lanciatore.log:146: riga con livello in una forma che il controllo non legge: [03:12:01] [Server thread/INFO]: Starting minecraft server version 1.20.1
  base: uscita 0, 0 righe
== 1.21.1-neoforge warn-datato: (la stessa riga)
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.21.1-neoforge-warn-datato.log:107: riga non ammessa: [18Dec2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  base: uscita 0, 0 righe
== 1.21.1-neoforge warn-francese: (la stessa riga, 18déc.2026)
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.21.1-neoforge-warn-francese.log:107: riga non ammessa: [18déc.2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  base: uscita 0, 0 righe
== 1.21.1-neoforge warn-tedesco: (la stessa riga, 18Dez.2026)
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.21.1-neoforge-warn-tedesco.log:107: riga non ammessa: [18Dez.2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod
  base: uscita 0, 0 righe
== 1.21.1-neoforge solo-fabric: (la stessa riga del correttore di dati, datata)
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.21.1-neoforge-solo-fabric.log: 1 volte la riga ammessa esattamente 0 volte: client | fabric=1,forge=0,neoforge=0 | No data fixer registered for heavy_exoframe | avvio del server e del client su Fa
  base: uscita 0, 0 righe
== 1.21.1-neoforge forma-sconosciuta: (la stessa riga)
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.21.1-neoforge-forma-sconosciuta.log:107: riga con livello in una forma che il controllo non legge: [2026-12-18 03:12:01,000] [Server thread/INFO] [net.minecraft.server.MinecraftServer/]: Starting
  base: uscita 0, 0 righe
== 1.21.1-neoforge forma-lanciatore: (la stessa riga)
  nuovo: uscita 1, 1 righe
    <t1>/logs/1.21.1-neoforge-forma-lanciatore.log:107: riga con livello in una forma che il controllo non legge: [03:12:01] [Server thread/INFO]: Starting minecraft server version 1.20.1
  base: uscita 0, 0 righe
== i quattro latest.log puliti del server dedicato (4u-a), ambito client
-- 1.20.1-forge
  nuovo: uscita 0, 0 righe
-- 1.20.1-fabric
  nuovo: uscita 0, 0 righe
-- 1.21.1-fabric
  nuovo: uscita 0, 0 righe
-- 1.21.1-neoforge
  nuovo: uscita 0, 0 righe
== i quattro server.log dei test in mondo (versions/<variante>/build/gametest/server.log), ambito gametest
-- 1.20.1-forge (2026-12-17 23:59)
  nuovo: uscita 0, 0 righe
-- 1.20.1-fabric (2026-12-17 23:59)
  nuovo: uscita 0, 0 righe
-- 1.21.1-fabric (2026-12-17 23:59)
  nuovo: uscita 0, 0 righe
-- 1.21.1-neoforge (2026-12-18 00:00)
  nuovo: uscita 0, 0 righe
== l'uscita della console del server dedicato (4u-a/server/<variante>/gradle-runServer.txt), ambito client
-- 1.20.1-forge
  nuovo: uscita 0, 0 righe
-- 1.20.1-fabric
  nuovo: uscita 0, 0 righe
-- 1.21.1-fabric
  nuovo: uscita 0, 0 righe
-- 1.21.1-neoforge
  nuovo: uscita 0, 0 righe
== ogni gradle-client.log e gradle-server.log sotto 4u-a, ambito client, nuovo e base
  170 log; uscita diversa da 0: nuovo 0, base 0; stessa uscita e stessa stampa: 170
== righe con la data (forma di Forge e NeoForge) nei log della console: deve essere 0
0
0
```

  - In piu': un log vuoto fa ancora fallire per la guardia di prima (uscita 1, "nessuna riga con livello nella forma
    attesa ([ora] [thread/LIVELLO] ..., con o senza la data davanti all'ora) su 0 righe: ...").
  - Lettura: ogni riga piantata fa fallire il controllo corretto e passava in silenzio con quello della BASE (la prova
    distingue); la riga solo di Fabric fallisce per il conteggio esatto `forge=0`/`neoforge=0`; le due forme
    sconosciute (data con spazio e virgola; la forma del lanciatore del PC, `[ora] [thread/LIVELLO]: messaggio`)
    falliscono per la guardia, anche a livello INFO. I quattro `latest.log` puliti, i quattro `server.log` dei test in
    mondo (dell'ultima corsa sull'HEAD del Task 4), le quattro uscite della console del server dedicato e tutti i 170
    `gradle-client.log`/`gradle-server.log` delle cartelle del 4u-a passano, senza stampa; sui 170 il controllo
    corretto stampa ed esce come quello della BASE. Le righe datate sono solo nei `latest.log`: 0 nei log della console.

- **T2. `tools/client/m4p1_shots.sh`.**
  - `mosso` tolto: la voce della testa (era `:77-79`), il controllo in `checks` (era `:355-360`) e la variabile
    `moved` fra i `local` (`:299`). Al suo posto, in testa (`:77-78`), una riga: "Il riquadro del client in movimento
    non ha ancora un controllo che possa fallire: in creativa il server non scrive mai "moved wrongly" e rimanda
    indietro in silenzio un client che urta (design exoframe pesante §11)". Senza `mosso` lo script non legge piu'
    `server.log`: corrette le frasi che lo dicevano, `:3` ("i controlli ... sugli scatti con arm_measure.sh"), `:60`
    ("Controlli dopo l'esecuzione, sugli scatti (arm_measure.sh)"), `:104-105` ("rifa' i controlli sugli scatti che la
    cartella ha gia'") e la riga di sezione `:262` ("controlli sugli scatti", larga come le altre). La testa non aveva
    un conto dei controlli in numero; i controlli ora sono tre (`sagoma`, `indossato`, `cella`).
  - Solo controlli (`:253-256`): con `M4P1_SOLO_CONTROLLI=1` un `log-check.txt` che manca e' un problema, "esecuzione
    A: manca <cartella>/log-check.txt, l'esecuzione non e' arrivata al controllo dei log", prima del ramo di quello non
    vuoto, che resta; la testa (`:105-107`) lo dice.
  - `:45-46`: "34 e' la prima delle inclinazioni provate (30, 32, 34) con i piedi del pesante nello scatto".
  - `:86-88`: barra, mano e mirino "nessuno dei quali e' rosso lampada, tranne di giorno su 1.20.1-fabric un pixel del
    bordo della mano (vedi CELL_MIN)".
  - `:97-99`: "I riquadri e i rapporti misurati sono uguali sulle quattro varianti in cio' che i controlli ne leggono
    (di WORN_RECT la riga in cima e quella in fondo: vedi sotto)".
  - `:144-147` (`WORN_RECT`): "misurato 274x303+343+220, 20321 pixel; poi, sulle quattro varianti, da 20232 a 20361
    pixel, con la riga in cima e quella in fondo sempre queste, e una volta su 1.21.1-fabric 284x303+333+220, 20232
    pixel, per un pixel del braccio sinistro: le braccia oscillano), di cui il controllo legge solo la riga in cima e
    quella in fondo". I numeri sono quelli delle righe `ok indossato` del 4u-a (20238, 20361, 20361, 20232).
  - `bash -n` pulito; nessuna riga oltre 120 caratteri; shellcheck non c'e' su questa macchina.
  - Le prove (nessun client avviato; prima una copia di riserva delle cartelle, `<scratchpad>/final-fix/t2/m4p1-copia`,
    che alla fine e' identica alle cartelle del 4u-a con `diff -r`):

```
$ M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.21.1-neoforge <scratchpad>/4u-a/m4p1/1.21.1-neoforge
ok sagoma: piazzato-pesante pixel=26430 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344
ok indossato: indossato-pesante magenta=20238 riquadro=274x303+343+220; indossato-oggi magenta=20326 riquadro=290x231+335+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522
ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=600 riquadro=50x12+455+229
OK 1.21.1-neoforge: scatti in <scratchpad>/4u-a/m4p1/1.21.1-neoforge (esecuzione saltata, solo i controlli)
uscita 0
$ M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.20.1-forge <scratchpad>/4u-a/m4p1/1.20.1-forge-2
ok sagoma: piazzato-pesante pixel=26426 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344
ok indossato: indossato-pesante magenta=20361 riquadro=274x303+343+220; indossato-oggi magenta=20386 riquadro=290x231+335+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522
ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=600 riquadro=50x12+455+229
OK 1.20.1-forge: scatti in <scratchpad>/4u-a/m4p1/1.20.1-forge-2 (esecuzione saltata, solo i controlli)
uscita 0
$ M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.20.1-fabric <scratchpad>/4u-a/m4p1/1.20.1-fabric
ok sagoma: piazzato-pesante pixel=26426 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344
ok indossato: indossato-pesante magenta=20361 riquadro=274x303+343+220; indossato-oggi magenta=20612 riquadro=290x231+335+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522
ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=601 riquadro=218x158+455+229
OK 1.20.1-fabric: scatti in <scratchpad>/4u-a/m4p1/1.20.1-fabric (esecuzione saltata, solo i controlli)
uscita 0
$ M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.21.1-fabric <scratchpad>/4u-a/m4p1/1.21.1-fabric
ok sagoma: piazzato-pesante pixel=26430 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344
ok indossato: indossato-pesante magenta=20232 riquadro=284x303+333+220; indossato-oggi magenta=20656 riquadro=289x231+336+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522
ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=600 riquadro=50x12+455+229
OK 1.21.1-fabric: scatti in <scratchpad>/4u-a/m4p1/1.21.1-fabric (esecuzione saltata, solo i controlli)
uscita 0
```

  - La prova negativa, su una copia della cartella di 1.21.1-neoforge senza `log-check.txt` (con lo script corretto e,
    per confronto, con quello della BASE, con `measure_lib.sh` e `arm_measure.sh` della BASE accanto):

```
$ M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.21.1-neoforge <t2>/senza-log-check
ok sagoma: (come sopra)
ok indossato: (come sopra)
ok cella: (come sopra)
FAIL 1.21.1-neoforge: esecuzione A: manca <t2>/senza-log-check/log-check.txt, l'esecuzione non e' arrivata al controllo dei log
exit=1
$ (BASE) M4P1_SOLO_CONTROLLI=1 bash <t2>/base/m4p1_shots.sh 1.21.1-neoforge <t2>/senza-log-check
ok sagoma: (come sopra)
ok indossato: (come sopra)
ok cella: (come sopra)
ok mosso: righe "moved wrongly" in server.log 0
OK 1.21.1-neoforge: scatti in <t2>/senza-log-check (esecuzione saltata, solo i controlli)
exit=0
```

  - In piu', il caso di prima non cambia: una copia con un `log-check.txt` non vuoto da' ancora "FAIL 1.21.1-neoforge:
    esecuzione A: avvisi del mod fuori elenco in <t2>/log-check-pieno/log-check.txt", uscita 1.
- **T3. `tools/client/README.md`.**
  - `:238`: "e poi i controlli che lo script fa da sé sugli scatti con `arm_measure.sh`" (tolto "e su `server.log`");
    "nessuno dei quali è rosso lampada, tranne di giorno su 1.20.1-fabric un pixel del bordo della mano"; "34 è la prima
    delle inclinazioni provate (30, 32, 34) che li tiene dentro".
  - La tabella (`:240-244`): la riga `mosso` tolta; restano `sagoma`, `indossato`, `cella`. La sezione non aveva un
    conto dei controlli in numero, quindi non c'era altro conto da correggere qui.
  - `:246`: "rifà i controlli sugli scatti che la cartella ha già (un `log-check.txt` non vuoto fa fallire anche così,
    e anche uno che manca, perché l'esecuzione non è arrivata al controllo dei log; ...)": tolto "e sul `server.log`" e
    detto il comportamento nuovo di T2.
  - `:248`, in piu' della lettera dell'elenco: fra cio' che "La sequenza non prova", "il riquadro del client in
    movimento, che non ha ancora un controllo che possa fallire (in creativa il server non scrive mai `moved wrongly` e
    rimanda indietro in silenzio un client che urta)", la stessa riga che T2 mette in testa allo script.
  - Nella sezione restano 0 `mosso` e 0 `server.log`; "moved wrongly" solo nella frase nuova di `:248`.
- **T4. `tools/art/README.md`.**
  - `:364-367`: "ogni osso con le scatole del suo ingombro, tolto il tunnel della cella e rientrate di 0,05 px le
    quattro facce di `p2` che starebbero sullo stesso piano di un altro osso disegnato insieme, cioe' il davanti e il
    dietro del torso, il fianco esterno del braccio e la suola della gamba (design exoframe pesante §4.5), e la cella
    nel telaio del busto": sono le quattro di `COPLANAR_FACES` (`tools/art/heavy_placeholder.py:87-91`), come la
    docstring (`:9-12`) e design §4.5.
  - `:380-382`, una riga dopo i comandi del segnaposto: "`python3 -I` nasconde i pacchetti dell'utente: numpy va
    installato per l'interprete (nei suoi pacchetti o in un ambiente virtuale), non con `pip install --user`, che
    farebbe passare `build.py` e fallire `heavy_placeholder.py` a meta' di `check_art.sh`". Verificato su
    `tools/check_art.sh`: `build.py` senza `-I` (`:38`), `heavy_placeholder.py` con `-I` (`:66`).
- **T5. `docs/compat.md:306`.** "Sette difetti piantati ...", con in coda "il manifest del jar di 1.20.1-forge che
  nomina la configurazione solo di Fabric con la riga spezzata a 72 byte" (la settima prova, `e3-manifest-forge`, del
  rapporto del Task 1c).

## Documenti

- **D1. `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`.**
  - Passo 12 (`:143`): "`/tp @s 100.5 -60 0.5 0 15`, premi W per un attimo e ripeti lo stesso `/tp` (il corpo si gira
    come la testa)", con le parole del passo 3, in testa al passo e quindi prima di F5 (`:147`); il `/tp` ripetuto
    riporta il giocatore in x 100,5, e i due `execute` del passo (`x=100`) restano validi.
  - Passo 1 (`:78`): "su 1.21.1-fabric quella configurazione c'è, vuota, e nei jar di Forge e NeoForge non c'è".
  - Punto D (`:71`): "a destra la riga `Display:` dice la misura della finestra del gioco", "Annota la misura della
    finestra del gioco (la riga `Display:` di F3)" e "Lascia il volume acceso: al passo 6 si ascolta un pistone", come
    `m4b1-riparare.md:104`.
  - "Cosa non c'è ancora", la portata (`:29`): "(in sopravvivenza; in creativa il gioco arriva un po' più lontano)".
  - Passo 8 (`:123`): "il resto sta dentro il soffitto, e la cima sopra il tetto della galleria, che da qui non si vede
    (il pesante è alto 4,95, la galleria 3, la pietra spessa un blocco)". "che da qui non si vede" perche' dal punto
    del passo (32,5; occhi a −58,38) la linea verso la cima (−55,05) incontra lo spigolo del soffitto a x 29 a circa
    −56,4, dentro la pietra: cosi' l'assistente non si aspetta di vederla da li'.
  - "Già verificato": `:43` "Tre controlli fatti da uno script sugli scatti:" (era "Quattro ... sugli scatti e sul
    log"); la riga `mosso` della tabella tolta (`:45-49`). Nessuna riga dice piu' che il cloud ha provato l'accordo di
    client e server sulla grandezza in movimento (riletta la sezione: `:43` dice che sopra i tappeti il pesante "si
    ferma al bordo", che e' la posizione del server, provata dagli `execute`). In piu' della lettera dell'elenco, in "Il
    cloud non prova" (`:64`): "che il client e il server diano al pesante la stessa grandezza mentre cammina sotto i
    soffitti (passo 4: in creativa il server rimanda indietro in silenzio un client che urta, senza scriverlo nel log,
    e tu torneresti indietro a scatti)", cosi' l'assistente sul PC sa che quel punto lo prova lui.
- **D2. `README.md`.** `:11`: "passa in piedi sotto un soffitto a 5 blocchi, solo accovacciato dove lo spazio è più
  basso di 4,95, e dove è più basso di 4,125 non passa nemmeno accovacciato". `:41`, la riga di `m4p1_shots.sh`: "tre
  controlli sugli scatti, circa due minuti e mezzo" (era "quattro controlli sugli scatti e sul log del server").
- **D3. `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, §11.**
  - `:641`: tolto "nessuna riga "moved wrongly" nel log del server".
  - `:642`: "nessuno rosso lampada tranne, di giorno su 1.20.1-fabric, un pixel del bordo della mano".
  - "Per le parti dopo", cinque righe nuove (`:649-653`); la riga di prima su `readTrusted` (`:648`) finisce ora con
    il punto e virgola:
    - (a) `:649` il riquadro del client in movimento senza un controllo che possa fallire, il perche' (in creativa
      niente "moved wrongly", il client che urta rimandato indietro in silenzio) e che cosa fa la seconda metà (i
      soffitti in sopravvivenza con una prova negativa vera, o in un altro modo);
    - (b) `:650` la ricerca delle entità che non vede il pesante dall'alto fra 4,0 e 4,95 con un confine di sezione nel
      mezzo (con il perche' in una parentesi), i tre posti (`FramePlacement.place`, `FRAME_TAKEN` dell'uscita,
      `standingSpot`), il rimedio (ricerca comune, riquadro allargato in basso di almeno 0,95, filtro `intersects`) e la
      prova scritta per esteso (i piedi appena sotto un multiplo di 16, il ripiano fra 4,0 e 4,95, uscita o `debug
      place` che devono rifiutarsi), "quando si riapre il piazzamento (la 4p-2) o nella seconda metà";
    - (c) `:651` il culling di chi indossa il pesante (0,8) e il riquadro della corporatura nel passo fuori: "due
      asserzioni nella seconda metà, la prima volta che si rigirano i test in mondo";
    - (d) `:652` i quattro punti con un ternario o degli `if` (`ModEntities.buildOf`, `Placeholders.placeholder`,
      `torsoBuild`, `isPlaceholder`) e lo switch esaustivo per chi aggiunge una corporatura (con il rimando a §6);
    - (e) `:653` l'attimo dello scambio dei torsi (passo 13 della checklist), il perche' (`/item replace` manda lo
      slot dentro il comando) e i due rimedi (solo nel client, o accettarlo).
  - Nel design non c'e' nessun rimando a piano, task, revisione o ruling, ne' ai file di questa cartella: la prova di
    (b) e' scritta per esteso al posto del rimando al rapporto del revisore che l'elenco nomina; "nel primo task della
    seconda metà" e' diventato "nella seconda metà, la prima volta che si rigirano i test in mondo".

## Chiusura

- `git diff --check`: muto. Righe aggiunte (106): nessun apostrofo o virgoletta tipografica (controllo in Python per
  U+2018, U+2019, U+201C, U+201D), nessun percorso del blocco appunti ne' `.superpowers`, e il comando dei nomi di
  `docs/memoria/regole.md` ("Cosa non scrivere"), lanciato sulle sole righe aggiunte, non stampa niente.
  Lanciato anche sui dieci file interi trova solo righe di prima, che questi commit non toccano: `README.md:13` (il
  nome di un file di design), `README.md:67` e `:77` e `docs/compat.md:315` (l'audit del codice di partenza e la mod
  precedente dello stesso autore).
- Righe di Java, Python e bash entro 120 caratteri; `bash -n tools/client/m4p1_shots.sh` pulito; `python3 -I -m
  py_compile tools/check_log.py` pulito (tolta la cartella `tools/__pycache__` che aveva creato).
- `bash tools/check_sources.sh` → `OK sources`.
- `./gradlew --console=plain :1.21.1-neoforge:build` → `BUILD SUCCESSFUL in 17s` (`compileJava` e `test` eseguiti,
  nessun avviso di javac nel log); JUnit con il comando del piano: `1.21.1-neoforge 462`, 0 fallimenti, 0 errori.
  Prima della build, nessun'altra build in corso (solo il demone di Gradle, fermo).
- I commit: firmati dall'ambiente (`gpgsig` in tutti e due), file per nome, nessun amend, nessun file di
  `graphify-out/` o `.superpowers/`; `git diff --stat 32c0f7c..HEAD` dice dieci file, i dieci dell'elenco.
- Le quattro varianti, i test in mondo e gli altri controlli li rifa' chi coordina sull'HEAD finale, come dice
  l'elenco.

## Dubbi e note per chi coordina

- **Il grafo e' indietro.** I Javadoc spostano le righe in `FrameStateCodec.java` (per esempio `read` da `:105` a
  `:109`, `readTrusted` da `:118` a `:127`) e in `FrameRealign.java` (la classe da `:37` a `:39`), e cambiano
  `tools/check_log.py`. Non ho lanciato `graphify update .` e non ho toccato `graphify-out/`.
- **Scostamenti dalla lettera dell'elenco in D3:** in (b) la prova e' scritta per esteso al posto del rimando a
  `final-review-codice.md` (Minor 1), un file fuori dal repository che il design non puo' citare; in (c) "nel primo
  task della seconda metà" e' diventato "nella seconda metà, la prima volta che si rigirano i test in mondo", perche'
  il design non parla di task.
- **In piu' della lettera dell'elenco, nello stesso spirito** (da guardare nella revisione): la frase "non prova" del
  riquadro del client in movimento in `tools/client/README.md:248` e la voce in "Il cloud non prova" della checklist
  (`:64`); il messaggio della guardia `recognised == 0` di `check_log.py` (`:175-177`) che dice anche la data; il
  comportamento nuovo del `log-check.txt` mancante scritto anche in `tools/client/README.md:246`.
- **Fuori dall'elenco, non toccati:**
  - `docs/compat.md:310` (la verifica dei mixin della grandezza della parte 3) dice "il server non segnala "moved
    wrongly"" anche per esecuzioni di `tools/client/client_shot.sh`, che mette il giocatore in creativa: per quella
    parte della frase vale lo stesso rilievo di `mosso` (la frase cita anche la ricognizione, che non ho riletto);
  - il piano della 4p-1 (`docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md:338`) prescrive ancora
    `mosso`: e' un documento storico;
  - `tools/client/m3c_shots.sh` e `docs/test-in-gioco/m3c-giocarci.md:192` usano "moved wrongly" in sopravvivenza:
    li' il controllo puo' fallire;
  - design `:535` (§10.2, l'esito dello spike 2) dice "nessun `moved wrongly`" fra le prove: se lo spike era in
    creativa (non l'ho riletto), vale lo stesso rilievo; §10 e' fuori da D3, quindi non l'ho toccato;
  - `docs/memoria/trappole.md:96` ("da 34 sono dentro") e' vero cosi' com'e'.
- `FrameRealign`: il Javadoc della classe non nomina l'entita' con il record in un'altra dimensione, che anche lei si
  elimina al primo tick (`ExoframeEntity.java:124`); la mancanza c'era gia' prima della 4p-1 e l'elenco chiede solo il
  tipo sbagliato, quindi l'ho lasciata.
