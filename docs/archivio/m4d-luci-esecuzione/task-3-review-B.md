# Task 3, review B: are the facts of the 4d checklist true (commands, labels, geometry, behaviours, numbers)

### Verdict

Issues: almost every fact checks out. That covers the commands and ids, the chat and log texts, the English labels and all but one Italian label. It also covers the nine-check table, the 24 runs, the eight preview comparisons, the four servers, the gates and README:99. Three steps tell the assistant to see something the game will not show, all Important:
- step 8: the two placed frames sit behind the player's own suit (B1);
- step 10: blindness does not make the suit and lamps vanish at the third-person distance (B2);
- step 11: in spectator mode the placed frames' lit lamps appear exactly where the suit was, against "niente luci … nessuna luce sospesa" (B8).

There are also five minor label or wording slips (B3-B7).

Scope and method:
- One pass over the diff `review-f3edbd2..2e310af-task3.diff`, the checklist at HEAD 2e310af (`docs/test-in-gioco/m4d-grafica.md`, 217 lines), and the run folders in `<scratchpad>/t3/`.
- Game sources from the Loom caches:
  - the client jars `~/.gradle/caches/fabric-loom/{1.20.1,1.21.1}/minecraft-client.jar` (their `en_us.json`, shaders);
  - the mojmap merged jars `minecraftMaven/net/minecraft/minecraft-merged/{1.20.1,1.21.1}-loom.mappings…jar`, read with `javap -c -p`;
  - the asset indexes `assets/indexes/1.20.1-5.json` and `1.21.1-17.json` and their objects (Italian language file, Programmer Art);
  - the Forge and NeoForge loader jars.
- Nothing in the checkout was changed except this report. No Gradle build, client, game test or server was run. I re-ran only read-only tools: `arm_measure.sh differenza`, ImageMagick `compare`, `check_log.py` on the copied server logs, and `javap`.
- Scratch files: `<scratchpad>/revB3/`.
- Numbers about the suit's size come from code and shots:
  - `SuitSize.HEIGHT_SCALE` 1.65 (`SuitSize.java:25`): eye height with the suit 1.62 × 1.65 = 2.67, `SuitSize.java:80-84`;
  - suit and placed-frame hitbox 0.8 × 2.97 (`ModEntities.java:17-26`);
  - model top ≈ 3.16 blocks above the feet, measured on `m4c-screenshot/1.21.1-neoforge-terza.png` (helmet top at y≈222 with camera distance 4 and pitch 15; the horizon at y≈190 checks the FOV-70 projection);
  - third-person silhouette 318 px wide at 960×540: `ok terza-persona: … riquadro=318x312+321+221` in all four `m3d-*.out`.

### Checks 1-7 (each with evidence)

#### 1. The mod's commands, ids, chat and log texts: hold

**Command tree** (`src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:140-168`):
- `debug wear nudo|rottame [stato 0..3] [primario] [secondario]|via`;
- `debug place nudo|rottame`;
- `debug energy [<re> ≥ 0]`;
- `debug reinforced <bool>`.

Every form the checklist uses parses: `wear rottame 0`, `wear rottame 3`, `wear nudo`, `wear via`, `place rottame`, `place nudo`, `energy 0`, `energy 10000`, and `/execute as <nome> run exoframe debug wear rottame 0`. The `debug` branch needs permission level 2 on the source (`:148-149`).

**What each command does:**
- **`wear`** (`DebugWear.java:82-96`):
  - all six pieces get the same condition (`ExoframeCommand.java:194-202`, so state 3 = all BROKEN);
  - the frame always gets a charged cell, `nudo` included. So step 5's `energy 0` works on the bare frame (`m4d-grafica.md:117`).
- **Lamps in states 2 and 3:**
  - `tools/art/paint.py:407` has `'dead_light': (None, None, 0.80, 0.45)`;
  - `:505-509` takes dead lamp, glass and cell texels out of the mask. About 55% are dead in state 3, some in state 2.
  - So "Nei pezzi critici e rotti alcune spie e parte del vetro della visiera sono spente" (`:16`) is true.
  - Step 4 (`:116`) matches `m4d-screenshot/1.21.1-neoforge-buio-fronte-rotto.png`, which I viewed: fragments of the three bars and one faint dot on the visor. VISOR_RECT gives chiari 0 for that shot (contesto table).
- **`place`** (`ExoframeCommand.java:421-446`):
  - it places at the ground below the feet with the player's yaw; `rottame` gets six pieces and a charged cell, `nudo` gets nothing;
  - `m4d_shots.sh:26-27` confirms the front faces the way the player faced;
  - so the twenty frames of point B (yaw 0) face south and show their backs to the pillar (`:74`, `:99`);
  - the frames of step 6 (yaw 180) face north, toward the viewer;
  - from (0,5, −60, −1,5), facing south, the bare frame at X 3,5 is on the viewer's left (`:118`).
