# Task 1 — Gli strumenti prima della tavolozza: rapporto

Stato: **finito**. Ramo `m4b2-strumenti`, BASE `a243f64`, ultimo commit `b93d81d`, cartella di lavoro pulita, nessun push.
Le prove citate stanno in `task-1-prove/`.

| Commit | Che cosa |
|---|---|
| `77ff706` | `tools: lo script del server dedicato nel repository, con le sue prove` (passi 1-3) |
| `1fbec0a` | `tools, client: la soglia del magenta a 0,30, che lascia fuori le sedici tinte del gioco` (passi 4-6) |
| `17ef188` | `tools: un file dei preset nel mondo della prova, e la sua lettura` (passi 7-8) |
| `7e38ef9` | **non mio**: la copia di `45da7ce` (`git cherry-pick`, solo `src/`, nessun conflitto), presa per avere le due chiavi. Da non riportare sul ramo della parte |
| `b93d81d` | `tools: il server dedicato con le due tinte per regione nella config, e con i due file di prima` (il quarto pezzo) |

## Che cosa ho fatto

**1. Lo script del server** (`tools/server/`, `tools/nbt.py`). I file dell'incarico con i nomi del brief; i due `.json`
sono identici byte per byte a quelli dati. Oltre ai nomi e ai commenti (dicono che cosa si prova e citano il design):

- `EXO_SERVER_ROOT` è, se manca, il repository dello script; senza `EXO_SERVER_PROVE` `server.sh` esce con 2 e lo dice.
- `quattro.sh` esce con 1 se una variante fallisce (prima usciva sempre con 0) e con 2 senza cartella. Il checkout non è
  più un argomento. **L'EULA la dà chi lo chiama** (`EXO_ACCEPT_EULA=true`): lo script di prima se la dava da sé.
- `telai.py` dipinge tre pezzi del telaio di oggi, in due colori (uno è il nero, 0, che non è un colore assente), e una
  gamba del pesante con il solo secondario; il resoconto li nomina. Il confronto del record intero è quello di prima.
- `tools/nbt.py` è il lettore e lo scrittore che stavano in `telai.py`; un file rovinato dà sempre un solo tipo di errore,
  `ValueError` "... non si legge come NBT: ...".
- `prova.sh`: i casi di prima più "senza la cartella delle prove". I repository finti usano una porta loro (25998): con
  25565 un server vero acceso sulla macchina faceva cadere tutti i casi (mi è successo). Il ciclo del caso "interrotto"
  adesso finisce anche se lo script muore prima; prima avrebbe aspettato per sempre.

**2. La soglia del magenta** da 0,45 a 0,30 nelle tre copie: `arm_measure.sh` (con il commento e il selftest), `gui.py`,
`SpriteSheet.magenta`, che adesso usano anche `StationLayoutTest` e `HudModelTest`. La regola della lampada non è toccata.
In `SpriteSheet.assertMagentaRuleWorks` c'è un controllo in più, sul colore dei nomi epici (`FF55FF`): senza, il cambio in
Java non si sarebbe visto rosso. Il conto dei JUnit non cambia.

**3. Il file dei preset** (`preset_file.py`, `EXO_SHOT_PRESET_FILE`). Le guardie di `EXO_SHOT_CLIENT_PREFS`, più una: se a
fine corsa il mondo non ha più il file dato, `client_shot.sh` esce con 1. Un file dei preset che il mondo ha si copia fra
gli scatti anche senza l'opzione, perché le sequenze ne avranno bisogno.

**4. Le due chiavi in `config_vecchia.py`**: sezione sotto.

## Prove e risultati

| Che cosa | Risultato | Prova |
|---|---|---|
| `prova.sh`, primo commit | `OK server.sh: 43 casi, tutti come attesi` (42 di prima, più uno) | `prova-43-casi.txt` |
| `prova.sh`, stato finale | `OK server.sh: 47 casi, tutti come attesi`, stderr vuoto, nessun processo rimasto | `prova-47-casi.txt` |
| Contro il gioco, 1.21.1-neoforge, primo commit | `esce 0 in 196 s`, quattro avvii, `34 controlli`; i colori ci sono dopo il riavvio | `server-vero.txt` |
| Il solo `riletti`, un'altra volta | uscita 0, `12 controlli` | `server-vero-riletti.txt` |
| Contro il gioco, stato finale | `esce 0 in 137 s`, quattro avvii, `34 controlli` | `chiavi-server-vero.txt` |
| I controlli sulle sedici cartelle archiviate, su copie | sedici uscite 0, 164 `ok`, 0 KO; originali intatti (582 impronte uguali) | `archiviate.txt` |
| Il file dei preset nel client vero, 1.21.1-neoforge e 1.20.1-forge | uscita 0, `log-check.txt` vuoto, file identico byte per byte (sha256), `read` dà due `empty` e `3 helmet=3C44AA/- ...` | `preset-corse.txt` |
| `preset_file.py`, 27 chiamate giuste, sbagliate e su file rovinati | uscite 0, 1 e 2 come dice la sua testa | `preset-uscite.txt` |

