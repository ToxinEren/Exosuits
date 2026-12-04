# Task 2 report: the glow layer on the four variants

**Status:** DONE_WITH_CONCERNS (none blocking; see Concerns)

**Commit:** `36625d2 feat: le luci della tuta accese al buio, con uno strato della mod sulle quattro varianti`
(signed by the environment, ends with the two attribution lines, not pushed). The branch moved while I worked: HEAD
was `a1eac53` when I committed (two coordinator commits on top of BASE `da5148d`, both only in `docs/memoria/`). My
commit sits on top of them and touches nothing there. `stonecutter active "1.21.1-neoforge"` is unchanged. The tree is
clean after the commit.

## What I implemented

- **`SuitRendererImpl`**:
  - `GLOW_TEXTURE = Ids.of("textures/entity/exoframe_glowmask.png")`.
  - The nested `private static final class GlowLayer extends GeoRenderLayer<SuitModelItem>`, added in the constructor
    right after `super(new SuitModel())`. The line above `addRenderLayer` says it stays the last layer.
  - `GlowLayer.render` returns when `renderType` is null. Otherwise it takes the render type from
    `getRenderer().getRenderType(animatable, GLOW_TEXTURE, bufferSource, partialTick)` and the colour from
    `getRenderer().getRenderColor(animatable, partialTick, packedLight)`.
  - It calls `reRender(bakedModel, poseStack, bufferSource, animatable, glow, bufferSource.getBuffer(glow), partialTick,
    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color)`. Then it calls `endBatch(glow)` only when the buffer
    is a `MultiBufferSource.BufferSource`.
  - The only new Stonecutter condition is the colour arguments: `color.argbInt()` under `//? if >=1.21 {`, the four
    `get*Float()` in the commented branch. The generated sources have the four-float call active on both 1.20.1
    variants and `argbInt()` on both 1.21.1 variants.
  - Javadoc of `GlowLayer`, in Italian with ASCII apostrophes, citing design M4 §16. It covers why it works, the
    precondition (suit batch drawn when the lamp buffer is requested, lamp batch drawn at once by `endBatch`), why it
    is the last layer, never `AutoGlowingGeoLayer`/`AutoGlowingTexture` (also not in the future), and that an
    exception reaches `SuitDraw`/`FirstPersonArm` (`Suit rendering failed`).
  - The class Javadoc: "Comportamento" now describes the two passes, and "Differenze chiuse" adds the colour of
    `reRender`.
- **`SuitRenderer.render` Javadoc**: no more "una sola passata". The lamps are lit in the dark (design M4 §16), and
  the visibility rule holds for the lamps too (a hidden bone is not lit).
- **`GlowMaskTest`** (new, next to `ExoframeGeometryTest`) has four tests: `maskHasTheAtlasSize`,
  `maskAlphaIsZeroOrOpaque`, `litTexelsCopyTheOpaqueAtlas` (the message names u and v) and `maskLightsSomeTexels`.
  It reads both PNGs from the classpath with `ImageIO`. Assertion messages are in English.
- **`docs/compat.md`, `SuitRenderer` section**:
  - "A cosa serve" now names the second pass.
  - A new bullet, "Passata delle luci (design §16)". It covers decision 1: type and colour from the renderer,
    `endBatch` only on a `BufferSource` (`OutlineBufferSource` keeps the vanilla order), and the last layer. It also
    says that visibility is applied again, gives the mask properties with `GlowMaskTest`, the null guard and the
    exception path. It has the one sentence on why not `AutoGlowing*`, and says that every suit drawing has lights.
  - A new bullet, "Limiti delle luci (design §16, decisione 6)": face shading and the dark visor glass, Darkness,
    shader packs, mods that reorder draws or change state, the resource-pack repaint rule, the cost (2672/64 faces,
    the twenty-frame checklist, the one-fifth rule, never `setHidden`), armor stands and icons, the forearm lamp.
  - "Differenze chiuse", "Condizione" and the differences-table row now include the `reRender` colour arguments.
- **`docs/arte/README.md`**: the mask line. The renderer draws the mask at full light over the suit (design M4 §16);
  the line no longer says it is for GeckoLib.
- **`tools/art/README.md`**: the mask is used by the mod's `GlowLayer`, not by GeckoLib's layers (the name matches
  what they look for, but the mod does not use them). `GlowMaskTest` keeps its three properties fixed. A new
  paragraph gives the rule for whoever repaints the suit: their own mask, same size, lit texels copied from their
  atlas, alpha 0 or 255. Without it the mod's lamps stay on the new suit; an unreadable mask shows the checkerboard
  missing texture.