- **`GlowLayer.render`** (`SuitRendererImpl.java:184-206`) always draws and never reads the energy or the cell. So "Sempre accese … a 0 RE" (`:15`, `:117`) is true.
- **Helmet vignette:** it is drawn only with `HudLevel.FULL`, that is a helmet that is present and not broken (`core/frame/HudLevel.java:34-41`, `client/SuitHud.java:170-173`). So "con il telaio nudo, senza elmo, la vignetta non c'è" (`:119`) is true.
- **Spectator:** the record is kept (`SuitTick.java:52-53`), so "`/gamemode creative`: la tuta torna" (`:139`) is true.

**Ids and texts:**
- `redstone_exoframes:station` is registered at `ModItems.java:64` and `ModBlocks.java:31`, with default stack size 64.
- Every quoted chat text equals `lang/it_it.json` and `en_us.json`:
  - `debug.place.scrap` "Hai piazzato un telaio di rottame" / "Placed a scrap exoframe";
  - `debug.place.bare`;
  - `debug.wear.scrap` "Indossi il telaio di rottame";
  - `debug.wear.bare`;
  - `debug.wear.removed` (the wearing case, which applies at `:142`);
  - `debug.energy.set` "Carica della cella portata a %s RE" / "Cell charge set to %s RE";
  - `block.redstone_exoframes.station` "Stazione di manutenzione" / "Maintenance Station".
- The log strings exist: `SuitDraw.java:85` ("Suit rendering failed") and `SuitRendererImpl.java:138` ("Suit geometry has no bones").

**Station placement** (`StationBlock.java:114-138`):
- the front is opposite the placer's facing;
- the side half is at `facing.getCounterClockWise()`. Placed facing south, that is the main half at the clicked spot and the side half at X−1, on the player's right (`:142`, `:153`, `:179`). `m4a_shots.sh:243-246` shows the same.

**Opening the station while wearing the suit** (step 12) is allowed:
- `StationBlock.onClick` (`:234-264`) refuses only the off hand, a spectator and a dead player;
- `StationFinder.find` (`:84-100`) filters by reach and `FramePermissions.canUse`;
- `StationMenu.stillValid` (`:400-417`) checks level, distance, alive, not spectator and the frame.
- None of them excludes a player who wears a frame.

#### 2. Vanilla commands, keys and chat texts on both versions: hold, except one English label (B4)

**Commands.** Every vanilla command in the checklist has valid syntax on 1.20.1 and 1.21.1:
- `time set noon|midnight`;
- `gamerule doDaylightCycle|doWeatherCycle|doMobSpawning false`;
- `difficulty peaceful`, `weather clear`, `kill @e[type=!minecraft:player]`;
- `effect give @s minecraft:blindness|darkness|invisibility 30`, `effect clear @s`;
- `gamemode creative|survival|adventure|spectator`;
- `tp <targets> x y z yaw pitch`;
- `fill … hollow|outline|minecraft:air|minecraft:water`;
- `give @s redstone_exoframes:station 20`;
- `item replace entity @s weapon.mainhand with minecraft:air|minecraft:filled_map`.

The literals are in both merged jars (javap):
- `FillCommand`: hollow, outline;
- `TimeCommand`: noon, midnight;
- `ItemCommands`: replace, entity, slot, with;
- `EffectCommands`: give, clear, seconds;
- `TeleportCommand`: location, rotation;
- `GameRules`: doDaylightCycle, doWeatherCycle, doMobSpawning;
- `MobEffects`: DARKNESS, BLINDNESS and INVISIBILITY on both versions.

`outline` keeps the inside of the box and `hollow` empties it; both are used correctly.

**F3+T chat line.** Its keys are `debug.prefix` + `debug.reload_resourcepacks.message`. In English it reads "[Debug]:" "Reloaded resource packs" in both jars. In Italian it reads "[Diagnostica]:" "Pacchetti di risorse ricaricati" (`:125`). Both are right.

**F3 lines** (`:100`, `:103`). The fps line is `%d fps T: %s%s%s%s B: %d%s` in `Minecraft` (javap: 1.20.1 offset 931, 1.21.1 offset 904). The other two are `XYZ: %.3f / %.5f / %.3f` and `Facing: %s (%s) (%.1f / %.1f)` in `DebugScreenOverlay`. All are hard-coded English, so "sempre in inglese" is right.

**Third-person camera.** `Camera.setup` calls `getMaxZoom(4.0)`; on 1.21.1 it is multiplied by `LivingEntity.getScale()`. The suit changes the dimensions, not the scale attribute (`SuitSize.java:68-84`), so the camera stays 4 blocks back. This feeds B1 and B2.

**World and LAN screens** (javap):
- `CreateWorldScreen$GameTab` uses `selectWorld.allowCommands` ("Allow Cheats") on 1.20.1 and `selectWorld.allowCommands.new` ("Allow Commands") on 1.21.1. That matches `:73` and `:104`.
- `ShareToLanScreen` has the same split, but `:187` gives only "Allow Cheats" (B4).

