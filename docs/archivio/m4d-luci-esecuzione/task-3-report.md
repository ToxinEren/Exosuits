# Task 3 report: the earlier sequences with the glow layer, the station preview, the dedicated server, the PC checklist

**Status:** DONE_WITH_CONCERNS (no check failed anywhere; the concerns are one README number, the checklist's
additions, unverified Italian labels and a README sentence about a repaint-pack test, see the end)

**Commits** (signed by the environment, each ending with the two attribution lines, not pushed):
- `2dc8d54 docs: checklist della parte 4d (m4d-grafica.md): le luci della tuta sul PC`
- `2e310af docs: m4d-grafica.md, la regola del pacchetto di risorse che ridipinge la tuta` (a follow-up: the
  repaint-pack limit, which `docs/compat.md` and design §16 decision 6 say the checklist carries, was missing)

They sit on the coordinator's `docs/memoria` commits `a98d1f3`, `0995cd1`, `d3d7ee7`, which I did not touch. Tree
clean after the commits.

## What I implemented

- **Step 1**: the six earlier real-client sequences (`m3a`, `m3b`, `m3c`, `m3d`, `m4a`, `m4c`) on the four variants
  with the glow layer, one run at a time: 24 runs, 64 executions of `client_shot.sh`. Every run exits 0, every check
  is `ok`, every `log-check.txt` is empty, and every measured number is on its recorded value or range, except the m3c
  sprint distance (Concern 1).
- **Step 2**: the station preview against the 4a reference shots: the eight comparisons give `pixel=0
  riquadro=0x0+0+0`.
- **Step 3**: the dedicated server on the four variants: `Done (`, `stop`, Gradle exit 0, `check_log.py` silent with
  exit 0.
- **Step 4**: the PC checklist `docs/test-in-gioco/m4d-grafica.md` (new, 217 lines), in the form of `m4c-hud.md`.
- **Files clause**: `docs/test-in-gioco/m4c-hud.md` line 11, the GUI-scale menu path as the Italian game shows it
  (`Opzioni... → Grafica... → Scala, Options... → Video Settings... → GUI Scale`; only that path changed);
  `tools/client/README.md` line 99, the m3c sprint distance `misurati 9,38` → `misurati 9,15-9,38` (Concern 1).

## Step 1: the six earlier sequences on the four variants

Run folders: `<scratchpad>/t3/<seq>-<v>`, the full output
in `<seq>-<v>.out` beside each folder (n21 = 1.21.1-neoforge, f20 = 1.20.1-forge, fa20 = 1.20.1-fabric, fa21 =
1.21.1-fabric). Each run: `EXO_ACCEPT_EULA=true bash tools/client/<seq>_shots.sh <variante> <cartella>`, through the
wrapper `scratchpad/t3/run.sh`, which writes the command, the output and `exit=<code> seconds=<s>` to the `.out`.

| Sequence | 1.21.1-neoforge | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric |
|---|---|---|---|---|
| m3a (8 shots) | riepilogo 8 × `OK`, exit 0, 477 s | 8 × `OK`, exit 0, 508 s | 8 × `OK`, exit 0, 451 s | 8 × `OK`, exit 0, 450 s |
| m3b | `OK 1.21.1-neoforge: scatti in …/m3b-n21`, 125 s | `OK …`, 122 s | `OK …`, 114 s | `OK …`, 116 s |
| m3c | `OK 1.21.1-neoforge: scatti in …/m3c-n21`, 108 s | `OK …`, 114 s | `OK …`, 106 s | `OK …`, 107 s |
| m3d (14 checks) | 14 `ok`, `OK …`, 206 s | 14 `ok`, `OK …`, 217 s | 14 `ok`, `OK …`, 200 s | 14 `ok`, `OK …`, 194 s |
| m4a (8 checks) | 8 `ok`, `OK …`, 183 s | 8 `ok`, `OK …`, 156 s | 8 `ok`, `OK …`, 132 s | 8 `ok`, `OK …`, 132 s |
| m4c (17 checks) | 17 `ok`, `OK …`, 360 s | 17 `ok`, `OK …`, 375 s | 17 `ok`, `OK …`, 354 s | 17 `ok`, `OK …`, 354 s |

No check is `KO` anywhere, so there is no failing line to list. The literal summary line and the wrapper's last line
of each run (`<t3>` = `<scratchpad>/t3/`):

```
m3a-n21.out: === riepilogo 1.21.1-neoforge (477 s in tutto) | 8 righe OK, 0 FAIL | exit=0 seconds=477
m3a-f20.out: === riepilogo 1.20.1-forge (508 s in tutto) | 8 righe OK, 0 FAIL | exit=0 seconds=508
m3a-fa20.out: === riepilogo 1.20.1-fabric (451 s in tutto) | 8 righe OK, 0 FAIL | exit=0 seconds=451
m3a-fa21.out: === riepilogo 1.21.1-fabric (450 s in tutto) | 8 righe OK, 0 FAIL | exit=0 seconds=450
m3b-n21.out: OK 1.21.1-neoforge: scatti in <t3>/m3b-n21 | exit=0 seconds=125
m3b-f20.out: OK 1.20.1-forge: scatti in <t3>/m3b-f20 | exit=0 seconds=122
m3b-fa20.out: OK 1.20.1-fabric: scatti in <t3>/m3b-fa20 | exit=0 seconds=114
m3b-fa21.out: OK 1.21.1-fabric: scatti in <t3>/m3b-fa21 | exit=0 seconds=116
m3c-n21.out: OK 1.21.1-neoforge: scatti in <t3>/m3c-n21 | exit=0 seconds=108
m3c-f20.out: OK 1.20.1-forge: scatti in <t3>/m3c-f20 | exit=0 seconds=114
m3c-fa20.out: OK 1.20.1-fabric: scatti in <t3>/m3c-fa20 | exit=0 seconds=106
m3c-fa21.out: OK 1.21.1-fabric: scatti in <t3>/m3c-fa21 | exit=0 seconds=107
m3d-n21.out: OK 1.21.1-neoforge: scatti in <t3>/m3d-n21 | exit=0 seconds=206
m3d-f20.out: OK 1.20.1-forge: scatti in <t3>/m3d-f20 | exit=0 seconds=217
m3d-fa20.out: OK 1.20.1-fabric: scatti in <t3>/m3d-fa20 | exit=0 seconds=200
m3d-fa21.out: OK 1.21.1-fabric: scatti in <t3>/m3d-fa21 | exit=0 seconds=194
m4a-n21.out: OK 1.21.1-neoforge: scatti in <t3>/m4a-n21 | exit=0 seconds=183
m4a-f20.out: OK 1.20.1-forge: scatti in <t3>/m4a-f20 | exit=0 seconds=156
m4a-fa20.out: OK 1.20.1-fabric: scatti in <t3>/m4a-fa20 | exit=0 seconds=132
m4a-fa21.out: OK 1.21.1-fabric: scatti in <t3>/m4a-fa21 | exit=0 seconds=132
m4c-n21.out: OK 1.21.1-neoforge: scatti in <t3>/m4c-n21 | exit=0 seconds=360
m4c-f20.out: OK 1.20.1-forge: scatti in <t3>/m4c-f20 | exit=0 seconds=375
m4c-fa20.out: OK 1.20.1-fabric: scatti in <t3>/m4c-fa20 | exit=0 seconds=354
m4c-fa21.out: OK 1.21.1-fabric: scatti in <t3>/m4c-fa21 | exit=0 seconds=354
```

