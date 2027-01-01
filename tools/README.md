# tools

Strumenti del repository, da lanciare dalla radice. Istruzioni per la grafica del telaio (`tools/art/build.py`), per
quella del telaio pesante (`tools/art/heavy.py`) e per la stazione di manutenzione (`tools/art/station.py`) in
`tools/art/README.md`; per il client senza schermo (`tools/client/client_shot.sh`, le sequenze `m3a_shots.sh`,
`m3b_shots.sh`, `m3c_shots.sh`, `m3c_rules_shots.sh`, `m3c2_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4b_shots.sh`,
`m4c_shots.sh`, `m4d_shots.sh`, `m4p1_shots.sh`, `m4p2_shots.sh`, `m4p3_shots.sh`, `m4e_shots.sh`, lo strumento di misura
degli scatti, `arm_measure.sh`, il riferimento calcolato, `suit_reference.py`, che disegna le tute dai file della
grafica, anche aperte come quando ci si entra, e le confronta con uno scatto (vuole numpy,
`tools/art/requirements.txt`), `film.py`, che misura un fotogramma alla volta i film ripresi da `client_shot.sh` (vuole
numpy e ffmpeg), lo scheletro comune delle sequenze che misurano scatti, `measure_lib.sh`, con gli aiuti dei controlli,
e `preset_file.py`, che scrive e legge il file dei preset di colori di un mondo; ciascuno dei cinque ha la sua prova,
`--selftest`, come `client_shot.sh`) in `tools/client/README.md`.

