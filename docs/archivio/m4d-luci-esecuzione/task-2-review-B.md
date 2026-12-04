# Task 2, review B: the glow layer (drawing, GeckoLib versions, numbers, what can break it)

### Verdict

The layer draws what design M4 §16 asks, on both GeckoLib versions and in every draw of the suit I could check, and every number and reference shot reproduces exactly. One document overclaims what the real-client sequence proves (B1, Important). Five Minor items cover test strength, third-party GeckoLib layers, a threshold-rule detail, one ambiguous sentence and the error path.

Scope and method: one pass over the diff (`review-da5148d..36625d2-task2.diff`, 642 lines) and the code at HEAD b4c495d. During the review HEAD moved to e933f18 with three commits that touch only `docs/memoria/`. The task paths are unchanged since 36625d2 (`git diff --stat 36625d2 HEAD -- src docs/compat.md docs/arte docs/test-in-gioco tools` gives nothing).

Sources read:
- the GeckoLib 4.8.4 and 4.9.3 sources and the vanilla, Forge and NeoForge bytecode from the Gradle caches;
- the implementer's four run folders and the no-layer folder `fix7-6hYH`;
- ImmediatelyFast's public source on GitHub.

Nothing in the checkout was modified. Scratch files are in `<scratchpad>/revB-D3lf/`.

### Checks 1-6 (each with evidence)

#### 1. GeckoLib API on both versions: holds

Sources: the remapped (mojmap) sources jars in `.gradle/loom-cache/remapped_mods/remapped/software/bernie/geckolib/`:
- 4.8.4: `forge-1.20.1-25585d85`, `fabric-1.20.1-65f153da`;
- 4.9.3: `neoforge-1.21.1-45b9ccb9`, `fabric-1.21.1-4c662d4c`.

They are extracted to scratch.

- **Constructor and `render`.** `GeoRenderLayer(GeoRenderer<T>)` and `render(PoseStack, T, BakedGeoModel, RenderType, MultiBufferSource, VertexConsumer, float, int, int)` are the same in both versions. 4.9.3 only adds `@Nullable` on `RenderType` and `VertexConsumer`. Both versions use the packages `renderer.layer` and `cache.object`.
- **`getRenderType(T, ResourceLocation, MultiBufferSource, float)`.** `GeoArmorRenderer` overrides it with `return RenderType.armorCutoutNoCull(texture);` (4.8.4 `GeoArmorRenderer.java:148-149`, 4.9.3 `:162-163`).
- **`getRenderColor(T, float, int)`.**
  - 4.8.4: the `GeoRenderer` default `Color.WHITE`; `GeoArmorRenderer` does not override it.
  - 4.9.3: `GeoArmorRenderer.java:302-303`, `this.currentStack.is(ItemTags.DYEABLE) ? Color.ofOpaque(DyedItemColor.getOrDefault(...)) : Color.WHITE`. The mod ships no tag file that puts the suit item in `minecraft:dyeable` (`find src versions -path '*tags*' -iname '*dye*'` finds nothing), so the colour is white.
  - `defaultRender` makes the same call with the same arguments: 4.8.4 `GeoRenderer.java:124-128` (four floats), 4.9.3 `:130` (`argbInt()`). The layer receives `defaultRender`'s own `packedLight` and `partialTick` (`applyRenderLayers`, 4.8.4 `:144`, 4.9.3 `:146`). The two passes get the same colour.
- **`reRender`.**
  - 4.8.4 `GeoRenderer.java:159-161`: `(BakedGeoModel, PoseStack, MultiBufferSource, T, RenderType, VertexConsumer, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha)`.
  - 4.9.3 `:163-165`: the same up to `packedOverlay`, then `int colour`.
  - `Color` is `record Color(int argbInt)` in both, with `getRedFloat/GreenFloat/BlueFloat/AlphaFloat` (4.8.4 `core/object/Color.java:129-153`, 4.9.3 `util/Color.java:143-167`).
