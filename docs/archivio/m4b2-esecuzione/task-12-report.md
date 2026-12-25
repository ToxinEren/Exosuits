# Task 12: checklist e documenti. Rapporto

Stato: **finito**, in un giro solo: i numeri delle corse sono arrivati da chi coordina mentre lavoravo, e sono già nei documenti.

- Checkout: `<scratchpad>/m4b2/cloni/documenti`, ramo `m4b2-documenti`, partenza `c0cd447`. Niente push.
- Commit, tutti firmati:
  - `877e8e1` `docs: la checklist della stazione intera, con la vernice e i preset, e i documenti`
  - `8057309` `docs: README.md dice giusto che cosa fa la sequenza della 4b con i preset`
  - `6207326` `docs: i numeri delle corse nei documenti della vernice`
- Il brief ne chiede uno. Il secondo corregge una frase trovata rileggendo, il terzo mette i numeri arrivati dopo: un commit non si riscrive.
- `src/` e `tools/` non sono toccati. 13 file, 587 righe aggiunte e 262 tolte.

## Che cosa ho fatto

| File | Che cosa |
|---|---|
| `docs/test-in-gioco/m4b-riparare-verniciare.md` (nuovo, 474 righe) | la checklist della 4b intera: passi 1-25 con il loro numero e i testi di adesso, passi 26-52 nuovi, "Già verificato", che cosa il cloud non prova, che cosa riportare, le scelte da mostrare al proprietario |
| `docs/test-in-gioco/m4b1-riparare.md` | diventa un rimando di cinque righe (design §21.9, RP§5.1); i passi hanno gli stessi numeri nella checklist nuova |
| `m4a-stazione.md`, `m4p2-pesante-banco-e-stazione.md`, `m4p3-grafica-pesante.md`, `m4d-grafica.md`, `m4c-hud.md`, `m3b-entrare-e-uscire.md` | note in testa e testi della schermata corretti ("Max: N", "Holds armor"); nessun passo rinumerato |
| `README.md` | :11 la 4b-2, :16 i riporti, :35 353 test, :41 le due chiavi, :43 le sequenze, :65 e :68 gli indici |
| `docs/compat.md` :500-505 | i sei limiti di design §21.10 in "Limiti noti e rinvii" |
| `docs/arte/README.md` | nuova sezione "Le sedici tinte" (:107), la voce "Colori" del pesante (:212); la riga :103 è identica a prima |
| design M4 | :844 "You need: 1 × Iron Ingot"; nuovo §22 "Riporti della parte 4b-2" (:1277-1299) |
| design exoframe pesante | :994 e :1219, le due voci che la 4b-2 ha chiuso |

`tools/art/README.md:674-676` e i paragrafi dei preset in `docs/compat.md` erano già giusti: controllati, non riscritti.

## Che cosa ho provato

Nessun Gradle, nessun client, nessun server, come chiede l'incarico. Niente rosso e verde: sono solo documenti.

Comandi di fine task, su `6207326` con l'albero pulito (`task-12-prove/fine-task.txt`):

