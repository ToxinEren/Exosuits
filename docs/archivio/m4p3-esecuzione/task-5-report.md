# Task 5: le correzioni rimandate agli script di prova

**Stato: DONE.** Commit `cc8fc59` ("tools, client: gli script di prova guardano il salvataggio del mondo e il server fino in fondo"), firmato, non spinto, sul ramo `m4p3-arte` del checkout `<scratchpad>/m4p3/arte`. BASE `6ac731e4e089910059e6c51a99075ee3638a94a9`.

Le prove citate qui stanno in `task-5-prove/`, accanto a questo file.

## Che cosa cambia

- **`tools/client/client_shot.sh`**
  - Dopo i tre scatti finali e prima di `check_log.py`: `checked "save-all flush" || fail "dopo gli scatti il server non risponde o non riesce a salvare il mondo"`, poi `sleep 1`, con la ragione nel commento.
  - In `alive`, per primo: `kill -0 "$spid" 2>/dev/null || fail "il server si e' fermato prima di $1 (vedi $out/gradle-server.log)"`. `alive` gira prima di ogni scatto e di ogni passo.
  - Accanto alla pulizia iniziale: `rm -f "$sdir/logs/latest.log" "$cdir/logs/latest.log"`.
  - La testata: le cause dell'uscita 1 e quando si leggono i log.
- **`m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`**: `EXO_SHOT_STEPS_ONLY` nell'`unset` che c'era già, con mezza riga nel commento. Le altre sette non cambiano.
- **`tools/client/README.md`**, otto punti:
  - di quale esecuzione sono `server.log` e `client.log`;
  - quando un comando conta come rifiutato;
  - un passo che non si esegue perché il server è fermo;
  - la riga di `EXO_SHOT_STEPS_ONLY`;
  - le cause dell'uscita 1;
  - quando uno scatto non si salva, e il salvataggio del mondo;
  - che cosa lo script controlla;
  - "La chiusura" in "Cosa non copre".
- **Design del pesante §13**: la voce sui tre difetti dice che cosa si è corretto e che cosa resta fuori.

La lista delle cause dell'uscita 1 è completa in tutti e due i posti, come chiesto a lavoro in corso: server o client fermo prima di un passo o di uno scatto, e mondo che non si salva. Nella BASE la lista del README sta alla riga 357, non alla 342.

`src/` e `tools/log_allowlist.txt` non cambiano.

## Il rosso e il verde, con programmi finti

Il banco è in `task-5-prove/banco/`: un albero usa e getta con la copia degli strumenti, `gradlew` finto nella radice, e `Xvfb`, `xdotool`, `glxinfo` e `import` finti davanti nel `PATH`.

**Una scelta diversa dal brief.** `rcon.py` è quello vero, e a essere finto è il server, che parla RCON. Così `checked` e `rcon.py` si provano davvero, compreso il server che non risponde.

Comando: `bash banco.sh <cartella tools/> <risultati>`. Prima: 3 casi ok e 11 KO, uscita 1 (`finte/banco-prima.txt`). Dopo, sul commit: 14 ok, uscita 0 (`finte/banco-dopo.txt`).

| Caso | Uscita prima | Uscita dopo |
|---|---|---|
| tutto bene | 0 | 0 |
| (a) riga ERROR della mod 0,1 s dopo la risposta al salvataggio | **0**, `log-check.txt` vuoto | 1, la riga in `log-check.txt` |
| il gioco rifiuta il salvataggio ("Unable to save the game...") | **0** | 1, "dopo gli scatti il server non risponde..." |
| lo rifiuta con parole che `rcon.py` non conosce | **0** | 1, stesso messaggio: decide il punteggio |
| il server non risponde più | **0** | 1, stesso messaggio, dopo i 15 s di `rcon.py` |
| (b) server ucciso prima dei tre scatti | **0, tre scatti salvati** | 1 al primo scatto, nessuno salvato |
| server ucciso fra il secondo scatto e il terzo | **0, tre scatti** | 1, restano i primi due |
| server ucciso dopo il terzo scatto | **0** | 1, al salvataggio |
| server fermato in ordine, che fa uscire il giocatore | 1, "il giocatore ha lasciato il server" | 1, "il server si e' fermato" (`gradle-server.log`) |
| server e client chiusi insieme | 1, "il client si e' chiuso" | 1, "il server si e' fermato" (`gradle-server.log`) |
| giocatore uscito, server vivo | 1, messaggio giusto | uguale |
| client chiuso, server vivo | 1, messaggio giusto | uguale |
| (c) build del server che fallisce | 1, **`server.log` di prima** | 1, nessun `server.log` |
| (c) build del client che fallisce | 1, **`client.log` di prima** | 1, nessun `client.log` |

**(d) La variabile rimasta nell'ambiente**, `bash variabile.sh <tools> <risultati> <corsa vera>`, le dodici sequenze senza EULA:

- prima (`finte/variabile-prima.txt`): `m3a`, `m3b`, `m3c_rules` e `m3c2` dicono OK ed escono con 0; `m3c` esce con 1 perché manca `server.log`;
- dopo (`finte/variabile-dopo.txt`): tutte e cinque escono con 2;
- le altre sette escono con 1 prima e dopo, anche in una cartella che ha già gli scatti di una corsa vera.

