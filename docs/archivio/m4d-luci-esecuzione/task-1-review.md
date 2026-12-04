# Task 1 review (workflow wf_9ac4367b-d9a): two lenses, two refuters per serious finding

## Lens: spec-quality — spec compliant, quality Approved
### Spec Compliance

- ✅ **Spec compliant.** All five files in the brief have their hunk, and nothing outside them changed.
  - **`arm_measure.sh`**:
    - The two masks (`:133-142`) match the definitions: `r>0.2 && g<0.45*r && b<0.45*r` and `0.299r+0.587g+0.114b > 40/255`.
    - `measure_luci` and `measure_chiari` (`:237-255`) follow the form of `magenta`.
    - The usage lines (`:81-82`), the `case` branches and the unknown-measure message are updated, and so is the header (`:25-32`, `:38`, and the definitions at `:51-56`).
    - `buio.png` (`:282-284`) uses the exact colours and rectangles.
    - The five `expect` lines are at `:313-318`.
    - I checked the arithmetic of the expected outputs against the drawn rectangles: 800+300 = 1100 in box 130x20+100+100, 300, 0, 800+200 = 1000 in box 220x20+100+100, and 200. All match.
    - `grep -c expect` gives 20, as "venti uscite note" says.
  - **`m4d_shots.sh`**:
    - The step array (`:136-164`) matches "La sequenza" entry for entry, including amended phases 6-7 (`:158-163`). It has 89 entries, 72 of them client steps, as the report says.
    - There are 13 shots (`:165-166`).
    - Each threshold is half the measured value, rounded down to the ten: 1380, 100, 220, 30 and 10 (`:117-128`). Each has its measured value and box beside it.
    - The nine checks run in the order and with the conditions of the table (`:202-270`). `close` (`:197-200`) computes |a-b| <= b/20.
    - Other requirements are met:
      - the two `unset`s are at `:91` and `:94`;
      - `measure` (`:97`) is set before the `source` (`:192`);
      - `grep -c` is at `:245`;
      - `M4D_SOLO_CONTROLLI` is at `:170`;
      - the FAIL and exit-code plumbing is at `:272-285`;
      - a wrong argument count exits 2 (`:99-102`).
  - **`measure_lib.sh`**: the header names `m4d_shots.sh`.
  - **`client_shot.sh`**: `F5`, `F3+t` and `w` are in the selftest's valid steps. `w` belongs to the amended phase 6.
  - **`README.md`**:
    - the usage lines;
    - the m4d paragraph and the table of nine checks (`:199-211`);
    - the thresholds paragraph (`:213`);
    - the `measure_lib.sh` paragraph;
    - the selftest keys;
    - the two table rows and the two pixel definitions.
    - The env-var rows, "Quanto dura" and Sampler2 edits go beyond the brief's list, but they keep existing lists accurate. Nothing is over-built.
  - **"Ogni controllo dice dove"**: I judged this compliant. Every verdict prints the measure's exact `riquadro=` and its expected text names `SCENE_RECT` or `VISOR_RECT`. The plan's table asks for no check on where the box falls (no `box`/`inside`).
- **Checks I ran outside the diff, one per named risk:**
  - *A failed measure could pass (semantics of `val`/`verdict`).* I read `measure_lib.sh`. `val` returns -1 when the name is missing (`:25-32`), and `verdict` forces KO on `misura-non-riuscita` (`:49-57`). A missing `client.log` also ends as KO (`m4d_shots.sh:245-246`). Closed.
  - *The run and exit plumbing could differ from `m4a_shots.sh`.* I grepped `m4a_shots.sh:300-416`: the structure is the same as `m4d_shots.sh:169-285`. Closed.
  - *A stale `client.log` could satisfy `ricarica`.* `m4d_shots.sh:174-175` does not remove the log, but `client_shot.sh:323-327` removes `$out/client.log` at the start of every run. `client_shot.sh:462` copies it back only once a client has started, and shots exist only after that point. Closed.
  - *How the design is cited.* `design M4 par. N` is the existing form in `tools/client/*.sh` (`m4c_shots.sh:4`, `m3d_shots.sh:11`). The edited scripts are ASCII only. Closed.
  - *Factual claims in the docs.* The starting pitch of 15 is at `client_shot.sh:564,575`. The wording "sei pezzi ... con una cella carica" already appears in the m4c paragraph (`README.md:173`). Closed.
  - *A reference to a missing file.* `docs/test-in-gioco/` has no `m4d-grafica.md` yet. Listed under ⚠️.
  - *Forbidden references and line length.* A grep of the added lines for plan, task, registro, revisione, model or vendor names and personal names found 0 hits. No script line is over 120 columns.
- ⚠️ **Cannot verify from the diff:**
  - `notte` has never passed on a real frame; Step 6's `ok notte` measured `buio-retro` copied in.
  - The build, JUnit, `check_jars`, `check_data`, `check_art` and gametest results predate the final edits; for `04b88de` they were not run at all.
  - The real-client and SOLO results are known only from the report.
  - The other three variants were not run.
  - `m4d-grafica.md` (`m4d_shots.sh:77`) waits for Task 3.
  - The coordinator's corrections and the Sampler2 claim for 1.20.1 are not visible in the diff.

### Strengths

- **The sequence is exact.** The step array follows the plan, including the amended night walk and final tp. The comments on each phase explain why, for example the body lag after a 180-degree turn (`m4d_shots.sh:26-38`, `:156-163`).
- **Failure cannot pass silently.** A failed measure, a missing log and missing shots all end in KO or FAIL. A failed `client_shot.sh` run cannot hide behind stale shots, because the shots are removed first (`:174-175`).
- **Thresholds and outputs can be traced back.** Each threshold carries the measured value and box, and each verdict prints the full measure line with `riquadro=`. Fragile points are written down where they matter: the `stati` comparison depends on how the shot is framed (`:51-54`), and `ossa` relies on the glass highlight texel (`:58-59`).
- **The evidence is thorough.** Both spike folders were checked without a client (nine `ok` with the layer, and the exact FAIL line without it), and the real client ran on the branch twice. The 22→48 change in the night count was reported openly rather than smoothed over.

### Issues

#### Critical (Must Fix)

None.

#### Important (Should Fix)

None.

#### Minor (Nice to Have)

