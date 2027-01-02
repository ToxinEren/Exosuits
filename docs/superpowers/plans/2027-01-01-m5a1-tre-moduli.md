# Moduli, parte 5a-1 — La stazione e i primi tre: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** alla stazione di manutenzione si costruiscono servomotori, visore notturno e lama idraulica, pagando con i materiali dell'inventario; si montano e si tolgono con il mouse; funzionano sui due telai e sulle quattro varianti, consumando energia; N accende il visore; lo schermo dice in alto a destra che cosa è montato e che cosa funziona. I moduli sono disegnati sulla tuta con modelli provvisori che stanno fuori dal jar, pronti per quelli veri. Con i moduli la tuta costa meno da disegnare di oggi.

**Architecture:** le regole stanno nel core puro (`core/module`, `core/frame/FrameRules`, `core/station`), le applica solo il server, e il client riceve i moduli accesi e quelli in ordine con lo stato del telaio. La stazione riusa pulsanti numerati, pagamento, consegna e vista di M4. I modelli dei moduli li disegna un secondo renderer chiamato dopo quello della tuta; i due hanno una base comune.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GeckoLib 4.8 / 4.9, GameTest, JUnit 5, Python 3 con numpy, bash con xdotool, ImageMagick 6 e ffmpeg per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2027-01-01-m5-moduli-design.md`, vincolante, citato "design §n"; nei commenti del codice "design moduli §n". Sfondo, con fatti, righe e misure: RS, RG e RD, cioè `stazione.md`, `gioco.md` e `disegno.md` in `docs/superpowers/specs/ricognizioni/2027-01-01-m5-moduli/`. Il formato dei modelli: `docs/superpowers/specs/2027-01-01-m5-moduli-grafica-incarico.md`. Dove il design tace o va precisato decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte:** jetpack, onda d'urto e la riga che rinforza il telaio (5a-2); la grafica vera (5a-3); i pezzi dei livelli 2-5; `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Il ramo:** `m5-moduli`.

## Global Constraints

- **Invariate dalle parti prima** (`2026-12-25-m4e1-primo-istante.md`, "Global Constraints"): dove stanno le condizioni Stonecutter, GeckoLib, il codice client e quello puro; testi di gioco solo in inglese; commenti in italiano con apostrofi ASCII, che citano il design e mai piano, task, registro o revisione; nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale; commit firmati, mai `--no-verify`; il rosso si guarda; le regole dei test in mondo, del client vero, di un programma pesante alla volta, dei documenti che restano veri, del grafo; i comandi di fine task.
- **Decide il server.** Il client non valuta mai le regole con la sua config: usa ciò che arriva con lo stato, con `client_rules` o con la stazione.
- **Nulla si perde e nulla si duplica**, per nessuna azione: inventario pieno, due giocatori, creativa, registro in sola lettura, config cambiata, riavvio.
- **Le grafiche approvate non cambiano di un byte**: `exoframe*.geo.json`, i loro atlanti e le maschere, `station.png`, `hud.png`.
- **Nel jar nessun modello provvisorio**: i file dei moduli hanno le ossa e nessun cubo (design §15.7). Le tre icone degli oggetti sono provvisorie, da `tools/gen_placeholders.py`.
- **Nessuno `schema` si alza**: i dieci id dei moduli esistono da M2 (RS §5).
- **Mixin**: uno nuovo solo, in una classe che c'è già (`PlayerSuitMixin`), aggiunto a `check_jars.sh` (e2).
- **`tools/log_allowlist.txt` non cambia**, salvo che un task lo dica.
- **Numero dei test** prima della parte: 624 JUnit e 376 test in mondo, uguali sulle quattro varianti. Ogni task elenca i suoi; un test in più, se serve a coprire un difetto trovato, si dice nel rapporto con il conto nuovo. Vale la differenza.

## Review Focus

1. **Un modulo pagato che sparisce**: inventario pieno mentre si toglie, mondo riavviato con meno posti in config, pezzo spostato fra telai, due giocatori che tolgono lo stesso modulo. Task 1: `serverKeepsModulesItsConfigWouldRefuse`; Task 4: `fullInventoryDropsTheModuleAtYourFeet`, `twoPlayersTakeOffTheSameModuleOnce`.
2. **Energia che scende sotto il 10 % mentre si usa un modulo**, e cella cambiata: tutto si spegne e si riaccende da sé, il visore con la sua coda. Task 6: `visorComesBackWithANewCell`; Task 7, passo 1.
3. **Una pozione di visione notturna vera** bevuta, finita o tolta con il latte a visore acceso. Task 7, passo 1.
4. **Un modulo montato che non va** (una gamba sola, oltre i posti, pezzo rotto): non fa effetto, non consuma, l'icona lo dice, le spie sulla tuta sono spente. Task 1, 6 e 9.
5. **La tuta senza moduli**: nessuna differenza, né nel disegno né nei dati che viaggiano. Task 8 (il cancello), Task 9: `aSuitWithoutModulesWritesNothingNew`.

---

## Nomi, numeri e firme comuni

I percorsi Java sono relativi alla radice dei package della mod; i JUnit sotto `src/test/java/`, i test in mondo in `gametest/`.