- Sulle cartelle archiviate le misure sono quelle dei log di allora. Cambia una parola in tre controlli, `braci=0` al posto
  di `luci=0`: viene da `432a760`, che è già in BASE.
- **La strada (d) regge**: il gioco fa un mondo nuovo attorno al file (`No existing world data, creating new world`), non lo
  tocca e non ne parla nei log. L'UUID che `preset_file.py` calcola è il nome del file del giocatore in `playerdata/`.
- `gui.py` e la regola Java danno la stessa risposta su tutto il cubo RGB, e le sedici tinte ne sono fuori.

## Rosso e verde

**Soglia, selftest** (`soglia-rosso.txt`, `soglia-verde.txt`). `bash tools/client/arm_measure.sh --selftest`, regola a 0,45:

    selftest: magenta tinte 40x20+100+100
      atteso:  magenta=0 riquadro=0x0+0+0
      trovato: magenta=800 riquadro=40x20+100+100
    (lo stesso per 40x20+200+100)
    ERRORE: selftest: uscite diverse dalle attese

Atteso: `C74EBD` e `8932B8` hanno il verde sotto 0,45 del rosso e del blu; `B02E26`, `FF00FF` e `400040` erano già giusti.
Con 0,30: `OK arm_measure`.

**Soglia, Java** (`soglia-java-rosso.txt`, `soglia-java-verde.txt`). `./gradlew :1.21.1-neoforge:test --tests
'*StationLayoutTest' --tests '*HudLayoutTest' --tests '*HudModelTest'` con 0,45 in `SpriteSheet`: `44 tests completed, 2
failed`, `HudLayoutTest > spritesCoverTheHudTextureAndCarryTheLegend()` e `StationLayoutTest >
spritesCoverTheScreenTextureAndCarryTheLegend()`, `control: the colour of an epic item name is not magenta ==> expected:
<false> but was: <true>`. Con 0,30 `BUILD SUCCESSFUL`.

**I colori dei telai** (`colori-rosso.txt`): il confronto c'era già, quindi due difetti messi apposta in una copia del
server finto, fuori dal repository. Il nero preso per un colore assente: `KO telai, registro: KO: il record piazzato
<id> e' cambiato: ...`. Il secondario della gamba perso alla rilettura: `KO riletti,
registro: KO: il record piazzato <id> e' cambiato: ...`.

**`EXO_SHOT_PRESET_FILE`** (`preset-guardie.txt`, con un Gradle finto). Lo script di prima ignora l'opzione: nel mondo `non
c'e'`, e una copia vecchia resta fra gli scatti. Quello nuovo esce con 2 (`file non trovato o non leggibile: ...`, `... e'
il file che lo script toglie e riscrive nella cartella degli scatti: copialo altrove`, anche con un altro nome dello stesso
file), accetta un percorso relativo e toglie la copia vecchia. L'ultima guardia l'ho vista rossa nel gioco vero, togliendo
il file dal mondo a server acceso: uscita 1, `ERRORE: il mondo non ha piu' il file di EXO_SHOT_PRESET_FILE,
data/redstone_exoframes_presets.dat`.

## Le due chiavi in config_vecchia.py

Commit `b93d81d`, uno solo, dopo la copia di `45da7ce`.

- **Come distingue i passi**: l'elenco `VERSIONI` in testa allo script va dalla versione più vicina alla più lontana; ogni
  passo dice il file che deve restare e le voci da togliere. Le due chiavi danno `config-4p3.json`, poi `heavy` dà
  `config-4b1.json`.
- **Dove si controllano le due uguaglianze**: tutte e due nello script, byte per byte, contro i file accanto a lui. In
  `server.sh` il controllo si chiama `config-vecchie` (era `config-heavy`).
- **Una cosa in più, senza avvii in più**: `vecchia` parte da `config-4b1.json`, `telai` e `riletti` da `config-4p3.json`, e
  ciascun file deve restare com'è, senza righe nel log. Il messaggio non lo chiedeva; lo vuole il Task 11 ("i due file di
  prima restano com'erano, senza righe") e lo prevedeva RP§4.2.
- **Il server finto** scrive il file con le due chiavi: è identico, byte per byte, a quello che il gioco ha scritto da sé.

Rosso, i casi nuovi contro gli script di prima (`chiavi-rosso.txt`): `FAIL server.sh: 9 casi su 9`. I quattro casi giusti
cadono con `KO nuova, config-heavy: senza la sezione "heavy" il file non e' config-4b1.json`, e `senza-tinte` esce con 0:
lo script di prima non vedeva le due chiavi mancanti. Anche sul file vero del gioco lo script di prima dà un file diverso
(`differ: char 1950, line 92`, `chiavi-file-vero.txt`).

Ogni controllo nuovo visto rosso, con gli script nuovi:

