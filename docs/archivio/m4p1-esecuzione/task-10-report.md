# Task 10 — Testi, documenti, checklist e riporti: rapporto

Ramo `m4p1-pesante`, checkout `/home/user/exosuits`, BASE `0eb71bb`. Niente push, niente amend, niente in `graphify-out/`.

Stato: **DONE_WITH_CONCERNS** (le cose da sapere in fondo: nessuna blocca). Commit: `cba5995` "docs: la checklist del
pesante dentro e fuori, gli indici e i riporti della 4p-1" e `2d6c4c7`, due frasi della checklist corrette nella
rilettura. Tutti e due firmati.

## In breve

- [x] Step 1: i testi. Le sette chiavi della tabella "Testi" ci sono, con quel testo, accanto alle vicine: `en_us.json`
  non cambia. `LangFilesTest` verde.
- [x] Step 2: la checklist copre tutta la 4p-1: 28 passi (erano 19), 1-18 con i numeri di prima.
- [x] Step 3: le checklist vecchie, lette: nessun passo cambia.
- [x] Step 4: `README.md`, `tools/README.md`. Step 5: `docs/compat.md`. Step 6: design §11.
- [x] (a) `AimLog`, (b) e (c) `compat.md`, (d) gli indici, (e) trovata e corretta in §11, (f) i due valori.
- [x] Step 7: i comandi di fine task, tutti verdi, e i due commit.

**Niente TDD in questo task**: nessun comportamento nuovo del codice. L'unico file Java toccato, `AimLog.java`, cambia
in tre righe di Javadoc. Le prove sono le esecuzioni del client qui sotto e i comandi di fine task.

## Le prove usa-e-getta nel client vero

Regola di `docs/memoria/come-si-fa.md`: una vista promessa si prova prima di scriverla. Copia modificata di
`client_shot.sh` nel blocco appunti (mai nel repository), opzioni normali come sul PC (`EXO_SHOT_PLAIN_VIEW=false`), una
esecuzione alla volta. Sette esecuzioni: `p3` e `p4`, due varianti ciascuna, finite con uscita 0 e `log-check.txt` vuoto;
`p1` e due di `p2` fermate dallo strumento, dette sotto (i log di `p1` e della seconda `p2`, passati a mano a
`tools/check_log.py`, sono puliti).

| Esecuzione | Variante | Che cosa ha guardato |
|---|---|---|
| `p1` | 1.21.1-neoforge | pilota alla finestra (fermo, accovacciato, camminando), torso e braccia tolti a mano, strisce, braccio |
| `p2` | 1.20.1-fabric | portata (pavimento, colonna), coniglio, soffitti in sopravvivenza, braccio, spada e piccone, testa |
| `p3` | 1.21.1-neoforge, 1.20.1-forge | portata, coniglio, soffitti, viste dei passi 8, 11, 14, 19, 22 e 23 |
| `p4` | 1.21.1-fabric, 1.20.1-forge | scambio dei torsi, pilota, torso e braccia tolti a mano, portata, coniglio, soffitti, anteprima dell'inventario |

Risultati che sono finiti nei passi:

- **Portata, sulle quattro varianti**: con l'inclinazione 56 il terzo blocco del pavimento si scava e ci si posa; con 48
  il quarto no; il settimo blocco della colonna si raggiunge ovunque; l'ottavo e il decimo su tre varianti, mai su
  1.20.1-fabric (centro a 8,08 e più dai piedi: scartati, come vuole `HeavyReach`).
- **Coniglio, sulle quattro varianti**: salute 3 → 2 in piedi, 2 → 1 accovacciato.
- **Soffitti in sopravvivenza, sulle quattro varianti**: sotto 5 passa in piedi, sui tappeti si ferma, accovacciato passa;
  0 righe "moved wrongly" ogni volta. "moved too quickly" compare da due a quattro volte per esecuzione, dopo i `tp`
  lontani: è del gioco, e il passo 27 la dà per nota.
- **Pilota** (tre varianti): dalla finestra testa, busto e braccia; con l'elmo e le braccia ma senza torso si vede ancora
  tutto. Accovacciato: il busto e, sotto, il grigio del telaio. **Le due strisce della testa di design §10.3 con il
  segnaposto non compaiono**: la checklist non le promette.
