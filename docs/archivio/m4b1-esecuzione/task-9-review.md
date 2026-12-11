# Task 9 review: spec compliance and quality ("Solo inglese", design M4 §19.7)

Range: base 91511f7, head 51e546a. Task commits: 68dccff and 55e4e3e (first round), 51e546a (pre-review fix, ruling
B13). 0265844 and b9bea47 are the coordinator's `docs/memoria` commits, excluded.
Read: the brief, the dispatch, rulings B12-B14, the report with its pre-review fix, the diff package, design §19.7
(with §19.3 and §19.5 where they touch it), and the touched files at HEAD. The report is treated as claims.
Read-only: no Gradle, client, server or game-test run. Scratch work was in `mktemp -d`. The checkout's git state is
unchanged; this file is in the git-ignored `.superpowers/sdd`.
Java paths below are relative to the mod's package root, under `src/main/java` (or `src/test/java`, marked "test").

### Spec Compliance (Verdict: compliant, except one gap against §19.7 "comandi": four Italian argument names of the debug command, not covered by B14 — C1)

The brief, Steps 1-5:

- **The language file**
  - `lang/it_it.json` is deleted (`D` in `git diff --name-status`).
  - `en_us.json` is unchanged: 0 diff lines, 120 keys, in the same order as the deleted file.
- **`LangFilesTest`** (test)
  - Exactly `sameKeysInTheSameOrder` and `samePlaceholdersInBothLanguages` are removed, with the code only they used:
    `IT_IT`, `italian`, `keys()`, `placeholders()` and the `assertEquals` import.
  - `noKeyIsWrittenTwice` and `noValueIsEmpty` stay, on `EN_US` only. No import is left unused, and the Javadoc
    cites design M4 §19.7.
  - These are the only two `@Test` methods the range removes or adds (checked by grepping the diff).
- **`gametest/ChargerGameTests`**
  - `LANG_FILES = List.of("en_us.json")`, and the loop is unchanged.
  - B13: the test is renamed `everyItemAndBlockHasAnEnglishName` in the `add(tests, ...)` line, the method name and
    the `{@code}` reference. The old name survives only in the written plans of 3c-2 and 4a-2, which are history.
- **Comments**
  - `content/ExoframeItem.java:61`, `station/StationTexts.java:9`, `client/StationFramePanel.java:202` and the
    `ChargerGameTests` Javadocs now speak of one language file.
  - They cite the design and never the plan or a task. They use ASCII apostrophes; the only non-ASCII character
    added in code is `§`.
- **No reference to `it_it.json` left in code, tools or checks**
  - `grep -rn "it_it" src tools build.gradle.kts settings.gradle.kts stonecutter.gradle.kts` prints nothing (exit 1).
  - `git grep it_it` finds nothing outside `docs/superpowers`, `docs/memoria` and `.superpowers`.
  - No tool or check names a language file at all: `check_jars.sh`, `check_sources.sh`, `check_data.sh`,
    `check_log.py`, `gen_data.py` and `.github/workflows/build.yml` were checked.
  - Step 1's two greps, re-run at 91511f7, give the places the report lists.
- **Counts**
  - JUnit, with the plan's command on the build's XML: `416` on each of the four variants.
  - `TEST-...LangFilesTest.xml` has `tests="2"` (`noValueIsEmpty()`, `noKeyIsWrittenTwice()`). All 55 suites on each
    variant have 0 failures and 0 errors.
  - Game tests: the runner's own anchored regex (`^[[:space:]]*add\(tests,` over `gametest/*.java`) counts 257 at
    both 91511f7 and 51e546a. Each of the four `versions/*/build/gametest/server.log` contains
    "All 257 required tests passed".