| Caso | Messaggio |
|---|---|
| `senza-tinte`: nessuna delle due chiavi | `KO nuova, config-vecchie: KO: il file nuovo non ha station.paintDyesPerRegion` |
| `una-tinta`: solo la prima | `... KO: il file nuovo non ha station.presetDyesPerRegion` |
| `senza-heavy` (c'era già) | `... KO: il file nuovo non ha heavy` |
| `predefinito-cambiato`: un valore di prima cambiato | `... KO: il file nuovo senza station.paintDyesPerRegion e station.presetDyesPerRegion non e' config-4p3.json; senza anche heavy non e' config-4b1.json` |
| `pesante-cambiato`: un valore di `heavy` cambiato | la prima metà della riga sopra, e solo quella |
| a mano: chiave in un'altra forma, o due volte | `KO: station.paintDyesPerRegion, nella forma attesa, nel file nuovo c'e' 0 volte, non una` (o `2 volte`) |
| a mano: tolta la riga di un'altra sezione | `KO: tolto station.paintDyesPerRegion e station.presetDyesPerRegion, il JSON non e' quello di prima senza quelle voci` |

I tre a mano sono in `chiavi-mano.txt`; gli altri sono casi di `prova.sh`.

Contro il gioco, 1.21.1-neoforge, dietro il posto pesante, 08:02:45-08:05:02 UTC (`chiavi-server-vero.txt`):

    ok nuova, config-vecchie: il file nuovo senza station.paintDyesPerRegion e station.presetDyesPerRegion e'
       config-4p3.json, senza anche heavy e' config-4b1.json, byte per byte
    ok vecchia, config-file: e' ancora config-4b1.json, byte per byte, e nessun altro file del mod accanto
    ok telai, config-file: e' ancora config-4p3.json, byte per byte, e nessun altro file del mod accanto
    ok riletti, config-file: e' ancora config-4p3.json, byte per byte, e nessun altro file del mod accanto

Il file scritto dal gioco è in `config-scritta-dal-gioco.json`. La corsa è di pochi minuti prima del commit, con gli stessi
file: le loro impronte sono in fondo a `chiavi-server-vero.txt`.

## Fine task

Tutti una volta sullo stato finale, `b93d81d`, 08:07-08:10 UTC (`fine-task.txt`).

| Comando | Uscita |
|---|---|
| `./gradlew --console=plain` con le quattro `build` e le quattro `collectJar` | `BUILD SUCCESSFUL` |
| JUnit | 1.20.1-forge 554, 1.20.1-fabric 554, 1.21.1-fabric 554, 1.21.1-neoforge 554 |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |

`bash tools/run_gametests.sh`, uscita 0:

    OK 1.20.1-forge: 318 test obbligatori passati, nessun avviso fuori elenco
    OK 1.20.1-fabric: 318 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-fabric: 318 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-neoforge: 318 test obbligatori passati, nessun avviso fuori elenco

I 554 JUnit vengono dalla copia di `45da7ce`; senza, con i miei primi tre commit, erano 516 su ogni variante, come prima
del task (`build-516.txt`).

## File cambiati

- Nuovi: `tools/nbt.py`; `tools/server/server.sh`, `quattro.sh`, `telai.py`, `config_vecchia.py`, `config-4b1.json`,
  `config-4p3.json`, `prova.sh`, `server_finto.py`; `tools/client/preset_file.py`.
- Cambiati: `tools/client/client_shot.sh`, `tools/client/arm_measure.sh`, `tools/client/README.md`, `tools/README.md`,
  `tools/art/gui.py`; nei test `SpriteSheet.java`, `StationLayoutTest.java`, `HudModelTest.java`.
- Tutti nell'elenco del brief. Nulla in `graphify-out/`, che è indietro rispetto al codice.

## Rilettura del mio lavoro

- Riletto il diff intero senza `7e38ef9`: `git diff --check` pulito, nessun percorso di questa macchina, nessun nome
  vietato. "4p" compare solo in `config-4p3.json`, il nome dato dal brief.
- Trovato e corretto mentre lavoravo: la porta dei casi finti, il ciclo che poteva non finire, i cinque tipi di errore di
  `nbt.py`, i commenti oltre le 120 colonne.
- `shellcheck` non c'è su questa macchina: gli script bash li ho controllati con `bash -n` e facendoli girare.

## Da sapere

1. **Le sequenze non tolgono `EXO_SHOT_PRESET_FILE` dall'ambiente**, come fanno con altre opzioni: chi l'ha esportata la
   ritrova in ogni sequenza. Le sequenze non erano fra i miei file; tocca al task che le cambia.
2. **`preset_file.py read` è severo**: rifiuta ogni voce che il formato di §21.5 non ha. Se il formato cresce, va
   aggiornato con lui.
3. **`server.sh` toglie il mondo e la config in `versions/<variante>/run/`**, la cartella di `runServer`: lo faceva già, e
   adesso lo dice `tools/README.md`.
4. I nomi negli script importati sono rimasti in italiano com'erano; nei due file nuovi (`nbt.py`, `preset_file.py`) sono
   in inglese.
5. Contro il gioco lo script ha girato solo su 1.21.1-neoforge, come chiedevano il brief e il messaggio. Le altre tre
   varianti sono del Task 11.
