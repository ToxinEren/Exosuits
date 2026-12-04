### Spec Compliance

- ✅ **Spec compliant.** Every file in the brief has its hunk. Nothing outside the list was touched: 8 files plus 12 PNGs.
  - `SuitRendererImpl.java`:
    - `GLOW_TEXTURE = Ids.of("textures/entity/exoframe_glowmask.png")` is at :66.
    - `addRenderLayer(new GlowLayer(this))` comes right after `super(new SuitModel())`, with the "resta l'ultimo strato" line above it (:74-76).
    - The nested `private static final class GlowLayer extends GeoRenderLayer<SuitModelItem>` is at :179.
    - `render` returns on a null `renderType` (:188-190). It takes the type and the colour from `getRenderer()` (`getRenderType` with the mask, `getRenderColor`; :191-192), with no hard-coded `armorCutoutNoCull` or white.
    - `reRender` gets `bufferSource.getBuffer(glow)`, `LightTexture.FULL_BRIGHT`, `OverlayTexture.NO_OVERLAY` and that colour (:193-200). Then `endBatch(glow)` runs only for a `MultiBufferSource.BufferSource` (:203-205).
    - The `GlowLayer` Javadoc (:164-178) covers all five points of Step 3. In the class Javadoc, "Comportamento" now says two passes (:47-55) and "Differenze chiuse" adds the `reRender` colour (:57-62).
  - The only new Stonecutter condition is :193-200: the colour arguments, `argbInt()` on `>=1.21` and the four floats in the commented branch. It has the file's form. A grep of `//?` finds exactly three blocks: imports :33-39, `prepForRender` :104-108, and this one.
  - `SuitRenderer.java:23-27`: no "una sola passata"; lamps lit in the dark, and a hidden bone is not lit.
  - `GlowMaskTest.java` (new, 91 lines):
    - The four tests of Step 1 are at :37, :43, :55 and :72.
    - Both PNGs are read from the classpath with `ImageIO` (:83-90).
    - Assertion messages are in English, and the first wrong texel is named with u and v (:63-65).
    - It does not name the layer or `compat.impl` (decision 8, rule 4).
  - `docs/compat.md`:
    - :199 names the second pass.
    - :200 covers decision 1 of §16 (type and colour from the renderer, `endBatch` only on a `BufferSource`, `OutlineBufferSource` case, last layer), the visibility re-applied by `preRender`, the null guard, the exception path and the one `AutoGlowing*` sentence.
    - :201-209 lists the decision 6 limits, matching design §16 line by line, with the reordering mods and the repainting packs.
    - :211-212 updates "Differenze chiuse" and "Condizione"; :330 updates the row in the differences table.
  - `docs/arte/README.md:119` has the mask line, no longer for GeckoLib.
  - `tools/art/README.md`: :35-42 says the mask is for the mod's layer, not for GeckoLib's; :45-49 gives the repaint rule.
  - `tools/client/m4d_shots.sh`:
    - :84-85 has the duration, and :120-138 has the measured values beside each threshold.
    - I re-derived the thresholds from the 1.21.1-neoforge values 2771/209/450/72/30 and got 1380/100/220/30/10. These are unchanged; see A2 for `notte`.
  - `tools/client/README.md`:
    - :203-211 has the four-variant numbers.
    - :213 qualifies the "0 luci e 0 chiari" sentence (SCENE_RECT; VISOR_RECT in third person), as the dispatch asked.
    - :215 points to the reference shots, and :265 has the durations.
  - `docs/test-in-gioco/m4d-screenshot/`: the 12 `<variante>-<scatto>.png` of Step 7.
  - **Step 8 greps (re-run):** `una sola passata\|strato luminoso di GeckoLib` finds nothing. `AutoGlowing` finds only `SuitRendererImpl.java:173-174` and `docs/compat.md:200`.
  - **JUnit, from the existing XML reports (not re-run):** 411 on each variant. `GlowMaskTest` has tests=4, failures=0, errors=0, skipped=0, and empty system-out and system-err.
- ⚠️ **Cannot verify from the diff:**
  - The earlier sequences that draw the suit (3a, 3b, 3c, 3d, 4a, 4c) still pass with the layer, and the station preview is still identical to the pixel to the `m4a-screenshot` references (design §16 decision 7). That is Task 3: the controller should make sure `m4a_shots.sh` runs on all four variants.
  - `run_gametests.sh` (256 ×4), `check_sources/jars/data/art.sh` and the two selftests: taken from the report and not re-run, per instructions.
  - Behaviour with Iris/Oculus, OptiFine, Sodium/Embeddium and Entity Texture Features, with twenty frames, in fog and effects, and under Darkness: the PC checklist (Task 3).

### Strengths

