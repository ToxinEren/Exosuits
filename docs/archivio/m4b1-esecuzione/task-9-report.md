# Task 9 report: the mod in English only (design M4 §19.7)

Status: DONE_WITH_CONCERNS (small ones, below). Branch m4-stazione, on top of 0265844 (the coordinator's memory
commit that landed while I worked; BASE 91511f7). Two commits, signed by the environment, not pushed:

- 68dccff "lang, docs: la mod solo in inglese (design M4 §19.7)" (everything below);
- 55e4e3e "docs: checklist 3b, nella nota "solo inglese" la risposta di /exoframe debug wear via" (one table row
  that the completeness check found missing in m3b; only that `.md` file).

## Step 1: the places to change

`grep -rn "it_it" src tools build.gradle.kts settings.gradle.kts stonecutter.gradle.kts`:

- `src/test/java/com/toxineren/exoframes/LangFilesTest.java:28,86,94,120` (the `IT_IT` resource and the cross-language
  messages)
- `src/main/java/com/toxineren/exoframes/gametest/ChargerGameTests.java:115` (`LANG_FILES`)
- nothing in `tools/` or in the Gradle files.

`grep -rln "italian\|italiano\|it_it" README.md docs/compat.md tools/*.md tools/*/*.md`: only `tools/client/README.md`
(line 172, "le risposte in italiano, con le lettere accentate"). A wider search added:

- the same sentence as a comment in `tools/client/m4a_shots.sh:160`;
- `docs/compat.md:269`, "tradotta nella lingua del client" (the reply in the station screen);
- `README.md`: it never mentioned the language, but its "Stato" names the items with their Italian names (**Telaio**,
  **Caricatore di celle**, **Stazione di manutenzione**);
- comments that spoke of "the two language files": `ChargerGameTests.java:97,114,292`, `ExoframeItem.java:61`,
  `StationTexts.java:9`, `LangFilesTest` class Javadoc; and `StationFramePanel.java:202` ("nella lingua del
  giocatore", a mod text). Left as they are: `StationView.java:103,122` (a translatable reply argument is still
  translated by the client, e.g. a vanilla item name), `StationFinder.java:105` (the decimal point "in ogni lingua").
- checklists citing mod texts in Italian: `m1-setup`, `m3a`, `m3b`, `m3c`, `m3d`, `m4a1`, `m4a-stazione`, `m4c-hud`,
  `m4d-grafica`. `m2b-compat` cites none; `m3c1-consumare` is a five-line pointer.

## What I implemented

Code and tests
- `git rm src/main/resources/assets/redstone_exoframes/lang/it_it.json`. No key changes in `en_us.json`.
- `LangFilesTest`: removed `sameKeysInTheSameOrder` and `samePlaceholdersInBothLanguages`, plus everything only
  they used (`IT_IT`, `italian`, `keys()`, `placeholders()`, the `assertEquals` import); `noKeyIsWrittenTwice` and
  `noValueIsEmpty` stay, on `en_us.json` only. Class Javadoc: the English file, the only one (design M4 §19.7).
- `ChargerGameTests`: `LANG_FILES = List.of("en_us.json")`, the loop unchanged; the three comments say "il file di
  lingua". The test keeps its name `everyItemAndBlockHasANameInBothLanguages` (concern 1).
- Comments: `ExoframeItem.TEXT_KEYS`, `StationTexts` class Javadoc ("nel file di lingua"), `StationFramePanel.conditionName`
  ("il testo della sua chiave (la mod ha solo l'inglese, design M4 §19.7)").

Living documents
- `README.md`: a paragraph after "Target": the mod's in-game texts are English only, also with Minecraft in Italian
  (design M4 §19.7), with the English names of the Telaio, Cella di redstone, Caricatore di celle, Stazione di
  manutenzione and the Scrap pieces (all from `en_us.json`); the documents stay in Italian. Test counts untouched
  (plan Decision 16).
- `docs/compat.md:269`: "tradotta dal client (i testi della mod sono solo in inglese, design M4 §19.7)".
- `tools/client/README.md:172` and `tools/client/m4a_shots.sh:158-160`: "le risposte con altre grandezze
  dell'interfaccia e una risposta che non deve tornare cambiando la finestra (...)", without "in italiano, con le
  lettere accentate" (the comment lines reflowed; `bash -n` passes).