#### 3. Menu paths and labels: hold, except "Dettagliata" (B3)

**English labels:** they all equal both `en_us.json` files:
- Options... / Video Settings... / Graphics / Fancy / Fabulous! / Brightness / Default;
- GUI Scale / Render Distance / Max Framerate / Unlimited / VSync / OFF / FOV / Normal / Fullscreen;
- Skin Customization... / Main Hand / Right / Done / Back to Game / Save and Quit to Title / Quit Game;
- Singleplayer / Create New World / Game Mode / Creative / World Type / Superflat / Generate Structures;
- Resource Packs... / Programmer Art / Open to LAN / Start LAN World / Multiplayer.

**Which Italian file the game uses:**
- The object `assets/objects/9a/9a07b41ffeda89590e902b023c1f9dc0ceceed84` is `minecraft/lang/it_it.json` in both indexes (5 for 1.20.1, 17 for 1.21.1).
- All 144 language files are identical between the two indexes, while non-language assets differ (Programmer Art: `1480c062…` vs `d19a3a30…`).
- Each index's sha1 equals the `assetIndex.sha1` in Loom's version JSON (`843dbe15…`, `4fd1f3ee…`).
- `mojang_versions_manifest.json` lists both versions with `time` 2026-12-03.
- The file contains 2025-2026 keys (`entity.minecraft.copper_golem`, `options.graphicsApi.vulkan`).
- So Mojang republishes the old versions with today's translations, and a launcher that installs or refreshes 1.20.1 or 1.21.1 gets this file. `docs/memoria/come-si-fa.md:160-163` names it as the source of Italian labels.

**Checklist labels against that file:** these all match:
- Opzioni..., Grafica..., Luminosità / Predefinita, Scala / Automatica, Visibilità / "%s chunk";
- Limite frequenza, Sincronismo verticale with Sì/No, Campo visivo / Normale, Schermo intero, Aspetto..., Mano principale: Destra / Sinistra;
- Fatto, Riprendi la partita, Salva ed esci dal mondo, Esci dal gioco, Giocatore singolo, Crea un nuovo mondo;
- the Gioco and Mondo tabs, Modalità: Creativa, Comandi: Sì, Tipo: Piatto, Strutture: No;
- Pacchetti di risorse..., Arte del programmatore, Rete locale..., Apri il mondo in rete locale, Multigiocatore.

**The report's concern 3** ("Limite frequenza", "Sincronismo verticale", "Visibilità", "Campo visivo: Normale", "Arte del programmatore") is resolved: all five are right. The one wrong label is "Dettagliata", which appears nowhere in the file: Fancy = "Sofisticata", Fabulous = "Favolosa!" (B3).

**The Brightness caption.** `Options` references `options.gamma.default` in both jars, so the slider at 50% reads "Luminosità: Predefinita". That matches `:72` and `:115`.

**m4c-hud.md:11:** "Opzioni... → Grafica... → Scala, … GUI Scale: 1, 3, 4 e automatica" is right (`options.video` "Grafica...", `options.guiScale` "Scala", `options.guiScale.auto` "Automatica").

#### 4. Geometry: holds, except steps 8 and 11 (B1, B8) and one pitch (B5)

- **Dark room** (steps 3 and 11, `:115`, `:137`): `/fill -6 -61 -6 6 -54 6 minecraft:stone hollow` leaves a closed interior of X/Z −5..5 and Y −60..−55. The 2.97-block suit fits. It is the same command as `m4d_shots.sh:155`. Steps 6 and 9 equal `m4d_shots.sh:164` and `:168-169`.
- **Step 15's room** around (40,5 −60 40,5) is the same shape. Its front camera lands at Z 44,5 inside the room with no frame there, so the report's reason for a new room holds.
- **Point B, the pillar** (`:99`):
  - `/fill 0 -60 -12 0 -51 -12` makes 10 blocks; the player stands at −50 with no suit in `telai-4d`, so the eye is at −48,38;
  - the rows are 12, 16, 20 and 24 blocks away;
  - with the frame top at −56,84 and the cell spanning about −59,04..−57,80 (from the m4c `terza` shot), the cells of rows 1-3 pass over the helmet of the row in front (row 3's cell bottom clears row 2's helmet by 0,15);
  - row 4's cells are about three-quarters visible: their bottom quarter sits behind row 3's helmets;
  - all twenty are inside FOV 70 at 16:9 (outermost horizontal NDC ≈ 0,5);
  - so the report's "each row's cells stay visible above the row in front" holds, with that nuance for row 4. Counting twenty lit cells in step 13 is possible.