- **The layer is a direct, minimal implementation of design §16 decision 1** (SuitRendererImpl.java:188-205). There is no state, no hard-coded type or colour, and the `OutlineBufferSource` case is explained in the comment at :201-202.
- **The Javadoc's exception claim is true.**
  - `SuitDraw.draw` (SuitDraw.java:55-78) and `FirstPersonArm` (FirstPersonArm.java:195-216) render on a private `PoseStack` (SuitDraw.java:64, FirstPersonArm.java:202) and catch through `SuitDraw.logFailureOnce`, which logs "Suit rendering failed ..." (SuitDraw.java:85).
  - So an exception in the glow pass cannot unbalance the caller's pose stack.
- **`GlowMaskTest` tests the real assets with exact pixel semantics.**
  - The atlas and the mask are 8-bit RGBA with only IHDR/IDAT/IEND, so `getRGB` returns the stored values.
  - `lit != under` (:63) checks the atlas alpha and the RGB in one comparison.
  - `Math.min` (:56-57) lets a size mismatch fail in `maskHasTheAtlasSize` instead of throwing an index error.
  - The report's mutation runs show that every assertion can fail, each with a useful message.
- **The reference shots are clean and exact.**
  - All 12 have only IHDR/IDAT/IEND.
  - `arm_measure.sh` on the committed files gives exactly the documented values:
    - 1.21.1-neoforge: 2771, 209 (visor 30), 160, 450 (visor 0), 72, 2745.
    - 1.20.1-forge: 2771, 209 (30), 160, 451 (0), 72, 2756.
  - I viewed all 12. The lamps are red and in place on 1.20.1 too, so the first spike's 4.8.4 black-lamp defect is absent. `rotto` has fewer chest lamps, the bare frame has no visor, the placed frame is lit, and the night suit is square from behind.
  - In SCENE_RECT, 1.20.1-forge differs from 1.21.1-neoforge by 0-118 pixels in the five box shots. `notte-retro` differs by 1398 pixels, spread over 928x440+8+0 (sky, ground and edges of the suit); the lamp counts are 2756 against 2745, and I did not examine it further.
- **The layer reproduces the design's validated spike.**
  - Against `prova-con-strato`, `buio-telaio` differs by 0 pixels and the lamp counts are identical.
  - The other shots differ by 11-313 pixels, all at y ≥ 301 (run-to-run arm and leg pose).
- **Deviations were reported, not hidden.**
  - The `notte` result (2745/2756 instead of the expected about 2771 plus a few) was analysed pixel by pixel.
  - The README's no-layer numbers check out on `prova-senza-strato`: 260 bright pixels in the scene and 56 in VISOR_RECT in both first-person shots. With the layer, `buio-telaio` has 381 bright pixels in the scene, as the report says.
- **The evidence is for this code.** The compiled `SuitRendererImpl$GlowLayer.class` (23:10:06) predates the four real-client runs (23:13-23:27), and the final build was up to date.

**Checks run outside the diff** (named risk → what I checked → result):

1. **The new condition breaks the file's Stonecutter form.** I read the unchanged `prepForRender` block, SuitRendererImpl.java:98-112. It has the same form.
2. **The Javadoc's exception path is false.** I read the catch sites in `SuitDraw` and `FirstPersonArm`. The claim is true.
3. **`getRGB` colour-converts, making the test unreliable.** I read the PNG IHDR and chunk lists. Colour type 6, 8-bit, no gAMA/iCCP: the values are exact.
4. **The metadata strip altered the reference shots, or they are not the green-run shots.** I checked the chunk lists and ran `luci`/`chiari` on the committed PNGs. Both are exact.
5. **(Review Focus 1) In `buio-telaio`, the fairly bright first-person suit arm comes from the lamp pass.** `differenza` of the region 290x200+670+340 among the no-layer spike, the with-layer spike and the committed reference gives 0 pixels: it is vanilla first-person lighting.
6. **(Review Focus 2) A `BufferSource` that keeps one builder per layer could keep the suit pending, so `endBatch(glow)` would draw the lamps first and the suit over them.**
   - I checked ImmediatelyFast's `BatchableBufferSource` on its upstream `1.20` and `1.21` branch heads on GitHub (not a specific release).
   - The evidence is page summaries from fetching the GitHub file pages, with the quoted lines below; the raw-file fetch returned 404, so I did not read the whole source.
   - `getBuffer` only sets `drawFallbackLayersFirst` on a layer switch, and `draw(layer)`, which is `endBatch(RenderType)`, begins with `if (this.drawFallbackLayersFirst) { this.drawCurrentLayer(); }`. That draws the pending layers in insertion order, translucent last: suit, then lamps.
   - No finding. The PC checklist still covers the player's actual mods.