Checklists (a note at the top, no step touched)
- Nine checklists get a blockquote note in the form of the earlier ones, placed after the last existing note (or the
  introduction) and before the first `##`: "**Con i jar della parte 4b-1 e di dopo** (quelli del branch
  `m4-stazione` o di `main` dopo l'unione) le scritte della mod sono solo in inglese, anche con il gioco in italiano
  (design M4 §19.7) ...", how to recognise the jars (the exoframe item is "Exoframe", not "Telaio"), that vanilla texts
  stay in the game's language, that the table's English wins over a different English in parentheses, and how to
  read `%s` and `%%`.
- The table: `| Scritta citata | Chiave | Sullo schermo (en_us.json) |`, one row per cited Italian text, in order of
  appearance, 199 rows in all (m1 1, m3a 4, m3b 28, m3c 54, m3d 7, m4a1 29, m4a 48, m4c 20, m4d 8). The English cell
  is written by a script from today's `en_us.json`, never typed. Rules: an old Italian text of a live key gets that
  key's current English (`no_cell` "Al telaio serve una cella carica", the short `keys_hint`, the old `station.failed`,
  "Energia: nessuna cella" of `hud.no_cell`); one Italian text used by two keys with the same English lists both keys
  (Stazione di manutenzione: block and screen title; Rinforzato: station shield and item tooltip; in m4a the lock
  replies of the station button and of the command); item names cited in prose (Elmo Rottame, ...) and the piece
  names are rows; texts that are the same in both languages ("Torso", "%s / %s RE") are not. The three
  "Attacco ... del telaio" of m3b that the checklist cites as "e gli altri" are rows too, with their Italian names
  from the removed file.
- Keys that no longer exist get no row and no invented English: a sentence after the table names them and the
  earlier note that already says they are gone (the 3c energy line and its second line, in m3a, m3b, m3c, m3d; the
  4a-1 test button, in m4a1).