- **Pugno**: gli scatti a beccheggio 35 mostrano poco; con F5 di fronte, il corpo allineato a nord e la testa girata
  (`90 -20`, `270 -20`) si vedono la spada e il piccone interi. Sono le viste del passo 22.
- **Testa**: a 0 e a 20 gradi dell'elmo si vede solo il dietro; a 45 e a 70 compare la faccia di sopra, sempre più grande.
- **Strisce**: il vecchio passo 14 le chiamava tutte difetti, ma nel client vero ce ne sono in quattro posti noti di
  design §4.5 (anche negli scatti di riferimento, nell'incavo). Il passo nuovo elenca i posti noti e chiama difetto solo
  il resto.
- **Il pixel `#320032`**: quel pixel non è tornato, ma il meccanismo dedotto dal Task 9 sì. Sul pesante nudo, che usa la
  sola toppa 110, ci sono pixel isolati a 131 su 80 e 177 su 108: un campione 110 non può dare più di 110, il 180 della
  toppa accanto con la stessa luce dà 130,9 e 176,7. Visto su 1.20.1-fabric (`f07`, (360, 316)), 1.21.1-neoforge e
  1.20.1-forge (`g03`, (414, 179)). La riga di §11 lo dice così, invece di "non riprodotta".

Interruzioni, tutte dello strumento e non della mod: `p1` ha fatto tutti i passi e si è fermata sullo scatto finale dello
strumento (5 colori); la prima `p2` si è fermata su `clear` con l'inventario vuoto (0 conta come rifiuto), la seconda su
uno scatto a beccheggio 90 (63 colori, ne vuole 64), dopo la portata, il coniglio, i soffitti e il pugno.

## Step 2: le attese, passo per passo, con le righe che le rendono vere

Percorsi sotto `src/main/java/com/toxineren/exoframes/`. Per i passi 1-18 ho ripreso la tabella di `task-4u-b-report.md`
e controllato i file che cita: sono uguali a `32c0f7c`, tranne `FrameBuild`, `FrameRealign`, `HeavyFrameGameTests`,
`PilotPose`, `FirstPersonArm` e `HeavyReach`, che qui hanno le righe di oggi.

- **Quali jar hai**: la finestra e il pilota, `client/PilotPose.java:101-103`; la finestra nel segnaposto
  `tools/art/heavy_placeholder.py:101` e `:282-283`; il comando `command/ExoframeCommand.java:163-167`.
- **Cosa c'è da vedere**: comandi `ExoframeCommand.java:158-183`; cambio di corporatura `frame/DebugWear.java:58-60`;
  grandezza `core/frame/FrameBuild.java:23`, `:83-99`, `frame/SuitSize.java:84-90`, `:97-103`; pilota
  `PilotPose.java:81-107`; braccio `client/FirstPersonArm.java:187-189`, `:221-251` con `client/BuildLook.java:41-42`;
  oggetto `PilotPose.java:224-229`, `:269-289`; testa `compat/impl/client/SuitRendererImpl.java:176-185`; portata
  `FrameBuild.java:23`, `core/frame/FrameRules.java:112-113`, `client/HeavyReach.java:119-150`.
- **Cosa non c'è ancora**: fasce `core/frame/ClickZones.java:15`, `:17`; stazione `client/StationLayout.java:425`
  (`new SuitView(pieces)`, quindi `STANDARD`) e `client/SuitPreview.java:25` (32); scheda `content/ModCreativeTabs.java:30-35`;
  icona `models/item/heavy_exoframe.json`; protezione, consumi e velocità: in
  `core/frame/FrameRules.java:60-114` la corporatura entra solo a `:112-113`, per la portata; telecamera: nessun aggancio nel codice.
- **1.** `src/main/resources-mc1.20.1/redstone_exoframes.fabric.mixins.json:7-12` (`defaultRequire` 1),
  `src/main/resources/fabric.mod.json:15`; vuota su 1.21.1 (`resources-mc1.21.1/...:7`); assente altrove
  (`build.gradle.kts:198`, `:207`). Gli agganci `mixin/client/fabric/GameRendererReachMixin.java:30-43`. Righe note:
  `content/ModEntities.java:30`, `:43`, `tools/log_allowlist.txt:59-62`.
- **2.** Risposta `ExoframeCommand.java:167`, `:229-232`, `:241`; il pesante `DebugWear.java:61-68`; altezza e occhi
  `FrameBuild.java:83-89`; HUD `client/SuitHud.java:116`; il torso giusto `frame/Placeholders.java:72-76`.
- **3.** I pezzi dipinti `ExoframeCommand.java:221-234`; la vista è `indossato-pesante` (stessi comandi di `m4p1_shots.sh`,
  passo 5), con la testa a 20 gradi `SuitRendererImpl.java:176-185`.
- **4.** Gallerie 1 e 2: i tre `execute` del passo 6 di `m4p1_shots.sh`; "non entri" a 4 blocchi: `FrameBuild.java:93-94`
  (4,125); a carponi: la posa del gioco e `SuitSize.java:84-90` (1,65).
- **5.** V `client/ExitKey.java:34`, `:59-63`; un secondo `core/config/ExoframesConfig.java:112`; uscita
  `frame/FrameEntry.java:197-220`, passo fuori `:368-389`; tipo `frame/FramePlacement.java:112`,
  `content/ModEntities.java:53-58`; riquadro `:40`. La vista: `piazzato-pesante`.
- **6.** `NO_ROOM` `FrameEntry.java:142-146`, sulla barra delle azioni `frame/FrameInteractions.java:292-294`; ingresso
  `FrameEntry.java:152-163`; riga dei tasti `frame/EntryHints.java:44-48`; clic a mano vuota `FrameInteractions.java:161-162`.
- **7.** `RedstoneExoframes.java:100`, `FrameEntry.java:232-243`, `:332-353`; elmo reso all'uscita `:212`, `:311-320`.
- **8.** La morte non controlla lo spazio (`FrameEntry.java:232-243`); ritorno dopo `/kill` `frame/FrameRealign.java:41`,
  `:65`, `:87`; `/exoframe remove` `ExoframeCommand.java:413-447`. La vista: `p3`, `g01`.
- **9.** `ExoframeCommand.java:177-180`, `:454-479`; raccolta `FrameInteractions.java:242-251`, `content/ExoframeItem.java:101-112`;
  casella non in mano `frame/Handouts.java:97-104`; suggerimento `ExoframeItem.java:120-131`.
- **10.** `ExoframeItem.java:146-183`. **11.** `ExoframeCommand.java:177-183`, `:472-477`; rifiuto `FramePlacement.java:47-50`;
  la finestra vuota: il telaio piazzato non ha un pilota, e la finestra la chiude solo il torso
  (`heavy_placeholder.py:278-283`); a destra il nudo, a sinistra lo Rottame: `p3`, `g02`.
- **12.** `DebugWear.java:58-61`, `ExoframeCommand.java:230`; 2,97 `FrameBuild.java:18`, `:83-84`; viste
  `m4c-screenshot/*-terza.png` e `piazzato-oggi`.
- **13.** `frame/SlotGuard.java:92-140`; l'attimo: `p4` su 1.21.1-fabric (nel primo scatto il braccio del giocatore, da
  dietro la telecamera salta) e 1.20.1-forge, più le due varianti della prima metà.