- **Compiled code matches.** `javap -c` on `versions/<v>/build/classes/.../SuitRendererImpl$GlowLayer.class`:
  - 1.20.1-forge and 1.20.1-fabric: `GeoRenderer.reRender:(...;Lcom/mojang/blaze3d/vertex/VertexConsumer;FIIFFFF)V`, with `core/object/Color.get*Float`.
  - 1.21.1-fabric and 1.21.1-neoforge: `reRender:(...;Lcom/mojang/blaze3d/vertex/VertexConsumer;FIII)V`, with `util/Color.argbInt`.
  - All four: `MultiBufferSource$BufferSource.endBatch:(Lnet/minecraft/client/renderer/RenderType;)V`.
  - The generated 1.21.1-fabric source equals the committed file. The generated 1.20.1-forge source differs from it only in the three conditional blocks.
- **The Stonecutter condition** (`SuitRendererImpl.java:193-200`) has the file's form: `//? if >=1.21 {`, `//?} else {`, the commented call with `/*`, then `*///?}`. This is the same form as the imports (`:33-39`) and `prepForRender` (`:104-108`), and it is the only new condition.
- **`addRenderLayer`.** It appends to `GeoRenderLayersContainer` (4.8.4 `GeoArmorRenderer.java:163`, same in 4.9.3). The container fires the compile-layers event lazily, the first time `getRenderLayers()` is called (`if (!this.compiledLayers) fireCompileRenderLayersEvent();`, identical in the four builds). That first call is the first draw. A layer another mod adds through `GeoRenderEvent.Armor.CompileRenderLayers` therefore lands after `GlowLayer` (B3).
- **How GeckoLib calls the layers** (`defaultRender`, 4.8.4 `:120-153`, 4.9.3 from `:126`). The order is:
  1. `preRender`, `firePreRenderEvent`, `preApplyRenderLayers`;
  2. `actuallyRender`, the suit;
  3. `applyRenderLayers`, each layer with the suit's own render type and buffer, inside the same `pushPose`;
  4. `postRender`, `firePostRenderEvent`, `popPose`, `renderFinal`, `doPostRenderCleanup`.

  `postRender` and `renderFinal` are the empty `GeoRenderer` defaults. Neither `GeoArmorRenderer`, `DyeableGeoArmorRenderer` nor `SuitRendererImpl` overrides them, so GeckoLib writes nothing into the suit's buffer after the layers.
- **In `reRender`, `isReRender` is true.**
  - `renderRecursively` skips `applyRenderLayersForBone`, so no per-bone layer runs twice.
  - `scaleModelForBaby` and `scaleModelForRender` skip, so there is no double scale.
  - `DyeableGeoArmorRenderer.preRender` skips the dye cache, and `GeoArmorRenderer.actuallyRender` skips the animations.
  - `preRender` still calls `applyBoneVisibilityBySlot` with the view and arm of the draw in progress.
  - `DyeableGeoArmorRenderer.renderCubesOfBone` tints dyeable bones in both passes, so the lamps keep the draw's tints.
- **Fabric against Forge and NeoForge.** The builds differ only in import order and mapping names. The one behavioural difference is `doPostRenderCleanup`: on Forge 4.8.4 it is a no-op, but it runs after the layers and `SuitRendererImpl.draw` nulls the fields in its `finally`. Checked with `diff`:
  - `GeoRenderer`, `GeoArmorRenderer` and `GeoRenderLayer` for 4.8.4 and for 4.9.3;
  - `DyeableGeoArmorRenderer` for 4.9.3, and for 4.8.4, where it is identical apart from imports.

#### 2. The draw state: holds in vanilla, consistent with ImmediatelyFast's current source; third-party layers in B3