- **Step 12** (`:142`):
  - after `wear via` the eye is at 1,62;
  - `/tp @s 0.5 -60 10.5 0 55` puts the crosshair on the grass at Z 11,63, so the main half goes to (0, −60, 11) and the side half to (−1, −60, 11), as in m4a;
  - `/tp @s 0.5 -59 11.5` stands on the main half, and `place rottame` there works (m4a: feet at 0,5 −59 1,5);
  - after the suit goes back on, pitch 30 aims at the frame (B5).
- **Step 14, the chunk border** (`:179`):
  - the station's main half goes to (96, −60, 81) and the side half to (95, −60, 81);
  - 96 = 6 × 16, so the border runs between the halves.
- **Step 14, the twenty stations** (`:153-178`):
  - main halves at X 92..108 in steps of 4, side halves at X−1, which leaves two-block gaps;
  - rows at Z 100, 104, 108 and 112;
  - the column at (100, −60..−51, 88) and the eye at −48,38 put all stations 11,5-24,5 blocks away and in view.
- **Step 14, the dark box** (`:180`): `/fill 91 -61 76 100 -55 86 minecraft:stone outline` has an interior of X 92..99, Y −60..−56, Z 77..85. It holds the player (95,5, 78,5) and the station; the twenty stations and the column are outside.
- **Step 10, the tank** (`:130`):
  - glass hollow over X 20..34, Y −61..−55, Z −7..7, with water over X 21..33, Y −60..−56, Z −6..6;
  - with the suit the eye is at −57,33, under the surface at −55,0;
  - the camera 4 blocks back (Z −3,5) is still inside the tank;
  - at the render-distance edge the frames are 11 blocks ahead, as the step says.
- **Step 16:** the second player is 3 blocks ahead, facing the host, then turned around. Both suits fit.
- **Step 8: wrong.** In third person the Rottame frame is hidden behind the player's suit and the bare frame mostly is (B1).
- **Step 11: wrong in the spectator part.**
  - `/tp @s 0.5 -60 0.5 0 0` and F5 put the camera 4 blocks behind (Z −3,5; the wall at −5 does not clip it).
  - The Rottame frame at (0,5, −60, 4,5) is on the camera axis 8 blocks away. It faces north, so its lit visor (about eye height) and chest bars are turned toward the camera. The bare frame is 3 blocks to the side.
  - While the suit is drawn, it covers both frames. Once the player is a spectator the suit is gone and the frames' lamps show at screen centre in the dark room (B8).

#### 5. Game behaviours: hold, except blindness (B2)

- **Spectator** (`:139`). `LivingEntityRenderer.render` skips the layer loop when `isSpectator` (javap: 1.20.1 at offsets 542-601, 1.21.1 at 567-626). `PlayerRenderer.setModelProperties` calls `setAllVisible(false)` and then shows head and hat, on both versions. `SuitLayer` is a `RenderLayer` (`client/SuitLayer.java:28-51`), so it is not drawn for a spectator. True for the suit; the scene of step 11 is wrong (B8).
- **Invisible player** (`:138`). The body's render type comes from `isBodyVisible` and `isInvisibleTo`, but the layers still run for an invisible entity. `SuitLayer` has no invisibility check, so the suit stays on like vanilla armour. True.
- **Inventory preview at full light** (`:14`, `:144`).
  - `InventoryScreen` has `ldc 15728880` on both versions;
  - on 1.21.1 there are `GuiGraphics.enableScissor` and `disableScissor`, so the preview is clipped, as `:144` says;
  - on 1.20.1 there is no scissor (B6).
  - The station preview draws with `LightTexture.FULL_BRIGHT` (`client/SuitPreview.java:75`). True.
- **Darkness dims the full light** (`:133`). `LightTexture.updateLightTexture` subtracts the darkness scale inside the 16×16 loop: javap 1.20.1, `Vector3f.add(-i,-i,-i)` at 582-595, inside the loops at 247-781. So the (15,15) entry darkens too. The armour shader multiplies by `texelFetch(Sampler2, UV2/16)` (`rendertype_armor_cutout_no_cull.vsh:31-32`). True.
- **Face shading** (`:18`). The same vertex shader applies `minecraft_mix_light` per face, on both versions. True.
- **Blindness fog** (`:131-132`).
  - `FogRenderer$BlindnessFogFunction` sets the end to 5,0 (after 20 ticks) and the start to 0,25 × end = 1,25, on both versions;
  - `fog.glsl` uses `smoothstep(start, end, d)`;
  - `rendertype_armor_cutout_no_cull.fsh:24-25` applies `linear_fog`;
  - so lamps and suit fog by the same factor at the same spot, as designed. They do not vanish at the third-person distance (B2).
