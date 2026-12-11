# Task 10 review: spec compliance and quality (the debug command words in English, design M4 §19.7, ruling B14)

Range: base e4e046d, head c3e1531. c3e1531 is the task's only commit; 9b1613a in the range is the coordinator's
`docs/memoria` commit, excluded.
Read: the brief, the dispatch, the report (treated as claims), the diff package, design M4 §19.7, rulings B14-B15 in
`progress.md`, the checklist rules in `docs/memoria/come-si-fa.md` ("Checklist PC") and the touched files at HEAD.
Read-only: no Gradle, client, server or game-test run. Scratch work was in `mktemp -d`. The checkout's git state is
unchanged (`git status` clean after every check); this file is in the git-ignored `.superpowers/sdd`.
Java paths are relative to the mod's package root under `src/main/java`.

### Spec Compliance verdict

**Compliant with the brief.** One Important clarity defect comes from the brief's blanket rule ("i comandi nei passi
diventano inglesi") meeting the one checklist section that always runs on older jars (D1), plus one Minor (D2).

- **The command tree** (`command/ExoframeCommand.java`)
  - `wear` has exactly `bare` (:151), `scrap` (via `scrapBranch()`, :173) and `off` (:154). `place` has exactly
    `bare` (:157) and `scrap` (:159).
  - Nothing else changes meaning. The diff touches only those five literals and the Javadoc (:74-89, :171, :214).
  - Unchanged:
    - the feedback keys (`wear.bare`, `wear.scrap`, `place.bare`, `place.scrap`);
    - the handlers (`wear`, `wearScrap`, `debugRemove`, `place`);
    - the argument chain `state`/`primary`/`secondary`;
    - `unlock`, `lock`, `remove`, `energy`, `reinforced` and the permission checks.
  - `frame/WornState.java:13`: Javadoc only.
- **Every place that types the commands, by grep**
  - The brief's grep at HEAD has no line outside `docs/superpowers`; at base it had 187 lines, 118 of them outside
    `docs/superpowers`. Its 69 remaining lines are history; the live plan and design lines among them (plan :363,
    :385, :391, :425; design §19 :798, :902, :905) are covered by ruling B15.
  - Wider searches find no stale word:
    - `(wear|place|$W|$wear|WEAR)` followed by up to four quote, backtick or space characters and
      `nudo|rottame|via`, over every tracked file;
    - every `exoframe debug` line in `tools/`, `src/`, `README.md`, `docs/compat.md`, `docs/arte/README.md` and
      `docs/test-in-gioco/`.
  - What is left of those words is prose ("telaio nudo", "via RCON", "pareti e tetto via"). The rest are names:
    shots, folders and checks (`01-nudo`, `braccio-rottame`, `NUDO_MIN`), and the art preview's own `--state nudo`.
  - Game tests (`gametest/ExoframeGameTests.java`) type only the new words: :393, :401, :415, :462, :467, :475,
    :1307, :1316, :1328, :2568, :2817, :2830. No other test class or JUnit test types a `wear`/`place` word.
  - The client sequences changed are `m3a`, `m3c`, `m3c_rules`, `m3d`, `m4a`, `m4c` and `m4d`; `m3b` and `m3c2` type
    no debug command. Also changed: `tools/client/README.md`, `README.md:36`, `docs/compat.md:52` and
    `docs/arte/README.md:25`.
  - Re-run here, no client: `bash -n` on all twelve scripts; `client_shot.sh --selftest` gives `OK passi`;
    `EXO_SHOT_STEPS_ONLY=true` on the seven changed sequences gives `OK passi: N`. The later "mancano gli scatti"
    lines are expected without a client.
- **The checklists**
  - In every checklist with numbered or lettered steps, the sequence of step markers (`**N.**`, `**A.**`) is
    identical at base and HEAD. m3a's steps have no numbers; for it, and for all, the checkbox count per file is
    unchanged. A token-level diff of the whole range shows only:
    - the three words;
    - the three placeholders;
    - the eight note lines with their blank quote lines;
    - the renamed test;
    - the reworded assertion messages.
  - So every command is changed in place, and no other text moves.
  - The note line sits in Task 9's "solo inglese" note of all eight checklists that type the commands:
    m3a:13, m3b:11, m3c:26, m3d:15, m4a-stazione:13, m4a1:21, m4c:15 and m4d:11. `m1-setup.md`, `m2b-compat.md` and
    `m3c1-consumare.md` type none.
  - The line names old and new words pair by pair, with three full examples. It never writes an old command whole,
    so the gate grep stays empty. It says the old words hold for jars before 4b-1; m4d adds "come quelli del punto
    B". The words themselves are clear; D1 and D2 are about where the line sits and what point B still says.
- **The placeholders**
  - m3a:42-43 read `<state 0..3>` and `<state> <primary RRGGBB> <secondary RRGGBB>`. m4c:74 and m4d:53 read
    `<state>`.
  - No `<stato>`, `<primario` or `<secondario` is left in a command anywhere. The `<stato>` in `tools/art` and
    `compat/SuitBones.java` are bone-name patterns.
