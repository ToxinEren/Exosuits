# Final review: part 4d luci, branch m4-stazione, 3133512..70f7104

Scope: 3133512..70f7104. During the review the branch gained a59f764, which touches only `docs/memoria/LEGGIMI.md` and is outside the scope.

Reviewer: final whole-branch reviewer, read-only. I read the package once (1506 lines, one pass in six chunks), the design §16-§17, the plan as amended, and every "Ruling" and "minor (deferred)" line of the ledger. Then I read other files only to check a named risk. The working tree was clean before and after (`git status --short` empty). I ran no Gradle, client, game test or server.

**What I verified myself:**
- The GeckoLib 4.8.4 (Forge) and 4.9.3 (NeoForge) sources: `defaultRender`, `reRender`, `preRender`, `actuallyRender`, `renderRecursively`, `DyeableGeoArmorRenderer`, `GeoRenderLayer`, `GeoRenderLayersContainer`.
- In Fabric 4.8.4 I checked only `doPostRenderCleanup`: it clears the fields, while Forge's has them commented out. `draw()`'s `finally` covers both. I did not compare the rest of the Fabric source line by line.
- javap of `MultiBufferSource$BufferSource.getBuffer` on 1.20.1 Forge and 1.21.1 NeoForge, of `OutlineBufferSource` on both (it `implements MultiBufferSource`), and of the layer loop of `LivingEntityRenderer` on 1.21.1 (guarded only by `isSpectator`).
- `luci` and `chiari` re-measured on all 12 reference shots: identical to the README and the checklist. The 12 PNGs are 960x540 with only IHDR/IDAT/IEND.
- `bash tools/check_sources.sh` gives `OK sources`. `arm_measure.sh --selftest` gives `OK arm_measure`, run from a temp dir. `git diff --check 3133512 70f7104` is clean, and `bash -n` passes on both scripts. Step 8's two greps give the expected result.
- The game's language files: `it_it.json` from the asset index, `en_us.json` from the 1.20.1 and 1.21.1 client jars, and the string table of the 1.21.1 LAN screen class.
- `.github/workflows/build.yml`.

**Taken from the task reports and reviews, not redone:**
- the four-variant m4d runs and the 24 earlier sequences;
- the 8 preview comparisons and the dedicated servers;
- the ImmediatelyFast source reading;
- the 1.20.1 `BufferBuilder` behaviour after `end()` (Task 2 review B).

## Strengths

- **The layer is small, exact and design-faithful.**
  - `GlowLayer` (`SuitRendererImpl.java:179-207`) is the second spike of §16.
  - Render type and colour come from the renderer (`:191-192`), so the two passes stay in lockstep.
  - The only version difference is the colour arguments of `reRender` (`:193-200`).
  - `endBatch` runs only on a real `BufferSource` (`:203-205`); the null guard is documented as a guard.
  - The "last layer" rule is in the constructor comment (`:75`) and in the Javadoc.
  - I followed the draw through both GeckoLib versions:
    - `reRender` re-runs `preRender`, so `applyBoneVisibilityBySlot` applies with the same `view`/`arm`, which `draw()` clears only in `finally`;
    - `DyeableGeoArmorRenderer.renderCubesOfBone` tints `_p1`/`_p2` lit texels exactly as in the suit pass;
    - baby scaling is skipped on re-render, so the two passes use bit-identical matrices;
    - the vanilla flush order holds on both versions (javap).
  - Nothing else in the mod changed: no mixin, no config, no new seam.
- **The real-client checks are well designed.** Seven of nine fail without the layer, shown on the spike copy and on `main` in the real client. By my reasoning on the measures, not by runs (only "no layer" was run), they also catch the plausible wrong builds:
  - wrong light: `luci`, `notte`;
  - a missing or unreadable mask (the checkerboard is not lamp red, and it lights the visor box of the bare frame): `luci`, `ossa`;
  - a render type without the armour view offset (the lamps fall behind the suit): `luci`, `fronte`;
  - a hidden-bone leak in third person: `ossa`, `stati`;
  - lamps lost after F3+T: `ricarica`.

  Each threshold sits beside its measured value and its box, and every number reproduces.