- **Vanilla vignette only with Fancy and Fabulous** (`:63`, `:115`). `Gui.render` calls `useFancyGraphics()` and then `renderVignette`, on both versions. True.
- **Programmer Art** (`:125`). The pack objects `1480c062…` (index 5) and `d19a3a30…` (index 17) hold only `assets/minecraft/` (1008 and 1001 entries), so they cannot repaint the suit. True.
- **latest.log restarts at every launch** (`:106`).
  - `fmlloader-1.20.1-47.4.29.jar` and NeoForge `loader-4.0.45.jar` `log4j2.xml`: `RollingRandomAccessFile fileName="logs/latest.log"` with `OnStartupTriggeringPolicy`. True for Forge and NeoForge.
  - Fabric uses the launcher's log config: ⚠️.
- **Forge and NeoForge.** The same javap checks on the patched mapped jars (`forge-1.20.1-47.4.29-minecraft-merged…jar`, `neoforge-21.1.266-minecraft-merged…jar`) give the same results, inside their `RenderLivingEvent` hooks:
  - `LivingEntityRenderer.render` skips the layers for a spectator (Forge offsets 595-654, NeoForge 627-686);
  - `InventoryScreen` uses 15728880, and NeoForge has `enableScissor`;
  - `Camera.setup` uses `getMaxZoom(4.0)`, with `getScale()` on NeoForge;
  - `BlindnessFogFunction` uses 5.0f and 0.25f.