- **A1 — `tools/client/arm_measure.sh:282-284, 313-318`: the selftest fixes only part of the two pixel definitions (content fixed by the plan).**
  - I checked every selftest colour against each clause. Dropping `g<0.45*r` or `r>0.2` changes no result; only dropping the `b` clause is caught, through con.png's magenta.
  - For `chiari`, any threshold between 33.9 and 92.7 passes, while the visor highlight that `ossa` and `ricarica` depend on is 75.7.
  - So an edit that lets the frame's brass count as lamp red, or that raises the threshold to 80/255, still prints `OK arm_measure`.
  - Fix, with the coordinator: add colours that fail only the g clause (rgb(200,120,30)) and only the r floor (rgb(45,5,5)), plus a non-red colour with luma just above 40 (rgb(30,50,60), luma 45.2), with their `expect` lines.
- **A2 — `tools/client/arm_measure.sh:133-142, 237-255`: three copies of the same measure and mask functions (the plan asks for this).**
  - `measure_luci` and `measure_chiari` repeat `measure_magenta` line for line, and `lamp_mask` and `bright_mask` repeat `magenta_mask` apart from the fx expression.
  - The plan asks for this form ("nella forma di `magenta`"), and the units are small, so it does not block a merge.
  - Optional: one `fx_mask` helper and one `measure_fx` helper shared by all three measures.
- **A3 — `tools/client/README.md:213`: the result without the layer drops the "measured rectangles" qualifier.**
  - "0 luci e 0 pixel chiari in ogni scatto" holds only inside `SCENE_RECT` and `VISOR_RECT`. The first-person box shots contain the crosshair's bright pixels, as README:199 itself says, and the report found 32 lamp-red HUD pixels just below the scene.
  - Fix: write "0 luci nella scena e 0 chiari nella visiera, in ogni scatto misurato".

### Assessment

**Task quality:** Approved

**Reasoning:** The two measures, the sequence and the nine checks match the plan, including the amended phases 6-7. The thresholds and the exit plumbing are correct, and every failure path ends in KO or FAIL. What remains is selftest coverage and documentation polish, plus the `notte` check, which only Task 2's run with the layer can confirm.

### Findings (structured)

- **A1 Minor** `tools/client/arm_measure.sh:282-284, 313-318` — Selftest fixes only one of the three luci clauses and only the lower side of the chiari threshold
  - Detail: I evaluated every selftest colour against each clause. The colours are buio.png's background 10,10,12, 220,40,30, 90,10,10 and 120,220,230, plus con.png's sky, grass, magenta and grey. Removing g<0.45*r or r>0.2 from lamp_mask changes no colour's result, because every colour that fails those clauses also fails b<0.45*r. Only removing the b clause is caught: con.png's magenta would count, giving 'luci con' 28000. For chiari, the nearest colours have luma 33.9 (dark red, not bright) and 92.7 (bright red). Any threshold between them passes the selftest, yet the visor highlight that ossa and ricarica depend on is 75.7. Failure scenario 1: an edit drops the g clause. The frame's brass and orange then count as lamp red (rgb(200,120,30) would), and the selftest still prints 'OK arm_measure'. Failure scenario 2: an edit raises the chiari threshold to 80/255. The visor count drops to 0, ossa fails with the layer, and the selftest still passes. The plan fixes the image and the five outputs ('venti uscite note'), so this is Minor.
  - Fix: With the coordinator, since the plan's selftest table changes: add three colours to buio.png. One fails only the g clause, e.g. rgb(200,120,30). One fails only the r floor, e.g. rgb(45,5,5). One is not red and has luma just above 40, e.g. rgb(30,50,60) at 45.2. Add an expect line for each and update the luci and chiari outputs that change.

- **A2 Minor** `tools/client/arm_measure.sh:133-142, 237-255` — measure_luci and measure_chiari copy measure_magenta line for line (the plan asks for this)
  - Detail: measure_luci (237-245) and measure_chiari (247-255) repeat measure_magenta (227-235) line for line; only the mask function and the output label differ. lamp_mask and bright_mask (133-142) repeat magenta_mask (127-130); only the fx expression and the error text differ. Each now exists in three copies, and the next pixel-class measure would add a fourth. The plan asks for exactly this form ('nella forma di magenta: una maschera per misura ... come magenta_mask'), and the units are small and readable, so I would not block a merge over it.
  - Fix: Optional, the coordinator's call: write one fx_mask helper (expression, description, shot, mask) and one measure_fx helper (name, expression, description, shot, optional rectangle), and use them for magenta, luci and chiari.

- **A3 Minor** `tools/client/README.md:213` — The no-layer result drops the 'in the measured rectangles' qualifier
  - Detail: README:213 says that without the layer the box shots have '0 luci e 0 pixel chiari in ogni scatto'. That is true only inside SCENE_RECT and VISOR_RECT. The first-person box shots (buio-prima, buio-telaio) contain the crosshair's bright pixels: the plan gives 260, and README:199 itself says the crosshair is bright in first person. The report also measured 32 lamp-red pixels of the suit HUD (4x8+142+486), just below SCENE_RECT, in buio-retro. Someone who runs arm_measure.sh luci or chiari on a whole shot to reproduce the claim gets non-zero counts and may suspect the measure. The plan's own wording kept a qualifier ('in ogni scatto della tuta in terza persona').
  - Fix: Write '0 luci nella scena e 0 chiari nella visiera, in ogni scatto misurato'.

### Cannot verify
- notte has never passed on a real frame. Step 6's 'ok notte' measured buio-retro copied in as notte-retro. The real night count with the layer, and whether the straightened view clears 1380, first appears in Task 2's run: compare it there with 2771.
- The end-of-task gates were not re-run at head. The build, JUnit 407 on each variant, check_jars, check_data, check_art and run_gametests (256 on each variant) ran before the last comment edits of a4021d4 and not at all for 04b88de (shell and docs only, as instructed). At head only bash -n, the two selftests, check_sources and the SOLO runs were repeated. Commit signatures and trailers are not visible in the diff.
- The real-client runs (Step 7, twice) and the Step 6 SOLO outputs are known only from the report. Their folders are in the scratchpad.
- Only 1.21.1-neoforge was run, as the brief asks. On the two Fabric variants and on 1.20.1-forge with the real client, the sequence and the 'Reloaded resource packs' line in client.log have not been seen.
- docs/test-in-gioco/m4d-grafica.md does not exist yet. m4d_shots.sh:77 and the README m4d paragraph point to it, and Task 3 must create it at exactly that path.
- The coordinator's mid-task corrections and the README's new Sampler2 claim for 1.20.1 (which the report credits to the coordinator) are not visible in the diff. The controller should confirm the 1.20.1 part.