- **Whether those outputs belong to HEAD.** The jars, the test XML and the logs date from 16:19-16:23, before the
  head commit at 16:23:19: the pre-review fix built before committing. Five checks tie them to HEAD:
  - `en_us.json` in each jar is byte-identical to HEAD's;
  - the English description is in each jar's metadata;
  - `ChargerGameTests.class` in all four jars carries `everyItemAndBlockHasAnEnglishName`;
  - the 1.21.1-neoforge sources jar matches HEAD's `src/main/java` (209 files compared, 0 differing; the 210th file,
    `mixin/PlayerSize120Mixin.java`, is 1.20-only);
  - the jars in `build/libs/all` and in `versions/*/build/libs` have equal md5 sums.
- **What ships**
  - Each jar has one language file, `assets/redstone_exoframes/lang/en_us.json`.
  - B13 metadata: the description is English in `fabric.mod.json:6`, `META-INF/mods.toml:10` and
    `META-INF/neoforge.mods.toml:10`, in the source and in the jars. The mod name and the `pack.mcmeta` description
    were already English. No data file in any of the four jars has a `"display"`, so no advancement shows text.
- **Italian scan of the four collected jars (each of the four) and of `src/main/resources`.** Covered: every text
  resource, and every `CONSTANT_String` of every class, parsed from the constant pool.
  - Accented or non-ASCII characters: only the English "…" in two `en_us.json` values and "×" in `SuitHud`.
  - Italian words, the same in all four jars: the debug literals `nudo`, `rottame`, `via` and the game-test messages
    that name them (B14); the argument names `stato`, `primario`, `secondario`, `valore` (C1); and a TOML comment
    in `neoforge.mods.toml`, which players do not see.
  - `en_us.json` has no Italian. The art tools draw no text into the GUI textures.
- **Living documents**
  - `README.md:7`: the new paragraph is true. Its English names match `en_us.json`, and "I documenti ... chiamano
    le cose con i nomi italiani" sets the convention for documents.
  - `docs/compat.md:269` ("tradotta dal client (i testi della mod sono solo in inglese ...)") is true of
    `StationScreen`: a translatable key, with plain or translatable arguments.
  - `tools/client/README.md:172` and `tools/client/m4a_shots.sh:158-160` (a comment) no longer promise Italian
    replies.
  - `tools/client/README.md:181` and `m4c_shots.sh:166` say the development client runs in English. That is still
    true, so leaving them is right.
- **The PC checklists: where the notes go**
  - Nine checklists got a head note. Each is one pure-addition hunk (`-N,0`) placed before the file's first `##`,
    with 0 deleted lines in each file, so no step was changed or renumbered.
  - `m2b-compat.md` cites no mod text and `m3c1-consumare.md` is a five-line pointer, so leaving both untouched is
    right.
- **The note tables, all 199 rows**, checked by my own script, independent of the implementer's:
  - Every key exists in `en_us.json`, and every English cell equals its value.
  - Every Italian cell equals, or is a placeholder instance of, a current or past value of its key. The history has
    36 versions of `it_it.json` (37 commits touched it; the last one deletes it). One exception: m3d's "Eliminato il telaio che indossavi…", because m3d cites the
    text truncated (lines 98, 106).
  - Every Italian cell occurs in its checklist outside the note. Exception: the three implicit "Attacco …" names of
    m3b, which m3b:135 calls "e gli altri".
  - Where two keys share an Italian value, they also share the English (Telaio, Stazione di manutenzione,
    Rinforzato, "Telaio sbloccato: …"). So no row's English depends on which key was chosen.
- **Table completeness.** A second matcher found no cited mod text missing from a table. It looks for quoted, bold
  and unquoted citations of every current or past Italian value, placeholder texts included. The only keys it found
  outside the tables are the documented exclusions:
  - keys that no longer exist: the 3c energy line `hud.energy`, the second line's `condition.*`, and
    `gui.station.test_button`. Each note's closing sentence names them.
  - duplicates with the same English: `entity.exoframe`, `container.station`, `station.unlock.done`.

  Its other hits were prose: "tre aspetti: vuoto", "8,77 %", the step title "Tutti i pezzi rotti", and "60-65 %" in
  a verified-results table.
