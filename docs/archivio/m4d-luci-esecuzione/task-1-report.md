# Task 1 report: misure `luci` e `chiari`, sequenza `m4d_shots.sh` (rossa sul ramo senza strato)

Status: DONE_WITH_CONCERNS.

Fixed before review in `04b88de` (see "Fix before review" at the end): the oblique night shot and the final `front.png` inside the placed frame.

Fixed in review round 1 in `ca0cdf3` (see "Fix round 1" at the end): finding B1. `prima` now checks the whole screen outside the suit HUD.

Still open:

- `notte` has not passed on a real run with the layer yet;
- the README no-layer night count went from 22 to 48;
- the three final shots are still three-quarter views.

The numbers and line references before that section describe `a4021d4`: 86 steps, `OK passi: 70`, 241/229 s, 22 night pixels, `m4d_shots.sh` lines 63-64 and 111-112.

## What I implemented

- `tools/client/arm_measure.sh`: two measures in the form of `magenta`:
  - `luci <scatto.png> [<LxA+X+Y>]` -> `luci=<N> riquadro=<LxA+X+Y>` (mask `lamp_mask`, fx `(r>0.2 && g<0.45*r && b<0.45*r)`);
  - `chiari <scatto.png> [<LxA+X+Y>]` -> `chiari=<N> riquadro=<LxA+X+Y>` (mask `bright_mask`, fx `(0.299*r + 0.587*g + 0.114*b > 40/255)`);
  - optional rectangle via `check_rect`, box via `bbox`, same exits/errors as the other measures; `usage()` lines, the two `case` arms, the list in the "misura sconosciuta" message, the header (usage entries, the two pixel definitions, "cinque immagini di prova e venti uscite note");
  - selftest: fifth image `buio.png` (exact colours/rectangles of the shared context) and the five `expect` lines of the table.
- `tools/client/m4d_shots.sh` (new, mode 755): header with usage, the seven numbered phases of "La sequenza", the nine checks (what each measures and why), "da guardare", the rules of measured shots, "Non prova", duration, exits; `unset EXO_SHOT_SERVER_CONFIG EXO_SHOT_CLIENT_PREFS`; `SCENE_RECT=960x440+0+0`, `VISOR_RECT=80x12+440+266` and the five thresholds with the spike value beside each (`LUCI_RETRO_MIN=1380` (2771), `LUCI_FRONTE_MIN=100` (209), `NUDO_MIN=220` (449), `TELAIO_MIN=30` (72), `OSSA_MIN=10` (30)); the 86 steps exactly as "La sequenza" (`W`/`F` as variables); measures through `measure_lib.sh` (`measure` set before `source`); the reload count with `grep -c -F` on `client.log` (a missing log gives `misura-non-riuscita`, so the check fails without a bash error); `M4D_SOLO_CONTROLLI=1`; outputs/exits as `m4a_shots.sh` (missing shots, `log-check.txt` warnings, `client_shot.sh` exit code, exit 2 on usage). Every verdict line carries the full measure lines (with `riquadro=`) and the expected text names the rectangle.
- `tools/client/measure_lib.sh`: header comment names `m4d_shots.sh` too.
- `tools/client/client_shot.sh`: selftest good steps gain `"@tieni F5 0.2"` and `"@tieni F3+t 0.3"`.
- `tools/client/README.md`: usage lines (`m4d_shots.sh`, `luci`, `chiari`); the selftest keys (`F5`, `F3+t`, the keys of `m4d_shots.sh`); the `m4d_shots.sh` paragraph in the form of the `m4a_shots.sh` one (description, table of the nine checks with the spike values, thresholds and outputs, "OK non dice che le luci si vedano bene" with the shots to look at and what it does not prove); the `measure_lib.sh` paragraph; the two `arm_measure.sh` table rows and the two pixel definitions. Also, to keep existing lists true: `m4d_shots.sh` added to the `EXO_SHOT_SERVER_CONFIG` and `EXO_SHOT_CLIENT_PREFS` rows (it unsets both), and "Quanto dura" (m4d 241 s measured; `arm_measure.sh --selftest` now about 15 s, measured 14.6 s vs 10.1-10.8 s for HEAD; m4d checks about ten seconds).

Files changed (exactly the five of the brief): `tools/client/arm_measure.sh`, `tools/client/m4d_shots.sh` (new), `tools/client/measure_lib.sh`, `tools/client/client_shot.sh`, `tools/client/README.md`.