| Task | Aspetta | Insieme a |
|---|---|---|
| 1 le regole | nulla | 8 |
| 2 gli oggetti e il comando | 1 | 3, 8 |
| 3 i costi | nulla | 2, 8 |
| 4 la stazione, il server | 2, 3 | 6, 9 |
| 5 la stazione, la schermata | 4 | 7, 9 |
| 6 N e le icone | 2 | 4, 9 |
| 7 visore e lama | 6 | 5, 9 |
| 8 la base comune del disegno (un cancello) | nulla; parte dal codice prima del Task 5 | 1-4 |
| 9 i moduli sulla tuta, fermi | 1, 8 | 4-7 |
| 10 che cosa si muove | 7, 9 | 5 |
| 11 la sequenza | 5, 7, 10 | 13 |
| 12 le quattro varianti (chi coordina) | 11 | 13 |
| 13 checklist e documenti | 11; i numeri dal 12 | 12 |
| 14 gli attrezzi della grafica dei moduli, e le icone | 9 | 7, 10 |
| 15 la mano nuova del pesante | 9 e 10 per il movimento; il resto nulla | 10 |

**Il core**

```java
// core/module
int ModuleSlots.capacity(PieceSlot slot, Tier tier, boolean reinforced, ExoframesConfig.Pieces pieces) // base + livello + 1 se rinforzato
Reason ModuleInstaller.canInstall(Piece piece, List<ModuleType> installedOnPiece, ModuleType module, boolean reinforced)
boolean ModuleType.requiresBothLegs()                       // SHOCKWAVE e SERVOS
record MountedModule(ModuleType type, boolean works)
enum ModuleStatus { ON, OFF, LOW_ENERGY, INACTIVE;          // RECHARGING arriva con la 5a-2
    static ModuleStatus of(ModuleType m, Set<ModuleType> enabled, Set<ModuleType> operational, EnergyState energy); }

// core/frame/FrameState
ModuleInstaller.Reason canInstallModule(PieceSlot slot, ModuleType module)  // come installModule, senza scrivere
boolean uninstallModule(PieceSlot slot, ModuleType module)                  // vero se c'era; l'ultimo del suo tipo spegne il toggle

// core/frame/FrameRules
boolean moduleWorks(FrameState s, PieceSlot slot, ModuleType m) // montato li', pezzo intero, entro i posti, con la coppia se serve, energia NORMAL
List<MountedModule> modulesOn(FrameState s, PieceSlot slot)      // nell'ordine di montaggio

// core/frame/FrameEffects, due componenti in coda
Set<ModuleType> operationalModules  // in ordine, qualunque sia l'energia: pezzo intero, entro i posti, con la coppia
double attackDamageBonus            // modules.bladeBonusDamage se la lama e' usabile, altrimenti 0

// compat/FrameIndicators, due componenti in coda
Set<ModuleType> enabledModules, Set<ModuleType> operationalModules
```

`ModuleStatus.of`: non in ordine → `INACTIVE`; energia non `NORMAL` → `LOW_ENERGY`; un `TOGGLE` non acceso → `OFF`; altrimenti `ON`.

**I costi** (design §6), chiavi di `station.buildCosts`; quelle di jetpack, onda d'urto e `reinforced_frame` arrivano con la 5a-2:

| Chiave | Materiali |
|---|---|
| `module_servos` | `minecraft:iron_ingot` 4, `minecraft:copper_ingot` 4, `minecraft:piston` 2, `minecraft:redstone` 4 |
| `module_night_vision` | `minecraft:iron_ingot` 6, `minecraft:copper_ingot` 4, `minecraft:spyglass` 1, `minecraft:glowstone_dust` 4 |
| `module_hydraulic_blade` | `minecraft:iron_ingot` 12, `minecraft:copper_ingot` 4, `minecraft:piston` 2, `minecraft:diamond` 3 |

```java
// core/station
record BuildCost(List<Line> lines) { record Line(String item, int count) {} }   // al piu' 4 righe, 1-64; vuota: gratis
final class BuildCosts { static String keyOf(ModuleType m); static Optional<BuildCost> standard(String key); static Set<String> keys(); }
final class BuildPlan { static Optional<BuildCost.Line> missing(BuildCost cost, ToIntFunction<String> owned); } // la prima riga che manca
```

**I pulsanti** (`StationAction.Kind`): `BUILD_MODULE(49, 10)` e `UNMOUNT_MODULE(81, 10)` con l'ordinale di `ModuleType`, `MOUNT_MODULE(103, 6)` con quello di `PieceSlot`; `HIGHEST` = 108. 111 e 112-127 restano liberi, con un commento che dice per che cosa.

**I testi** (`en_us.json`)

| Dove | Testo |
|---|---|
| oggetti | `Servos`, `Night Visor`, `Hydraulic Blade` |
| suggerimenti, due righe grigie | `Legs, one on each` / `You walk faster`; `Helmet` / `Press %s to see in the dark` (il tasto vero, `Component.keybind`); `Arm` / `Your hits deal more damage` |
| clic sul telaio con un modulo in mano | `Modules are fitted at a Maintenance Station` |
| risposte della stazione | `Goes on the helmet`, `Goes on the torso`, `Goes on an arm`, `Goes on a leg`; `No free module slot`; `Already fitted on this piece`; `Needs an %s piece or better` |
| la striscia | nome del modulo, poi una riga: `Needs one on each leg`, `No slot for it on this frame`, `Piece broken`, o `Click to take it off` |
| pulsanti | `Craft`, `Build` |
| N | `Night visor`, nella categoria dei tasti della mod; senza visore `No night visor fitted` |
| energia bassa | `Energy low: no sprinting, modules off` |

---

### Task 1: Le regole dei moduli

Design §5.1-§5.4, §9, §11; RS §1 "Che cosa manca nel core", §5; RG §2, §4.