- **Rows sampled by hand in context: 29, across all nine files.** Each mapping was right where it is cited:
  - m1: "Cella di redstone" (§3.1, lines 71-72).
  - m3a: "L'esoscheletro affonda…" (3c-1 note, line 7) and the `keys_hint` with H (4c note).
  - m3b:
    - `slot_taken` (lines 64, 116);
    - "Al telaio serve una cella carica" → `no_cell` (lines 65 and 118, with old English in parentheses at 65);
    - `exit_hold` "… N%" (52, 122);
    - `frame_elsewhere` "X Y Z (dimensione)" (54, 149);
    - "Attacco elmo del telaio" (line 135).
  - m3c:
    - "Energia: nessuna cella" → `hud.no_cell` (lines 160 and 166: never visible either way);
    - "79 %" → `%s%%` (4c note);
    - "Cella: 9980 / 10000 RE (normale)" (157);
    - `frame_taken` (142, 355);
    - "Durata N / 180" (297);
    - "Caricatore: in carica N %" (147, 402, 406);
    - "Cambia cella" (223);
    - "Non indossi un telaio" (159, 250).
  - m3d: the truncated `wear.removed` (98, 106) and "Hai piazzato un telaio di rottame" (97).
  - m4a1: "Elmo: vuoto" (4a-2 note) and `station.no_frame` (65, 154).
  - m4a:
    - the old `station.failed` text (88, 158, 283; the old parenthetical English at 88 is overridden by the note's
      rule);
    - "Rinforzato: true" (241, 243, 250);
    - "Sbloccato" → the item tooltip key, which is the right one at 91 and 248, not the station's longer text;
    - "Custodisce un'armatura" (79, 90);
    - "Torso: vuoto" (82).
  - m4c: `hud_hidden` (54, 147) and "99 %" with the no-space sentence (49).
  - m4d: "Stazione di manutenzione" as the `/give` item (159) and "Carica della cella portata a 0 RE" (132).
- **Can an assistant who cannot ask follow the notes?** Yes. Each note:
  - says which jars it applies to, and how to tell them apart: in an Italian game the item is "Exoframe";
  - says that vanilla texts stay in the game's language;
  - says that the table wins over a different English in parentheses;
  - explains how to read `%s` and `%%`;
  - restricts "I testi sono scritti in italiano…" to vanilla texts, in the four checklists that have that sentence;
  - restates the steps that the language change breaks: m1 §3.1, m3c step 76, step 3 of m4a1 and m4a, and the HUD
    percentage in m4c.

  Nothing I read misleads.
- **Commits.** 68dccff, 55e4e3e and 51e546a are signed (gpgsig header present) and have the attribution lines. The
  added lines carry no forbidden names or personal data. `git diff --check 91511f7 51e546a` is clean.

### Issues

**C1 — Important — `command/ExoframeCommand.java:122-124,126` (used at 163-180)**
- **Scenario.** The debug command's Brigadier arguments have Italian names: `STATE = "stato"`, `PRIMARY = "primario"`,
  `SECONDARY = "secondario"`, `VALUE = "valore"` (seen in the source, and as constant-pool strings in each of the
  four jars).
  - Argument names travel to the client in the command tree, so in any game language an operator is expected to see
    them. Typing `/exoframe debug wear rottame ` should show the chat usage hints `<stato>`, `<primario>` and
    `<secondario>` (these arguments offer no completions), and `/help exoframe` should print all four. `<valore>` is
    the least certain in the chat hint, because the bool argument offers true/false completions.
  - §19.7 counts "comandi" among the texts every player reads in English.
  - B14 defers only `nudo`, `rottame` and `via`, and its reason does not apply here. B14 says those words wait
    because every client sequence, game test and checklist types them. Argument names are never typed: no sequence,
    game test or checklist contains them, and the documents use `<stato>` only as a prose placeholder.
  - The report's concern 9 did not list them, so B14 was drawn without them.
  - `ENERGY = "re"` (`<re>`) is the energy unit and is fine.
