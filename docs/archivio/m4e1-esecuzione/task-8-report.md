# Task 8 — Checklist e documenti: rapporto

**Stato: finito**, in due giri: qui il primo, in fondo il secondo, con i numeri delle corse finali (non c'è più nessun `@@`).
Clone `<scratchpad>/m4e1/cloni/documenti`, ramo `m4e-documenti`, BASE
`2bb744b0ab8a815020e4e2b411fa649f85cd7ec3`. Nessun codice: `src/` non cambia, e sotto `tools/` cambiano solo, nel secondo giro, il
commento di uno script e il README. Prove in
`task-8-prove/`; corse intere e filmati in `<scratchpad>/m4e1/t8/` (sotto, `T`).

| Commit | |
|---|---|
| `18ca06b` | docs: i testi che la 4e-1 ha reso falsi o lasciato corti |
| `e1f36a6` | docs: la 4e-1 in README, compat.md e design M4, i numeri delle corse finali ancora da mettere |
| `69c9df5` | docs: la checklist della parte 4e-1, il primo istante |
| `f04390e` | docs: il posto di chi entra lo dice il server, non il film |

## Che cosa ho fatto

| File | Che cosa |
|---|---|
| `docs/test-in-gioco/m4e-animazioni.md` (nuovo) | la checklist: 17 passi, circa 12 minuti su ogni variante (1-9 e 17) e 8 in più su una 1.20.1 e una 1.21.1 (10-14); il 15 vuole un secondo giocatore, il 16 un'altra mod. Due domande per il proprietario |
| `docs/test-in-gioco/m3b-entrare-e-uscire.md` | nota in testa con i passi che cambiano; la riga della tabella (:83), il paragrafo (:93) e il passo 14 dicono il comportamento vecchio solo per i jar di prima |
| `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md` | :53 e :54: la voce sul teletrasporto comincia dai jar di cui parla; 0,4 per asse (in un angolo si fa più strada); il tappeto; rimandi ai passi 12 e 13 nuovi |
| `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md` | :35 e la riga della 4e; §12.14 (0,4 per asse, tappeto e neve, "in cima" solo dove di lato non c'è posto); §13 (i cinque casi provati nel gioco, per nome; l'attimo senza tuta **chiuso**) |
| `docs/superpowers/specs/2026-11-13-m3-telaio-design.md` | :239 e :328 (rimando a design M4 §23; `getInstanceId` chiuso senza farlo); la riga sulle braccia del pilota, chiusa |
| `docs/superpowers/specs/2026-11-19-m4-stazione-design.md` | §23.11 nuovo ("La 4e-1, fatta: che cosa è andato diverso, e le misure"), nella forma della fine di §21; §23 e §23.8 riletti; domande 17 e 18 in §9; la riga della 4e in §6 |
| `docs/compat.md` | la voce unica "Il primo istante: che cosa resta"; la voce sullo smontaggio da dentro e quella sull'arrivo accanto a un ostacolo; `suit_motion` fra i messaggi provati |
| `README.md` | :11 (basta la mano libera; ci si scosta di lato; il capoverso sulla 4e-1); 369 test; gli script; gli elenchi di design, piani e checklist |

## Che cosa ho provato, e com'è andata

**Nel client vero, i passi della checklist nell'ordine della pagina.** Una copia usa-e-getta di `client_shot.sh`
(`task-8-prove/client_shot-usa-e-getta.diff`: scrive in chat come una persona e tiene premuti i tasti) fa i passi 1-14 di fila,
con i comandi della pagina.

- **1.21.1-neoforge**, `prova1.sh`: uscita 0, 403 secondi, nessuna riga della mod nel log.
- **1.20.1-forge**, `prova2.sh`: uscita 0, 416 secondi, nessun comando rifiutato. La prima volta si era fermata a 222 secondi: un
  fotogramma perso in un film, e `client_shot.sh` non perdona. Intanto lavoravo le immagini dei film di prima, senza `nice`:
  è la causa probabile. Nella mia copia adesso è un avviso, e nella corsa buona non è uscito.
- **1.21.1-neoforge**, due corse corte: `prova3.sh` (131 secondi: la vasca del passo 11 com'è adesso) e `prova4.sh` (132 secondi: il
  passo 12 com'è adesso). Uscita 0, log pulito. **Su 1.20.1-forge queste due correzioni non si sono riviste**, e la checklist lo
  dice: lì la vasca era più corta, e il passo 12 finiva senza guardare a terra.

Le viste sono in `prova-neoforge/`, `prova-forge/` e `prova-neoforge-corte/` (strisce di fotogrammi attorno a ogni cambio, fogli,
scatti). Le due varianti fanno ciò che la pagina dice, passo per passo.

**TDD.** Non c'è codice, quindi non c'è un test rosso. Il corrispondente sono le frasi della pagina che le prove hanno smentito, e
che ho corretto:

1. passo 6: dopo F5 due volte la barca non si vede, sta sotto il bordo dello schermo: la pagina dice di abbassare lo sguardo;
2. passo 11: la vasca era corta, e la telecamera alle spalle finiva fuori dal vetro: allungata;
3. passo 11: la tuta si rialza in 0,65-0,7 secondi, non in "circa mezzo": "poco più di mezzo secondo", qui e nei documenti;
4. passo 9: i cuori con l'Avvizzimento diventano neri, e "te ne restano due" senza dirlo non si capiva;
5. passo 12: "ai tuoi piedi ci sono i sei pezzi e la cella" non si vede: cadono tutti nello stesso punto, e da sopra sono una stella
   di righe scure. La pagina lo descrive, e il conto dei sette oggetti lo fa nella barra, dopo i dieci secondi.

**Scritte del gioco e della mod**: `scritte.py` cerca ogni frase fra virgolette nei file della lingua (italiano e
inglese del gioco per 1.20.1 e 1.21.1, inglese della mod). Ci sono tutte; quelle composte ("Comandi: Sì", "Blocchi piazzati: 2") pezzo
per pezzo.

**Comandi**: `comandi.py` cerca ogni comando dei passi 1-14 fra quelli scritti in chat nelle quattro corse: 79 comandi, 55 diversi,
tutti provati.

**Calcolo** (`calcolo/`): le classi di collisione vere delle due versioni, con un tappeto e da uno a tre strati di neve a varie
distanze. Risultato identico sulle due versioni: è la fonte di ciò che compat e il design del pesante dicono su tappeto e neve.

**Le uscite di prima** (`uscite-codice-di-prima/`): i `.csv` del Task 1 ricontati con la tolleranza di due pixel.

### Ogni attesa, e la riga che la rende vera

Percorsi sotto `src/main/java/com/toxineren/exoframes/`.

| Passo | Codice |
|---|---|
| 1 | `client/CellSwapKey` :71 (`counting`), `client/SuitHands` :61-62; `frame/FrameSounds`: ENTER è il pistone che si ritrae, EXIT quello che si allunga |
| 2 | ingresso: `frame/FrameEntry` :169-177 (teletrasporto, testa, annuncio, slot, via il telaio, suono, riga dei tasti); uscita: :233-235; `frame/SuitMotion` :108-121; `entity/ExoframeEntity` :108 (il telaio nasce dritto); il braccio fermo: `frame/FrameInteractions` :134 e :220 (`CONSUME`) |
| 3 | `record.yaw()` in `FrameEntry` :169-171; le gambe: `SuitMotion` :120-121 |
| 4 | gli stessi, con `client/SuitCamera` :62 (`BuildLook.cameraFactor`) |
| 5 | `FrameEntry` :259 (slot subito dopo il telaio nato) |
| 6 | `SuitMotion` :108-115 (`stopRiding`, e il posto anche per chi era a bordo) |
| 7 | `SuitHands.down` e `gameHand`, `client/FirstPersonArm` :228 |
| 8 | `frame/ExitHold.tick`, `CellSwapKey` :71, `frame/CellSwap` :92 (nessuna cella migliore) |
| 9 | `CellSwapKey.tick`: con una schermata aperta il conto si ferma |
| 10 | `client/PilotPose` :99-102; l'ordine dei pezzi: `FrameInteractions` :256 (`bandNearestFirst`) |
| 11 | il gioco (`LivingEntity.updateSwimAmount`, 0,09 per tick); la riga: `frame/SuitTick` :226 |
| 12 | `FrameInteractions` :244 (`NOT_THE_HAND`) e :265; `frame/Handouts` :30 (200 tick) |
| 13 | `SuitTick` :176-179, `frame/PortalArrival` :54 |
| 14 | `client/StationPaintPanel` :97 e :116 (`veiled`) |
| 15 | `SuitMotion` :65 (entro 160 blocchi) e :109-115 (`slideTo` in un passo); `FrameSounds` :94 (`playSound(null, …)`, lo sentono tutti). **Nel client non l'ha visto nessuno**, e la pagina lo dice |
| 17 | le righe cercate da PowerShell sono quelle che la mod scrive nel log |

## I `@@` da riempire dopo le corse finali (fatto: vedi "Secondo giro")

| Dove | Che cosa ci va |
|---|---|
| `README.md` :43 | i minuti di `m4b_shots.sh` ("da @@ a @@"); di `m4e_shots.sh` i controlli, i minuti, i GB |
| `docs/compat.md` :47 | gli ingressi filmati con `m4e_shots.sh`, sulle quattro varianti in tutto |
| `docs/test-in-gioco/m4e-animazioni.md` :46 | il numero dei controlli e la data |
| `docs/test-in-gioco/m4e-animazioni.md` :52 | il nome del controllo della barca (nell'ondata è `ingresso-barca`) |
| `docs/test-in-gioco/m4e-animazioni.md` :57 | l'esito delle sei sequenze di prima e quello del server dedicato, sulle quattro varianti |
| design M4 §23.11 :1530 | una frase: che cosa non andava nella misura, e come l'ondata l'ha cambiata |
| design M4 §23.11 :1534 | ingressi e uscite sulle quattro varianti |
| design M4 §23.11 :1535 | dove stanno adesso le luci a fine ingresso, con i due telai |
| design M4 §23.11 :1537 | controlli, minuti e GB di `m4e_shots.sh` |
| design M4 §23.11 :1540 | il server dedicato sulle quattro varianti |

**Frasi senza `@@` che l'ondata può rendere vecchie**, da rileggere nello stesso giro (ho guardato il suo lavoro in corso, non
ancora committato):

- design M4 §23.11, "La tuta storta": **20** pixel è la misura di prima; con le luci contate solo attorno al centro diventano 18;
- design M4 §23.11, "La finestra delle mani": il braccio non si cerca più solo da 100 a 200 millisecondi, ma dal primo fotogramma;
- `m4e-animazioni.md` :54-55 (che cosa provano `mani-ingresso` e `mani-r`) e la data nel titolo "Già verificato";
- `README.md` :43, "serve numpy, e ffmpeg": l'ondata vuole ffmpeg dalla 5.1.

**Tre scatti da sostituire**, di chi coordina: i testi li descrivono già come vengono con la 4e-1. In
`docs/test-in-gioco/m3b-screenshot/`: `1.21.1-neoforge-entrato-subito.png` (nelle corse finali è `06-entrato-subito.png`, già
fatto e guardato: la tuta è dritta, con le braccia giù e l'HUD), `1.20.1-fabric-dentro-davanti.png` (`09-dentro-davanti.png`) e
`1.21.1-fabric-uscita-tasto-tenuto.png` (`10-uscita-tasto-tenuto.png`). Finché non ci sono, i passi 2 e 10 della checklist nuova e il
14 della 3b mostrano la tuta vecchia.

## Dove l'incarico non torna con ciò che ho trovato

1. **La neve.** Uno strato solo non ha collisione, quindi non è un ostacolo: non si sale e non ci si sposta. Il sedicesimo di blocco
   vale per il **tappeto**; due strati alzano di un ottavo, quando di lato ci vorrebbe di più. I testi dicono così.
2. **Le cose ai piedi**: sette senza armatura custodita (sei pezzi e la cella), **undici** con un'armatura intera; non "fino a dieci".
3. **Le uscite sbagliate di prima**: 16 su 24 con la tolleranza di due pixel, non 15. Gli ingressi restano 24 su 24.
4. **A piedi, con il posto dell'armatura preso** e l'armatura in mano, il gioco la scambia: la voce di compat lo dice.

## Comandi di fine task

`git diff --stat 2bb744b -- src tools` è vuoto, quindi niente build, JUnit, `check_jars.sh` e test in mondo: restano 600 JUnit e 369
test in mondo. Gli altri, su `69c9df5` (`fine-task.txt`), tutti con uscita 0; su `f04390e` rifatti i primi due:

```
OK sources
OK data
OK art
OK arm_measure
OK passi
OK measure_lib
OK suit_reference: 49 casi
OK film
```

`tools/art/names.py` sui file cambiati (`nomi.sh`): nessuna riga nuova. Collegamenti dei file cambiati: nessuno rotto.
`tools/log_allowlist.txt` e `src/main/resources/` non cambiano.

## Autorevisione

- Riletto ogni diff contro il codice. Trovato e corretto: checklist e `compat.md` attribuivano ai filmati anche il posto di chi entra,
  che il film non può vedere (la telecamera lo segue): ora lo dicono del server.
- Fuori dall'elenco dell'incarico, per coerenza: le domande 17 e 18 in §9 e la riga della 4e in §6 del design M4, la riga sulle
  braccia del pilota nel design M3, "ventitré controlli" di `m4b_shots.sh` nel README.
- I minuti della checklist (12 e 8) sono una stima: nel cloud i passi 1-14 durano sette minuti, ma i comandi li scrive uno script.

## Da sapere

- **Il passo 15 è scritto dal codice e dai test in mondo, non da una vista.** Il 16 pure.
- `ricognizioni/2026-11-19-m4-requisiti.md`: la proposta suggeriva una nota in testa; non è nell'incarico, non l'ho toccato.
- Il grafo non conosce la checklist nuova né i titoli nuovi: `graphify update .` lo lancia chi coordina.

---

# Secondo giro (1° gennaio 2027)

Prima ho portato nel clone la testa di chi coordina (`79f2a3e`, unita senza conflitti in `1c63afd`), poi ho riletto il rapporto
dell'ondata, le teste di `film.py` e `m4e_shots.sh` e il piano della 4e-2.

| Commit | |
|---|---|
| `1c63afd` | Merge del ramo m4e-primo-istante in m4e-documenti (solo per allineare il clone) |
| `0a4be9c` | docs: i numeri delle corse finali della 4e-1, e cio' che la misura corretta ha cambiato |

## I sei punti

1. **Ogni `@@`** è riempito: README :43, `compat.md` :47, la checklist (:46, :52, :57), design M4 §23.11.
2. **Le frasi invecchiate**: 18 pixel e non 20, e dove stanno adesso le luci; la finestra delle mani dal primo fotogramma senza
   telaio; ffmpeg dalla 5.1; che cosa provano `mani-ingresso`, `mani-r` e le uscite; la data di "Già verificato".
3. **Design M4 §23.7**: un'uscita rifiutata non manda slot, chi rinasce non eredita il conto. **§23.11**: come sbagliava la misura, e in
   due frasi com'è stata corretta.
4. **`velo-livello`**: tolto "solo su 1.21.1-neoforge" da `m4b_shots.sh` (un commento, la sola riga di script toccata), da
   `tools/client/README.md` (due punti) e dalla checklist della 4b.
5. **README**: l'elenco dei piani è completo (ogni piano di `docs/superpowers/plans/` c'è), quindi ho aggiunto M4e-2.
6. **§23.11, "Per la 4e-2"**: una riga con il piano. Resta ciò che il piano non dice: il gancio d'avvio di §20 e il portale che scatta
   appena lo si tocca.

## Numeri controllati da me

Dai `.csv` delle quattro corse di `m4e_shots.sh` (`task-8-prove/secondo-giro/numeri-dai-csv.txt`), non ricopiati: 56 ingressi, 8 dalla
barca, 48 uscite, 0 fotogrammi vuoti o sbagliati; il centro delle luci in ogni fotogramma con la tuta fra 478,7 e 479,1 (tuta
ferma 478,7), nel pesante 479,5 (479,4). Nei quattro film di `mani-ingresso` il braccio ricompare dopo 250-267 millisecondi ed è al suo
posto dopo 383-400: dentro gli intervalli che il design già dice. `velo-livello`: 320 e 320 nei due log che ci sono.

## Scritto come se fosse già passato

Mentre scrivo, 1.21.1-fabric e 1.20.1-fabric non hanno finito le sei sequenze di prima e il server. Se qualcosa va diversamente, le frasi
da correggere sono queste:

- `m4e-animazioni.md` :57 (sequenze e server sulle quattro varianti) e design M4 §23.11, "Le altre sequenze" (**28 controlli sulle
  due Fabric è dedotto**: 34 li fa solo la prima variante, che parte anche senza un file di config);
- `velo-livello` sulle quattro varianti: `tools/client/README.md` :203 e :217, `m4b_shots.sh` :273, `m4b-riparare-verniciare.md` :86;
- README :43, "da quattro a sei minuti" per `m4b_shots.sh`.

## Non toccato, da sapere

- `tools/client/README.md` :492 e `m4b_shots.sh` :268 dicono ancora "da quattro a cinque minuti" (232-281 secondi, misurati il 25
  dicembre): non erano nell'elenco. Il README dice da quattro a sei, come chiesto.
- I tre scatti di `m3b-screenshot/` restano di chi coordina.

## Comandi di fine task

Su `0a4be9c` (`task-8-prove/secondo-giro/fine-task.txt`), tutti con uscita 0: `OK sources`, `OK data`, `OK art`, `OK passi`, `OK
measure_lib`, `OK suit_reference: 49 casi`, `OK film`, `OK arm_measure`. `git diff --stat 79f2a3e -- src` è vuoto: niente build, JUnit,
`check_jars.sh` e test in mondo. `tools/art/names.py` sui file cambiati: nessuna riga nuova; nessun collegamento rotto; i comandi dei
passi 1-14 restano quelli provati.