- **14.** I posti noti: design §4.5 e `heavy_placeholder.py:139-145`; le sei viste: `p1`, `p3`. Le righe sotto la mano di
  fianco sono i bordi delle dita: uguali al pixel su 1.20.1 e 1.21.1 e specchiate, mentre le strisce cambiano fra le due.
- **15.** Passo 7 dell'esecuzione A e controllo `cella`. **16.** `FrameStateCodec` e `heavyRecordIsSavedAndReadBack`,
  `entity/ExoframeEntity.java:123-126`; i conti dei telai entro 35 blocchi: i passi nuovi stanno dopo e oltre x 140,
  quindi non li cambiano. **17.** Nessun aggancio sull'anteprima (design §8); le due viste: `p4`.
- **18.** `Placeholders.java:113-117`, `client/SuitLayer.java:110-113`; pilota, spada e testa visti da un altro: gli stessi
  punti d'ingresso, per ogni `AbstractClientPlayer` (`PilotPose.java:254-261`, `:269-289`, `SuitRendererImpl.java:176-185`);
  permesso di `execute as` `ExoframeCommand.java:157`. Nel cloud non provato, e il passo lo dice.
- **19.** "Wearing the bare heavy exoframe" `ExoframeCommand.java:163-167`; pilota visibile senza torso
  `PilotPose.java:101-103`, sollevato di 36 px `:241-248` con `BuildLook.java:41`, spento per parti `:254-261`
  (aggancio `mixin/client/PlayerRendererMixin.java:52-55`); gambe mai `PilotPose.java:83`; con il torso nulla `:101-102`
  e la finestra chiusa (`heavy_placeholder.py:278-280`). Accovacciato e camminando: `p1`, `p3`, `p4`.
