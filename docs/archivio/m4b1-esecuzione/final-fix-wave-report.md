# Final fix wave of piece 4b-1: report

**Status:** DONE. Every item of the list in `final-fix-wave.md` is applied. Nothing outside the list was changed: K1, K2, E4, FB9 (L4), N3, the other FB11 nits and the PC assistant's name in the older checklists are untouched.

**Commits:** two, on `m4-stazione`, signed by the environment (`gpgsig` present on both), each ending with the two attribution lines. Not pushed (`git log origin/m4-stazione..HEAD` lists exactly these two).
- `6c77783` "docs, tools: la revisione finale della 4b-1, checklist, domande 15 e 16, riporti di §20, regola del log e testi degli script" (8 files: the design, three checklists, the client README, three shot scripts; comments and texts only)
- `33fdcaf` "station, client, core, gametest: Javadoc del materiale sul client, dei disegni del riquadro, di repairFraction, dei banchi dei test e di broadcastChanges" (6 Java files, Javadoc only)

**Tests:** BUILD SUCCESSFUL on the four variants; 443 JUnit and 281 game tests per variant; OK sources, jars, data, art, arm_measure, passi; the nine `m4b_shots.sh` checks ok on the four fix3 folders.

## What changed, per id

### FB1 (Important): step 21
`docs/test-in-gioco/m4b1-riparare.md`, step 21 now starts with "Allontanati di almeno cinque blocchi dai telai, poi `/give @s minecraft:red_bed` ...".

### FB2 (Important): step 20
Both halves now release the key and wait two seconds before the double click:
- **The suit half:** "Poi lascia il tasto e aspetta due secondi (dopo ogni uso il kit aspetta un secondo, e un doppio clic che cadesse tutto in quell'attesa non userebbe nessun kit), e fai un **doppio clic** destro ...".
- **The frame half:** "... poi lascia il tasto, aspetta due secondi e fai un doppio clic sul telaio (un kit solo)".

### FB3 (T3): the off-hand line of "Cosa c'è da vedere"
"dentro la tuta sempre" is replaced.
- **Inside the suit.** The kit acts from the off hand when the main hand is empty or holds an item that does nothing with that click (a sword, a stick). Otherwise the main hand takes the click first, for example a block placed on the grass, a shield raised, or food eaten if hungry.
- **On a placed frame.** The empty-hand case now reads: "entra nel telaio; con la tuta addosso la mano vuota non entra, e la barra delle azioni dice "You are already inside an exoframe"". Every frame in the checklist comes from `/exoframe debug wear` or `debug place`, so it has a charged cell (`FrameEntry.enter` checks the cell first).

### FB4 (T2)
The "Il cloud non prova" list now includes "il suggerimento del kit e il suo posto nella scheda creativa" (step 3).

### FB5 (T4)
"sono le scelte di design M4 §19.4 e §20".

### FB6: design §20, "Per la 4b-2"
The false clause "e gli scatti di riferimento li mostrano" is gone. In its place: "Nessuno scatto di riferimento mostra un suggerimento della riparazione: questi testi li guarda solo la checklist della 4b-1, ai passi 7-9." Steps 7, 8 and 9 are the ones that show a count of 2 or more before an item name: "+135 points, 3 ...", "+180 points, 4 ...", "Cost: 2 ..." and "Cost: 5 ...".

### FB7 (N2)
`tools/client/README.md` now reads: "Gli stessi scatti di `1.20.1-forge` e `1.21.1-neoforge`, salvo `chiusa`, più `risposta` e `risposta-lucchetto` ...".

### FB8 (L3, with `m4b_shots.sh:437`; texts only)
- **The `m4b_shots.sh` header.** The second exception is now the measured rectangles:
  - FRAME_RECT, OFFHAND_RECT and HAND_RECT come from the first variant's differences in kit-telaio, seconda-mano and the hand of kit-tuta; FRAME_RECT and HAND_RECT are enlarged by 8 pixels per side.
  - NUMBER_RECT comes from the "1" of rotto, measured on the four variants. The script's own comment at `NUMBER_RECT` says that, so the header does not call it a first-variant measure.
  - "che servono al controllo" became "ai controlli".