- **The documentation is thorough and mostly exact.**
  - compat.md's "Passata delle luci" and "Limiti" carry all of decision 1 and all eight limits of decision 6.
  - The client README matches the script line by line.
  - The checklist covers what the cloud cannot: production jars, an FPS baseline against old jars (P11), fog and effects, invisibility and spectator, GUI scales, graphics mods, a second player.
  - After three fix rounds, its log rule works for the PC's Fabric log format.
- **Source rules hold:** comments cite only the design, there are no forbidden names, and `GlowMaskTest` stays out of `compat.impl` and `net.minecraft.client`.

## Design alignment (§16)

| Decision | In code | In docs and checklist | Note |
|---|---|---|---|
| 1. The second spike's layer, `reRender` with mask and `FULL_BRIGHT` | `SuitRendererImpl.java:179-207` | compat.md:200; class and `GlowLayer` Javadoc | ok |
| 1. Type and colour from the renderer | `:191-192` | compat.md:200, :211 | ok |
| 1. One version difference (colour arguments) | `:193-200` | compat.md:211-212 and the table row at :330 | ok |
| 1. `endBatch` only on a `BufferSource` | `:203-205` | compat.md:200 | ok; the glowing outline path is unexercised (F2) |
| 1. Last layer | `:75-76`, Javadoc | compat.md:200 | holds for the mod's layers; third-party GeckoLib layers come later (deferred L91) |
| 1. No `AutoGlowing*`, now or later | grep: only the Javadoc and one compat.md sentence (ruling P1) | tools/art/README.md:37-40 | ok |
| 2. Mask unchanged; JUnit on colours and alpha | no `tools/art` change; `GlowMaskTest` | Q12 in the checklist §6 | ok |
| 3. Always lit (Q13) | no condition in `GlowLayer` | checklist steps 5-6, §6 | ok |
| 4. Every draw; forearm lamp asked | one renderer for every draw | checklist :14, step 7 | ok; see the draw table |
| 5. Removal rule, never applied in the cloud | nothing removed (P10) | design | ok |
| 6. Eight limits in compat.md and the checklist | n/a | compat.md:201-209 has all eight. Checklist: :17-18 (shading, glass), step 10 (Darkness), :65 and step 15 (shaders), step 15 (reordering mods), :20 (resource pack), point B and step 13 (cost), :28 (stands, icons), :14 and step 7 (forearm) | ok |
| 7. `m4d_shots.sh`, six sequences, reference shots, checklist path, twenty frames, graphics mods | script; 12 PNGs | README, checklist steps 13 and 15 | ok |

## Every draw of the suit