- **20.** Un clic toglie il torso: il centro della fascia `ClickZones.java:44-60` (busto, poi braccio sinistro, poi destro),
  l'altezza 1,64-1,99 dai piedi sta fra 1,1 e 2,2; Maiusc e mano vuota `FrameInteractions.java:161-162`; un pezzo per
  clic `:234-237` e `frame/FrameFitting.java:140-162`; casella non in mano `Handouts.java:97-104`. Un terzo clic toglie
  la cella `FrameInteractions.java:239-240`, e senza cella non si entra `FrameEntry.java:133-137`. HUD senza torso
  `client/HudModel.java:126-130`. Il pilota intero con elmo e braccia: `PilotPose.java:101-103` guarda solo il torso.
  Provato su 1.21.1-neoforge (`p1`), 1.21.1-fabric e 1.20.1-forge (`p4`).
- **21.** `FirstPersonArm.java:221-251` (aggancio `PlayerRendererMixin.java:57-68`), K 1,3 `BuildLook.java:41`; le ossa del
  solo braccio `compat/client/SuitBoneRules.java:115-132`, il nudo senza pezzi `:98-101`; la strisciolina: il polso del
  telaio, `heavy_placeholder.py:118`; fuori da barra e HUD: controllo `criteri`; più piccolo di oggi: 28777 pixel, il
  telaio di oggi circa il doppio (design §10.4); mappa e mancino: controlli `mappa` e `mancino`, stessi comandi. Colpo:
  `p2`, `a02`. Con un oggetto in mano il gioco non disegna il braccio: `p2`, `a03`.
- **22.** Scala 3 e impugnatura `PilotPose.java:206-208`, `:224-229`, con `BuildLook.java:41` (0,75; 0; 0,75); prima della
  mano `:185-192`, `:269-279`; in prima persona nessun aggancio, quindi la misura del gioco. Viste: `p2` (`f01`-`f05`),
  `p3` (`f03`, `f04`) e i tre scatti di riferimento.
- **23.** `SuitRendererImpl.java:176-185` con il limite 20 di `BuildLook.java:42`; solo verso il basso (`getRotX() < lowest`).
  Viste: `p2` e `p3`, `h01`-`h04`.
- **24.** 5,75 `FrameBuild.java:23`, `:113-114` (+1,25); effetti `FrameRules.java:112`, applicati da
  `frame/SuitTick.java:190-194`; modificatori `compat/impl/FrameAttributesImpl.java:83`, `:232-235` (1.21.1), `:263-266`
  (Forge); 1.20.1-fabric `HeavyReach.java:63-73`, `:119-121`, scarti `:98-111`, `:140-153`. Conti: terzo blocco 5,37 dagli
  occhi, quarto 5,995, settimo e decimo entro 5,75; su 1.20.1-fabric il centro del decimo è a 10,0 dai piedi. In creativa
  un'altra portata: `HeavyReach.java:120`, `:129`. Provato sulle quattro varianti.
- **25.** 4,5 `FrameBuild.java:23`, `:118-119` (+1,5); `FrameRules.java:113`; `HeavyReach.java:81-91`, `:127-130`. In piedi
  4,24 dagli occhi (con 3,85 e con 3 non ci arriverebbe), accovacciato 3,36. Provato sulle quattro varianti.
- **26.** Gli stessi tre `execute` del passo 6 dell'esecuzione A, qui in sopravvivenza; la riga "moved wrongly" il gioco la
  scrive fuori da creativa e spettatore oltre 0,0625 al quadrato, anche per chi gioca in singolo
  [javap `handleMovePlayer`, 1.20.1 e 1.21.1]: per questo il log del client in singolo la mostra. Quattro varianti, 0 righe.