- **`tools/client/README.md`.** The same, in place of "OFFHAND_RECT è ... come FRAME_RECT" and the old FRAME_RECT exception. The sentence about what FRAME_RECT leaves out stays.
- **The verdict text.** It is now built with `want=`/`want+=`, as the neighbouring checks do: "pixel >= 62600 dentro 960x406+0+0 (fuori restano solo le righe di sotto, con la barra degli oggetti e la parte bassa del messaggio e del kit in mano): il telaio piazzato cambia aspetto, e li' sotto nulla" (rendered with the script's values). No condition, rectangle, threshold or `m9`/`m10` changed.
- **The SOLO checks**, re-run on the four fix3 folders: see below.

### FB10 a: script comments cited the plan or tasks
- **`tools/client/m4c_shots.sh`.**
  - `:16`: "(Decisione 6 del piano)" became the reason itself: "I due tasti valgono anche senza la tuta: la preferenza e' del giocatore, non della tuta". The paragraph is rewrapped to stay within 120 columns. §5.12 "Tasti" does not say that the keys work without the suit, so I did not cite it for this.
  - `:62-63`: "(Decisione 10 del piano)" became "la catena vera del file delle preferenze (tasto, scrittura, lettura all'avvio: design M4 par. 5.14)". §5.14 says the client writes the file at each H or vignette key and reads it once at start.
  - `:160`: "(tabella "Disposizione dell'HUD" del piano della 4c)" became "(design M4 par. 5.12, "Dove" ed "Elementi")".
- **`tools/client/m3c_shots.sh`.**
  - `:11`: "(Task 14)" became "la velocita' -15 % del design M3 (par. 2)". Design M3 §2, objective 4, is "velocità −15 %". Lines 11-13 are rewrapped.
  - `:28`: "(le soglie del Task 23)" is dropped. The thresholds are not in the design, and the README has their measurements.
- Both scripts stay pure ASCII with "par.", as before.

### FB10 b: the log rule in the two older checklists
`m4c-hud.md` and `m4a1-banco.md` each get a head note, "**Le righe del log** (con ogni jar)", after the debug-words note. "Cosa riportare" is not rewritten, since the checklist rule is that steps do not change. The note is the bullet of `m4a-stazione.md:74`, adapted to each file:
- **`m4c-hud.md`.**
  - The log is read before each "Esci dal gioco", that is at steps 12, 13, 14 and 24.
  - The note says the `WARN` `Client preferences file …` of the session that step 13 starts with the broken file is wanted: it is the line that step asks to report.
- **`m4a1-banco.md`.**
  - The checklist has a single session, so the log is read at step 20.
  - The note says the `ERROR` `Suit rendering failed` lines of step 17 are judged by that step: at most one per resource reload is not an error.
- **Both notes.**
  - The two known lines are named: the Fabric data-fixer `ERROR` and the shader `WARN`, worded "può comparire" because the note holds with any jar.
  - Both give the `Select-String ... -Context 0,30` command.

### FB10 c and d, with §18's code item: one bullet in design §20
The bullet is "Le voci di §17 e §18 legate al prossimo cambio di un file".
- **What it says this part did:**
  - it removed the plan citations from `m4c_shots.sh` (§17);
  - it brought the log rule into the older checklists (§18: the head notes of `m4a-stazione.md`, `m4a1-banco.md` and `m4c-hud.md`).

  So §17:740 and §18:754 are no longer the last word.
- **What stays open, all checked at HEAD before writing:**
  - `m4d_shots.sh` and `arm_measure.sh`, every §18 item. `EXO_SHOT_MAIN_HAND` has no `unset`, and its README row does not name the script. With `M4D_SOLO_CONTROLLI=1` and with an unknown variant, the script still lacks the fixes `m4a_shots.sh` got in 4b-1 (§19.5). The selftest lacks the three colours. The header still lacks the day-appearance note, the `ossa` note and which value `LUCI_RETRO_MIN` uses. In this range `m4d_shots.sh` changed only its debug words, so its whole §18 trigger fired without the follow-ups.
  - `m4d-grafica.md`: point B ("ricomincia da questo punto") and step 15 (the `/fill … hollow` redo).
  - "Dettagliata" for Fancy, with today's line numbers: `m3a-vedere-il-telaio.md` 63 and 89, `m3b-entrare-e-uscire.md` 91, and the comment at `tools/client/client_shot.sh` 374.
  - `SuitDraw.java:49`, still 121 columns (counted in characters).
- **The trigger is re-armed.** Each item is done at the first task that touches its file, and a plan that touches one of those files carries the item into that task.

### FB11 a
"Cosa non c'è ancora" no longer says the costs in the cost row are still drawings. It now says that the cost row, the dark trough under the three preset rows, stays empty except for the station's replies, and that the painting costs arrive there with part 4b-2.

### E2 (`station/RepairMaterial.java`)
The class Javadoc now says that on a client connected to a dedicated server the client's field is not the server's material. It is either empty, and a first use would resolve it with the client's config, or it holds what the integrated server of a singleplayer world, opened earlier in the same session, left there. The conclusion, that the accessor wants the server, is unchanged.

### J4 (`client/StationLayout.java`)
- `MATERIALE` is now "acceso: il giocatore ha materiale o non paga".
- `MATERIALE_SPENTO` is now "spento: senza materiale o senza nulla da riparare".

These match `materialSprite` (ON and FREE draw the first, OFF and NONE the second).

### F1, the two test Javadocs
- **`gametest/StationActionGameTests.java`.** It now reads "Sul banco dei test della stazione ({@link GameTestKit.Bench}), con le posizioni di {@link StationMenuGameTests}, che non lo usa: ...".
- **`gametest/GameTestKit.java`.** It now gives the real users, counted with grep:
  - all the helpers: `StationActionGameTests`;
  - the bench, `withPieces`, `assertPress` and `modMessages`: `RepairGameTests`;
  - `withPieces` and `placedRecord`: `StationMenuGameTests`, which counts the mod's messages with its own list-returning `modMessages`;
  - `modMessages`: `RepairKitGameTests`.
- **The test count.** The `add(tests, "temaCaso", ...)` example line is untouched. The count rule (`^[[:space:]]*add\(tests,`) still gives 281.

### FA3 (`core/armor/Piece.java`)
- **The new Javadoc of `repairFraction`.** A fraction repair, rounded and capped, "senza il minimo di un punto". The mod no longer uses it: the station and the kit count with `{@code RepairRule}` (the kit with `{@code RepairRule.kitPoints}`) and give the points with `{@link #repair}` (design M4 §19.2, punto 1, e §19.4, scelta 7).
- **Unchanged:**
  - the method is not removed;
  - no import and no `{@link}` from `core/armor` to `core/station`.

### F2 (`station/StationMenu.java`)
The Javadoc of `broadcastChanges` now lists among what reaches the client within a tick "ogni cambio del materiale che il giocatore ha (il conto della vista, seconda mano compresa)".

### FA1 and FA2: design M4 §9, questions 15 and 16
Both are written in the form of items 11-14: a bold title, the part and section, "Intanto ...", "L'alternativa: ...".
- **15. The kit in the off hand on a placed frame, with the suit on and the main hand empty** (§19.4, scelta 12).
  - Intanto: the main hand wins and asks to enter. The entry is refused with its message: "You are already inside an exoframe", or the cell message if the frame has no charged cell, as `FrameEntry.enter` checks the cell first. The kit does nothing. With an item that does nothing on the frame in the main hand (a sword, a stick), the kit repairs the placed frame.
  - The alternative: with the suit on, the empty main hand leaves the click to the off-hand kit. That is one rule in `FrameInteractions` and one step in the kit's game test.
- **16. Two "All" buttons** (§5.16 and §19.7).
  - Intanto: "All" selects all pieces and "All: N" repairs to the maximum. The names are close since the mod became English-only (in Italian they were "Tutti" and "Tutto: N"), and the tooltips tell them apart.
  - The alternative: a different label for one of the two that fits its button ("All: N" is 59 pixels wide), with the 4b-2, which redoes the cost texts (§20).

## Commands and their output

**The four builds** (the plan's end-of-task command): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar`
- **First run:** `BUILD SUCCESSFUL in 45s`. All four `compileJava` and `test` tasks ran.
- **Second run**, after a last Javadoc-only touch to `Piece.java` made while the first was running: `BUILD SUCCESSFUL in 7s`.
  - The 1.20.1 variants recompiled.
  - The two 1.21.1 variants were already up to date with the final file.
  - `test` was up to date everywhere, since the bytecode is identical.

**JUnit**, counted with the plan's command:
```
1.20.1-forge 443
1.20.1-fabric 443
1.21.1-fabric 443
1.21.1-neoforge 443
```
failures + errors: 0 on each variant (test results written at 05:09 UTC in this session).

**Checks:**
```
$ bash tools/check_sources.sh            -> OK sources              (exit 0)
$ bash tools/check_jars.sh               -> OK jars                 (exit 0)
$ bash tools/check_data.sh               -> OK data                 (exit 0)
$ bash tools/check_art.sh                -> OK art                  (exit 0)
$ bash tools/client/arm_measure.sh --selftest -> OK arm_measure     (exit 0)
$ bash tools/client/client_shot.sh --selftest -> OK passi           (exit 0)
```

**Game tests:** `bash tools/run_gametests.sh` (real 2m53s, exit 0)
```
OK 1.20.1-forge: 281 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 281 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 281 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 281 test obbligatori passati, nessun avviso fuori elenco
```

**The m4b checks on the fix3 folders:** `M4B_SOLO_CONTROLLI=1 bash tools/client/m4b_shots.sh <v> .superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/fix3/<v>/m4b`. Each variant gives nine `ok` lines and exit 0, with the same values as before:
- `ripara` 496;
- `materiale` 864/48/1276;
- `seconda-mano` 927;
- `chiusura` 52;
- `tutto` 2016;
- `icona` 0;
- `kit-telaio` 125243 (forge), 125265 (1.20.1-fabric), 125266 (1.21.1-fabric), 125208 (neoforge), always in `960x398+0+0`;
- `kit-messaggio` 732;
- `kit-tuta` 2940, with the whole-shot sum equal to its parts (67487, 67412, 67409, 67505).

The final lines:
```
OK 1.20.1-forge: scatti in .../fix3/1.20.1-forge/m4b (esecuzione saltata, solo i controlli)
OK 1.20.1-fabric: scatti in .../fix3/1.20.1-fabric/m4b (esecuzione saltata, solo i controlli)
OK 1.21.1-fabric: scatti in .../fix3/1.21.1-fabric/m4b (esecuzione saltata, solo i controlli)
OK 1.21.1-neoforge: scatti in .../fix3/1.21.1-neoforge/m4b (esecuzione saltata, solo i controlli)
```

**Scripts:**
- `bash -n` is clean on `m4b_shots.sh`, `m4c_shots.sh` and `m3c_shots.sh`.
- `shellcheck -x -P SCRIPTDIR` (from `tools/client/`) is clean on `m4b_shots.sh` and `m3c_shots.sh`. On `m4c_shots.sh` it gives the one warning SC2034, `m5` unused at `:388`. That warning is identical on the HEAD copy, so it predates this wave and was left alone.

**`git diff --check`:** no output, exit 0.

**Names grep** (`docs/memoria/regole.md`, "Cosa non scrivere": the ROT13 pattern, decoded with `tr` as there), applied to the 62 added lines of the wave (`git diff -U0`, `+` lines): no output (grep exit 1).

**Other checks on the added lines:**
- no curly quotes or apostrophes;
- no line over 120 characters in `.java` or `.sh` (counted in characters, since the system awk, mawk, counts bytes);
- the only non-ASCII character in Java is "§", as in the neighbouring Javadoc;
- no "piano", "task", "revisione" or "ruling" in added code or script lines;
- the `add(tests,` count is still 281.

## Not applied, and notes for the coordinator
- **Nothing on the list was left out.**
- **Seen, outside the list, not changed:**
  - `tools/client/README.md:90` still says "(dal Task 14)" in the `m3c_shots.sh` paragraph. It is the README twin of the `m3c_shots.sh:11` comment fixed here, and it is a document, not a script comment.
  - The checklist's "8. Domande per il proprietario" lists questions 1, 2 and 14 only. Questions 15 and 16 are in design §9 but not in the checklist, and `docs/memoria/mappa.md` (the list of open questions) does not have them either. Both are the coordinator's call.
  - `m4c_shots.sh:388` has the SC2034 warning noted above, which predates this wave.
  - **Checklist line 37**, the bullet after the rewritten line 36, says "dentro la tuta il clic usa solo il kit, non l'oggetto dell'altra mano: uno scudo non si alza, un cibo non si mangia".
    - It is true with the kit in the main hand, which is the case of step 19.
    - Read alone, it could seem to contradict the new line 36. That line says a shield or food in the main hand takes the click when the kit is in the off hand.
    - A clause "con il kit nella mano principale" would remove the doubt. Not done: it is outside the list.
- **The new design §20 bullet is wider than FB10 c-d.** On top of FB10 c and d and §18's code item, it also carries:
  - the other §18 items for `m4d_shots.sh` and `arm_measure.sh` (selftest colours, header notes, `LUCI_RETRO_MIN`), whose trigger fired with the same change;
  - point B of `m4d-grafica.md`;
  - the `client_shot.sh:374` comment, part of the same "Dettagliata" item of §18;
  - the re-arm rule for plans ("un piano che tocca uno di quei file porta la voce nel task che lo tocca").

  All of it was checked open at HEAD. Trim it if you want only the reviewer's items.
- **Line citations.**
  - A grep of the live documents and `src/` for `<file>:<line>` citations of the files I edited finds two, both in the design: §15:677 cites `StationActionGameTests.java:714`, and §19.4:863 cites `StationLayout.java:306`.
  - Both already pointed elsewhere before this wave. Line 714 was `record` at the base commit; `record` has since moved into `GameTestKit` as `placedRecord`. StationLayout's lines did not move with J4, which replaced two lines with two.
  - Not touched.