- **Render type.** `RenderType.armorCutoutNoCull` is memoized on both versions (`javap -c RenderType`: `getstatic ARMOR_CUTOUT_NO_CULL:Function`, then `Function.apply`). So `getBuffer(glow)` and `endBatch(glow)` address the same instance.
- **Colour, light and overlay.** The colour is as in check 1. The light is `LightTexture.FULL_BRIGHT`. The overlay `NO_OVERLAY` equals the suit pass's: `getPackedOverlay` is the `GeoRenderer` default, `return OverlayTexture.NO_OVERLAY;` (4.9.3 `GeoRenderer.java:91-93`; the 4.8.4 default ends in the same constant). Neither `GeoArmorRenderer` nor `DyeableGeoArmorRenderer` overrides it, in either version (grep).
- **Depth.** On 1.21.1, `armorCutoutNoCull` is `createArmorCutoutNoCull(name, texture, false)`, and that `false` selects `LEQUAL_DEPTH_TEST` rather than `EQUAL_DEPTH_TEST` (javap). The 1.20.1 type uses the builder's default depth test. Under `LEQUAL`, the later of two passes at the same depth wins, which is the premise of design §16.
- **Null guard.** `renderType == null` returns before `getBuffer`. On this path GeckoLib never passes null: it computes the render type when the caller passes null (4.8.4 `:132-136`, 4.9.3 `:134-138`).
- **Only one layer in the mod.** `grep -rn 'addRenderLayer\|GeoRenderLayer\|CompileRenderLayers\|GeoRenderEvent' src/` finds only `SuitRendererImpl.java:32` (the import), `:76` and `:179`.
- **`endBatch` only on a `BufferSource`.** `OutlineBufferSource` is `public class ... implements MultiBufferSource` on both versions (javap), so the glowing-effect path keeps the vanilla order.
- **The suit batch when the layer asks for the glow buffer, 1.20.1.** Forge 47.4.29's `MultiBufferSource$BufferSource` bytecode is identical to vanilla's apart from javap padding.
  - `getBuffer(glow)`: `lastState` is the suit, differs from the glow type and is not a fixed buffer, so `endBatch(suit)` draws it. The same shared `builder` is then `begin`-ed for the glow type.
  - `endBatch(glow)`: `lastState` equals glow, so `startedBuffers.remove(builder)`, then `glow.end(builder, sorting)` draws, then `lastState = empty`.
- **1.21.1.** NeoForge 21.1.266's bytecode is identical to vanilla's.
  - `getBuffer(glow)`: `startedBuilders.get(glow)` is null and glow is not fixed; `lastSharedType` (the suit) is set, so `endBatch(suit)` calls `BufferBuilder.build()`, which sets `building = false`, and draws. A new `BufferBuilder` is made for glow and `lastSharedType = glow`.
  - `endBatch(glow)`: `startedBuilders.remove`, then draw, then `lastSharedType = null`.

  In vanilla the suit batch reaches the card first and the lamp batch immediately after, with nothing in between.
