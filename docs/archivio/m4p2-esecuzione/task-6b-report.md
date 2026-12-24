# Task 6b — Le luci spente, provate in mondo e nel client vero

**Stato: fatto.** Ramo `m4p2-banco`, BASE `d74d163`. Tutti e tre i commit sono già sul remoto; non li ho spinti io.

| Commit | Messaggio |
| --- | --- |
| `9caf819` | build: il mondo dei test di Forge 1.20.1 piatto e con il seme fisso, come sulle altre varianti |
| `5160b71` | gametest, tools, docs: le luci spente senza cella o a 0 RE, provate in mondo e nel client vero |
| `634ab6d` | tools: il controllo giorno delle luci vede anche il vetro della visiera |

Le prove stanno in `/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-prove/`; qui sotto i nomi dei file sono relativi a quella cartella.

## Da sapere

1. **Il controllo `giorno` ora vede anche il vetro della visiera** (era la cosa da decidere, chiusa con `634ab6d`). La misura del brief, `chiari luce-fronte` di almeno 350, da sola non lo vedeva: dei 719 pixel chiari il vetro ne dà 30, gli altri 689 sono l'elmo attorno. Ho aggiunto il riflesso del vetro. Prove e numeri in "Il vetro della visiera in `giorno`".
2. **`README.md`, riga 41, ora è indietro** (lo corregge il Task 10b): di `m4d_shots.sh` dice "nove controlli" e "circa quattro minuti". Ora i controlli sono undici, in due esecuzioni, e i minuti sei.
3. **Il grafo del codice è indietro**: mancano i due test nuovi e i loro aiuti.
4. **Il mondo dei test di Forge 1.20.1 ha ora lo stesso terreno degli altri, non le stesse regole.** Restano la sopravvivenza al posto della creativa, la difficoltà facile e la nascita delle creature accesa (`doMobSpawning`): `server.properties` non basta ad allinearle tutte. `docs/compat.md` dice già che un test imposta da sé la modalità di gioco.
5. **Dopo il Task 9**, che fa girare `m4d_shots.sh` sulle quattro varianti, vanno aggiunti i numeri della B sulle due Fabric. Oggi la testata dello script (il blocco delle soglie) e `tools/client/README.md` dicono che la B è misurata solo su 1.21.1-neoforge e 1.20.1-forge.

## Il mondo dei test di Forge 1.20.1 (`9caf819`)

In `build.gradle.kts` il task `cleanGameTestWorld`, per la variante con loader `forge`, riscrive `run-gametest/server.properties` con `level-type=minecraft\:flat`, `level-seed=0` e `generate-structures=false`. Commento, `description` del task e una frase in `docs/compat.md` lo dicono.

| | Comando | Esito |
| --- | --- | --- |
| Rosso | build di prima, seme −1534502362290643702 scritto a mano nel file; `bash tools/run_gametests.sh 1.20.1-forge` | `3 required tests failed`: i tre test della tramoggia, per binari e una torcia a terra |
| Verde | con la correzione, partendo da quel file; lo stesso comando due volte | `OK 1.20.1-forge: 310 …` tutte e due le volte |
| `level.dat` | letto dopo ogni corsa | seme 0, overworld `minecraft:flat`, strutture 0; prima `minecraft:noise`, strutture 1 |

Dettagli in `mondo-forge120.txt`. Nel log di Forge compare una riga ERROR del gioco base, `No key layers in MapLike[{}]`: non nomina la mod e il controllo dei log non la segnala.

## I due test in mondo

In `CellGameTests`, come li chiede il brief:

- `placedFrameLightsFollowTheCell`, sulle due corporature: accese con 3 000 RE, spente tolta la cella, accese rimessa, spente con una cella vuota.
- `wornTorsoLightsFollowTheCell`: accese con 1 RE; spente al tick del salto che svuota la cella; di nuovo accese dopo il cambio con 9 000 RE, con `frame_armor` 15 e `frame_speed` −0,15; un torso di prima senza la chiave `unlit` corretto dal primo tick.

| | Difetto messo apposta | Messaggi (`bash tools/run_gametests.sh 1.21.1-neoforge`, uscita 1) |
| --- | --- | --- |
| Rosso | `new SuitSummary(pieces)` in fondo a `SuitSummary.of`, quello del brief | `placed_frame_lights_follow_the_cell … STANDARD: lights on without a cell`; `worn_torso_lights_follow_the_cell … lights on at 0 RE` |
| Rosso, aggiunto | il pesante sempre acceso in `SuitSummary.of`; `SlotGuard` che per uno stack nuovo si fida del riassunto già visto | `HEAVY: lights on without a cell`; `the first tick left an older torso lit at 0 RE` |
| Verde | nessuno | `OK 1.21.1-neoforge: 312 …` |

I rossi erano attesi: con il primo difetto il riassunto è sempre acceso. Il secondo giro prova i pezzi che il primo non raggiunge, il pesante e l'ultimo passo. Difetti tolti, `git diff` vuoto. Dettagli in `luci-in-mondo.txt`.

## Gli strumenti di misura