## Lens: measures — spec issues, quality Needs fixes
### Verdict
**Needs fixes.** The two measures and the nine checks hold up on every real shot: the selftest passes, the plan's nine `ok` with the layer and seven `KO` without it are reproduced, I found no false FAIL, and no robustness case gave a false OK in a full run. But two checks miss plausible broken layers. `prima` never looks at rows 440-539, where half of the first-person arm is (B1). And no check looks at the suit outside the lamps, so a glow pass that blackens the rest of the suit would pass all nine (B2, inferred).

### Checks 1-6 (each with evidence)

#### 1. The masks: correct, except a 1-ulp error at four exact-boundary colours (B3)
- **Selftest:** `bash tools/client/arm_measure.sh --selftest` gives `OK arm_measure` (14.5 s).
- **ImageMagick build:** 6.9.12-98, Q16, HDRI off. An 8-bit value v is read as v*257, so fx `r` is v/255 after two roundings.
- **Formats:**
  - The shots are 8-bit sRGB PNGs (gAMA 0.4545), and IM does not linearise them on read.
  - `-alpha off` comes before the fx (arm_measure.sh:134, 140).
  - 16-bit and RGBA (alpha 0) copies of buio-fronte give the same luci 209 and chiari 30.
- **Exhaustive test.**
  - Input: 154038 colours, namely every (r,g,0), every (r,0,b), the 256 greys, and the 22710 colours with |299r+587g+114b-40000| <= 300.
  - Method: the two fx lines run verbatim, compared with the exact rules r > 51, 20g < 9r, 20b < 9r and 299r+587g+114b > 40000.
  - `chiari`: 0 deviations.
  - `luci`: 4 deviations, all at exact equality. They are counted although "g < 0,45 r" (contesto-comune.md:79) excludes them: (140,63,0), (140,0,63), (180,81,0), (180,0,81).
  - The integer fx proposed in B3's fix gives 0 deviations on the same 154038 colours.
- **Boundary patches through the script (100 px each):**

| Patch | luci | chiari |
|---|---|---|
| rgb(51,0,0) | 0 | |
| rgb(52,0,0) | 100 | |
| rgb(100,45,0) | 0 | |
| rgb(100,44,0) | 100 | |
| rgb(100,0,45) | 0 | |
| rgb(100,0,44) | 100 | |
| grey 40 | | 0 |
| grey 41 | | 100 |
| rgb(140,63,0) | 100 (the boundary error) | |

- **buio.png by hand (arm_measure.sh:282-284):**

| Colour | Pixels | Lamp red | Bright |
|---|---|---|---|
| rgb(220,40,30) | 800 | yes (40 and 30 < 99) | yes (L 92.7) |
| rgb(90,10,10) | 300 | yes (10 < 40.5) | no (L 33.9) |
| rgb(120,220,230) | 200 | no | yes (L 191.2) |
| background rgb(10,10,12) | rest | no | no (L 10.2) |

- **Expected outputs:** all five match the plan's table and arm_measure.sh:313-318.
  - luci of buio.png: 1100 in 130x20+100+100.
  - luci in 100x30+150+95: only the dark red, 300 in 30x10+200+100.
  - chiari of buio.png: 1000 in 220x20+100+100.
  - chiari in 100x100+250+50: only the cyan, 200 in 20x10+300+100.
  - luci of con.png: 0. Its magenta (200,0,200) fails b < 0,45 r, and its greys, sky and grass are not lamp red.
- **Real colours are far from every boundary:**
  - lamps: g/r 0.11-0.174, b/r <= 0.118, r >= 75, e.g. (88,10,7) and (156,26,18);
  - visor glass: rgb(14,26,31), L 23;
  - glass highlight: about rgb(54,84,90), L 75.7.

#### 2. SOLO on fresh spike copies: matches the plan
- **Setup.**
  - Copies of prova-con-strato and prova-senza-strato are in <scratchpad>/rev2-Wvm5/con and .../senza.
  - buio-retro.png was copied as notte-retro.png.
  - Command, from the repository root: `M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <copy>`.
- **With the layer:** nine `ok`, then `OK 1.21.1-neoforge: scatti in ...`, exit 0.

| Check | Values |
|---|---|
| giorno | 2771 in 152x125+404+310 |
| luci | 2771 and 2771 |
| fronte | 209 in 22x24+556+349 |
| stati | 160 in 24x28+571+363, against 209 |
| ossa | visor 30 in 6x5+462+270; nudo visor 0; nudo luci 449 in 237x188+362+234 |
| prima | 0 |
| ricarica | 1 reload line; 2771; 2771; visor 30 |
| telaio | 72 in 12x14+524+273 |
| notte | 2771 |

- **Without the layer:**
  - `ok giorno` and `ok prima`;
  - seven `KO`, all at 0 with riquadro 0x0+0+0 (ricarica with 1 reload line);
  - `FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte`, exit 1.
- **State afterwards:** `sha256sum -c` on the 32 spike files shows them unchanged, `git status --porcelain` is empty, and HEAD is 04b88de.

#### 3. The nine checks
**Rectangles.**
- SCENE_RECT 960x440+0+0 (m4d_shots.sh:110) stops above the hotbar (x 298-661) and above the suit HUD at 176x70+4+466. The HUD's cell icon holds 32 lamp-red px at 4x8+142+486.
- VISOR_RECT 80x12+440+266 (:111) holds the four glass strips (x about 443-517, y about 270-275). The 30-px highlight sits 22 px from its left edge, 4 px from the top and 3 px from the bottom.
- On the nudo, VISOR_RECT holds the player's face and the frame's head-cage bars (x 440-452 and 508-519, day L 42-102). All of them are at L <= 10 in the dark.