## TDD evidence

RED (Step 1-2: only `buio.png` and the five `expect` lines added):

```
$ bash tools/client/arm_measure.sh --selftest
selftest: luci buio
  atteso:  luci=1100 riquadro=130x20+100+100
  trovato: Uso: bash tools/client/arm_measure.sh sagoma <con.png> <senza.png> [destra|sinistra]
     ...
ERRORE: misura sconosciuta 'luci' (sagoma, differenza, colore, magenta, uguali, --selftest)
selftest: luci buio 100x30+150+95
  ... (same, 'luci')
selftest: luci con
  ... (same, 'luci')
selftest: chiari buio
  ... ERRORE: misura sconosciuta 'chiari' (...)
selftest: chiari buio 100x100+250+50
  ... ERRORE: misura sconosciuta 'chiari' (...)
ERRORE: selftest: uscite diverse dalle attese
exit=1
```

Expected: the measures did not exist yet; only the five new outputs failed (the fifteen old ones passed), each with `misura sconosciuta 'luci'`/`'chiari'`.

GREEN (Step 3-4):

```
$ bash tools/client/arm_measure.sh --selftest
OK arm_measure
exit=0
```

Error paths checked by hand: `luci` / `luci a b c` / `chiari` without a shot -> exit 2 "luci vuole uno scatto e, se serve, un rettangolo"; rectangle out of the shot or malformed -> exit 2; unreadable shot -> exit 2.

## Step 6: checks without the client, on copies of the spike folders

Copies made with `mktemp -d -p <scratchpad>` (`cp -a` of each spike folder, then `cp buio-retro.png notte-retro.png` in the copy). The originals were not modified (sha256 of all their files compared before/after: identical).

`M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step6-con-0Jd7` (exit 0):

```
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
ok luci: buio-retro luci=2771 riquadro=152x125+404+310; luce-retro luci=2771 riquadro=152x125+404+310
ok fronte: buio-fronte luci=209 riquadro=22x24+556+349
ok stati: buio-fronte-rotto luci=160 riquadro=24x28+571+363; buio-fronte luci=209 riquadro=22x24+556+349
ok ossa: visiera di buio-fronte chiari=30 riquadro=6x5+462+270; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=449 riquadro=237x188+362+234
ok prima: buio-prima luci=0 riquadro=0x0+0+0
ok ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=2771 riquadro=152x125+404+310; buio-retro luci=2771 riquadro=152x125+404+310; visiera di ricarica-fronte chiari=30 riquadro=6x5+462+270
ok telaio: buio-telaio luci=72 riquadro=12x14+524+273
ok notte: notte-retro luci=2771 riquadro=152x125+404+310
OK 1.21.1-neoforge: scatti in <scratchpad>/step6-con-0Jd7
```

All counts and boxes equal the spike table (2771 `152x125+404+310`, 209 `22x24+556+349`, 160 `24x28+571+363`, 72 `12x14+524+273`, chiari 30, nudo 449, prima 0).

`M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step6-senza-hKoU` (exit 1):

```
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
KO luci: buio-retro luci=0 riquadro=0x0+0+0; luce-retro luci=2771 riquadro=152x125+404+310 (atteso buio >= 1380 in 960x440+0+0 e |buio - giorno| <= giorno / 20: al buio le luci di giorno)
KO fronte: buio-fronte luci=0 riquadro=0x0+0+0 (atteso luci >= 100 in 960x440+0+0: le luci di fronte, al buio)
KO stati: buio-fronte-rotto luci=0 riquadro=0x0+0+0; buio-fronte luci=0 riquadro=0x0+0+0 (atteso 0 < rotto < integro in 960x440+0+0: nello stato 3 alcune spie sono spente)
KO ossa: visiera di buio-fronte chiari=0 ...; visiera di buio-fronte-nudo chiari=0 ...; buio-fronte-nudo luci=0 ... (atteso ...)
ok prima: buio-prima luci=0 riquadro=0x0+0+0
KO ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=0 ...; buio-retro luci=0 ...; visiera di ricarica-fronte chiari=0 ... (atteso ...)
KO telaio: buio-telaio luci=0 riquadro=0x0+0+0 (atteso luci >= 30 in 960x440+0+0: le luci del telaio piazzato, al buio)
KO notte: notte-retro luci=0 riquadro=0x0+0+0 (atteso luci >= 1380 in 960x440+0+0: di notte, all'aperto, le luci accese come nella scatola)
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
```