7. **Other mods' GeckoLib layers come after `GlowLayer`.**
   - javap on GeckoLib 4.8.4 (Forge) and 4.9.3 (NeoForge): `getRenderLayers()` fires `fireCompileRenderLayersEvent()` lazily, and the `GeoArmorRenderer` constructor does not.
   - javap on the 1.21.1 `BufferBuilder` (NeoForge merged jar): `build()` clears `building`, and both `addVertex` overloads call `beginVertex()` → `ensureBuilding()`, which throws `IllegalStateException("Not building!")`.
   - This gives A3.
8. **The test evidence is not for the committed code.** I checked the XML reports and the class and run timestamps. They are consistent.

### Issues

#### Critical (Must Fix)

None.

#### Important (Should Fix)

None.

#### Minor (Nice to Have)

- **A1 (Minor): the repaint rule's "suo atlante" changes meaning mid-paragraph.** `tools/art/README.md:47-48`.
  - **What is wrong:** "Senza, sopra la tuta nuova restano le luci della mod, con i colori e nei posti del suo atlante". In the same paragraph the first two "suo atlante" mean the repainter's atlas; this third one means the mod's atlas.
  - **Failure scenario:** a resource-pack author, the reader this rule is written for, can read it as "without a mask the lamps follow your atlas", that is, the mask is optional. That is the opposite of the rule. The pack ships without a mask, and the mod's lamp texels show over the repainted suit in the mod's colours and places.
  - `docs/compat.md:206` says it without ambiguity. The implementer listed this as a known wording nit.
  - **Fix:** "con i colori e nei posti dell'atlante della mod".
- **A2 (Minor): `LUCI_RETRO_MIN` does not follow the stated threshold rule for `notte`, one of the four checks it gates.** `tools/client/m4d_shots.sh:120-126`, `tools/client/README.md:213`.
  - **What is wrong:** 1380 is half of 2771, but the threshold also gates `notte`, whose 1.21.1-neoforge value is 2745. Half rounded down to the ten is 1370.
  - The script and README:213 say each threshold is "la metà ... del valore misurato da questa sequenza su 1.21.1-neoforge", without saying which value a shared threshold takes. The README's own rule for the m4c thresholds (README:195, "la più piccola, se una soglia serve a più misure") gives 1370.
  - **Failure scenario:** someone re-deriving the thresholds from the comment gets 1370, not 1380, and cannot tell which is meant.
  - The effect on the check is nil: without the layer the night count is 48, and with it 2745/2756.
  - **Fix**, either one:
    - set `LUCI_RETRO_MIN=1370` with "(la più piccola delle misure che serve: 2745 di notte)" and re-run `M4D_SOLO_CONTROLLI=1` on the four run folders;
    - or say in the comment and at README:213 that the threshold comes from the back count 2771 and that `notte` shares it.
- **A3 (Minor): the docs do not say that other mods' GeckoLib layers come after the lamps and get a used buffer.** `docs/compat.md:201-209` and `SuitRendererImpl.java:171-173`.
  - **What is wrong:** "ultimo strato" can bind only the mod's own layers. GeckoLib adds other mods' layers through its compile-layers event lazily.
    - In 4.8.4 and 4.9.3, `GeoRenderLayersContainer.getRenderLayers()` fires it on first use, and the `GeoArmorRenderer` constructor does not (javap).
    - So such layers are appended after `GlowLayer`. They receive GeckoLib's suit `buffer`, which by then is closed (1.21.1) or is the shared builder that `endBatch(glow)` has already drawn (1.20.1).
  - **Failure scenario:** take a mod that adds a layer to every `GeoArmorRenderer` and writes into the `buffer` it is passed instead of requesting its own.
    - Before this change it drew on the suit.
    - Now on 1.21.1 it throws `IllegalStateException("Not building!")` on every suit draw, confirmed by javap of `BufferBuilder.addVertex` → `beginVertex` → `ensureBuilding`. `SuitDraw` logs `Suit rendering failed` once and that layer never shows; the suit and its lamps were already drawn, so they still show.
    - On 1.20.1 its vertices go into an already-drawn shared builder, with undefined results (not verified).
  - The implementer raised this as concern 3. Neither the limits in `compat.md` nor the `GlowLayer` Javadoc mention it.
  - **Fix**, documentation only, since design §16 decision 1 requires a `GeoRenderLayer` that is the last layer:
    - one more limit bullet at `compat.md:201-209`: other mods' GeckoLib layers come after the lamps and must request their own buffer;
    - optionally the same clause in the Javadoc at :171-173;
    - and a step in the Task 3 PC checklist, run with the owner's mods.

### Assessment

**Task quality:** Approved

**Reasoning:** The layer implements design §16 decision 1 directly, with only the required version condition, and on all four variants it matches the validated spike, with the test, reference shots and documents checked against the real assets. The three Minor findings are documentation precision and one undocumented compatibility limit; none affects behaviour in the game.