**Comparisons.** They match the plan's table.
- `-ge` for the five minimums.
- `-gt 0`, plus `-lt` against the intact suit, for stati (:223).
- `-eq 0` for the nudo visor (:231) and for prima (:240).
- `close`: |a - b| <= b/20 in integers, so 138 for 2771 (:197-200).
- `grep -c -F` must give 1 for the reload line (:245-250).
- A failed measure prints `misura-non-riuscita`, which `verdict` turns into KO (measure_lib.sh:51). `val` returns -1 for a missing value, which fails every comparison.

**False-FAIL margins.** None is thin.
- **`ossa`:** in con/buio-fronte-nudo, VISOR_RECT grown by 20 px on every side (120x52+420+246) still has chiari 0. The first bright pixels appear only at 40 px (188 in 160x92+400+226).
- **Day counts over the four runs (spike con, spike senza, step7-oEmb, fix7-6hYH):**
  - luce-fronte: 209 in all four;
  - luce-fronte-rotto: 160 in all four;
  - luce-fronte-nudo: 1519-1530;
  - visor chiari of luce-fronte: 719 in all four.
- **`ricarica`:** the reload ends 1.5 s after the chat line.
  - fix7-6hYH client.log: the chat line is at 20:56:22.451 and the last reload line, "Loaded 0 entity animations", at 20:56:23.962. In the spike the gap is 1.7 s.
  - ricarica-retro is written at 20:56:57.134, 33 s after the end of the reload.

**Broken layers.** "Measured" means seen in a real run; "inferred" means worked out from the measured shots, with no broken build.
- **Lights black or not drawn:** luci, fronte, stati, ossa, ricarica, telaio and notte go to 0 and KO (measured: the senza run).
- **Lights drawn everywhere** (the suit texture instead of the mask): dark equals day, so luci, fronte, stati, ricarica, telaio and notte pass. Only `ossa` catches it, through the head-cage bars in the nudo VISOR_RECT (day L 42-102 > 40) (inferred; see B2).
- **Hidden bones lit:** the bare frame would show the helmet visor's 30-px highlight in VISOR_RECT, so `ossa` gives KO (inferred from buio-fronte).
- **State-3 lamps lit anyway:** about 266 px (209 x the box ratio 672/528), which is >= 209, so `stati` gives KO (inferred).
  - The rotto shot is framed closer: `differenza` against luce-fronte gives 6725 and 6650 px in the side boxes 280x440+0+0 and 280x440+680+0, all in the floor band y 397-439, and 0 in the sky box 960x150+0+0.
  - So `stati` relies on that framing, but in the safe direction.
- **Lights lost after F3+T:** nothing drawn, or the missing-texture checkerboard (magenta and black, not lamp red), gives KO ricarica (inferred). If F3+T is not delivered, the log has 0 reload lines and ricarica gives KO (measured with an edited client.log).
- **Arm-only draw lighting the back cell or chest lamps:** caught only above y = 440 (B1).
- **Wrong transform:** a displaced glow adds lamp red by day over non-lamp texels but not in the dark. So |dark - day| exceeds 138 unless the shift is about a pixel (inferred). The boxes are printed in every line.
- **Glow drawn opaque** (black outside the lamps): passes all nine (inferred; B2).

#### 4. Thresholds: all five follow the rule
| Measured | Half | Threshold | Line |
|---|---|---|---|
| 2771 | 1385.5 | 1380 | m4d_shots.sh:117 |
| 209 | 104.5 | 100 | :120 |
| 449 | 224.5 | 220 | :123 |
| 72 | 36 | 30 | :125 |
| 30 | 15 | 10 | :128 |

Each has its measured value and box in the comment above it.

#### 5. Step 7 after the fix: shots and logs match their names
The folder is <scratchpad>/fix7-6hYH.
- **Every PNG read:**
  - luce-retro, buio-retro and ricarica-retro: from behind;
  - luce-fronte, buio-fronte and ricarica-fronte: from the front;
  - the rotto and nudo shots: from the front;
  - buio-prima: first person, in the box;
  - buio-telaio: the placed frame at about 6 blocks, first person;
  - notte-retro: the suit square from behind, under a starry sky, floor kept;
  - front.png: a three-quarter view on the stone floor, not inside the placed frame.
- **Logs:**
  - log-check.txt is 0 bytes, as in step7-oEmb.
  - client.log has 231 lines with exactly one "Reloaded resource packs", as in con, senza and step7-oEmb.
  - rcon.log shows every command accepted: fill hollow 626 blocks, fill air 457 blocks, time set midnight 18000.
- **notte-retro without the layer:** 48 lamp-red px rgb(67,11,12) in 152x2+404+310, below 1380. Before the fix (step7-oEmb) it was 22 in 69x35+361+281.
- **Re-runs:**
  - SOLO on fix7-6hYH gives the same seven KO and the FAIL line, exit 1.
  - `EXO_SHOT_STEPS_ONLY=true` with the script's steps gives `OK passi: 72`.

#### 6. Robustness: no false OK in a full run
| Case (SOLO on copies unless noted) | Result |
|---|---|
| notte-retro missing | `FAIL 1.21.1-neoforge: mancano gli scatti: notte-retro`, exit 1 |
| spike folder as is (older sequence) | same FAIL, exit 1 |
| nonexistent folder | all 13 shots listed as missing, exit 1 |
| buio-fronte 0 bytes | KO fronte, stati and ossa with `misura-non-riuscita`, exit 1 |
| client.log missing | KO ricarica (`misura-non-riuscita`), exit 1 |
| client.log with 2 or 0 reload lines, or a directory | KO ricarica with 2, 0, 0, exit 1 |
| 0, 1 or 3 arguments | usage line, exit 2 |
| path with spaces and `*?[]` | same OK or FAIL as the plain copies |
| all-black buio-prima | OK, exit 0. SOLO only: a full run refuses shots with fewer than 64 colours (B4) |
| non-empty log-check.txt | OK in SOLO (B4). A full run deletes it first (:174) and FAILs on client_shot.sh's exit code (:178-183) |
| variant `pippo` | SOLO: `OK pippo`, exit 0 (B4). Full run: `FAIL pippo: client_shot.sh e' uscito con 2`, exit 1 |

A full run also deletes the 13 shots before calling client_shot.sh (:175), so stale shots cannot pass.

### Issues
#### Critical
- None demonstrated. B1 and B2 would be Critical if a broken build showed them, but none was available (read-only review, no client).

