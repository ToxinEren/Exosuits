# Graph Report - exosuits  (2026-12-17)

## Corpus Check
- 473 files · ~981,292 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 19 file(s) not represented in the graph (top: .properties 6, (none) 3, .patch 3)

## Summary
- 5859 nodes · 23476 edges · 172 communities (137 shown, 35 thin omitted)
- Extraction: 75% EXTRACTED · 25% INFERRED · 0% AMBIGUOUS · INFERRED: 5937 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `35dd0bcb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PieceSlot
- ExoframeGameTests.java
- SuitHud.java
- .gameTests
- RedstoneExoframes.java
- .frameState
- .leaveTestFrame
- Avvio del client e layer sul giocatore (`client/`)
- RepairKitGameTests
- client_shot.sh script
- net.minecraft.server.level.ServerPlayer
- net.minecraft.server.level.ServerLevel
- net.minecraft.nbt.CompoundTag
- exo.py
- ModuleType
- 3. Le decisioni (R§5)
- selftest.py
- FrameState
- net.minecraft.gametest.framework.GameTestHelper
- ClientRenderHooksImpl.java
- FrameBuild
- .mount
- Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce
- compat.md
- SuitView
- gui_preview.py
- FrameStateSavedDataTest
- EnergyCell
- Net
- org.junit.jupiter.api.Test
- gui_officina.py
- ChargerGameTests
- ExoframeGeometryTest
- net.minecraft.world.entity.player.Player
- FrameStateSavedData
- HudLayoutTest
- ExoframeGeometryTest
- 5. Domande aperte per l'aggiunta al design
- anteprime.py
- FrameStateAccessImpl
- net.minecraft.world.item.ItemStack
- StationMenu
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
- StationView
- gen_data.py
- Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout`
- Milestone 3 — Il telaio: progetto
- build.yml
- numpy
- .wornFrameId
- ChargerRuleTest
- check_jar_privacy.py
- SuitScaleTest
- ExitHold
- Bench
- net.minecraft.world.entity.LivingEntity
- GuiMapTest
- ConfigFileTest
- Checklist in gioco: milestone 3, parte 3c (giocarci)
- net.minecraft.client.gui.GuiGraphics
- DamageKind
- Box
- .defaults
- Sprite
- StationScreen
- .canInstall
- net.minecraft.world.entity.EquipmentSlot
- ClientPrefsFileTest
- .borrowedFrameKeepsItsOwnerWhenPlacedAgain
- scrap.py
- gui_layout.py
- dev.architectury.registry.registries.RegistrySupplier
- SuitHud
- SuitSummary
- DamageRouterTest
- 5. Il progetto
- FirstPersonArmTest
- SuitRendererImpl.java
- Platform
- M3c, ricognizione: movimento della tuta (acqua, passo, scatto) e dati per versione
- .refreshView
- arm_measure.sh
- FrameStateSavedData
- FrameStateAccess
- Le nove interfacce comuni
- M3b, ricognizione: grandezza reale del giocatore nella tuta
- net.minecraft.core.BlockPos
- GameTestsImpl.java
- RepairGameTests
- Task 12: Valori del server per il client (`client_rules`)
- Sound
- station.js
- .read
- geo.js
- Nomi, numeri e testi comuni
- Kind
- Task 21: Cambio cella
- DamageGameTests
- FilterOutputStream
- Task 13: Il tick dell'energia: attività, salti, consumo
- Milestone 4 — Stazione e HUD: progetto
- ItemDataAccess
- StationMenu
- Ctx
- .durability
- SuitRenderer
- GameRendererReachMixin.java
- GameTests
- shot.js
- Redstone Exoframes — Documento di design
- LangFilesTest
- ChargerGameTests.java
- .give
- compose_screen
- check_log.py
- ExoframeEntityRenderer.java
- Nomi, numeri e testi comuni
- Checklist in gioco: milestone 4, parte 4a-1 (il banco)
- Task 5: Pezzi, durabilità, stati visivi e ripartizione del danno
- Checklist in gioco: milestone 3, parte 3b (entrare e uscire)
- Checklist in gioco: milestone 4, parte 4c (l'HUD)
- render.js
- MovementGameTests
- blockmodel.js
- Task 20: Una sola capacità, barre e suggerimenti degli oggetti
- Come si fa
- RedstoneExoframesNeoForge.java
- blockbehaviour
- Checklist in gioco: milestone 3, parte 3d (il braccio in prima persona)
- SuitModelItem.java
- package.json
- Sheets
- Memoria dell'assistente
- Regole e scelte del proprietario
- Checklist di avvio in gioco: milestone 1 (setup)
- Checklist in gioco: milestone 3, parte 3a (vedere il telaio)
- .scrap
- Redstone Exoframes
- TierTrait
- Client senza schermo
- Check
- Trappole già viste
- .use
- McFont
- SyncCounter
- Checklist in gioco: milestone 2, seconda metà (strato di compatibilità)
- Outcome
- net.minecraft.world.phys.Vec3
- Milestone 3d — Il braccio in prima persona: piano di implementazione
- esc
- tools
- .everyItemAndBlockHasAnEnglishName
- CLAUDE.md
- .claude/CLAUDE.md
- HudLevelTest
- screen_images
- FrameRemoval

## God Nodes (most connected - your core abstractions)
1. `FrameState` - 234 edges
2. `PieceSlot` - 179 edges
3. `Piece` - 101 edges
4. `ExoframeEntity` - 100 edges
5. `ExoframeGameTests` - 98 edges
6. `StationView` - 88 edges
7. `GameTestKit` - 85 edges
8. `Tier` - 83 edges
9. `EnergyCell` - 79 edges
10. `ExoframesConfig` - 77 edges

## Surprising Connections (you probably didn't know these)
- ``SuitAssets` — item modello della tuta` --references--> `SuitAssets`  [INFERRED]
  docs/compat.md → src/main/java/com/toxineren/exoframes/compat/SuitAssets.java
- `Fuori dalle interfacce: `SuitBones`` --references--> `ExoframeGeometryTest`  [INFERRED]
  docs/compat.md → src/test/java/com/toxineren/exoframes/art/ExoframeGeometryTest.java
- `Task 3: Dato salvato, schema 2` --references--> `FrameStateAccessImpl`  [INFERRED]
  docs/superpowers/plans/2026-11-13-m3b-entrare-e-uscire.md → src/main/java/com/toxineren/exoframes/compat/impl/FrameStateAccessImpl.java
- `1.21.1-neoforge (NeoForge 21.1.266)` --references--> `NetImpl`  [INFERRED]
  docs/superpowers/specs/ricognizioni/2026-11-13-m3-gametest.md → src/main/java/com/toxineren/exoframes/compat/impl/NetImpl.java
- `7.5 §15` --references--> `NetImpl`  [INFERRED]
  docs/superpowers/specs/ricognizioni/2026-12-04-m4b1-codice.md → src/main/java/com/toxineren/exoframes/compat/impl/NetImpl.java

## Import Cycles
- None detected.

## Communities (172 total, 35 thin omitted)

### Community 0 - "PieceSlot"
Cohesion: 0.05
Nodes (37): Global Constraints, Milestone 2a — Core in Java puro con test: piano di implementazione, Task 8: `ExoframesConfig` — modello di config con default della spec e validazione, SuitBones, Decal, Piece, PieceCondition, BROKEN (+29 more)

### Community 1 - "ExoframeGameTests.java"
Cohesion: 0.05
Nodes (9): ExoframeItem, ModItems, DebugWear, FramePlacement, FrameSight, FrameSounds, Payment, SlotGuard (+1 more)

### Community 4 - "RedstoneExoframes.java"
Cohesion: 0.05
Nodes (14): Compat, PlacedFrame, CellItem, ModBlocks, CellSwapRule, CellSwap, EntryHints, FrameLog (+6 more)

### Community 5 - ".frameState"
Cohesion: 0.11
Nodes (4): Task 9: `FrameSounds` e i suoni delle azioni della 3b, Task 3: Il telaio piazzato, StowedStack, ExoframeGameTests

### Community 6 - ".leaveTestFrame"
Cohesion: 0.11
Nodes (4): Task 14: Il tick dell'energia: effetti, transizioni, sincronizzazione, DebugEnergy, CellGameTests, EnergyGameTests

### Community 7 - "Avvio del client e layer sul giocatore (`client/`)"
Cohesion: 0.08
Nodes (20): Avvio del client e layer sul giocatore (`client/`), `ClientRenderHooks` — agganci ai renderer vanilla, Cuciture client, Fuori dalle interfacce: `CompatContainerScreen` — base delle schermate dei menu, `GuiEntityScale` — scala delle entità nell'interfaccia, Task 22: La riga dell'energia, Review Focus, 0. Fatti da non perdere (sintesi) (+12 more)

### Community 8 - "RepairKitGameTests"
Cohesion: 0.05
Nodes (36): Le regole dei clic (Task 1; il lucchetto nel Task 2), Fatti del gioco (javap sui jar mappati della cache, 1.20.1 e 1.21.1; codice), 5.7 Montare e smontare dalla stazione, 6.2 4p-2, fabbricarlo, e la stazione, 1.20.1-fabric (Fabric API 0.92.12, fabric-gametest-api-v1 1.2.15+1802ada577), 1.20.1-forge (Forge 47.4.29), 1.21.1-fabric (Fabric API 0.116.18, fabric-gametest-api-v1 2.0.5+6fc22b9919), 1.21.1-neoforge (NeoForge 21.1.266) (+28 more)

### Community 9 - "client_shot.sh script"
Cohesion: 0.05
Nodes (70): add_shot_name(), alive(), check_point(), checked(), cleanup(), DISPLAY, fail(), fatal() (+62 more)

### Community 10 - "net.minecraft.server.level.ServerPlayer"
Cohesion: 0.06
Nodes (7): Task 6: `/exoframe remove` e la linea di vista in `frame/`, Task 9: La partita dall'inizio alla fine, in sopravvivenza, Target, ExoframeEntity, ParsedSummary, GameTestKit, SurvivalGameTests

### Community 11 - "net.minecraft.server.level.ServerLevel"
Cohesion: 0.07
Nodes (9): `GameTests` — test in gioco, Task 1: Impalcatura dei test in mondo, Cuciture nuove (`docs/compat.md` nello stesso task), Refusal, GameTestsImpl, EquipEventCounter, EquipListener, MockPlayer (+1 more)

### Community 12 - "net.minecraft.nbt.CompoundTag"
Cohesion: 0.08
Nodes (9): FrameRecord, FrameRegistry, Placed, FrameRegistryFormat, Outcome, READ, READ_ONLY, WITHOUT_SECTIONS (+1 more)

### Community 13 - "exo.py"
Cohesion: 0.05
Nodes (44): Il segnaposto del pesante (design §4.5; `tools/art/heavy_placeholder.py`), t_junctions(), build_model(), main(), load_all(), dumps_json(), fmt(), inline() (+36 more)

### Community 14 - "ModuleType"
Cohesion: 0.06
Nodes (27): Modules, FrameContext, FrameRules, Activation, HOLD, ON_ATTACK, ON_LANDING, PASSIVE (+19 more)

### Community 15 - "3. Le decisioni (R§5)"
Cohesion: 0.05
Nodes (41): 10.1 Spike 1: passa (11/12), 10.2 Spike 2: passa (11/12), 10.3 Spike 3: passa (11/12), 10.4 Spike 4: passa (11/12), 10. Riporti degli spike, 1.1 Intento, 1.2 Obiettivi, 1.3 Non obiettivi (+33 more)

### Community 16 - "selftest.py"
Cohesion: 0.06
Nodes (49): A(), Bone, atlas_hits(), build_stops(), broken(), buried_odd_strip(), case(), common_cells() (+41 more)

### Community 17 - "FrameState"
Cohesion: 0.14
Nodes (5): Limiti noti e rinvii, Task 1: Ripristino fidato dello stato, FrameState, FrameStateCodecTest, FrameStateTest

### Community 19 - "ClientRenderHooksImpl.java"
Cohesion: 0.10
Nodes (5): 6. Targhetta del nome, culling, ombra, telecamera, pilota, PilotPose, SuitLayer, Decoded, PlayerRendererMixin

### Community 21 - "FrameBuild"
Cohesion: 0.19
Nodes (4): FrameBuild, HEAVY, STANDARD, FrameBuildTest

### Community 22 - ".mount"
Cohesion: 0.15
Nodes (3): Task 9: `FrameState` e `FrameEffects` — lo stato del telaio e gli effetti risultanti, Task 1: Completamenti del core richiesti dalla revisione finale di M2a (condizioni dei moduli, costi a tenuta/uso, resto frazionario del danno, salto), FrameRulesTest

### Community 23 - "Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce"
Cohesion: 0.20
Nodes (5): Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce, RepairRule, Need, Plan, RepairRuleTest

### Community 25 - "SuitView"
Cohesion: 0.08
Nodes (20): Task 12: Pilota dentro la tuta (due mixin client), 13. Parte 3d: il braccio in prima persona (17 novembre), 17. Riporti della grafica della 4d, 3.5 Braccio in prima persona e oggetto in mano (R§5.5), 6.1 4p-1, dentro e fuori dal pesante, 6.3 4p-3, l'arte del pesante, 6.4 Ordine, ramo, che cosa aspetta, 6. I pezzi (+12 more)

### Community 26 - "gui_preview.py"
Cohesion: 0.22
Nodes (13): caption_font(), checker(), chunks(), hud_base(), hud_images(), kit_image(), label(), main() (+5 more)

### Community 28 - "EnergyCell"
Cohesion: 0.07
Nodes (19): Review Focus, Task 10: Controlli statici e CI per il core, Task 1: Infrastruttura di test JUnit 5 per variante, Task 2: `EnergyCell` — la cella di redstone, Task 3: `EnergyRates`, `Activity` e `EnergyMeter` — consumo per tick senza perdita, Task 4: `EnergyState` — soglie e penalità, Task 6: Tier e tratti, Energy (+11 more)

### Community 29 - "Net"
Cohesion: 0.06
Nodes (33): Interfacce `compat/`: cosa chiudono e dove, `Net` — pacchetti di rete tipizzati, Regole di [`tools/check_sources.sh`](../tools/check_sources.sh), Global Constraints, Milestone 2b — Interfacce `compat/` con implementazioni 1.20.1 e 1.21.1: piano di implementazione, Review Focus, Task 2: `Compat` (punto di accesso) e `Platform`, Task 5: `Net` — pacchetti tipizzati su Architectury 9.2 / 13.0 (+25 more)

### Community 30 - "org.junit.jupiter.api.Test"
Cohesion: 0.13
Nodes (5): Task 1: Aspetto (`Appearance`) nel core e nello schema, PieceTags, PieceTagsTest, AppearanceTest, FrameStateAppearanceTest

### Community 31 - "gui_officina.py"
Cohesion: 0.08
Nodes (35): arrow(), bar_fill(), bar_frame(), bevel_ring(), blank(), book_icon(), brush_icon(), cell_icon() (+27 more)

### Community 33 - "ExoframeGeometryTest"
Cohesion: 0.09
Nodes (14): Revisione 1 (13 novembre 2026): tuta più grande del pilota, Task 10: Client senza schermo nel repo, verifica trasversale, checklist per il PC, documenti, Task 11: Telaio ridisegnato (scheletro grande con testa e gambe meccaniche), Task 13: Piedi e schiena della tuta dal riferimento di Luigi, Task 14: Piedi uguali a quelli del riferimento, Task 2: Test in mondo (GameTest) sulle quattro varianti e nella CI, Task 5: Generatore grafico e telaio nudo, Task 6: Telaio approvato e pezzi Rottame con stati visivi e regioni di colore (+6 more)

### Community 34 - "net.minecraft.world.entity.player.Player"
Cohesion: 0.10
Nodes (19): Mixin (`mixin/` e `mixin/client/`), Tabella API vanilla/loader → interfaccia, Task 2: Grandezza reale, Global Constraints, Task 10: I due mixin nuovi con gestori vuoti, Global Constraints, Global Constraints, 12.2 I mixin nuovi: tre bisogni, due classi (+11 more)

### Community 35 - "FrameStateSavedData"
Cohesion: 0.17
Nodes (8): RegistryFile, Kind, NEW, PREVIOUS, UNREADABLE, Recovery, TagWriter, RegistryFileTest

### Community 36 - "HudLayoutTest"
Cohesion: 0.13
Nodes (6): 14. Riporti della parte 4c, HudLayout, Rect, HudLayoutTest, Area, Passi del client

### Community 37 - "ExoframeGeometryTest"
Cohesion: 0.11
Nodes (15): `SuitRenderer` — renderer della tuta, Task 8: Disegno del telaio piazzato, Task 3: Scatti di riferimento, checklist per il PC, documenti, verifica finale, SuitBoneRules, Bone, Kind, ALWAYS_VISIBLE, HIDDEN (+7 more)

### Community 38 - "5. Domande aperte per l'aggiunta al design"
Cohesion: 0.06
Nodes (30): 0. In breve, 1.1 Inventario, 1.2 Geometria, 1.3 Texture, zone e maschera, 1.4 Anteprime, note, strumenti, 1.5 Terzi, licenza, attribuzione, 1.6 Che cosa dicono le note del pacchetto (scala, pilota, ingombro, telecamera, braccio), 1.7 Che cosa è stato riprodotto e che cosa no (+22 more)

### Community 39 - "anteprime.py"
Cohesion: 0.06
Nodes (43): annotate_hud(), block_image(), part(), box(), button(), check(), count(), draw_cell_glyph() (+35 more)

### Community 40 - "FrameStateAccessImpl"
Cohesion: 0.14
Nodes (3): FrameStateAccessImpl, FrameStateClientCache, Entry

### Community 41 - "net.minecraft.world.item.ItemStack"
Cohesion: 0.08
Nodes (6): Task 9: Comando di debug per vestire il telaio, Task 10: Ingresso, 3.2 Il registro dei telai (`compat/FrameStateAccess`, impl in `compat/impl/`), 3. Lo stato del telaio, ItemDataAccessImpl, ItemPayload

### Community 43 - "Task 1: I pulsanti: la tabella dei numeri, l'ordine dei controlli, la scelta, montare e smontare pezzi e cella (il 6 della 4a)"
Cohesion: 0.09
Nodes (19): Comandi del gioco usati nelle sequenze, Decisioni del piano (dove il design tace o va precisato), Disposizione della schermata (pixel dell'interfaccia, relativi all'angolo; design §5.3, `layout.py` e `tools/art/gui_layout.py`), Fatti del gioco, letti con javap e nel codice, Global Constraints, L'ordine di `press` (design §5.6; il lucchetto nel Task 2), La sequenza `tools/client/m4a_shots.sh` (nasce dal `git mv` di `m4a1_shots.sh` nel Task 1, cresce nel Task 2, si misura sulle quattro varianti nel Task 4), Milestone 4, parte 4a-2 — Il banco al lavoro: piano di implementazione (+11 more)

### Community 44 - "M4, ricognizione: fatti di piattaforma sulle quattro varianti"
Cohesion: 0.05
Nodes (32): 2. `AbstractContainerScreen` e `GuiGraphics`, 3. Disegnare un'entità o un modello nella schermata, 4. Un blocco 2x1 fatto di due metà, 5. Tasti, 6. Gancio dell'HUD e disposizione vanilla, 7. Tinte, 8. Dati per giocatore sul server (preset), Block entity su una metà sola [javap] (+24 more)

### Community 45 - "Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view`"
Cohesion: 0.07
Nodes (22): Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view`, Task 1: Le risposte della stazione nella sua schermata (il cancello nel client vero), Task 4: Riparare alla stazione (pulsanti 24 e 25), 0. Preparazione, 1. Avvio e config, 2. Ricetta, posa, rottura, 3. La schermata, 4. Montare, il lucchetto, lo scudo, l'armatura, il telaio raccolto (+14 more)

### Community 46 - "GlowMaskTest"
Cohesion: 0.06
Nodes (32): Decisioni del piano (dove il design tace o va precisato), Fatti di GeckoLib e del gioco (sorgenti di GeckoLib 4.8.4 e 4.9.3, javap; design §16), Global Constraints, La sequenza `tools/client/m4d_shots.sh` (Task 1), Le due misure nuove di `arm_measure.sh` (Task 1), Le misure della prova (design §16, seconda prova; 960×540, scala 2), Milestone 4, parte 4d — Le luci della tuta: piano di implementazione, Nomi, numeri e testi comuni (+24 more)

### Community 47 - "ChargerBlockEntity"
Cohesion: 0.11
Nodes (8): Fuori dalle interfacce: `CompatBlockEntity` — base delle block entity, Fuori dalle interfacce: `CompatEntityBlock` — base dei blocchi con una block entity, Task 4: Caricatore: contenuto, tick, stato del blocco, salvataggio, Task 6: Caricatore: tramogge e rottura, 2.1 Classi, 2.4 Risorse e dati del caricatore (da replicare per la stazione), 2. Il caricatore (3c-2): modello di blocco con block entity e contenitore, ChargerBlockEntity

### Community 48 - ".init"
Cohesion: 0.08
Nodes (24): Review Focus, Task 1: Scheletro Gradle con quattro varianti che compilano una classe comune, Task 2: Metadati dei loader, entrypoint e quattro jar che si costruiscono, Task 3: Script dei placeholder (texture, icona) senza IP, Task 4: Item di prova (Cella di redstone), tab creativa, `Ids`, lingua e modello, Task 5: `tools/check_jars.sh` e CI GitHub Actions, Task 6: Checklist di avvio sul PC e README, Task 4: `ArmorMaterials` — materiale segnaposto per i quattro slot (+16 more)

### Community 49 - "gen_placeholders.py"
Cohesion: 0.10
Nodes (20): Task 4: La vignetta del casco, 9. Generatore di dati e strumenti d'arte, canvas(), charger_front(), charger_plate(), draw_boots(), draw_cell(), draw_charger_side() (+12 more)

### Community 50 - "Model"
Cohesion: 0.05
Nodes (25): Telaio e pezzi Rottame approvati (quarta passata, 13 novembre 2026), 1. Core types on 4.8.4 and 4.9.3, 2. Renderers, 3. Drawing a GeckoLib model on the player as a vanilla RenderLayer, 4. Invisible placeholders and hiding the vanilla player model, 5. Loader hooks, 6. Entity side, 7. Against docs/audit/mjolnir-armor-audit.md §4 and §9 (+17 more)

### Community 51 - "Canvas"
Cohesion: 0.06
Nodes (26): 4.5 L'icona del kit, background(), bar_back(), button(), kit_icon(), material(), place(), preset_strip() (+18 more)

### Community 52 - "StationLayoutTest"
Cohesion: 0.15
Nodes (5): Task 5: La schermata: il pannello del telaio in sola lettura e l'anteprima girevole, Task 2: Il lucchetto, il rinforzato e `/exoframe debug reinforced` (il 7 della 4a), Task 5: I widget della riparazione nella schermata, Rect, StationLayoutTest

### Community 53 - "StationView"
Cohesion: 0.06
Nodes (19): StationLayout, ButtonState, HOVER, NORMAL, OFF, PRESSED, Cursor, CELL (+11 more)

### Community 54 - "gen_data.py"
Cohesion: 0.11
Nodes (27): Task 2: Il blocco 2x1: posa, rottura, bottino, ricetta e segnaposto, build(), build_all(), _classify(), _defect_category(), _defect_count(), _defect_half_condition_empty_properties(), _defect_half_condition_other_block() (+19 more)

### Community 55 - "Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout`"
Cohesion: 0.14
Nodes (15): Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout`, Task 3: `SuitHud` al posto della riga, e ciò che la riga si porta dietro negli strumenti e nei documenti, Task 5: Le sequenze sulle quattro varianti, gli scatti di riferimento, il server dedicato, la checklist, le note delle checklist di prima, i documenti e la verifica finale, 6. Le parti, HudModel, Paint, EnergyState, EMPTY (+7 more)

### Community 56 - "Milestone 3 — Il telaio: progetto"
Cohesion: 0.03
Nodes (52): 11. Riporti dalla revisione finale della parte 3b, 1. Intento, 2. Obiettivi, non obiettivi, anti-obiettivi, 3. Vincoli, 5.1 Grafica e generatore (3a), 5.4 Entità telaio (3b), 5.5 Ingresso, uscita, morte (3b), 5.6 Tick, effetti, energia (3c) (+44 more)

### Community 57 - "build.yml"
Cohesion: 0.06
Nodes (26): runs-on, steps, jobs, build, name, on, pull_request, push (+18 more)

### Community 58 - "numpy"
Cohesion: 0.09
Nodes (24): base_face(), bolt(), box_dist(), brushed(), check_fine(), Face, fine_lines(), col_of() (+16 more)

### Community 59 - ".wornFrameId"
Cohesion: 0.07
Nodes (9): 6. Minor - The damage path has no seam to modify damage, and fractional damage is lost before the carry, Task 13: Slot bloccati, rientro, comando di debug allineato, Task 3: Un solo punto per "lo stato indossato è cambiato"; segnaposto tolti alla chiusura di un menu, Global Constraints, Task 1a: Il cancello, la corporatura sul server e il tipo di entità, 12.3 Energia: il tick, l'attività, i salti, creativa e spettatore, cavalcature e letti, 3.2 Dove può vivere la corporatura, Placeholders (+1 more)

### Community 60 - "ChargerRuleTest"
Cohesion: 0.09
Nodes (12): Task 3: `ItemDataAccess` — dati tipizzati sugli item (NBT vs custom_data), Task 3: La regola di carica (`ChargerRule`), ChargerRule, Result, Status, CHARGING, FULL, NO_CELL (+4 more)

### Community 61 - "check_jar_privacy.py"
Cohesion: 0.12
Nodes (19): i(), lst(), s(), tag(), main(), read(), gunzip(), main() (+11 more)

### Community 62 - "SuitScaleTest"
Cohesion: 0.11
Nodes (14): Colori predefiniti del Rottame, Direzione, Dove sta cosa, Grafica di Redstone Exoframes, Livello Rottame: tre direzioni proposte (13 novembre 2026, superate dalla quarta passata), Parte bassa delle gambe come nel riferimento, sesta passata (13 novembre 2026), Piedi e schiena, quinta passata (13 novembre 2026), Primo telaio (13 novembre 2026, sostituito dal telaio v2) (+6 more)

### Community 63 - "ExitHold"
Cohesion: 0.13
Nodes (11): Cosa è cambiato durante l'esecuzione, Global Constraints, Milestone 3b — Entrare e uscire: piano di implementazione, ExitHold, Step, CLEAR_AND_SEND, CLEAR_PROGRESS, NONE (+3 more)

### Community 64 - "Bench"
Cohesion: 0.07
Nodes (8): Bench, canvas_to_voxel(), _conform(), _corners(), _face_uv(), _line(), _rectangles(), texture_of()

### Community 65 - "net.minecraft.world.entity.LivingEntity"
Cohesion: 0.10
Nodes (23): `FrameAttributes` — effetti del telaio sugli attributi vanilla, Task 6: `FrameAttributes` — modificatori di velocità, knockback, armatura, Task 16: Attributi idempotenti e gradino di un blocco, Task 7: La portata del pesante, 12.10 Cella: oggetto, barra, cambio, una sola capacità, 12.11 Caricatore, 12.12 Ricette e dati, 12.13 Che cosa vede e sente il giocatore (+15 more)

### Community 66 - "GuiMapTest"
Cohesion: 0.09
Nodes (21): Che cosa aspetta il proprietario, Codice da sapere, Documenti nel repo, Fuori dal repo (non durevole), La mod, Mappa, Rami, Ramo d'archivio `archivio/m3c-fascicoli` (+13 more)

### Community 67 - "ConfigFileTest"
Cohesion: 0.16
Nodes (4): Task 2: Il materiale in config e il suo controllo all'avvio del server, ConfigFile, Result, ConfigFileTest

### Community 68 - "Checklist in gioco: milestone 3, parte 3c (giocarci)"
Cohesion: 0.07
Nodes (28): Checklist della parte 3c-1: ora è nella checklist della parte 3c, 0. Preparazione, 10. Cambio cella, 11. Suoni, 12. Uscita rifiutata dove c'è un altro telaio, 13. File di configurazione, 14. L'energia salvata non si perde (facoltativo, avanzato), 15. Server dedicato con valori diversi (facoltativo) (+20 more)

### Community 70 - "DamageKind"
Cohesion: 0.13
Nodes (11): `DamageClassifier` — tipo di danno per la ripartizione sui pezzi, Task 7: `DamageClassifier` — da `DamageSource` a `DamageKind`, DamageHolder, DamageClassifier, DamageClassifierImpl, DamageKind, FALL, FROM_ABOVE (+3 more)

### Community 71 - "Box"
Cohesion: 0.11
Nodes (13): 4.1 La strada (R§4.3), 4.2 Che cosa entra nel repository, 4.3 Che cosa non entra mai, 4.4 La cella accesa, 4.5 Il segnaposto, fino al sì, 4.6 L'identità del pacchetto, 4. L'arte, 4.1 `strumenti/genera.py` (+5 more)

### Community 72 - ".defaults"
Cohesion: 0.16
Nodes (6): Task 8: Config da file, 12.9 Config da file, 5.6 Config, ValidationResult, ExoframesConfigTest, Bounded

### Community 73 - "Sprite"
Cohesion: 0.18
Nodes (3): Tipi nuovi e cambiati, con il task che li fa, Sprite, SpriteSheet

### Community 74 - "StationScreen"
Cohesion: 0.10
Nodes (10): 1.2 I pulsanti 24 "Ripara" e 25 "Tutto", ReplyClock, StationScreen, Widget, ALL, LOCK, PLACE, REPAIR (+2 more)

### Community 75 - ".canInstall"
Cohesion: 0.15
Nodes (10): Task 7: Moduli, slot e installazione, Reason, DUPLICATE, NO_FREE_SLOT, OK, TIER_TOO_LOW, WRONG_PIECE, ModuleSlots (+2 more)

### Community 76 - "net.minecraft.world.entity.EquipmentSlot"
Cohesion: 0.24
Nodes (3): Task 4: Dividere il registro (passo a) e un solo predicato per le entità caricate (passo c), StackTags, StackTagsTest

### Community 77 - "ClientPrefsFileTest"
Cohesion: 0.21
Nodes (5): Task 2: Le preferenze del client e i due tasti (porta), ClientPrefsFile, Loaded, Values, ClientPrefsFileTest

### Community 78 - ".borrowedFrameKeepsItsOwnerWhenPlacedAgain"
Cohesion: 0.16
Nodes (8): Schema NBT ([`NbtKeys`](../src/main/java/com/toxineren/exoframes/compat/NbtKeys.java)), Task 7: Piazzamento e riallineamento, Task 3: La raccolta e la posa del telaio con i suoi dati (l'8 della 4a), 15. Riporti della parte 4a-2, 5.11 Sbloccato e rinforzato; il telaio raccolto e ripiazzato, 3.1 Core (Java puro), FrameItemData, FrameItemGameTests

### Community 79 - "scrap.py"
Cohesion: 0.13
Nodes (18): arms(), back(), build(), head(), legs(), shoulders(), torso(), ax() (+10 more)

### Community 80 - "gui_layout.py"
Cohesion: 0.08
Nodes (11): hud_group(), hud_subgroups(), inventory_slots(), lighter(), preset_cell(), preset_parts(), silhouette_piece(), swatch() (+3 more)

### Community 81 - "dev.architectury.registry.registries.RegistrySupplier"
Cohesion: 0.06
Nodes (18): Fuori dalle interfacce: `CompatEntity` — base delle entità semplici, Review Focus, Task 12: Morte e ultima posizione sicura, Task 14: Comandi del proprietario e degli operatori, Task 16: Verifica nel client vero, checklist per il PC, documenti, Task 3: Dato salvato, schema 2, Task 4: Operazioni di registro, armatura stivata, riassunto come tag, Task 6: `CompatEntity` ed entità telaio (+10 more)

### Community 82 - "SuitHud"
Cohesion: 0.22
Nodes (5): Decisioni del piano (dove il design tace o va precisato), Global Constraints, Milestone 4, parte 4c — L'HUD: piano di implementazione, Review Focus, SuitHud

### Community 83 - "SuitSummary"
Cohesion: 0.11
Nodes (10): Fuori dalle interfacce: `SuitBoneRules`, Global Constraints, Milestone 3a — Vedere il telaio: piano di implementazione, Review Focus, Task 7: Renderer del telaio (`SuitRenderer`) e item modello, SuitSummaryTags, SuitSummary, PieceLook (+2 more)

### Community 84 - "DamageRouterTest"
Cohesion: 0.16
Nodes (5): Task 17: Usura dei pezzi, DamageRouter, Quotas, Split, DamageRouterTest

### Community 85 - "5. Il progetto"
Cohesion: 0.12
Nodes (16): Fatti del gioco e delle librerie, letti con javap e nei sorgenti in cache, 5.10 Preset, 5.13 Rete, 5.14 Dati salvati (D4), 5.15 Config (D5), 5.16 Testi, 5.17 Suoni, 5.18 Casi che non devono rompere nulla (+8 more)

### Community 86 - "FirstPersonArmTest"
Cohesion: 0.18
Nodes (7): Nomi, numeri e testi comuni, Task 1: Il braccio della tuta al posto di quello del gioco, Task 2: Grandezza e posto scelti nel client vero, la sequenza, Task 6: L'oggetto in mano, il braccio in prima persona e la testa della tuta, FirstPersonArm, Shift, FirstPersonArmTest

### Community 87 - "SuitRendererImpl.java"
Cohesion: 0.09
Nodes (5): ByBuild, SuitModel, SuitRendererImpl, GlowLayer, RecipeCase

### Community 88 - "Platform"
Cohesion: 0.13
Nodes (8): 3. Hook specifici di Forge da astrarre, 7. Dipendenze esterne e come Exoframes ne fa a meno, `Platform` — ambiente di esecuzione, Global Constraints, Milestone 1 — Setup del progetto: piano di implementazione, PlatformHolder, PlatformImpl, Platform

### Community 89 - "M3c, ricognizione: movimento della tuta (acqua, passo, scatto) e dati per versione"
Cohesion: 0.08
Nodes (26): Task 19: Acqua e scatto, 12.15 Prove, 1(a) In acqua niente nuoto: la tuta affonda e cammina sul fondo, 1(b) Un gradino di un blocco senza saltare, 1(c) Scatto spento con l'energia bassa, 1. Movimento di chi indossa la tuta, 2. Dati per versione di Minecraft nella build, 3. Che cosa cambia nella struttura del progetto (+18 more)

### Community 90 - ".refreshView"
Cohesion: 0.05
Nodes (45): Decisioni del piano (dove il design tace o va precisato), Global Constraints, Milestone 4, parte 4b-1 — Riparare: piano di implementazione, Review Focus, 5.20 Classi e cuciture nuove, 2.1 Il pezzo, 2.2 Lo stato del telaio e le due scritture, 2.3 Il riassunto del segnaposto del torso e gli effetti (+37 more)

### Community 91 - "arm_measure.sh"
Cohesion: 0.29
Nodes (24): bbox(), bright_mask(), check_rect(), check_shot(), colour_mask(), count(), diff_mask(), expect() (+16 more)

### Community 92 - "FrameStateSavedData"
Cohesion: 0.11
Nodes (8): `FrameStateAccess` — stato del telaio per giocatore e registro dei telai, Task 11: Indicatori, sincronizzazione e `changeWorn`, Task 5: Un file senza sezioni vale come rovinato (passo b); salvataggio all'uscita ristretto, `SavedData` [javap; repo], FrameIndicators, FrameStateSavedData, FrameStateSyncPacket, FrameStateSyncPacketTest

### Community 93 - "FrameStateAccess"
Cohesion: 0.12
Nodes (15): `ItemDataAccess` — dati tipizzati sugli item, 1. Minor - BREAKING LATER: `ItemDataAccess.PieceData` has no room for decals, so adding them breaks the record's canonical constructor, Task 3: Riassunto visivo (`SuitSummary`) nei dati dello stack, Task 5: Pezzi Rottame e cella con carica come oggetti, 5.3 Stato e dati (3b), FrameStateHolder, FrameStateAccess, PieceData (+7 more)

### Community 94 - "Le nove interfacce comuni"
Cohesion: 0.05
Nodes (34): 10. Domande aperte per il proprietario, 11. Verifica di completezza, 1. Sintesi, 2.10 Verdetti discordanti tra lettori e decisione consolidata, 2.1 core-registration (rischio di porting: medio), 2.2 armor-items (rischio: medio), 2.3 client-render (rischio: medio), 2.4 hud (rischio: medio) (+26 more)

### Community 95 - "M3b, ricognizione: grandezza reale del giocatore nella tuta"
Cohesion: 0.09
Nodes (22): 1.1 Su 1.20.1 (V20 = Fo20 salvo l'evento), 1.2 Su 1.21.1 (V21 = Neo21 salvo l'evento), 1.3 Altri lettori di `getDimensions(pose)` (non del campo), 1. Come il gioco decide ingombro e occhi del giocatore, 2.1 Forge 1.20.1: `EntityEvent.Size`, 2.2 NeoForge 21.1: `EntityEvent.Size`, 2.3 Fabric e Architectury, 2.4 L'attributo `generic.scale` di 1.21.1 (+14 more)

### Community 96 - "net.minecraft.core.BlockPos"
Cohesion: 0.05
Nodes (18): Fuori dalle interfacce: `CompatBlock` — base dei blocchi senza block entity, Task 3: Portata, la sezione `station` della config, la ricerca del telaio e `stillValid`, CompatBlock, CompatBlockEntity, BlockBase, BlockEntityBase, ChargerBlock, StationBlock (+10 more)

### Community 97 - "GameTestsImpl.java"
Cohesion: 0.07
Nodes (3): SuitAssetsHolder, SuitAssetsImpl, SuitAssets

### Community 99 - "Task 12: Valori del server per il client (`client_rules`)"
Cohesion: 0.18
Nodes (6): Task 12: Valori del server per il client (`client_rules`), 8. Configurazione, ClientRules, Received, ClientRulesPacket, ClientRulesTest

### Community 100 - "Sound"
Cohesion: 0.10
Nodes (18): Rec, Recording, Sound, CELL_SWAP, CHARGER_INSERT, CHARGER_TAKE, ENERGY_EMPTY, ENERGY_LOW (+10 more)

### Community 101 - "station.js"
Cohesion: 0.10
Nodes (16): args, ASSETS, { execFileSync }, fs, http, MOUNTS, PAGES, path (+8 more)

### Community 102 - ".read"
Cohesion: 0.14
Nodes (4): FrameStateCodec, SchemaIds, WarnOnce, SchemaIdsTest

### Community 103 - "geo.js"
Cohesion: 0.18
Nodes (19): apply(), applyDir(), bakeGeo(), boneMatrix(), boxUvFace(), buildQuad(), DIRS, mul() (+11 more)

### Community 104 - "Nomi, numeri e testi comuni"
Cohesion: 0.14
Nodes (11): Comandi del gioco usati nelle sequenze, Disposizione dell'HUD (pixel dell'interfaccia; `x1`, `y1` esclusi; design §5.12, `anteprime/2026-11-19-m4/layout.py`), Fatti del gioco e delle librerie, letti con javap, nei sorgenti in cache e negli asset, La sequenza `tools/client/m4c_shots.sh` (nasce nel Task 2, cresce nei Task 3 e 4, si chiude nel Task 5), Le aggiunte a `tools/client/arm_measure.sh` (Task 3), Le aggiunte a `tools/client/client_shot.sh` (Task 2), Nomi, numeri e testi comuni, Testi (chiave — italiano — inglese), con il posto nei due file di lingua (+3 more)

### Community 105 - "Kind"
Cohesion: 0.10
Nodes (17): Kind, APPLY_PRESET, MOUNT_CELL, MOUNT_PIECE, PAINT_PRIMARY, PAINT_SECONDARY, PRIMARY_TIER_COLOUR, REPAIR_ALL (+9 more)

### Community 106 - "Task 21: Cambio cella"
Cohesion: 0.17
Nodes (7): Task 21: Cambio cella, 6. Tasti e HUD di oggi, Come il repository registra V e R oggi [repo], CellSwapKey, ExitKey, CellSwapPacket, CellSwapRuleTest

### Community 109 - "Task 13: Il tick dell'energia: attività, salti, consumo"
Cohesion: 0.38
Nodes (3): Task 13: Il tick dell'energia: attività, salti, consumo, ActivityRule, ActivityRuleTest

### Community 110 - "Milestone 4 — Stazione e HUD: progetto"
Cohesion: 0.11
Nodes (17): 10. Rischi, 12. Anteprime e controllo della disposizione, 13. Riporti della parte 4a-1, 16. Lo strato luminoso: la prova nel client vero e le decisioni (parte 4d), 18. Riporti delle luci della 4d, 1. Intento, 20. Riporti della parte 4b-1, 2. Obiettivi, non obiettivi, anti-obiettivi (+9 more)

### Community 111 - "ItemDataAccess"
Cohesion: 0.10
Nodes (21): 10. Domande aperte (per Luigi), 1. Intento e perché, 2. Obiettivi, non-obiettivi, anti-obiettivi, 3. Vincoli, 4. Approcci considerati per il multiloader/multiversione, 6. Contenuti di gioco (sintesi; i dettagli sono nel Claude Doc), 7. Decisioni prese il 12 novembre (correggibili da Luigi), 8. Milestone e criteri di accettazione (+13 more)

### Community 112 - "StationMenu"
Cohesion: 0.10
Nodes (16): Menu e schermate, 1.1 Menu, scelta, vista, 1.3 Come un pulsante va al server e torna, 1.4 Come la schermata disegna e mostra lo stato, 1.5 Che cosa è davvero cotto nello sfondo, 1. La stazione, StationActions, Outcome (+8 more)

### Community 114 - ".durability"
Cohesion: 0.15
Nodes (11): Disposizione e punti degli scatti (pixel dell'interfaccia, relativi all'angolo; design §5.3 e `tools/art/gui_layout.py`), Le regole della riparazione (design §5.8, §19.2, §19.4), Le righe del log (Task 2), Le risposte della stazione (design §19.3), Nomi, numeri e testi comuni, Task 10: Le parole del comando di debug in inglese (design §19.7; eseguito dopo il Task 9, prima del Task 2), Task 6: Il kit da campo, Task 7: `m4b_shots.sh`, gli scatti di riferimento e il server dedicato (+3 more)

### Community 115 - "SuitRenderer"
Cohesion: 0.07
Nodes (32): Decisioni del piano (dove il design tace o va precisato), Exoframe pesante, pezzo 4p-1 — Dentro e fuori dal pesante: piano di implementazione, Fatti del gioco e del codice, I numeri, Il percorso (design §10.2, per il Task 8), Le regole del codec (Task 2), Le righe del log, `m4p1_shots.sh`: esecuzioni, posti e regole (+24 more)

### Community 117 - "GameTests"
Cohesion: 0.10
Nodes (6): Task 8: I dati in gioco: ricette, sblocchi, bottino, piccone, Task 2: La corporatura nel registro, GameTestsHolder, GameTests, EquipEventCounter, DataGameTests

### Community 118 - "shot.js"
Cohesion: 0.13
Nodes (11): args, fs, http, MODEL, MOUNTS, path, PILOT, S (+3 more)

### Community 119 - "Redstone Exoframes — Documento di design"
Cohesion: 0.14
Nodes (13): Architettura tecnica, Contenuti nel mondo, Decisioni aperte, HUD e controlli, Il telaio (Exoframe), Moduli, Pezzi, danni e riparazione, Redstone Exoframes — Documento di design (+5 more)

### Community 120 - "LangFilesTest"
Cohesion: 0.08
Nodes (24): Milestone 3c-2 — Ricaricare: piano di implementazione, Minori della 3c-1 lasciati aperti, Nomi, numeri e testi comuni, Review Focus, Task 10: Client vero, checklist per il PC, documenti, verifica finale della 3c, Task 1: Riporti dalla 3c-1 e `client_rules` ricevuto nel client vero, Task 5: Caricatore: il clic, Task 7: Il generatore dei dati e i file committati (+16 more)

### Community 121 - "ChargerGameTests.java"
Cohesion: 0.05
Nodes (10): CompatContainerScreen, CompatBlockItem, CompatItem, BlockItemBase, ContainerScreenBase, ItemBase, ChargerItem, StationItem (+2 more)

### Community 122 - ".give"
Cohesion: 0.27
Nodes (7): 19.3 Le risposte della stazione, FrameFitting, Result, DONE, FAILED, REFUSED, SLOT_TAKEN

### Community 123 - "compose_screen"
Cohesion: 0.15
Nodes (10): blit(), button_label(), compose_screen(), put(), draw_cursor(), draw_hud(), draw_tooltip(), draw_vignette() (+2 more)

### Community 124 - "check_log.py"
Cohesion: 0.27
Nodes (7): Task 2: Strumenti dei test: conteggi esatti nel log per variante, client per il movimento, check(), fail_usage(), main(), parse_count(), read_allowlist(), records()

### Community 126 - "Nomi, numeri e testi comuni"
Cohesion: 0.15
Nodes (12): Comandi del gioco usati nelle sequenze, Cuciture nuove (`docs/compat.md` nello stesso task), Decisioni del piano (dove il design tace o va precisato), Disposizione della schermata (pixel dell'interfaccia, relativi all'angolo; `x1`, `y1` esclusi; design §5.3 e `anteprime/2026-11-19-m4/layout.py`), Global Constraints, I passi nuovi di `tools/client/client_shot.sh` (Task 1), Il pulsante di prova (Task 1; resta per tutta la 4a-1), La sequenza `tools/client/m4a1_shots.sh` (nasce nel Task 1, cresce con i task, si chiude nel Task 6) (+4 more)

### Community 127 - "Checklist in gioco: milestone 4, parte 4a-1 (il banco)"
Cohesion: 0.17
Nodes (11): 0. Preparazione, 1. Avvio e config, 2. Ricetta, posa, rottura, 3. La schermata, 4. Grandezza dell'interfaccia, ricarica, morte, altri giocatori, suoni, 5. Cosa riportare, 6. Domande per il proprietario, Checklist in gioco: milestone 4, parte 4a-1 (il banco) (+3 more)

### Community 129 - "Checklist in gioco: milestone 3, parte 3b (entrare e uscire)"
Cohesion: 0.17
Nodes (11): 0. Preparazione, 1. Avvio dal jar di produzione, 2. La sequenza del cloud, a mano, 3. Il blocco degli slot, a mano, 4. Ciò che il cloud non vede, 5. Due giocatori e il server, 6. Cosa riportare, 7. Domande per il proprietario (+3 more)

### Community 130 - "Checklist in gioco: milestone 4, parte 4c (l'HUD)"
Cohesion: 0.17
Nodes (11): 0. Preparazione, 1. Avvio, 2. L'HUD, 3. La mano sinistra, la terza persona, le schermate, 4. Grandezza dell'interfaccia, F3, consumo, 5. Cosa riportare, 6. Domande per il proprietario, Checklist in gioco: milestone 4, parte 4c (l'HUD) (+3 more)

### Community 131 - "render.js"
Cohesion: 0.17
Nodes (7): args, ASSETS, fs, http, path, ROUTES, server

### Community 133 - "blockmodel.js"
Cohesion: 0.24
Nodes (11): bakeBlock(), CW, defaultUv(), FACE_INFO, LIGHT_DARK, resolveTexture(), rotateDir(), rotatePos() (+3 more)

### Community 135 - "Come si fa"
Cohesion: 0.18
Nodes (10): Agenti e workflow, Build, controlli, client vero, Checklist PC, Come si fa, Esecuzione di un piano (subagent-driven-development), Fine di una parte, Git in questo ambiente, Parlare col proprietario (+2 more)

### Community 138 - "Checklist in gioco: milestone 3, parte 3d (il braccio in prima persona)"
Cohesion: 0.18
Nodes (10): 0. Preparazione, 1. Avvio, 2. Il braccio della tuta, 3. Finestra, movimento, altri giocatori, 4. Cosa riportare, 5. Domande per il proprietario, Checklist in gioco: milestone 3, parte 3d (il braccio in prima persona), Cosa c'è da vedere (+2 more)

### Community 140 - "package.json"
Cohesion: 0.20
Nodes (10): three, dependencies, three@0.169.0, description, name, private, scripts, render (+2 more)

### Community 142 - "Memoria dell'assistente"
Cohesion: 0.22
Nodes (8): Dopo un riavvio o in un contenitore nuovo, Dopo un riavvio (stesso contenitore), Dove siamo (17/12, 19:25 UTC), I file, In un contenitore nuovo (repo clonato da capo), Memoria dell'assistente, Quando leggerla, quando scriverla, Ricostruire il registro della parte in corso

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

### Community 150 - "Check"
Cohesion: 0.33
Nodes (5): Check, FULL, NO_MATERIAL, NO_TARGET, READY

### Community 151 - "Trappole già viste"
Cohesion: 0.29
Nodes (6): Client vero e misure, GeckoLib e disegno, Processo, Rete, build, git, Strumenti dell'assistente, Trappole già viste

### Community 155 - "Checklist in gioco: milestone 2, seconda metà (strato di compatibilità)"
Cohesion: 0.40
Nodes (4): Checklist in gioco: milestone 2, seconda metà (strato di compatibilità), Cosa riportare, Da fare sul PC, per ognuno dei quattro jar, Già verificato nella sessione cloud (13 novembre 2026)

### Community 156 - "Outcome"
Cohesion: 0.40
Nodes (5): Outcome, DONE, NO_CELL, NOT_WEARING, REFUSED

### Community 157 - "net.minecraft.world.phys.Vec3"
Cohesion: 0.07
Nodes (15): FrameEntry, RestingSpot, Where, BELOW, SAFE_SPOT, SPAWN, Why, BORDER (+7 more)

### Community 158 - "Milestone 3d — Il braccio in prima persona: piano di implementazione"
Cohesion: 0.50
Nodes (3): Milestone 3d — Il braccio in prima persona: piano di implementazione, Minori della 3c-2 lasciati aperti, Review Focus

### Community 159 - "esc"
Cohesion: 0.60
Nodes (5): comparisonSheet(), esc(), page(), textureSheet(), worldSheet()

### Community 160 - "tools"
Cohesion: 0.40
Nodes (4): Avvisi voluti: `log_allowlist.txt`, Dati per versione: `gen_data.py`, Texture placeholder: `gen_placeholders.py`, tools

### Community 166 - "HudLevelTest"
Cohesion: 0.38
Nodes (3): 5.19 Prove, HudLevelTest, ClientRulesPacketTest

### Community 167 - "screen_images"
Cohesion: 0.25
Nodes (5): at_rev(), screen_images(), shot(), suit_from_shot(), world_behind_screen()

## Knowledge Gaps
- **177 isolated node(s):** `LC_ALL`, `DISPLAY`, `BROKEN`, `CRITICAL`, `DAMAGED` (+172 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1320 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **35 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PieceSlot` connect `PieceSlot` to `Task 5: Pezzi, durabilità, stati visivi e ripartizione del danno`, `ExoframeGameTests.java`, `SuitHud.java`, `RedstoneExoframes.java`, `RepairKitGameTests`, `ModuleType`, `FrameState`, `net.minecraft.gametest.framework.GameTestHelper`, `ClientRenderHooksImpl.java`, `ExoframeGeometryTest.java`, `.mount`, `Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce`, `.use`, `compat.md`, `SuitView`, `org.junit.jupiter.api.Test`, `ExoframeGeometryTest`, `HudLayoutTest`, `ExoframeGeometryTest`, `HudLevelTest`, `net.minecraft.world.item.ItemStack`, `Task 1: I pulsanti: la tabella dei numeri, l'ordine dei controlli, la scelta, montare e smontare pezzi e cella (il 6 della 4a)`, `Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view``, `FrameRemoval`, `StationView`, `Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout``, `net.minecraft.client.gui.GuiGraphics`, `DamageKind`, `.canInstall`, `.borrowedFrameKeepsItsOwnerWhenPlacedAgain`, `SuitSummary`, `DamageRouterTest`, `FirstPersonArmTest`, `SuitRendererImpl.java`, `FrameStateAccess`, `RepairGameTests`, `.read`, `DamageGameTests`, `Ctx`, `ChargerGameTests.java`, `.give`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **What connects `LC_ALL`, `DISPLAY`, `BROKEN` to the rest of the system?**
  _177 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PieceSlot` be split into smaller, more focused modules?**
  _Cohesion score 0.050359712230215826 - nodes in this community are weakly interconnected._
- **Why does `FrameState` connect `FrameState` to `PieceSlot`, `ExoframeGameTests.java`, `SuitHud.java`, `.gameTests`, `RedstoneExoframes.java`, `.frameState`, `.leaveTestFrame`, `RepairKitGameTests`, `net.minecraft.server.level.ServerPlayer`, `net.minecraft.nbt.CompoundTag`, `ModuleType`, `net.minecraft.gametest.framework.GameTestHelper`, `FrameBuild`, `.mount`, `Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce`, `compat.md`, `FrameStateSavedDataTest`, `EnergyCell`, `org.junit.jupiter.api.Test`, `FrameStateSavedData`, `HudLevelTest`, `FrameStateAccessImpl`, `StationMenu`, `Task 4: La vista del telaio: `StationView`, il codec, i dati extra e `station_view``, `Task 1: Le regole pure: `HudLevel`, `HudModel`, `HudLayout``, `.wornFrameId`, `.canInstall`, `.borrowedFrameKeepsItsOwnerWhenPlacedAgain`, `SuitHud`, `SuitRendererImpl.java`, `FrameStateSavedData`, `FrameStateAccess`, `RepairGameTests`, `.read`, `.give`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Should `ExoframeGameTests.java` be split into smaller, more focused modules?**
  _Cohesion score 0.048450227441024014 - nodes in this community are weakly interconnected._
- **Why does `Schermata, HUD, vignetta e icona del kit (parte 4d)` connect `Model` to `GuiMapTest`, `HudLayoutTest`, `Sprite`, `exo.py`, `Canvas`, `StationLayoutTest`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `.gameTests` be split into smaller, more focused modules?**
  _Cohesion score 0.13045045045045045 - nodes in this community are weakly interconnected._