| Draw | Path | Cloud | PC step | Checked by |
|---|---|---|---|---|
| Worn, third person | `SuitLayer` → `SuitDraw.draw` → `render` → `defaultRender` → `GlowLayer` (`BufferSource`, `endBatch`) | `luci`, `fronte`, `stati`, `ossa`, `ricarica`, `notte`, four variants | 3, 4, 5, 9, 10, 16 | me (code, GeckoLib, the 12 re-measured shots); T2-B |
| Worn, inventory | `InventoryScreen.renderEntityInInventory` → player layers, `graphics.bufferSource()`, full light | none: the GUI suit is already at full light, so a check can show "unchanged", never "lit" | 12 | T2-B (javap) |
| First-person arm | `FirstPersonArm.onHandPrepared` → `renderArm` → same layer, `visibleForArm` | `prima`, for absence only (P18) | 7 | me (code); T2-B |
| Placed frame | `ExoframeEntityRenderer` → `SuitDraw` | `telaio` | 6, 8, 13 | me (re-measured) |
| Station preview | `SuitPreview.drawInGui` → `SuitDraw`, inside the scissor, then `graphics.flush()` | Task 3 Step 2, once: 8 comparisons with pixel=0 (not one of `m4a_shots.sh`'s checks) | 12 | T3 and its re-reviews |
| Glowing outline (`minecraft:glowing`) | the same draws with an `OutlineBufferSource`: no `endBatch`, vanilla flush order | **none** | **none** | me (javap: not a `BufferSource`); T2-B (the outline shader discards alpha 0, so the outline is unchanged) |
| Invisibility | layer loop guarded only by `isSpectator`: suit and lamps drawn | none | 11 | me (javap); T2-B |
| Spectator | layers skipped | none | 11 | me (javap) |
| Resource reload | one renderer per session; the mask is bound by `ResourceLocation` at draw time | `ricarica`, four variants | 8 | T2-B; reports |

**Error path.** An exception in the lamp pass:
1. goes up through `defaultRender` and `draw()`, whose `finally` clears the state;
2. is caught in `SuitDraw.draw` or `FirstPersonArm.onHandPrepared`;
3. is logged once per renderer reload.

By then the suit batch has already been drawn: `getBuffer(glow)` flushed it. So the suit stays, without lamps. In first person `onHandPrepared` returns false, and the game's arm is drawn too. The realistic trigger is not `GlowLayer` itself but a third-party GeckoLib armour layer appended after it that writes into the closed buffer on 1.21.1 (deferred L91). `SuitDraw`'s Javadoc and its log text say "not drawn". See L93 in the triage.

## Tests and checks: what they prove, what they cannot

**`GlowMaskTest`** proves four things about the mask: its size, alpha only 0 or 255, every lit texel equal to an opaque atlas texel, and at least one lit texel.
- It cannot prove where the lamps are. `check_art.sh` covers that: it regenerates the mask and compares the pixels. The m4d counts cover it in the client.
- Nor that the renderer loads this path, which only the real client proves (plan decision 8).

**`m4d_shots.sh`** is described under Strengths. What it cannot see:
- presence of the lamps in first person (absence only; hidden bones in moving poses);
- the inventory and the station preview (already at full light);
- the glowing outline, invisibility, fog and effects;
- several suits in one batch window (P4), third-party mods.
- The `endBatch` itself: removing it changes nothing in vanilla, by design.

**CI** runs JUnit, build, GameTest and the `check_*` scripts. It runs no client sequence (`.github/workflows/build.yml`). With `addRenderLayer(new GlowLayer(this))` deleted, CI stays green. Only a manual `m4d_shots.sh` run catches the regression, and the end-of-part procedure re-runs one only when drawing code changes. This is the project's standing choice for every client-visible feature. I record it under "Declined to judge".

## Documents

- **compat.md** is true of the code, with two exceptions:
  - the `:200` parenthetical on `m4a_shots.sh` (L98, fix before merge);
  - the absolute "ultimo strato" (L91, can stay).
- **tools/client/README.md** agrees with the script, the measures (re-measured) and the checklist's "Già verificato".
- **Javadoc:**
  - `SuitRenderer` and `SuitRendererImpl` are true.
  - `SuitDraw` (class Javadoc and log text) and `FirstPersonArm.onHandPrepared` are untrue or incomplete for a lamp-pass failure (L93).
- **Checklist:** the numbers are consistent with the README and with my re-measurement. Untrue are:
  - three game labels (L116, L122);
  - the start-up-crash sentence of step 15 (L133).
- **The root `README.md` and `tools/README.md`** do not know the part exists (F1).

## Issues

### Critical (Must Fix)

None.

### Important (Should Fix)

**F1. `README.md:38`, `README.md:60`, `tools/README.md:5-7`: the project's indexes omit this part's sequence, measures and checklist.**
- *What is wrong.* After the fast-forward, `main` will have stale indexes:
  - `README.md:38` lists every client sequence up to `m4c_shots.sh`, and the `arm_measure.sh` measures up to "i pixel rimasti uguali". It names neither `m4d_shots.sh` nor `luci`/`chiari`.
  - `README.md:60` lists the PC checklists up to `m4c-hud.md`, without `m4d-grafica.md` and `m4d-screenshot/`.
  - `tools/README.md:5-7` lists the sequences without `m4d_shots.sh`.
  - The status paragraph `README.md:9` mentions neither half of part 4d. I do not claim a per-part rule for that paragraph.
- *Why it matters.* Every earlier part with a sequence or checklist added itself to these lists in its closing docs commit: `7e33121` (4c: `m4c_shots.sh`, `m4c-hud.md`, `m4c-screenshot/`) and `d0d454b` (4a-2: `m4a-stazione.md`, `m4a_shots.sh`). The owner and operators find sequences and checklists through these indexes. This is a **plan gap**: no task's Files list named these files, so no task review could see it.
- *How to fix.*
  - `README.md:38`: after the `m4c_shots.sh` clause, add `` `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>` per quella della parte 4d (le luci della tuta: di giorno, al buio in una scatola di pietra, dopo F3+T, sul telaio piazzato e di notte all'aperto, con nove controlli sugli scatti e sul log, circa quattro minuti) ``.
  - In the same line's `arm_measure.sh` sentence, add the lamps to what it measures and "i pixel rosso lampada, i pixel chiari" to the list.
  - `README.md:60`: append ``; `m4d-grafica.md` (parte 4d, le luci della tuta, con gli scatti di riferimento dal client vero in `m4d-screenshot/`)``.
  - `tools/README.md:6`: add `` `m4d_shots.sh` `` after `` `m4c_shots.sh` ``.
  - Optional, the coordinator's wording: a sentence on part 4d in `README.md:9` (the style-A graphics of the station, its screen, the HUD and the vignette; the suit's lamps lit in the dark; verified in the cloud on the four variants; awaiting the PC with `m4d-grafica.md`).

### Minor (Nice to Have)

**F2. `docs/test-in-gioco/m4d-grafica.md:138-140` (step 11), `SuitRendererImpl.java:201-205`: the glowing-outline path is exercised nowhere.**
- *What is wrong.* With `minecraft:glowing` the layer receives an `OutlineBufferSource` and takes its only other branch: no `endBatch`, and the outline of the mask is written too. Neither the cloud nor the checklist ever draws that case. It is the one empty row of the draw table.
- *Why it matters.* By analysis it is correct (my javap and Task 2 review B), and a reasonable player with spectral arrows expects the lamps lit. Still, it is the only branch of the new code that no run, in the cloud or on the PC, has ever taken.
- *How to fix.* In step 11, insert between the invisibility and the spectator bullets: `` - `/effect give @s minecraft:glowing 30` (Luminescenza, Glowing): le luci della tuta restano **accese**, come senza l'effetto; annota che cosa vedi attorno alla tuta e fai uno screenshot. `/effect clear @s`. `` Also:
  - the title of step 11 at `:138`: "L'invisibilità, la Luminescenza e lo spettatore";
  - in "Il cloud non prova" at `:65`: add "la Luminescenza" to the item of step 11;
  - in "Cosa riportare" at `:205`: add `11 (che cosa si vede attorno alla tuta con la Luminescenza)` to the list of steps with annotations.

  Docs only. The line asserts only what the code guarantees (the lamps lit) and asks to note the rest. To describe what the outline looks like, the wave must first try it once in the real client on 1.21.1-neoforge, as ruling P22 requires for described views.

## Deferred minors triage

The 30 "minor (deferred)" lines of the ledger, checked against the text at HEAD. "Fold in" marks an item that can stay; it is worth folding into the wave only because the wave edits that file anyway. "§18" is the design's riporti section for this part, which `docs/memoria/LEGGIMI.md:27` says the coordinator writes at the end of the part.

| # | Ledger | Task: title | Decision | Where / evidence |
|---|---|---|---|---|
| 1 | L56 | T1: the three final `client_shot.sh` shots are three-quarter views | can stay | No record needed: nothing measures or cites them |
| 2 | L61 | T1 A1: the selftest misses the g and r clauses of `luci` and the high side of the `chiari` threshold | can stay | §18, for the next change of `arm_measure.sh` (add rgb 200,120,30 / 45,5,5 / 30,50,60) |
| 3 | L62 | T1 A2: `luci`/`chiari` repeat `magenta`'s form | can stay | No record (the plan asked for that form) |
| 4 | L63 | T1 A3/B5: README "0 luci e 0 chiari in ogni scatto" needs the qualifier | **obsolete** | Fixed in 36625d2: `tools/client/README.md:213` ("in ogni scatto in terza persona … Altrove gli zeri non valgono …") |
| 5 | L64 | T1 B2: the header does not say where the daytime look is measured; optional daytime visor check | can stay | §18, for the next change of `m4d_shots.sh` |
| 6 | L65 | T1 B3: the float `fx` counts four exact-boundary colours | can stay | No record (no real shot sits on the exact boundary) |
| 7 | L66 | T1 B4: SOLO's OK line looks like a pass; an unknown variant exits 1, not 2 | can stay | §18, for the m4a/m4d family (`m4a_shots.sh` behaves the same, and the README says "uscite come `m4a_shots.sh`", which is true) |
| 8 | L74 | T1: an inherited `EXO_SHOT_MAIN_HAND=left` gives a false KO in `prima` | can stay | §18, for the next change of `m4d_shots.sh` (unset it beside `:96`/`:99`, and name the script in the `README.md:251` row); `m4a_shots.sh` has the same gap. Default runs are unaffected |
| 9 | L89 | T2 A1=B5: `tools/art/README.md:47-48` "nei posti del suo atlante" is ambiguous | can stay | §18, or one word at the next touch of that README ("dell'atlante della mod") |
| 10 | L90 | T2 A2=B4: `LUCI_RETRO_MIN` comes from 2771 but also gates `notte` (2745) | can stay | §18. The header rule (`m4d_shots.sh:120`) is not untrue (1380 is half of a value measured on n21), and 1370 against 1380 changes no verdict |
| 11 | L91 | T2 A3=B3: other mods' GeckoLib layers run after `GlowLayer` | can stay | §18 as an **M5** item: M5 adds layers to this renderer and revisits "ultimo strato"; add then a limit bullet in compat.md:201-209 (on 1.21.1 a layer that writes into the handed buffer throws, and in first person the game's arm is then drawn over the suit's every frame; on 1.20.1 its vertices land in the next batch) |
| 12 | L92 | T2 B2: `GlowMaskTest` does not pin where the lamps are | can stay | No record: `check_art.sh` regenerates the mask and compares its pixels, and the m4d counts see a missing lamp |
| 13 | L93 | T2 B6: a lamp-pass failure leaves the suit drawn, and in first person the game's arm is drawn over it; the Javadoc does not say so | **fix before merge** (Javadoc and the log text only) | `SuitDraw.java:16-17` ("il fotogramma prosegue senza la tuta") and `:85-86` (log "the suit is not drawn") are untrue in that case; `FirstPersonArm.java:185-186` and `SuitRendererImpl.java:175-177` omit the consequence. Not a try/catch in `GlowLayer`: that is drawing code (re-runs on four variants) for an improbable case, and it would not cover the realistic trigger (L91). Text in the fix list |
| 14 | L98 | T2: compat.md:200 "(l'anteprima anche `m4a_shots.sh`, al pixel)" is loose; the checklist must name the inventory | **fix before merge** (first half); second half **obsolete** | `m4a_shots.sh` never compares with the reference shots (its `anteprima` check counts magenta, `m4a_shots.sh:101-102`): the pixel comparison was a one-time step of Task 3. The checklist has named the inventory since 2dc8d54 (`m4d-grafica.md:143`, `:145`) |
| 15 | L116 | T3 A4=B3: "Dettagliata" is not the game's label for Fancy ("Sofisticata"; "Favolosa!"; "Limite frequenza: No") | **fix before merge** | `it_it.json`: `options.graphics.fancy` = "Sofisticata", `.fabulous` = "Favolosa!", `options.framerateLimit.max` = "No". The checklist promises the game's Italian labels (`:7`). Occurrences: `:63` (twice), `:103`, `:115`; the Unlimited label at `:72` |
| 16 | L117 | T3 A5: steps 2-3 at pitch 0, the references at 15 | can stay | Fold in (`/tp @s 0.5 -60 0.5 0 15` at `:114`, `:115`); the step's criteria are about content, not framing |
| 17 | L118 | T3 A6: the step 3 screenshot sentence comes after both views | can stay | Fold in |
| 18 | L119 | T3 A7: adventure mode shows hearts and food, not in the "non contano" list | can stay | Fold in (`:119`); they are on the HUD, which the step already excludes |
| 19 | L120 | T3 A8=B5: step 12, pitch 30 aims at the frame, not the station front | can stay | Fold in (`:143`, pitch 55); the step does say "guarda il fronte della stazione" |
| 20 | L121 | T3 A9: point B can mix the old and new jars and leave two `telai-4d` worlds | can stay | Fold in (`:69-71`, `:151`); point B's lit-cell test catches the wrong jars, and both worlds hold the same scene |
| 21 | L122 | T3 B4: step 16 says "Allow Cheats", but the 1.21.1 LAN screen says "Allow Commands" | **fix before merge** | The 1.21.1 LAN screen class uses `selectWorld.allowCommands.new` = "Allow Commands"; `:194` (`:73`, `:104` already say it) |
| 22 | L123 | T3 B6: on 1.20.1 the suit spills out of the inventory preview, not an error | can stay | Fold in (`:145`; `m3d-braccio.md:80` says the same) |
| 23 | L124 | T3 B7: step 10 "le prime tre" should be four | **obsolete** | Fixed in f31eb9d: `m4d-grafica.md:130` "le prime quattro scene in terza persona" |
| 24 | L132 | T3 M2: the blindness effect icon is not named in the two third-person blindness scenes | can stay | Fold in (`:131-132`) |
| 25 | L133 | T3 M3: step 15 calls a start-up crash with graphics mods "non è un errore della mod" and does not ask for the crash report | **fix before merge** | `:191` is untrue in a plausible case: the mod's client mixins have `defaultRequire: 1` (`resources-mc1.2x.1/redstone_exoframes.mixins.json:17`) and inject into `PlayerRenderer.renderHand`/`render`, `ItemInHandLayer`, `LivingEntity` and `LocalPlayer`, renderer classes that model and rendering mods (EMF, OptiFine) commonly patch; I have not checked their builds. A failed injection is a crash while the renderers load at start-up, and step 15 is the only place it can surface. `:206`/`:207` must then ask for the report |
| 26 | L134 | T3: the tank scene's `/tp` leaves the suit turned | can stay | Fold in (`:130`, the W fix of steps 3, 8, 9, 11) |
| 27 | L135 | T3: `m4a-stazione.md:212`, `m4a1-banco.md:160`, `m4c-hud.md:161` search for `redstone_exoframes`, which the PC logs do not carry | can stay | Outside this part's files (the branch touched `m4c-hud.md` only at :11). §18: the next part that edits those checklists (4b, for `m4a-stazione.md`) adopts the rule of `m4d-grafica.md:208` |
| 28 | L146 | T3: the "non cominciano con `[`" trace test against `Select-String`'s prefixed output | can stay | Fold in (`:208`); worst case it over-reports |
| 29 | L147 | T3: `:208` asks for ERROR/WARN, not FATAL | can stay | No record (a FATAL line comes with a crash, which steps 1/15 and `:207` already report) |
| 30 | L148 | T3: steps 15 and 17 do not point to the ERROR/WARN rule | can stay | No record (`:208` names both moments) |

**Fix before merge: 5 lines** (L93, L98 first half, L116, L122, L133). **Obsolete: 3** (L63, L124, the second half of L98). **Can stay: 23**, of which 9 can be folded into the wave's edit of `m4d-grafica.md`, the file that L116, L122 and L133 open anyway: L117-L121, L123, L132, L134, L146.

## Fix list for the wave (file:line at HEAD, text)

1. **F1**: the three index edits under F1 above.
2. **F2**: the step 11 bullet and the two small edits under F2 above.
3. **L98**: in `docs/compat.md:200`, replace `(l'anteprima anche `m4a_shots.sh`, al pixel)` with `(l'anteprima anche al pixel, una volta: gli scatti di `m4a_shots.sh` uguali a quelli di riferimento della parte 4a, cioè lo strato non la cambia; i controlli di `m4a_shots.sh` non la confrontano con quelli)`.
4. **L133**: in `docs/test-in-gioco/m4d-grafica.md:191`, replace `non è un errore della mod: annota il gruppo e il messaggio del loader,` with `non è detto che sia un errore della mod (anche i mixin della mod possono non andare d'accordo con una di quelle mod): annota il gruppo, il messaggio del loader e, se il gioco si è chiuso, la riga `Description:` del crash report (cartella `crash-reports` dell'istanza), e conserva il crash report intero se nomina `redstone_exoframes` o `com.toxineren`; se il crash report non c'è, le ultime cento righe di `latest.log`;`. At `:206`, after "ciascuno con il messaggio del loader", add `e, se c'è, il crash report (o le righe di `latest.log`) come dice il passo 15`.
5. **L116**: in `m4d-grafica.md`, "Dettagliata" becomes "Sofisticata" at `:63` (twice), `:103` and `:115`. At `:63`, `("Fabulous!" nel gioco in inglese)` becomes `("Favolosa!", "Fabulous!")`. At `:72`, after `("Unlimited" nel gioco in inglese)`, add `, "Limite frequenza: No" in italiano`.
6. **L122**: in `m4d-grafica.md:194`, `(Open to LAN → Allow Cheats: ON → Start LAN World)` becomes `(Open to LAN → Allow Cheats: ON, su 1.21.1 Allow Commands: ON → Start LAN World)`.
7. **L93**:
   - `client/SuitDraw.java:16-17`: "e il fotogramma prosegue senza la tuta" becomes `e il fotogramma prosegue senza la tuta o con una tuta incompleta: un errore che arriva dopo il disegno della tuta, per esempio nella passata delle luci (design M4 §16), la lascia sullo schermo senza cio' che doveva seguire`.
   - `:85-86`, log text: `"Suit rendering failed with {}; the suit is not drawn (logged once until "` becomes `"Suit rendering failed with {}; the suit may be missing or incomplete (logged once until "`. That wording is true in every case:
     - a failure in the suit pass;
     - a failure in the lamp pass;
     - a third-party layer failing after the lamps.

     The prefix `Suit rendering failed`, which every checklist searches for, is unchanged; no test or allowlist reads the rest.
   - `client/FirstPersonArm.java:185-186`, after "il gioco disegna il suo braccio": add `(se l'errore arriva dopo il disegno del braccio della tuta, per esempio nella passata delle luci, si vedono i due)`.
   - `SuitRendererImpl.java:175-177`, after "(`Suit rendering failed`)": add `; la tuta resta, senza le luci o con una parte di esse`.

   Javadoc and one string; no drawing behaviour changes. For the agent: ASCII apostrophes in Java comments (`e'`, `cio'`), lines rewrapped to at most 120 columns.

Everything else is docs. After the wave: the coordinator's verification on the exact head. Client and server runs are not needed by the rule in `come-si-fa.md` ("only if code that draws changed"): item 7 changes no drawing.

## Declined to judge

- How the lamps behave with the owner's graphics mods: ImmediatelyFast's batching against the explicit `endBatch`, Sodium/Embeddium, ETF/EMF, OptiFine, Iris/Oculus with shaders off. Design §16 decision 6 assigns this to checklist step 15; none of these mods is in the cloud.
- Shader packs: outside this milestone (decision 6).
- Brightness and shading on a real GPU against llvmpipe: excluded from "luci sbagliate" by decision 5 (ruling P9).
- The frame-rate cost of the second pass: decision 6 and ruling P11, PC step 13.
- Q12 (the visor glass lit) and Q13 (lamps always on): owner questions, implemented with today's values.
- Skipping the lamp pass in the first-person arm: the owner's call (ruling P8).
- CI not running the real-client sequences: a project-wide choice that predates this part.
- The disjoint-pass contingency (decision 5) and skipping unlit cubes (DEC-48): by design, not built now.
- The §17 riporti (station seam faces, the plan citations of `m4c_shots.sh`, `findInRepository`): carried by the design, untouched here.
- Whether a `telai-4d` world created with older jars loads in the new ones (point B): owned by the parts that defined the saved data (§5.14).

## Recommendations

1. **One wave:** F1, F2 and the five fix-before-merge lines, with the text above. Optionally, fold the nine checklist polish lines (L117-L121, L123, L132, L134, L146) into the same `m4d-grafica.md` edit, since the file is open anyway. They can also stay. Then one scoped re-review.
2. **Write §18** with the "can stay" homes above: L61, L64, L66, L74 and L90 for the next change of `arm_measure.sh`/`m4d_shots.sh`; L91 as an M5 item; L135 for the next edit of the older checklists; L89. If the coordinator wants it on record, add the CI note: the lamps are guarded only by a manual `m4d_shots.sh` run.
3. **Keep the planned verification on the exact head** before the fast-forward.

## Assessment

**Ready to merge?** With fixes

**Reasoning:** The layer is correct and faithful to §16 in every draw, on both GeckoLib versions. Its real-client checks would catch its loss, and every number and reference shot reproduces. What remains is documentation:
- the project's indexes omit the part (F1);
- five lines of the checklist, compat.md and two Javadocs say something untrue, two of which could mislead the PC run or a maintainer (L133, L98);
- one draw (the glowing outline) has no check at all (F2).
