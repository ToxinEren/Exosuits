# Task 10 report: the debug command words in English (design M4 §19.7, ruling B14)

Status: DONE_WITH_CONCERNS (small ones, below). Branch m4-stazione, BASE e4e046d; the commit sits on top of the
coordinator's 9b1613a (docs/memoria/LEGGIMI.md only), which landed while I worked. One commit, signed by the
environment (gpgsig present, like its parent), the two attribution lines at the end, not pushed:

- c3e1531 "command, tools, docs: le parole del comando di debug in inglese (design M4 §19.7)" (22 files,
  179 insertions, 163 deletions).

## Step 1: the places

`grep -rn "debug \(wear\|place\) \(nudo\|rottame\|via\)" src tools docs README.md` at e4e046d: 187 lines.

118 lines in the places this task owns (count per file):

| File | Lines |
|---|---|
| `src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java` | 5 (Javadoc 74, 75, 78, 88, 89) |
| `src/main/java/com/toxineren/exoframes/gametest/ExoframeGameTests.java` | 15 |
| `src/main/java/com/toxineren/exoframes/frame/WornState.java` | 1 (Javadoc 13) |
| `tools/client/m3c_shots.sh`, `m3c_rules_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4c_shots.sh`, `m4d_shots.sh` | 2, 2, 4, 1, 2, 3 |
| `tools/client/README.md` | 9 |
| `README.md`, `docs/compat.md` | 1, 1 |
| `docs/test-in-gioco/m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md`, `m3c-giocarci.md`, `m3d-braccio.md` | 18, 3, 11, 10 |
| `docs/test-in-gioco/m4a-stazione.md`, `m4a1-banco.md`, `m4c-hud.md`, `m4d-grafica.md` | 4, 4, 9, 13 |

69 lines in `docs/superpowers/` (written plans, designs, ricognizioni: history, not edited; see concern 1):
plans m3a 2, m3b 3, m3c1 11, m3c2 3, m3d 13, m4a1 5, m4c 5, m4a2 2, m4d 3, m4b1 4; specs m3 design 4, m4 design 5;
ricognizioni m3b 1, m3c (md) 1, m3c (patch) 4, m4 requisiti 1, m4b1 codice 2.

Places the first grep does not see (found with the second grep and wider searches: `$wear`/`$W` followed by a word,
`{@code nudo|rottame|via}`, `Commands.literal("...")`, quoted words, a multiline search for a command split across a
line break):

- `ExoframeCommand.java`: the five literals (lines 151, 154, 157, 159, 173) and Javadoc 82 (`{@code nudo} e
  {@code rottame}`), 171 (`{@code rottame [state] ...}`), 214 (`{@code via}`).
- `ExoframeGameTests.java`: `{@code via}` / `{@code nudo}` / `{@code rottame}` at 383, 424-425, 1292-1293; the assertion
  messages that name the words (417, 464, 470, 472, 474, 477, 1312, 1331, 1334, 1337, 2575, 2576); the game test
  `debugWearViaGivesBackStowedArmor` (193, 2557).
- `tools/client/m3a_shots.sh:47-54`: `"$wear nudo|..."`, `"$wear rottame N ..."` (the command is in the variable `wear`).
- `tools/client/m4d_shots.sh`: the header comment split over lines 9-10 (`"exoframe debug` / `# wear rottame <state>"`),
  the comment on 143 (`# seguito da "rottame <state>" o da "nudo"`) and the seven steps `"$W rottame N"`, `"$W nudo"`
  (150-161).
- `docs/arte/README.md:25`: `wear rottame 0 3A6EA5 D9D9D9` (a living document that writes the command).

The second grep, `grep -rn "\bnudo\b\|\bvia\b" tools/client` (55 lines at e4e046d): besides the command lines above
(m3a_shots.sh 47, 54; m3d_shots.sh 174, 185; m4d_shots.sh 11, 143, 153, 159) every hit is Italian prose ("via" as in
"esegue i comandi via RCON", "pareti e tetto via"; "telaio nudo") or a shot or check name (`01-nudo`, `braccio-nudo`,
`nudo-senza`, `luce-fronte-nudo`, `buio-fronte-nudo`, the check `nudo`, `NUDO_MIN`): not command words, left as they are,
so this grep is never empty.