- **Counts and evidence**, read from the build outputs on disk, not from the report
  - JUnit: 416 per variant, with 0 failures, errors and skips. Each variant has 55 XML files, timestamped
    10/12 16:20-16:21 UTC.
  - Game tests: "All 257 required tests passed" in the four `build/gametest/server.log` files (16:24-16:26 UTC).
    257 `add(tests,` lines at HEAD. The two Fabric `report.xml` files have 257 test cases, 0 failures,
    `debug_wear_off_gives_back_stowed_armor` present and no `debug_wear_via`.
  - The four jars in `build/libs/all/` (16:21 UTC) are byte-identical (`cmp`) to the four under
    `versions/*/build/libs/`, which I unzipped:
    - `ExoframeCommand.class` holds `bare`, `scrap` and `off`, and none of `nudo`, `rottame` or `via`;
    - `ExoframeGameTests.class` holds the new command strings, messages and test name.
  - Re-run here: `check_sources.sh` gives `OK sources`; `check_jars.sh` gives `OK jars`.
- **The real client** (`m4a_shots.sh`, 1.21.1-neoforge, the run folder the report names, 16:26-16:29 UTC)
  - `rcon.log` shows `execute as Exo run exoframe debug wear scrap 0 FF00FF FF00FF` answered "Wearing the scrap
    exoframe". `log-check.txt` is empty.
  - Checks re-run on a copy with `M4A_SOLO_CONTROLLI=1`: nine `ok`, `risposta` 1040/1484/0, as the report says.
  - The brief's "(usa `wear` e `place`)" is inaccurate: the sequence types only `wear scrap`, as the report says.
- **The out-of-brief changes are right**
  - The test rename `debugWearViaGivesBackStowedArmor` to `debugWearOffGivesBackStowedArmor` changes the `add` line
    and the method together. Nothing else names it in either case: not the allowlist, the docs or the plans.
    `run_gametests.sh` counts `add(tests,` lines, so the count stays 257.
  - The assertion messages name the new commands ("wear off left ...", "place bare did not place ...",
    "place scrap: frame without ...") and stay English.
  - `docs/arte/README.md:25` is a living document typing the command.
- **Italian a player or tester sees from the mod: none**
  - Each of the four jars has only `lang/en_us.json`, and it has no Italian.
  - Scanned for Italian words, accents and ASCII-apostrophe forms, in all four jars: the metadata, the mixin config,
    `pack.mcmeta`, and every string of six characters or more in the mod's classes (`strings -n 6`). Every hit is
    English ("non-compound", "once per session").
  - For short literals, an exact-match pass over every class string of two characters or more found none of
    `nudo`, `rottame`, `via`, `stato`, `primario`, `secondario`, `valore` in any of the four jars. Under
    `src/main/java` the three words appear only in comments.
  - The config file's messages are English.
  - The only Italian in the jars is the TOML comment at `META-INF/neoforge.mods.toml:13-14`. No player or launcher
    sees it; it was already noted in Task 9's review.
- **Not issues**
  - The plan and design lines covered by B15.
  - `README.md:34` says "oggi 256 test": plan Decision 16 leaves the number to Task 8.
  - The two negative checks that a stale word would also pass (:393, :2817): each test has a positive run of the same
    word through `runCommand`, which throws on a syntax error (`gametest/GameTestKit.java:608-615`). The report's
    RED run, 5 failures, says the same; it is under Cannot verify.
  - `m4d-grafica.md:53` and `m4c-hud.md:74` ("Già verificato") now record the 4 December run with `scrap <state>`.
    The brief asked for exactly this placeholder change.

### Issues

**D1 — Important — `docs/test-in-gioco/m4d-grafica.md:88` and `:91` (point B), against the note at `:11`**

- **The defect.** Point B now types `/exoframe debug place scrap` twice, and no jar point B accepts has that command.
  - :88: "con i jar di prima della 3b il comando `/exoframe debug place scrap` non esiste".
  - :91: "scrivi il `/tp` e subito dopo `/exoframe debug place scrap`".
  - By :88's own wording, point B runs only on jars without the lights: "una parte dalla 3b in poi e non hanno
    ancora le luci", or `main` before the 4d merge. The lights came on 3/12 (4d) and 4b-1 after them, so every such
    jar is pre-4b-1 and has only `place nudo|rottame`. Checked: `place` exists since c9ab957 (14/11) and
    `rottame` until c3e1531.
  - Before this task, :88 read `place rottame`, and its recognition rule was true.