The m3a riepilogo lists `OK   01-nudo` … `OK   08-sdraiato`, one line per shot, on all four variants.

**Numbers against the recorded ones** (`tools/client/README.md` and the script headers):

- **m4a**, the same on the four variants: `anteprima` 18582/18582 in `167x198+604+96`; `scelta` 972 in
  `232x88+222+78`, 0 in the crop; `smontaggio` 952, 9225 → 8728 (−497); `montaggio` 0, 0, 648 in `28x28+218+454`;
  `lucchetto` 144; `vista` 144 and 0; `rinforzato` 552. `rotazione` 24245 on the two 1.21.1 and 24503 on the two
  1.20.1, the recorded values on the 4d preview background. All as recorded.
- **m3d**, the same on the four variants: `controllo` 18075; `dipinto` 39962; `criteri` 8.77 %; `solo-tuta` 0 of
  18075; `nudo` 7.72 %; `mappa` 23086 / 28977; `terza-persona` box width 318; `senza-tuta` 0; `telaio-piazzato` width
  258, 100 %; `mancino` 8.77 %; `specchio` 100 %, offsets 0. `inventario` box 98x140 on 1.21.1 and 170x202 on 1.20.1
  (recorded: 98, and 166-176 on 1.20.1). The magenta counts that only the box width checks move a little, as the
  README says: third person 23196 / 23244 / 23305 / 23308, inventory 10842 / 18774 / 18777 / 10826
  (n21 / f20 / fa20 / fa21).
- **m4c**, all 17 lines identical on the four variants except the two documented variable ones: `barra-bassa` 2064
  (n21, f20: warning lit in the shot) and 1992 (fa20, fa21: unlit); `vignetta` 3916/3916/326/1961, total 10119, on
  n21, fa20, fa21 and 3916/3916/328/1961, total 10121, on 1.20.1-forge. 10121 is not written in the README, but it is
  the sum of the recorded corners for 1.20.1-forge (328 bottom-left is the recorded 1.20.1-forge value; 10095 was
  the run with 3914 and 1937). 182C34 0/0 in every corner; `gruppo` 12320/2940; `sagoma` 992/408; `scorta` 312,
  112/84; `solo-barra` 9380; `riavvio` 0 and 12320.
- **m3c** (positions from `rcon.log`, distances from the start point): walk on the bottom 7.22 (README 7.0-7.2);
  canal exit X 27.78 / 27.88 / 27.70 / 27.88 (27.70-27.97); step Z 5.88 / 5.88 / 5.88 / 5.78 (5.76-5.88); sprint at
  999 RE 7.04 / 7.12 / 7.22 / 7.12 (7.04-7.22); **sprint at 5000 RE 9.25 / 9.38 / 9.15 / 9.38 (README: 9.38)**, see
  Concern 1. No `moved wrongly` in the four `server.log`.
- **m3a and m3b** have no measured numbers.

**Logs:** 64 `client.log` and 64 `server.log`, 64 `log-check.txt`, all empty. 0 lines with `Suit rendering failed`
or `Suit geometry has no bones` in the 64 client logs.

**Looked at** (contact sheets in `scratchpad/t3/look/`): m3b and m3c on the four variants (`m3b-*.png`, `m3c-*.png`,
`rest-m3bc.png`), m3a on the four (`m3a-n21-f20.png`, `m3a-fa20.png`, `m3a-fa21.png`, `m3a-stati-n21.png`). The suit
by day looks as before: the cell red behind its bars, the chest lamps, the bare frame, the hands, the crawl. The m3a
3a reference shots are older art (smaller suit, older back), so I compared by eye with m4c's `terza` reference
instead: identical to the eye; `differenza` of today's `m4c-<v>/terza.png` against `m4c-screenshot/<v>-terza.png`
gives 3821 pixels on n21 (`289x118+336+343`) and 3878 on f20 (`292x117+334+343`), in the legs and the bottom of the
cell only, the third-person body jitter the README describes. The m3d arm shots against `m3d-screenshot/` give
`differenza` 0 for `braccio-rottame`, `braccio-nudo`, `mappa` and `mancino/braccio-mancino` on n21 and f20 (exact
differences of at most 1/255; `mappa` identical).

