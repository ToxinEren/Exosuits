# Graph Report - exosuits  (2026-12-17)

## Corpus Check
- 460 files · ~960,049 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .properties 6, (none) 3, .patch 3)

## Summary
- 5683 nodes · 22960 edges · 174 communities (146 shown, 28 thin omitted)
- Extraction: 75% EXTRACTED · 25% INFERRED · 0% AMBIGUOUS · INFERRED: 5852 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `fab4ab69`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PieceSlot
- ExoframeGameTests.java
- compat.md
- .gameTests
- net.minecraft.core.BlockPos
- .frameState
- .leaveTestFrame
- SuitView
- Sound
- client_shot.sh script
- net.minecraft.server.level.ServerPlayer
- net.minecraft.server.level.ServerLevel
- net.minecraft.nbt.CompoundTag
- exo.py
- ModuleType
- PilotPoseTest
- selftest.py
- FrameState
- net.minecraft.gametest.framework.GameTestHelper
- .init
- SuitSummary
- .mount
- Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce
- .give
- StationMenu
- gui_preview.py
- FrameStateSavedDataTest
- EnergyCell
- net.minecraft.resources.ResourceLocation
- org.junit.jupiter.api.Test
- gui_officina.py
- ChargerGameTests
- StationView
- Mixin (`mixin/` e `mixin/client/`)
- FrameStateSavedData
- HudLayoutTest
- ExoframeGeometryTest
- 5. Domande aperte per l'aggiunta al design
- anteprime.py
- FrameStateAccessImpl
- net.minecraft.world.item.ItemStack
- .frame
- Task 1: I pulsanti: la tabella dei numeri, l'ordine dei controlli, la scelta, montare e smontare pezzi e cella (il 6 della 4a)
- M4, ricognizione: fatti di piattaforma sulle quattro varianti
- Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view`
- GlowMaskTest
- ChargerBlockEntity
- .init
- gen_placeholders.py
- Model
- Canvas
- StationLayoutTest
- net.minecraft.network.chat.Component
- gen_data.py
- Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout`
- Milestone 3 — Il telaio: progetto
- build.yml
- numpy
- .itemData
- ChargerRuleTest
- check_jar_privacy.py
- SuitScaleTest
- .tick
- Bench
- net.minecraft.world.entity.LivingEntity
- GuiMapTest
- ConfigFileTest
- Checklist in gioco: milestone 3, parte 3c (giocarci)
- StationScreen
- ExoframeCommand.java
- SuitBoneRulesTest
- .defaults
- Sprite
- GameTestKit
- .canInstall
- net.minecraft.world.entity.EquipmentSlot
- ClientPrefsFileTest
- pixel.py
- scrap.py
- gui_layout.py
- EntityBase
- HudLevel
- RepairGameTests
- DamageRouterTest
- LangFilesTest
- FirstPersonArmTest
- SuitModelItem
- Platform
- M3c, ricognizione: movimento della tuta (acqua, passo, scatto) e dati per versione
- Ricognizione del codice per la 4b-1, "Riparare"
- arm_measure.sh
- DamageKind
- Audit di Mjolnir Armor per Redstone Exoframes
- M3b, ricognizione: grandezza reale del giocatore nella tuta
- Task 3: Portata, la sezione `station` della config, la ricerca del telaio e `stillValid`
- .validate
- HashRng
- Task 12: Valori del server per il client (`client_rules`)
- 5. Decisioni già prese che M4 deve rispettare
- station.js
- DamageGameTests
- geo.js
- Nomi, numeri e testi comuni
- Kind
- ArmorMaterials
- layout.py
- RegistryFile
- Task 13: Il tick dell'energia: attività, salti, consumo
- Milestone 4 — Stazione e HUD: progetto
- Redstone Exoframes — Documento di design per la realizzazione
- 5. Il progetto
- Task 17: Usura dei pezzi
- StationScreen.java
- FrameIndicators
- DataGameTests
- shot.js
- Redstone Exoframes — Documento di design
- Checklist in gioco: milestone 4, parte 4b-1 (riparare)
- net.minecraft.world.entity.player.Inventory
- SchemaIds
- Task 5: Pezzi, durabilità, stati visivi e ripartizione del danno
- check_log.py
- Checklist in gioco: milestone 4, parte 4a (la stazione di manutenzione)
- BlockItemBase.java
- Nomi, numeri e testi comuni
- M4 "Stazione e HUD" — il codice su cui si costruisce
- Checklist in gioco: milestone 3, parte 3b (entrare e uscire)
- Checklist in gioco: milestone 4, parte 4c (l'HUD)
- render.js
- SuitBoneRules
- blockmodel.js
- Le nove interfacce comuni
- Come si fa
- Rilievi del revisore (testo originale, in inglese)
- Task 21: Cambio cella
- Checklist in gioco: milestone 3, parte 3d (il braccio in prima persona)
- Checklist in gioco: milestone 4, parte 4a-1 (il banco)
- package.json
- 12. Parte 3c: decisioni (15 novembre)
- Memoria dell'assistente
- Regole e scelte del proprietario
- Checklist di avvio in gioco: milestone 1 (setup)
- Checklist in gioco: milestone 3, parte 3a (vedere il telaio)
- RedstoneExoframesNeoForge.java
- Redstone Exoframes
- TierTrait
- Client senza schermo
- fine_lines
- Trappole già viste
- StationPart
- Cursor
- McFont
- Checklist in gioco: milestone 2, seconda metà (strato di compatibilità)
- Outcome
- Where
- Why
- esc
- tools
- ModuleCondition
- CLAUDE.md
- .everyItemAndBlockHasAnEnglishName
- .claude/CLAUDE.md
- inset
- turntable
- slot
- tray

## God Nodes (most connected - your core abstractions)
1. `FrameState` - 228 edges
2. `PieceSlot` - 207 edges
3. `Piece` - 112 edges
4. `ExoframeEntity` - 101 edges
5. `ExoframeGameTests` - 99 edges
6. `Tier` - 93 edges
7. `EnergyCell` - 91 edges
8. `StationView` - 88 edges
9. `ExoframesConfig` - 86 edges
10. `GameTestKit` - 80 edges

## Surprising Connections (you probably didn't know these)
- `Decisioni del piano (dove il design tace o va precisato)` --references--> `HudModel`  [INFERRED]
  docs/superpowers/plans/2026-11-20-m4c-hud.md → src/main/java/com/toxineren/exoframes/client/HudModel.java
- `7. Passo, portata, caduta e altre meccaniche (solo fatti e costi)` --references--> `FrameAttributes`  [INFERRED]
  docs/superpowers/specs/ricognizioni/2026-11-13-m3b-grandezza-reale.md → src/main/java/com/toxineren/exoframes/compat/FrameAttributes.java
- `Che cosa resta incerto` --references--> `FrameAttributes`  [INFERRED]
  docs/superpowers/specs/ricognizioni/2026-11-15-m3c-movimento-e-dati.md → src/main/java/com/toxineren/exoframes/compat/FrameAttributes.java
- `12.1 Consegna in due parti e che cosa prova ciascuna` --references--> `FrameIndicators`  [INFERRED]
  docs/superpowers/specs/2026-11-13-m3-telaio-design.md → src/main/java/com/toxineren/exoframes/compat/FrameIndicators.java
- `4. Minor - The frame entity cannot persist, sync or transfer a `FrameState` without reaching into compat.impl` --references--> `FrameStateAccess`  [INFERRED]
  docs/superpowers/plans/2026-11-13-m3-note-dalla-revisione-m2b.md → src/main/java/com/toxineren/exoframes/compat/FrameStateAccess.java

## Import Cycles
- None detected.

## Communities (174 total, 28 thin omitted)

### Community 0 - "PieceSlot"
Cohesion: 0.05
Nodes (37): Global Constraints, Milestone 2a — Core in Java puro con test: piano di implementazione, Task 8: `ExoframesConfig` — modello di config con default della spec e validazione, Task 3: Riassunto visivo (`SuitSummary`) nei dati dello stack, NbtKeys, Appearance, Quotas, Decal (+29 more)

### Community 1 - "ExoframeGameTests.java"
Cohesion: 0.05
Nodes (15): Compat, FrameStateHolder, PlacedFrame, CellItem, ModItems, CellSwapRule, CellSwap, DebugEnergy (+7 more)

### Community 2 - "compat.md"
Cohesion: 0.04
Nodes (24): `SuitAssets` — item modello della tuta, ExitKey, SuitScale, SuitAssetsHolder, CompatBlockItem, CompatItem, ItemBase, SuitAssetsImpl (+16 more)

### Community 3 - ".gameTests"
Cohesion: 0.09
Nodes (3): Task 4: Uscita, morte, ingresso e raccolta per corporatura, con l'oggetto `heavy_exoframe`, CarryOverGameTests, ExoframeGameTests

### Community 4 - "net.minecraft.core.BlockPos"
Cohesion: 0.05
Nodes (17): Fuori dalle interfacce: `CompatBlock` — base dei blocchi senza block entity, CompatBlock, CompatBlockEntity, CompatEntityBlock, BlockBase, EntityBlockBase, ChargerBlock, RepairKitItem (+9 more)

### Community 5 - ".frameState"
Cohesion: 0.07
Nodes (13): Task 9: `FrameSounds` e i suoni delle azioni della 3b, Task 3: Il telaio piazzato, 12.16 Le classi e le cuciture nuove, 3.2 Il registro dei telai (`compat/FrameStateAccess`, impl in `compat/impl/`), 3.3 Come lo stato arriva al client, 3. Lo stato del telaio, FrameStateAccess, StowedStack (+5 more)

### Community 6 - ".leaveTestFrame"
Cohesion: 0.11
Nodes (3): Task 14: Il tick dell'energia: effetti, transizioni, sincronizzazione, CellGameTests, EnergyGameTests

### Community 7 - "SuitView"
Cohesion: 0.06
Nodes (28): Avvio del client e layer sul giocatore (`client/`), Fuori dalle interfacce: `SuitBoneRules`, `GuiEntityScale` — scala delle entità nell'interfaccia, `SuitRenderer` — renderer della tuta, Review Focus, Fatti di GeckoLib e del gioco (sorgenti di GeckoLib 4.8.4 e 4.9.3, javap; design §16), Task 1b: Il cancello, il disegno per corporatura e il segnaposto, 13. Parte 3d: il braccio in prima persona (17 novembre) (+20 more)

### Community 8 - "Sound"
Cohesion: 0.07
Nodes (37): 1.20.1-fabric (Fabric API 0.92.12, fabric-gametest-api-v1 1.2.15+1802ada577), 1.20.1-forge (Forge 47.4.29), 1.21.1-fabric (Fabric API 0.116.18, fabric-gametest-api-v1 2.0.5+6fc22b9919), 1.21.1-neoforge (NeoForge 21.1.266), Answer, Build, build.gradle.kts (essential lines), CI step (+29 more)

### Community 9 - "client_shot.sh script"
Cohesion: 0.05
Nodes (70): add_shot_name(), alive(), check_point(), checked(), cleanup(), DISPLAY, fail(), fatal() (+62 more)

### Community 10 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.06
Nodes (15): 6. Minor - The damage path has no seam to modify damage, and fractional damage is lost before the carry, Task 13: Slot bloccati, rientro, comando di debug allineato, Task 3: Un solo punto per "lo stato indossato è cambiato"; segnaposto tolti alla chiusura di un menu, Global Constraints, Task 1a: Il cancello, la corporatura sul server e il tipo di entità, 12.3 Energia: il tick, l'attività, i salti, creativa e spettatore, cavalcature e letti, 3.2 Dove può vivere la corporatura, Target (+7 more)

### Community 11 - "net.minecraft.server.level.ServerLevel"
Cohesion: 0.06
Nodes (12): GeckoLib e disegno, Task 1: Impalcatura dei test in mondo, Task 8: I dati in gioco: ricette, sblocchi, bottino, piccone, Task 2: La corporatura nel registro, GameTestsHolder, GameTests, EquipEventCounter, GameTestsImpl (+4 more)

### Community 12 - "net.minecraft.nbt.CompoundTag"
Cohesion: 0.07
Nodes (12): `FrameStateAccess` — stato del telaio per giocatore e registro dei telai, `SavedData` [javap; repo], BlockEntityBase, FrameRecord, FrameRegistry, Placed, FrameRegistryFormat, Outcome (+4 more)

### Community 13 - "exo.py"
Cohesion: 0.06
Nodes (36): Il segnaposto del pesante (design §4.5; `tools/art/heavy_placeholder.py`), _conform(), _corners(), _line(), t_junctions(), build_model(), main(), load_all() (+28 more)

### Community 14 - "ModuleType"
Cohesion: 0.05
Nodes (28): Task 3: `ItemDataAccess` — dati tipizzati sugli item (NBT vs custom_data), Modules, FrameContext, FrameRules, Activation, HOLD, ON_ATTACK, ON_LANDING (+20 more)

### Community 15 - "PilotPoseTest"
Cohesion: 0.03
Nodes (63): Fatti del gioco e del codice, I numeri, Il percorso (design §10.2, per il Task 8), Le regole del codec (Task 2), Le righe del log, `m4p1_shots.sh`: esecuzioni, posti e regole, Nomi, numeri e testi comuni, Task 10: Testi, documenti, checklist e riporti (+55 more)

### Community 16 - "selftest.py"
Cohesion: 0.07
Nodes (48): A(), atlas_hits(), build_stops(), broken(), buried_odd_strip(), case(), common_cells(), coplanar_decal() (+40 more)

### Community 17 - "FrameState"
Cohesion: 0.10
Nodes (8): Limiti noti e rinvii, Task 1: Ripristino fidato dello stato, FrameStateClientCache, Entry, FrameStateCodec, FrameState, FrameStateCodecTest, FrameStateTest

### Community 18 - "net.minecraft.gametest.framework.GameTestHelper"
Cohesion: 0.14
Nodes (3): Global Constraints, StationBlockGameTests, StationMenuGameTests

### Community 19 - ".init"
Cohesion: 0.07
Nodes (15): `ClientRenderHooks` — agganci ai renderer vanilla, Cuciture client, Fuori dalle interfacce: `CompatContainerScreen` — base delle schermate dei menu, Task 12: Pilota dentro la tuta (due mixin client), Task 22: La riga dell'energia, PilotPose, BodyPart, BODY (+7 more)

### Community 21 - "SuitSummary"
Cohesion: 0.07
Nodes (18): Task 9: Comando di debug per vestire il telaio, Review Focus, Task 10: Ingresso, Task 11: Uscita, Task 12: Morte e ultima posizione sicura, Task 14: Comandi del proprietario e degli operatori, Task 16: Verifica nel client vero, checklist per il PC, documenti, Task 3: Dato salvato, schema 2 (+10 more)

### Community 22 - ".mount"
Cohesion: 0.14
Nodes (4): Task 9: `FrameState` e `FrameEffects` — lo stato del telaio e gli effetti risultanti, Task 1: Completamenti del core richiesti dalla revisione finale di M2a (condizioni dei moduli, costi a tenuta/uso, resto frazionario del danno, salto), EnergyMeter, FrameRulesTest

### Community 23 - "Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce"
Cohesion: 0.09
Nodes (22): Disposizione e punti degli scatti (pixel dell'interfaccia, relativi all'angolo; design §5.3 e `tools/art/gui_layout.py`), Le regole della riparazione (design §5.8, §19.2, §19.4), Le righe del log (Task 2), Le risposte della stazione (design §19.3), Nomi, numeri e testi comuni, Task 10: Le parole del comando di debug in inglese (design §19.7; eseguito dopo il Task 9, prima del Task 2), Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce, Task 4: Riparare alla stazione (pulsanti 24 e 25) (+14 more)

### Community 24 - ".give"
Cohesion: 0.06
Nodes (29): Le regole dei clic (Task 1; il lucchetto nel Task 2), Fatti del gioco (javap sui jar mappati della cache, 1.20.1 e 1.21.1; codice), 19.3 Le risposte della stazione, 5.7 Montare e smontare dalla stazione, 4. Il telaio piazzato e le sue interazioni, 2.1 Il pezzo, 2.2 Lo stato del telaio e le due scritture, 2.3 Il riassunto del segnaposto del torso e gli effetti (+21 more)

### Community 25 - "StationMenu"
Cohesion: 0.07
Nodes (21): Menu e schermate, 20. Riporti della parte 4b-1, 1.1 Menu, scelta, vista, 1.2 I pulsanti 24 "Ripara" e 25 "Tutto", 1.3 Come un pulsante va al server e torna, 1.4 Come la schermata disegna e mostra lo stato, 1.5 Che cosa è davvero cotto nello sfondo, 1. La stazione (+13 more)

### Community 26 - "gui_preview.py"
Cohesion: 0.07
Nodes (31): 2. Minor - Banner decals need a version-neutral stored form and a compat seam; nothing in compat/ covers them yet, at_rev(), blit(), button_label(), caption_font(), checker(), chunks(), compose_screen() (+23 more)

### Community 28 - "EnergyCell"
Cohesion: 0.08
Nodes (19): Review Focus, Task 10: Controlli statici e CI per il core, Task 1: Infrastruttura di test JUnit 5 per variante, Task 2: `EnergyCell` — la cella di redstone, Task 3: `EnergyRates`, `Activity` e `EnergyMeter` — consumo per tick senza perdita, Task 4: `EnergyState` — soglie e penalità, Task 6: Tier e tratti, Energy (+11 more)

### Community 29 - "net.minecraft.resources.ResourceLocation"
Cohesion: 0.09
Nodes (18): Interfacce `compat/`: cosa chiudono e dove, `Net` — pacchetti di rete tipizzati, Regole di [`tools/check_sources.sh`](../tools/check_sources.sh), Tabella API vanilla/loader → interfaccia, 9. Minor - The headless GameTest path is not wired, and the S2C send to a mock player should be the first test, 6. Tasti e HUD di oggi, NetHolder, Ids (+10 more)

### Community 30 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (9): Task 1: Aspetto (`Appearance`) nel core e nello schema, Task 20: Una sola capacità, barre e suggerimenti degli oggetti, PieceTags, PieceTagsTest, AppearanceTest, TierTest, TierTraitTest, CellBarTest (+1 more)

### Community 31 - "gui_officina.py"
Cohesion: 0.09
Nodes (32): arrow(), bar_fill(), bar_frame(), bevel_ring(), blank(), book_icon(), brush_icon(), cell_icon() (+24 more)

### Community 33 - "StationView"
Cohesion: 0.09
Nodes (13): StationLayout, ButtonState, HOVER, NORMAL, OFF, PRESSED, Material, FREE (+5 more)

### Community 34 - "Mixin (`mixin/` e `mixin/client/`)"
Cohesion: 0.12
Nodes (14): Mixin (`mixin/` e `mixin/client/`), Task 2: Grandezza reale, Global Constraints, Task 10: I due mixin nuovi con gestori vuoti, Global Constraints, Global Constraints, 12.2 I mixin nuovi: tre bisogni, due classi, SuitMovement (+6 more)

### Community 35 - "FrameStateSavedData"
Cohesion: 0.15
Nodes (3): Task 11: Indicatori, sincronizzazione e `changeWorn`, FrameStateSavedData, RegistryFileTest

### Community 36 - "HudLayoutTest"
Cohesion: 0.12
Nodes (6): 14. Riporti della parte 4c, HudLayout, Rect, HudLayoutTest, Area, Passi del client

### Community 37 - "ExoframeGeometryTest"
Cohesion: 0.10
Nodes (18): Global Constraints, Milestone 3a — Vedere il telaio: piano di implementazione, Review Focus, Revisione 1 (13 novembre 2026): tuta più grande del pilota, Task 10: Client senza schermo nel repo, verifica trasversale, checklist per il PC, documenti, Task 11: Telaio ridisegnato (scheletro grande con testa e gambe meccaniche), Task 13: Piedi e schiena della tuta dal riferimento di Luigi, Task 14: Piedi uguali a quelli del riferimento (+10 more)

### Community 38 - "5. Domande aperte per l'aggiunta al design"
Cohesion: 0.04
Nodes (42): 4.1 La strada (R§4.3), 4.2 Che cosa entra nel repository, 4.3 Che cosa non entra mai, 4.4 La cella accesa, 4.5 Il segnaposto, fino al sì, 4.6 L'identità del pacchetto, 4. L'arte, 0. In breve (+34 more)

### Community 39 - "anteprime.py"
Cohesion: 0.10
Nodes (35): annotate_hud(), block_image(), part(), box(), button(), check(), count(), draw_cell_glyph() (+27 more)

### Community 40 - "FrameStateAccessImpl"
Cohesion: 0.12
Nodes (6): `GameTests` — test in gioco, Cuciture nuove (`docs/compat.md` nello stesso task), 12.4 Sincronizzazione al proprietario, indicatori, valori del server per il client, Refusal, FrameStateAccessImpl, SyncCounter

### Community 41 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.12
Nodes (8): `ItemDataAccess` — dati tipizzati sugli item, Task 3: La raccolta e la posa del telaio con i suoi dati (l'8 della 4a), ItemDataHolder, ItemDataAccessImpl, ItemPayload, ItemDataAccess, FrameItemData, PieceData

### Community 43 - "Task 1: I pulsanti: la tabella dei numeri, l'ordine dei controlli, la scelta, montare e smontare pezzi e cella (il 6 della 4a)"
Cohesion: 0.09
Nodes (19): Comandi del gioco usati nelle sequenze, Decisioni del piano (dove il design tace o va precisato), Disposizione della schermata (pixel dell'interfaccia, relativi all'angolo; design §5.3, `layout.py` e `tools/art/gui_layout.py`), Fatti del gioco, letti con javap e nel codice, Global Constraints, L'ordine di `press` (design §5.6; il lucchetto nel Task 2), La sequenza `tools/client/m4a_shots.sh` (nasce dal `git mv` di `m4a1_shots.sh` nel Task 1, cresce nel Task 2, si misura sulle quattro varianti nel Task 4), Milestone 4, parte 4a-2 — Il banco al lavoro: piano di implementazione (+11 more)

### Community 44 - "M4, ricognizione: fatti di piattaforma sulle quattro varianti"
Cohesion: 0.05
Nodes (38): Fatti del gioco e delle librerie, letti con javap e nei sorgenti in cache, 1. Menu con dati extra aperti da un blocco, 2. `AbstractContainerScreen` e `GuiGraphics`, 3. Disegnare un'entità o un modello nella schermata, 4. Un blocco 2x1 fatto di due metà, 5. Tasti, 6. Gancio dell'HUD e disposizione vanilla, 7. Tinte (+30 more)

### Community 45 - "Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view`"
Cohesion: 0.12
Nodes (8): Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view`, Task 1: Le risposte della stazione nella sua schermata (il cancello nel client vero), CellInfo, Reply, ReplyArg, StationViewCodec, StationViewTest, StationViewCodecTest

### Community 46 - "GlowMaskTest"
Cohesion: 0.05
Nodes (34): Decisioni del piano (dove il design tace o va precisato), Global Constraints, La sequenza `tools/client/m4d_shots.sh` (Task 1), Le due misure nuove di `arm_measure.sh` (Task 1), Le misure della prova (design §16, seconda prova; 960×540, scala 2), Milestone 4, parte 4d — Le luci della tuta: piano di implementazione, Nomi, numeri e testi comuni, Review Focus (+26 more)

### Community 47 - "ChargerBlockEntity"
Cohesion: 0.10
Nodes (7): Schema NBT ([`NbtKeys`](../src/main/java/com/toxineren/exoframes/compat/NbtKeys.java)), Task 4: Caricatore: contenuto, tick, stato del blocco, salvataggio, Task 6: Caricatore: tramogge e rottura, 2.1 Classi, 2.4 Risorse e dati del caricatore (da replicare per la stazione), 2. Il caricatore (3c-2): modello di blocco con block entity e contenitore, ChargerBlockEntity

### Community 48 - ".init"
Cohesion: 0.09
Nodes (24): Review Focus, Task 1: Scheletro Gradle con quattro varianti che compilano una classe comune, Task 2: Metadati dei loader, entrypoint e quattro jar che si costruiscono, Task 3: Script dei placeholder (texture, icona) senza IP, Task 4: Item di prova (Cella di redstone), tab creativa, `Ids`, lingua e modello, Task 5: `tools/check_jars.sh` e CI GitHub Actions, Task 6: Checklist di avvio sul PC e README, Review Focus (+16 more)

### Community 49 - "gen_placeholders.py"
Cohesion: 0.10
Nodes (21): Task 2: Le basi per versione e il caricatore vuoto, Task 1: La prova delle due cuciture, con un pulsante che va al server e torna (porta), Task 4: La vignetta del casco, canvas(), charger_front(), charger_plate(), draw_boots(), draw_cell() (+13 more)

### Community 50 - "Model"
Cohesion: 0.06
Nodes (15): 1. Core types on 4.8.4 and 4.9.3, 2. Renderers, 3. Drawing a GeckoLib model on the player as a vanilla RenderLayer, 4. Invisible placeholders and hiding the vanilla player model, 5. Loader hooks, 6. Entity side, 7. Against docs/audit/mjolnir-armor-audit.md §4 and §9, M3 recon: GeckoLib 4.8.4 / 4.9.3 and the loader hooks for the exoframe suit (+7 more)

### Community 51 - "Canvas"
Cohesion: 0.13
Nodes (10): background(), bar_back(), button(), material(), preset_strip(), Canvas, seed_of(), build() (+2 more)

### Community 52 - "StationLayoutTest"
Cohesion: 0.16
Nodes (5): Task 5: La schermata: il pannello del telaio in sola lettura e l'anteprima girevole, Task 2: Il lucchetto, il rinforzato e `/exoframe debug reinforced` (il 7 della 4a), Task 5: I widget della riparazione nella schermata, Rect, StationLayoutTest

### Community 53 - "net.minecraft.network.chat.Component"
Cohesion: 0.11
Nodes (3): StationFramePanel, StationHeader, StationRepairPanel

### Community 54 - "gen_data.py"
Cohesion: 0.11
Nodes (26): build(), build_all(), _classify(), _defect_category(), _defect_count(), _defect_half_condition_empty_properties(), _defect_half_condition_other_block(), _defect_other_version_folder() (+18 more)

### Community 55 - "Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout`"
Cohesion: 0.17
Nodes (10): Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout`, Task 3: `SuitHud` al posto della riga, e ciò che la riga si porta dietro negli strumenti e nei documenti, Task 5: Le sequenze sulle quattro varianti, gli scatti di riferimento, il server dedicato, la checklist, le note delle checklist di prima, i documenti e la verifica finale, HudModel, Paint, EnergyState, EMPTY, LOW (+2 more)

### Community 56 - "Milestone 3 — Il telaio: progetto"
Cohesion: 0.05
Nodes (35): 10. Riporti dalla revisione finale della parte 3a, 11. Riporti dalla revisione finale della parte 3b, 1. Intento, 2. Obiettivi, non obiettivi, anti-obiettivi, 3. Vincoli, 4.1 Come arriva agli altri giocatori l'aspetto del telaio indossato, 4.2 L'entità telaio, 4.3 Slot armatura bloccati (+27 more)

### Community 57 - "build.yml"
Cohesion: 0.06
Nodes (26): runs-on, steps, jobs, build, name, on, pull_request, push (+18 more)

### Community 58 - "numpy"
Cohesion: 0.13
Nodes (19): base_face(), bolt(), box_dist(), brushed(), check_fine(), Face, _hash(), hub() (+11 more)

### Community 59 - ".itemData"
Cohesion: 0.14
Nodes (3): Task 7: Piazzamento e riallineamento, 5.11 Sbloccato e rinforzato; il telaio raccolto e ripiazzato, FrameItemGameTests

### Community 60 - "ChargerRuleTest"
Cohesion: 0.14
Nodes (9): Task 3: La regola di carica (`ChargerRule`), ChargerRule, Result, Status, CHARGING, FULL, NO_CELL, NO_REDSTONE (+1 more)

### Community 61 - "check_jar_privacy.py"
Cohesion: 0.12
Nodes (19): i(), lst(), s(), tag(), main(), read(), gunzip(), main() (+11 more)

### Community 62 - "SuitScaleTest"
Cohesion: 0.08
Nodes (16): Colori predefiniti del Rottame, Direzione, Dove sta cosa, Grafica di Redstone Exoframes, Livello Rottame: tre direzioni proposte (13 novembre 2026, superate dalla quarta passata), Parte bassa delle gambe come nel riferimento, sesta passata (13 novembre 2026), Piedi e schiena, quinta passata (13 novembre 2026), Primo telaio (13 novembre 2026, sostituito dal telaio v2) (+8 more)

### Community 63 - ".tick"
Cohesion: 0.12
Nodes (10): Come il repository registra V e R oggi [repo], CellSwapKey, ExitHold, Step, CLEAR_AND_SEND, CLEAR_PROGRESS, NONE, SEND (+2 more)

### Community 64 - "Bench"
Cohesion: 0.08
Nodes (5): Bench, canvas_to_voxel(), _face_uv(), _rectangles(), texture_of()

### Community 65 - "net.minecraft.world.entity.LivingEntity"
Cohesion: 0.16
Nodes (12): `FrameAttributes` — effetti del telaio sugli attributi vanilla, Task 6: `FrameAttributes` — modificatori di velocità, knockback, armatura, Task 16: Attributi idempotenti e gradino di un blocco, Task 7: La portata del pesante, 12.5 Attributi e gradino, 12.7 Usura dei pezzi, 8. Che cosa resta al costruttore, Che cosa deve fare il piano, per variante (+4 more)

### Community 66 - "GuiMapTest"
Cohesion: 0.09
Nodes (21): Che cosa aspetta il proprietario, Codice da sapere, Documenti nel repo, Fuori dal repo (non durevole), La mod, Mappa, Rami, Ramo d'archivio `archivio/m3c-fascicoli` (+13 more)

### Community 67 - "ConfigFileTest"
Cohesion: 0.17
Nodes (3): ConfigFile, Result, ConfigFileTest

### Community 68 - "Checklist in gioco: milestone 3, parte 3c (giocarci)"
Cohesion: 0.07
Nodes (28): Checklist della parte 3c-1: ora è nella checklist della parte 3c, 0. Preparazione, 10. Cambio cella, 11. Suoni, 12. Uscita rifiutata dove c'è un altro telaio, 13. File di configurazione, 14. L'energia salvata non si perde (facoltativo, avanzato), 15. Server dedicato con valori diversi (facoltativo) (+20 more)

### Community 69 - "StationScreen"
Cohesion: 0.12
Nodes (9): ReplyClock, StationScreen, Widget, ALL, LOCK, PLACE, REPAIR, REPAIR_ALL (+1 more)

### Community 71 - "SuitBoneRulesTest"
Cohesion: 0.17
Nodes (8): Task 8: Disegno del telaio piazzato, Milestone 3d — Il braccio in prima persona: piano di implementazione, Minori della 3c-2 lasciati aperti, Nomi, numeri e testi comuni, Review Focus, Task 1: Il braccio della tuta al posto di quello del gioco, Task 3: Scatti di riferimento, checklist per il PC, documenti, verifica finale, SuitBoneRulesTest

### Community 72 - ".defaults"
Cohesion: 0.16
Nodes (7): Task 8: Config da file, Task 2: Il materiale in config e il suo controllo all'avvio del server, 12.9 Config da file, 8. Configurazione, 5.6 Config, ExoframesConfigTest, Bounded

### Community 73 - "Sprite"
Cohesion: 0.18
Nodes (3): Tipi nuovi e cambiati, con il task che li fa, Sprite, SpriteSheet

### Community 75 - ".canInstall"
Cohesion: 0.13
Nodes (11): Task 7: Moduli, slot e installazione, 3. Riporti di M3 verso M4: elenco completo, Reason, DUPLICATE, NO_FREE_SLOT, OK, TIER_TOO_LOW, WRONG_PIECE (+3 more)

### Community 76 - "net.minecraft.world.entity.EquipmentSlot"
Cohesion: 0.14
Nodes (5): Task 4: Dividere il registro (passo a) e un solo predicato per le entità caricate (passo c), StackTags, FrameRealign, LevelState, StackTagsTest

### Community 77 - "ClientPrefsFileTest"
Cohesion: 0.21
Nodes (5): Task 2: Le preferenze del client e i due tasti (porta), ClientPrefsFile, Loaded, Values, ClientPrefsFileTest

### Community 78 - "pixel.py"
Cohesion: 0.09
Nodes (14): 4.5 L'icona del kit, kit_icon(), sprite(), body(), icon(), rivets(), screen(), bolts() (+6 more)

### Community 79 - "scrap.py"
Cohesion: 0.13
Nodes (18): arms(), back(), build(), head(), legs(), shoulders(), torso(), ax() (+10 more)

### Community 80 - "gui_layout.py"
Cohesion: 0.08
Nodes (11): hud_group(), hud_subgroups(), inventory_slots(), lighter(), preset_cell(), preset_parts(), silhouette_piece(), swatch() (+3 more)

### Community 81 - "EntityBase"
Cohesion: 0.13
Nodes (7): Fuori dalle interfacce: `CompatEntity` — base delle entità semplici, Task 6: `CompatEntity` ed entità telaio, 2.2 Cuciture e implementazioni per versione, CompatEntity, EntityBase, DataDefiner, DataDefiner

### Community 82 - "HudLevel"
Cohesion: 0.13
Nodes (13): Decisioni del piano (dove il design tace o va precisato), Global Constraints, Milestone 4, parte 4c — L'HUD: piano di implementazione, Review Focus, 5.19 Prove, 6. Le parti, SuitHud, HudLevel (+5 more)

### Community 84 - "DamageRouterTest"
Cohesion: 0.19
Nodes (3): DamageRouter, Split, DamageRouterTest

### Community 85 - "LangFilesTest"
Cohesion: 0.12
Nodes (18): Task 1: Riporti dalla 3c-1 e `client_rules` ricevuto nel client vero, Decisioni del piano (dove il design tace o va precisato), Global Constraints, Milestone 4, parte 4b-1 — Riparare: piano di implementazione, Review Focus, Task 9: Solo inglese (design §19.7; eseguito subito dopo il Task 1), 5.20 Classi e cuciture nuove, 7.1 §5.8, alla stazione (righe 214-216) (+10 more)

### Community 86 - "FirstPersonArmTest"
Cohesion: 0.20
Nodes (4): Task 2: Grandezza e posto scelti nel client vero, la sequenza, FirstPersonArm, Shift, FirstPersonArmTest

### Community 87 - "SuitModelItem"
Cohesion: 0.13
Nodes (4): 3.3 Le cuciture più piccole, SuitModel, GlowLayer, SuitModelItem

### Community 88 - "Platform"
Cohesion: 0.12
Nodes (8): Global Constraints, Milestone 1 — Setup del progetto: piano di implementazione, Global Constraints, Milestone 2b — Interfacce `compat/` con implementazioni 1.20.1 e 1.21.1: piano di implementazione, Task 2: `Compat` (punto di accesso) e `Platform`, PlatformHolder, PlatformImpl, Platform

### Community 89 - "M3c, ricognizione: movimento della tuta (acqua, passo, scatto) e dati per versione"
Cohesion: 0.08
Nodes (24): 1(a) In acqua niente nuoto: la tuta affonda e cammina sul fondo, 1(b) Un gradino di un blocco senza saltare, 1(c) Scatto spento con l'energia bassa, 1. Movimento di chi indossa la tuta, 2. Dati per versione di Minecraft nella build, 3. Che cosa cambia nella struttura del progetto, 4. Le esecuzioni, 5. L'esperimento (patch) (+16 more)

### Community 90 - "Ricognizione del codice per la 4b-1, "Riparare""
Cohesion: 0.08
Nodes (24): 3.1 Le sezioni di oggi, 3.2 Come si aggiunge una chiave, 3.3 La chiave di testo `station.repairMaterialScrap`, 3.4 Il file della 3c (design §6, riga della 4b; §5.15, riga 354), 3. La config, 4.1 Un oggetto nuovo, 4.2 Ricetta e sblocco, 4.3 Testi (+16 more)

### Community 91 - "arm_measure.sh"
Cohesion: 0.29
Nodes (24): bbox(), bright_mask(), check_rect(), check_shot(), colour_mask(), count(), diff_mask(), expect() (+16 more)

### Community 93 - "DamageKind"
Cohesion: 0.17
Nodes (10): `DamageClassifier` — tipo di danno per la ripartizione sui pezzi, Task 7: `DamageClassifier` — da `DamageSource` a `DamageKind`, DamageHolder, DamageClassifier, DamageClassifierImpl, DamageKind, FALL, FROM_ABOVE (+2 more)

### Community 94 - "Audit di Mjolnir Armor per Redstone Exoframes"
Cohesion: 0.09
Nodes (22): 10. Domande aperte per il proprietario, 11. Verifica di completezza, 1. Sintesi, 2.10 Verdetti discordanti tra lettori e decisione consolidata, 2.1 core-registration (rischio di porting: medio), 2.2 armor-items (rischio: medio), 2.3 client-render (rischio: medio), 2.4 hud (rischio: medio) (+14 more)

### Community 95 - "M3b, ricognizione: grandezza reale del giocatore nella tuta"
Cohesion: 0.08
Nodes (23): 1.1 Su 1.20.1 (V20 = Fo20 salvo l'evento), 1.2 Su 1.21.1 (V21 = Neo21 salvo l'evento), 1.3 Altri lettori di `getDimensions(pose)` (non del campo), 1. Come il gioco decide ingombro e occhi del giocatore, 2.1 Forge 1.20.1: `EntityEvent.Size`, 2.2 NeoForge 21.1: `EntityEvent.Size`, 2.3 Fabric e Architectury, 2.4 L'attributo `generic.scale` di 1.21.1 (+15 more)

### Community 96 - "Task 3: Portata, la sezione `station` della config, la ricerca del telaio e `stillValid`"
Cohesion: 0.20
Nodes (7): Task 3: Portata, la sezione `station` della config, la ricerca del telaio e `stillValid`, Task 6: La sequenza sulle quattro varianti, gli scatti di riferimento, il server dedicato, la checklist ridotta, i documenti e la verifica finale, Già verificato nella sessione cloud (20 novembre 2026), StationReach, Candidate, Footprint, StationReachTest

### Community 97 - ".validate"
Cohesion: 0.21
Nodes (3): ConfigValidation, Ctx, ValidationResult

### Community 98 - "HashRng"
Cohesion: 0.13
Nodes (11): Telaio e pezzi Rottame approvati (quarta passata, 13 novembre 2026), check_wear(), HashRng, Anteprime (solo locali, non nella CI), Comandi, Generatore della grafica, Schermata, HUD, vignetta e icona del kit (parte 4d), Stati visivi dei pezzi (+3 more)

### Community 99 - "Task 12: Valori del server per il client (`client_rules`)"
Cohesion: 0.18
Nodes (6): Cosa è cambiato durante l'esecuzione, Global Constraints, Milestone 3b — Entrare e uscire: piano di implementazione, Task 12: Valori del server per il client (`client_rules`), Received, ClientRulesTest

### Community 100 - "5. Decisioni già prese che M4 deve rispettare"
Cohesion: 0.10
Nodes (20): 0.1 Sigle delle fonti, 0.2 Precedenze fra i documenti, 0. Fonti, sigle, precedenze, 1. Perimetro di M4, 4. Domande aperte al proprietario che toccano M4, 5.1 Architettura e regole dei sorgenti, 5.2 Stato, registro e che cosa si salva dove, 5.3 I sei pezzi e gli oggetti (+12 more)

### Community 101 - "station.js"
Cohesion: 0.10
Nodes (16): args, ASSETS, { execFileSync }, fs, http, MOUNTS, PAGES, path (+8 more)

### Community 103 - "geo.js"
Cohesion: 0.18
Nodes (19): apply(), applyDir(), bakeGeo(), boneMatrix(), boxUvFace(), buildQuad(), DIRS, mul() (+11 more)

### Community 104 - "Nomi, numeri e testi comuni"
Cohesion: 0.14
Nodes (11): Comandi del gioco usati nelle sequenze, Disposizione dell'HUD (pixel dell'interfaccia; `x1`, `y1` esclusi; design §5.12, `anteprime/2026-11-19-m4/layout.py`), Fatti del gioco e delle librerie, letti con javap, nei sorgenti in cache e negli asset, La sequenza `tools/client/m4c_shots.sh` (nasce nel Task 2, cresce nei Task 3 e 4, si chiude nel Task 5), Le aggiunte a `tools/client/arm_measure.sh` (Task 3), Le aggiunte a `tools/client/client_shot.sh` (Task 2), Nomi, numeri e testi comuni, Testi (chiave — italiano — inglese), con il posto nei due file di lingua (+3 more)

### Community 105 - "Kind"
Cohesion: 0.10
Nodes (17): Kind, APPLY_PRESET, MOUNT_CELL, MOUNT_PIECE, PAINT_PRIMARY, PAINT_SECONDARY, PRIMARY_TIER_COLOUR, REPAIR_ALL (+9 more)

### Community 106 - "ArmorMaterials"
Cohesion: 0.15
Nodes (7): 4. API vanilla che cambiano tra 1.20.1 e 1.21.1 toccate da questo codice, 9. Cosa informa ciascuna feature di Exoframes e ordine per la milestone 3, `ArmorMaterials` — materiale d'armatura segnaposto, Task 4: Segnaposto degli slot armatura, invisibili, ArmorMaterials, ArmorMaterialsHolder, ArmorMaterialsImpl

### Community 107 - "layout.py"
Cohesion: 0.13
Nodes (7): cluster_origin(), hud_rects(), mirror_x(), modules_reserved(), narrow(), swatch(), vignette_corners()

### Community 108 - "RegistryFile"
Cohesion: 0.15
Nodes (8): RegistryFile, Kind, NEW, PREVIOUS, UNREADABLE, Recovery, TagWriter, FilterOutputStream

### Community 109 - "Task 13: Il tick dell'energia: attività, salti, consumo"
Cohesion: 0.25
Nodes (6): Task 13: Il tick dell'energia: attività, salti, consumo, Milestone 3c-2 — Ricaricare: piano di implementazione, Minori della 3c-1 lasciati aperti, Review Focus, ActivityRule, ActivityRuleTest

### Community 110 - "Milestone 4 — Stazione e HUD: progetto"
Cohesion: 0.11
Nodes (17): 10. Rischi, 12. Anteprime e controllo della disposizione, 13. Riporti della parte 4a-1, 15. Riporti della parte 4a-2, 16. Lo strato luminoso: la prova nel client vero e le decisioni (parte 4d), 18. Riporti delle luci della 4d, 1. Intento, 2. Obiettivi, non obiettivi, anti-obiettivi (+9 more)

### Community 111 - "Redstone Exoframes — Documento di design per la realizzazione"
Cohesion: 0.12
Nodes (16): 10. Domande aperte (per Luigi), 1. Intento e perché, 2. Obiettivi, non-obiettivi, anti-obiettivi, 3. Vincoli, 4. Approcci considerati per il multiloader/multiversione, 5.1 Layout del repository, 5.2 Le interfacce di `compat/` (dal Claude Doc), 5.3 Dipendenze e versioni (lette dai Maven il 12 novembre 2026) (+8 more)

### Community 112 - "5. Il progetto"
Cohesion: 0.12
Nodes (16): 5.10 Preset, 5.12 L'HUD, 5.13 Rete, 5.14 Dati salvati (D4), 5.15 Config (D5), 5.16 Testi, 5.17 Suoni, 5.18 Casi che non devono rompere nulla (+8 more)

### Community 115 - "StationScreen.java"
Cohesion: 0.14
Nodes (6): PieceItem, PieceKind, ARM, HELMET, LEG, TORSO

### Community 116 - "FrameIndicators"
Cohesion: 0.24
Nodes (4): Task 24: Client vero, testi e documenti della 3c-1, verifica finale, FrameIndicators, FrameStateSyncPacket, FrameStateSyncPacketTest

### Community 117 - "DataGameTests"
Cohesion: 0.19
Nodes (6): Nomi, numeri e testi comuni, Task 10: Client vero, checklist per il PC, documenti, verifica finale della 3c, Task 5: Caricatore: il clic, Task 7: Il generatore dei dati e i file committati, Task 9: La partita dall'inizio alla fine, in sopravvivenza, DataGameTests

### Community 118 - "shot.js"
Cohesion: 0.13
Nodes (11): args, fs, http, MODEL, MOUNTS, path, PILOT, S (+3 more)

### Community 119 - "Redstone Exoframes — Documento di design"
Cohesion: 0.14
Nodes (13): Architettura tecnica, Contenuti nel mondo, Decisioni aperte, HUD e controlli, Il telaio (Exoframe), Moduli, Pezzi, danni e riparazione, Redstone Exoframes — Documento di design (+5 more)

### Community 120 - "Checklist in gioco: milestone 4, parte 4b-1 (riparare)"
Cohesion: 0.14
Nodes (13): 0. Preparazione, 1. Avvio e config, 2. Il kit: ricetta, pile, suggerimento, 3. Riparare alla stazione, 4. Le risposte della stazione, 5. Il kit di riparazione, 6. Un secondo giocatore, la config, la fine, 7. Cosa riportare (+5 more)

### Community 122 - "SchemaIds"
Cohesion: 0.20
Nodes (3): SchemaIds, WarnOnce, SchemaIdsTest

### Community 123 - "Task 5: Pezzi, durabilità, stati visivi e ripartizione del danno"
Cohesion: 0.29
Nodes (3): Task 5: Pezzi, durabilità, stati visivi e ripartizione del danno, 3.1 Core (Java puro), PieceConditionTest

### Community 124 - "check_log.py"
Cohesion: 0.27
Nodes (7): Task 2: Strumenti dei test: conteggi esatti nel log per variante, client per il movimento, check(), fail_usage(), main(), parse_count(), read_allowlist(), records()

### Community 125 - "Checklist in gioco: milestone 4, parte 4a (la stazione di manutenzione)"
Cohesion: 0.15
Nodes (12): 0. Preparazione, 1. Avvio e config, 2. Ricetta, posa, rottura, 3. La schermata, 4. Montare, il lucchetto, lo scudo, l'armatura, il telaio raccolto, 5. Due giocatori, grandezza dell'interfaccia, ricarica, morte, suoni, config, 6. Cosa riportare, 7. Domande per il proprietario (+4 more)

### Community 127 - "Nomi, numeri e testi comuni"
Cohesion: 0.17
Nodes (11): Comandi del gioco usati nelle sequenze, Cuciture nuove (`docs/compat.md` nello stesso task), Decisioni del piano (dove il design tace o va precisato), Disposizione della schermata (pixel dell'interfaccia, relativi all'angolo; `x1`, `y1` esclusi; design §5.3 e `anteprime/2026-11-19-m4/layout.py`), I passi nuovi di `tools/client/client_shot.sh` (Task 1), Il pulsante di prova (Task 1; resta per tutta la 4a-1), La sequenza `tools/client/m4a1_shots.sh` (nasce nel Task 1, cresce con i task, si chiude nel Task 6), Milestone 4, parte 4a-1 — Il banco: piano di implementazione (+3 more)

### Community 128 - "M4 "Stazione e HUD" — il codice su cui si costruisce"
Cohesion: 0.17
Nodes (10): 0. Fatti da non perdere (sintesi), 10. Il kit di test, 11. L'HUD della mod precedente (`la copia locale del repository della mod Mjolnir Armor`), 12. Conflitti fra documenti e codice, 13. Che cosa non ho potuto verificare, 1. Regole di architettura (`tools/check_sources.sh`, `docs/compat.md`), 7. Disegnare la tuta e il telaio piazzato, 9. Generatore di dati e strumenti d'arte (+2 more)

### Community 129 - "Checklist in gioco: milestone 3, parte 3b (entrare e uscire)"
Cohesion: 0.17
Nodes (11): 0. Preparazione, 1. Avvio dal jar di produzione, 2. La sequenza del cloud, a mano, 3. Il blocco degli slot, a mano, 4. Ciò che il cloud non vede, 5. Due giocatori e il server, 6. Cosa riportare, 7. Domande per il proprietario (+3 more)

### Community 130 - "Checklist in gioco: milestone 4, parte 4c (l'HUD)"
Cohesion: 0.17
Nodes (11): 0. Preparazione, 1. Avvio, 2. L'HUD, 3. La mano sinistra, la terza persona, le schermate, 4. Grandezza dell'interfaccia, F3, consumo, 5. Cosa riportare, 6. Domande per il proprietario, Checklist in gioco: milestone 4, parte 4c (l'HUD) (+3 more)

### Community 131 - "render.js"
Cohesion: 0.17
Nodes (7): args, ASSETS, fs, http, path, ROUTES, server

### Community 132 - "SuitBoneRules"
Cohesion: 0.21
Nodes (10): SuitBoneRules, Bone, Kind, ALWAYS_VISIBLE, HIDDEN, PIECE, Region, NEUTRAL (+2 more)

### Community 133 - "blockmodel.js"
Cohesion: 0.24
Nodes (11): bakeBlock(), CW, defaultUv(), FACE_INFO, LIGHT_DARK, resolveTexture(), rotateDir(), rotatePos() (+3 more)

### Community 134 - "Le nove interfacce comuni"
Cohesion: 0.20
Nodes (9): Fuori dalle interfacce: `CompatBlockEntity` — base delle block entity, Fuori dalle interfacce: `CompatBlockItem` — base degli oggetti di blocco con suggerimenti, Fuori dalle interfacce: `CompatEntityBlock` — base dei blocchi con una block entity, Fuori dalle interfacce: `CompatItem` — base degli oggetti con suggerimenti, Fuori dalle interfacce: `Ids`, Fuori dalle interfacce: `RepairMaterial` — il materiale di riparazione, risolto all'avvio del server, Fuori dalle interfacce: `SuitBones`, Le nove interfacce comuni (+1 more)

### Community 135 - "Come si fa"
Cohesion: 0.18
Nodes (10): Agenti e workflow, Build, controlli, client vero, Checklist PC, Come si fa, Esecuzione di un piano (subagent-driven-development), Fine di una parte, Git in questo ambiente, Parlare col proprietario (+2 more)

### Community 136 - "Rilievi del revisore (testo originale, in inglese)"
Cohesion: 0.18
Nodes (10): 1. Minor - BREAKING LATER: `ItemDataAccess.PieceData` has no room for decals, so adding them breaks the record's canonical constructor, 3. Minor - Other players' frames are never synced; Architectury has no tracking event and `Net` has no multi-recipient send, 4. Minor - The frame entity cannot persist, sync or transfer a `FrameState` without reaching into compat.impl, 5. Minor - The config is not distributed to clients, yet the client needs it in M3 and not only in M4, 7. Minor - Tick rate: `FrameAttributes.apply` re-sends on every call, with no change detection, and respawn or dimension reapply is not wired, 8. Minor - The locked placeholder slots have no seam: nothing prevents removal, dropping, or the death drop, Decisioni del 13 novembre che toccano M3, Limiti noti ereditati (+2 more)

### Community 138 - "Checklist in gioco: milestone 3, parte 3d (il braccio in prima persona)"
Cohesion: 0.18
Nodes (10): 0. Preparazione, 1. Avvio, 2. Il braccio della tuta, 3. Finestra, movimento, altri giocatori, 4. Cosa riportare, 5. Domande per il proprietario, Checklist in gioco: milestone 3, parte 3d (il braccio in prima persona), Cosa c'è da vedere (+2 more)

### Community 139 - "Checklist in gioco: milestone 4, parte 4a-1 (il banco)"
Cohesion: 0.18
Nodes (10): 0. Preparazione, 1. Avvio e config, 2. Ricetta, posa, rottura, 3. La schermata, 4. Grandezza dell'interfaccia, ricarica, morte, altri giocatori, suoni, 5. Cosa riportare, 6. Domande per il proprietario, Checklist in gioco: milestone 4, parte 4a-1 (il banco) (+2 more)

### Community 140 - "package.json"
Cohesion: 0.20
Nodes (10): three, dependencies, three@0.169.0, description, name, private, scripts, render (+2 more)

### Community 141 - "12. Parte 3c: decisioni (15 novembre)"
Cohesion: 0.20
Nodes (10): 12.10 Cella: oggetto, barra, cambio, una sola capacità, 12.11 Caricatore, 12.12 Ricette e dati, 12.13 Che cosa vede e sente il giocatore, 12.14 I riporti di §11: che cosa entra nella 3c e che cosa no, 12.15 Prove, 12.1 Consegna in due parti e che cosa prova ciascuna, 12.6 Acqua e scatto (+2 more)

### Community 142 - "Memoria dell'assistente"
Cohesion: 0.22
Nodes (8): Dopo un riavvio o in un contenitore nuovo, Dopo un riavvio (stesso contenitore), Dove siamo (17/12, 16:30 UTC), I file, In un contenitore nuovo (repo clonato da capo), Memoria dell'assistente, Quando leggerla, quando scriverla, Ricostruire il registro della parte in corso

### Community 143 - "Regole e scelte del proprietario"
Cohesion: 0.22
Nodes (8): Come lavorare, Cosa non scrivere in questa cartella, Git e repo (regole di lavoro), La mod: arte e design, Licenza, dati, repo, Processo (regole di lavoro), Regole e scelte del proprietario, Voci superate (non valgono più)

### Community 144 - "Checklist di avvio in gioco: milestone 1 (setup)"
Cohesion: 0.22
Nodes (8): 0. Procurarsi i jar, 1. Regole generali, 2. Profili da preparare, 3.1 Client, 3.2 Server dedicato, 3. Test per variante, 4. Cosa riportare, Checklist di avvio in gioco: milestone 1 (setup)

### Community 145 - "Checklist in gioco: milestone 3, parte 3a (vedere il telaio)"
Cohesion: 0.22
Nodes (8): 0. Preparazione, 1. Avvio dal jar di produzione, 2. Gli stessi controlli del cloud, 3. Ciò che il cloud non vede, 4. Cosa riportare, Checklist in gioco: milestone 3, parte 3a (vedere il telaio), Cosa c'è da vedere, Già verificato nella sessione cloud (13 novembre 2026)

### Community 147 - "Redstone Exoframes"
Cohesion: 0.22
Nodes (8): Come si compila, Crediti, Documenti, Licenza, Redstone Exoframes, Requisiti, Stato, Varianti

### Community 148 - "TierTrait"
Cohesion: 0.22
Nodes (6): TierTrait, CHEAP_FRAGILE, FIRE_IMMUNE_LAVA_WALK, MINING_POWER, PROJECTILE_RESISTANCE, SELF_REPAIR

### Community 149 - "Client senza schermo"
Cohesion: 0.22
Nodes (8): Client senza schermo, Cosa non copre, Cosa serve, Errori, EULA, Messaggi innocui nei log, Quanto dura, Uso

### Community 150 - "fine_lines"
Cohesion: 0.32
Nodes (5): fine_lines(), col_of(), row_of(), u_of(), v_of()

### Community 151 - "Trappole già viste"
Cohesion: 0.33
Nodes (5): Client vero e misure, Processo, Rete, build, git, Strumenti dell'assistente, Trappole già viste

### Community 152 - "StationPart"
Cohesion: 0.40
Nodes (3): StationPart, MAIN, SIDE

### Community 153 - "Cursor"
Cohesion: 0.33
Nodes (5): Cursor, CELL, EMPTY, FITTING_PIECE, OTHER

### Community 155 - "Checklist in gioco: milestone 2, seconda metà (strato di compatibilità)"
Cohesion: 0.40
Nodes (4): Checklist in gioco: milestone 2, seconda metà (strato di compatibilità), Cosa riportare, Da fare sul PC, per ognuno dei quattro jar, Già verificato nella sessione cloud (13 novembre 2026)

### Community 156 - "Outcome"
Cohesion: 0.40
Nodes (5): Outcome, DONE, NO_CELL, NOT_WEARING, REFUSED

### Community 157 - "Where"
Cohesion: 0.40
Nodes (4): Where, BELOW, SAFE_SPOT, SPAWN

### Community 158 - "Why"
Cohesion: 0.40
Nodes (4): Why, BORDER, NO_GROUND, NONE

### Community 159 - "esc"
Cohesion: 0.60
Nodes (5): comparisonSheet(), esc(), page(), textureSheet(), worldSheet()

### Community 160 - "tools"
Cohesion: 0.40
Nodes (4): Avvisi voluti: `log_allowlist.txt`, Dati per versione: `gen_data.py`, Texture placeholder: `gen_placeholders.py`, tools

### Community 161 - "ModuleCondition"
Cohesion: 0.50
Nodes (3): ModuleCondition, ALWAYS, SUBMERGED

## Knowledge Gaps
- **175 isolated node(s):** `NONE`, `SHOW_PROGRESS`, `CLEAR_PROGRESS`, `SEND`, `CLEAR_AND_SEND` (+170 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1297 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **28 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PieceSlot` connect `PieceSlot` to `ExoframeGameTests.java`, `compat.md`, `.gameTests`, `SuitBoneRules`, `net.minecraft.core.BlockPos`, `.frameState`, `SuitView`, `Sound`, `ModuleType`, `FrameState`, `net.minecraft.gametest.framework.GameTestHelper`, `.init`, `ExoframeGeometryTest.java`, `SuitSummary`, `.mount`, `Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce`, `.give`, `org.junit.jupiter.api.Test`, `StationView`, `HudLayoutTest`, `ExoframeGeometryTest`, `net.minecraft.world.item.ItemStack`, `.frame`, `Task 1: I pulsanti: la tabella dei numeri, l'ordine dei controlli, la scelta, montare e smontare pezzi e cella (il 6 della 4a)`, `Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view``, `net.minecraft.network.chat.Component`, `Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout``, `ExoframeCommand.java`, `SuitBoneRulesTest`, `.canInstall`, `HudLevel`, `RepairGameTests`, `DamageRouterTest`, `FirstPersonArmTest`, `.validate`, `DamageGameTests`, `Task 17: Usura dei pezzi`, `StationScreen.java`, `SchemaIds`, `Task 5: Pezzi, durabilità, stati visivi e ripartizione del danno`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **What connects `NONE`, `SHOW_PROGRESS`, `CLEAR_PROGRESS` to the rest of the system?**
  _175 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PieceSlot` be split into smaller, more focused modules?**
  _Cohesion score 0.04705152079453755 - nodes in this community are weakly interconnected._
- **Why does `FrameState` connect `FrameState` to `PieceSlot`, `ExoframeGameTests.java`, `compat.md`, `.gameTests`, `.frameState`, `.leaveTestFrame`, `Sound`, `net.minecraft.server.level.ServerPlayer`, `net.minecraft.nbt.CompoundTag`, `ModuleType`, `net.minecraft.gametest.framework.GameTestHelper`, `SuitSummary`, `.mount`, `Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce`, `.give`, `FrameStateSavedDataTest`, `EnergyCell`, `FrameStateSavedData`, `FrameStateAccessImpl`, `.frame`, `Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view``, `Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout``, `.itemData`, `ExoframeCommand.java`, `GameTestKit`, `.canInstall`, `HudLevel`, `RepairGameTests`, `FrameIndicators`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `ExoframeGameTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05001284026707756 - nodes in this community are weakly interconnected._
- **Why does `Comandi` connect `HashRng` to `Bench`, `ExoframeGeometryTest`, `SuitView`, `exo.py`, `GlowMaskTest`, `Model`, `numpy`, `SuitScaleTest`, `gui_officina.py`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Should `compat.md` be split into smaller, more focused modules?**
  _Cohesion score 0.0372453443319585 - nodes in this community are weakly interconnected._