- Instructions that the language change breaks, stated in the note: m1-setup section 3.1 (the cell's name is
  "Redstone Cell" also with the game in Italian; this note is in the file's ASCII-apostrophe style); m3c step 76 and
  m4a1/m4a step 3 (the recipe-book search: type the English words, `scrap`, `exoframe`, `cell`, `charger`, `station`);
  the sentence "I testi sono scritti in italiano, ..." of m4a1, m4a, m4c and m4d (now valid only for vanilla texts);
  m4c, the HUD percentage without the space in every language.

## Tests and checks

- Focused: `./gradlew --console=plain :1.21.1-neoforge:test --tests '*LangFilesTest'` -> BUILD SUCCESSFUL;
  `TEST-com.toxineren.exoframes.LangFilesTest.xml`: tests="2" failures="0" errors="0" (`noValueIsEmpty`,
  `noKeyIsWrittenTwice`).
- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  BUILD SUCCESSFUL (the four `:test` tasks executed).
- JUnit count (the plan's command): `1.20.1-forge 416`, `1.20.1-fabric 416`, `1.21.1-fabric 416`,
  `1.21.1-neoforge 416` (418 - 2).
- `bash tools/check_sources.sh` -> `OK sources`; `bash tools/check_jars.sh` -> `OK jars`; `bash tools/check_data.sh`
  -> `OK data`; `bash tools/check_art.sh` -> `OK art`; `bash tools/client/arm_measure.sh --selftest` -> `OK arm_measure`;
  `bash tools/client/client_shot.sh --selftest` -> `OK passi`.
- `bash tools/run_gametests.sh`:
  ```
  OK 1.20.1-forge: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori elenco
  ```
- `git diff --check` clean; `grep -rn "it_it" src tools` -> no lines (exit 1).
- What ships: `unzip -l` of the four jars in `build/libs/all/` shows one language file each,
  `assets/redstone_exoframes/lang/en_us.json`.
- Checklists: `git diff --numstat 0265844 -- docs/test-in-gioco` shows 0 deleted lines in every file (steps
  untouched). A separate script re-reads the nine tables from the files: every key is in `en_us.json`, every English
  cell equals its value, every Italian cell occurs in the checklist outside the note (except the three implicit
  "Attacco" names): 199 rows, 0 problems. A second script matched each Italian cell against the current or past
  Italian values of its key(s) in the history of `it_it.json`: all match, except "Eliminato il telaio che indossavi…",
  which m3d itself cites truncated.
- Completeness: the keys the matcher finds in each checklist (as it was at 0265844) minus the keys in its table leave
  only the expected ones: the gone keys (`hud.energy` in m3a, m3b, m3c; `condition.critical` in m3c, m3d;
  `gui.station.test_button` in m4a1), `entity.exoframe` (the checklists cite the item), `message.station.unlock.done`
  in m3b and m4a1 (there the text is the answer of `/exoframe unlock`, a command), `energy.low`/`energy.empty` in m4c
  (the screenshot names `bassa` and `esaurita`), `container.station` in m4d (the station cited as the item of
  `/give`). This check found the missing m3b row (commit 55e4e3e).
- After 55e4e3e (one `.md` row) I did not rebuild: the tree differs from the tested one only in that row;
  `verify_notes` (199 rows, 0 problems), the numstat check and `git diff --check` re-run clean.

TDD: not asked by this task (a removal); no RED run. The focused run above and the full counts are the evidence.

## Files changed

- deleted: `src/main/resources/assets/redstone_exoframes/lang/it_it.json`
- `src/test/java/com/toxineren/exoframes/LangFilesTest.java`
- `src/main/java/com/toxineren/exoframes/gametest/ChargerGameTests.java`
- `src/main/java/com/toxineren/exoframes/content/ExoframeItem.java`, `.../station/StationTexts.java`,
  `.../client/StationFramePanel.java` (comments only)
- `README.md`, `docs/compat.md`, `tools/client/README.md`, `tools/client/m4a_shots.sh` (comment only)
- `docs/test-in-gioco/m1-setup.md`, `m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md`, `m3c-giocarci.md`,
  `m3d-braccio.md`, `m4a1-banco.md`, `m4a-stazione.md`, `m4c-hud.md`, `m4d-grafica.md` (additions only)

## Self-review

- Reread the diff: no Italian lang file left in source or jars; no code reads one; comments that said "two files"
  now say one; nothing names a task, plan or review; identifiers and messages unchanged (English).
- Fixed during review: the matcher let a leading `%s` swallow the text before it (hiding "Vuoto" in m4a1); the m3c
  4c note cites HUD percentages ("79 %"), now a row; the wording of the m3c step-76 sentence; the missing m3b row
  (55e4e3e).
- Tried and undone before committing: turning the quoted Italian labels of `compat.md` and of code comments into the
  English ones. The scan showed dozens, all the design's names for widgets and lines, so a partial change would leave
  the code calling the same button "Tutti" and "All"; nothing of it is committed (concern 6).

## Concerns

1. The game test is still called `everyItemAndBlockHasANameInBothLanguages` (the brief asked only for `LANG_FILES`).
   With one file the name is inaccurate. Renaming is safe for the tools (`run_gametests.sh` counts `add(tests,` lines,
   no list of names) and only the written plans name it; I left the decision to the coordinator.
2. Outside my scope, still pointing at the removed file: `docs/memoria/come-si-fa.md:165` ("le parole italiane ...
   della mod: `.../lang/it_it.json`"), and the plan's common part (`contesto-comune.md:38`, Decision 2: "nei due file
   di lingua ... (`LangFilesTest`)"). From Task 2 on, implementers must add keys only to `en_us.json` (design §19.7);
   their briefs should say so.
3. The recipe-book sentences (m3c step 76, m4a1 and m4a step 3) are reasoned, not seen: the vanilla search matches the
   result's name in the game's language and its id, so `station`, `scrap`, `exoframe`, `cell` and `charger` work in an
   Italian game and the Italian words do not. Not tried in a real client.
4. My note covers only the language. Other changes of this part to the same checklists (for example the station
   replies that m4a steps 16 and 19 expect on the action bar, now in the screen since Task 1) are not in it; they
   belong to the notes or the checklist of the 4b-1.
5. Left unchanged, still true: `tools/client/README.md:181` and `tools/client/m4c_shots.sh:166` explain the "100%"
   without the space by "il client di sviluppo è in inglese".
6. Italian mod texts kept as names outside the checklists (design §19.7 asks English citations only of checklists;
   the other documents stay in Italian, and the README now says they name things in Italian). A scan of every quoted
   Italian mod text, current or past, finds them in: `docs/compat.md` (9: "Tutti", "Vuoto", "Tutti i pezzi",
   "Custodisce un'armatura", "Rinforzato", "Sbloccato", the `FRAME_GONE` message), `tools/client/README.md` (6),
   `tools/art/README.md` (3), `tools/README.md` (1), `docs/arte/README.md` (2), and in comments of `StationLayout` (7,
   "Tutti" for the button and its sprites; line 179 already names "Ripara"), `StationFramePanel` (6), `StationHeader`
   (5), `StationScreen` (5), `FrameItemGameTests` (6, "Sbloccato"/"Rinforzato"), `StationTexts` (2, "Torso: vuoto",
   "Vuoto"), `ExoframeItem`, `SuitDamage` (2 each), `CellItem`, `ExoframesConfig`, `DamageGameTests` (1 each). They are
   the design's names for widgets and lines; a sweep to the English labels would set the vocabulary for Tasks 2-8 (the
   plan names "Ripara", "Tutto"), so I left it to the coordinator.
7. Layout tests still sized on Italian widths, although §19.7 says the English measures count: `HudLayoutTest`
   `NO_CELL_TEXT = 57` ("Senza cella"; "No cell" is 33) and `StationLayoutTest.numbersStayBesideTheConditionOrLoseTheMaximum`
   ("Danneggiato", 60 pixels); `StationHeader`'s Javadoc explains the two-line empty slot with "Braccio sinistro:
   vuoto". They pass and are only wider margins now; not changed.
8. `tools/art/preview/gui_preview.py` draws its mock-ups with Italian labels ("Stazione di manutenzione" at 304,
   "Vignetta del casco" at 577); `tools/gen_placeholders.py` names two items in Italian in docstrings. Tools only,
   nothing ships; not changed.
9. Player-visible Italian outside the language file (report only): the mod description in `fabric.mod.json`,
   `META-INF/mods.toml` and `META-INF/neoforge.mods.toml` ("Power armor originale: telaio, celle di redstone, moduli e
   stazione di manutenzione."), shown in the mods menu; the debug command words `nudo`, `rottame` and `via`
   (`/exoframe debug wear|place nudo|rottame`, `/exoframe debug wear via`). `Component.literal` carries only numbers,
   the "×N" of the HUD and test names.

## Pre-review fix

Requested by the coordinator before the review (ruling B13): concerns 1 and 9 (the metadata part). One commit, signed,
not pushed, on top of the coordinator's b9bea47: 51e546a "gametest, metadata: il nome del test dei testi e la
descrizione della mod in inglese (design M4 §19.7)".

What changed
- The mod description players read in the mod list is English in the three metadata files:
  `src/main/resources/fabric.mod.json:6`, `src/main/resources/META-INF/mods.toml:10`,
  `src/main/resources/META-INF/neoforge.mods.toml:10`: "Original power armor: an exoframe, redstone cells, modules
  and a maintenance station." Other player-visible metadata was already English: the mod name "Redstone Exoframes"
  (`name`, `displayName`) and the `pack.mcmeta` description "Redstone Exoframes resources". There are no other
  metadata files (searched `*.mcmeta`, `*.toml`, `fabric.mod.json` outside run and build folders) and no advancement
  with a display in the data.
- The game test `everyItemAndBlockHasANameInBothLanguages` is now `everyItemAndBlockHasAnEnglishName`
  (`ChargerGameTests`: the `add(tests, ...)` line, the method, the `{@code}` in the `CHARGER_TEXT_KEYS` Javadoc; the
  method Javadoc says "nel file di lingua inglese, l'unico della mod (design M4 §19.7)"). No allowlist, tool,
  README or living document named it (searched both the camel-case and the snake-case id); only the written plans
  of the 3c-2 and 4a-2 do, left as history. The number of `add(tests,` lines is unchanged.
- Concern 1 is resolved; concern 9 keeps only the debug command words, which the coordinator moves to a later task.

Covering checks (after the edits, before the commit)
- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL in 41s` (the four `:test` tasks executed).
- JUnit count: `1.20.1-forge 416`, `1.20.1-fabric 416`, `1.21.1-fabric 416`, `1.21.1-neoforge 416`.
- `bash tools/check_jars.sh` -> `OK jars` (privacy check included); `bash tools/check_sources.sh` -> `OK sources`.
- The four jars in `build/libs/all/` carry the English description (`unzip -p` of `fabric.mod.json`,
  `META-INF/mods.toml`, `META-INF/neoforge.mods.toml`).
- `bash tools/run_gametests.sh`:
  ```
  OK 1.20.1-forge: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori elenco
  ```
- `git diff --check` clean; `grep -rn "InBothLanguages\|originale: telaio" src tools README.md docs/compat.md
  docs/test-in-gioco` -> no lines.

## Fix round 1

Review finding C1 (the debug command's argument names in Italian). One commit, signed, not pushed: c22f660
"command: gli argomenti del comando di debug in inglese (design M4 §19.7)".

What changed
- `command/ExoframeCommand.java`: the argument names are `state` (was `stato`), `primary` (`primario`), `secondary`
  (`secondario`) and `value` (`valore`). Every read goes through the same constants (`IntegerArgumentType.getInteger
  (context, STATE)`, `StringArgumentType.getString(context, PRIMARY|SECONDARY)`, `BoolArgumentType.getBool(context,
  VALUE)`), so the constants are the only code change. The Javadoc usages say `[state 0..3] [primary RRGGBB]
  [secondary RRGGBB]`, `rottame [state] [primary] [secondary]` and `debug reinforced <value>`.
- `gametest/ExoframeGameTests.java:381` (Javadoc): `/exoframe debug wear rottame 2 <primary> <secondary>`.
- Living documents that show the usage: `README.md:36` (`[state 0..3] [primary RRGGBB] [secondary RRGGBB]`),
  `tools/client/README.md:174,200` and the comments of `tools/client/m4c_shots.sh:10` and `m4d_shots.sh:10,143`
  (`rottame <state>`); `bash -n` passes on both scripts. `docs/compat.md` does not show the usage. The checklist head
  notes do not show the hints, so they are unchanged; checklist bodies that write the syntax with Italian
  placeholders (`m3a` lines 40-41, `m4c-hud` 72, `m4d-grafica` 51) are steps and stay as they are: the player types
  only the values.
- Search for other argument or suggestion names: the mod has one command class (`ExoframeCommand`); there is no
  `.suggests(` or custom `SuggestionProvider` in `src`. The arguments left are `re`, the energy value of
  `/exoframe debug energy <re>`, named after the energy unit RE that the English texts use ("Cell: %s / %s RE"), so
  not renamed. The literals are `exoframe`, `unlock`, `lock`, `remove`, `debug`, `wear`, `place`, `energy`,
  `reinforced`, and the Italian `nudo`, `rottame`, `via`, left for the later task (B14). In the rebuilt jars the
  command class holds `state`, `primary`, `secondary`, `value`, and no file of the four jars contains `stato`,
  `primario`, `secondario` or `valore` as a word (grep over the unpacked jars).

Covering checks (after the edits, before the commit)
- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL in 38s` (the four `:test` tasks executed).
- JUnit count: `1.20.1-forge 416`, `1.20.1-fabric 416`, `1.21.1-fabric 416`, `1.21.1-neoforge 416`.
- `bash tools/check_sources.sh` -> `OK sources`; `bash tools/check_jars.sh` -> `OK jars`.
- `bash tools/run_gametests.sh`:
  ```
  OK 1.20.1-forge: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori elenco
  ```
- `git diff --check` clean.
- `grep -rn "\"stato\"\|\"primario\"\|\"secondario\"\|\"valore\"\|\[stato\|<stato\|\[primario\|<primario\|\[secondario\|<secondario\|<valore" src`
  leaves three lines, none a command argument: `SuitBones.java:14` and `ExoframeGeometryTest.java:50` (the bone
  name pattern `piece<Slot>_s<stato>_...`) and `TierPaletteTest.java:25` (`color(notes, "secondario")`, a key of the
  art notes it reads). The words also occur in Italian comments as ordinary words.