- **`tools/client/m4d_shots.sh`**:
  - The provenance comment now says the thresholds come from this sequence on 1.21.1-neoforge, the same on the other
    variants and in the spike unless stated.
  - Measured values per check, including notte (2745/2756) and nudo (450/451/449/446), with their boxes.
  - The duration: 236-249 s, of which 222-235 s is `client_shot.sh`.
  - The threshold values are unchanged: the rule gives the same numbers (1380, 100, 220, 30, 10).
- **`tools/client/README.md`**:
  - The table of nine checks has the numbers measured on the four variants.
  - The provenance paragraph is updated.
  - The "0 luci e 0 pixel chiari" sentence is rewritten with the qualifier (details under Self-review).
  - A pointer to the reference shots is added.
  - The duration in "Quanto dura" covers the four variants.
- **`docs/test-in-gioco/m4d-screenshot/`**: twelve reference shots, `<variante>-<scatto>.png` for 1.20.1-forge and
  1.21.1-neoforge × `buio-retro`, `buio-fronte`, `buio-fronte-rotto`, `buio-fronte-nudo`, `buio-telaio`,
  `notte-retro`.
  - Copied from the green runs and stripped of metadata (chunks IHDR IDAT IEND only; pixel-identical to the
    originals, AE=0).
  - I looked at each pair: lamps in place, visor glass dark green with its highlight, fewer chest lamps in `rotto`,
    no visor on the bare frame, the placed frame lit, the night suit square from behind. The two versions look
    identical.

## Tests and results

**Focused test (Step 2).** `./gradlew --console=plain :1.21.1-neoforge:test --tests
'com.toxineren.exoframes.art.GlowMaskTest'` gave `BUILD SUCCESSFUL`, tests="4" failures="0".

Mutation check: I mutated the mask in place in the source tree
(`src/main/resources/assets/redstone_exoframes/textures/entity/exoframe_glowmask.png`), ran the same focused test,
then restored it with `git checkout --`. Its sha256 (`df4b2af9...`) matches the original and the tree is clean.

| Mutation | Result |
|---|---|
| A: alpha 127 at (3,1), RGB 010203 at lit (66,0) | `litTexelsCopyTheOpaqueAtlas` failed with `mask texel at u=66, v=0 is lit with RGB 010203, but the atlas has ARGB FF780E0A there (...)`. `maskAlphaIsZeroOrOpaque` failed with `mask texel at u=3, v=1 has alpha 127, neither 0 nor 255`. |
| B: fully transparent, 511 wide | `maskHasTheAtlasSize` failed with `mask width (the atlas is 512 wide) ==> expected: <512> but was: <511>`. `maskLightsSomeTexels` failed with `the mask lights no texel: every alpha is 0`. |

**Four variants (Step 4 and end of task).** The Global Constraints build+collectJar command gives `BUILD SUCCESSFUL`.
At the end every task was UP-TO-DATE: the tests had already run on identical inputs.

JUnit count per variant: 1.20.1-forge 411, 1.20.1-fabric 411, 1.21.1-fabric 411, 1.21.1-neoforge 411. That is
0 failures, errors or skips, and `GlowMaskTest` tests="4" on each variant.

**Real client, nine checks.** Each variant ran `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante>
<cartella>`, one at a time. All four exited 0 with nine `ok` and the `OK` line.

| Check | 1.21.1-neoforge | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric |
|---|---|---|---|---|
| giorno: luce-retro | 2771 (152x125+404+310) | 2771 | 2771 | 2771 |
| luci: buio-retro / luce-retro | 2771 / 2771 | 2771 / 2771 | 2771 / 2771 | 2771 / 2771 |
| fronte: buio-fronte | 209 (22x24+556+349) | 209 | 209 | 209 |
| stati: rotto / integro | 160 (24x28+571+363) / 209 | 160 / 209 | 160 / 209 | 160 / 209 |
| ossa: visor integro / visor nudo / luci nudo | 30 (6x5+462+270) / 0 / 450 (236x188+362+234) | 30 / 0 / 451 (237x188+362+234) | 30 / 0 / 449 (237x188+362+234) | 30 / 0 / 446 (226x191+368+234) |
| prima: whole shot / HUD_RECT | 32 / 32 (both 4x8+142+486) | 32 / 32 | 32 / 32 | 32 / 32 |
| ricarica: reload lines / ricarica-retro / buio-retro / visor | 1 / 2771 / 2771 / 30 | 1 / 2771 / 2771 / 30 | 1 / 2771 / 2771 / 30 | 1 / 2771 / 2771 / 30 |
| telaio: buio-telaio | 72 (12x14+524+273) | 72 | 72 | 72 |
| notte: notte-retro | 2745 (153x125+403+310) | 2756 (152x125+404+310) | 2756 (152x125+404+310) | 2745 (153x125+403+310) |
| total time / of which client_shot.sh | 238 s / 225 s | 249 s / 235 s | 237 s / 223 s | 236 s / 222 s |