Edge paths, on a further copy: without `notte-retro.png` -> `FAIL 1.21.1-neoforge: mancano gli scatti: notte-retro`; without `client.log` -> `KO ricarica: righe ... misura-non-riuscita ...`; with two reload lines -> `KO ricarica: righe ... 2 ...`; one argument only -> usage line and exit 2. Before the client run, `EXO_SHOT_STEPS_ONLY=true` through the script: `OK passi: 70` (all client steps valid); the expanded step list was compared phase by phase with "La sequenza": identical (86 entries).

## Step 7: the real client on this branch (no glow layer)

Command (output folder from `mktemp -d` in the scratchpad, outside the repository):

```
$ EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step7-oEmb
...
[229s] log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti
[229s] fatto in 229 s, chiusura
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
KO luci: buio-retro luci=0 riquadro=0x0+0+0; luce-retro luci=2771 riquadro=152x125+404+310 (atteso ...)
KO fronte: buio-fronte luci=0 riquadro=0x0+0+0 (atteso ...)
KO stati: buio-fronte-rotto luci=0 riquadro=0x0+0+0; buio-fronte luci=0 riquadro=0x0+0+0 (atteso ...)
KO ossa: visiera di buio-fronte chiari=0 riquadro=0x0+0+0; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=0 riquadro=0x0+0+0 (atteso ...)
ok prima: buio-prima luci=0 riquadro=0x0+0+0
KO ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=0 riquadro=0x0+0+0; buio-retro luci=0 riquadro=0x0+0+0; visiera di ricarica-fronte chiari=0 riquadro=0x0+0+0 (atteso ...)
KO telaio: buio-telaio luci=0 riquadro=0x0+0+0 (atteso ...)
KO notte: notte-retro luci=22 riquadro=69x35+361+281 (atteso luci >= 1380 in 960x440+0+0: di notte, all'aperto, le luci accese come nella scatola)
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1 total=241 s
```

- `luce-retro` 2771 (`152x125+404+310`), `buio-retro` 0: as expected.
- `log-check.txt`: 0 bytes. `client.log`: exactly one `[Debug]: Reloaded resource packs` line (`grep -c` = 1).
- The FAIL reason is exactly `controlli falliti: luci fronte stati ossa ricarica telaio notte` (no `client_shot.sh e' uscito con`, no missing shots).
- New number with no spike counterpart: `notte-retro` has 22 lamp-red pixels without the layer (not 0 like the synthetic copy of Step 6): all `rgb(67,11,12)`, the side lamps' red under the night sky light, just above r > 0.2. Far from 1380, so the KO is right; noted in the README.
- Day measures of this run, for reference: `luce-fronte` 209, `luce-fronte-rotto` 160, `luce-fronte-nudo` 1522.
- All shots looked at (montage): day shots square back/front views (the F5 cycle landed), box shots dark, `buio-prima` and `buio-telaio` in first person with the crosshair (the frame centred), `notte-retro` at night outdoors with stars, floor kept, placed frame out of view. See concerns for the body angle.
- `./gradlew --stop` after the run (one idle daemon), before the build.