#### Important
- **B1** m4d_shots.sh:238-242 (with :110 and :194): `prima` measures luci only in 960x440+0+0.
  - What it should cover: the plan's decision 7 says "nessun rosso lampada sullo schermo" (contesto-comune.md:132).
  - Why the gap matters: the first-person arm (286x205+674+335) spans about y 340-540 in buio-prima, so about half of it is in the unmeasured rows.
  - Fix: require luci(whole frame) - luci(176x70+4+466) = 0. Today that is 32 - 32 = 0 in buio-prima of all four folders. The plan's check table needs amending first.
- **B2** m4d_shots.sh:202-270 (`giorno` at :205-208): no check looks at the suit outside the lamps.
  - The mask's 261296 transparent texels are rgba(0,0,0,0). An opaque glow pass would therefore blacken the whole suit except the lamps, and all nine checks would still pass (inferred).
  - 'Everything lit' is caught only incidentally, by the head-cage bars in the nudo VISOR_RECT.
  - Fix: chiari of luce-fronte in VISOR_RECT >= 350 (719 in all four folders), plus an optional upper bound in the dark. This also needs a plan amendment.

#### Minor
- **B3** arm_measure.sh:134 (selftest at :282-284 and :313-318): the luci fx counts (140,63,0), (140,0,63), (180,81,0) and (180,0,81), which g < 0,45 r excludes. The selftest images are far from every boundary, so they would not catch a regression there. Fix: the integer-exact fx, tested with 0 deviations.
- **B4** m4d_shots.sh:169-185 and 279-285: in SOLO mode the OK line is the same as a real pass, with no log-check.txt or variant check. An unknown variant in a full run exits 1, not 2. The same holds in m4a.
- **B5** README.md:213: "0 pixel chiari in ogni scatto" is wrong for buio-prima and buio-telaio, which have 260 in the scene and 56 in VISOR_RECT. It should say "in terza persona", as contesto-comune.md:75 does.

### Assessment
- **Spec verdict `issues`:** only B3 and B5 depart from the plan.
  - B3: the measure counts four colours that the definition at contesto-comune.md:79 excludes.
  - B5: the README drops the "in terza persona" of contesto-comune.md:75.
  - B1 and B2 follow the plan's check table, so the plan needs an amendment before the code changes.
- **No false FAIL from the fixes:** the values each proposed fix relies on (32 = 32, 719) hold in all four existing runs.
- **Not verifiable here:**
  - `notte` with the layer on a real night frame;
  - where a broken first-person glow pass would land;
  - the 1.20.1-forge, 1.20.1-fabric and 1.21.1-fabric values;
  - the single reload line on the other three variants.

**Task quality:** Needs fixes

### Findings (structured)

- **B1 Important** `tools/client/m4d_shots.sh:238-242 (with 110, 194)` — `prima` looks for lamp red only above y = 440, but half of the first-person arm is below that line
  - Detail: The plan's decision 7 (contesto-comune.md:132) says `prima` checks for "nessun rosso lampada sullo schermo". The script header (m4d_shots.sh:59-61) says the arm-only draw must not light the back cell or the chest lamps "davanti alla telecamera". The check measures luci only in SCENE_RECT 960x440+0+0 (line 242, through lamps() at line 194), so rows 440-539 are never looked at, including the parts of them outside the hotbar and the HUD. The first-person suit arm occupies 286x205+674+335 (design line 75). In buio-prima it spans x about 675-960 and y about 340-540, so about half of it is in the unmeasured rows. A glow pass that redraws hidden bones in the arm's pose space (design §16 decision 5: "una luce sospesa davanti alla camera") would put them next to the arm. Any part of them below y = 440 and outside the HUD box passes `prima`. This is not Critical because no broken build shows where those bones would land, so a false OK is possible but not demonstrated. Measured, and relevant to the fix: in buio-prima, luci over the whole frame equals luci in the HUD box 176x70+4+466. Both are 32, all from the HUD cell icon at 4x8+142+486, in all four folders (spike con, spike senza, step7-oEmb, fix7-6hYH). In buio-telaio, whole frame = scene + 32: 104 = 72 + 32 with the layer, and 32 = 0 + 32 without it.
  - Fix: Measure `prima` on the whole frame minus the suit HUD: require luci(buio-prima) - luci(buio-prima, 176x70+4+466) = 0 (today 32 - 32), and print both measures with their boxes. Two corner rectangles would still leave rows 440-465 above the HUD and the strip above the hotbar unmeasured. This changes the plan's check table (SCENE_RECT for prima), so amend the plan first, then confirm 32 = 32 on the other three variants during Task 2's runs.

- **B2 Important** `tools/client/m4d_shots.sh:202-270 (giorno 205-208)` — No check looks at the suit outside the lamps, so a glow pass that blackens the rest of the suit passes all nine
  - Detail: Every check counts only lamp-red pixels, or the visor's bright pixels in the dark, and only against a lower bound. The only daytime input is luci of luce-retro, so `giorno` ("la tuta si disegna", line 208) is satisfied by the 2771 lamp pixels alone. It does not measure what it says. The mask (src/main/resources/assets/redstone_exoframes/textures/entity/exoframe_glowmask.png) has 848 opaque texels and 261296 transparent texels, all of them rgba(0,0,0,0) (measured). If the glow pass used an opaque render type instead of the renderer's armorCutoutNoCull, it would paint the whole suit black except the lamps. In the dark the suit is already at L <= 10, and by day the lamp counts do not change, so all nine checks pass (inferred from what each check measures). A related gap: 'everything lit' (the suit texture used instead of the mask) is caught only by `ossa`, through the frame's head-cage bars inside VISOR_RECT on the nudo shot (day L 42-102 at x 440-452 and 508-519; inferred). Nothing documents this, so narrowing VISOR_RECT would silently remove that coverage. This is not Critical for two reasons: design §16 decision 1 makes the layer take its render type from the renderer's getRenderType, which discards those transparent texels; and a black suit would be unmistakable in the luce-* shots that the header lists as "da guardare" (line 69).
  - Fix: Add a daytime check on the same visor box: chiari of luce-fronte in VISOR_RECT >= 350. The measured value is 719 in all four folders, with and without the layer. With a black-outside-the-lamps pass only the 30 highlight pixels would remain (inferred). Optionally, add an upper bound in the dark against 'everything lit', e.g. chiari of buio-fronte in VISOR_RECT <= 60 (30 measured; about 719 if everything were lit), or nudo luci <= 2 x 449. Both need a plan amendment: they are new checks, and the threshold rule only covers minimums.