| Strumento | Che cosa fa |
|---|---|
| `bash tools/check_sources.sh` | regole sui sorgenti (separazione di `core/`, direttive di Stonecutter, codice client): `OK sources` |
| `bash tools/check_jars.sh` | controlli sui quattro jar in `build/libs/all` (metadati, i mixin della configurazione comune, risorse, dati della sola versione del jar, privacy; e il controllo (e3), la configurazione dei mixin solo di Fabric, quella della portata del telaio pesante, cioè la mira e gli oggetti che rifanno un raggio loro: piena su 1.20.1-fabric, vuota su 1.21.1-fabric, assente nei jar di Forge e NeoForge): `OK jars`; serve Python 3.11 o più recente |
| `python3 tools/check_jar_privacy.py <jar>...` | il controllo di privacy sui jar, chiamato da `check_jars.sh`: percorsi locali di un computer, e-mail, `Built-By` nel manifest, metadati di immagini e suoni, autore nelle strutture, e le parole di `EXOFRAMES_PRIVATE_WORDS` |
| `bash tools/check_art.sh` | prove negative dei generatori della grafica, poi il controllo dei nomi (`tools/art/names.py`, prima la sua prova: nei file di `tools/` e delle tre cartelle delle risorse nessuno dei nomi di un elenco, di terzi, di persone, di modelli e fornitori di IA; se ne trova uno stampa solo file e riga), poi rigenera la grafica del telaio, quella del telaio pesante (`tools/art/heavy.py`: geometria, atlante e maschera luminosa, di cui stampa sempre le tre impronte), quella della stazione di manutenzione (`tools/art/station.py`, direzione `officina`), le tre texture dell'interfaccia e l'icona del kit di riparazione (`tools/art/gui.py --kit`: la schermata della stazione, i disegni dell'HUD e la vignetta del casco, con la mappa dei loro disegni per i test, `tools/art/gui_map.json`) e le texture placeholder in una cartella temporanea e le confronta con quelle committate: `OK art` |
| `bash tools/check_data.sh` | prove negative del generatore dei dati, poi rigenera ricette, sblocchi, bottino e tag in una cartella temporanea e li confronta con quelli committati; i due alberi per versione contengono solo i file generati: `OK data` |
| `bash tools/run_gametests.sh [variante...]` | test in gioco sulle varianti (di default tutte e quattro); conta le righe `add(tests,` di tutti i file di `gametest/`; una variante passa se tutti i test elencati sono passati e il log non ha avvisi del mod fuori elenco, ciascuno il numero di volte che l'elenco ammette per il suo loader; prima di ogni variante toglie `versions/<variante>/run-gametest/config/redstone_exoframes.json`, che la mod riscrive con i predefiniti all'avvio (i test contano sui predefiniti) |
| `python3 -I tools/check_log.py gametest\|client --variant <variante> <log>...` | avvisi ed errori del mod in un log, confrontati con `tools/log_allowlist.txt` con i conteggi del loader della variante (lo chiamano `run_gametests.sh` e `client/client_shot.sh`; a mano, con l'ambito `client`, legge anche il `latest.log` di un server dedicato, che su Forge e NeoForge ha la data davanti all'ora); una riga con livello in una forma che non conosce è un problema, non si salta |
| `EXO_ACCEPT_EULA=true bash tools/server/quattro.sh <cartella delle prove> [variante...]` | un server dedicato vero (`:<variante>:runServer`) su una variante dopo l'altra, di default tutte e quattro, con `tools/server/server.sh` (sotto): parte con i file di config delle versioni prima senza lamentarsene, e ritrova dopo un riavvio due telai piazzati, dipinti: `OK <variante>: N controlli` |
| `bash tools/server/prova.sh <cartella che non esiste>` | prova ogni ramo di `server.sh`, e le uscite di `quattro.sh`, contro un server finto (`server_finto.py`), senza Gradle e senza il gioco, in cinque minuti circa: `OK server.sh: N casi, tutti come attesi` |
| `python3 -I tools/gen_placeholders.py [--out <dir>]` | rigenera le texture placeholder (sotto) |
| `python3 -I tools/gen_data.py [--out <dir> \| --selftest]` | rigenera i dati per versione: ricette, sblocchi, bottino e tag (sotto) |

## Avvisi voluti: `log_allowlist.txt`

I test in gioco provocano di proposito alcuni avvisi ed errori del mod (un file del registro rovinato apposta, una
voce di armatura che non si può leggere, un id sconosciuto), e su Fabric il gioco scrive all'avvio `No data fixer
registered for exoframe` e `No data fixer registered for heavy_exoframe`, una riga per tipo di entità della mod (il
telaio di oggi e il pesante). `tools/log_allowlist.txt` li elenca uno per riga: ambito (`gametest` o `client`),
quante volte per log, il messaggio intero come espressione regolare, il test (o l'avvio) che lo produce. Ogni
altra riga WARN/ERROR/FATAL che nomina il mod o la sua entità (anche di vanilla, per esempio `UUID of added entity
already exists: ExoframeEntity[...]`), ogni errore di applicazione dei mixin e ogni traccia che passa dal codice del
mod fa fallire `run_gametests.sh` e il client (`log-check.txt`). Chi aggiunge un test che provoca un avviso di
proposito aggiunge la sua riga nello stesso commit; il formato è spiegato in testa al file.

Il conteggio si scrive in tre forme: `N` (al più N volte per log), `=N` (esattamente N volte) e
`fabric=N,forge=M,neoforge=K` (esattamente, secondo il loader della variante che `check_log.py` riceve con
`--variant`, per esempio la riga di Fabric: una volta su Fabric, mai su Forge e NeoForge). Gli avvisi voluti di oggi
sono tutti esatti, salvo uno: la riga `client` del materiale con un id che non c'è, al più una volta per log, perché
le sequenze del client vero, con la config predefinita, non la scrivono mai, e la prova del server dedicato con
quell'id conta da sé che compaia una volta. Un avviso voluto esatto che smette di comparire (un test che non arriva più
al punto che lo provoca, o un avviso spostato su un altro loader) fa fallire il controllo come uno in più, invece di
passare inosservato.

## Server dedicato: `server/`

Solo Linux (guarda i processi in `/proc`). `quattro.sh` lancia `server.sh` su ogni variante; Ctrl-C ferma il server in
corso, e la variante dopo non parte. Una sola variante, o un'altra volta il solo ultimo riavvio (`riletti`), si prova a
mano:

    EXO_SERVER_PROVE=<cartella> EXO_ACCEPT_EULA=true bash tools/server/server.sh <variante> [riletti]

`EXO_ACCEPT_EULA=true` accetta l'EULA di Minecraft per quel server locale. Su ogni variante il server parte e si ferma
tre volte, sulla prima quattro (design exoframe pesante §12.4, design M4 §21.6 e §21.9, design moduli §6): che cosa si
prova a ogni avvio, che cosa lo fa fallire e le uscite stanno in testa a `server.sh`.

1. Solo sulla prima variante, senza mondo e senza config: il file che il server scrive da sé, tolto ciò che ogni
   versione ha aggiunto, è quello della versione prima, byte per byte.
2. Con il file della 4b-1, senza la sezione `heavy`, senza le due tinte per regione e senza la tabella dei costi:
   nessuna riga nel log che parli del file, e il file resta com'è.
3. Con quello della parte del pesante, a cui mancano le due tinte per regione e la tabella dei costi, e le stesse
   pretese; e con due telai scritti nel registro da `telai.py`, uno di oggi e uno pesante, con i sei pezzi, alcuni
   dipinti, e una cella: le due entità nascono.
4. Dopo un riavvio, con lo stesso file: le due entità si rileggono dal disco, e il registro, che il server ha riscritto,
   ha gli stessi due record, con le durabilità, i colori e la cella.

Le prove (console, log, registro, `esito.txt`) vanno in `EXO_SERVER_PROVE`, mai nel repository: senza quella variabile
`server.sh` esce con 2, e la cartella di una variante che c'è già non si sovrascrive. Nel repository tocca solo
`versions/<variante>/run/`, la cartella di `runServer`: il mondo e il file di config che ci sono li toglie e li rifà, e
riscrive `eula.txt` e `logs/latest.log`.

I tre file di config di prima, `config-4b1.json`, `config-4p3.json` e `config-4b2.json`, li hanno scritti da sé tre
server con il codice di quelle parti; con l'ultimo, a cui manca la sola tabella dei costi, qui non parte nessun server.
Il confronto lo fa `config_vecchia.py`, con l'elenco `VERSIONI` in testa allo script: chi aggiunge una voce alla config
vi mette in cima il file che il gioco scriveva fino ad allora, con quella voce, e la aggiunge al file del server finto
(`finto` in `prova.sh`). I file NBT li legge e li scrive `tools/nbt.py`, che serve anche a
`tools/client/preset_file.py`.

## Texture placeholder: `gen_placeholders.py`

Disegni originali e procedurali, solo libreria standard di Python 3; due esecuzioni danno file identici byte per
byte. Tranne i due layer armatura trasparenti, sono segnaposto, da sostituire con la grafica definitiva. Scrive
ventidue file:

- `src/main/resources/icon.png` (64x64): l'icona del mod;
- `src/main/resources/assets/redstone_exoframes/textures/item/` (16x16):
  - `redstone_cell.png`: la cella di redstone;
  - `exoframe.png`: l'oggetto del telaio da piazzare;
  - `heavy_exoframe.png`: l'oggetto del telaio pesante da piazzare, una sagoma larga e tozza che si distingue a colpo
    d'occhio da `exoframe.png` (design exoframe pesante §12.10);
  - `scrap_helmet.png`, `scrap_torso.png`, `scrap_arm.png`, `scrap_leg.png`: i pezzi Rottame;
  - `module_servos.png`, `module_night_vision.png`, `module_hydraulic_blade.png`: i primi tre moduli, tre sagome che si
    distinguono anche a grandezza vera e senza colore (design moduli §6);
  - `exoframe_helmet.png`, `exoframe_torso.png`, `exoframe_legs.png`, `exoframe_boots.png`: i segnaposto che
    stanno negli slot armatura di chi indossa il telaio (`exoframe_torso.png` è anche la texture del segnaposto del
    torso del telaio pesante, `exoframe_heavy_torso`, e dell'oggetto di prova `suit_model`);
- `src/main/resources/assets/redstone_exoframes/textures/block/` (16x16, del tutto opache: i blocchi sono cubi pieni):
  `charger_top.png`, `charger_side.png` e i tre fronti del caricatore, `charger_front.png` (alloggiamento vuoto),
  `charger_front_cell.png` (con la cella) e `charger_front_lit.png` (con la cella e le tacche rosse accese);
- `src/main/resources-mc1.20.1/assets/minecraft/textures/models/armor/redstone_exoframes_frame_layer_1.png` e
  `_layer_2.png` (64x32), solo nei jar 1.20.1: completamente trasparenti, perché il layer armatura di vanilla non
  disegni nulla sopra la tuta. Questi due non sono segnaposto: restano così.

La grafica del telaio sul giocatore e a terra (`textures/entity/exoframe.png` e `exoframe_glowmask.png`) non viene da
qui ma da `tools/art/build.py`, e quella del telaio pesante (`textures/entity/exoframe_heavy.png` e
`exoframe_heavy_glowmask.png`, con la sua geometria) da `tools/art/heavy.py`. Nemmeno quella della stazione di
manutenzione: dalla parte 4d i modelli delle due metà, le loro texture e l'icona dell'oggetto
(`models/block/station_*.json`, `textures/block/station_*.png`, `textures/item/station.png`) li scrive
`tools/art/station.py` nella direzione scelta dal proprietario, A, "Officina" (istruzioni in `tools/art/README.md`,
"Stazione di manutenzione"); fino alla parte 4c erano segnaposto di qui. E nemmeno le texture dell'interfaccia: dalla
parte 4d la schermata della stazione, i disegni dell'HUD e la vignetta del casco (`textures/gui/station.png`, `hud.png`,
`hud_vignette.png`) li scrive `tools/art/gui.py` nello stile A (istruzioni in `tools/art/README.md`, "Schermata, HUD,
vignetta e icona del kit"); la vignetta, fino alla parte 4c, era un segnaposto di qui. Lo stesso generatore scrive, con
`--kit`, l'icona del kit di riparazione (`textures/item/repair_kit.png`, dalla parte 4b-1).

    python3 -I tools/gen_placeholders.py               riscrive i file nei sorgenti
    python3 -I tools/gen_placeholders.py --out <dir>   scrive gli stessi file sotto <dir> (percorsi relativi a src/main)

`tools/check_art.sh` (anche nella CI) usa `--out` e confronta i ventidue file con quelli committati, pixel per
pixel.

## Dati per versione: `gen_data.py`

Ricette, avanzamenti di sblocco, tabelle di bottino e tag non si scrivono a mano: li scrive `tools/gen_data.py` (solo
libreria standard di Python 3; due esecuzioni danno file identici byte per byte) in due alberi, uno per versione di
Minecraft, perché le cartelle dei dati hanno nomi diversi (al plurale su 1.20.1, al singolare su 1.21.1) e una
cartella con il nome dell'altra versione il gioco la ignora in silenzio:

| | `src/main/resources-mc1.20.1/data/` | `src/main/resources-mc1.21.1/data/` |
|---|---|---|
| 10 ricette | `redstone_exoframes/recipes/<oggetto>.json` | `redstone_exoframes/recipe/<oggetto>.json` |
| 10 sblocchi | `redstone_exoframes/advancements/recipes/<categoria>/<oggetto>.json` | `redstone_exoframes/advancement/recipes/<categoria>/<oggetto>.json` |
| bottino del caricatore e della stazione | `redstone_exoframes/loot_tables/blocks/<blocco>.json` | `redstone_exoframes/loot_table/blocks/<blocco>.json` |
| tag `minecraft:mineable/pickaxe` | `minecraft/tags/blocks/mineable/pickaxe.json` | `minecraft/tags/block/mineable/pickaxe.json` |

Sono 46 file, ventitré per albero, con gli stessi id sulle due versioni. La sola differenza di contenuto è il
risultato di una ricetta: `{"count": 1, "item": "<id>"}` su 1.20.1, `{"count": 1, "id": "<id>"}` su 1.21.1. La build
non ha nulla di apposta: ogni variante aggiunge già alle risorse la cartella `resources-mc<versione>` della sua
versione.

Le ricette stanno nella tabella `RECIPES` del generatore (oggetto, categoria, righe della forma, con `_` per il
vuoto) e gli ingredienti in `INGREDIENTS` (simbolo → id dell'oggetto; `C` è il lingotto di rame, `K` il blocco). Per
cambiarne o aggiungerne una si tocca la tabella e si rigenera; una ricetta nuova va aggiunta anche
all'elenco del controllo (f3) di `check_jars.sh` e alla tabella `RECIPES` di `DataGameTests`, che ripete a mano
oggetto, categoria e forma di ogni ricetta, senza leggerle dai file: così un file sbagliato non si conferma da solo
(e una ricetta cambiata va cambiata anche lì). I blocchi stanno in `BLOCKS` (nome, proprietà dello stato da cui
cade l'oggetto): ciascuno ha la sua tabella di bottino, che fa cadere l'oggetto del blocco se sopravvive
all'esplosione, e sta nel tag `minecraft:mineable/pickaxe`. La stazione fa cadere l'oggetto solo dalla metà
principale, come il letto dalla testa: la voce della sua tabella ha la condizione `minecraft:block_state_property` con
`part: main`.

    python3 -I tools/gen_data.py               riscrive i file nei sorgenti
    python3 -I tools/gen_data.py --out <dir>   scrive gli stessi file sotto <dir> (percorsi relativi a src/main)
    python3 -I tools/gen_data.py --selftest    prove negative di validate(): OK selftest (9 difetti segnalati)

Prima di scrivere, `validate()` controlla i file delle due versioni insieme, e se ne rifiuta uno non si scrive
nulla. Impone:

- in ogni ricetta un risultato con `count` 1 e con la chiave della sua versione (`item` o `id`);
- una categoria fra `building`, `redstone`, `equipment`, `misc`;
- un `pattern` rettangolare, da 1×1 a 3×3; una chiave per ogni simbolo di `pattern` diverso dallo spazio, e nessuna
  chiave non usata;
- ogni id nella forma `spazio:percorso`;
- per ogni ricetta il suo sblocco (`recipes/<categoria>/<oggetto>`), con lo stesso id nei premi;
- in ogni condizione `minecraft:block_state_property` di una voce di una tabella di bottino, `block` uguale al blocco
  della tabella (`redstone_exoframes:<nome>` per `redstone_exoframes:blocks/<nome>`) e `properties` un oggetto non
  vuoto di stringhe;
- gli stessi id di ricette, sblocchi, bottini e tag sulle due versioni;
- nessun percorso di una versione nelle cartelle dell'altra;
- nei file dei tag nessuna chiave `remove`, e `replace` falso (il tag è del gioco: il file aggiunge un valore).

`--selftest` inietta in memoria un difetto alla volta (`count` 2, la categoria `tools`, un simbolo senza chiave, una
chiave non usata, `remove` in un tag, una ricetta tolta da una sola versione, un file di 1.20.1 sotto `recipe/`, la
condizione della metà della stazione che nomina il caricatore, la stessa condizione con `properties` vuote) e pretende
che `validate()` lo rifiuti nominando quel file.

`tools/check_data.sh` (anche nella CI) esegue `--selftest`, rigenera con `--out` e confronta i 46 file con quelli
committati, byte per byte; fallisce anche per un file in più nei due alberi (`non viene dal generatore`) e per
qualunque file sotto `src/main/resources/data` che non sia una delle due strutture vuote dei test: i dati per
versione non stanno nelle risorse comuni. Sui jar, il controllo (f3) di `check_jars.sh` ripete la regola delle
cartelle e pretende in ogni jar i ventitré file della sua versione.