## End-of-task commands (Global Constraints)

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` -> `BUILD SUCCESSFUL in 40s` (52 actionable tasks: 31 executed, 2 from cache, 19 up-to-date; the four `test` tasks ran).
- JUnit count (the command of the Global Constraints): `1.20.1-forge 407`, `1.20.1-fabric 407`, `1.21.1-fabric 407`, `1.21.1-neoforge 407`; failures+errors 0 on each. Table: 407 after Task 1. OK.
- `bash tools/check_sources.sh` -> `OK sources`
- `bash tools/check_jars.sh` -> `OK jars`
- `bash tools/check_data.sh` -> `OK data`
- `bash tools/check_art.sh` -> `OK art`
- `bash tools/client/arm_measure.sh --selftest` -> `OK arm_measure` (re-run after the corrections below: `OK arm_measure`)
- `bash tools/client/client_shot.sh --selftest` -> `OK passi` (re-run after the corrections: `OK passi`)
- `bash tools/run_gametests.sh` -> exit 0, four lines `OK <variante>: 256 test obbligatori passati, nessun avviso fuori elenco` (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge)
- Re-run right before the commit, because the list above ran before the last comment-only edits: `bash -n` on the four scripts, both selftests (`OK arm_measure`, `OK passi`), `bash tools/check_sources.sh` (`OK sources`), `git diff --check` clean, no line over 120 columns added (the two in `client_shot.sh`, lines 143 and 304, are at HEAD too), and the three SOLO runs again: `OK 1.21.1-neoforge` on the copy with the layer, the same `FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte` on the copy without it and on the Step 7 folder
- shellcheck: `m4d_shots.sh` gives exactly the three findings `m4a_shots.sh` has at HEAD (SC2034 `measure`, SC1091 `source`, SC2154 `failed`); `arm_measure.sh` the same two SC2015 infos as HEAD (one moved to the new last line of the selftest image chain). No line over 120 columns in the edited scripts, ASCII only.

## Coordinator's four corrections (message received during the task), all applied

1. The daytime claim "(di giorno il conto e' quello delle sole luci)" is not repeated: `arm_measure.sh` and the README definition now say that by day some frame colours are lamp red too, the intact suit seen from behind counts by day as many as in the dark with the lamps lit, the bare frame more (README: measured 1519 to 1530 on 1.21.1-neoforge against 449 in the dark; I re-measured `luce-fronte-nudo`: 1519 spike with layer, 1530 spike without, 1522 my run). The general "same with and without the layer by day" in the `giorno` comment of `m4d_shots.sh` and in the README `giorno` row was narrowed in the same way (it holds for the back view: 2771 both; the bare frame is 1519 vs 1530).
2. `ossa` comment in `m4d_shots.sh`: the visor's bright pixels are the glass highlight texel (about rgb 54,84,90), the body of the glass (about 14,26,31) stays under 40/255, the visor check rests on that highlight (`OSSA_MIN` comment says "il riflesso del vetro" too). Checked on the spike's `buio-fronte` and `ricarica-fronte`: 30 px of rgb(54,84,90), luma 75.7; 240 px of rgb(14,26,31), luma 23.0.
3. `stati` comment in `m4d_shots.sh`: the state-3 shot is framed differently, its lamps in a larger box (24x28+571+363 against 22x24+556+349) and still fewer (160 against 209): safe direction, but it depends on that framing.
4. README "Messaggi innocui": the Sampler2 warning is now "su 1.20.1 e su 1.21.1, a ogni caricamento delle risorse: all'avvio e dopo una ricarica (F3+T), quindi due volte in un'esecuzione di `m4d_shots.sh`". I verified the 1.21.1-neoforge part on my run and on both spike logs (two occurrences, start-up and right after the reload line); the 1.20.1 part is from your check.

After these edits: the three SOLO re-runs (both Step 6 copies, the Step 7 folder) give the same `OK`/`FAIL` lines, and both selftests pass.

## Self-review

- Completeness against the brief: all nine steps; the five files only; thresholds, rects, check names/order, FAIL text, `M4D_SOLO_CONTROLLI`, `grep -c`, `measure` before `source`, the two `unset`s, selftest image/outputs exactly as the shared context.
- Names: new identifiers in English (`lamp_mask`, `bright_mask`, `lamps`, `bright`, `close`, the locals of `checks`), except names the brief fixes (`luci`, `chiari`, `SCENE_RECT`, `VISOR_RECT`, the five `*_MIN`, `M4D_SOLO_CONTROLLI`) and the existing `measure_<misura>` pattern (`measure_luci`, `measure_chiari`). The printed lines stay Italian like every other script in `tools/client/` (`ERRORE:`, `ok`/`KO`, `controlli falliti`, as the brief's interfaces fix them). Comments in Italian with ASCII apostrophes; the design is cited as "design M4 par. 16" (no plan/task references); no personal data, no model or vendor names.
- YAGNI: no new helper in `measure_lib.sh`; the reload line count is a plain `grep -c`.
- On the commit's added lines, a grep for plan/task/step references and model or vendor names finds nothing.
- Not done on purpose: no `rm` of `client.log` before the run (checks only run when all freshly-removed shots exist, which implies `client_shot.sh` removed and rewrote the log).

## Concerns

1. **`notte-retro` is oblique, not a square back view.** (Resolved by `04b88de`: see "Fix before review".) In phase 6 `tp Exo 0.5 -60 -1.5 180 15` turns the head 180 degrees; standing still, the body follows only to within about 50 degrees (the behaviour the `client_shot.sh` comment describes at start-up, which it fixes with a short walk). The shot shows the suit turned about 45-50 degrees to the camera (the final `back.png` and `quarter.png` too, after the turn back in phase 7), whereas `luce-retro`/`buio-retro`/`ricarica-retro` are square. With the layer, the night count will therefore differ from 2771 for geometric reasons, not lighting ones; the check only needs >= 1380, so it may well still pass, but "the count at night equals the dark one" (plan decision 6) will not hold as stated. I did not tune the steps (they are the plan's verbatim). Possible remedy, if wanted: after the phase-6 tp, align the body as `client_shot.sh` does (a short `@tieni w 0.8` and the same tp again), or arrange phase 5/6 so that the night shot needs no 180-degree turn. The committed text makes no equality claim to fix: `m4d_shots.sh` lines 111-112 give 2771 only for day, box and after F3+T, and lines 63-64 and README line 211 say only that the lamps are lit at night "come nella scatola" (a threshold check). So the open point is the steps, not the wording: `notte` has never been seen green on a real night frame (Step 6's `ok notte` is `buio-retro` copied), and whether the oblique view clears 1380 with the layer is unknown until Task 2 runs it; worth deciding before Task 2. Shot: `<scratchpad>/step7-oEmb/notte-retro.png`; montage of all shots: `<scratchpad>/step7-montage.png`.
2. **Final `front.png` shows only a close-up texture** (resolved by `04b88de`: see "Fix before review"; the three final shots remain three-quarter views): phase 7 puts the player at 0.5 -60 0.5 facing south and the placed frame stands at 0.5 -60 4.5, where the third-person front camera ends up (5 KB PNG). Not measured, cosmetic; follows the plan's steps.
3. **README edits slightly beyond the brief's explicit list** (to keep existing lists true): the env-var rows and "Quanto dura" (durations I measured only), and one sentence with the no-layer result of Step 7.

## Commit

`a4021d4 test: le luci della tuta nel client vero (misure luci e chiari, sequenza m4d_shots.sh, rossa su main)`: only the five files (377 insertions, 13 deletions), with the two attribution lines; signed by the environment (the commit has its `gpgsig` header), not pushed.

While the game tests ran, `docs/superpowers/specs/2026-11-19-m4-stazione-design.md` showed up modified in the working tree (not by me, mtime 20:42); it was committed as `4740946` before my commit, so `a4021d4` sits on top of it and the tree is clean.

Fix before review: `04b88de test: m4d_shots.sh, di notte la tuta torna dritta prima dello scatto e gli scatti finali escono dal telaio` (see the section below).

## Fix before review

This section covers the coordinator's pre-review message on the oblique night shot and the final `front.png` inside the placed frame, matched by plan commit a19d680. Its rulings are done exactly as the regenerated "La sequenza" says. The plan's waits and walk straightened the body on the first run, so nothing was tuned.

- `tools/client/m4d_shots.sh`:
  - Phase 6 is now: `fill ... air`, `time set midnight`, `tp Exo 0.5 -60 -1.5 180 15`, `@attendi 2`, `@tieni w 0.8`, the same `tp`, `@attendi 4`, then `F`, `@attendi 4`, `@scatto notte-retro`, `F`, `F`, `@attendi 1`.
  - Phase 7 is now: `time set noon`, `tp Exo 0.5 -60 -3.5 0 0`, `@attendi 4`.
  - The header comment of phases 6 and 7 and the comments on the step list say why (body lag after the 180-degree turn; the front camera kept out of the placed frame).
  - The duration was updated to this run: 243 s, of which 231 s in `client_shot.sh`.
- `tools/client/client_shot.sh`: `"@tieni w 0.8"` added to the selftest's valid steps, after the F5 and F3+t ones.
- `tools/client/README.md`:
  - The selftest keys now read `F5`, `F3+t` and `w`, the keys of `m4d_shots.sh`.
  - The `m4d_shots.sh` paragraph now describes the walk and tp in phase 6 and the 0,5 -60 -3,5 end position.
  - "Quanto dura" now says 243/231 s.
  - The no-layer night count in the thresholds paragraph went from 22 to 48, the value this sequence now gives. It is a measured fact that changed with the view, not a change to any check. I flag it because the message said "no change" for the 22 dim-red night pixels; it is yours to accept or revert.

Expanded step list: 89 entries. Its tail matches "La sequenza" phases 6 and 7 entry for entry. With `EXO_SHOT_STEPS_ONLY=true` through the script the count is `OK passi: 72` (it was 70).

Commands and outputs, all run after the last edit:

```
bash -n: ok
tools/client/m4d_shots.sh:0
tools/client/client_shot.sh:0
$ bash tools/client/client_shot.sh --selftest
OK passi
exit=0
$ bash tools/client/arm_measure.sh --selftest
OK arm_measure
exit=0
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step6-con-0Jd7
OK 1.21.1-neoforge: scatti in <scratchpad>/step6-con-0Jd7
exit=0
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step6-senza-hKoU
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix7-6hYH
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1
$ git diff --check
exit=0
$ bash tools/check_sources.sh
OK sources
exit=0
$ constraint grep on added lines
matches=0
```

The full lines of the two Step 6 copies are unchanged from Step 6:

- with the layer: nine `ok` with 2771 `152x125+404+310`, 209, 160, chiari 30, 72, and `notte` 2771 (this is `buio-retro` copied in);
- without the layer: `ok giorno` and `ok prima`, seven `KO`, and `FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte`.

Step 7 again, on the real client. `./gradlew --stop` stopped the idle daemon left by the game tests first.

```
$ EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix7-6hYH
[231s] log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti
[231s] fatto in 231 s, chiusura
ok giorno: luce-retro luci=2771 riquadro=152x125+404+310
KO luci: buio-retro luci=0 riquadro=0x0+0+0; luce-retro luci=2771 riquadro=152x125+404+310 (atteso buio >= 1380 in 960x440+0+0 e |buio - giorno| <= giorno / 20: al buio le luci di giorno)
KO fronte: buio-fronte luci=0 riquadro=0x0+0+0 (atteso luci >= 100 in 960x440+0+0: le luci di fronte, al buio)
KO stati: buio-fronte-rotto luci=0 riquadro=0x0+0+0; buio-fronte luci=0 riquadro=0x0+0+0 (atteso 0 < rotto < integro in 960x440+0+0: nello stato 3 alcune spie sono spente)
KO ossa: visiera di buio-fronte chiari=0 riquadro=0x0+0+0; visiera di buio-fronte-nudo chiari=0 riquadro=0x0+0+0; buio-fronte-nudo luci=0 riquadro=0x0+0+0 (atteso chiari >= 10 dell'integro e 0 del nudo in 80x12+440+266 (senza elmo nessuna visiera accesa); luci del nudo >= 220 in 960x440+0+0 (le luci del telaio))
ok prima: buio-prima luci=0 riquadro=0x0+0+0
KO ricarica: righe "Reloaded resource packs" in client.log 1; ricarica-retro luci=0 riquadro=0x0+0+0; buio-retro luci=0 riquadro=0x0+0+0; visiera di ricarica-fronte chiari=0 riquadro=0x0+0+0 (atteso una riga; ricarica >= 1380 in 960x440+0+0 e |ricarica - buio| <= buio / 20; chiari >= 10 in 80x12+440+266: dopo F3+T le luci restano accese)
KO telaio: buio-telaio luci=0 riquadro=0x0+0+0 (atteso luci >= 30 in 960x440+0+0: le luci del telaio piazzato, al buio)
KO notte: notte-retro luci=48 riquadro=152x2+404+310 (atteso luci >= 1380 in 960x440+0+0: di notte, all'aperto, le luci accese come nella scatola)
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1 total=243 s
```

- The same seven `KO` and `FAIL 1.21.1-neoforge` as the first Step 7 run. `log-check.txt` is 0 bytes. `client.log` has one `Reloaded resource packs` line (`grep -c` = 1) and the two harmless Sampler2 warnings.
- **New `notte` count without the layer: 48**, box `152x2+404+310`. All 48 pixels are `rgb(67,11,12)`: the lamps' top faces under the night sky.
  - The box starts at the same corner as the back-view lamp box `152x125+404+310`, with the same width, so the view is now square.
  - The first run gave 22 in `69x35+361+281`, oblique.
  - Another 32 lamp-red pixels, `rgb(72,8,6)` in `4x8+142+486`, are in the suit HUD under `SCENE_RECT`. They are in `buio-retro` too and are not counted.
  - Far from 1380, so the `KO` is right.
- I looked at the shots (montage: <scratchpad>/fix7-montage.png):
  - `notte-retro` shows the suit straight, back to the camera, like `luce-retro` and `buio-retro`. The first run's oblique shot is beside it for comparison.
  - `front.png` is now outside the placed frame: the suit is visible on the stone floor with the sky behind, and is no longer a close-up texture.
- Observation, no change made: the three final shots (`back.png`, `front.png`, `quarter.png`) are still three-quarter views, because phase 7's `tp` turns the head 180 degrees with no walk (the same body lag). They are not measured, and the plan's phase 7 has no walk, so I left them. If wanted, a short walk south and the same `tp` would square them; at 0,5 -60 -3,5 a walk south of about 3.5 blocks stays clear of the frame.
- Folder: <scratchpad>/fix7-6hYH.

Commit: `04b88de test: m4d_shots.sh, di notte la tuta torna dritta prima dello scatto e gli scatti finali escono dal telaio`. It holds only `tools/client/m4d_shots.sh`, `tools/client/client_shot.sh` and `tools/client/README.md` (20 insertions, 13 deletions), with the same two trailers. It sits on a19d680 and is not pushed. The tree is clean. No Gradle build and no game tests, as instructed (only shell and docs changed).

## Fix round 1

This round fixes review finding B1: `prima` looked for lamp red only in `SCENE_RECT`, so rows 440-539 were never checked. It follows the coordinator's ruling and the plan as amended in a2c2a31 (the regenerated contesto-comune.md: check table, `prima` row, decision 7).

What changed:

- `tools/client/m4d_shots.sh`:
  - A new constant, `HUD_RECT=176x70+4+466`, sits next to `SCENE_RECT` and `VISOR_RECT`. Its comment gives the reason and the measured value: the suit HUD with the right hand, the same box as `HUD_RIGHT` of `arm_measure.sh`; 32 lamp pixels in `buio-prima`, box `4x8+142+486`, the HUD cell, with and without the layer.
  - `prima` measures `luci` of `buio-prima` twice: on the whole shot with no rectangle, and in `HUD_RECT`.
  - `prima` is ok only when both measures succeed (both values >= 0) and whole minus HUD is 0. A failed measure gives KO through both the condition and `verdict`.
  - The verdict line prints both measure lines with their boxes: `buio-prima ...; HUD di buio-prima ...`. The expected text is `luci di tutto lo scatto - luci in 176x70+4+466 = 0: nessun rosso lampada sullo schermo fuori dall'HUD della tuta`.
  - `first_hud` is added to the function's locals; the `local` list is now on two lines.
- The header of `m4d_shots.sh`:
  - The general note on counting lamps in `SCENE_RECT` now names `prima`'s exception (the whole shot minus `HUD_RECT`).
  - The `prima` paragraph now says what the check guards: no lamp red anywhere on the screen outside the suit HUD, that is, no light out of place in first person, including the rows under `SCENE_RECT`.
  - It also says that in the rest pose the back cell and chest lamps would fall below the screen edge and the forearm lamp stays out of frame (design M4 par. 16). So the check is only for absence, and the poses that move the arm are in the checklist, `docs/test-in-gioco/m4d-grafica.md`.
  - It no longer claims that `prima` sees the cell or the chest lamps.
- `tools/client/README.md`:
  - The `prima` row: both measures, "tutto lo scatto meno `HUD_RECT` 0" with 32 and 32 in `4x8+142+486`, and the same wording as the header.
  - The constants sentence now reads "con `SCENE_RECT`, `VISOR_RECT` e `HUD_RECT`".
  - The m4d paragraph's general sentence ("Le luci ... si contano nella scena") now names `prima`'s exception too, so it does not contradict the row. This sentence was not on your list.
- The 32 also holds on 1.20.1-forge: I measured `buio-prima` in the spike runs glowB-f20 and glow3-f20 (and in glowB-n21 and neg-n21): whole 32, HUD 32, scene 0, all in `4x8+142+486`. 1.20.1-fabric and 1.21.1-fabric are still unmeasured, as the review says.
- Left alone, as instructed: the other review notes (README line 213, the selftest colours, SOLO mode, the fx boundaries, the three final shots).

Commands and outputs (all after the last edit):

```
$ bash -n tools/client/m4d_shots.sh
exit=0
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step6-con-0Jd7
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok lines: 9
KO lines: 0
OK 1.21.1-neoforge: scatti in <scratchpad>/step6-con-0Jd7
exit=0
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/step6-senza-hKoU
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok lines: 2
KO lines: 7
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix7-6hYH
ok prima: buio-prima luci=32 riquadro=4x8+142+486; HUD di buio-prima luci=32 riquadro=4x8+142+486
ok lines: 2
KO lines: 7
FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte
exit=1

== patch 20x12 rgb(200,30,25) at 760,470 in a copy of step6-con-0Jd7 (<scratchpad>/fix1-neg-760-470-bz4b)
   patch pixels: luci=240 riquadro=20x12+760+470
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix1-neg-760-470-bz4b
KO prima: buio-prima luci=272 riquadro=638x24+142+470; HUD di buio-prima luci=32 riquadro=4x8+142+486 (atteso luci di tutto lo scatto - luci in 176x70+4+466 = 0: nessun rosso lampada sullo schermo fuori dall'HUD della tuta)
FAIL 1.21.1-neoforge: controlli falliti: prima
exit=1
== patch 20x12 rgb(200,30,25) at 50,445 in a copy of step6-con-0Jd7 (<scratchpad>/fix1-neg-50-445-HOVS)
   patch pixels: luci=240 riquadro=20x12+50+445
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix1-neg-50-445-HOVS
KO prima: buio-prima luci=272 riquadro=96x49+50+445; HUD di buio-prima luci=32 riquadro=4x8+142+486 (atteso luci di tutto lo scatto - luci in 176x70+4+466 = 0: nessun rosso lampada sullo schermo fuori dall'HUD della tuta)
FAIL 1.21.1-neoforge: controlli falliti: prima
exit=1
== patch 20x12 rgb(200,30,25) at 60,500 in a copy of step6-con-0Jd7 (<scratchpad>/fix1-neg-60-500-DrT0)
   patch pixels: luci=240 riquadro=20x12+60+500
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix1-neg-60-500-DrT0
ok prima: buio-prima luci=272 riquadro=86x26+60+486; HUD di buio-prima luci=272 riquadro=86x26+60+486
OK 1.21.1-neoforge: scatti in <scratchpad>/fix1-neg-60-500-DrT0
exit=0

== buio-prima.png replaced by a text file, in a copy of step6-con-0Jd7 (<scratchpad>/fix1-broken-jo3h)
$ M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <scratchpad>/fix1-broken-jo3h
KO prima: buio-prima misura-non-riuscita; HUD di buio-prima misura-non-riuscita (atteso luci di tutto lo scatto - luci in 176x70+4+466 = 0: nessun rosso lampada sullo schermo fuori dall'HUD della tuta)
FAIL 1.21.1-neoforge: controlli falliti: prima
exit=1

$ bash tools/client/arm_measure.sh --selftest
OK arm_measure
exit=0
$ bash tools/client/client_shot.sh --selftest
OK passi
exit=0
$ bash tools/check_sources.sh
OK sources
exit=0
$ git diff --check
exit=0
$ lines over 120 columns in m4d_shots.sh / non-ASCII characters
0
0
$ shellcheck tools/client/m4d_shots.sh (codes)
      1 SC1091
      1 SC2034
      1 SC2154
$ grep added lines for plan/task references and model or vendor names
0
```

Summary of the covering checks:

- Step 6 copies: with the layer, nine `ok` and `OK`, with `prima` 32 and 32; without it, the same seven `KO`, with `prima` ok.
- The 04b88de Step 7 folder: `prima` ok with 32 and 32, and the same seven `KO`.
- Negative copies: the patch at 760,470 (below 440, outside the hotbar and the HUD) now gives `KO prima` and `FAIL ...: controlli falliti: prima`; before this fix it was the reviewer's false OK. The patch at 50,445 gives `KO`. The patch at 60,500, inside `HUD_RECT`, stays `ok`.
- An unreadable `buio-prima.png` gives `KO prima` with `misura-non-riuscita` in both measures.
- Selftests, `OK sources` and `git diff --check` all pass. shellcheck shows the same three codes as before.

No real-client run, no Gradle build and no game tests, as instructed (only shell and docs changed).

Commit: `ca0cdf3 test: m4d_shots.sh, il controllo prima guarda tutto lo schermo fuori dall'HUD della tuta`.

- It holds only `tools/client/m4d_shots.sh` and `tools/client/README.md` (29 insertions, 15 deletions), with the same two trailers.
- It sits on a2c2a31 and carries the environment's `gpgsig` header.
- Not pushed; the tree is clean.
