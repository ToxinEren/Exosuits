# Task 4u-b: i documenti della prima unione — rapporto

Stato: **DONE_WITH_CONCERNS** (le preoccupazioni in fondo: lo scambio dei torsi non è "senza scatti"; qualche aggiunta
oltre la lettera del brief, ciascuna con la ragione, in "Scostamenti dal brief").

- Ramo `m4p1-pesante`, BASE `7f8d2f8f2ae6ca45d9e54fc8714be5f4a646076b`, albero pulito all'inizio. Commit `32c0f7c`
  (non spinto).
- Nessun file di codice cambiato; `graphify-out/` non toccato. **Il grafo è indietro sui documenti**: i titoli della
  checklist nuova e di §11 del design non ci sono (il grafo prende anche i titoli dei documenti); lo rifà chi coordina.
- Le prove usa-e-getta nel client vero stanno nel blocco appunti, mai nel repository:
  `<scratchpad>/4u-b/` (`prova.sh`, `prova120.sh`, le cartelle `prova/neo` e
  `prova/forge` con scatti e log, i fogli `prova/sheet-a.png`, `prova/sheet-b.png`, `prova/sheet-forge-a.png`).
- File cambiati: `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` (nuovo), otto checklist vecchie (una nota in testa
  ciascuna), `README.md`, `tools/README.md`, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md` (§11).

## Le prove usa-e-getta nel client vero (prima di scrivere le viste)

Regola di `docs/memoria/come-si-fa.md`, "Checklist PC": una vista promessa si prova prima. Una esecuzione alla volta,
`EXO_ACCEPT_EULA=true`, opzioni normali (`EXO_SHOT_PLAIN_VIEW=false`, come sul PC).

1. **1.21.1-neoforge** (`prova.sh`, 135 s, uscita 0, `log-check.txt` vuoto, 0 "moved wrongly"):
   - **Lo scambio dei torsi.** Pesante indossato in (0,5; −60; 0,5); `item replace entity Exo armor.chest with
     redstone_exoframes:exoframe_torso` (risposta "Replaced a slot on Exo with [Exoframe Torso Mount]"); quattro
     scatti subito dopo e uno 2 s dopo. In prima persona, interfaccia visibile, pixel diversi dallo scatto di prima
     (`compare -fuzz 2%`): 21 962, 89 480, 82 346, 23 504, poi 0. Nel primo al posto del braccio grigio della tuta c'è il
     braccio del giocatore (la tuta non si disegna: il torso dato dal comando non ha il riassunto), poi la vista che si
     riassesta. Da dietro (F5, F1): 95 730, 130 157, 79 889, 60 856, poi 6 837 (le braccia che oscillano): nel primo il
     pesante non c'è e la telecamera è più bassa, poi torna. Sul server, dopo: nel petto `exoframe_heavy_torso`
     (`execute if data entity Exo Inventory[{Slot:102b,id:...}]`) e il giocatore ancora alto oltre 4,9.
   - **L'inventario** (sopravvivenza, E): l'anteprima mostra solo il mezzo del pesante (il busto marrone), tagliata
     nel riquadro (`prova/neo/c-inventario.png`).
   - **La galleria alta 3** (pietra in y −57 su x 10..14, z −2..2): `debug wear heavy scrap` dentro → a carponi
     (`execute if entity @a[...,y=-58.4,...]` e `unless ... y=-58.3`: alto 1,65); prima persona con la vista bassa
     (`d-carponi.png`); `kill Exo` (con `doImmediateRespawn`): `heavy_exoframe` in (12,5; −60; 0,5), nessun
     `exoframe`; da est (`tp Exo 18.5 -60 0.5 90 -10`, `d-galleria-lato.png`) sotto il soffitto le gambe e la parte bassa
     del busto, il resto dentro il soffitto; anche da nord (`d-galleria.png`).
   - **Il riallineamento**: `kill @e[type=redstone_exoframes:heavy_exoframe]`, poi assente, e dopo 11 s di nuovo un
     `heavy_exoframe` nello stesso punto, nessun `exoframe`.
2. **1.20.1-forge** (`prova120.sh`, 102 s, uscita 0, `log-check.txt` vuoto, 0 "moved wrongly"): lo scambio dei torsi
   in prima persona come sopra (21 962, 97 126, 84 368, 72 987, poi 0; nel primo scatto il braccio del giocatore);
   l'inventario: il pesante esce dal riquadro, copre gli slot dell'armatura e la cima esce dal bordo in alto dello
   schermo (`prova/forge/c-inventario.png`), come la stima del design.

Il perché dell'attimo nello scambio dei torsi [javap sul jar di 1.20.1 con i nomi Mojang]: `MinecraftServer.tickChildren`
fa prima il tick dei livelli (`ServerLevel.tick`, offset 125) e poi quello delle connessioni (offset 197);
`ServerPlayer.tick()` (tick del livello) chiama `containerMenu.broadcastChanges()` (offset 45) e manda al client lo slot
cambiato dal comando; `Player.tick()`, dove stanno `TickEvent.PLAYER_PRE` e `PLAYER_POST`, lo chiama `doTick()` nel tick
delle connessioni, dopo. Quindi il client riceve `exoframe_torso` per un tick, prima che `SlotGuard.tick` (su
`PLAYER_POST`, `frame/SlotGuard.java:64-68`) rimetta il torso del pesante (`:110-128`) e lo mandi al tick dopo.
Sul client `SuitSize.tick` (`RedstoneExoframes.java:91`, `frame/SuitSize.java:114-119`) vede per un tick la corporatura
di oggi e ricalcola le dimensioni, e `SuitLayer` non disegna la tuta (`client/SuitLayer.java:93-115`: un torso senza
riassunto dà una vista nulla). La grandezza non resta mai quella sbagliata: dopo, sui due lati, è di nuovo quella del
pesante, e il server non scrive "moved wrongly".

## Step 1: la checklist `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`

Nella forma di `m4b1-riparare.md` (introduzione, "Cosa c'è da vedere", "Cosa non c'è ancora (non è un errore)", "Già
verificato nella sessione cloud", preparazione A-E, passi 1-19 con le caselle, "Cosa riportare", "Domande per il
proprietario") e con la regola del log di `m4d-grafica.md` (tutte le righe `ERROR` e `WARN`, con la traccia).
Diciannove passi. I posti sono separati, così un passo non tocca l'altro: F (0,5 −60 0,5) e S (0,5 −60 −8,5), i posti
di `m4p1_shots.sh`; le gallerie in x 24..28; x 40 (raccolta), x 50..58 (comandi), x 70 (incavo e fianchi), x 100..120,
F2 (0,5 −60 30,5) con la scatola buia di `m4p1_shots.sh`.

### Le parole

Della mod, da `src/main/resources/assets/redstone_exoframes/lang/en_us.json`: riga 3 "Heavy Exoframe" (oggetto),
10 "Exoframe Torso Mount", 11 "Heavy Exoframe Torso Mount", 20 "Heavy Exoframe" (entità, nel messaggio di `/kill`),
23 "Wearing the scrap exoframe", 25 "Wearing the scrap heavy exoframe", 26 "Deleted the exoframe you were wearing,
with its pieces and its cell; your stowed armor is back", 29 "Placed a scrap exoframe", 30 "Placed a bare heavy
exoframe", 31 "Placed a scrap heavy exoframe", 38 "Exoframe removed; its contents are on the ground", 41 "There is not
enough room for the exoframe here", 52 "Hold to leave the exoframe… %s%%", 62 la riga dei tasti, 120-123 le quattro
righe grigie del suggerimento. Il testo "Hold V to leave the exoframe, R to swap cells; H hides the HUD" è la riga 62
con i tre tasti predefiniti (`frame/EntryHints.java:44-48`, `Component.keybind`).

Del gioco base, dal file della lingua italiana della cache di Loom (`.../objects/9a/9a07b41f...`, il percorso di
`come-si-fa.md`) e da `assets/minecraft/lang/en_us.json` dei jar del gioco 1.20.1 e 1.21.1, letti con `python3 -I`:
`commands.execute.conditional.pass_count` "Il collaudo è stato superato (quantità: %s)" / "Test passed, count: %s";
`commands.execute.conditional.pass` "Il collaudo è stato superato" / "Test passed"; `commands.execute.conditional.fail`
"Il collaudo non è stato superato" / "Test failed"; `commands.clear.test.single` "Trovato una corrispondenza di %s
oggetto/i su %s" / "Found %s matching item(s) on player %s"; `clear.failed.single` "Nessun oggetto trovato in %s" / "No
items were found on player %s"; `commands.item.entity.set.success.single` "Sostituito una casella di %s con %s" /
"Replaced a slot on %s with %s"; `commands.setblock.success` "Cambiato il blocco in %s, %s, %s" / "Changed the block at
%s, %s, %s"; `commands.fill.success` "Blocchi piazzati: %s" / "Successfully filled %s block(s)"; `death.attack.genericKill`
"Qualcosa ha ucciso %1$s" / "%1$s was killed"; `deathScreen.title` "Sei morto/a!" / "You Died!"; `deathScreen.respawn`
"Rinasci" / "Respawn"; `commands.kill.success.single` "Ucciso %s" / "Killed %s"; `commands.gamemode.success.self`
"Impostato la tua modalità di gioco: %s" / "Set own game mode to %s" (con `gameMode.survival` "Sopravvivenza" /
"Survival Mode"); `command.unknown.argument` "Argomento del comando non corretto" / "Incorrect argument for command";
`item.minecraft.iron_helmet` "Elmo di ferro" / "Iron Helmet"; `menu.returnToMenu` "Salva ed esci dal mondo" / "Save
and Quit to Title"; `menu.quit` "Esci dal gioco" / "Quit Game"; `menu.singleplayer` "Giocatore singolo" /
"Singleplayer"; `menu.multiplayer` "Multigiocatore" / "Multiplayer"; `menu.shareToLan` "Rete locale..." / "Open to LAN";
`lanServer.start` "Apri il mondo in rete locale" / "Start LAN World"; `selectWorld.allowCommands` "Comandi" / "Allow
Cheats" (su 1.21.1 `selectWorld.allowCommands.new` "Allow Commands"); `generator.minecraft.flat` "Piatto" / "Superflat";
`selectWorld.mapFeatures` "Strutture" / "Generate Structures"; `options.guiScale` "Scala" / "GUI Scale";
`options.skinCustomisation` "Aspetto..." / "Skin Customization..."; `options.mainHand.right` "Destra" / "Right". I
messaggi di `/execute` [javap, `ExecuteCommand`]: `if entity` passa da `createNumericConditionalHandler` (offset 611) e
riuscendo scrive `pass_count`; `unless` scrive `pass` e, fallendo, `fail_count`. `/clear <oggetto> 0` conta anche gli
slot dell'armatura [javap: `Inventory.clearOrCountMatchingItems` passa da `ContainerHelper` sull'inventario, la cui
`getContainerSize` è `items` + `armor` + `offhand`].

### Le attese, passo per passo, con le righe che le rendono vere

- **Introduzione** ("per capire quali jar hai"): `command/ExoframeCommand.java:163-167` (il letterale `heavy` sotto
  `wear`), `:229-232` e `:241` (la risposta `wear.heavy_scrap`); con i jar di prima `heavy` non è un argomento: il
  gioco risponde `command.unknown.argument`.
- **Cosa c'è da vedere**: i comandi `ExoframeCommand.java:158-183`; il cambio di corporatura `frame/DebugWear.java:58-60`
  (prima `remove`, `:81-96`); la grandezza `core/frame/FrameBuild.java:23` (2,75 e 0,8) e `:83-100`,
  `frame/SuitSize.java:84-90` e `:97-103` (a carponi la posa vanilla 0,6 per 2,75 = 1,65, occhi 0,4 per 2,75 = 1,10);
  uscire `frame/FrameEntry.java:197-220`; rientrare `:142-146`; morire `:232-243` e `:332-353`; raccogliere
  `frame/FrameInteractions.java:242-251` e `content/ExoframeItem.java:101-112`; l'oggetto `content/ModItems.java:27-28`,
  `models/item/heavy_exoframe.json` (`layer0` `redstone_exoframes:item/exoframe`), il suggerimento
  `ExoframeItem.java:120-131`, fuori dalla scheda `content/ModCreativeTabs.java:30-35`; il riallineamento
  `frame/FrameRealign.java:39` e `:63` con `entity/ExoframeEntity.java:123-126` e `frame/FramePlacement.java:112`; il
  segnaposto del torso `content/ModItems.java:59-60`, `frame/Placeholders.java:72-76`, `frame/SlotGuard.java:110-128`;
  il disegno: il segnaposto di design §4.5, scritto da `tools/art/heavy_placeholder.py`, la cella accesa (controllo
  `cella` di `m4p1_shots.sh`); il telaio di oggi: le dieci sequenze sulle quattro varianti (rapporto del Task 4u-a).
- **Cosa non c'è ancora**: il pilota `client/PilotPose.java:73-88` (la regola di oggi, per ogni corporatura), e il
  segnaposto senza finestra (`heavy_placeholder.py`, la forma del cancello: tolto solo il tunnel della cella);
  l'oggetto in mano `PilotPose.java:98` (`SuitScale.S - 1`) e `:176-180` (scala `SuitScale.S`, 1,65, e l'impugnatura di
  oggi); il braccio in prima persona `client/FirstPersonArm.java:207-209` (K e spostamento di oggi, il palmo di oggi
  `:145`); la testa: `compat/impl/client/SuitRendererImpl.java` non ridefinisce `applyBaseTransformations` (nessuna
  occorrenza); la portata `client/HeavyReach.java:22-34` (danno il valore del gioco) e nessun modificatore della
  portata nel codice; la ricetta e la scheda: nessuna ricetta di `heavy_exoframe` nei dati, `ModCreativeTabs.java:30-35`;
  le fasce `core/frame/ClickZones.java:15` e `:17` (1,1 e 2,2); la stazione `client/StationLayout.java:425`
  (`new SuitView(pieces)`, quindi `STANDARD`) e `client/SuitPreview.java:25` (32); il piazzare dall'oggetto: un solo
  test in mondo, `heavyItemPlacesAHeavyFrame`.
- **Già verificato**: i conti (462 JUnit, 295 test in mondo) dal brief e dalla tabella del piano; i nomi dei test nuovi
  letti dai sorgenti (`FrameBuildTest`, `BuildLookTest`, `HeavyPlaceholderGeometryTest`, i sette `void` cercati, le
  quattordici righe `add(tests,` di `HeavyFrameGameTests.java:136-152`); le misure dal rapporto del Task 4u-a; le
  prove usa-e-getta qui sopra. La data: le esecuzioni del Task 4u-a e le mie, 18 dicembre 2026.
- **A-E**: come `m4b1-riparare.md` e `m4d-grafica.md`; i jar come vuole il brief.
- **Passo 1.** Su 1.20.1-fabric la configurazione c'è (`src/main/resources-mc1.20.1/redstone_exoframes.fabric.mixins.json:7-12`,
  `client` con `GameRendererReachMixin`, `defaultRequire` 1; elencata da `src/main/resources/fabric.mod.json:15`) e i
  suoi agganci chiamano `HeavyReach`, che dà il valore del gioco (`mixin/client/fabric/GameRendererReachMixin.java:30-41`,
  `client/HeavyReach.java:22-34`): non cambia nulla; con `defaultRequire` 1 un aggancio che non si applica ferma il
  client all'avvio (design §3.4). Altrove la classe e la configurazione mancano (`build.gradle.kts:198`, `:207`). Le
  due righe del correttore di dati: `content/ModEntities.java:30` e `:43` (`build("exoframe")`, `build("heavy_exoframe")`),
  ammesse da `tools/log_allowlist.txt:59-62`, viste nei server dedicati Fabric del Task 4u-a.
- **Passo 2.** "Wearing the scrap heavy exoframe": `ExoframeCommand.java:167`, `:229-232`, `:241`. Indossi il pesante:
  `DebugWear.java:61` (record `HEAVY`), `:66` (`FrameEntry.dress` con `HEAVY`, `FrameEntry.java:268-283`, il torso del
  pesante da `Placeholders.java:72-76` e `:84-91`), `:68` (`WornState.changed`, `frame/WornState.java:42`
  `refreshDimensions`); la vista alta: `SuitSize.java:84-90` (su 1.21.1 gli occhi nelle dimensioni), `:97-103` (su
  1.20.1), `FrameBuild.java:88-90` (4,455). L'HUD: `client/SuitHud.java:116` (`SuitSize.wearsSuit`, una corporatura
  qualunque). I due `execute`: il riquadro alto `FrameBuild.java:83-85` (4,95: oltre 4,9 e sotto 5,0), lo stesso
  volume dei controlli di `m4p1_shots.sh` (passo 3 dell'esecuzione A, passati sulle quattro varianti). I due `/clear`:
  `Placeholders.java:72-76` (nel petto del pesante il suo torso).
- **Passo 3.** Lo stesso record (`DebugWear.java:58`, stessa corporatura: nessun `remove`) con i pezzi dipinti
  (`ExoframeCommand.java:221-234`); la vista come `indossato-pesante` (stessi `tp`, stesso comando, stessa
  inclinazione 36 di `m4p1_shots.sh`, passo 5).
- **Passo 4.** Le prime due gallerie sono quelle di `m4p1_shots.sh` (passo 6: in piedi passa; sopra i tappeti fermo
  al bordo, accovacciato passa; i tre `execute` passati sulle quattro varianti). La terza (4 liberi) e il "non entri
  nemmeno accovacciato": `FrameBuild.java:93-95` (4,125 > 4,0), collisione vanilla. "Resti accovacciato" e la quarta
  galleria [javap `Player.updatePlayerPose`, 1.20.1]: la posa voluta (in piedi, o accovacciata con Maiusc); se non ci
  sta, accovacciata; se non ci sta nemmeno quella, `SWIMMING` (a carponi); fuori dalla galleria la posa in piedi ci
  sta e torna. A carponi alto 1,65: `SuitSize.java:84-90`; i due `execute` provati nella galleria della prova
  usa-e-getta su 1.21.1-neoforge (la stessa altezza, x 12 invece di 26); la vista bassa, `d-carponi.png`.
- **Passo 5.** "Hold to leave the exoframe… N%": `client/ExitKey.java:34` (V), `:59-63`; un secondo:
  `core/config/ExoframesConfig.java:112` (`exitHoldSeconds = 1`). L'uscita: `FrameEntry.java:197-220`; il pesante dove
  eri: `:477-481` (`restingSpot`, il suolo sotto il giocatore) e `:343-345` (`spawnView`), del tipo del record
  (`FramePlacement.java:112`, `ModEntities.java:53-58`); il passo avanti: `FrameEntry.java:368-389` (davanti, cioè a
  nord con l'imbardata 180; gli occhi stanno nel riquadro del pesante, `:372`; "yaw e pitch restano i suoi", `:385`).
  I quattro `execute`: quelli di `m4p1_shots.sh` (passo 3), passati sulle quattro varianti; il riquadro
  `ModEntities.java:40`. La vista da S come `piazzato-pesante` (stesso posto, stessa vista).
- **Passo 6.** `NO_ROOM` sulla barra delle azioni: `FrameEntry.java:143-145` (il riquadro della corporatura del record)
  e `FrameInteractions.java:292-294` (`displayClientMessage(..., true)`); i rifiuti prima (cella carica: `:133-137`,
  il pesante di `debug wear` ha una cella carica, `DebugWear.java:113`; non indossi nulla: `:138-141`); "nulla cambia":
  il ritorno a `:144` prima di toccare altro. La lastra: blocco (0, −56, 0), metà alta da −55,5 a −55,0, dentro il
  riquadro del pesante, che va fino a −55,05; la pietra in (0, −55, 0) parte da −55,0, sopra. L'ingresso: `:152-163`
  (l'elmo si stiva, `:155` e `:289-304`; nel punto con l'imbardata del telaio, `:158`; l'entità si toglie, `:159`; il
  pistone, `:162` e `frame/FrameSounds.java:47`; la riga dei tasti, `:163` e `EntryHints.java:44-48`, al primo
  ingresso della sessione). Il clic a mano vuota in piedi è l'ingresso: `FrameInteractions.java:161-162`, `:207-209`.
- **Passo 7.** La morte: `RedstoneExoframes.java:100` (`LIVING_DEATH`), `FrameEntry.java:232-243`: i segnaposto via
  prima che il gioco faccia cadere l'inventario (`:238`), il record piazzato nel punto di riposo con tutto dentro
  (`:239`, `:332-353`: il record non perde nulla, solo cambia stato), l'entità del suo tipo (`:343-345`). Niente a
  terra: l'inventario era vuoto (`/clear` al passo 5) e l'elmo era nel record. Il rientro dopo la morte: l'armatura
  stivata resta nel record (`FrameEntry.java:99-102`, Javadoc, e il codice di `:152-156`, che non la consegna);
  l'uscita la restituisce (`:212`, `:311-320`: nello slot vuoto della testa).
- **Passo 8.** Dove il pesante non sta: `FrameEntry.java:232-243` e `:332-353` non controllano lo spazio ("la morte
  non si rifiuta"), quindi il pesante resta nella galleria; la vista dalla prova usa-e-getta (`d-galleria-lato.png`,
  lo stesso `tp` relativo). Il ritorno dopo `/kill`: `FrameRealign.java:39` (ogni 100 tick) e `:63`,
  `FramePlacement.java:105-119` (il tipo del record), visto in 11 s nella prova. `/exoframe remove`:
  `ExoframeCommand.java:413-447` (`remove.done`, `:434`).
- **Passo 9.** `debug place heavy bare`: `ExoframeCommand.java:177-180`, `:454-479` (stato `HEAVY` senza pezzi né
  cella, `:458-468`; "Placed a bare heavy exoframe", `:477`). La raccolta: `FrameInteractions.java:161-162` (Maiusc e
  mano vuota), `:218-253` (niente armatura, niente pezzi, niente cella: `:242-251`), l'oggetto `ExoframeItem.java:104`
  (`frameItem(HEAVY)`, `ModItems.java:94-99`), senza dati perché a raccogliere è il proprietario (`:105-107`); dove
  arriva: `frame/Handouts.java` (`freeSlot`, il primo slot libero che non è quello in mano). Il suggerimento
  `ExoframeItem.java:120-131` con le righe 120-123 di `en_us.json`.
- **Passo 10.** `ExoframeItem.java:146-183`: lo stato della corporatura dell'oggetto (`:158`), il punto sopra il blocco
  cliccato (`:167`, (40, −61, 1) con l'inclinazione 30 dagli occhi a 1,62: il raggio tocca l'erba a z 1,31), rivolto
  verso chi lo usa (`:168`), il riquadro del pesante (`FramePlacement.java:47`), la pila consumata fuori dalla
  creativa (`:179-181`).
- **Passo 11.** I due rami `ExoframeCommand.java:177-183`; la risposta `:477`; il rifiuto in chat (in rosso,
  `sendFailure`) `:472-474` con `FramePlacement.java:47-50` (il riquadro di `state.build()`); il telaio di oggi alto
  2,97 sotto la lastra a 4,5 (`FrameBuild.java:18`, 1,8 per 1,65).
- **Passo 12.** `DebugWear.java:58-60` (prima `remove`), `:61` (record `STANDARD`), "Wearing the scrap exoframe"
  (`ExoframeCommand.java:230`, `:241`); 2,97 e gli occhi a 2,673 (`FrameBuild.java:18`, `:83-90`); il torso di oggi
  (`Placeholders.java:72-76`); la vista come `m4c-screenshot/*-terza.png` (lo stesso confronto di `m4d-grafica.md`
  passo 2: il telaio di oggi non cambia, e `m4c_shots.sh` passa sulle quattro varianti nel Task 4u-a); il telaio di oggi
  piazzato come `piazzato-oggi` (stesso comando e stessa vista di `m4p1_shots.sh`, passo 4, spostati in x).
- **Passo 13.** Il comando nel petto, la guardia che rimette il torso del record al suo tick (`SlotGuard.java:92-140`,
  in particolare `:113`, `:123-128`, `:137-139`), la grandezza del pesante dopo (`SuitSize.java:114-119`); l'attimo e
  il suo perché: la prova usa-e-getta e il javap qui sopra. I controlli dopo: i due `/clear` e i due `execute`.
- **Passo 14.** I quattro punti sono quelli delle viste da vicino del Task 1d (`task-1d-prove/dopo-D4/explore4.sh`:
  schiena, incavo, i due lati, con il pesante in (0,5; −60; 0,5) rivolto a nord), spostati di 70 in x; "nel cloud non
  si sono viste" dal rapporto del Task 1d ("Dopo D4" e "Problemi e dubbi": le pareti del tunnel e la zona `n` a x ±9,5
  non si vedono a strisce); design §4.5 per la regola.
- **Passo 15.** Il passo 7 dell'esecuzione A di `m4p1_shots.sh`, con gli stessi comandi; il controllo `cella` (600
  pixel al buio sulle quattro varianti) e lo scatto `cella-buio`.
- **Passo 16.** Il registro: la corporatura nel codec (Task 2, `heavyRecordIsSavedAndReadBack`); l'entità salvata del
  suo tipo e il controllo del tipo al primo tick (`ExoframeEntity.java:123-126`); il segnaposto del pesante salvato con
  l'inventario e tenuto dalla guardia (`SlotGuard.java:110-122`, il torso giusto non si tocca). I conti entro 35
  blocchi da (40,5; −60; 10,5): i pesanti dei passi 10 (40,5; 1,5), 11 (50,5 e 54,5) e 14 (70,5), a 9-32 blocchi, e
  il telaio di oggi del passo 11 (58,5), a 21; fuori, a più di 41: F, F2 e il telaio di oggi del passo 12. Tutti nei
  chunk entro 2 da quello del giocatore, caricati con ogni distanza di visibilità.
- **Passo 17.** Il gioco lascia l'anteprima com'è (design §8, nessun mixin); le due viste dalla prova usa-e-getta.
  La dipendenza dalla finestra su 1.20.1 [conto]: l'anteprima di 1.20.1 mette i piedi 75 pixel dell'interfaccia sotto
  il bordo alto della finestra dell'inventario (166 di altezza), e il pesante vi è alto circa 148; a 960x540 con la
  scala 2 lo schermo è alto 270, la finestra comincia a 52 e la cima va a −21, fuori; con uno schermo alto almeno 312
  pixel dell'interfaccia la cima resta dentro. Per questo il passo chiede di annotare finestra e scala.
- **Passo 18.** Il segnaposto del torso arriva a chi guarda con l'equipaggiamento (`Placeholders.java:113-117`,
  Javadoc di `setArmorSlot`), e il disegno legge la corporatura da lì (`SuitLayer.java:110-113`); il pesante piazzato
  arriva del suo tipo (`ModEntities.java:37-43`). `execute as <secondo> run exoframe debug ...` ha il permesso di chi
  lo scrive: il ramo `debug` vuole il livello 2 della sorgente (`ExoframeCommand.java:157`), e `execute as` cambia
  l'entità, non il permesso (come nota il Javadoc di `:322-323` per `unlock`). Non provato nel cloud: un passo esplicito, "se c'è".
- **Passo 19 e "Cosa riportare"**: la regola del log di `m4d-grafica.md`; le tre righe note: le due del correttore di
  dati su Fabric (sopra, passo 1) e il `WARN` `Sampler2` del gioco base, come in `m4d-grafica.md`.
- **Domande**: le 4, 5, 6, 9 e 11 di design §3.12, con il valore "intanto" riscritto per chi legge; per la 5, la 6 e la
  11 la riga "Si vedrà con la seconda metà".

## Step 2: le checklist vecchie

Il comando del brief trova nove file: `m3a`, `m3b`, `m3c`, `m3d`, `m4a`, `m4a1`, `m4b1`, `m4c`, `m4d` (96 righe). Ho
letto ogni passo trovato (le righe di `HEAD`):

- `m3a-vedere-il-telaio.md`: 5, 7, 22 (note in testa), 40-44 (la tabella dei comandi), 83, 91-97 (telaio nudo, Rottame,
  stati, colori, oggetto in mano, sdraiati, via), 110 (server dedicato), 111 (secondo giocatore), 112 (fluidità);
- `m3b-entrare-e-uscire.md`: 32 (la riga di "Exoframe Torso Mount" nella tabella), 44, 129 (passo 21), 147 (29), 150
  (32);
- `m3c-giocarci.md`: 87, 168 ("una tuta senza cella"), 301, 303-305, 307 (passi 46, 48, 49, 50, 52), 326 (60), 357
  (65), 374, 375 (70, 71), 382 (73), 384 (75);
- `m3d-braccio.md`: 27, 47 ("Già verificato"), 89, 90, 93-95 (passi 3, 4, 7, 8, 9), 99, 100 (13, 14), 107, 108 (18, 19);
- `m4a-stazione.md`: 76, 145 (uno scatto di riferimento), 206 (passo 10), 257 (23), 264 (25);
- `m4a1-banco.md`: 59, 114, 164 (passo 9), 188 (17), 190 (19);
- `m4b1-riparare.md`: 11, 63, 126 (passo 4), 171, 172, 174-176 (15, 16, 17), 179 (18), 184 (19), 190 (20), 191
  (21), 195 (22), 198 (23);
- `m4c-hud.md`: 42, 76, 137, 139 (passi 3, 5), 142, 143 (8, 9), 150, 167, 169 (passo 18), 182 (23);
- `m4d-grafica.md`: 5, 24, 53, 88, 91 (punto B), 131, 133-135, 141 (passi 2, 4, 5, 6, 7), 161 (12), 170 (14), 203
  (15), 212 (16).

**Decisione per ognuno: non cambia.** Sono tutti passi del telaio di oggi (`debug wear bare|scrap|off`,
`debug place bare|scrap`, il segnaposto `exoframe_torso` del telaio di oggi): con i jar della prima metà le forme di
oggi non cambiano (`ExoframeCommand.java:159-162`, `:168-176`, che passano `STANDARD`), il telaio di oggi ha le costanti
di prima (`FrameBuild.java:18`, design §2.6), il suo torso e la guardia per lui sono quelli di prima
(`Placeholders.java:72-76`, `SlotGuard.java:104-128`), e le dieci sequenze passano com'erano (Task 4u-a). Nessuna
scheda creativa cambia (`heavy_exoframe` e `exoframe_heavy_torso` ne stanno fuori).

**Un risultato che cambia, fuori dal comando del brief: il log.** Su Fabric, a ogni avvio, c'è una riga `ERROR` in più,
`No data fixer registered for heavy_exoframe` (`ModEntities.java:43`; vista nei server dedicati Fabric del Task 4u-a;
`tools/log_allowlist.txt:60` e `:62`). Le checklist che elencano le righe note, o che contano le righe che nominano
`exoframe`, con i jar nuovi danno un risultato diverso da quello scritto, quindi una nota in testa a otto checklist
(dopo l'ultima nota, i passi non rinumerati):

- `m3a`: la voce del log della sezione 2 (riga 98, conta le righe `ERROR` che nominano `exoframe`, e
  `heavy_exoframe` la nomina) e la voce "Server dedicato" (riga 110, "senza righe `ERROR` del mod") **fallirebbero**:
  la nota estende l'eccezione del punto (2) della nota della 3b;
- `m3b` (passo 7, "c'è una riga `No data fixer registered for exoframe`", e "Cosa riportare") e `m3c` (passo 7): ne
  nominano una sola;
- `m4a` (la voce "Le righe del log" della nota della 4b-1), `m4a1` e `m4c` (la nota "Le righe del log"), `m4d` ("Cosa
  riportare"): "Due righe sono note e innocue", con i jar nuovi tre; `m4b1` ("Cosa riportare"): "Tre righe", ora quattro.

Non hanno la nota: `m3d` ("Cosa riportare" chiede le righe che nominano la mod, senza un elenco di righe note, e già non
nomina quella di `exoframe`: il risultato scritto non cambia), `m1-setup` e `m2b-compat` (cercano `redstone_exoframes`,
`Redstone Exoframes`, `architectury`, che la riga nuova non contiene; non trovate dal comando del brief).

## Step 3: `README.md` e `tools/README.md`

`README.md`:
- "Stato": il paragrafo della prima metà del pesante, in coda a quello della 4b-1, nella stessa forma (che cosa fa,
  come si prova, che è verificata nel cloud sulle quattro varianti e aspetta il PC con la checklist, "in Documenti");
  niente "295 test" né il nome della checklist, così i due controlli "una riga" tengono;
- la lista dei design: in più `2026-12-11-exoframe-pesante-design.md` (indice reso incompleto);
- "oggi 281 test" → "oggi 295 test";
- la riga dei comandi: `debug place heavy bare|scrap`, `debug wear heavy bare|scrap [...]` e il cambio di corporatura;
- "Scatti dal client vero": la riga di `m4p1_shots.sh` (che cosa fa; "circa due minuti e mezzo": 159-162 s a cache
  calde nel Task 4u-a, 208 s a freddo dopo il riavvio della macchina);
- "Documenti": la checklist nuova con `m4p1-screenshot/`; i piani: "M4p-1" (il piano è in `docs/superpowers/plans/`);
- in più, due frasi rese false dalla 4p-1: la riga della grafica ("tutti e quattro i gruppi": `check_art.sh` ne
  controlla cinque dal Task 1b; aggiunto `heavy_placeholder.py`, che usa numpy, `tools/art/heavy_placeholder.py:31`) e
  la riga dei nomi inglesi (in più "Heavy Exoframe").

`tools/README.md`:
- la riga di `check_jars.sh`: (e3) separato con un punto e virgola, in fondo all'elenco (il rilievo della revisione del
  Task 1d);
- "Avvisi voluti": su Fabric anche `No data fixer registered for heavy_exoframe`;
- `gen_placeholders.py`: `exoframe.png` è anche l'icona di `heavy_exoframe` (`models/item/heavy_exoframe.json`),
  `exoframe_torso.png` anche quella di `exoframe_heavy_torso` (`models/item/exoframe_heavy_torso.json`); la grafica del
  pesante viene da `heavy_placeholder.py`. Righe riavvolte a mano, il minimo (la riga 39 di 121 colonne c'era già).

I controlli del brief, con le uscite:

```
$ grep -c '281 test' README.md
0
$ grep -n '295 test' README.md
35:Test in gioco senza client (GameTest): ... (oggi 295 test, gli stessi sulle quattro varianti).
$ grep -rn 'm4p1_shots' README.md tools/README.md
README.md:41:Scatti dal client vero senza schermo ...
tools/README.md:7:`m4a_shots.sh`, `m4b_shots.sh`, `m4c_shots.sh`, `m4d_shots.sh`, `m4p1_shots.sh` e lo strumento ...
$ grep -n 'm4p1-pesante-dentro-e-fuori' README.md
63:- Checklist in gioco per il PC: `docs/test-in-gioco/m1-setup.md` ...
```

## Step 4: §11 del design

In fondo, dopo §10.4, nella forma di §20 del design M4: la riga in testa (la prima metà, la seconda lo completa), poi:
- i fatti misurati: `SIL_RECT`, `WORN_RECT`, `CELL_RECT`, `CELL_MIN` con i valori (dalla testa di
  `tools/client/m4p1_shots.sh:140-153` e dal rapporto del Task 4u-a), i rapporti e le loro bande, la larghezza di
  `WORN_RECT` su 1.21.1-fabric (284x303+333+220, un pixel del braccio); le inclinazioni 36 e −15 con il perché (la
  testa dello script e la nota del registro sulle inclinazioni provate 30, 32 e 34; i 544 pixel a −20); la tolleranza 4
  (prima esecuzione del cancello 347 contro 345; ora 345 e 344); i tempi (Task 4u-a: `m4p1_shots.sh`, le dieci
  sequenze, il server dedicato);
- la deviazione, una riga, con la frase del brief e il seguito sulla domanda 4;
- le due righe per le parti dopo, come il brief.
Nessun numero di decisione del piano, nessun nome di modelli, nessun dato personale.

## Step 5: i controlli e il commit

- `git diff --check` (con il file nuovo aggiunto in intenzione, `git add -N`): nessuna uscita, uscita 0.
- I nomi vietati (l'elenco in ROT13 di `docs/memoria/regole.md`, "Cosa non scrivere") sulle righe aggiunte (`git diff |
  grep '^+'`): nessuna riga. Le righe aggiunte dicono "il proprietario" e "l'assistente", mai un nome.
- Commit (non spinto): **`32c0f7c` docs: la prima checklist del pesante, gli indici e i riporti della prima metà
  della 4p-1**, genitore `7f8d2f8`, firmato dall'ambiente (`git cat-file -p HEAD | grep -c ^gpgsig`: 1), con le due
  righe di attribuzione; i dodici file aggiunti per nome; `git diff --cached --check` muto; albero pulito dopo. (Un
  primo commit, `f251579`, è stato corretto con `--amend` prima di ogni push: una frase di "Cosa c'è da vedere" diceva
  che il pesante si ha "solo" con il comando di debug e la raccolta, e c'è anche `/give`.)

## Scostamenti dal brief

1. **Lo scambio dei torsi non è "senza scatti"** (brief, Step 1, prova (a)). Il codice e il client vero dicono che per
   un attimo la tuta sparisce e la vista si abbassa (sopra, "Le prove usa-e-getta"); la grandezza non resta mai quella
   sbagliata. Il passo 13 scrive ciò che succede e chiede di annotare quanto si nota. Decide chi coordina se serve un
   rimedio (non toccato: nessun codice in questo task).
2. **L'anteprima dell'inventario** è fra ciò che il cloud non prova, come vuole il brief, ma l'ho vista nel client di
   sviluppo su 1.21.1-neoforge e su 1.20.1-forge: il passo 17 dice che cosa si è visto, e che su 1.20.1 dipende dalla
   misura della finestra e dalla scala.
3. **Passi in più rispetto all'elenco del brief**, ciascuno con il codice che lo rende vero e già provato nel cloud o
   nella prova usa-e-getta: la terza galleria (4 blocchi, non si entra nemmeno accovacciati) e la quarta (a carponi);
   la morte nella galleria alta 3 (il fuoco 3 della revisione); il ritorno del pesante dopo `/kill` (il riallineamento
   per tipo); il rifiuto di `debug place heavy` sotto una lastra e il telaio di oggi che lì ci sta; la cella al buio
   (lo scatto di riferimento `cella-buio`, che la checklist cita come gli altri tre); il mondo salvato e riaperto (il
   registro che salva la corporatura, che il cloud prova solo con un test in mondo).
4. **Le note nelle checklist vecchie** vengono da un cambio che il comando del brief non trova (la riga del log), letto
   con la regola del brief ("un passo cambia solo se dà un risultato diverso da quello scritto").
5. **Due frasi del README in più** rese false dalla 4p-1 (i gruppi di `check_art.sh`, i nomi inglesi) e la lista dei
   design e dei piani.

## Da sapere per chi coordina

1. Lo scambio dei torsi (scostamento 1): se lo si vuole senza attimo, la strada è nel codice (per esempio rimettere il
   torso prima che il gioco mandi lo slot, o far ignorare al client un torso dell'altra corporatura per un tick); fuori
   da questo task.
2. Il grafo: i titoli dei documenti nuovi (la checklist, §11) non ci sono ancora.
3. Resta acceso un demone di Gradle inattivo (quello delle esecuzioni del Task 4u-a e delle mie due prove).
