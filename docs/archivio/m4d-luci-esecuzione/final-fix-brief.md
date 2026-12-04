# Part 4d luci: the final fix wave (one agent, the whole list)

You make the single fix wave after the final whole-branch review of part "4d luci" of the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge; checkout /home/user/exosuits, branch m4-stazione, base a59f764). The part makes the suit's lamps (back cell, chest and forearm lamps, visor glass) stay lit in the dark with a glow layer (GlowLayer in src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java); its real-client sequence is tools/client/m4d_shots.sh; its PC checklist is docs/test-in-gioco/m4d-grafica.md, which an assistant on the owner's PC follows to the letter and cannot ask questions about. The review found the layer correct; what remains is documentation, one Javadoc and one log string. Full review: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/final-review.md (read its sections "Issues", "Deferred minors triage" and "Fix list for the wave").

You work alone on this checkout: commit on m4-stazione, do not push. Do not dispatch subagents. Do not touch docs/superpowers/ (the coordinator writes the design's section for this part) or docs/memoria/.

## The list (the coordinator's decision: all of it, in one wave)

### A. The review's Important and Minor findings, verbatim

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

### B. The review's fix list, verbatim (items 1 and 2 are A above; L93, L98, L116, L122 and L133 are ledger lines of deferred minor findings)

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

### C. Nine more checklist lines, folded into the same edit of m4d-grafica.md (ledger lines, verbatim; line numbers are at the head the reviews saw and may have moved by a few lines: find the text)

- L117: Task 3: minor (deferred): A5 :114-115 steps 2-3 (inherited by 4-5) use pitch 0, the reference shots were taken at pitch 15 (client_shot.sh's start pose): /tp @s 0.5 -60 0.5 0 15.
- L118: Task 3: minor (deferred): A6 :115 step 3, "Fai uno screenshot da dietro e uno di fronte" and the crooked-body check come after the views they belong to.
- L119: Task 3: minor (deferred): A7 :119 step 7, adventure mode shows the vanilla hearts and food bar, missing from the list of red marks that "non contano".
- L120: Task 3: minor (deferred): A8 = B5 :142-143 step 12, with the suit back on pitch 30 aims at the frame ("Sei già dentro un telaio"), not at the station's front: pitch 55 after the suit is on, or "porta il mirino sul fronte della stazione".
- L121: Task 3: minor (deferred): A9 :69-71, :150, :183 point B's fallback can mix the old and new jars (same names) and leave two worlds named telai-4d: two named folders for the jars, delete the old world on a restart, and in step 3 check the jar before noting non OK.
- L123: Task 3: minor (deferred): B6 :144 step 12, on 1.20.1 the inventory preview is not clipped and the 1,65x suit spills out of it (as m3d-braccio.md:80 says): not an error.
- L132: Task 3: minor (deferred): re-review M2 m4d-grafica.md:131-132 the blindness effect icon (lamp red, 136 px in 24x24+922+66) is not named in the two third-person blindness scenes, while "una luce lontana dalla tuta" is a failure there (:134 names it).
- L134: Task 3: minor (deferred): re-review out-of-scope m4d-grafica.md:130 and :132, the tank scene's /tp leaves the suit turned about 45 degrees (b2-acqua-terza), with no W fix as in steps 3, 8, 9 and 11.
- L146: Task 3: minor (deferred): m4d-grafica.md:208, the trace test "non cominciano con [" is applied to Select-String output, whose printed lines start with "> " or spaces and "logs\latest.log:<n>:": say the test applies to the log text after that prefix (worst case over-reporting, nothing missed).

For C, the review's triage rows (in final-review.md) say how each is meant; the reviews behind them are /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-review-A.md (A5-A9), /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-review-B.md (B6), /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-rereview-1.md (M2 and the tank observation) and /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-rereview-3.md (the trace test).

## First: one throwaway real-client run (never committed)

A view the checklist promises from a point is seen in the real client before it is written. Before editing, make one run on 1.21.1-neoforge with a throwaway steps file for tools/client/client_shot.sh in your own folder under <scratchpad>/ (for example <scratchpad>/final-fix/), in the settings of the checklist's own steps, and look at the shots:
- F2: step 11's room and position (facing north, the suit worn, third person from behind), with `/effect give @s minecraft:glowing 30`: are the suit's lamps lit, and what does the outline look like around the suit? Also the same with the suit off, if cheap. This exercises the only branch of the new code no run has taken (OutlineBufferSource, no endBatch): if the lamps are not lit, or the log gets "Suit rendering failed", stop and report before any edit.
- C, L117: steps 2-3 at pitch 15 (`/tp @s 0.5 -60 0.5 0 15`), compared by eye with docs/test-in-gioco/m4d-screenshot/1.21.1-neoforge-buio-retro.png and -buio-fronte.png.
- C, L120: step 12 with the suit back on and pitch 55 (`/tp @s 0.5 -60 9.5 0 55`): where is the crosshair, on the station's front?
- C, L134: the tank scene of step 10 after the W fix of steps 3, 8, 9 and 11: is the suit square from behind?
Gamemode, effects and anything else are fine in a throwaway run. One heavy job at a time on this machine: your run and your build are the only ones. Write each step to what the shots show; if one shows something the review did not expect, write what the game shows and say so in your report.

## Rules

- Docs in Italian; ASCII apostrophes and quotes in prose (accented letters as the file already uses them); in Java comments and Javadoc ASCII apostrophes (`e'`, `cio'`), lines at most 120 columns; identifiers, exceptions and log text in English.
- Cite the design (for example "design M4 §16"), never the plan, a task, the ledger, a review or a ruling. No names of AI models or vendors anywhere, no personal data ("il proprietario", "l'assistente sul PC").
- The log text of L93 keeps its prefix `Suit rendering failed`: every checklist searches for it.
- The checklist stays followable to the letter: every changed step says the command, key or label, what must be seen, and what counts as a pass; labels in Italian from the game's language file (as the review cites it), with the English in parentheses.
- Keep docs true: if an edit makes another line of the same files untrue, fix that line too and say so.

## Covering checks, on the final tree, before the last commit

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` -> `BUILD SUCCESSFUL`; JUnit 411 on each variant (`for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`);
- `bash tools/check_sources.sh` -> `OK sources`; `bash tools/check_jars.sh` -> `OK jars`; `bash tools/check_data.sh` -> `OK data`; `bash tools/check_art.sh` -> `OK art`; `bash tools/client/arm_measure.sh --selftest` -> `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` -> `OK passi`;
- `git diff --check` clean; no forbidden names in the added lines: `git diff a59f764 -U0 | grep '^+' | grep -iE "$(echo 'pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|/gzc/pynhqr|\.pynhqr/' | tr 'a-zA-Z' 'n-za-mN-ZA-M')"` prints nothing.
- The game tests and the dedicated server are not needed: the coordinator runs the full verification on your final head.

## Commits

Signed by the environment as usual (never --no-verify, never an identity set by hand), messages in Italian with the areas in front (for example "docs: indici, checklist e compat della parte 4d dopo la revisione finale" and "client: il testo del log e il Javadoc quando la passata delle luci fallisce"), each ending with the two attribution lines as in this branch's other commits.

## Report

Write /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/final-fix-report.md: for each item (F1, F2, L93, L98, L116, L122, L133, and the nine of C) what changed with file:line; the throwaway run (command, folder, the shots you looked at, what each shows); the covering checks with their outputs; the commits; anything you could not do as written, under "Scostamenti". Then reply with only: status (DONE, DONE_WITH_CONCERNS, BLOCKED), the commits, one line on the checks, the concerns.