**Files:**
- Create: `core/module/MountedModule.java`, `core/module/ModuleStatus.java`; `gametest/ModuleGameTests.java`
- Modify: `core/module/ModuleSlots.java`, `ModuleInstaller.java`, `ModuleType.java`; `core/frame/FrameState.java`, `FrameRules.java`, `FrameEffects.java`; `compat/FrameIndicators.java`, `compat/impl/FrameStateSyncPacket.java`, `compat/impl/FrameStateCodec.java:145-160, 212-224`; i Javadoc che dicono il contrario; `docs/compat.md` (la voce sui moduli scartati al caricamento)
- Test: `ModuleInstallerTest`, `ModuleTypeTest`, `FrameStateTest`, `FrameRulesTest`, `FrameStateCodecTest`, `FrameStateSyncPacketTest`, un `ModuleStatusTest`

**Interfaces:** Produces: tutto il blocco "Il core".

- [ ] **Step 1: I JUnit che falliscono.** `reinforcedFrameAddsOnePlacePerPiece` (gamba Rottame 1 → 2, torso 2 → 3); `legModulesGoInPairs` (al posto di `onlyShockwaveRequiresBothLegs`); `uninstallTakesOneModuleAndItsToggle`; `canInstallSaysWithoutWriting` (stesso motivo di `installModule`, `modules()` invariato, anche senza lista per quello slot); `servosNeedBothLegs` (una gamba: 0,85; due: 1,02; una rotta: come senza); `servosPayOnlyWhileMoving` (100 tick `IDLE`: 10 RE in 5 secondi, come senza; `WALK`: 65); `modulesPastTheCapacityStayOff` (due moduli su una gamba Rottame: il primo va, il secondo no; con `reinforced` vanno tutti e due); `operationalModulesIgnoreEnergy`; `bladeBonusOnlyWhileUsable` (6; 0 sotto il 10 %, a braccio rotto, senza i 10 RE; 6 con due lame); `statusOfAModule` (i quattro casi e le precedenze); `carriesEnabledAndOperationalModules`; `serverKeepsModulesItsConfigWouldRefuse` (al posto di `trustedReadKeepsModulesTheReaderConfigWouldRefuse`).
- [ ] **Step 2: Il core.** L'appartenenza ai posti è l'indice nella lista dello slot, nell'ordine di montaggio. `moduleOperational` resta la sola strada: posti e coppia si aggiungono lì. In `tick` il costo dei servomotori non si conta se l'attività è `IDLE`; `moduleMilliRePerTick` resta quello di un tick in movimento, e lo dice il suo Javadoc.
- [ ] **Step 3: I dati.** `FrameStateCodec` usa `restoreModules` da tutti e due i lati, e `installModules` sparisce. Il pacchetto scrive i due insiemi come due `short` di bit, nell'ordine di `ModuleType`.
- [ ] **Step 4: I test in mondo.** `servosRaiseTheSpeedAttribute` (`frame_speed` +0,02 nel telaio di oggi e −0,34 nel pesante, con `frameModifier`), `servosDrainOnlyInMotion`, `restartKeepsModulesPastTheCapacity` (registro scritto e riletto con `baseModuleSlots` a 0: i moduli ci sono, spenti), `servosTurnOffWithABrokenLeg`.
- [ ] **Step 5: Fine task e commit** `moduli: posti, coppie, e nulla si butta al caricamento`.

### Task 2: Gli oggetti, e il comando di prova

Design §6, §16; RS §5.

**Files:**
- Create: `content/ModuleItem.java`; i tre modelli JSON; le tre icone provvisorie (`tools/gen_placeholders.py`)
- Modify: `content/ModItems.java`, `ModCreativeTabs.java`, `PieceItem.java:131-140`, `frame/FrameInteractions.java:157-172`, `frame/FrameFitting.java:159-165` (un modulo senza oggetto), `command/ExoframeCommand.java`, `en_us.json`, `tools/gen_placeholders.py`, `tools/gen_data.py` se il controllo dei dati li vuole, `docs/compat.md`, `README.md` (il ramo nuovo del comando)
- Test: `LangFilesTest`, un `ModuleItemTest` se c'è una parte pura, `ModuleGameTests`

**Interfaces:** Consumes: Task 1. Produces: `ModItems.module(ModuleType): Optional<ModuleItem>`; `ModuleItem.type()`; `/exoframe debug module add|remove <tipo> [pezzo]`, permesso 2, sul telaio indossato o guardato, come gli altri rami; `add` non guarda i posti, perché serve anche a provarli.

- [ ] **Step 1: I test che falliscono**: in mondo `moduleItemsExistForTheFirstThree` (pila 16, nella scheda creativa dopo i pezzi, nessun oggetto per gli altri sette tipi), `moduleInHandSaysWhereItGoes` (clic sul telaio: messaggio, nulla cambia, il modulo resta in mano), `pieceTooltipListsItsModules` (una riga per modulo), `debugModuleAddsAndRemoves`.
- [ ] **Step 2: Gli oggetti e i testi.** `ModuleItem` su `CompatItem`, come `RepairKitItem`. Le icone: 16x16, tre disegni che si distinguono anche in grigio, da `gen_placeholders.py`; `bash tools/check_art.sh` le ricontrolla.
- [ ] **Step 3: Il comando.** Risposte in inglese: `Module added: %s`, `Module removed: %s`, `No piece to fit it on`.
- [ ] **Step 4: Fine task e commit** `moduli: i primi tre oggetti e il comando di prova`.

### Task 3: I costi

Design §6; RS §3, §4.