- **B3 Minor** `tools/client/arm_measure.sh:134 (selftest 282-284, 313-318)` — The luci fx counts four exact-boundary colours that the plan excludes, and the selftest never tests a boundary
  - Detail: In ImageMagick 6.9.12 Q16, the fx `g<0.45*r` (and `b<0.45*r`) is true at exact equality for (140,63,0), (140,0,63), (180,81,0) and (180,0,81). This came from an exhaustive test over 154038 colours, which found no other deviations, and none at all for chiari. contesto-comune.md:79 defines g < 0,45 r strictly. There is no practical effect: real lamp colours have g/r <= 0.174, b/r <= 0.118 and r >= 75. However, the selftest images (buio.png, con.png) are far from every boundary. A regression to `>=` or `<=`, or a changed coefficient such as 0.5, would still produce the twenty expected outputs.
  - Fix: Use integer-exact fx expressions, tested here with 0 deviations on the same 154038 colours and giving the same twenty selftest outputs: `(round(255*r)>51 && 20*round(255*g)<9*round(255*r) && 20*round(255*b)<9*round(255*r)) ? 1 : 0` and `(299*round(255*r) + 587*round(255*g) + 114*round(255*b) > 40000) ? 1 : 0`. Boundary patches in buio.png (rgb(51,0,0) and (52,0,0), (100,45,0) and (100,44,0), grey 40 and 41) would change the plan's fixed "venti uscite", so add them only with a plan amendment.