| Comando | Esito |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `arm_measure.sh --selftest` | `OK arm_measure` |
| `client_shot.sh --selftest` | `OK passi` |
| `measure_lib.sh --selftest` | `OK measure_lib` |
| `suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| `git diff --stat c0cd447 -- src` | vuoto |
| `git diff --check c0cd447..HEAD` | pulito |

Controlli dei documenti (passo 3 del brief):

- **Percorsi** (`percorsi.txt`): 140 guardati, 13 non trovati, tutti attesi. Cinque sono file del mondo o della config, o `.superpowers/`. Otto sono i quattro scatti nuovi per le due varianti, che porta chi coordina.
- **Passi** (`passi.txt`): la checklist ha i passi da 1 a 52, nessuno manca. L'unico "MANCA" (:146) è un falso: "passo 46" è suo, e lo script lo attribuisce a `m1-setup.md`, nominato lì accanto.
- **Nomi** (`nomi.txt`): `names.py` esce con 1 e dà sette righe, le stesse sette del commit di partenza, nessuna fra quelle che ho cambiato.
- **Conti dei test, dai sorgenti**: 589 `@Test`, erano 516 all'inizio della parte, e i 73 nuovi sono divisi per classe come dice la checklist; 353 righe `add(tests,` contate come fa `run_gametests.sh`. I 35 nomi di test in mondo citati esistono tutti.
- **I 22 nomi dei controlli** nella tabella della checklist sono quelli del README dell'ondata e di una corsa vera.
- **Riporto sul ramo** (`riporto.txt`): i tre commit si riportano puliti sull'ondata `2449975` e sul ramo di chi coordina a `9ac0b2c`, provato con `git merge-tree`. Una fusione diretta con `9ac0b2c` invece ha conflitti, perché lì l'ondata è fatta di commit riportati: servono tre cherry-pick.

## Su che cosa poggiano i numeri delle corse

Sono di chi coordina, non di corse mie. Li ho confrontati con i log che c'erano:

| Che cosa | Da dove |
|---|---|
| 589 JUnit e 353 in mondo, quattro varianti | `task-ondata-report.md:65-73`, su `c0cd447`: lo stesso `src/` del mio ramo |
| `m4b_shots.sh`, 22 controlli | corse vere su neoforge e forge. Sulle due Fabric i 22 controlli sono rifatti sugli scatti delle corse in anticipo, che ne avevano 21 |
| `m4p2_shots.sh`, 7 controlli | come sopra: corse vere su neoforge e forge, controlli rifatti sugli scatti delle due Fabric |
| `m4a_shots.sh`, 9 controlli | corse del Task 10 (neoforge, forge) e in anticipo (Fabric) |
| server dedicato, 34 e tre volte 28 | corse in anticipo sul codice `51ba7ab` |

Le corse finali sull'ultimo commit erano in corso mentre scrivevo: "passati sulle quattro varianti" vale per quelle qui sopra.

## Righe che tengono i numeri delle corse

Da correggere se le corse finali danno altro:

| File e riga | Numero |
|---|---|
| `README.md:43` | m4a: nove controlli, circa tre minuti; m4b: ventidue, da quattro a cinque minuti; m4p2: sette, circa quattro minuti |
| `README.md:11`, `:35` | verificata sulle quattro varianti; 353 test |
| `m4b-riparare-verniciare.md:75`, `:77`, `:79` | la data, 589, 353 |
| `m4b-riparare-verniciare.md:86`, `:88-110` | ventidue controlli, e la tabella |
| `m4b-riparare-verniciare.md:112` | nove, sette, 34 e 28, quattro varianti |
| `m4b-riparare-verniciare.md:114`, `:116-125`, `:127` | scatti di riferimento, uguali al pixel fra i due loader; la riga 3 dei preset già piena |
| `m4b-riparare-verniciare.md:330`, `:331`, `:341`, `:358` | i passi che rimandano ai quattro scatti nuovi |
| `m4a-stazione.md:96`, `:97` | scatti rifatti; nove controlli |
| `m4p2-pesante-banco-e-stazione.md:27`, `:28` | scatti rifatti; sette controlli |
| design M4 `:1284`, `:1286`, `:1289`, `:1290` | 22, 9 e 7; il confronto al pixel; 34 e 28, da due a cinque minuti; 589 e 353 |

Le durate in secondi stanno solo in `tools/client/README.md`, che non è mio.

## Coppie passo - file:riga

Radice `src/main/java/com/toxineren/exoframes/`. Rilette tutte sul checkout (`coppie.txt`: prima e ultima riga di ogni intervallo).

| Passo | Che cosa lo rende vero |
|---|---|
| 12 (la risposta vince sul costo) | `client/StationScreen.java:231-235` |
| 26 | `configfile/ConfigFile.java:66-69, 86-94, 97-126`; `core/config/ExoframesConfig.java:144-150`; `core/config/ConfigValidation.java:209-223`; `RedstoneExoframes.java:70-75`; i file di prova `tools/server/config-4b1.json:90`, `config-4p3.json:90` |
| 27 | come il 26, e `content/StationBlock.java:250-253`; `station/StationFinder.java:84-90, 107-112` |
| 28 | `client/StationPaintRules.java:108-110, 127-130, 337-342`; `client/StationPaintPanel.java:92-102, 105-114`; `core/station/PaintPlan.java:161-174`; `client/StationScreen.java:273-277`; il telaio nuovo: `frame/FrameEntry.java:120-173, 205-227, 339-341, 375-395`, `frame/DebugWear.java:53-70, 100-115` |
| 29 | `frame/FrameSounds.java:61-62`; suonati in `station/StationPaint.java:93, 147` |
| 30 | `client/StationScreen.java:119, 148-161, 430-436`; `client/StationPaintRules.java:62-79, 127-130, 161-163, 200-201`; `client/StationPaintPanel.java:48-65` |
| 31 | `station/DyeStacks.java:27-53`; `frame/Payment.java:94-134`; `client/StationScreen.java:233-235, 305-307` |
| 32 | `client/StationScreen.java:184, 342-347, 360-369, 386-389, 437, 491-497`; `station/StationPaint.java:139-148`; `client/StationPaintRules.java:122-130` |
| 33 | `core/station/PaintPlan.java:218`; `client/StationPaintRules.java:359-361`; `station/StationPaint.java:122-124` |
| 34 | `core/station/PaintPlan.java:222`; `client/StationPaintRules.java:362-363`; `station/StationPaint.java:147` |
| 35 | `core/station/PaintPlan.java:208-240`; `station/StationPaint.java:147` |
| 36 | `core/station/PaintPlan.java:161-193`; `client/StationPaintRules.java:108-110, 127-130, 369-371`; `client/StationScreen.java:491-497` |
| 37 | `core/station/PaintRegions.java:24-29`; `core/station/PaintPlan.java:217-220`; `client/StationPaintRules.java:200-201` |
| 38 | `station/StationPaint.java:119, 143-145`; `client/StationPaintRules.java:365` |
| 39 | `frame/Payment.java:120-125` |
| 40 | `frame/FrameFitting.java:66-98, 140-162`; `frame/FrameInteractions.java:269`; `content/PieceItem.java:86-99, 130-140`; `client/StationLayout.java:120` |
| 41 | `station/StationPaint.java:146`; `client/FirstPersonArm.java:221-245`; `client/SuitLayer.java:72-95` |
| 42 | `core/station/PaintRegions.java:24-29`; `client/StationPaintRules.java:76-79`; `command/ExoframeCommand.java:163-168, 198-210`; `frame/DebugWear.java:53-70` |
| 43 | `station/StationPaint.java:70-75, 87-95`; `client/StationPresetPanel.java:46-110`; `client/StationPaintRules.java:233-248, 268-307`; `core/station/PaintPlan.java:145-150, 208-213` |
| 44 | `client/StationPaintRules.java:268-296, 345-352`; `client/StationLayout.java:1016-1020`; `client/StationScreen.java:304-313`; `core/station/PaintPlan.java:161-174, 223-228` |
| 45 | `compat/impl/PresetSavedData.java:86-114, 264-282`; `compat/impl/RegistryFile.java:108-149` |
| 46 | `compat/impl/FrameStateSavedData.java:192, 211, 397, 510` (le righe del log che non devono comparire); `station/StationFinder.java:84-101`; test `FrameStateCodecTest.paintedRecordWithLiteralKeys` |
| 47 | `station/StationPaint.java:72`; `station/StationMenu.java:399-435`; `station/StationActions.java:120-123` |
| 48 | `station/StationMenu.java:40-46`; `client/StationScreen.java:491-497` |
| 49 | `core/config/ConfigValidation.java:219-222, 336-352, 436-442`; `configfile/ConfigFile.java:86-92`; `client/StationPaintRules.java:362-363`; `station/StationFinder.java:107-112` |
| 50 | `client/StationLayout.java:977-981, 1016-1020`; `client/StationScreen.java:279-282` |
| 51 | `compat/impl/RegistryFile.java:138-140, 188-212, 219-241`; `compat/impl/PresetSavedData.java:156-211, 227-236` |
| 52 | `configfile/ConfigFile.java:66-95` |

## Dove lo studio e il codice, o la checklist, non coincidono

- **RP§3.5, riga `tavolozza` (:463 nel mio checkout).** Lo studio vuole la lime velata in `dipinto`. Nel codice una tinta che le regioni scelte hanno già resta accesa, anche senza tinte (`StationPaintRules.java:127-130`). Vale il codice, e il passo 32 lo dice. Sul ramo lo studio è già corretto (`fcd68a7`).
- **Passo 36.** La tinta che non basta non ha un suggerimento suo: ha il velo, e il conto in rosso sta in basso a destra ("Cost: 6, you have 5").
- **Passo 44.** Con "applica" spento perché mancano tinte la prova e il costo ci sono lo stesso; con un colore che nessuna tinta fa c'è la prova e non il costo.
- **Passo 48.** Lo studio dice di uscire dal server con la schermata aperta. Da soli non si può, perché Esc chiude prima la schermata: il passo chiude la finestra del gioco con un colore in prova.
- **Passo 49.** Lo 0 e il 2 si provano in un avvio solo, perché le chiavi sono due (tavolozza gratis, preset a due tinte).
- **Passo 51.** Cancellare il solo file dei preset non basta: tornano quelli della copia `_old`. Il passo lo fa vedere, e dice come ripartire da zero.

## Auto-revisione: trovato e corretto

- `README.md:43` diceva che il preset ridato al telaio era quello a cui mancavano le tinte: nella sequenza sono due preset diversi (`8057309`).
- La checklist diceva "su questa parte non ci sono domande aperte". Non è vero: i due disegni di §21.11 aspettano una risposta. Ora dice che lei non fa domande, e non ripropone quella.
- Il design §22 diceva la schermata uguale al pixel sulle quattro varianti, senza condizioni. Ho confrontato i 24 scatti con la schermata aperta (`schermate-quattro-varianti.txt`): fra i due loader di ogni versione è sempre uguale; fra le due versioni lo è con la tuta di fronte, mentre con la tuta girata cambia la sua luce, di 1/255 al più. Ora §22 dice questo.
- Due note nuove dicevano gli scatti "rifatti con questi jar": sono del client di sviluppo, e ora dicono "con la parte 4b-2".

## Dubbi

- **Mai visti nel client vero**, e la checklist lo dice nel passo: la prova che sparisce mentre si gira la tuta (32), "Secondary" che resta scelto dopo F11 (30), una tinta pagata dalla seconda mano (39), le scale 3 e 4 e il gioco in italiano (50).
- **I quattro scatti nuovi** non sono ancora nel ramo: finché chi coordina non li porta, i passi 35, 41 e 43 rimandano a file che non ci sono.

## Visto e lasciato, fuori dal mio elenco

- `docs/test-in-gioco/m3c-giocarci.md:91`, `docs/memoria/mappa.md:40` e `docs/memoria/LEGGIMI.md:48` nominano ancora `m4b1-riparare.md`: il rimando funziona.
- `tools/client/README.md:212` dell'ondata chiama gli scatti "riferimenti della checklist della parte 4b-1" e non elenca i quattro nuovi.
- Il `README.md` della radice non parla di `tools/server/` (ne parla `tools/README.md`).
- `docs/superpowers/specs/2026-11-13-m3-telaio-design.md:322` e `:392` danno ancora per aperto il secondo colore delle gambe, chiuso il 18/12. In quel documento c'è anche un nome di persona, di prima di questa parte.

## Il grafo

È indietro: non ha la checklist nuova, il rimando, "Le sedici tinte" e il §22. Non l'ho aggiornato e non ho toccato `graphify-out/`.