**Files:**
- Create: `core/station/BuildCost.java`, `BuildCosts.java`, `BuildPlan.java`; `station/BuildMaterials.java`; i loro JUnit
- Modify: `core/config/ExoframesConfig.java` (`Station.buildCosts`), `core/config/ConfigValidation.java`, `RedstoneExoframes.java` (la risoluzione all'avvio, accanto a `RepairMaterial`), `README.md` e `docs/compat.md` dove elencano le chiavi
- Test: `ExoframesConfigTest`, `ConfigFileTest`, `BuildCostTest`, `BuildPlanTest`; in mondo in `ModuleGameTests`

**Interfaces:** Produces: il blocco dei costi; `public Map<String, List<CostLine>> buildCosts` (vuota), `CostLine { String item; int count; }`; `BuildMaterials.cost(String chiave): Optional<BuildCost>`, risolto all'avvio del server: la voce della config se va bene, altrimenti quella della mod.

- [ ] **Step 1: I JUnit che falliscono**: `standardCostsAreTheOnesOfTheDesign`; `freshConfigHasAnEmptyTable` e `configFromBeforeTakesTheNewKeySilently`; `costLinesAreChecked` (più di 4, zero, 65, id scritto male, materiale doppio: la voce intera torna al costo della mod, con un avviso; la lista vuota resta: gratis; una chiave sconosciuta si salta con un avviso); `missingIsTheFirstShortLine`; `freeCostMissesNothing`.
- [ ] **Step 2: La config e la regola.** `itemId` c'è già (`ConfigValidation.java:419`).
- [ ] **Step 3: La risoluzione all'avvio**, come `RepairMaterial`: un id che non esiste fa tornare la voce al costo della mod con un WARN; in mondo `everyStandardMaterialExists` e `unknownMaterialFallsBackWithAWarning`.
- [ ] **Step 4: Fine task e commit** `stazione: la tabella di ciò che si costruisce`.

### Task 4: La stazione, il server

Design §7.2-§7.4; RS §1, §5 "Che fine fanno i moduli", §8.

**Files:**
- Create: `core/station/BuildOffers.java`, `station/StationModules.java`; `gametest/StationModuleGameTests.java`
- Modify: `core/station/StationAction.java`, `core/station/StationView.java`, `station/StationViewCodec.java`, `station/StationActions.java`, `station/StationMenu.java`, `station/StationOpening.java`, `station/StationTexts.java`, `frame/FrameFitting.java`, `frame/FrameSounds.java`, `en_us.json`, `docs/compat.md` (la vista, i suoi byte, i numeri)
- Test: `StationActionTest`, `StationViewTest`, `StationViewCodecTest`

**Interfaces:**
- Consumes: Task 1, 2, 3.
- Produces: i tre tipi di pulsante; `PieceInfo` con `int places` e `List<MountedModule> modules` in coda; `StationView` con `List<Integer> owned` in coda, i conti dei materiali nell'ordine di `BuildOffers.materials()`; `record BuildOffers(Map<String, BuildCost> offers)`, con `materials()` (gli id distinti, in ordine), nei dati d'apertura; `FrameFitting.mountModule(player, frame, stack, slot)` e `unmountModule(player, frame, slot, type)`.

- [ ] **Step 1: I JUnit che falliscono**: `moduleButtonsHaveTheirNumbers` e i buchi; `viewCarriesPlacesModulesAndWhichWork`; `openingCarriesTheOffers`; `largestViewStaysWithinItsBudget` con il conto nuovo scritto a mano dal formato.
- [ ] **Step 2: La vista e l'apertura.** I testi lunghi restano fuori dalla vista; il budget resta il kilobyte.
- [ ] **Step 3: I test in mondo che falliscono**: `buildPaysAndHandsOver` (i quattro materiali scendono, il modulo arriva, il telaio non cambia); `missingMaterialSaysWhichAndTakesNothing`; `creativeBuildsForFree`; `fullInventoryDropsTheModuleAtYourFeet` (costruendo e togliendo); `mountTakesOneFromTheCursor`; `fourRefusalsSayWhy` (pezzo sbagliato, nessun posto, doppione, slot vuoto: nulla cambia); `unmountGivesItBackAndTurnsTheVisorOff`; `twoPlayersTakeOffTheSameModuleOnce`; `lockedFrameRefusesModules`; `readOnlyRegistryTakesNothing`; `unknownButtonsDoNothing` allargato ai buchi nuovi.
- [ ] **Step 4: I gestori.** `StationModules` come `StationPaint`: un piano, il controllo, una scrittura sola, poi il pagamento. Costruire non scrive il telaio. Montare e togliere suonano come i pezzi.
- [ ] **Step 5: Fine task e commit** `stazione: costruire, montare e togliere un modulo`.

### Task 5: La stazione, la schermata

Design §7.1; RS §2, strada A, con le coordinate; le bozze `schermata-striscia.png` e `schermata-craft.png`.

**Files:**
- Create: `client/StationModuleRules.java` (puro: righe, stati, suggerimenti), `client/StationModulePanel.java` (disegno); `StationModuleRulesTest`
- Modify: `client/StationLayout.java`, `StationTarget.java`, `StationScreen.java`, `tools/client/README.md` se cambia una misura
- Test: `StationLayoutTest` (`RESERVED_4B` sparisce), `StationTargetTest`, `GuiMapTest`

**Interfaces:** Consumes: Task 4. Produces: `StationLayout.moduleSlot(int)` (81+18i,113, 18x18), `CRAFT` (175,114-205,130), `craftIcon(riga)`, `craftMaterial(riga, colonna)`, `craftBuild(riga)` con y0 = 35 + 19 × riga, quattro righe; `StationTarget.at(..., boolean craftOpen)`.

- [ ] **Step 1: I JUnit che falliscono**: dove stanno i riquadri, e che non si toccano fra loro né con quelli che restano; `openPageTakesTheClicksOfPaintAndRepair`; `rowsAreTheModulesOfThePiece` (solo quelli che hanno un oggetto e un costo; elmo 1, braccio 1, gamba 1, torso 0 in questa parte; con il pezzo assente lo stesso); `craftIsOffForTheCellAndForAll`; `emptyPageSaysSo` (torso: la pagina non si apre, il pulsante è spento); `slotTooltipSaysWhyItDoesNotWork`; `everyModuleTextFitsTheCostLine` (due righe da 127 pixel).
- [ ] **Step 2: Le regole, poi il disegno.** Il fondo della pagina è la fascia 79,50-209,86 dello sfondo di oggi ripetuta; posti e pulsanti con i disegni che ci sono; materiale che manca con il velo e il numero rosso. Se la pagina è aperta lo sa solo il client; scegliere un altro pezzo la lascia aperta, scegliere la cella o "All" la chiude.
- [ ] **Step 3: Guardarla.** Uno scatto per variante con una schermata aperta sulla gamba, pagina chiusa e aperta, nel client vero, accanto alle bozze; nel rapporto le differenze.
- [ ] **Step 4: Fine task e commit** `stazione: la striscia dei moduli e la pagina Craft`.

### Task 6: Il tasto N e le icone sullo schermo

Design §8; RS §6, §7.

**Files:**
- Create: `frame/ModuleToggle.java` (il pacchetto e il gestore, come `frame/CellSwap.java:48-118`), `client/ModuleKeys.java` (come `client/HudKeys.java:54-85`)
- Modify: `client/HudModel.java`, `client/HudLayout.java`, `client/SuitHud.java`, `frame/EntryHints.java`, `en_us.json`, `docs/compat.md` (`module_toggle`)
- Test: `HudLayoutTest`, `HudModelTest`; in mondo `ModuleToggleGameTests`

**Interfaces:** Consumes: Task 1, 2. Produces: `ModuleToggle.request(ModuleType)` dal client; `HudLayout.modules(int quanti)`: riquadri 18x18 a passo 20, allineati a w−2, y 54-72.

- [ ] **Step 1: I test che falliscono.** JUnit: `moduleBoxesFillTheReservedStrip` (cinque fanno 98), `moduleBoxesAreRightAligned`, `onlyWithAWorkingHelmet`, `oneBoxPerTypeInOrder`, `borderOfEachStatus`. In mondo: `toggleTurnsTheVisorOnAndOff` (con 3 RE al secondo in più quando è acceso), `toggleWithoutAVisorOnlySaysSo`, `deadOrSpectatorCannotToggle`, `oneTogglePerTick`, `visorComesBackWithANewCell`, `toggleSurvivesLeavingAndRestart`.
- [ ] **Step 2: Il server.** `mutate` e poi `syncTo`, mai `changeWorn` (RS §6). Il file che registra il pacchetto nomina `Compat.frameState()` (regola 5 di `tools/check_sources.sh`).
- [ ] **Step 3: Il client.** N libero di serie; a schermata aperta non scatta; la riga dei tasti all'ingresso nomina N solo con un visore montato. Le icone sono le PNG degli oggetti disegnate come texture, con i bordi di `HudModel`: verde acceso, scuro spento, rosso energia, grigio non in ordine; a metà se non vanno. Il messaggio dell'energia bassa prende il testo nuovo.
- [ ] **Step 4: Fine task e commit** `moduli: N e le icone sullo schermo`.

### Task 7: Visore e lama

Design §10, §11; RG §3, §4; la prova P2 del design §16 è il primo passo.

**Files:**
- Create: `client/NightVisor.java`, `frame/HydraulicBlade.java`
- Modify: `compat/FrameAttributes.java` e `compat/impl/FrameAttributesImpl.java` (`ATTACK_DAMAGE`), `mixin/PlayerSuitMixin.java`, `frame/FrameSounds.java`, `tools/check_jars.sh` (e2), `docs/compat.md` (gli agganci, l'attributo)
- Test: `ModuleGameTests`

**Interfaces:** Consumes: Task 1, 6. Produces: `HydraulicBlade.landed(ServerPlayer, Entity)`, chiamato dall'aggancio; il Task 10 ci attacca il segnale agli altri.

- [ ] **Step 1: La prova del visore, nel client vero**, una 1.20.1 e una 1.21.1, con il visore montato dal comando del Task 2: scatola chiusa e buia, luce misurata con visore spento, acceso, sotto il 10 % (tre secondi di sfarfallio, poi buio) e con la cella nuova; `/effect give` di una visione notturna vera di 15 secondi sopra il visore acceso, lasciata finire: resta la vista, l'icona della pozione c'è finché dura; latte; il Nether e ritorno. Se cade, ci si ferma e si riferisce.
- [ ] **Step 2: Il visore.** A fine tick del client: acceso secondo il server, non spettatore, nessun effetto del server → la nostra istanza infinita, senza icona né particelle; si toglie solo la nostra, riconosciuta per identità; quando si spegne per energia o pezzo rotto, al suo posto una da 60 tick, che si toglie da noi alla fine; con N, subito. Suoni `SPYGLASS_USE` e `SPYGLASS_STOP_USING`, solo per chi la indossa.
- [ ] **Step 3: I test della lama che falliscono**, in mondo: `bladeAddsSixToAChargedHit` (mano nuda 7, spada di ferro 12), `bladePaysOnlyLandedHits` (10 RE, 30 nel pesante; 0 con lo scudo, su chi è invulnerabile o in creativa), `twoBladesAreOne`, `bladeWorksFromEitherArm`, `bladeLeavesWithTheSuit` (l'attributo torna quello di prima uscendo).
- [ ] **Step 4: La lama.** L'attributo come gli altri modificatori transitori, in `apply` e `clear`; l'aggancio sulla sola chiamata a `setLastHurtMob` in `Player.attack`, solo per un `ServerPlayer`; il suono `PISTON_EXTEND`, per tutti i vicini.
- [ ] **Step 5: Fine task e commit** `moduli: il visore e la lama`.

### Task 8: La base comune del disegno (il cancello)

Design §15.2; RD §9; il modello è `base-comune.java.txt`, accanto a RD. Parte dal codice prima del Task 5.

**Files:**
- Create: `compat/impl/client/GeoSuitRenderer.java` (la base: limite della testa, pulizia dei campi, un dato per osso tenuto per identità, i cubi con un texel acceso letti dalla maschera alla ricarica, luce e colore osso per osso)
- Modify: `compat/impl/client/SuitRendererImpl.java`; `docs/compat.md` (le differenze fra le due versioni), `docs/superpowers/specs/2026-11-19-m4-stazione-design.md` §16 (una riga: la decisione 6 è chiusa dal design dei moduli §15.2)
- Test: `SuitRendererImplTest`

**Interfaces:** Produces: la classe base, con ciò che la sottoclasse dice per osso (si vede, colore, luce), su cui il Task 9 scrive il renderer dei moduli.

- [ ] **Step 1: Il prima, senza gioco.** Con il banco della ricognizione (`<scratchpad>/m5/ricognizione/disegno-lavoro/banco/`, `corri.sh`), sulle due versioni della libreria: i vertici delle due passate per i due telai, nudi, armati, nei quattro stati, con pezzi mancanti, dipinti, aperti a metà, con il solo braccio, a luci accese e spente. Si tengono da parte.
- [ ] **Step 2: I JUnit che falliscono**: `glowPassDrawsOnlyCubesWithALitTexel`, `noLitCubeIsLeftOut` (contati dalla maschera), `nothingIsInheritedFromTheDrawBefore`, `reloadReadsTheMaskAgain`.
- [ ] **Step 3: La base, e la tuta sopra.** La prima passata non cambia ordine né numeri.
- [ ] **Step 4: Il confronto senza gioco**: prima passata uguale vertice per vertice; seconda uguale sui cubi accesi, e nessun altro cubo; i tempi, nel rapporto.
- [ ] **Step 5: Il confronto nel client**, 1.20.1-forge e 1.21.1-neoforge: `m4a`, `m4d`, `m4p2` e `m4p3`; con `confronta.py` contro gli scatti del codice di `main` (`<scratchpad>/m4e2/dopo/`), i gruppi che da una corsa all'altra sono uguali al byte (`docs/memoria/trappole.md`, "Gli scatti che cambiano da soli") lo restano. **Se uno dei due confronti cade dopo due giri di correzioni, la tuta resta com'è** e la base la userà solo il renderer dei moduli: si riferisce e si va avanti.
- [ ] **Step 6: Fine task e commit** `disegno: una base comune, e le luci ridisegnano solo ciò che è acceso`.

### Task 9: I moduli sulla tuta, fermi

Design §15.1, §15.3, §15.5-§15.7; RD §2, §4-§6, §8; l'incarico della grafica §4-§6. La prova P1 del design §16 è il primo passo.

**Files:**
- Create: `compat/ModuleBones.java`, `compat/client/ModuleBoneRules.java`, `compat/impl/client/ModuleRendererImpl.java`; `geo/exoframe_modules.geo.json` ed `exoframe_heavy_modules.geo.json` con le ossa dell'incarico e nessun cubo, atlanti e maschere trasparenti; `tools/art/modules_placeholder.py` (da `segnaposto.py`, con `_edge2` nel pesante), che scrive il pacchetto di risorse di prova; `ModuleGeometryTest`, `ModuleBoneRulesTest`
- Modify: `compat/SuitSummary.java` e i suoi tag, i sette chiamanti di `SuitSummary.of`, `compat/client/SuitView.java` e i tre posti che la copiano, `compat/client/ClientCompat.java`, `client/StationLayout.java:536-544`, `core/frame/FrameBuild.java` (`cullingMargin` 1,0 e 1,6), `tools/client/client_shot.sh` (`EXO_SHOT_PACK`, una cartella di risorse da caricare), `tools/check_art.sh`, `tools/client/README.md`, `tools/art/README.md`
- Test: `SuitSummaryTagsTest`, `SuitViewTest`, `GlowMaskTest`, `FrameBuildTest`

**Interfaces:** Consumes: Task 1, 8. Produces: `SuitSummary.of(FrameState, FrameRules)`; `PieceLook` con `List<MountedModule> modules`; `SuitSummary` con `boolean visorOn`; `SuitView.modules(PieceSlot)` e `visorOn()`.

- [ ] **Step 1: La prova del secondo renderer, da buttare** (RD §2, "La prova a perdere"), 1.20.1-forge e 1.21.1-neoforge: come moduli i cubi della tuta stessa; con e senza, zero pixel diversi, sui due telai: piazzati, aperti a metà con il comando di prova, al buio, nell'anteprima della stazione, con `minecraft:glowing`, dopo F3+T. Se cade, ci si ferma e si riferisce.
- [ ] **Step 2: I JUnit che falliscono**: `aSuitWithoutModulesWritesNothingNew` (i tag di oggi, byte per byte); `summaryCarriesModulesAndWhichWork`; `unknownModuleIdsAreSkipped`; `moduleFilesFollowTheBrief` (nomi, genitori e perni; destra e sinistra a specchio; al più 250 cubi; i segmenti della lama infilati); `aModuleWithoutCubesIsNotDrawn`; `lightsFollowEachModule`; `wearDarkensWithThePiece` (0,77, 0,56, 0,31; 0,80, 0,59, 0,45, ricalcolati dagli atlanti); `brokenPieceTurnsItsModulesOff`.
- [ ] **Step 3: Il riassunto e la vista.** Le chiavi nuove si scrivono solo se servono.
- [ ] **Step 4: Il renderer**, chiamato da `ClientCompat` dopo quello della tuta se un modulo montato ha cubi; il limite della testa del pesante viene dalla base; lente e fiamme con la normale in su (RD §5).
- [ ] **Step 5: Guardarli**, con il pacchetto di prova, nel client vero: i due telai piazzati con i tre moduli, davanti e dietro, giorno e buio, quattro stati, anteprima, e la tuta indossata; accanto al disegno di `suit_reference.py`, che impara i moduli.
- [ ] **Step 6: Fine task e commit** `disegno: i moduli sulla tuta`.

### Task 10: Che cosa si muove

Design §15.4, §15.6; RD §3, §4.

**Files:**
- Create: `core/module/ModulePose.java`, `compat/client/ModuleMoves.java`, `frame/ModuleMotion.java` (orologi e pacchetto `module_signal`); `tools/art/designs/module_moves.json`
- Modify: `client/SuitDraw.java` e i suoi chiamanti, `compat/client/SuitRenderer.java`, `client/FirstPersonArm.java`, `frame/HydraulicBlade.java`, `command/ExoframeCommand.java` e `frame/DebugOpening*` (la posa dei moduli), `tools/client/suit_reference.py`, `docs/compat.md`
- Test: `ModulePoseTest`, `ModuleMovesTest`, `ModuleMotionTest`; in mondo in `SuitMotionGameTests`

**Interfaces:** Consumes: Task 7, 9. Produces: `ModulePose(blade, visor, wheelTurn)` con `REST` a zeri esatti, in coda fiamma e martelli per la 5a-2; `module_signal`: entità e un byte; `/exoframe debug modules <blade|visor> <0-100>|off`.

- [ ] **Step 1: I JUnit che falliscono**: `restIsExactZeros`; `bladeOutInTwoBackInFour` (fuori in 2 tick, 8 ferma, 4 per rientrare; un colpo nuovo allunga la sosta); `visorTakesSixTicks`; `lensLightsWhenTheVisorIsDown`; `firstSightDoesNotAnimate`; `numbersMatchTheJson`; `aStillSuitAfterABusyOneIsAtRest`.
- [ ] **Step 2: La posa e gli orologi.** Accanto a `SuitOpening.Pose`, argomento obbligatorio del disegno; gli orologi a chiavi deboli, sui tick del giocatore; anteprima e telai piazzati passano `REST`. Le ruote girano con il passo del giocatore, senza orologio.
- [ ] **Step 3: Il segnale.** Dal colpo andato a segno, ai vicini, come l'annuncio d'ingresso; quale lama: quella della mano che colpisce, o l'altra se è la sola. In mondo `landedHitTellsTheNeighbours` e `missedHitTellsNobody`.
- [ ] **Step 4: La prima persona**: `renderArm` disegna i moduli di quel braccio nella loro posa.
- [ ] **Step 5: Guardare**, con il pacchetto di prova: lama fuori e visiera giù sui due telai, anche a tuta aperta a metà; prima persona a mano vuota.
- [ ] **Step 6: Fine task e commit** `disegno: la lama, la visiera e le ruote si muovono`.

### Task 11: La sequenza

Design §16. RS §9, RD §9.

**Files:**
- Create: `tools/client/m5a_shots.sh`
- Modify: `tools/client/README.md`, `tools/README.md`

- [ ] **Step 1: La sequenza**, in una o due esecuzioni di `client_shot.sh`, al più 12 minuti per variante, con i controlli fatti dallo script: costruire un servomotore e pagarlo; il materiale che manca; montare sulle due gambe; toglierne uno; N in una scatola buia, luce misurata; le icone nei quattro stati; un colpo con la lama, danno ed energia letti dal server; cento blocchi con e senza servomotori, tempo letto dal server; con il pacchetto di prova, i tre moduli sui due telai fermi e in uso.
- [ ] **Step 2: Le prove negative dei controlli** (un controllo che non può cadere non vale), e due corse uguali su una variante.
- [ ] **Step 3: Fine task e commit** `strumenti: la sequenza dei moduli`.

### Task 12: Le quattro varianti (chi coordina)

- [ ] **Step 1**: `m5a_shots.sh` e le undici sequenze di prima sulle quattro varianti, quattro server dedicati, nessun KO e nessun avviso nuovo.
- [ ] **Step 2**: confronto con `<scratchpad>/m4e2/dopo/`: cambiano solo gli scatti della stazione con un pezzo scelto (la striscia e "Craft") e ciò che ondeggia da sé; ogni altra differenza si spiega.

### Task 13: Checklist e documenti

- [ ] **Step 1**: `docs/test-in-gioco/m5a1-moduli.md`, nello stile delle altre, per una persona sul PC: costruire e montare, i tre effetti nei due telai, N, le icone, un secondo giocatore che guarda, shader con il visore, `station.buildCosts`. Il disegno dei moduli non si vede ancora, e la checklist lo dice.
- [ ] **Step 2**: i documenti che §19 del design corregge; `README.md` (moduli, tasto N, config); `docs/compat.md`; le checklist di prima dove parlano della schermata o del messaggio dell'energia bassa.
- [ ] **Step 3: Commit** `docs: checklist e documenti dei moduli`.

## Aggiunte dell'1 gennaio, sera: la grafica vera

Verso le 22:20 UTC il proprietario ha passato due pacchetti della sessione di design, approvati da lui: i moduli (`exoframe-moduli-1`) e la mano nuova del pesante (`exoframe-pesante-mano-1`). Controllati: impronte, script innocui, tutti i controlli verdi, file rigenerati identici. Il sì definitivo si chiede sulle immagini dal gioco, prima di `main`. Cambiano questi punti del piano:

- **Task 9**: entrano i file veri, al posto di quelli vuoti; niente `modules_placeholder.py`, niente `EXO_SHOT_PACK`. La regola "un modulo senza cubi non si disegna" guarda l'osso e i suoi figli.
- **Il visore è integrato nell'elmo**: `moduleNightVision_visor` si mostra a visore acceso e funzionante, si nasconde altrimenti, e non si muove. Nel Task 10 cadono la visiera, i suoi sei tick e `/exoframe debug modules visor`.
- **La lama è più corta**: 5,5 nel telaio di oggi; 3,5 più 3,5 nel pesante.
- **Le corse e i perni** sono quelli del LEGGIMI del pacchetto; i martelli −0,75 e −1,25.

### Task 14: Gli attrezzi della grafica dei moduli, e le icone

**Files:**
- Create: `tools/art/modules.py`, `tools/art/modules_design/` (il generatore e i controlli del pacchetto, con le regole di `tools/art`: `--out` obbligatorio, commenti in italiano con apostrofi ASCII, solo numpy)
- Modify: `tools/check_art.sh` (un blocco come quello del pesante: controlli, prove negative, rigenerazione, impronte dei pixel), `tools/art/README.md`, `docs/arte/README.md`, `tools/gen_placeholders.py` (le tre icone provvisorie spariscono); le cinque icone in `textures/item/`; le anteprime in `docs/arte/anteprime/moduli-v1/`

- [ ] **Step 1**: il generatore nel repository ridà i file del jar e le icone, byte per byte; i suoi controlli girano sulle tute del repository, con la mano di oggi e con quella nuova.
- [ ] **Step 2**: il blocco in `check_art.sh`, visto rosso con un cubo spostato, un texel cambiato, una maschera sbagliata; il tempo in più, al massimo un minuto: le prove negative lunghe si dividono o girano in parallelo.
- [ ] **Step 3**: le icone vere al posto delle provvisorie; quelle di jetpack e onda d'urto entrano già, senza oggetto.
- [ ] **Step 4: Fine task e commit** `grafica: gli attrezzi dei moduli e le icone vere`.

### Task 15: La mano nuova del pesante

**Files:**
- Modify: i tre file del pesante e gli undici di `tools/` dal pacchetto (`modifiche.diff` se il ramo è andato avanti); `compat/SuitBones.java` (i quattro nomi), il disegno della tuta, `client/BuildLook.java` (la terna dell'impugnatura del pesante), `docs/arte/README.md`, i documenti che dicono 86 ossa e 1527 cubi
- Test: `HeavyGeometryTest`, `PilotPoseTest`, `FirstPersonArmTest`, e ciò che la build rossa dice in più

- [ ] **Step 1 (prima metà): la mano aperta.** I file, gli attrezzi, `check_art.sh` verde con le impronte nuove; i JUnit aggiornati con i numeri del LEGGIMI, visti rossi prima.
- [ ] **Step 2 (prima metà): l'impugnatura.** La terna (1,125; 1; −0,125) porta il manico nel cavo; `heavyGripFallsInsideTheHeavyHand` diventa la prova che il manico ci passa. Quella del pacchetto, (1,125; −0,875; 1,875), ci portava il punto d'impugnatura del gioco, ma la posa con cui il gioco disegna un oggetto impugnato ne sposta il manico 4 pixel in avanti e mezzo in su.
- [ ] **Step 3 (seconda metà): si chiude.** Ogni mano è chiusa quando tiene un oggetto, aperta quando è vuota: 3 tick a chiudersi, 4 ad aprirsi, per chi la indossa e per chi guarda; i telai piazzati, l'anteprima e la prima persona a mano vuota hanno la mano aperta. Le ossa si scrivono a ogni disegno, zeri compresi. JUnit: `handClosesInThreeTicks`, `emptyHandIsOpen`, `openHandIsExactZeros`, `theOtherSuitKeepsItsHand`.
- [ ] **Step 4 (seconda metà): guardarla**, nel client vero: mano vuota, spada, arco, blocco, scudo nell'altra mano, davanti e dietro, prima persona; il verso delle rotazioni; 1.20.1 e 1.21.1.
- [ ] **Step 5: Fine task e commit** `pesante: la mano che si chiude su ciò che tiene`.

## Fine del pezzo (chi coordina)

Revisione finale di codice e strumenti, una sola ondata di correzioni, ri-revisione; `verifica-finale.sh`; CI verde; grafo; avanti veloce di `main`; archivio; memoria; messaggio al proprietario.

## Decisioni del piano

1. **Al client vanno i moduli in ordine, non quelli usabili** (design §5.4): usabile vuol dire in ordine con energia normale, e l'energia viaggia già. Così l'icona distingue "non va" da "manca energia" senza un terzo insieme.
2. **Le prove P1 e P2 sono i primi passi dei Task 9 e 7**, non un pezzo a parte: se cadono cambia solo quel task.
3. **Il posto in più del telaio rinforzato è già nella regola** (Task 1), perché la regola dei posti si scrive una volta; come si compra arriva con la 5a-2. Chi prova usa `/exoframe debug reinforced`.
4. **Due strade insieme**: regole e stazione (1-7) e disegno (8-10). Se il limite della settimana ferma il lavoro a metà, la prima è quella che si gioca: ha la precedenza.
5. **Nella pagina Craft solo i moduli che hanno un oggetto**: con questa parte il torso non ne ha, e lì "Craft" è spento.
6. **La riga dei tasti nomina N solo con un visore montato**: senza, sarebbe un tasto che non fa nulla.