- **27.** Come 24-26, con il server a parte; `server.properties` come in `tools/client/client_shot.sh:398-406`. "moved too
  quickly" non si scrive per il padrone di un mondo in singolo [javap], quindi compare solo qui. Il colpo rifiutato su
  1.20.1-fabric: design §11. Non provato con i jar di produzione né con una latenza: è il motivo del passo.
- **28 e "Cosa riportare"**: la regola del log di `m4d-grafica.md`; le righe note sono ora quattro.
- **Domande**: nessuna aperta; ogni risposta del 18/12 (design §3.12) con il passo che ne mostra il risultato.

Le parole: ogni scritta citata è cercata da uno script in `en_us.json` della mod e nei file `it_it` ed `en_us` del gioco,
1.20.1 e 1.21.1 (123 scritte, nessuna sconosciuta); ogni scatto, file e id citato esiste.

## Step 3: le checklist vecchie

`grep -ln 'debug wear\|debug place\|exoframe_torso\|Exoframe Torso' docs/test-in-gioco/*.md` trova le nove di prima, più
quella di questa parte. Righe lette: `m3a` 5 7 22 42-46 85 93-99 112-114; `m3b` 32 44 131 149 152; `m3c` 87 170 303
305-307 309 328 359 376 377 384 386; `m3d` 27 47 89 90 93-95 99 100 107 108; `m4a` 76 147 208 259 266; `m4a1` 59 116
166 190 192; `m4b1` 11 65 128 173 174 176-178 181 186 192 193 197 200; `m4c` 42 78 139 141 144 145 152 169 171 184;
`m4d` 5 24 55 90 93 133 135-137 143 163 172 205 214.

**Decisione per ognuna: non cambia.** Sono tutti passi del telaio di oggi: le forme `wear bare|scrap|off` e
`place bare|scrap` passano `STANDARD` (`ExoframeCommand.java:159-162`, `:168-176`), che ha i numeri di prima
(`FrameBuild.java:18`, bonus della portata 0; `BuildLook.STANDARD`), e le dieci sequenze passano con le soglie di prima.
Le note sul log le aveva già messe la prima metà. Nessuna nota nuova.

## Gli altri file

- **`docs/compat.md`** (Step 5), cinque punti: `AimLog.register()` nell'elenco dell'avvio del client; chi legge `BuildLook`;
  la domanda 6 ha una risposta; (c) "moved wrongly" dice che in creativa non prova nulla, e chi lo guarda in sopravvivenza;
  (b) l'ordine a priorità uguale è ristretto a ciò che è stato misurato, il resto [dedotto].
- **`README.md`** (Step 4): "Stato", 296 test, `m4p1_shots.sh`, m4c "da sei a otto minuti", "Documenti".
- **`tools/README.md`** (d): `measure_lib.sh`, `check_jars.sh` con (e3), `check_log.py`.
- **`tools/client/README.md`** (f): 10779 misurato e non una soglia; i tempi di m4c del 22/12.
- **`AimLog.java`** (a): via il numero, resta il perché.
- **Design §11** (Step 6): i fatti della seconda metà, la seconda deviazione, il pixel, tre righe nuove per le parti dopo;
  corrette le righe che non valevano più. Le altre sezioni del design sono uguali al byte.
  (e) **La riga trovata**: diceva che anche in `standingSpot` "un telaio potrebbe posarsi dentro la cima del pesante"; lì
  è il giocatore che potrebbe finirci (`FrameEntry.java:419-440`).

## Step 7: i comandi di fine task

Eseguiti sul contenuto di `cba5995`; dopo, in `2d6c4c7`, sono cambiate solo due frasi della checklist.

- `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.LangFilesTest'` → `BUILD SUCCESSFUL in 7s`.
- I quattro `build` e i quattro `collectJar` → `BUILD SUCCESSFUL in 18s` (52 task, 11 eseguiti: il resto era già
  compilato dalle esecuzioni del client).
- JUnit: `1.20.1-forge 481`, `1.20.1-fabric 481`, `1.21.1-fabric 481`, `1.21.1-neoforge 481`; nessuna suite con fallimenti
  o errori.
- `check_sources.sh` → `OK sources`; `check_jars.sh` → `OK jars`; `check_data.sh` → `OK data`; `check_art.sh` → `OK art`;
  `arm_measure.sh --selftest` → `OK arm_measure`; `client_shot.sh --selftest` → `OK passi`.