Left as they are on purpose: the tier name "Rottame" in the documents; shot, folder and check names (also the example
folder `/tmp/scatti/rottame` in `tools/client/README.md:44`); `tools/art/preview/shot.js --state nudo` (the preview tool's
own argument); the recipe-book word `rottame` in `m3c-giocarci.md:389` (vanilla search, covered by Task 9's note);
`en_us.json` (keys and texts of the replies were already English: `debug.wear.bare`, "Wearing the bare exoframe", ...);
Italian prose "telaio nudo", "record nudo" in Javadoc and comments.

## What I implemented

- `command/ExoframeCommand.java`: `wear bare`, `wear scrap [state] [primary] [secondary]`, `wear off`, `place bare`,
  `place scrap` (the literals; no other word of the command changes: `unlock`, `lock`, `remove`, `debug`, `wear`,
  `place`, `energy`, `reinforced`, the arguments `state`, `primary`, `secondary`, `re`, `value`); the class Javadoc of the
  usage and the Javadoc of `scrapBranch` and `debugRemove`. Inline literals as before (the file's pattern).
- `gametest/ExoframeGameTests.java`: every command string (`wear scrap 2 12345G 00ff00`, `wear scrap 2 Ab12Ef 00ff00`,
  `wear off` x6, `wear bare`, `place bare` x2, `place scrap`), the Javadocs, the assertion messages ("wear off left the
  record or placeholders", "placeholders after wear bare, ...", "place bare did not place ...", "place scrap: frame not
  owned by the executor", ...), and the test renamed `debugWearOffGivesBackStowedArmor` (the `add(tests,` line and the
  method; nothing else in the repository names it, camel or snake case; `run_gametests.sh` counts `add(tests,` lines, so
  257 is unchanged).
- `frame/WornState.java`: Javadoc `{@code debug wear off}`.
- Client sequences: `m3a_shots.sh` (8 steps), `m3c_shots.sh`, `m3c_rules_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`,
  `m4c_shots.sh` (the `wear()` helper and the header), `m4d_shots.sh` (header, comment, 7 steps, the `place` step).
- `README.md:36`, `tools/client/README.md` (9 lines), `docs/compat.md:52`, `docs/arte/README.md:25`.
- Checklists `m3a`, `m3b`, `m3c`, `m3d`, `m4a-stazione`, `m4a1`, `m4c-hud`, `m4d-grafica`: every command in steps, older
  head notes, the m3a command table and the "Client vero" paragraphs now uses the English words; no step renumbered, no
  other text touched. The placeholders become English: m3a 40-41 (`<state 0..3>`, `<state> <primary RRGGBB> <secondary
  RRGGBB>`), m4c 72 and m4d 51 (`<state>`). In the "solo inglese" note of Task 9, right after its first paragraph (which
  says "I passi restano come sono"), one line:
  > Le parole del comando di debug sono ora inglesi, anche nei passi: `bare` al posto di `nudo`, `scrap` al posto di
  > `rottame` e `off` al posto di `via` (`/exoframe debug wear bare`, `/exoframe debug place scrap`, `/exoframe debug wear
  > off`); con i jar di prima della 4b-1 valgono ancora le parole di prima.

  In `m4d-grafica.md` the line reads "con i jar di prima della 4b-1, come quelli del punto B, valgono ancora le parole
  di prima": point B runs on pre-4d jars (so pre-4b-1), and its line 86 recognises pre-3b jars by "`/exoframe debug
  place ...` non esiste"; without the clause every pre-4b-1 jar would look pre-3b there. `m1-setup.md` writes no command
  and is untouched.

## Tests and checks

TDD was not asked by the brief; I still ran the game tests red then green on one variant, so the tests are shown to
see the words.

- RED (game tests changed, command still `nudo`/`rottame`/`via`): `bash tools/run_gametests.sh 1.21.1-neoforge` ->
  `FAIL 1.21.1-neoforge: Gradle e' uscito con 1`, "5 required tests failed :(", exactly the five tests that type the
  words: `debug_wear_handles_torso_without_valid_summary`, `debug_wear_with_state_and_colors`,
  `debug_place_bare_and_scrap`, `debug_wear_off_gives_back_stowed_armor`, `debug_needs_operator`, each "Incorrect
  argument for command at position 20: ...ebug wear <--[HERE]" (21 for `...bug place`). Expected: the literals did not
  exist yet.
- GREEN (command changed): the same command -> `OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori
  elenco` ("All 257 required tests passed :)").
- Sequences without a client: `bash -n` on the twelve scripts of `tools/client/`; `EXO_SHOT_STEPS_ONLY=true` on m3a
  (8 x `OK`), m3c (`OK passi: 35`), m3c_rules (15), m3d (35 and 9), m4a (77), m4c (53 and 16), m4d (72); the later
  "mancano gli scatti" lines of m3d, m4a, m4c, m4d are expected (no client ran).
- End of task (the plan's commands, on c3e1531's tree):
  - `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
    :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
    `BUILD SUCCESSFUL in 1m 10s` (the four `:test` tasks executed).
  - JUnit (the plan's count): `1.20.1-forge 416`, `1.20.1-fabric 416`, `1.21.1-fabric 416`, `1.21.1-neoforge 416`;
    skipped + failures + errors = 0 on each.
  - `bash tools/check_sources.sh` -> `OK sources`; `bash tools/check_jars.sh` -> `OK jars`; `bash tools/check_data.sh`
    -> `OK data`; `bash tools/check_art.sh` -> `OK art`; `bash tools/client/arm_measure.sh --selftest` ->
    `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` -> `OK passi`.
  - `bash tools/run_gametests.sh` (16:23-16:26 UTC):
    ```
    OK 1.20.1-forge: 257 test obbligatori passati, nessun avviso fuori elenco
    OK 1.20.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori elenco
    ```
- Real client: `EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh 1.21.1-neoforge <scratchpad>/t10/m4a/1.21.1-neoforge`
  (16:26-16:29 UTC, 200 s in the client): nine `ok` (anteprima, rotazione, scelta, smontaggio, montaggio, lucchetto,
  vista, rinforzato, risposta 1040/1484/0, the same values as Task 1) and `OK 1.21.1-neoforge`; the log check "nessun
  avviso o errore del mod fuori dall'elenco degli avvisi voluti". `rcon.log`: `execute as Exo run exoframe debug wear
  scrap 0 FF00FF FF00FF` answered "Wearing the scrap exoframe" (client_shot.sh stops on a refused command), and the
  frame left with V was found by `execute if entity`. The agent proxy refused `sessionserver.mojang.com` once during
  the run (observed, cause not checked); the nine `ok` and the clean log check did not depend on it.
- What ships: `ExoframeCommand.class` in the four jars of `build/libs/all/` holds the strings `bare`, `scrap`, `off`,
  `wear`, `place` and none of `nudo`, `rottame`, `via`.
- The gate: `grep -rn "debug \(wear\|place\) \(nudo\|rottame\|via\)" src tools docs README.md --exclude-dir=superpowers`
  -> no lines (exit 1); the wider searches above -> no lines; whole scope without the exclusion: the 69 lines of
  `docs/superpowers/` only. `git diff --check` clean.
- After the commit: `git show c3e1531 -- 'src/*.java' | grep '^+' | awk 'length > 121'` -> no output (no added Java
  line over 120 characters); `grep -rnw rottame src tools docs README.md --exclude-dir=superpowers` (a bare word with an
  argument, the form `m4d_shots.sh:143` had) -> only shot, folder and preview names (`02-rottame-s0`,
  `braccio-rottame`, `/tmp/scatti/rottame`, `anteprime/rottame-v4`), the old quoted chat text "telaio di rottame" of the
  checklists, the recipe-search word of `m3c-giocarci.md`, the eight note lines, an owner's quote in
  `docs/arte/README.md:11` and the coordinator's memory `docs/memoria/LEGGIMI.md:27`: no command left.

## Files changed

- `src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java`
- `src/main/java/com/toxineren/exoframes/gametest/ExoframeGameTests.java`
- `src/main/java/com/toxineren/exoframes/frame/WornState.java` (Javadoc)
- `tools/client/m3a_shots.sh`, `m3c_shots.sh`, `m3c_rules_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4c_shots.sh`,
  `m4d_shots.sh`, `tools/client/README.md`
- `README.md`, `docs/compat.md`, `docs/arte/README.md`
- `docs/test-in-gioco/m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md`, `m3c-giocarci.md`, `m3d-braccio.md`,
  `m4a-stazione.md`, `m4a1-banco.md`, `m4c-hud.md`, `m4d-grafica.md`

## Self-review

- Reread the diff: a word-level count shows only the three words, the placeholders, the eight note lines, the renamed
  test and the reworded assertion messages; no step renumbered; "Rottame" as the tier untouched; no new line over 120
  characters in Java; Javadoc in Italian with ASCII apostrophes; identifiers and messages English; nothing names a
  plan, task, review or ruling; no model or vendor names, no personal data.
- The note line does not contradict Task 9's "I passi restano come sono": it says the debug words changed "anche nei
  passi", and it avoids writing an old command whole, so the gate grep stays empty.

## Concerns

1. History keeps the old words (69 lines in `docs/superpowers/`), as the project's rule on historical documents asks.
   Some are instructions later tasks will copy: this plan's Task 6 (line 363: `execute as Exo run exoframe debug wear
   rottame 3`), Task 7 (385, 391: `m4b_shots.sh` steps) and Task 8 (425: the checklist steps), and design M4 §19
   (798, 902, 905). Their dispatches should say `scrap` (and `bare`, `off`) where those lines say `rottame`.
2. `m4a_shots.sh` types only `wear` (line 288: `wear scrap 0 FF00FF FF00FF`), not `place` as the brief says; the frame
   it uses is placed by leaving the suit with V. `place bare`, `place scrap`, `wear bare` and `wear off` are proven by
   the game tests, which run the strings through the server's own dispatcher (the one RCON uses), not by a real-client
   run in this task.
3. Two negative checks would still pass with a stale word, because any unknown literal also throws
   `CommandSyntaxException`: the malformed colour in `debugWearWithStateAndColors` (line 393) and the permission-0 loop
   in `debugNeedsOperator` (2817). The gate grep guards them, and the positive commands in the same two tests use the
   new words (and failed in the RED run). Not strengthened: outside "only the words change".
4. Beyond the brief's literal list, by its intent ("ogni file che scrive quei comandi"): the game test renamed
   `debugWearViaGivesBackStowedArmor` -> `debugWearOffGivesBackStowedArmor` (like Task 9 renamed the text test), the
   assertion messages that named the words, and `docs/arte/README.md:25`.
5. In `m4d-grafica.md` point B the step text now writes `/exoframe debug place scrap` while the jars of point B need
   `rottame`; the note line names point B for this. Whoever runs point B has to read the note first.

## Fix round 1

Finding D1 (Important): point B of `docs/test-in-gioco/m4d-grafica.md` typed `/exoframe debug place scrap`, which none
of its jars accept (they are all without the lights, so all from before 4b-1), and line 88 read the resulting
"unknown command" as "a jar from before 3b", sending the tester round the jar swap forever. The coordinator's decision:
in point B only, the word its jars take, with one short sentence saying why.

What changed (commit 4645d56, signed, on m4-stazione, not pushed; only this file, 2 lines):

- `m4d-grafica.md:88` ("I jar di prima"): before "Nel mondo qui sotto li riconosci così:" the sentence "I jar di questo
  punto sono tutti di prima della 4b-1, quindi qui il comando di debug si scrive con la parola di prima, `rottame` al
  posto di `scrap`."; the detection sentence is back to `/exoframe debug place rottame`. The why-sentence names the
  words singly, so it adds no line to the gate grep.
- `m4d-grafica.md:91` ("I venti telai"): `/exoframe debug place rottame`.
- Nothing else: the note line (11), "Client vero" (53) and steps 6 and 12 (135, 161) keep `scrap`, because they run on
  the new jars; the note line's clause "come quelli del punto B" still holds.

Covering checks:

- `git diff --check` -> clean (before the commit, and `git diff --cached --check` at commit).
- The brief's grep, `grep -rn "debug \(wear\|place\) \(nudo\|rottame\|via\)" src tools docs README.md
  --exclude-dir=superpowers` -> two lines, both in point B, as expected:
  ```
  docs/test-in-gioco/m4d-grafica.md:88
  docs/test-in-gioco/m4d-grafica.md:91
  ```
  Without the exclusion: 71 lines (the 69 of `docs/superpowers/` plus these two). So the gate grep of Step 3 is no
  longer empty outside the history: these two lines are intended.
- No build or test rerun: the change is two lines of one Markdown checklist that no tool reads.