- **The scenario.**
  - The PC assistant "le segue alla lettera e non può fare domande" (`docs/memoria/come-si-fa.md:158`). With a
    correct 3b-4c jar it types `place scrap` as written and gets a command error ("Incorrect argument for command"
    in an English game, the error the report's RED run shows for a stale word).
  - :88 tells it that error means a pre-3b jar. It then saves and quits, puts `main`'s pre-4d jar in `mods`, deletes
    the world `telai-4d` and starts point B again. That jar fails the same way, so the procedure loops.
  - The only guard is the clause "come quelli del punto B" in the head note, 77 lines above, inside a block about
    the mod's texts.
- **Attribution.** The implementer followed the brief and flagged this as concern 5. The brief's blanket rule is what
  breaks here; point B is the one place where the steps' jars can never take the new words, even after the part
  reaches `main`.
- **Fix.** In point B only, write the word its jars take at the point of use, so :88's rule is true again.
  - For example, at :91: `/exoframe debug place rottame` (questi jar sono tutti di prima della 4b-1: con loro la
    parola è ancora `rottame`; con i jar nuovi è `scrap`).
  - At :88: "con i jar di prima della 3b il comando del punto qui sotto, `/exoframe debug place rottame`, non esiste".
  - This puts two lines back into the brief's gate grep. The coordinator decides: accept point B as the documented
    exception, or name the word without the grep's pattern (for example "`/exoframe debug place` con la parola
    `rottame`").

**D2 — Minor — the older-jar fallback sits inside the block headed for 4b-1 jars, in all eight checklists**

Places, as note line / block head: m3a:13/:11, m3b:11/:9, m3c:26/:24, m3d:15/:13, m4a-stazione:13/:11,
m4a1:21/:19, m4c:15/:13, m4d:11/:9.

- **The defect.**
  - The line's words are true and unconditional ("... con i jar di prima della 4b-1 valgono ancora le parole di
    prima"). But it is the only place that tells an older-jar reader to type `nudo`, `rottame`, `via`, and it sits
    under "**Con i jar della parte 4b-1 e di dopo**".
  - That block's own test ("con il gioco in italiano l'oggetto telaio si chiama "Exoframe", non "Telaio"") tells the
    older-jar reader to skip it. With the game in English the test cannot tell the jars apart, since `en_us.json`
    said "Exoframe" before 4b-1 too.
  - Meanwhile every step, and every older note, now types the 4b-1 words.
- **The scenario, today.** It bites a reader of this branch's copy of the checklists who takes the jars from `main`.
  The copy on `main` still types the old words, which match its jars.
  - The m4d checklist's point A takes the jars from `main` "dopo l'unione della parte 4d". `main` is at dcbd1f4: it
    has the lights, not 4b-1. So it has the old words and "Telaio".
  - That reader skips the block, and step 2's `/exoframe debug wear scrap 0` fails. The intro's own jar test at
    m4d:5 types the same command.
  - The same happens to a reader who takes a checklist's "jar di questa parte" (m3a:3). An example step is m3a:83,
    "Esegui `/exoframe debug wear bare` ... nessun crash", which would be reported as not OK.
  - The failing paths are transient: after 4b-1 reaches `main` they shrink to point B (D1) and to deliberate
    old-jar runs.
- **Fix.** Give the line a head note of its own, valid for every jar, saying what an error on the last word means.
  - For example: "> **Le parole del comando di debug** (con ogni jar): i passi scrivono `bare`, `scrap`, `off`, le
    parole dei jar della parte 4b-1 e di dopo; se la chat risponde a una di queste con un errore di comando, i jar
    sono di prima: scrivi `nudo`, `rottame`, `via`."
  - The brief put the line inside Task 9's note, so moving it is the coordinator's call. Task 8 rereads the
    checklists and could take it there.

### Cannot verify

- **A real-client run of `place bare|scrap` and `wear bare|off`.** Only `wear scrap` went through RCON in this task.
  The game tests run the other four strings through the server's own dispatcher, the one chat and RCON use. The
  sequences that type them, `m3d_shots.sh` and `m4d_shots.sh`, were not run.
- **The RED run.** The logs were overwritten by the green runs.
- **That the test artifacts (16:20-16:29 UTC) were built from exactly the committed tree (16:30:35 UTC).** This is
  narrowed down:
  - in the 1.21.1-neoforge `-sources.jar`, `ExoframeCommand.java`, `ExoframeGameTests.java` and `WornState.java` are
    identical to c3e1531;
  - in the 1.20.1-forge `-sources.jar` they differ only by remapped names;
  - the jar strings match HEAD.
- **Which branch the PC assistant reads, and when 4b-1 reaches `main`.** This decides how often D2's path occurs.

### Assessment: Needs fixes

D1 (Important) breaks point B of `m4d-grafica.md` for the literal reader the checklists are written for, and the fix is
local. D2 (Minor) can go with it or to Task 8. Everything else holds:
- the command tree;
- every sequence, test and living document;
- the gate grep;
- step numbering;
- the placeholders;
- the counts (416 JUnit, 257 game tests ×4);
- the m4a real-client evidence;
- the out-of-brief changes;
- the English-only jars.