- `bash tools/run_gametests.sh`, 221 s, uscita 0:
  - `OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.20.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-neoforge: 296 test obbligatori passati, nessun avviso fuori elenco`
- Le ricerche del brief: `281 test` in `README.md` 0; `296 test` una riga (35); `m4p1_shots` in `README.md:41` e
  `tools/README.md:7`; la checklist in `README.md:63`.
- `git diff --check` pulito; il controllo dei nomi di `docs/memoria/regole.md` sulle righe aggiunte: 0.

**File cambiati** (sette): `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`, `README.md`, `tools/README.md`,
`tools/client/README.md`, `docs/compat.md`, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md` (solo §11),
`src/main/java/com/toxineren/exoframes/client/AimLog.java` (solo Javadoc). `en_us.json` non cambia.

## La rilettura (che cosa ho corretto da solo)

- `/clear @s` con la tuta addosso toglie anche i segnaposto per un tick (`SlotGuard.java:92-140`): nei passi nuovi si
  toglie prima la tuta.
- Passo 18: la testa del telaio nudo sporge solo 0,75 px sopra il busto (26,75 contro 26), quindi il limite dei 20 gradi
  si guarda con l'elmo (cima a 28), non sul pesante nudo; e il secondo giocatore va girato verso di te, o la finestra non
  si vede.
- Passo 20: il torso mancante nell'HUD è un contorno grigio (`HudModel.java:57-59`), non un buco.
- Ai passi da rifare con i jar nuovi ho aggiunto il 12: il risultato scritto non cambia, ma la seconda metà ha toccato il
  codice che disegna anche il telaio di oggi.

## Scostamenti dal brief e dall'incarico

1. **Il pixel `#320032`** (§11): l'incarico lo voleva "non riprodotto". Quel pixel no, ma il meccanismo sì, con i valori
   scritti sopra: la riga dice tutte e due le cose. Serve alla 4p-3, che ora sa di doverlo cercare davvero.
2. **Le domande 4, 5, 6, 9 e 11** non sono più domande (risposte del 18/12): la sezione le elenca con il passo che ne
   mostra il risultato, e con la 7 e la 8, che arrivano dopo.
3. **`en_us.json`** non è nel commit, anche se il comando del brief lo nomina: non è cambiato.
4. **Due file in più** rispetto al brief, chiesti dall'incarico: `AimLog.java` e `tools/client/README.md`.

## Da sapere per chi coordina

1. **Le strisce del segnaposto si vedono** nel client vero in quattro posti, anche negli scatti di riferimento committati
   (l'incavo della cella). Design §4.5 lo ammette e la 4p-3 le toglie; se danno fastidio prima, è una scelta sul segnaposto.
2. **Non provato nel cloud**: il passo 18 (secondo giocatore) e il passo 27 (server a parte con i jar di produzione e una
   latenza). I passi lo dicono.
3. **`DEC-39` è definita** in `docs/superpowers/specs/ricognizioni/2026-11-19-m4-requisiti.md:263`, al contrario di quanto
   dice l'incarico. Il numero l'ho tolto lo stesso, come chiesto: la ragione in parole si legge da sola.
4. **Testi vecchi fuori dalla mia lista**, non toccati: `client/PilotPose.java:77-78` (la domanda 6 "ancora aperta");
   `tools/art/heavy_placeholder.py:4` e design §4.5 ("finché il proprietario non dice sì"); `tools/client/m3d_shots.sh:88`
   (10782) e `tools/client/m4c_shots.sh:130` (i tempi di prima); `tools/client/README.md:335`, "Messaggi innocui", che
   nomina solo `exoframe` e non `heavy_exoframe`.
5. **Altre sequenze più lente il 22/12** di quanto dica "Quanto dura" (m3a 625-771 s contro 503-589, m3b 141-159 contro
   115-132, m3c 129-149 contro 107-127, m3c2 95-116 contro 80-100, m3d 235-282 contro 196-225, m4b 196-238 contro 193-208,
   m4d 261-274 contro 236-249): non le ho cambiate, l'incarico chiedeva solo m4c.
6. **Il grafo è indietro**: `AimLog.java` e i titoli della checklist sono cambiati.
7. Resta aperta, da §11, la scelta sulla priorità del mixin della mira, rimandata alla revisione finale.