- **B4 Minor** `tools/client/m4d_shots.sh:169-185, 279-285` — In SOLO mode the OK line is identical to a real pass, but the log and the variant are never checked
  - Detail: With M4D_SOLO_CONTROLLI=1 the script prints `OK <variante>: scatti in <cartella>` without reading log-check.txt (a non-empty one still gave OK) and without validating the variant (`OK pippo`, exit 0). It also skips client_shot.sh's 64-colour guard, so an all-black buio-prima passes `prima`. A full run is not affected: it deletes the shots and log-check.txt first (lines 174-175), client_shot.sh validates the variant, and it refuses shots with fewer than 64 colours. Without SOLO, an unknown variant ends with `FAIL pippo: client_shot.sh e' uscito con 2` and exit 1, although the header says exit 2 means wrong usage. m4a_shots.sh behaves the same way.
  - Fix: Optional: in SOLO mode print `OK <variante> (solo controlli): ...` and report a non-empty log-check.txt when one is present.

- **B5 Minor** `tools/client/README.md:213` — README says the dark box gives 0 bright pixels 'in ogni scatto', but the first-person shots have 260
  - Detail: The README says "nella scatola, 0 luci e 0 pixel chiari in ogni scatto". Measured without the layer (spike senza and fix7-6hYH): buio-prima and buio-telaio have 260 chiari in 960x440+0+0 (box 904x272+28+6, the crosshair and vignette glints) and 56 in VISOR_RECT (the crosshair, 18x12+470+266). The plan (contesto-comune.md:75) and design §16 say "in terza persona", and so do the script header (m4d_shots.sh:41-43) and README line 199. It is Minor because no check or threshold depends on this sentence.
  - Fix: "0 luci e 0 pixel chiari in ogni scatto in terza persona (in prima persona restano i 260 chiari del mirino)".

### Cannot verify
- notte with the layer has never run on a real night frame: Step 6's 'ok notte' measures buio-retro copied in as notte-retro, so the 2771 at night behind the 1380 threshold is assumed, not measured.
- Where a broken first-person glow pass would draw the other bones (back cell, chest lamps) on screen: no broken build was run, so it is unknown whether B1 is an actual false OK or only a possible one.
- The outcomes for black-outside-the-lamps, everything lit, a displaced glow, and state-3 lamps lit anyway are inferred from the measured shots and the mask file, not from broken builds.
- The 1.20.1-forge numbers (nudo 452, 'the rest the same'): the spike folders here are 1.21.1-neoforge only.
- 1.20.1-fabric and 1.21.1-fabric: no shots have been measured, so the thresholds, both rectangles, the HUD icon count of 32 behind B1's fix and the 719 behind B2's fix are unverified there.
- Exactly one 'Reloaded resource packs' line, and the 33 s margin after the reload, on the three variants other than 1.21.1-neoforge.

### Verification of B1 (survives=True)

#### Vote 0: refuted=True uncertain=False

Refuted on the failure scenario. B1 names one failure: the glow pass lights hidden bones in the arm's pose space. Projected onto the screen, those bones never reach the 960x540 frame, so they cannot land in rows 440-539. Plan row 113 (contesto-comune.md:113 and the plan file :113) also requires `luci` of `buio-prima` in SCENE_RECT, which is exactly what the code does. I use that only as support, because the plan's lines 38 and 132 state the intent more widely.

What the finding gets right:
- m4d_shots.sh:110 sets SCENE_RECT=960x440+0+0, :194 lamps() uses it, and :238-242 checks prima = 0 inside it.
- `bash tools/client/arm_measure.sh luci <d>/buio-prima.png [rect]`, run on prova-con-strato, prova-senza-strato, step7-oEmb and fix7-6hYH (all four are 1.21.1-neoforge per client.log):
  - whole frame: `luci=32 riquadro=4x8+142+486`
  - 960x440+0+0: `luci=0`
  - 176x70+4+466: `luci=32`
  - 780x100+180+440: `luci=0`
- buio-telaio: 104 = 72 + 32 with the layer, 32 = 0 + 32 without.

Calibrated projection. My own scripts, in /tmp/tmp.eYcpDqQp27/proj.py, proj2.py and proj4.py, chain these sources:
- vanilla renderPlayerArm at rest, constants from javap on 1.20.1: T(0.64000005,-0.6,-0.71999997), Y45, T(-1,3.6,3.5), Z120, X200, Y-135, T(5.6,0,0)
- hand FOV 70: getFov(...,false), iconst_0 then ldc 70.0
- FirstPersonArm.java:200-213: arm pivot (-5,2,0), zRot 0.1, shift (3.6774,-6.75335,3.90555) from FirstPersonArmTest:76, scale 1.3
- GeckoLib 4.9.3: GeoArmorRenderer.java:364-365 (translate 0,1.5,0; scale -1,-1,1), :592-641 (bone poses), and the x negation in BakedModelFactory
- exoframe.geo.json and exoframe_glowmask.png

The chain reproduces the recorded silhouettes exactly: frame only `260x205+700+335`, frame plus state-0 pieces `286x205+674+335` (FirstPersonArm.java:62).

With every bone visible in the arm's pose, all lit mask texels land below the frame:
- pieceTorso_s0_n (chest lamps, 42 texels): y 717-782
- frameBody (back cell and side lamps, 249 lamp-red texels): y 863-11396; its 96 non-red lit texels: y >= 893
- frameHead (8 texels): y 3411-4497
- visor glass: y 1412-2541

Checking whole faces gives the same answer: every lamp-bearing face of these bones lies entirely below the frame (clipped polygon empty, nearest corner y 715). The left arm and the legs carry no lit texels; all 848 lit texels map to faces of the bones above. So a glow pass that lit the hidden bones adds no pixel anywhere on screen. Whole frame minus the HUD would read the same 0 as SCENE_RECT, and B1's fix detects nothing more.

The only lamp on the drawn arm is the forearm lamp (frameRightArm, 11 texels) at y 558-603, x about 728-760, 18 px or more below the bottom edge. That matches design §16 decision 4 ("fuori dall'inquadratura"). A whole-frame check would therefore have its edge 18 px from a legitimate lamp, whose presence decision 7 leaves to the checklist.

Scope of this proof: intact suit, state 0, right hand, rest pose, which is the buio-prima pose. A misplaced glow pass is not what B1 claims, and the spike with the layer already gives whole frame = HUD = 32. The other three variants are not measured. No repository files were changed.

Separate observation for the coordinator (not B1): at this pose `prima` cannot see a lit back cell or chest lamp in any rectangle. So the wording in m4d_shots.sh:59-61, README.md:208 and plan lines 38 and 132 (Review Focus 1, decision 7) claims more than the check guards.

#### Vote 1: refuted=False uncertain=False

Severity: Important, as the finding states. Every claim in it reproduced. The checkout was not touched (branch m4-stazione at 04b88de, clean). Scratch folder: <scratchpad>/b1-4md2.

1. What the code does
- tools/client/m4d_shots.sh:110 sets SCENE_RECT=960x440+0+0.
- :194 `lamps()` always crops to that rectangle.
- :238-242 `prima` is luci(buio-prima, SCENE_RECT) = 0, so rows 440-539 are never measured.
- The arm box is 286x205+674+335 (M4 design:75): rows 335-539, so 100 of its 205 rows are below y 440.

2. Experiment
Setup: `cp -a prova-con-strato`, then `notte-retro.png` = `buio-retro.png`, then `M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <copy>`.
- Unmodified copy: `ok prima: buio-prima luci=0 riquadro=0x0+0+0`, then `OK 1.21.1-neoforge`.
- caseA, a 20x12 patch of rgb(200,30,25) at 760,470 (inside the arm box, below 440, outside the hotbar and the HUD): `ok prima: buio-prima luci=0 riquadro=0x0+0+0`, then `OK 1.21.1-neoforge`. This is the false OK.
- caseB, the same patch at 760,420: `KO prima: buio-prima luci=240 riquadro=20x12+760+420`, then `FAIL 1.21.1-neoforge: controlli falliti: prima`.
- caseC, the patch spanning rows 434-445: KO with luci=120, so only its upper half is seen.
- Three more patches also pass today's check: between the HUD and the hotbar (200,500), in the rows above the HUD (50,445), and above the hotbar (400,445).

3. The reviewer's numbers, re-measured
- buio-prima, whole frame / HUD 176x70+4+466 / scene: 32 / 32 / 0, all in the box 4x8+142+486. Same in prova-con-strato, prova-senza-strato, step7-oEmb and fix7-6hYH.
- buio-telaio: 104 = 72 + 32 with the layer, 32 = 0 + 32 without it.

4. Why the gap matters
- `cmp` shows buio-prima is byte-identical with and without the layer. `prima` has never told a good frame from a bad one; its only power is the area it covers.
- `ossa` and `stati` use third-person shots. So `prima` is the only automated guard on the arm-only draw, and Review Focus 1 (contesto-comune.md:38) gives it exactly that job.

5. Refutation routes
- The code does not do what the finding says: false, see 1 and 2.
- The plan requires exactly what the code does: partly true, but it does not refute.
  - The plan's table row (plan :113, contesto :113) does say SCENE_RECT, and the script follows it faithfully.
  - But :62 says SCENE_RECT exists to keep out the hotbar and the HUD.
  - Decision 7 (plan :221, contesto :132) says "nessun rosso lampada sullo schermo".
  - And :38 assigns `prima` the back cell and the chest lamps in front of the camera.
  - So the defect is in the plan's table and the script inherits it, which is why the finding says to amend the plan first.
- The failure cannot happen: not shown. I searched `SuitBoneRules.visibleForArm` and its Javadoc, M3 design §13 and the 3d plan, and found no record of where the whole suit lands when drawn in the hand pose. That unknown is the reason for Important rather than Critical; it does not refute the finding.

### Verification of B2 (survives=True)

#### Vote 0: refuted=True uncertain=False

Refuted as a defect of Task 1: the code is exactly the plan's nine checks. The plan sends the daytime suit outside the lamps to Task 3, whose gates fail on a blackened suit. If the coordinator still wants it, the residue is at most a comment-only nit.

What reproduces (the finding's facts are right):
- Mask: `convert exoframe_glowmask.png` gives 261296 texels #000000 with alpha 0 and 848 with alpha 255.
- `arm_measure.sh chiari luce-fronte.png 80x12+440+266` gives `chiari=719` in prova-con-strato, prova-senza-strato, step7-oEmb and fix7-6hYH.
- The nudo day visor box has 892 bright pixels:
  - 244 are grey cage bars, L 42-102, at x 440-452 and 511-519 (the bright run on the right starts at 511, not 508);
  - 648 are the player's face and hair (x 453-506), which no suit pass can light.
- None of the nine checks looks outside the lamps, so a black opaque pass would pass all nine.

Counter-evidence:
1. The code is the plan word for word.
   - contesto-comune.md:104-116 is the nine-check table.
   - :108 defines `giorno` as "luci di luce-retro in SCENE_RECT >= LUCI_RETRO_MIN: la tuta si disegna", the same as m4d_shots.sh:205-208.
   - :33 says the thresholds are minimums only.
   - The finding itself says its fix needs a plan amendment.
2. The split is deliberate. contesto-comune.md:42 (Review Focus 5) says: "di giorno la tuta con lo strato cambia rispetto a quella senza solo nei texel accesi ... Task 3: le sequenze di prima, che fotografano la tuta di giorno, verdi sulle quattro varianti, e l'anteprima della stazione uguale al pixel".
   - Plan :193, Task 3 Step 1: m3a/m3b/m3c/m3d/m4a/m4c on the four variants; a check that changes outcome stops the task.
   - Plan :194, Step 2: `differenza` must be `pixel=0` in 184x232+596+74 against the m4a reference shots.
3. Those gates fail on a black pass.
   - The magenta is a bone tint: SuitRendererImpl.java:133-136 `getColorForBone`, and contesto-comune.md:55 says `reRender` keeps the tints.
   - The suit is dressed `wear rottame 0 FF00FF FF00FF` (m3d_shots.sh:164, m4a_shots.sh:251).
   - Mask RGB 0 times the tint is black over the painted pieces. So m3d `dipinto` (magenta >= 19900, measured 39962; m3d:119, 265-269) collapses, and so does m4a `anteprima` (>= 9290, measured 18582; m4a:197, 331-338). The preview pixel diff becomes non-zero.
   - Every draw goes through the one `SuitRendererImpl.draw` (ClientCompat.java:36): worn suit SuitLayer.java:49, arm FirstPersonArm.java:212, placed frame ExoframeEntityRenderer.java:70, preview SuitPreview.java:75 via SuitDraw.java:74.
4. The scenario also requires Task 2 to ignore plan :161, which spells out `getRenderer().getRenderType(animatable, GLOW_TEXTURE, bufferSource, partialTick)`. Detection happens one task later (Task 3 Step 1); it is not lost.
5. 'Everything lit': confirmed that `ossa`'s nudo-visor = 0 guards it through the cage bars above. But VISOR_RECT is fixed by plan :104, so narrowing it would itself be a plan change. That makes this an undocumented-coverage nit, not Important.

#### Vote 1: refuted=False uncertain=False

Severity: Minor, not Important. The facts hold. The stated mechanism is wrong, and the consequence is caught later inside the part.

CONFIRMED
1. Mask: `convert exoframe_glowmask.png -format %c histogram:info:-` gives `261296: (0,0,0,0)`. Alpha>0 count is 848.
2. `giorno` rests on the lamps only. I compared the lamp-red masks of luce-retro (with and without the layer) against buio-retro (with the layer): 0 pixels are in only one of the two sets.
3. Synthetic black suit, built in <scratchpad>/b2-moI6/nero:
   - a copy of prova-con-strato;
   - day shots keep grass and sky, the suit goes black, and lit pixels (luma > 21/255) come from the with-layer dark shot;
   - dark shots: unlit suit pixels go to 0;
   - notte-retro is a copy of buio-retro.
   `M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <nero>` prints nine `ok` (2771/2771, 209, 160, chiari 30 and 0, nudo 449, prima 0, ricarica 1/2771/30, telaio 72, notte 2771), then `OK 1.21.1-neoforge`, exit 0. Limit: this shows what the checks cannot see, not that any render path draws this frame.
4. `arm_measure.sh chiari luce-fronte.png 80x12+440+266` gives 719 in prova-con-strato, prova-senza-strato, step7-oEmb and fix7-6hYH (all 1.21.1-neoforge). On the black suit it gives `chiari=30 riquadro=6x5+462+270`. By day VISOR_RECT lies wholly on the helmet metal (crop viewed).
5. The 'everything lit' side claim holds. On luce-fronte-nudo the frame bars inside VISOR_RECT have chiari 146 in 13x12+440+266 and 98 in 12x12+508+266 (the 648 between them are the player's face). `prima` would not catch it: m3d-screenshot/*-braccio-colori-suoi.png gives luci=0. Nit: in the dark the unlit suit reaches L 20.7/255, not 10.

OVERSTATED
A. Mechanism (inferred from bytecode; the client was not run).
   - javap of RenderType on 1.20.1-forge and 1.21.1-neoforge: of the per-texture types parsed, armor_cutout_no_cull, entity_cutout_no_cull_z_offset and entity_shadow carry VIEW_OFFSET_Z_LAYERING (scale 0.99975586f).
   - The first two shaders have `if (color.a < 0.1) discard;`. entity_shadow blends.
   - entity_solid has no discard and no layering. It would sit behind the suit, which is drawn slightly toward the camera, and be covered, lamps included; design §16 defect 2 describes this covering. m4d would then show the seven KO of main, not a black suit.
   - A black suit needs a custom render type, or opaque black mask texels. The planned GlowMaskTest pins the mask (Task 2 Step 1; design §16 decision 2).
B. Caught at Task 3, not at Task 2. Task 2's gate is m4d plus six dark reference shots, so a black suit would pass there. Design §16 decision 7 and plan Task 3 Steps 1-2 re-run m3d and m4a and compare the station preview pixel for pixel; decision 5 stops the part on any failure. Simulated on the reference shots (painted pixels set to black), on both 1.20.1-forge and 1.21.1-neoforge:
   - m3d `dipinto` (tools/client/m3d_shots.sh:265-269): 39962 drops to 0 (minimum 19900);
   - m4a `anteprima` (tools/client/m4a_shots.sh:332-338): 18582 drops to 0 (minimum 9290);
   - Task 3 Step 2 `differenza` in 184x232+596+74: pixel=18582, where 0 is expected.

What remains: m4d alone, and so Task 2's gate, cannot see a black suit. The header (m4d_shots.sh:39-77) does not say where the daytime look is measured, and nothing documents that `ossa` catches 'everything lit' through the frame bars.