Where a box is not repeated, it is the same as the 1.21.1-neoforge box.

Run folders:
- 1.21.1-neoforge: <scratchpad>/m4d-n21-j9IP
- 1.20.1-forge: <scratchpad>/m4d-f20-WLau
- 1.20.1-fabric: <scratchpad>/m4d-fa20-ghCy
- 1.21.1-fabric: <scratchpad>/m4d-fa21-fXxg

Full outputs: <scratchpad>/t2-m4d/run-{n21,f20,fa20,fa21}.out.

- **`prima`, both numbers:** on every variant, 32 on the whole shot and 32 in HUD_RECT, all in 4x8+142+486 (the
  HUD cell icon). The difference is 0, so no lamp red appears outside the suit HUD.
- **`notte`:** 2745 on both 1.21.1 variants, box 153x125+403+310. 2756 on both 1.20.1 variants, box
  152x125+404+310. The dispatch expected about 2771 plus a few dozen dim-red pixels; the count is instead slightly
  below the box count, about 1%. What I measured:
  - **No extra pixels.** The 48 dim-red pixels of the no-layer night shot (`152x2+404+310`, the lamps' top faces)
    are all among the lit pixels of the with-layer night shot: 48 of 48 on 1.21.1-neoforge and on 1.20.1-forge. With
    the layer, those two rows hold 52-53 lamp pixels at night against 54 in the box. They are already in the count,
    so a count at or below 2771 is the expected result.
  - **Edges only.** I compared `buio-retro` and `notte-retro` pixel by pixel. On 1.21.1-neoforge 2703 lamp pixels
    are in both shots, 68 only in the box and 42 only at night. On 1.20.1-forge 2723 are in both, 48 only in the box
    and 33 only at night.
  - Every differing pixel is on the edge of the lit area (68/68 and 42/42 on 1.21.1-neoforge; 47/48 and 33/33 on
    1.20.1-forge). For example, 555,310 is lamp red in the box and night sky at night.
  - In the overlap most colours differ by 0-3 levels: the lamps are as bright at night as in the box. On 1.21.1 the
    lamp box also moves by one pixel; on 1.20.1 the box does not move and only edge pixels change.
  - Shots: `<folder>/notte-retro.png` and `<folder>/buio-retro.png`.
  - The threshold has 2x margin. The spike has no night shot to compare with.
- **Comparison with the spike, 1.21.1-neoforge** (`prova-con-strato`, same measures and boxes): `luce-retro`,
  `buio-retro` and `ricarica-retro` are 2771; `buio-fronte` 209; `rotto` 160; `telaio` 72; `prima` 32/32; visor
  integro 30, nudo 0, `ricarica-fronte` 30. All are identical except the bare frame:
  - Bare frame: 450 here vs 449 in the spike (box 236x188 vs 237x188).
  - The 57 differing lamp pixels are all in y 408-419, at x 368-375 and x 584-598: the forearm lamps, which move a
    few pixels from run to run (the spike already saw 445-452).
  - Shots: `.../m4d-n21-j9IP/buio-fronte-nudo.png` vs
    `.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/prova-con-strato/buio-fronte-nudo.png`.
  - 1.20.1-forge is 451 here vs 452 in the spike (the value the spike recorded). I infer the same cause: the spike
    folder has only the 1.21.1-neoforge shots, so I did not diff this pair pixel by pixel.
- **Logs:**
  - Each run's log check says `nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti`.
  - `Suit rendering failed` 0 and `Suit geometry has no bones` 0 on all four.
  - Sampler2 WARN twice per run on all four; `Reloaded resource packs` once.
  - The only mod-named ERROR is the known `No data fixer registered for exoframe`, once per log on the two Fabric
    variants, which the client README lists as expected.
- **Looked at:** contact sheets of every run and per-shot comparison sheets of the reference pairs
  (<scratchpad>/t2-m4d/sheet-*.png and
  .../t2-m4d/look/). The lamps are red and in place on 1.20.1 too, nothing is lit on hidden bones, and the day shots
  match the earlier ones.
- **After the last edit of `m4d_shots.sh`:** I re-ran `M4D_SOLO_CONTROLLI=1 EXO_ACCEPT_EULA=true bash
  tools/client/m4d_shots.sh <variante> <cartella>` on the four folders. Each gives the same nine `ok` lines as the
  table and `OK <variante>`, exit 0.

**End-of-task commands, on the final tree:**

| Command | Result |
|---|---|
| build + collectJar (four variants) | `BUILD SUCCESSFUL` |
| JUnit count | 411 ×4 |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/run_gametests.sh` (132 s, exit 0) | four lines `OK <variante>: 256 test obbligatori passati, nessun avviso fuori elenco` |

**Step 8 greps:**
- `grep -rn 'una sola passata\|strato luminoso di GeckoLib' src docs/compat.md docs/arte tools` finds nothing (exit
  1).
- `grep -rn 'AutoGlowing' src docs/compat.md docs/arte tools` finds two hits. The first is
  `SuitRendererImpl.java:173-174`, the `GlowLayer` Javadoc. The second is `docs/compat.md:200`, one sentence: "Il
  renderer non usa `AutoGlowingGeoLayer` né `AutoGlowingTexture` di GeckoLib, e non va fatto nemmeno in futuro,
  perché ...".

## TDD Evidence

**RED, before the change.** This part's failing proof is `m4d_shots.sh` on this branch without the layer. Task 1 ran
it on the real client (`EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge
<scratchpad>/fix7-6hYH`, exit 1, 243 s). I re-checked
those no-layer shots with the final script:

```
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix7-6hYH
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
KO luci: buio-retro luci=0 riquadro=0x0+0+0; luce-retro luci=2771 riquadro=152x125+404+310 (atteso buio >= 1380 in 960x440+0+0 e |buio - giorno| <= giorno / 20: al buio le luci di giorno)
KO fronte: buio-fronte luci=0 riquadro=0x0+0+0 (atteso luci >= 100 in 960x440+0+0: le luci di fronte, al buio)
KO stati: buio-fronte-rotto luci=0 riquadro=0x0+0+0; buio-fronte luci=0 riquadro=0x0+0+0 (atteso 0 < rotto < integro in 960x440+0+0: nello stato 3 alcune spie sono spente)
KO ossa: visiera di buio-fronte chiari=0 riquadro=0x0+0+0; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=0 riquadro=0x0+0+0 (atteso chiari >= 10 dell'integro e 0 del nudo in 80x12+440+266 (senza elmo nessuna visiera accesa); luci del nudo >= 220 in 960x440+0+0 (le luci del telaio))
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
KO ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=0 riquadro=0x0+0+0; buio-retro luci=0 riquadro=0x0+0+0; visiera di ricarica-fronte chiari=0 riquadro=0x0+0+0 (atteso una riga; ricarica >= 1380 in 960x440+0+0 e |ricarica - buio| <= buio / 20; chiari >= 10 in 80x12+440+266: dopo F3+T le luci restano accese)
KO telaio: buio-telaio luci=0 riquadro=0x0+0+0 (atteso luci >= 30 in 960x440+0+0: le luci del telaio piazzato, al buio)
KO notte: notte-retro luci=48 riquadro=152x2+404+310 (atteso luci >= 1380 in 960x440+0+0: di notte, all'aperto, le luci accese come nella scatola)
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1
```

**GREEN, after the change**, one real-client run per variant.

```
$ EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/m4d-n21-j9IP
[225s] log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti
[225s] fatto in 225 s, chiusura
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
ok luci: buio-retro luci=2771 riquadro=152x125+404+310; luce-retro luci=2771 riquadro=152x125+404+310
ok fronte: buio-fronte luci=209 riquadro=22x24+556+349
ok stati: buio-fronte-rotto luci=160 riquadro=24x28+571+363; buio-fronte luci=209 riquadro=22x24+556+349
ok ossa: visiera di buio-fronte chiari=30 riquadro=6x5+462+270; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=450 riquadro=236x188+362+234
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=2771 riquadro=152x125+404+310; buio-retro luci=2771 riquadro=152x125+404+310; visiera di ricarica-fronte chiari=30 riquadro=6x5+462+270
ok telaio: buio-telaio luci=72 riquadro=12x14+524+273
ok notte: notte-retro luci=2745 riquadro=153x125+403+310
OK 1.21.1-neoforge: scatti in <scratchpad>/m4d-n21-j9IP
exit=0 seconds=238

$ EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.20.1-forge <scratchpad>/m4d-f20-WLau
[235s] log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti
[235s] fatto in 235 s, chiusura
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
ok luci: buio-retro luci=2771 riquadro=152x125+404+310; luce-retro luci=2771 riquadro=152x125+404+310
ok fronte: buio-fronte luci=209 riquadro=22x24+556+349
ok stati: buio-fronte-rotto luci=160 riquadro=24x28+571+363; buio-fronte luci=209 riquadro=22x24+556+349
ok ossa: visiera di buio-fronte chiari=30 riquadro=6x5+462+270; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=451 riquadro=237x188+362+234
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=2771 riquadro=152x125+404+310; buio-retro luci=2771 riquadro=152x125+404+310; visiera di ricarica-fronte chiari=30 riquadro=6x5+462+270
ok telaio: buio-telaio luci=72 riquadro=12x14+524+273
ok notte: notte-retro luci=2756 riquadro=152x125+404+310
OK 1.20.1-forge: scatti in <scratchpad>/m4d-f20-WLau
exit=0 seconds=249

$ EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.20.1-fabric <scratchpad>/m4d-fa20-ghCy
[223s] log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti
[223s] fatto in 223 s, chiusura
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
ok luci: buio-retro luci=2771 riquadro=152x125+404+310; luce-retro luci=2771 riquadro=152x125+404+310
ok fronte: buio-fronte luci=209 riquadro=22x24+556+349
ok stati: buio-fronte-rotto luci=160 riquadro=24x28+571+363; buio-fronte luci=209 riquadro=22x24+556+349
ok ossa: visiera di buio-fronte chiari=30 riquadro=6x5+462+270; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=449 riquadro=237x188+362+234
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=2771 riquadro=152x125+404+310; buio-retro luci=2771 riquadro=152x125+404+310; visiera di ricarica-fronte chiari=30 riquadro=6x5+462+270
ok telaio: buio-telaio luci=72 riquadro=12x14+524+273
ok notte: notte-retro luci=2756 riquadro=152x125+404+310
OK 1.20.1-fabric: scatti in <scratchpad>/m4d-fa20-ghCy
exit=0 seconds=237

$ EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-fabric <scratchpad>/m4d-fa21-fXxg
[222s] log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti
[222s] fatto in 222 s, chiusura
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
ok luci: buio-retro luci=2771 riquadro=152x125+404+310; luce-retro luci=2771 riquadro=152x125+404+310
ok fronte: buio-fronte luci=209 riquadro=22x24+556+349
ok stati: buio-fronte-rotto luci=160 riquadro=24x28+571+363; buio-fronte luci=209 riquadro=22x24+556+349
ok ossa: visiera di buio-fronte chiari=30 riquadro=6x5+462+270; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=446 riquadro=226x191+368+234
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=2771 riquadro=152x125+404+310; buio-retro luci=2771 riquadro=152x125+404+310; visiera di ricarica-fronte chiari=30 riquadro=6x5+462+270
ok telaio: buio-telaio luci=72 riquadro=12x14+524+273
ok notte: notte-retro luci=2745 riquadro=153x125+403+310
OK 1.21.1-fabric: scatti in <scratchpad>/m4d-fa21-fXxg
exit=0 seconds=236
```

(`exit=... seconds=...` is my wrapper's line. The `[..s]` lines are the last two progress lines of
`client_shot.sh`.)

## Files changed (commit 36625d2)

- `src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java`: the layer, the field, the
  constructor line and both Javadocs.
- `src/main/java/com/toxineren/exoframes/compat/client/SuitRenderer.java`: the `render` Javadoc.
- `src/test/java/com/toxineren/exoframes/art/GlowMaskTest.java` (new).
- `docs/compat.md`: the `SuitRenderer` section and the row in the differences table.
- `docs/arte/README.md`: the mask line.
- `tools/art/README.md`: the mask bullet and the repaint rule.
- `tools/client/m4d_shots.sh`: comments with the measured values and the duration. The threshold values are
  unchanged.
- `tools/client/README.md`: the m4d table, the paragraphs after it, and "Quanto dura".
- `docs/test-in-gioco/m4d-screenshot/`: 12 PNG files, 884 KB.

## Self-review

- **The brief's Interfaces section** (exact field, nested class and constructor placement) is followed verbatim.
  There is no `armorCutoutNoCull` or white in the code, and no `AutoGlowing*` use.
- **The Stonecutter condition** is the only one added, in the file's own form, as the brief requires.
- **check_sources rules 4, 7 and 8:** the test uses only `java.awt`/`javax.imageio`, with no client packages and no
  directives. `check_sources` OK.
- **Java lines** are all at most 120 characters, checked by character count (`§` is two bytes, so the first `awk`
  count was wrong; I reflowed three lines). The Markdown files keep their existing convention: one-line paragraphs in
  `compat.md` and the client README, wrapped at 120 in `tools/art/README.md`. `.sh` comments are ASCII.
  `git diff --check` is clean and `bash -n m4d_shots.sh` passes.
- **Content:**
  - Comments and Javadoc are in Italian with ASCII apostrophes and cite "design M4 §16".
  - No plan, task, ledger or review is cited. I reworded one `compat.md` limit sentence that copied the design's "il
    primo task della parte dopo" to "la parte dopo comincia facendo ...".
  - No model or vendor names, no personal data.
- **The README "0 luci e 0 pixel chiari" sentence** now says where the zeros hold: 0 lamps in SCENE_RECT in every box
  shot, and 0 bright pixels in VISOR_RECT in every third-person box shot. Elsewhere they do not hold:
  - Every box shot has the 32 HUD-cell lamp pixels (`4x8+142+486`), with and without the layer.
  - The first-person shots keep 260 bright pixels in the scene, 56 of them in the visor box. The 260 are the
    crosshair (68) and the helmet vignette's glints in the two upper corners (192). The 56 are the crosshair.
  - I re-measured all of these on the no-layer run `fix7-6hYH`, for every box shot.
- **Extra README sentence:** I added a pointer to the reference shots, which the earlier parts' paragraphs also have.
- **The night wording** in `m4d_shots.sh` and the README was first "i bordi spostati di un pixel". I changed it to
  "salvo qualche decina di pixel ai bordi", which is true on both versions: the 1.20.1 box does not move, but its edge
  pixels do.
- **Two wording nits left as committed** (not wrong, not worth a second commit; I will fold them into a new commit if
  review asks):
  - `tools/art/README.md`: in "con i colori e nei posti del suo atlante", "suo" means the mod's atlas, right after
    two uses of "suo" for the repainter's atlas.
  - `tools/client/README.md`: "restano 260 pixel chiari nella scena" is the no-layer figure, as its sentence says.
    With the layer, `buio-telaio` measures 381, because the placed frame is lit; `buio-prima` stays at 260.

## Concerns

None blocking. For the reviewer:
1. **`notte`** is 2745/2756, slightly under the box count (2771), not above it as the dispatch expected. The 48
   no-layer dim-red pixels are already among the lit ones (48/48), and every differing pixel is on the edge of the lit
   area. It is far above the threshold of 1380.
2. **Bare frame:** 450/451/449/446 against the spike's 449/452. The forearm lamps move a few pixels from run to run,
   inside the spike's 445-452 range.
3. **Other mods' GeckoLib layers.** GeckoLib fires its compile-layers event when a renderer's layers are first
   built, and another mod could append a layer to every armour renderer there. It would come after `GlowLayer` and
   receive the suit's `buffer`. That buffer is closed on 1.21.1 and is the lamp buffer on 1.20.1. A layer that
   requests its own buffer is unaffected. A layer that writes into the passed `buffer` would fail, with the exception
   logged once by `SuitDraw`/`FirstPersonArm`. The design's "last layer" rule covers only the mod's own layers, so I
   made no change. The coordinator could route this into Task 3's PC checklist, run with the owner's mods.

## Fix round 1

**Finding B1** (Important), `docs/compat.md:200`, the end of "Passata delle luci": the text said the real-client
sequence proves the lights in every draw of the suit. The sequence draws neither the inventory nor the station
preview, and it checks the first-person arm only for absence.

**Change.** In `docs/compat.md` I replaced only the sentence "Lo prova nel client vero `tools/client/m4d_shots.sh`,
sulle quattro varianti." with the reviewer's text, verbatim. The sentence before it, on the layer being in every draw
by construction, is unchanged, and so are the review's Minor notes. No code, script or other file changed, so no build
and no client run.

New end of the bullet (`sed -n '200p' docs/compat.md`, from "Le luci ci sono"):

```
Le luci ci sono in ogni disegno della tuta, perché lo strato sta nel renderer unico: la tuta indossata (terza persona e inventario), il telaio piazzato, il braccio in prima persona, l'anteprima della stazione. Lo prova nel client vero `tools/client/m4d_shots.sh`, sulle quattro varianti, per la tuta indossata in terza persona e il telaio piazzato; il braccio in prima persona solo per assenza (nessuna luce fuori posto); l'inventario, l'anteprima della stazione e la spia dell'avambraccio li guarda la checklist della parte 4d (l'anteprima anche `m4a_shots.sh`, al pixel).
```

**The three documents say the same thing.** The grep was for what the sequence proves and what it leaves to the
checklist:

```
--- m4d_shots.sh
3:# sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh e sul log del client. Prova lo strato
64:#                 schermo, e la spia dell'avambraccio resta fuori dall'inquadratura (design M4 par. 16): il controllo
65:#                 e' solo per assenza, e le pose che muovono il braccio sono nella checklist
78:# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); le luci della tuta nell'inventario e
79:# nell'anteprima della stazione; la spia dell'avambraccio in prima persona, fuori dall'inquadratura; la nebbia e gli
--- tools/client/README.md
199:È la prova nel client vero dello strato delle luci (design M4 §16): cella, spie e vetro della visiera della tuta accesi anche al buio, solo sulle ossa del disegno in corso. ...
208:il controllo è solo per assenza, e le pose che muovono il braccio sono nella checklist (`docs/test-in-gioco/m4d-grafica.md`) |
215:La sequenza non prova: il jar di produzione (qui gira l'ambiente di sviluppo); le luci della tuta nell'inventario e nell'anteprima della stazione; la spia dell'avambraccio in prima persona, fuori dall'inquadratura; ...
--- docs/compat.md
200:Lo prova nel client vero `tools/client/m4d_shots.sh`, sulle quattro varianti, per la tuta indossata in terza persona e il telaio piazzato; il braccio in prima persona solo per assenza (nessuna luce fuori posto); l'inventario, l'anteprima della stazione e la spia dell'avambraccio li guarda la checklist della parte 4d (l'anteprima anche `m4a_shots.sh`, al pixel).
201:anche nella checklist della parte 4d:
209:in prima persona la spia dell'avambraccio non entra nell'inquadratura degli scatti di `m4d_shots.sh`: la checklist chiede se si vede in una posa che alza l'avambraccio.
```

The sequence proves the worn suit in third person and the placed frame. It checks the first-person arm only for
absence. The inventory, the station preview and the forearm lamp go to the 4d PC checklist. (README lines 154 and
171, which the grep also matched, belong to the m3d and m4a sequences and are not shown.)

**Covering checks:**

```
$ grep -rn 'una sola passata\|strato luminoso di GeckoLib' src docs/compat.md docs/arte tools
exit=1
$ grep -rn AutoGlowing src docs/compat.md docs/arte tools | cut -c1-160
src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:173:     * buffer. Mai {@code AutoGlowingGeoLayer} ne' {@code AutoGlowingTexture}
src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:174:     * nome che {@code AutoGlowingTexture} cerca, e il suo ritaglio riportere
docs/compat.md:200:- **Passata delle luci (design §16):** il renderer ha un solo strato di GeckoLib, la classe annidata `GlowLayer` (`GeoRenderLayer<SuitModelI
exit=0
$ bash tools/check_sources.sh
OK sources
exit=0
$ git diff --check
exit=0
```

The `AutoGlowing` hits are the same as before: the `GlowLayer` Javadoc, and in `compat.md:200` the single sentence
that says why not.

**Commit:** `f3edbd2 docs: compat, le luci che m4d_shots.sh prova nel client vero e quelle che guarda la checklist
della 4d`. It changes `docs/compat.md` only (1 insertion, 1 deletion), is signed and ends with the two attribution
lines. It is on top of the coordinator's `docs/memoria` commits (HEAD was `e933f18`), and is not pushed. The tree is
clean, `docs/memoria/` is untouched and `stonecutter active "1.21.1-neoforge"` is unchanged.