- **ImmediatelyFast (on the owner's mod list).** What follows is consistent with IF's main-branch source on GitHub. I read it through a fetch tool that summarises pages and quotes only short excerpts, so I could not see its call sites. The IF builds for 1.20.1 and 1.21.1 are unverified and are for the PC checklist.
  - IF overwrites `VertexConsumerProvider.immediate(fallbackBuffer, layerBuffers)` to return its `BatchableBufferSource` (`MixinVertexConsumerProvider.java`, "Universal Batching"). In vanilla that factory builds the world's entity buffer source.
  - Its `getBuffer` keeps several layers open. But it sets `drawFallbackLayersFirst` when the request switches away from a non-fixed layer.
  - Its `draw(layer)`, which is `endBatch(RenderType)`, then first draws every open non-fixed layer, sorted by layer order: non-translucent first, ties in insertion order. That is the suit, then the lamps.

  If this holds in those builds, `endBatch(glow)` keeps the right order under IF too.
- **Anything that writes into the buffer handed to layers after `GlowLayer`.**
  - 1.21.1: that builder is built, and `BufferBuilder.beginVertex()` calls `ensureBuilding()`, which throws `IllegalStateException("Not building!")`.
  - 1.20.1: the shared builder is ended and reset, but `BufferBuilder.vertex(...)` and `endVertex()` have no `building` check, and `begin()` does not reset `vertices` or `nextElementByte` (javap of `begin`, `reset`, `discard`, `endVertex`, `vertex`). Those vertices are therefore drawn in the next non-fixed batch begun on that builder, with that batch's texture and shader.

  The implementer's concern 3 ("would fail, with the exception logged once") is right on 1.21.1 only. See B3.

#### 3. Every draw of the suit: holds

- **Worn suit, third person.** `SuitLayer.render` → `SuitDraw.draw` → `render` → `defaultRender` → `GlowLayer`. Measured by m4d (check 4).
- **Inventory screen.** `InventoryScreen.renderEntityInInventory` passes `guiGraphics.bufferSource()` (a `BufferSource`) and `15728880` on both versions (javap).
  - The suit pass is already at full light, so the lamp pass redraws the same colours.
  - The flushes happen inside the screen's lighting setup and before its `flush()`.
  - Not measured; the README says so.
- **First-person arm.** `renderArm` → `draw(..., arm)`. `this.arm` is set before `defaultRender` and cleared in `finally` (`SuitRendererImpl.java:100-120`), so the re-render's `applyBoneVisibilityBySlot` uses `visibleForArm`.
  - The hand gets the main `RenderBuffers.bufferSource()` (`GameRenderer.renderItemInHand` → `renderHandsWithItems`, javap, both versions).
  - `arm_measure.sh differenza fix7-6hYH/buio-prima.png m4d-n21-j9IP/buio-prima.png` gives `pixel=0 riquadro=0x0+0+0`. In the rest pose the lamp pass puts nothing on screen, as decision 7 expects.
- **Placed frame.** `ExoframeEntityRenderer.render` → `SuitDraw.draw`; `telaio` is 72 on the four variants.
  - `differenza fix7-6hYH/buio-telaio.png m4d-n21-j9IP/buio-telaio.png` gives `pixel=412 riquadro=79x76+457+211`, the frame only. The first-person arm in that shot is unchanged.
- **Station preview.** `SuitPreview.drawInGui` → `SuitDraw.draw` with `graphics.bufferSource()` and `FULL_BRIGHT`, inside the scissor and after `Lighting.setupForEntityInInventory()` (`SuitPreview.java:64-81`). Both flushes happen inside them. The pixel comparison belongs to `m4a_shots.sh` (Task 3).
- **Glowing effect.** There is no `endBatch`.
  - `armorCutoutNoCull` has an outline: `createCompositeState(true)` on both versions (javap of the 1.20.1 lambda and of 1.21.1's `createArmorCutoutNoCull`).
  - For a type with an outline, `OutlineBufferSource.getBuffer` returns `VertexMultiConsumer.create(EntityOutlineGenerator(outlineBufferSource.getBuffer(rt.outline().get())), bufferSource.getBuffer(rt))` (javap, both versions). The lamp pass therefore also writes to `outline(exoframe_glowmask.png)`.
  - `rendertype_outline.fsh` (from the 1.20.1 client jar) has `if (color.a == 0.0) { discard; }`. So that pass adds outline only where the mask is lit, a subset of the suit's own outline, and the outline does not change.
- **Invisibility.** `LivingEntityRenderer.render` guards the layer loop only with `isSpectator()` (javap, both versions). `isBodyVisible` and `isInvisibleTo` only choose the body's render type.
  - The suit and its lamps draw on an invisible player, like vanilla armour, and nothing draws for a spectator.
  - This behaviour predates the task, plus the lamps; checklist step 11.
- **Resource reload.**
  - `ricarica` gives 2771 and 30 on the four variants, with one `Reloaded resource packs` line each.
  - The render type binds the mask by `ResourceLocation` at draw time.
  - In GeckoLib only `AutoGlowingTexture` reads a `_glowmask` texture (through `AnimatableTexture.setGlowMaskTexture`), and the mod does not use it.
  - `actuallyRender` calls `AnimatableTexture.setAndUpdate`, which sets shader texture 0 to the suit texture in both passes. Each batch's `setupRenderState` binds its own texture, so this is harmless.
- **Exception path.** The exception climbs:
  1. `GlowLayer.render` → `applyRenderLayers` → `defaultRender`;
  2. `SuitRendererImpl.draw`, whose `finally` clears the view, the arm and the fields;
  3. `render` or `renderArm`;
  4. the catch of `RuntimeException | LinkageError` in `SuitDraw.draw` (`SuitDraw.java:75-78`) or `FirstPersonArm.onHandPrepared` (`FirstPersonArm.java:214-216`);
  5. `logFailureOnce`, which writes `"Suit rendering failed with {}; the suit is not drawn ..."` once per reload of the renderers.

  GeckoLib's pose pushes stay on the private `PoseStack`, which is thrown away. By then the suit batch is already drawn; see B6.

#### 4. The numbers and the shots: hold

I re-measured with `TMPDIR=<scratch> bash tools/client/arm_measure.sh luci|chiari <shot> [box]` on the four run folders:

| measure | n21 (`m4d-n21-j9IP`) | f20 (`m4d-f20-WLau`) | fa20 (`m4d-fa20-ghCy`) | fa21 (`m4d-fa21-fXxg`) |
|---|---|---|---|---|
| luce-retro / buio-retro / ricarica-retro | 2771 / 2771 / 2771 (152x125+404+310) | same | same | same |
| buio-fronte / buio-fronte-rotto | 209 (22x24+556+349) / 160 (24x28+571+363) | same | same | same |
| buio-fronte-nudo | 450 (236x188+362+234) | 451 (237x188+362+234) | 449 (237x188+362+234) | 446 (226x191+368+234) |
| buio-telaio | 72 (12x14+524+273) | 72 | 72 | 72 |
| notte-retro | 2745 (153x125+403+310) | 2756 (152x125+404+310) | 2756 | 2745 |
| buio-prima: whole shot / HUD_RECT | 32 / 32 (4x8+142+486) | same | same | same |
| visor `chiari`: buio-fronte / buio-fronte-nudo / ricarica-fronte | 30 (6x5+462+270) / 0 / 30 | same | same | same |
| `Reloaded resource packs` lines | 1 | 1 | 1 | 1 |

- **Against the report and "Le misure della prova".** All values match the report, and the spike's values (2771, 209, 160, 72, visor 30 and 0, `prima` 32 and 32). The bare frame varies (450, 451, 449, 446), inside the spike's 445-452.
- **Thresholds.** 2771 → 1380, 209 → 100, 450 → 220, 72 → 30 and 30 → 10 follow the rule (half, rounded down to the ten, never below 10). `notte` has one detail: B4.
- **Reference shots, files.** `compare -metric AE` of each of the twelve against its green-run shot gives `AE=0`. Their chunks are `IDAT,IEND,IHDR` only, all 960x540.
- **Reference shots, looked at one by one.**
  - The cell and lamps are red. The chest lamps are (154-156,26,18), the palette red (214,36,24) times face shading; the cell shows (88,10,7) and (186,88,58).
  - The visor glass is (14,26,31) with a (54,84,90) highlight: the atlas glass (24,44,52) times 0.58-0.60. That is the dark teal the docs call "verde scuro". The placed frame's visor, whose head has no pitch, is (18,32,38), the atlas glass times 0.73-0.75.
  - Both factors are consistent with vanilla face shading. `javap Lighting` gives the diffuse lights (0.2, 1, −0.7) and (−0.2, 1, 0.7). With 0.4 + 0.6 × the sum of the positive dot products, a vertical face gets 0.74 and one tilted down by the head's 15° pitch gets about 0.60.
  - The bare frame shows its forehead, shoulder and forearm lamps lit, no visor glass, and visor `chiari` 0.
  - The broken pieces (state 3) show fewer chest lamps (160 against 209) and visor `chiari` 0.
  - The placed frame shows its visor glass and chest lamps lit.
  - At night the suit is square from behind under a starry sky, with the frame out of shot.
  - The two versions look identical.
- **Night count (2745 and 2756, below 2771).** I compared the `luci` masks of `buio-retro` and `notte-retro` with numpy, using `lamp_mask`'s thresholds, with the scene limited to `SCENE_RECT`.
  - n21: 2703 lamp pixels in both shots, 68 only in the box, 42 only at night. f20: 2723, 48, 33. fa21 equals n21 and fa20 equals f20.
  - The ImageMagick check the prompt asked for agrees. I built both masks with `lamp_mask`'s `convert ... -fx '(r>0.2 && g<0.45*r && b<0.45*r) ? 1 : 0' -colorspace Gray -threshold 50%`, cropped to `960x440+0+0`, and ran `compare -metric AE`: 110 on n21 (masks of 2771 and 2745) and 81 on f20 (2771 and 2756).
  - Every differing pixel is within 1 px of a lamp pixel of the other shot (110/110 on n21, 81/81 on f20) and lies on its mask's edge (110/110, 80/81).
  - No integer shift up to ±2 px aligns the two masks better.

  The cause is a sub-pixel change in the suit's position on screen. The implementer's "edge pixels" explanation is right.
- **Night colours.** The night lamps match the day ones: `luce-retro` against `notte-retro` differ by more than 3 levels in only 45 pixels (n21) and 26 (f20). The two box shots (`buio-retro` and `ricarica-retro`, identical to each other) are darker than both in 868 pixels at the bottom of the cell. The box/day ratio of the red channel is 1.000 at y=334, 0.999 at y=370, 0.963 at y=400 and 0.909 at y=430.
- **What darkens the box.** It is vanilla's fancy-graphics vignette (`client_shot.sh` sets `graphicsMode:1`), at full strength in the dark. The measured box/day ratio equals `1 − texel` of vanilla `textures/misc/vignette.png` stretched to 960x540, with a mean absolute error of 0.0015 and a maximum of 0.0094.

  The layer therefore draws the same colours by day, at night and in the box. The report's "most colours differ by 0-3 levels" counts the vignette as a difference.
- **The README's no-layer figures.** On `fix7-6hYH`:
  - `buio-prima` and `buio-telaio` have 260 bright pixels in `SCENE_RECT`, 56 of them in `VISOR_RECT`;
  - every box shot has 32 lamp pixels in the whole shot and 0 in the scene.

  With the layer, `buio-telaio` has 381 bright pixels, because the frame is lit.

#### 5. GlowMaskTest: pins three properties, not where the lamps are

What it pins:
- the mask has the atlas's width and height;
- every alpha is 0 or 255;
- every lit texel equals the atlas texel in all four channels (opaque atlas, same RGB), with u and v in the failure message;
- at least one texel is lit.

I compiled the committed test (`git show HEAD:src/test/java/.../GlowMaskTest.java`) in scratch against JUnit 5.11.4 from the Gradle cache, and ran it through `LauncherFactory`. The classpath held the real `exoframe.png` and a mutated `exoframe_glowmask.png`:

| mutation | result |
|---|---|
| M0: the committed mask | 4/4 pass |
| M1: `exoframe.png` copied as the mask (the suit texture) | **4/4 pass** |
| M2: three lamp texels turned off | 4/4 pass |
| M3: one non-lamp texel lit, copied from the atlas (u=0, v=0) | 4/4 pass |
| M4: lamp texel moved from (66,0) onto the non-lamp texel (0,0) | FAIL `litTexelsCopyTheOpaqueAtlas`: "mask texel at u=0, v=0 is lit with RGB 780E0A, but the atlas has ARGB FF25262B there" |
| M5a: opaque black on a non-black opaque texel | FAIL `litTexelsCopyTheOpaqueAtlas` |
| M5b: opaque black on one of the atlas's three opaque pure-black texels (340,420) | 4/4 pass |
| M6: mask 512x511 | FAIL `maskHasTheAtlasSize`: "expected: <512> but was: <511>" |

The atlas's alpha is only 0 or 255 (96683 opaque texels). The mask lights 848, all equal to the atlas. That is why M1 passes. See B2.

#### 6. The documents: true except B1, B4 (rule wording) and B5

- **Step 8 greps.**
  - `grep -rn 'una sola passata\|strato luminoso di GeckoLib' src docs/compat.md docs/arte tools` finds nothing (exit 1).
  - `grep -rn 'AutoGlowing' src docs/compat.md docs/arte tools` finds `SuitRendererImpl.java:173-174` (the `GlowLayer` Javadoc) and `docs/compat.md:200`, the one sentence that says why it is not used.
  - Outside these paths, `glowmask`, `maschera luminosa` and `AutoGlowing` appear only in `tools/README.md`, `tools/art` (generator and previews) and `docs/arte`, all consistent.
- **`docs/compat.md:199-212`**, checked against the code and the bytecode above. All true:
  - the second pass;
  - `reRender` → `preRender` → the visibility of the draw in progress, and the tints;
  - `getRenderType` (`armorCutoutNoCull`) and `getRenderColor` (white), `FULL_BRIGHT` and `NO_OVERLAY`;
  - the precondition, and `endBatch` only on a `BufferSource`, with `OutlineBufferSource`;
  - "chiuso su 1.21.1, diventato quello delle luci su 1.20.1";
  - the null guard and the exception path;
  - why not `AutoGlowing*`;
  - the decision-6 limits, "Differenze chiuse", "Condizione" and the table row.

  The exception is the last sentence of `:200` (B1).
- **Javadoc.** `SuitRenderer.java:22-26` (`render`) is true; the `renderArm` Javadoc ("Come render") covers the lamps. The `SuitRendererImpl` class Javadoc (`:47-62`) and the `GlowLayer` Javadoc (`:164-178`) are true, but "uno strato nuovo va aggiunto prima" covers only the mod's own layers (B3), and the error path is in B6.
- **`docs/arte/README.md:119`** is true.
- **`tools/art/README.md:35-48`** is true, except one ambiguous "suo" (B5). The repaint rule matches decision 6: a missing-texture checkerboard on the whole suit, because that texture is opaque and the lamp pass is cutout.
- **`tools/client/README.md:203-217`.** Every number matches my re-measure, the duration matches the report, and the 260/56 and 32 qualifiers hold.
- **`m4d_shots.sh:120-138`.** The values and boxes match.

### Issues

#### Critical

None.

#### Important

**B1, Important, `docs/compat.md:200` (the last two sentences of "Passata delle luci"): the real-client claim covers draws the sequence does not test.**

- **What is wrong.** The text says the lights are in every draw of the suit, "la tuta indossata (terza persona e inventario), il telaio piazzato, il braccio in prima persona, l'anteprima della stazione", then "Lo prova nel client vero `tools/client/m4d_shots.sh`, sulle quattro varianti".
  - The sequence draws neither the inventory nor the station preview.
  - It checks the first-person arm only for absence: with the layer, `buio-prima` is pixel-identical to the no-layer shot (`arm_measure.sh differenza` gives `pixel=0`).
  - Its own header says "Non prova: ... le luci della tuta nell'inventario e nell'anteprima della stazione; la spia dell'avambraccio in prima persona" (`tools/client/m4d_shots.sh:78-79`), and so does `tools/client/README.md:215`.
- **Failure scenario.** A later part trusts compat.md, takes m4d as coverage of the inventory or the preview, and changes one of those draws without the checklist.
- **Fix.** "Lo prova nel client vero `tools/client/m4d_shots.sh`, sulle quattro varianti, per la tuta indossata in terza persona e il telaio piazzato; il braccio in prima persona solo per assenza (nessuna luce fuori posto); l'inventario, l'anteprima della stazione e la spia dell'avambraccio li guarda la checklist della parte 4d (l'anteprima anche `m4a_shots.sh`, al pixel)."

#### Minor

**B2, Minor, `src/test/java/com/toxineren/exoframes/art/GlowMaskTest.java:22-81`: the test passes with the suit texture as the mask.**

- **What is wrong.** All four tests pass when `exoframe_glowmask.png` is a copy of `exoframe.png` (M1), when lamp texels are dropped (M2), and when non-lamp texels copied from the atlas are lit (M3).
- **Failure scenario.** A change to `tools/art/paint.py` lights the wrong material, or every material. It passes `check_art.sh` (which regenerates from the generator), the 411 JUnit tests and the build. In the game the lamp pass then redraws the whole suit at full light, so the whole suit glows at night. Only the real-client `ossa` check (the bare frame's visor) would catch it.
- **Context.** Design decision 2 asked for exactly the two properties, so this is a strengthening, not a spec gap.
- **Fix.** Add `maskLightsOnlyTheLamps`, which counts the lit texels and expects 848, with a message to update it with the art ("regenerate with python3 tools/art/build.py and update"). If a fixed number is unwelcome, assert an upper bound instead, for example under 2% of the atlas's opaque texels (today 848/96683 = 0.88%), which already fails M1.

**B3, Minor, `SuitRendererImpl.java:75-76` and `:179-206`, `docs/compat.md:201-209`: layers that other mods add through GeckoLib's compile-layers event run after `GlowLayer`.**

`GeoRenderLayersContainer.getRenderLayers()` fires `CompileRenderLayers` at the first draw, after the constructor's `addRenderLayer`. "L'ultimo strato" therefore holds only for the mod's own layers. Two failures follow, and neither is documented.

- **(a) A layer that writes into the passed `buffer`.**
  - On 1.21.1 that builder is built, and `beginVertex` throws `IllegalStateException("Not building!")` every frame. `SuitDraw` or `FirstPersonArm` log it once ("Suit rendering failed"). The other mod's layer, `postRender` and the `Armor.Post` event are skipped.
  - On 1.20.1 nothing is thrown. The ended shared builder accepts the vertices (`vertex` and `endVertex` have no `building` check), and the next `begin` keeps them. They are drawn silently in the next non-fixed batch, with that batch's texture and shader, as garbage.
- **(b) A layer whose `preRender` hides suit bones, or an `Armor.Pre` listener that does.** An example is GeckoLib's own `BoneFilterGeoLayer` or `FastBoneFilterGeoLayer`, added to every armour renderer to hide helmets. Both override `preRender` and apply a caller-supplied consumer to the bones, in 4.8.4 and 4.9.3; the `BoneFilterGeoLayer` Javadoc calls it "useful for enabling or disabling bone rendering based on arbitrary conditions". `reRender` → `preRender` → `applyBoneVisibilityBySlot` re-applies the `SuitView` to every bone of `SuitBoneRules.BONES`. The lit texels of the hidden bones are then drawn: a lamp or a visor glass floating with no piece, a wrong light in the sense of decision 5.

**Fix.**
- Add one item to "Limiti delle luci", and one clause to the `GlowLayer` Javadoc, covering (a) and (b).
- Route both to the Task 3 checklist with the owner's mods.
- Optionally fix (a) on both versions by keeping `GlowLayer` last, for example by overriding `getRenderLayers()` to move it to the end of the list once the event has run.

**B4, Minor, `tools/client/m4d_shots.sh:120-126` and the threshold sentence of `tools/client/README.md:213`: `LUCI_RETRO_MIN` comes from 2771 but also serves `notte`, measured at 2745 on 1.21.1-neoforge.**

- **What is wrong.** The rule (half, rounded down to the ten) and the convention the client README states for m4c (`:195`, "la più piccola, se una soglia serve a più misure") give 1370, not 1380.
- **Failure scenario.** None in practice: 2745 against 1380. The threshold simply does not follow the written rule.
- **Fix.** Set 1370 with "(la più piccola: notte, 2745)", or say in the comment that `notte` reuses the threshold measured from behind by day, in the box and after F3+T.

**B5, Minor, `tools/art/README.md:47`: "con i colori e nei posti del suo atlante" reads as the repainter's atlas.**

- **What is wrong.** The phrase follows two uses of "suo" that mean the repainter's atlas ("del suo atlante", "copiati dal suo atlante"). The meaning is the mod's atlas: without their own mask, the mod's lamps stay at the mod atlas's places and colours.
- **Failure scenario.** Read the natural way, the sentence is false. The implementer noticed it in self-review and left it as committed.
- **Fix.** "con i colori e nei posti dell'atlante della mod".

**B6, Minor, `SuitRendererImpl.java:175-177`, `client/SuitDraw.java:16-17`, `client/FirstPersonArm.java:185-186`: a failure in the lamp pass happens after the suit batch is drawn.**

- **What is wrong.** `bufferSource.getBuffer(glow)` is evaluated before the `reRender` call is linked or run, and asking for that buffer draws the suit batch. An exception in the lamp pass therefore leaves the suit on screen without lamps. That is not what `SuitDraw` says ("il fotogramma prosegue senza la tuta").
- **Failure scenario.** A `LinkageError` from a GeckoLib build whose `reRender` differs, or any runtime exception inside the re-render. In first person, `onHandPrepared` then returns false, and the vanilla arm is drawn over the suit arm every frame, logged once. The `GlowLayer` Javadoc's "come una del disegno della tuta" hides this difference.
- **Fix.** No code change needed:
  - add one clause to the `GlowLayer` Javadoc: "la tuta resta disegnata, senza luci; in prima persona il gioco disegna anche il suo braccio";
  - change `SuitDraw`'s class Javadoc to "senza la tuta o senza le sue luci".

### Assessment

The layer is correct on both GeckoLib versions and the four variants:
- same render type, colour and overlay as the suit pass, at full light;
- a flush right after `reRender` that keeps the suit-then-lamps order in vanilla, and is consistent with ImmediatelyFast's main-branch source (the 1.20.1 and 1.21.1 builds are for the PC checklist);
- the only new Stonecutter condition, in the file's form;
- no draw of the suit left without lamps.

Every measured number and all twelve reference shots reproduce exactly. The night count comes from edge pixels, and the box's darker lamps come from vanilla's vignette, not from the layer. B1 is a one-sentence fix. B2 to B6 are for the coordinator to take or to route to Task 3; B3 includes a correction to the implementer's concern 3 for 1.20.1.

**Task quality:** Needs fixes

Web sources, ImmediatelyFast, read for check 2:
- [README](https://github.com/RaphiMC/ImmediatelyFast)
- [BatchableBufferSource.java](https://github.com/RaphiMC/ImmediatelyFast/blob/main/common/src/main/java/net/raphimc/immediatelyfast/feature/core/BatchableBufferSource.java)
- [MixinVertexConsumerProvider.java](https://github.com/RaphiMC/ImmediatelyFast/blob/main/common/src/main/java/net/raphimc/immediatelyfast/injection/mixins/core/MixinVertexConsumerProvider.java)