- **Entity tracking.** It is capped by the view distance: javap of `ChunkMap$TrackedEntity.updatePlayer` (1.20.1) shows `Math.min(getEffectiveRange(), viewDistance * 16)`, and `setViewDistance` clamps to 2..32. So at render distance 2 the frames leave the client beyond about 32 blocks, where the fog ends (B2's last point).

#### 6. "Già verificato": every number and claim holds

- **Nine-check table** (`:38-48`):
  - checks against `tools/client/README.md:203-211`, the `m4d_shots.sh:123-138` header, and `task-2-report.md:104,108`;
  - the numbers: 2771 / 2771 / 209 / 160; ossa 30, 0 and 446-451 (450/451/449/446); prima 32 in the HUD; ricarica one line, 2771 and 30; telaio 72; notte 2745 on both 1.21.1 and 2756 on both 1.20.1. All equal.
  - "fallisce sette controlli su nove: passano solo giorno e prima" (`:50`) equals README:213 (`controlli falliti: luci fronte stati ossa ricarica telaio notte`).
- **24 runs** (`:52`):
  - all 24 `.out` files end with the summary and `exit=0`;
  - the `m3a` summary shows 8 `OK` lines on each of the four;
  - `ok` counts: m3d 14, m4a 8, m4c 17 on each of the four, with 0 `KO`, `FAIL` or `ERRORE`;
  - spot-checks: `m3d-f20.out` (controllo 18075, dipinto 39962, criteri 8.77, nudo 7.72, mappa 23086/28977, terza-persona 318x312, inventario 170x202, telaio-piazzato 100 %, specchio offsets 0) and `m4c-n21.out` (gruppo 12320/2940, sagoma 992/408, barra-bassa 2064, scorta 312, solo-barra 9380, vignetta 3916/3916/326/1961 = 10119, riavvio 0 and 12320);
  - `m4a` rotazione 24245/24503 is README:161's "fondo dell'anteprima della 4d" value;
  - `m4c-f20` vignetta 10121 = 3916+3916+328+1961, a consistent sum.
- **Eight preview comparisons** (`:52`). I re-ran them myself with `bash tools/client/arm_measure.sh differenza <t3>/m4a-{n21,f20}/<scatto>.png docs/test-in-gioco/m4a-screenshot/<v>-<scatto>.png 184x232+596+74`. All eight give `pixel=0 riquadro=0x0+0+0`. `compare -metric AE` on whole shots (stazione-aperta and rinforzato, both variants) gives 0. So the preview is identical to the pixel.
- **Four servers** (`:52`):
  - `Done (` and `Stopping server` are in all four `server-<v>/latest.log`;
  - `python3 -I tools/check_log.py client --variant <v> <t3>/server-<v>/latest.log` prints nothing and exits 0 on all four;
  - the only line naming the mod's entity is vanilla's allowlisted `No data fixer registered for exoframe` on the two Fabric servers (`tools/log_allowlist.txt:50-53`).
- **Gates** (`gate-*.out`): BUILD SUCCESSFUL; JUnit 411 × 4; OK sources, jars, data, art, arm_measure and passi; four `OK <v>: 256 test obbligatori`.
- **GlowMaskTest** (`:32`): four tests (`GlowMaskTest.java:37,43,55,72`), as described.
- **Reference shots:** all twelve in `m4d-screenshot/` exist, plus `m4c-screenshot/*-terza.png` (`:114`) and `m4a-screenshot/*-stazione-colori-suoi.png` (`:143`). I viewed six:
  - n21 `buio-retro`, `buio-fronte`, `buio-fronte-rotto`, `buio-fronte-nudo` and `notte-retro`;
  - f20 `buio-telaio`;
  - m4c n21 `terza` and m4a n21 `stazione-colori-suoi`.
  - Each shows what its step says: the cell behind its bars with two small top lamps; three bars at the viewer's right and the dark-green visor with lighter dots; bar fragments with the visor almost dark; frame lamps on the head top, the shoulders and the forearms with no visor; the frame at 6 blocks with visor and bars lit, the crosshair and two vignette glints; the station preview from the front.
- **Reference-shot options** (`:63`). `client_shot.sh:383-399` writes `graphicsMode:1` (fancy), `renderDistance:4`, `fov:0.0` (70) and `guiScale:2`, with no gamma (the default). Right, except the word "Dettagliata" (B3).

#### 7. README:99: holds; no check depends on README's 7,04-7,22

- **The four runs.** The `rcon.log` endpoints of the 5000 RE sprint from Z −5,5:
  - m3c-n21: −14.754111 (9,25);
  - m3c-f20: −14.884345 (9,38);
  - m3c-fa20: −14.645821 (9,15);
  - m3c-fa21: −14.884345 (9,38).
  - So "misurati 9,15-9,38" is right.
  - At 999 RE the four runs give 7,04 / 7,12 / 7,22 / 7,12, inside README's 7,04-7,22.
- **The older run.** The pre-layer `scratchpad/fix1/1.21.1-fabric/m3c/rcon.log` (line 208) has −12.802027, that is 7,30.
- **The script.** `tools/client/m3c_shots.sh:100-103` checks only `at 0.5 -60 -5.5 8.2`, `beyond … 6` (999 RE) and `beyond … 8.6` (5000 RE), so 7,30 passes. Nothing reads README's measured ranges. README:98's "7,04-7,22" is only stale documentation from that one older run; no check depends on it and it is outside this task's change.

### Issues

#### Critical

None.

#### Important

**B1 (Important), `docs/test-in-gioco/m4d-grafica.md:125` (step 8): in third person the two placed frames are behind the player's own suit, so their lamps cannot be checked after the reloads.**

What the step says:
- `/tp @s 0.5 -60 -1.5 0 8` and F5 should show "in primo piano la schiena della tuta, … e oltre, nel buio, i due telai piazzati con le loro luci accese";
- after F3+T "le luci della tuta e dei due telai sono accese come prima", and after each pack change "la tuta e i telai sono come prima".

Why that is wrong:
- The wall at Z −5 clips the camera to about 3,4 blocks behind the eye: about (0,5, −56,85, −4,9), looking 8° down.
- The Rottame frame stands at (0,5, −60, 4,5), on the same axis and 9,4 blocks from the camera.
- The player's suit is about 3,2 blocks tall (model top at about −56,84) and its silhouette is 318 px wide at 4 blocks.
- The line from the camera to the frame's chest bars (about −58,33) crosses the player's plane at −57,3; to its visor (about −57,32) at −57,0; to its top at −56,82. All three are inside the player's helmet or upper back. The frame is fully hidden.
- The bare frame at X 3,5 is 3 blocks to the side, about 18°. That is inside the suit's shoulder pads (about ±1,5 blocks at the player, about 25°, at the same screen height). At most its top lamp peeks out.
- A real shot confirms it. In Task 2's run `scratchpad/m4d-n21-j9IP/back.png`, the final `client_shot.sh` view from behind, the player stands at (0,5, −60, −3,5) with the suit on, and the frame placed at (0,5, −60, 4,5) is on the same axis 8 blocks beyond. In that shot the frame is not visible at all: the suit's back covers the middle of the screen.

Failure scenario: an assistant following the letter cannot see the frames before or after the reloads. They report the frames missing or their lamps unverifiable, or they mark step 8 "non OK". The design's Review Focus 3 ("con la tuta addosso e un telaio piazzato: le luci restano accese") then goes untested on the PC.

Fix: check the frames in first person. After each of the three reloads:
- F5 for the suit from behind, as now;
- then F5 twice more to first person, where the two frames stand 6 blocks ahead as in step 6 (that view is in `m4d-screenshot/<v>-buio-telaio.png`);
- reword "e oltre … i due telai" accordingly.

Alternatively, drop the claim that the frames show in the third-person view.

**B2 (Important), `docs/test-in-gioco/m4d-grafica.md:131-132` (step 10, blindness in and out of the water): at the third-person distance the suit and its lamps do not "sparire"; the lamps stay a visible dim red.**

What the step says: "tutto sparisce in una nebbia nera, e le luci spariscono con la tuta: nessuna luce resta sospesa dove la tuta non si vede più", and out of the water "tuta e luci spariscono insieme nella nebbia".

What the game does:
- Blindness fog is start 1,25 and end 5 blocks (`FogRenderer$BlindnessFogFunction`, javap 5.0f and 0.25f, both versions), with smoothstep (`shaders/include/fog.glsl`).
- The third-person camera is 4 blocks back (`Camera.setup`, `getMaxZoom(4.0)`), so the cell is about 3,6 blocks away.
- Smoothstep((3,6 − 1,25) / 3,75) ≈ 0,7: about 30% of each colour survives. The lamps and the suit get the same factor (`rendertype_armor_cutout_no_cull.fsh:24-25`), which is the intended behaviour.
- The lamps start at full light and the suit at night light. Underwater the night light is weaker still (sky light under 3-4 water blocks).
- What appears on screen is a dim red cell and lamps in a black scene, around a suit body that is nearly black.

Failure scenario: an assistant following the letter sees that "tutto sparisce" did not happen, and that red lamps remain where the suit can barely be seen. They report "luci sospese" or "non OK" for a behaviour that is correct.

The render-distance part (`:134`) has a milder form of the same issue. At night the dark frame body blends into the dark fog a moment before the bright lamps (28-32 blocks at 2 chunks). The frame is untracked beyond about 32 blocks (`clientTrackingRange(10)` capped at `viewDistance * 16`, check 5). So a red dot may be the last thing seen.

Fix:
- Describe what should be seen. With blindness, in third person, the suit and its lamps darken together toward black, but the suit is closer than the fog's end, so both stay faintly visible and the lamps stay a dim red on the suit. What is wrong is a lamp as bright as without the effect, or a lamp away from the suit, or a hole.
- Add a clean vanishing test. In first person, with blindness, face the two placed frames from 6 or more blocks (beyond the 5-block fog end). Frames and lamps must be completely invisible: no red or green dot.
- At the render-distance edge: the lamps may outlast the frame body by a moment; what is wrong is a lamp that stays once the frame is fully gone.

**B8 (Important), `docs/test-in-gioco/m4d-grafica.md:137-139` (step 11, spectator): the placed frames' lit lamps appear right where the suit was.**

What the step says:
- `/tp @s 0.5 -60 0.5 0 0`, the stone room again "attorno a te e ai due telai", and F5 from behind;
- then `/gamemode spectator`: "niente tuta e niente luci, e nessuna luce sospesa nel punto dove stava la tuta".

What the game shows:
- The camera is 4 blocks behind the eye, at Z −3,5, unclipped (the wall is at −5).
- The Rottame frame placed in step 6 is at (0,5, −60, 4,5), on the same axis 8 blocks from the camera. It faces north, toward the camera: `/tp … 180 0` before `place`, and `place` keeps the player's yaw (`ExoframeCommand.java:436-438`).
- Its lamps are lit always (`GlowLayer`): the visor at about eye height, at screen centre, and the three bars about 7° lower.
- The bare frame's lamps are 3 blocks to the left (about 20°).
- While the suit is drawn it hides both frames: the same occlusion as B1, and the m4d `back.png` above.
- In spectator mode the vanilla renderer draws no layers (check 5), so the suit is gone and those lamps appear exactly "nel punto dove stava la tuta". The frames' bodies are near-black at light 0, so the lamps look like floating lights.

Failure scenario: an assistant following the letter sees red bars and a green visor at screen centre and reports "luci sospese" for the spectator. That is a false failure on a PC check the design leaves to this checklist (§17, spectator).

Fix: either of these.
- Do step 11 facing north, as step 9 does: after the `/fill`, `/tp @s 0.5 -60 -1.5 180 0`. The camera behind is then at Z 2,5, inside the room, and the frames at Z 4,5 stay behind it. Do not use `/tp @s 0.5 -60 0.5 180 0`: that puts the camera at Z 4,5, inside the Rottame frame.
- Or tell the assistant that the two placed frames beyond the suit show their own lit lamps once the suit is gone, and that only a light where the suit stood, nearer than the frames, counts.

#### Minor

**B3 (Minor), `docs/test-in-gioco/m4d-grafica.md:63`, `:103`, `:115`: "Dettagliata" is not the game's Italian label for Fancy.**

The game's `it_it.json` has `options.graphics.fancy` = "Sofisticata" (and `fabulous` = "Favolosa!"). "Dettagliata" occurs nowhere in the file. That file is the one both asset indexes reference today and the one `docs/memoria/come-si-fa.md:160-163` names (check 3).

Scenario: in point E the assistant is told the shots are with "Dettagliata". On an Italian game they read "Grafica: Sofisticata" and may record that the setting differs from the reference shots. The English "Fancy" next to it limits the damage.

Fix: "Sofisticata" (Fancy) in the three places. The earlier checklists that say "Dettagliata" (for example `m3a-vedere-il-telaio.md:76`) are outside this task.

**B4 (Minor), `docs/test-in-gioco/m4d-grafica.md:187` (step 16): on 1.21.1 the LAN screen says "Allow Commands", not "Allow Cheats".**

`ShareToLanScreen` uses `selectWorld.allowCommands.new` ("Allow Commands") on 1.21.1 and `selectWorld.allowCommands` ("Allow Cheats") on 1.20.1 (javap). Points B and F (`:73`, `:104`) already give both; step 16 gives only "Allow Cheats". The step runs "su una variante qualunque", so an English 1.21.1 game will not show the quoted label. The Italian "Comandi: Sì" is right on both.

Fix: "(Open to LAN → Allow Cheats: ON, su 1.21.1 Allow Commands: ON → Start LAN World)".

**B5 (Minor), `docs/test-in-gioco/m4d-grafica.md:142-143` (step 12): with the suit back on, `/tp @s 0.5 -60 9.5 0 30` aims at the frame, not at the station's front.**

The `/tp` comes before `/exoframe debug wear rottame 0`, which raises the eye to 2,67 (−57,33). At pitch 30 from Z 9,5 the ray passes Z 11,0 (the station's front) at −58,20, above the station's top at −59. It then reaches the frame's hitbox (0,8 × 2,97, from Z 11,1) at −58,25. A right-click there with an empty hand tries to enter the frame and shows "Sei già dentro un telaio" (`FrameEntry.java` `ALREADY_INSIDE`, `it_it.json`) instead of opening the station. "guarda il fronte della stazione, sotto il telaio" saves an attentive assistant, but the `/tp` suggests the crosshair is already there.

Fix: pitch 55 after the suit is on. From −57,33 the ray then hits the front at −59,47, inside −60..−59, without crossing the frame. Or say "porta il mirino sul fronte della stazione, sotto il telaio (un clic sul telaio dice 'Sei già dentro un telaio')".

**B6 (Minor), `docs/test-in-gioco/m4d-grafica.md:144` (step 12, inventory): only the 1.21.1 behaviour is described.**

On 1.20.1 `InventoryScreen` has no scissor (javap; 1.21.1 has `enableScissor`). The 1,65× suit therefore spills out of the preview frame: m3d `inventario` box 170x202 on 1.20.1 against 98x140 on 1.21.1. At GUI scales 3 and 4 the spill is larger. An assistant on 1.20.1 looking for "nessun bordo spostato" may report it.

Fix: as `m3d-braccio.md:80` does, "su 1.20.1 la tuta, più grande del giocatore, esce dal riquadro dell'anteprima; su 1.21.1 il gioco la taglia: non è un errore".

**B7 (Minor), `docs/test-in-gioco/m4d-grafica.md:130` (step 10): "le prime tre in terza persona da dietro" should be four.**

Four scenes come before the "F5 due volte (la prima persona)" at `:134`: the tank, blindness in the water, blindness out of it, and Darkness. All four are in third person. Read literally, the Darkness scene seems to be in first person.

Fix: "le prime quattro".

### ⚠️ Cannot verify

- **The Italian file on the owner's PC.** Everything in check 3 assumes the launcher fetched the current Mojang index. Today Mojang republishes 1.20.1 and 1.21.1 with the same `it_it.json`; a launcher that never refreshed could hold an older file.
- **How things look on a real monitor and GPU.** B2's risk of a false failure depends on how visible a suit at about 30% of night brightness is next to a dim red cell. The numbers come from the shaders, the fog constants and the reference shots, not from a run.
- **B1 and B8's exact silhouette.** The extent comes from shots and pixel geometry, not from the model's bones. For the Rottame frame (same axis as the camera, behind the helmet) the result is robust, and the Task 2 `back.png` supports it; for the bare frame it is approximate (mostly hidden, top lamp borderline).
- **Fabric's latest.log rotation.** It comes from the launcher's log4j file, which is not in the caches. The Forge and NeoForge configs are verified.
- **Fabric and loader hooks.** Fabric runs the vanilla code checked above. The Forge and NeoForge patched classes were checked (check 5); only third-party handlers of their render events could change them.
- **Mods and shader packs.** The graphics mods of step 15 (ImmediatelyFast's 1.20.1 and 1.21.1 builds) and shader packs: outside the cloud, as the checklist says.

### Assessment

**Task quality:** Needs fixes

What is right: the commands, ids, chat and log texts, every English label and every Italian label but one, the station and chunk-border geometry, the pillar view, the "Già verificato" numbers, the 24 runs, the preview equal to the pixel, the four servers, the gates and README:99. They are accurate and backed by the evidence, and the report's concern 3 resolves in the checklist's favour except for "Dettagliata".

What needs fixing: three steps promise views that the game will not give. B1 and B8 share a root, the big suit with the two frames of step 6 on its camera axis; B2 comes from the 5-block blindness fog against the 4-block third-person camera:
- in step 8 the frames are behind the player's suit (B1);
- in step 10 blindness at third-person range dims the suit and lamps but does not hide them (B2);
- in step 11 the spectator view uncovers the frames' lamps exactly where the suit stood (B8).

Each can make the assistant on the PC report a false "non OK" on steps that cover the design's Review Focus 3 and 4 and §17's spectator check. Each is a one- or two-sentence fix. B3-B7 are label and wording polish.