**`arm_measure.sh`**: i tre rettangoli in `buio.png` e `chiari=1400 riquadro=220x110+100+100`. `--selftest` dà `OK arm_measure`. Fallisce se tolgo la condizione sul rosso, sul verde o sul blu di `luci`, o se sposto la soglia di `chiari` a 50. La prova di prima vedeva solo quella sul blu (`selftest-arm_measure.txt`).

**`m4d_shots.sh`**:

- due esecuzioni, la A con i passi e le soglie di prima e la B in `<cartella>/spenta` con la vista piatta; la B parte solo se la A è riuscita;
- `SPENTA_RECT=960x240+0+200`, `VISOR_DAY_MIN=350` e `SPENTA_MAGENTA_MIN=8790`, metà dei 17598 misurati;
- i controlli `spenta-giorno` e `spenta-buio`, e due misure in più in `giorno`: i chiari e il riflesso del vetro;
- `unset EXO_SHOT_MAIN_HAND`; una variante sconosciuta esce con 2 prima di tutto; "solo controlli" fallisce con un `log-check.txt` non vuoto della A o della B, e la riga finale dice che l'esecuzione è saltata.

## Nel client vero

`EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>`: `OK`, undici controlli, `log-check.txt` vuoti (`m4d-neoforge.txt`, `m4d-forge.txt`; gli scatti della B in `scatti-neoforge/` e `scatti-forge/`).

| | 1.21.1-neoforge | 1.20.1-forge |
| --- | --- | --- |
| `spenta-giorno`: luci / magenta | 0 / 17598 | 0 / 17461 |
| `accesa-giorno`: luci | 2248 | 2247 |
| `spenta-buio` / `accesa-buio`: luci | 0 / 2247 | 0 / 2247 |
| visiera di giorno: chiari / riflesso del vetro | 719 / 30 | 713 / 30 |
| durata | 375 s | 376 s |

I controlli di prima passano con le soglie di prima. Ho guardato gli scatti: fra uno spento e il suo acceso l'inquadratura è la stessa e cambiano solo la cella e le spie.

**Copie guastate, "solo controlli"** (`copie-guaste.txt`, e per `giorno` `orizzonte-e-visiera.txt`; le prime tre e le quattro di `giorno` su tutte e due le varianti, le altre su 1.21.1-neoforge):

| Copia | Esito |
| --- | --- |
| `accesa-giorno` al posto di `spenta-giorno` | `KO spenta-giorno` |
| `vuoto` di `m4p1_shots.sh` al posto di `spenta-giorno` | `KO spenta-giorno` |
| `spenta-buio` al posto di `accesa-buio` | `KO spenta-buio` |
| `spenta-giorno` al posto di `accesa-giorno` | `KO spenta-giorno` |
| `accesa-buio` al posto di `spenta-buio` | `KO spenta-buio` |
| il vetro di `luce-fronte` dipinto di nero | `KO giorno` (chiari 689 e 683, riflesso 0) |
| `luce-fronte-rotto` al posto di `luce-fronte` | `KO giorno` (chiari 0, riflesso 0) |
| `luce-fronte-nudo` al posto di `luce-fronte`: niente elmo né vetro, si vede il viso del pilota | `KO giorno` (chiari 892, riflesso 0) |
| `buio-fronte` al posto di `luce-fronte`: il vetro c'è, l'elmo attorno è nero | `KO giorno` (chiari 30, riflesso 30) |
| una riga in `log-check.txt` della A, poi della B | `FAIL`, con il file nominato |
| manca `spenta/accesa-buio` | `FAIL … mancano gli scatti: spenta/accesa-buio` |

**Due difetti veri nel codice**, sequenza intera su 1.21.1-neoforge (`difetti-nel-client.txt`):

- senza lo strato delle luci: `controlli falliti: luci fronte stati ossa ricarica telaio notte spenta-giorno spenta-buio`;
- con le luci sempre accese: `controlli falliti: spenta-giorno spenta-buio`, e i nove di prima passano.

Tolti tutti e due, `git diff` vuoto.

**Non provato nel client:** le luci spente sulle due varianti Fabric, viste di fronte e sul telaio piazzato. Per il telaio piazzato c'è il test in mondo; lo dicono anche la testata dello script e il README.

## Il vetro della visiera in `giorno` (`634ab6d`)

`giorno` tiene le due misure che aveva e vuole anche `colore luce-fronte 36545A 80x12+440+266` di almeno 10. Colore e soglia hanno un nome nel blocco delle soglie, `GLASS_TINT` e `GLASS_DAY_MIN`; la soglia è la metà di 30 arrotondata per difetto alla decina, come le altre. La riga del verdetto stampa anche la terza misura.

| Scatto | Riflesso |
| --- | --- |
| `luce-fronte`, quattro varianti, tre esecuzioni di prima | 30, sempre nel riquadro `6x5+462+270` |
| `luce-fronte-rotto` e `luce-fronte-nudo`, gli stessi | 0 |
| `luce-fronte` senza lo strato delle luci (1.21.1-neoforge) | 30 |