**Mechanics:** one run at a time, nothing else on Gradle or the client meanwhile. The four m3a runs went with
`run_in_background` (one per call, started only after the previous one's completion notice and a process check):
m3a was recorded at 503-589 s, against the 600 s cap of a foreground call, and a harness kill could orphan the game
JVMs. Every other run was in the foreground. Between runs only the two idle Gradle daemons stayed alive.

## Step 2: the station preview, equal to the pixel

`bash tools/client/arm_measure.sh differenza <cartella>/<scatto>.png docs/test-in-gioco/m4a-screenshot/<variante>-<scatto>.png 184x232+596+74`:

| Shot | 1.21.1-neoforge (`m4a-n21`) | 1.20.1-forge (`m4a-f20`) |
|---|---|---|
| stazione-aperta | `pixel=0 riquadro=0x0+0+0` | `pixel=0 riquadro=0x0+0+0` |
| scelta-torso | `pixel=0 riquadro=0x0+0+0` | `pixel=0 riquadro=0x0+0+0` |
| smontato | `pixel=0 riquadro=0x0+0+0` | `pixel=0 riquadro=0x0+0+0` |
| rinforzato | `pixel=0 riquadro=0x0+0+0` | `pixel=0 riquadro=0x0+0+0` |

All eight exit 0. Extra evidence, not asked:
- `compare -metric AE` with no fuzz gives 0 different pixels in the crop and in the whole shot, all eight.
- The two Fabric variants against their version's references also give `pixel=0` in all eight comparisons.

## Step 3: the dedicated server

Script `scratchpad/t3/server.sh`, modelled on the 4a-2 one (`scratchpad/m4a2-task4/dedicated.sh`):
- `eula=true` in `versions/<v>/run/eula.txt` (already there on all four);
- `rm -rf versions/<v>/run/world`;
- `./gradlew --console=plain :<v>:runServer` with stdin from a FIFO, wait for `Done (`, write `stop` to the FIFO;
- bounded wait for Gradle, then `python3 -I tools/check_log.py client --variant <v> versions/<v>/run/logs/latest.log`.

Logs in `scratchpad/t3/server-<v>/` (`gradle.log`, `latest.log`).

| Variant | `Done (` | stop | Gradle | `check_log.py` | other lines |
|---|---|---|---|---|---|
| 1.21.1-neoforge | `Done (0.582s)! For help, type "help"`, 11 s | `Stopping server` 1 | exit 0, `BUILD SUCCESSFUL in 12s` | nothing printed, exit 0 | init 1, port 25565 free after |
| 1.20.1-forge | `Done (2.422s)!`, 13 s | 1 | exit 0, `BUILD SUCCESSFUL in 14s` | nothing printed, exit 0 | init 1, port free |
| 1.20.1-fabric | `Done (2.518s)!`, 12 s | 1 | exit 0, `BUILD SUCCESSFUL in 13s` | nothing printed, exit 0 | init 1, the allowlisted `No data fixer registered for exoframe` once, port free |
| 1.21.1-fabric | `Done (0.676s)!`, 10 s | 1 | exit 0, `BUILD SUCCESSFUL in 11s` | nothing printed, exit 0 | init 1, data fixer once, port free |

No `Suit rendering failed` or `Suit geometry has no bones` line in any server log.

## Step 4: the checklist `docs/test-in-gioco/m4d-grafica.md`

Form of `m4c-hud.md`:
- head for the PC assistant, with how to recognise the jars;
- "Cosa c'è da vedere", "Cosa non c'è ancora", "Già verificato nella sessione cloud (4 dicembre 2026)";
- "0. Preparazione" A-F, written out in full;
- steps 1-17 in the brief's order, "Cosa riportare", "Domande per il proprietario".

The brief's required content and where it is:
- **Head**: the 4d production jars, `m4-stazione` or `main`; recognised by the cell lit red in the dark.
- **"Cosa c'è da vedere"**: every item of the brief, with the inventory named explicitly ("nella finestra
  dell'inventario"), and the lamp positions taken from the reference shots; with `2e310af`, also the repaint-pack
  rule of design §16 decision 6, in the words of `docs/compat.md`. The other limits of that decision are in the
  checklist too: face shading and the dark glass ("Cosa c'è da vedere"), Darkness (step 10), shader packs ("Il
  cloud non prova" and step 15), mods that reorder draws (step 15), the cost (B and step 13), armor stands and icons
  ("Cosa non c'è ancora"), the forearm lamp (step 7).
- **"Già verificato"**:
  - `GlowMaskTest` (4) and 411 JUnit, 256 game tests;
  - the nine-check table of `m4d_shots.sh`, "sì" on the four variants, with Task 2's numbers;
  - the six earlier sequences green, the preview equal to the pixel, the server;
  - the list of what the cloud does not prove, including the ImmediatelyFast caveat;
  - the reference shots and how the PC differs, with the vanilla vignette note (lamps up to a tenth darker near the
    screen edge).
- **"0. Preparazione"**: the extra point B before the jar swap: old jars (3b onward, without the lights, else `main`
  before the merge), a new flat world at night, twenty frames from `/exoframe debug place rottame`, a viewpoint,
  coordinates and direction (F3), and the FPS after a minute.
- **Step 7**: the arm in the dark: at rest, swinging at the air, the map in two hands; the forearm lamp noted.
- **Step 12**: GUI scales 1, 3 and 4 with the brief's path; the station preview and "la tuta nell'inventario".
- **Step 13**: the same viewpoint with the new jars; a drop of a fifth or more to report.
- **Step 14**: twenty stations, and one station across a chunk border.
- **Step 15**: the owner's graphics mods, all together, then one at a time.
- **Step 16**: a second player. **Step 17**: the log command of step 1.
- **"Domande per il proprietario"**: 12 (steps 3, 6, 12) and 13 (steps 5, 6), plus the sentence on the station and
  HUD graphics notes.
- The vignette note is in step 3; steps 4, 5, 6 and 9 point back to it.

Facts I verified rather than recalled:
- **`/exoframe debug place`** places at the player's feet with the player's yaw (`ExoframeCommand.place`). It exists
  from part 3b (`c9ab957`), which is what the "dalla 3b in poi" test relies on.
- **Station id** `redstone_exoframes:station`. The station tp/click geometry is the one of the 4a reference command
  (`tp 0.5 -60 0.5 0 55` puts the main half at z+1 and the side half to the right).
- **Chat texts**: the mod's from `it_it.json` and `en_us.json`; the log strings from `SuitDraw.java:85` and
  `SuitRendererImpl.java:138`.
- **Vanilla**: `LivingEntityRenderer.render` skips the layers for a spectator, and `PlayerRenderer` shows a
  spectator's head only (javap on 1.21.1). The inventory preview draws at `15728880`, full light.
- **English labels** come from the 1.20.1 and 1.21.1 client jars. The Italian ones are those of the earlier
  checklists, or the ones the plan verified ("Scala", "Luminosità", "Predefinita"); the rest is Concern 3.

## End-of-task commands (on the final tree, before the commit; outputs in `scratchpad/t3/gate-*.out`)

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 3s`, 52 tasks up to date (no code changed) |
| JUnit count (the command of contesto-comune.md) | `1.20.1-forge 411`, `1.20.1-fabric 411`, `1.21.1-fabric 411`, `1.21.1-neoforge 411`; failures, errors, skipped 0 on all four |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/run_gametests.sh` (107 s, exit 0) | `OK 1.20.1-forge: 256 test obbligatori passati, nessun avviso fuori elenco`, the same for 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge |

Also `git diff --cached --check` clean before the commit.

## Evidence (commands and last lines)

- 24 sequences: each `.out` ends with its summary and `exit=0`. For example `m4a-n21.out` ends with the eight `ok`
  lines above, `OK 1.21.1-neoforge: scatti in <scratchpad>/t3/m4a-n21`
  and `exit=0 seconds=183`. `m3a-fa21.out` ends with `=== riepilogo 1.21.1-fabric (450 s in tutto)`, eight
  `OK   0N-…` lines and `exit=0 seconds=450`.
- Step 2: the eight `pixel=0 riquadro=0x0+0+0` lines above.
- Step 3: the table above (each from `server.sh <v>`).
- Gates: the table above.

## Files changed

- `docs/test-in-gioco/m4d-grafica.md` (new in `2dc8d54`; `2e310af` adds one bullet to "Cosa c'è da vedere", the
  repaint-pack rule in the words of `docs/compat.md`, and one sentence to step 8: "Programmer Art" does not repaint
  the suit).
- `docs/test-in-gioco/m4c-hud.md` (`2dc8d54`): line 11, the menu path only.
- `tools/client/README.md` (`2dc8d54`): line 99, `misurati 9,38` → `misurati 9,15-9,38`.

The gates above ran before `2e310af`, which changes two sentences of the checklist only; `git diff --check` was
clean before both commits.

## Self-review

- **Completeness:** every bullet of the brief's Step 4 is in the checklist, in the brief's order (17 steps). The
  dispatch add-ons are there:
  - the inventory named in "Cosa c'è da vedere" and in step 12;
  - the vignette note where the shots are compared;
  - ImmediatelyFast named;
  - the preview "al pixel" described in "Già verificato".
- **Exact commands:** the station's coordinates follow the 4a reference command. The twenty frames face south and
  are seen from behind (the cell is the biggest light), from a pillar 10 blocks high. Rows are 4 blocks apart, so
  each row's cells stay visible above the row in front (computed from the eye height and the distances).
- **Hazards fixed while writing:**
  - in step 7 a left click in creative would break the dark room's walls, so the arm poses run in adventure mode,
    facing the empty side;
  - the front camera would sit inside a placed frame, so step 15 uses a new dark room;
  - `/fill` is always run after the `/tp` that loads its area;
  - `latest.log` restarts at every launch, so steps 8 and 15 check it before a restart;
  - the crosshair and the helmet vignette's two glints are said to belong to the HUD in steps 6 and 7, so they are
    not reported as floating lights.
- **Wording:** Italian with ASCII apostrophes, labels in Italian with English in parentheses. The design is cited
  (§9, §16 decision 6); no plan, task, review or ledger. No model or vendor names, no personal data or assistant
  name. No typographic quotes; `git diff --check` clean.
- **"Già verificato"** re-read after the servers and the gates: every claim matches this task's outputs or Task 2's
  report (m4d numbers).

## Concerns

1. **m3c sprint distance (README edit).** At 5000 RE, `Ctrl+W` for 2 s goes 9.25 / 9.38 / 9.15 / 9.38 blocks
   (n21 / f20 / fa20 / fa21, endpoints z −14.754 / −14.884 / −14.646 / −14.884 from −5.5); the README said
   "misurati 9,38".
   - The check ("oltre 8,6") passes everywhere. These are fixed steps of the key-hold timing, not the layer: the
     endpoints repeat to the last digit across variants and runs.
   - All three values occur before the layer: −14.6458 (9.15) is in `scratchpad/shots/c1-1.20.1-fabric/rcon.log`
     (16 Nov), `scratchpad/m4c/t3/m3c-neo/rcon.log` (26 Nov) and `scratchpad/fix1/1.21.1-fabric/m3c/rcon.log`
     (27 Nov); 9.25 is in the archived 3c-1 Task 23 report (1.20.1-fabric).
   - I changed the README to "misurati 9,15-9,38" under the brief's Files clause. One line to revert if the
     coordinator prefers.
   - Observation, no edit: the same pre-layer `fix1/1.21.1-fabric/m3c/rcon.log` has the 999 RE endpoint −12.802
     (7.30 blocks), outside the README's 7,04-7,22; this task's four runs are inside it.
2. **Checklist content beyond the brief's letter** (each to serve a brief item; easy to drop):
   - B fixes the measurement options: frame limit off, VSync off, brightness "Predefinita", the same render
     distance, FOV and window at B, 13 and 14; three FPS readings averaged. B also clears mobs and weather in the
     frames' world.
   - Q13 is shown with `/exoframe debug energy 0` in step 5 and a placed bare frame without cell in step 6.
   - Step 7 runs in adventure mode and repeats the three poses with the bare frame (its forearm lamps are
     uncovered).
   - Step 10 adds the render-distance edge (Review Focus 4 names it); blindness and Darkness are also tried out of
     the water.
   - Step 14 adds a closed stone box (`fill … outline`) for "al buio".
   - "Domande" has a two-line list of choices to show, as in `m4c-hud.md`.
3. **Italian labels not verifiable here.** The game's Italian language file in the cache is a newer one: it has
   "Sofisticata" for Fancy where the earlier checklists say "Dettagliata". So "Limite frequenza", "Sincronismo
   verticale", "Visibilità", "Campo visivo: Normale" and "Arte del programmatore" may differ in 1.20.1 and 1.21.1.
   The checklist gives the English label (from the 1.20.1 and 1.21.1 jars) beside each, and the menu where it is.
4. **`m4a-stazione.md` has no head note on the 4d graphics.** It was written with the final station graphics, so it
   describes them in its text. The checklist says exactly that ("valgono le note in testa a `m4a1-banco.md` e
   `m4c-hud.md`, e `m4a-stazione.md`, scritta dopo, la descrive già nel testo") instead of claiming a note that does
   not exist; I did not edit that file.
5. **Background runs.** The four m3a runs used `run_in_background` (reason under Step 1, Mechanics), one at a time;
   the dispatch asks for the foreground.
6. **The README promises a repaint-pack test the checklist does not run.** The `m4d_shots.sh` paragraph of
   `tools/client/README.md` (line 215) ends its "non prova" list with "un pacchetto di risorse che ridipinge la tuta.
   Sono nella checklist per il PC". The checklist states the rule ("Cosa c'è da vedere", from `2e310af`) but has no
   step that builds a repainting pack: the brief's step 8 asks for a pack switched on and off, and a test pack would
   need per-version pack formats I did not verify. That README sentence is outside this task's Files clause (it is
   not a number of an earlier sequence), so I left it; the coordinator decides whether it should say "la regola è
   nella checklist" instead.

## Fix round 1

**Commit:** `f31eb9d docs: m4d-grafica.md, le viste dei passi 8, 10 e 11 e il log prima di ogni uscita` (FIX_BASE
`2e310af`; signed, ends with the two attribution lines, not pushed; on top of the coordinator's `b8c912e` and
`5e27c2e`). Files: `docs/test-in-gioco/m4d-grafica.md` (+20 −13 with the README line), `tools/client/README.md`
(one line). Tree clean after the commit.

### The real-client run (B1, B2, B8 reproduced before writing)

- Steps file, never committed: `<scratchpad>/t3fix/repro.sh`
  (66 steps; `EXO_SHOT_STEPS_ONLY=true` → `OK passi: 66`). It builds the dark room of step 3 and places the two frames
  as in step 6, then reproduces the views of steps 8, 10 and 11 with the checklist's own coordinates.
- Command: `EXO_ACCEPT_EULA=true bash scratchpad/t3fix/repro.sh 1.21.1-neoforge scratchpad/t3fix/repro-n21`.
- Folder: `<scratchpad>/t3fix/repro-n21`; output in
  `scratchpad/t3fix/repro-n21.out`; contact sheets in `scratchpad/t3fix/look/` (`b1.png`, `b1-zoom.png`, `b2.png`,
  `b2-zoom.png`, `bordo.png`, `b8.png`).
- Result: `exit=1 seconds=149`, as expected for the last shot. All 20 shots were saved. The last one,
  `b8-spettatore-nord`, then stopped the run with `ERRORE: b8-spettatore-nord.png ha solo 33 colori`: the check of
  `client_shot.sh` for an almost uniform screen. Here that is the expected outcome (an empty dark room: nothing lit).
  The client log has 0 `Suit rendering failed` / `Suit geometry has no bones` lines.

What each shot shows (`luci` = `arm_measure.sh luci`, lamp-red pixels in `960x440+0+0`):

| Shot | View | What it shows |
|---|---|---|
| `b1-passo8-terza` | step 8: `tp 0.5 -60 -1.5 0 8`, F5 from behind | the suit's back with the cell lit fills the centre; the Rottame frame is hidden behind it; of the bare frame only its top lamp peeks over the suit's left shoulder (`b1-zoom.png`) |
| `b1-passo8-prima` | the same, first person | both frames 6 blocks ahead, lit: bare frame on the left (head, shoulder, forearm lamps), Rottame frame on the right (visor, chest bars), as `buio-telaio` |
| `b2-notte-terza` | step 10 out of the water, night, from behind | suit and cell lit; `luci=2756` |
| `b2-cecita-terza` | the same with blindness | the scene black; the suit dark but faintly visible; the cell a dim red on it (brightest cell pixel 103,42,42 against 211,87,92 without the effect); no hole, no lamp off the suit (`b2-zoom.png`) |
| `b2-acqua-terza`, `b2-acqua-cecita-terza` | step 10 in the tank, without and with blindness | underwater the suit and its cell are visible; with blindness both are very dark, the cell a faint red |
| `b2-cecita-prima-8`, `b2-cecita-prima-6` | first person with blindness, frames at 8 and 6 blocks | nothing of the frames: black screen with the HUD, the crosshair, the arm, the vignette glints and the effect icon; `luci=136`, all in `24x24+922+66`, the blindness icon |
| `b2-prima-6-senza` | the same after `effect clear` | both frames visible with lamps lit |
| `b2-bordo-50` … `-66` | render-distance edge (4 chunks here, fog about 57.6-64 blocks), first person at 50, 56, 60, 63, 66 blocks | the frames fade into the night fog; lamps 3, 0, 1, 0, 0 pixels; at 63 a faint silhouette with no lamp; at 66 nothing (`bordo.png`) |
| `b8-terza`, `b8-invisibile` | step 11 as written (`tp 0.5 -60 0.5 0 0`), from behind, then invisible | the suit with its lamps, which stays when invisible; the Rottame frame hidden behind it |
| `b8-spettatore` | the same as spectator | no suit, and the two frames' lamps appear where the suit was: bare frame lamps on the left, visor and chest bars on the right; `luci=118` |
| `b8-terza-nord`, `b8-invisibile-nord` | the fix: `tp 0.5 -60 -1.5 180 0`, from behind | the suit's back with the cell lit, the dark wall beyond; no frame in view; `luci=3064` both |
| `b8-spettatore-nord` | the fix as spectator | an empty dark room with only the chat line of the mode change; `luci=0`, 33 colours |

### The six findings

- **A1** (log before step 15): `m4d-grafica.md:183`, a closing paragraph of step 14. Because step 15, if done,
  closes the game, the step now runs the `Select-String` for `Suit rendering failed` / `Suit geometry has no bones`
  before step 15 and points to "Cosa riportare". `:208`, "Cosa riportare": it asks for the ERROR and WARN lines
  naming the mod, GeckoLib or a mixin "di ogni sessione di gioco". It says the log restarts at every launch, to look
  before every "Esci dal gioco" with the new jars (end of step 14, every try of step 15, step 17), and gives the
  `Select-String` for `redstone_exoframes`, `geckolib`, `mixin` (report the ERROR and WARN ones). It adds that the
  logs of earlier sessions usually stay in `logs`, compressed, with the date in the name.
- **A2** (step 15 sets that do not start):
  - `:189`: the one-at-a-time loop now says "con le mod che chiede".
  - `:191`: a new paragraph, "Se il gioco non parte con un gruppo di mod". It says this is not a mod error: note the
    group and the loader's message, add the mods the loader says are missing, or split the group and retry, and go
    on with the groups that start. The examples are given as examples (Iris with Sodium, Oculus with Embeddium,
    Entity Model Features with Entity Texture Features; OptiFine usually not with Embeddium or Oculus, so in a try of
    its own). It also covers the one-at-a-time tries.
  - `:206`: "Cosa riportare" asks for the groups that did not start, each with the loader's message.
  - `:207`: the "se il client non parte" item is now limited to the mod's jar with its dependencies, and points to
    step 15 for the graphics mods.
- **A3** (README:215): `tools/client/README.md:215`. The not-proved list now reads "un pacchetto di risorse che
  ridipinge la tuta (la checklist ne scrive la regola, non lo prova)". The checklist gets no repainting-pack test, as
  decided.
- **B1** (step 8): reproduced (`b1-passo8-terza`, `b1-passo8-prima`). `:125` now defines "le due viste":
  - F5 from behind: the suit's back with the cell; the frames are hidden behind the suit, at most the bare frame's
    small top lamp peeks over the left shoulder, as the shot shows;
  - F5 twice to first person: the two frames 6 blocks ahead, lit, as in step 6.

  Both views are checked before the reloads and after each of the three, with a screenshot of each view after each
  reload. The step adds the crooked-body W fix and the "Fatto ... fino al menu di pausa" path for both pack changes,
  and ends in first person (the old closing "F5 due volte" is gone).
- **B2** (step 10): reproduced for blindness (`b2-cecita-terza`, `b2-acqua-cecita-terza`, `b2-cecita-prima-8/-6`).
  - `:131-132`: with blindness in third person the scene goes black, but the suit is closer than the 5 blocks where
    the fog turns fully black. So it darkens and stays faintly visible, and its lights darken with it: the cell stays
    a dim red on the suit. Wrong is a light as bright as without the effect, a light away from the suit, or a hole.
    Out of the water, the same.
  - `:134`: new scene "La cecità da lontano", after Darkness. In first person, `/tp @s 0.5 -60 -3.5 0 8`, the frames
    at 8 blocks with blindness. Nothing of them must show: no red or green dot. What stays is listed: the HUD with the
    vignette glints, the crosshair, the arm, the effect icon. After `effect clear` the frames come back lit.
  - `:130` and `:137`: the header and the count follow the new order ("le prime quattro scene in terza persona da
    dietro, le ultime due in prima persona", "sei scene"). This rewrites the sentence of minor finding B7 ("tre" →
    "quattro"), as the instructions allow.
  - The render-distance part (`:135`) is **not reproduced**. At the 4-chunk edge the lamps faded with the frames
    (`b2-bordo-*`, `bordo.png`: at 63 blocks a faint silhouette and no lamp pixel), so its text stays as it was. The
    only change there is dropping its leading "F5 due volte (la prima persona)", because the scene before it now ends
    in first person.
- **B8** (step 11): reproduced (`b8-spettatore`: the frames' lamps where the suit was). `:138`: the step now starts
  with `/tp @s 0.5 -60 -1.5 180 0` (facing north) before the `/fill`, so the frames stay behind the camera; the third
  person view is described (the suit's back, the dark wall beyond, no frame), with the W fix. `:140`: as spectator the
  screen stays dark, with at most the chat line of the mode change (`b8-spettatore-nord`, `b8-terza-nord`,
  `b8-invisibile-nord`).

Minor findings: deferred, as decided, except B7, which sat in the rewritten header of step 10. The other new
sentences carry none of A4-A9 or B3-B6.

### Covering checks (final tree, before the commit)

```
$ git diff --check
uscita 0
$ bash tools/check_sources.sh
OK sources
uscita 0
$ nomi vietati nelle righe aggiunte (git diff 2e310af -U0 | grep '^+' | grep -iE "$(echo '…' | tr 'a-zA-Z' 'n-za-mN-ZA-M')")
uscita grep 1 (1 = nessuna riga)
```

`git diff --cached --check` was also clean before the commit. No Gradle build or JUnit run: documents only.

## Fix round 2

**Commit:** `ef5b001 docs: m4d-grafica.md, il bordo della distanza di disegno e la ricerca delle righe della mod nel
log` (FIX_BASE `f31eb9d`; signed, ends with the two attribution lines, not pushed; on top of the coordinator's
`e79ee5a`). One file: `docs/test-in-gioco/m4d-grafica.md`, +3 −3 lines. Tree clean after the commit.

### The two open findings

- **B2, render-distance part** (`m4d-grafica.md:135`, step 10, scene "Il bordo della distanza di disegno"). The
  setting is unchanged: 2 chunks, walking backward with S from 11 blocks. The claim "le loro luci si velano e
  spariscono insieme ai telai, e nessuna luce resta sospesa..." is replaced by the finding's sentence:
  - frames and lights fade together;
  - right at the edge a light may stay visible a moment longer than its frame's dark body, as a dim red dot, while the
    body sinks into the dark fog, and that is fine;
  - to tell whether it really stays, walk back a few more blocks: the dot must go too, and in the end nothing of the
    frames or their lights is left;
  - wrong is only a light that stays once the frame is fully gone.

  No new client run: the decision did not require one, and the round-1 shots (`b2-bordo-60`, `b2-bordo-63`) already
  show the case the re-review describes.
- **The log pattern** (`m4d-grafica.md:208`, "Cosa riportare", and `:183`, which points to it):
  - `:208`: a line names the mod if it contains the word `exoframe` in any form. That covers the name the mod logs
    under, "Redstone Exoframes" (`[Redstone Exoframes/]` on Forge and NeoForge, `(Redstone Exoframes)` on Fabric),
    the id `redstone_exoframes` and the classes `com.toxineren.exoframes`, as in `tools/check_log.py:12-14`.
  - The command is now `Select-String -Path logs\latest.log -Pattern 'exoframe','geckolib','mixin'`, with "le
    maiuscole non contano".
  - For each line it prints: report it if it has `ERROR` or `WARN`. If it is a trace line (after some spaces it starts
    with `at` or `Caused by`), report the `ERROR` or `WARN` line before it, with the whole trace. Other lines (for
    example `INFO`) do not count. This also covers the re-review's point that a trace frame naming the mod carries no
    level.
  - `:183` now says "Cerca anche le righe `ERROR` e `WARN` che nominano il mod, GeckoLib o un mixin, come dice
    'Cosa riportare'", the same words as `:208`.
  - The other log searches in the checklist (`:106`, `:110`, `:125`, `:183`, `:187`, `:195`) look for the two
    render strings, not for "the mod's lines", so they did not change.

The two Minor items of the re-review (the effect icon in the third-person blindness scenes, `:131-132`; a crash with
a group of mods, `:191`/`:207`) and its out-of-scope note (the tank's `/tp` leaves the suit turned) are not in the
sentences I rewrote, so they stay deferred.

### Covering checks (final tree, before the commit)

```
$ git diff --check
uscita 0
$ bash tools/check_sources.sh
OK sources
uscita 0
$ nomi vietati nelle righe aggiunte (git diff f31eb9d -U0 | grep '^+' | grep -iE "$(echo '…' | tr 'a-zA-Z' 'n-za-mN-ZA-M')")
uscita grep 1 (1 = nessuna riga)
```

`git diff --cached --check` was clean before the commit; no typographic quotes in the added lines.

**The new pattern on real client logs of each format** (case-insensitive like `Select-String`; run folders of this
task, `scratchpad/t3/`; in singleplayer on the PC the integrated server writes these lines into the same
`latest.log`):

```
$ grep -iE 'exoframe|geckolib|mixin' m3b-n21/server.log | grep -E '\[Redstone Exoframes/\]|\(Redstone Exoframes\)'
[04Dec2026 02:03:15.569] [modloading-worker-0/INFO] [Redstone Exoframes/]: Redstone Exoframes init (redstone_exoframes)
[04Dec2026 02:03:51.215] [Server thread/INFO] [Redstone Exoframes/]: Frame 4dd43afb-2dbc-446d-b936-bd771d9ed4c4 placed by Exo in minecraft:overworld at 0.50, -60.00, 2.50
[04Dec2026 02:04:10.444] [Server thread/INFO] [Redstone Exoframes/]: Frame 4dd43afb-2dbc-446d-b936-bd771d9ed4c4 entered by Exo in minecraft:overworld at 0.50, -60.00, 2.50
[04Dec2026 02:04:17.293] [Server thread/INFO] [Redstone Exoframes/]: Frame 4dd43afb-2dbc-446d-b936-bd771d9ed4c4 left by Exo in minecraft:overworld at 0.50, -60.00, 2.50
  righe del logger della mod: 8; trovate dal modello nuovo: 8; dal modello di prima (redstone_exoframes|geckolib|mixin): 1

$ grep -iE 'exoframe|geckolib|mixin' m3b-fa21/server.log | grep -E '\[Redstone Exoframes/\]|\(Redstone Exoframes\)'
[02:09:21] [main/INFO] (Redstone Exoframes) Redstone Exoframes init (redstone_exoframes)
[02:09:49] [Server thread/INFO] (Redstone Exoframes) Frame 3c9fa66e-6c6a-4cad-b7d3-d8a9c7fdc7f1 placed by Exo in minecraft:overworld at 0.50, -60.00, 2.50
[02:10:08] [Server thread/INFO] (Redstone Exoframes) Frame 3c9fa66e-6c6a-4cad-b7d3-d8a9c7fdc7f1 entered by Exo in minecraft:overworld at 0.50, -60.00, 2.50
[02:10:15] [Server thread/INFO] (Redstone Exoframes) Frame 3c9fa66e-6c6a-4cad-b7d3-d8a9c7fdc7f1 left by Exo in minecraft:overworld at 0.50, -60.00, 2.50
  righe del logger della mod: 8; trovate dal modello nuovo: 8; dal modello di prima (redstone_exoframes|geckolib|mixin): 1
```

The client logs give the same in both formats: `m4a-n21/client.log` has
`[Redstone Exoframes/]: Redstone Exoframes init (redstone_exoframes)` and `m4a-fa21/client.log` has
`(Redstone Exoframes) Redstone Exoframes init (redstone_exoframes)`; but their only mod-logger line carries the id
too. The server logs show the difference: the mod's own lines without the id, all found by the new pattern and
missed by the old one.

The real runs have no mod ERROR or WARN line, so five synthetic lines in both formats test the levels
(`scratchpad/t3fix/righe-prova.log`):
- two ERROR lines (`Suit rendering failed with …` with `[Redstone Exoframes/]`, `Suit HUD keys failed with …` with
  `(Redstone Exoframes)`);
- two WARN lines (`Suit geometry has no bones …` NeoForge-style, `Station view update failed for player Exo`
  Fabric-style);
- one trace line `	at com.toxineren.exoframes.client.SuitDraw.draw(SuitDraw.java:80)`.

```
$ grep -ciE "exoframe|geckolib|mixin" righe-prova.log   (il modello nuovo)
5
$ grep -ciE "redstone_exoframes|geckolib|mixin" righe-prova.log   (il modello di prima)
0
```

## Fix round 3

**Commit:** `70f7104 docs: m4d-grafica.md, tutte le righe ERROR e WARN del log, con quelle note` (FIX_BASE `ef5b001`;
signed, ends with the two attribution lines, not pushed; on top of the coordinator's `3fac8d7`). One file:
`docs/test-in-gioco/m4d-grafica.md`, +2 −2 lines. Tree clean after the commit.

### What changed

- **`m4d-grafica.md:208` ("Cosa riportare")**, one rule for the four variants:
  - Report every `ERROR` and `WARN` line of every session with the new jars, each with its trace. The trace is the
    lines after it with no level, that is, not starting with `[` (the exception line, `at ...`, `Caused by: ...`,
    `... N more`, as `tools/check_log.py:11-12` defines it); it ends at the first line that starts with `[` again.
  - Why all of them, in a few words: on the two Fabric variants the log does not say which mod wrote a line.
  - The moments to look stay: before every "Esci dal gioco", at the end of step 14, of every try of step 15, and at
    step 17.
  - The command works on both formats: `Select-String -Path logs\latest.log -Pattern '/ERROR\]','/WARN\]' -Context
    0,30`. It prints each `ERROR`/`WARN` line, marked `>`, with the 30 lines after it; for a longer trace, read
    `logs\latest.log`.
  - The false sentence that Fabric writes `(Redstone Exoframes)` is gone.
  - Two known, harmless lines are named, to be reported but not taken as errors:
    - the Fabric `ERROR` `No data fixer registered for exoframe`, once per start, with the words of
      `m3b-entrare-e-uscire.md:71` ("è nota e innocua"; the client entry of `tools/log_allowlist.txt`). This is
      re-review Minor 1.
    - the vanilla `WARN` `Shader rendertype_entity_translucent_emissive could not find sampler named Sampler2` ("può
      comparire"), at every resource load. Its source is not the allowlist, which only lists the mod's lines:
      `tools/client/README.md`, "Messaggi innocui nei log", and the cloud logs (below). I added it because a WARN
      that says "emissive" in a checklist about lights is easy to take for a defect.
  - The trace definition replaces the "comincia, dopo qualche spazio, con `at` o `Caused by`" test (re-review
    Minor 2).
- **`m4d-grafica.md:183`** (end of step 14) says the same: "Guarda anche tutte le righe `ERROR` e `WARN` del log,
  ciascuna con la sua traccia, come dice 'Cosa riportare'".
- The two-string searches of steps 1, 8, 14, 15 and 17 are unchanged: they match the message text, which every
  format has.
- Kept: "di ogni sessione di gioco" (now "con i jar nuovi"), the moments to look, and the note on older logs in
  `logs`.

### Covering checks (final tree, before the commit)

```
$ git diff --check
uscita 0
$ bash tools/check_sources.sh
OK sources
uscita 0
$ nomi vietati nelle righe aggiunte (git diff ef5b001 -U0 | grep '^+' | grep -iE "$(echo '…' | tr 'a-zA-Z' 'n-za-mN-ZA-M')")
uscita grep 1 (1 = nessuna riga)
```

`git diff --cached --check` was clean before the commit; no typographic quotes in the added lines.

**The new pattern on real client logs** (case-insensitive like `Select-String`, `scratchpad/t3/`). The reference
count is every line whose level field is `ERROR` or `WARN` (`grep -cE '^\[[^]]+\] \[[^]]*/(ERROR|WARN)\]'`):

```
m4a-n21/client.log (NeoForge): righe con livello ERROR o WARN 16; trovate da '/ERROR\]','/WARN\]': 16
m4a-f20/client.log (Forge):    righe con livello ERROR o WARN 13; trovate da '/ERROR\]','/WARN\]': 13
m4a-fa20/client.log (Fabric):  righe con livello ERROR o WARN 9; trovate da '/ERROR\]','/WARN\]': 9
m4a-fa21/client.log (Fabric):  righe con livello ERROR o WARN 9; trovate da '/ERROR\]','/WARN\]': 9
```

Among the nine of `m4a-fa21/client.log` are the two known lines:
- `[01:22:43] [Render thread/ERROR] (Minecraft) No data fixer registered for exoframe`;
- `[01:22:46] [Render thread/WARN] (Minecraft) Shader rendertype_entity_translucent_emissive could not find sampler
  named Sampler2 in the specified shader program.`

The NeoForge log has the same WARN under `[net.minecraft.client.renderer.ShaderInstance/]`.

**Synthetic lines in the PC's vanilla format** (`scratchpad/t3fix/righe-vanilla.log`), ten lines:
- two INFO lines;
- a WARN with no mod name and no trace (`Received client rule cell_capacity = -5 out of range, using 10000`,
  `ClientRules.java:91`);
- an ERROR (`Suit rendering failed with …`) followed by a trace: the exception, two `at` lines (one in
  `com.toxineren.exoframes`), `Caused by: …`, `... 12 more`;
- a WARN with no trace (`Cannot unmount HELMET from frame …: no item`, `FrameFitting.java:141`).

```
$ grep -ciE "/ERROR\]|/WARN\]" righe-vanilla.log
3
$ (each match, then the lines after it that do not start with "[", as the checklist's rule says)
> [12:00:01] [Render thread/WARN]: Received client rule cell_capacity = -5 out of range, using 10000
> [12:00:02] [Render thread/ERROR]: Suit rendering failed with java.lang.IllegalStateException: test; the suit is not drawn (logged once until resources reload)
  java.lang.IllegalStateException: test
      at com.toxineren.exoframes.client.SuitDraw.draw(SuitDraw.java:80) ~[redstone-exoframes-fabric-0.1.0+mc1.21.1.jar:?]
      at net.minecraft.class_922.method_4054(class_922.java:123) ~[client-intermediary.jar:?]
  Caused by: java.lang.NullPointerException: inner
      ... 12 more
> [12:00:03] [Server thread/WARN]: Cannot unmount HELMET from frame 3c9fa66e-6c6a-4cad-b7d3-d8a9c7fdc7f1: no item
```

The pattern of round 2 (`'exoframe','geckolib','mixin'`) on the same file finds 0 of the 3 `ERROR`/`WARN` lines. Its
only match is one trace line.