Con l'EULA accettata (`finte/partono-prima.txt`, `finte/partono-dopo.txt`) le cinque prima non avviavano nulla, dopo avviano server e client.

**I mutanti** (`bash mutanti.sh`, `finte/mutanti.txt`): sei versioni con un pezzo tolto o spostato, e ogni volta cadono i suoi casi e nessun altro di quelli lanciati. Il `sleep 1` è una gara di tempi, quindi l'ho ripetuto: senza, l'errore sfugge 12 volte su 12; con, 0 su 12 (`finte/senza-il-secondo.txt`).

## Le corse vere

| Corsa | Esito |
|---|---|
| `m3c2_shots.sh 1.21.1-neoforge` | `OK 1.21.1-neoforge`, uscita 0, 154 s, `log-check.txt` vuoto |
| `m3c2_shots.sh 1.20.1-forge` | `OK 1.20.1-forge`, uscita 0, 117 s, `log-check.txt` vuoto |

In `rcon.log`, su tutte e due: `Saving the game (this may take a moment!)`, `Saved the game`, `#exo has 1 [exo_shot]`. Ho guardato otto dei loro scatti (caricatore posato e acceso, `back`, `quarter`): giusti. Sono le prime esecuzioni di questo clone, che compilano la variante: i tempi non si confrontano con quelli del README, che non ho cambiato. Il salvataggio, con il secondo d'attesa, aggiunge poco più di un secondo a esecuzione.

Due corse brevi in più, non chieste dal brief, per ciò che i finti danno per buono:

- **Il registro che non si può scrivere**, su `1.21.1-neoforge`, con la tuta addosso e una cartella al posto del file (`vere/registro-1.21.1-neoforge/`). Il gioco risponde lo stesso `Saved the game` con punteggio 1; la mod scrive `Could not save the frame registry to ...`; l'esecuzione esce con 1, con quella riga in `log-check.txt`.
- **Il server ucciso dopo `back.png`**, su `1.20.1-forge` (`vere/ucciso-1.20.1-forge/`). Il client di Gradle esce 0,18 s dopo; lo script si ferma con "il server si e' fermato prima di lo scatto front", uscita 1, e nella cartella c'è solo `back.png`.

Tutte e due hanno anche chiesto al server che punteggio dà `execute store success` ai comandi di cui parla il README (`domande.txt`):

| Comando | Punteggio | Per `checked` |
|---|---|---|
| `exoframe debug energy` senza tuta | 1 | fatto |
| `exoframe debug place scrap` senza spazio (solo 1.20.1-forge) | 1 | fatto |
| `fill` che non cambia nulla | 0 | rifiutato |
| `execute if entity` che non trova nulla | 0 | rifiutato |
| `execute as` senza bersagli | -1 | rifiutato |

Su 1.21.1-neoforge la domanda su `place` era scritta male (mancava `scrap`) e il server l'ha rifiutata per la sintassi. Lì la regola viene dal codice, `return 0`, e dal bytecode di Brigadier 1.3.10, che segna "riuscito" ogni comando che torna.

## Comandi di fine compito

Uscite intere in `fine-compito.txt`, tutte con codice 0:

- `check_sources.sh`: `OK sources`
- `check_data.sh`: `OK data`
- `check_art.sh`: `OK names: 47 casi`, `OK art`
- `arm_measure.sh --selftest`: `OK arm_measure`
- `client_shot.sh --selftest`: `OK passi`
- `measure_lib.sh --selftest`: `OK measure_lib`
- `suit_reference.py --selftest`: `OK suit_reference: 49 casi`

`git diff --stat 6ac731e -- src` è vuoto: build, JUnit, `check_jars.sh` e test in gioco non li ho rifatti, come dice l'incarico.

## Revisione mia

- Gli script del commit sono, byte per byte, quelli delle quattro corse vere.
- L'ordine in `alive` conta: con il server guardato dopo il client o dopo il giocatore, il messaggio torna a dare la causa sbagliata (due mutanti).
- `shellcheck` non c'è su questa macchina: ho controllato solo la sintassi, con `bash -n`.

## Da sapere

1. **Un file del giocatore che non si salva resta invisibile.** §13 diceva che con `save-all flush` si sarebbe visto anche il salvataggio con la tuta addosso. È vero per il registro della mod, non per il file del giocatore: il gioco scrive solo l'avviso `Failed to save player data for <nome>`, senza nominare la mod, e `check_log.py` non lo segnala (`finte/file-del-giocatore.txt`). README e §13 lo dicono. Per vederlo basterebbe cercare quella riga in `client_shot.sh`; non l'ho fatto perché è fuori dal compito.
2. **Fabric non l'ho provato dal vero** con il salvataggio nuovo; il brief chiedeva una variante per versione del gioco. Lo script guarda solo `#exo has 1`, che nelle corse di `m3c2` già salvate è uguale sulle quattro varianti. La conferma verrà dalle prossime sequenze su Fabric.
3. **Per chi coordina:** in `docs/memoria/trappole.md` due voci sono superate, quella su `EXO_SHOT_STEPS_ONLY` ereditata e quella sulla fine di una corsa che nessuno guarda. Il grafo in `graphify-out/` è indietro rispetto a questo commit.