- **Fix.** Either:
  - rename the four constants to English now (for example `state`, `primary`, `secondary`, `value`). This is
    Java-only and changes no tool. Optionally update `README.md:36` "`[stato 0..3] [primario RRGGBB] [secondario
    RRGGBB]`" to match;
  - or the coordinator extends B14 by name to these four arguments, so the later task renames them together with
    `nudo`, `rottame` and `via`.

**C2 — Minor — `docs/compat.md:252, 267, 268, 386`**
- **Scenario.** These lines describe what the screen or tooltip shows, using the Italian texts:
  - an empty slot shows the name and under it "Vuoto";
  - "Tutti i pezzi" and "Custodisce un'armatura";
  - the shield tooltip "Rinforzato";
  - `FRAME_GONE`: "Il telaio non è più disponibile alla stazione";
  - "Il suggerimento dell'oggetto mostra "Sbloccato" e "Rinforzato"".

  Since this task the player sees "Empty", "All pieces", "Holds armour", "Reinforced", "The exoframe is no longer
  available at the station" and "Unlocked". §19.7 asks for English citations only in checklists, and `README.md:7`
  says documents use the Italian names, so no requirement is missed. Still, compat.md is a description of the code,
  and a reader can take these strings for the on-screen text. Where a widget's design name is only used as a name,
  it is fine: "Tutti" at compat.md:243 and at `tools/client/README.md:156, 172`.
- **Fix.** At the spots that say "mostra" or "sotto", add the English text in parentheses, as the checklists do, or
  name the key. This fits the compat.md reread that Task 8 already does.

**C3 — Minor — test `client/HudLayoutTest.java:60-61`; test `client/StationLayoutTest.java:361`; `client/StationHeader.java:25`**
- **Scenario.**
  - `NO_CELL_TEXT = 57` is documented as "Senza cella", the widest no-cell text. That text no longer ships; "No
    cell" is 33.
  - `StationLayoutTest` sizes its case on "Danneggiato" (60 px).
  - The `StationHeader` Javadoc justifies the two-line empty slot with "Braccio sinistro: vuoto".

  §19.7 says the pixel measures that count are the English ones. The tests pass and are only more conservative, so
  no behavior is wrong, but the comments describe texts the mod no longer has.
- **Fix.** Reword the comments, or re-base the constants on the English widths while keeping the margin. This can
  go in Task 8 or a later sweep.

### Cannot verify

- **Behavior in a real client.**
  - The recipe-book searches with the English words in an Italian game: m3c step 76, and step 3 of m4a1 and m4a.
    This is reasoned from how the vanilla search works (item names in the current language, plus item ids), not
    seen.
  - The `<stato>`-style usage hints and the `/help exoframe` lines of C1. They are expected from standard vanilla
    command behavior, but were not observed here; C1 rests on the names seen in the source and in the jars.
- **Gradle and game tests were not re-run**, as the rules require. The counts come from the build outputs described
  above. Those outputs predate the head commit by minutes and match HEAD in every artifact compared. The fabric and
  1.20.1 sources jars were not compared file by file, because they are preprocessed per version.
- **Commit signatures.** gpgsig headers are present, but this checkout cannot verify them (no allowed-signers file).

### Assessment (Task quality: Needs fixes)

The work is thorough. The removal is exact and the tests left are coherent. Nothing in code, tools or checks still
reads or names the Italian file. The counts hold, and the jars ship only English, apart from B14's words and C1. The
nine checklist notes are accurate row by row (199 of 199 correct), complete against the citations, and leave every
step untouched. They are written so that an assistant who cannot ask can follow them.

C1 is the only thing between this task and Approved: four player-visible Italian argument names of the debug
command that B14 does not cover. Renaming them, or extending B14 to name them, closes it. C2 and C3 are Minor and
can go to Task 8.