| | Prova, "solo controlli" | Esito |
| --- | --- | --- |
| Prima, script di `5160b71` | il vetro nero (due varianti) e `luce-fronte-nudo` (1.21.1-neoforge) | `ok giorno`: il difetto passava |
| Dopo | le cartelle buone di 1.21.1-neoforge e 1.20.1-forge | `OK`, undici controlli |
| Dopo | le quattro copie di `giorno` della tabella qui sopra, su due varianti | `controlli falliti: giorno`, e solo quello |
| Dopo | le cartelle dei due difetti veri | gli stessi controlli falliti di prima; `giorno` passa |

Le copie con `luce-fronte-nudo` e con `buio-fronte` le ho aggiunte io: mostrano che ogni metà rifiuta qualcosa che l'altra lascia passare.

La testata dello script e il README dicono che cosa vede ogni metà: i chiari sono l'elmo attorno al vetro e rifiutano un fronte nero; il colore è il vetro e rifiuta un vetro che manca o è nero. La frase "un vetro che manca lo vede `ossa`" non c'è più. `m4d-grafica.md` non la ripeteva: non l'ho toccato.

Nello stesso commit ho corretto due cose vicine:

- il blocco delle soglie, che faceva credere che i numeri della B valessero anche per le due Fabric e per la seconda prova del design, che non li ha;
- la durata dei controlli, da circa 25 s a circa mezzo minuto: la misura in più costa circa 3 s (26-29 s contro 23-25).

Comandi: `check_sources.sh` `OK sources`; i due selftest `OK arm_measure` e `OK passi`; `git diff --check` vuoto. Nessuna build: cambiano solo uno script e un documento.

## I documenti e i due commenti

- `docs/compat.md`: il componente `lit`, la passata spenta, `SuitView`, la chiave `unlit` (anche nella tabella delle chiavi) e l'anteprima della stazione.
- `tools/client/README.md`: le due esecuzioni, i controlli, che cosa fallisce senza lo strato, `EXO_SHOT_MAIN_HAND` ed `EXO_SHOT_PLAIN_VIEW`, le durate.
- `m4d-grafica.md`: il punto B e il passo 15. "Dettagliata" è diventata "Sofisticata" in `m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md` e nel commento di `client_shot.sh`.
- Javadoc di `SuitRenderer.render`: le luci sono accese solo se lo sono quelle della vista.
- Javadoc di `DebugWear.wear`: i pezzi sono quelli del riassunto, le luci sempre accese, perché la cella è sempre carica.

## Comandi di fine task

Sull'albero di `5160b71`; quelli di `634ab6d` sono nella sezione sul vetro. Uscite intere in `fine-task.txt`. Dopo la build sono cambiate solo due righe di `docs/compat.md`; `check_sources.sh` l'ho rifatto dopo. Finita l'ultima prova con un difetto ho rifatto la build sul commit: `BUILD SUCCESSFUL`, 497 JUnit per variante, `OK jars`.

| Comando | Uscita |
| --- | --- |
| `./gradlew … :build … :collectJar` (gli otto task) | `BUILD SUCCESSFUL in 48s` |
| JUnit | 497 su ognuna delle quattro varianti, 0 falliti, 0 saltati |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| `arm_measure.sh --selftest`, `client_shot.sh --selftest` | `OK arm_measure`, `OK passi` |
| `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'` | vuoto |
| `grep -rn Dettagliata docs/test-in-gioco tools/client` | vuoto |

`bash tools/run_gametests.sh`:

```
OK 1.20.1-forge: 312 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 312 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 312 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 312 test obbligatori passati, nessun avviso fuori elenco
```

## File cambiati

- `9caf819`: `build.gradle.kts`, `docs/compat.md`.
- `5160b71`: `gametest/CellGameTests.java`, `compat/client/SuitRenderer.java` e `frame/DebugWear.java` (solo Javadoc), `tools/client/m4d_shots.sh`, `arm_measure.sh`, `client_shot.sh` (un commento) e `README.md`, `docs/compat.md`, `docs/test-in-gioco/m4d-grafica.md`, `m3a-vedere-il-telaio.md` e `m3b-entrare-e-uscire.md`.
- `634ab6d`: `tools/client/m4d_shots.sh`, `tools/client/README.md`.

## Rilettura del mio diff

Trovato e corretto prima del commit:

- righe di Javadoc oltre 120 colonne in `CellGameTests` e `DebugWear`;
- la notte dava un conto diverso secondo la corsa, non secondo la variante: 2745, 2756 o 2765;
- due voci di `docs/compat.md` elencavano ciò che fa l'anteprima della stazione senza le luci;
- il README citava le prove senza client sulle cartelle della seconda prova del design, che non hanno gli scatti della B.

`LUCI_RETRO_MIN` (1380) vale anche per gli scatti accesi della B, che hanno 2247 luci: è la soglia che chiede il brief, più alta della metà di 2247.

Fra i file ignorati da git ho cancellato una volta `versions/1.20.1-fabric/run-gametest/server.properties` (il gioco lo ricrea), e le corse hanno riscritto le cartelle `run-gametest`, `run-shot-server` e `run-shot-client`.
