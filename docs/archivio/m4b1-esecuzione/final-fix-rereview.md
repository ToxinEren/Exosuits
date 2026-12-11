# Re-review of the final fix wave of piece 4b-1 (a6d7e46..33fdcaf)

**Scope.** The items of `final-fix-wave.md` (1-6), as `final-review-A.md` and `final-review-B.md` define them, and the fix diff only. Paths without a folder are `docs/test-in-gioco/m4b1-riparare.md` (the checklist) and `docs/superpowers/specs/2026-11-19-m4-stazione-design.md` (the design); Java paths are under `src/main/java/com/toxineren/exoframes/`.

**How.** Read-only. The diff file is identical to `git diff -U5 a6d7e46 33fdcaf`: 14 files, commits 6c77783 and 33fdcaf, both with an SSH signature header; the working tree is clean. What I ran:
- `M4B_SOLO_CONTROLLI=1 bash tools/client/m4b_shots.sh <v> <fix3 folder>` on the four variants;
- `bash -n` and `shellcheck -x` on the three touched scripts;
- `javap -c` of `Minecraft.startUseItem`, `Item.use` and `InteractionResult.consumesAction` on the cached 1.20.1 and 1.21.1 merged jars;
- `git diff --check`, and the names grep of `docs/memoria/regole.md` on the 62 added lines;
- greps of the code, the tests and en_us.json for each claim;
- a look at all 24 reference shots of `m4a-screenshot/` and `m4b-screenshot/`.

No Gradle, client or server run.

### Finding Verdicts

- **FB1: ADDRESSED.**
  - Step 21 (`:191`) now starts "Allontanati di almeno cinque blocchi dai telai, poi `/give @s minecraft:red_bed` …".
  - The frames near the tester are step 16's and step 17's, three blocks apart. The station's frame is at least five blocks away by the rule at `:169`.
  - At five blocks every frame lies beyond the bed and beyond the grass beside it. The bed click and the closing kit click therefore hit the block before any entity.
- **FB2: ADDRESSED.**
  - Both halves of step 20 (`:190`) now release the key and wait two seconds before the double click:
    - the suit half: "Poi lascia il tasto e aspetta due secondi (…), e fai un doppio clic …";
    - the frame half: "poi lascia il tasto, aspetta due secondi e fai un doppio clic sul telaio (un kit solo)".
  - The wait is `COOLDOWN_TICKS` = 20 (`content/RepairKitItem.java:79`). The kit checks it itself on a placed frame (`:147-149`); inside the suit the base game checks it before `use`. After two seconds the first click repairs, the second falls in the new wait, and one kit is spent.
  - Each count still has damage to repair:
    - the suit, after step 19's seven repairs and the held key, still has pieces below the maximum;
    - the step-16 frame still has both legs at 0 when step 20 starts.
- **FB3: ADDRESSED** (line 36 itself; for line 37 see New Breakage 1).
  - **Inside the suit.** `:36` says the off-hand kit acts when the main hand is empty or holds an item that does nothing with that click (sword, stick); an item that acts by itself takes the click (a block is placed, a shield is raised, food is eaten if hungry). The base game's order says the same, by javap on both versions:
    - `Minecraft.startUseItem` loops over `InteractionHand.values()`, main hand first, and goes to the next hand only when the result does not consume;
    - `Item.use` gives food `consume` when the player can eat, and `fail` otherwise;
    - `InteractionResult.consumesAction` is false for `FAIL`, so food on a full player leaves the click to the kit.
  - **Nothing in the mod changes that order.** The suit's only click restriction is the bed (`frame/SuitRestrictions.java:34-42`).
  - **On a placed frame**, with the suit on and the main hand empty, the action is `ENTER` (`frame/FrameInteractions.java:150-165`). `FrameEntry.enter` checks the lock, then the cell, then `ALREADY_INSIDE` (`frame/FrameEntry.java:125-137`), and writes to the action bar (`FrameInteractions.java:292-294`). The quoted text, "You are already inside an exoframe", is `en_us.json:39`.
  - **Every frame of the checklist** comes from `debug wear` or `debug place`, which give a charged cell (`frame/DebugWear.java:96`).
- **FB4: ADDRESSED.** `:92` adds "il suggerimento del kit e il suo posto nella scheda creativa (passo 3)".
- **FB5: ADDRESSED.** `:224` says "§19.4 e §20"; the last bullet (`:231`) comes from §20 (design `:976`).
- **FB6: ADDRESSED.**
  - The false clause is gone (design `:976`).
  - "Nessuno scatto di riferimento mostra un suggerimento della riparazione" is true. I looked at all 24 reference shots, the ten of `m4a-screenshot/` and the fourteen of `m4b-screenshot/`. No repair tooltip shows in any of them: in the station shots the pointer is never on a repair widget, and `kit-telaio` and `tuta-kit` are views of the world.
  - See nit 2 for "ai passi 7-9".
- **FB7: ADDRESSED.**
  - `tools/client/README.md:191` reads "…, salvo `chiusa`, …".
  - `m4b-screenshot/` holds exactly `rotto`, `riparato`, `tutto`, `kit-telaio`, `tuta-kit`, `risposta` and `risposta-lucchetto` per variant.
- **FB8: ADDRESSED.**
  - **The header and the README.** `tools/client/m4b_shots.sh:132-138` and `tools/client/README.md:189` name the four measured rectangles, and each description matches the script's own comment:
    - `NUMBER_RECT` (`:199-201`): from the "1" of `rotto`, measured on the four variants;
    - `OFFHAND_RECT` (`:202-205`): the first variant's difference box, not enlarged;
    - `FRAME_RECT` (`:210-215`) and `HAND_RECT` (`:226-235`): enlarged by 8 px per side, clipped to the shot.
  - **The KO text** (`:438-441`) now says what stays outside the frame box. With the script's values it renders "… (atteso pixel >= 62600 dentro 960x406+0+0 (fuori restano solo le righe di sotto, con la barra degli oggetti e la parte bassa del messaggio e del kit in mano): il telaio piazzato cambia aspetto, e li' sotto nulla)".
  - **What did not change.** `want` is in the `local` list (`:380`), and no condition, rectangle or threshold changed: the only non-comment script lines in the diff are this text.
  - **The SOLO re-run.** Nine `ok` lines and exit 0 on each fix3 folder, with the values the fixer reported:
    - `kit-telaio` 125243 / 125265 / 125266 / 125208, always in `960x398+0+0`;
    - `kit-tuta` 67487 / 67412 / 67409 / 67505.
  - **The tools.** `bash -n` and `shellcheck` are clean on this script.
- **FB10 a: ADDRESSED.** Only comment lines changed in the two scripts.
  - **`tools/client/m4c_shots.sh`:**
    - `:15-16` gives the reason itself; it is `client/HudKeys.java`'s own rule ("con o senza la tuta addosso, perche' la preferenza e' del giocatore", `:19-20`);
    - `:62-63` cites design §5.14, which says the client writes the file at each H or vignette change and reads it once at start;
    - `:160` cites §5.12 "Dove" and "Elementi", both of which exist.
  - **`tools/client/m3c_shots.sh`:**
    - `:11-12` cites design M3 §2, objective 4, "velocità −15 %" (`frame.baseSpeedPenalty` 0.15, `core/config/ExoframesConfig.java:110`);
    - `:28` drops "(le soglie del Task 23)".
  - **What is left.** No plan or task citation is left in m3c. In m4c the only "task" left is `:132` (see Out-of-Scope).
- **FB10 b: ADDRESSED.** The notes are `docs/test-in-gioco/m4a1-banco.md:61` and `docs/test-in-gioco/m4c-hud.md:44`, the bullet of `m4a-stazione.md:74` adapted. Their claims hold:
  - m4a1-banco has one session, closed at step 20 (`:193`);
  - in m4c-hud, "Esci dal gioco" appears exactly at steps 12, 13, 14 and 24 (`:160-162`, `:183`);
  - step 13 asks to report the `Client preferences file …` line, which is logged at WARN (`client/ClientPrefs.java:35-37`); an unknown key logs nothing, so step 14 adds no expected line;
  - step 17's `Suit rendering failed` is an ERROR, logged once until the renderers reload (`client/SuitDraw.java:85-90`);
  - both "Cosa riportare" bullets name "il mod, GeckoLib o un mixin" (`m4a1-banco.md:204`, `m4c-hud.md:194`), as the notes' "al posto della voce …" says.
- **FB10 c-d: ADDRESSED.** It is one bullet, design `:977-981`, and every claim is true at HEAD:
  - **Done in 4b-1.** `m4c_shots.sh`'s §17 lines are fixed, and the log rule is in the head notes of m4a-stazione, m4a1-banco and m4c-hud, the three files §18 names.
  - **`m4d_shots.sh`** has no `unset EXO_SHOT_MAIN_HAND` (`:94-99`). It does not check the variant up front, and its SOLO branch checks neither the variant nor `log-check.txt` and ends with a plain `OK` (`:180-200`, `:296`). The README row (`tools/client/README.md:273`) names m4a and m4b only.
  - **`arm_measure.sh`'s selftest** lacks the three colours.
  - **The `m4d_shots.sh` header** still lacks the day, `ossa` and `LUCI_RETRO_MIN` notes.
  - **`m4d-grafica.md`**: point B (`:88-89`) and step 15 (`:203-207`) are unchanged.
  - **"Dettagliata"** is at m3a `:63`, `:89`, m3b `:91` and `client_shot.sh:374`.
  - **`SuitDraw.java:49`** is 121 characters.
  - **The parenthetical** "(solo le parole del comando di debug e le note in testa alle checklist)" matches a word diff of dcbd1f4..33fdcaf on `m4d_shots.sh`, `m4d-grafica.md`, m3a and m3b. `client_shot.sh`, `arm_measure.sh` and `SuitDraw.java` were not changed, and "anche dove" covers them.
  - **The extras beyond FB10 c-d** are the other §18 items of the same two scripts, point B and the client_shot comment, plus the re-arm rule. Their triggers were spent by the same 4b-1 changes, so they serve FB10's purpose. The triggers left in §17 and §18 did not fire:
    - the station generator's seam: in `tools/art` 4b-1 changed only `gui.py`, not `bench.py`;
    - `findInRepository`: it still has two users, `GuiMapTest` and `SuitScaleTest`;
    - the visor thread: 4b-1 changed no suit model.
- **FB11 a: ADDRESSED.** `:44`: the cost row, "la vaschetta scura sotto quelle tre righe", "resta vuota salvo le risposte della stazione". This matches the shots and §9 question 14.
- **E2: ADDRESSED.** `station/RepairMaterial.java:26-30`. `resolved` (`:40`) is a static set by `SERVER_STARTING` on both sides (`:51`) and never cleared, so a field left by an earlier singleplayer world is possible.
- **J4: ADDRESSED.** `client/StationLayout.java:267` and `:269` match `materialSprite` (`:541-546`: ON and FREE draw `MATERIALE`, OFF and NONE draw `MATERIALE_SPENTO`) and `NONE`'s own Javadoc, "Nulla da riparare nella scelta" (`:369`).
- **F1, StationActionGameTests: ADDRESSED.** `gametest/StationActionGameTests.java:55-57`. `Bench.MAIN`, `STAND` and `OTHER_STAND` (`gametest/GameTestKit.java:1043`, `:1046`, `:1049`) equal the constants of `StationMenuGameTests` (`:81-87`), which never names `Bench`.
- **F1, GameTestKit: ADDRESSED.** `gametest/GameTestKit.java:94-99`. A grep of the 15 test classes gives:
  - StationActionGameTests uses all five helpers;
  - RepairGameTests uses `Bench`, `withPieces`, `assertPress` and `modMessages`;
  - StationMenuGameTests uses `withPieces` and `placedRecord`, with its own `List`-returning `modMessages` (`:1088`);
  - RepairKitGameTests uses only `modMessages`;
  - no other class uses any of them.

  The count rule still gives 281.
- **FA3: ADDRESSED.** `core/armor/Piece.java:92-97`. The Javadoc matches the code:
  - `Math.round`, the cap at the maximum, and no one-point minimum;
  - no production caller (only `test/.../PieceConditionTest.java:39`);
  - the station does use `RepairRule` and `Piece.repair` (`station/StationActions.java:186-189`).

  It cites design §19.2 point 1 and §19.4 choice 7 (`:806`, `:866`), which treat exactly this.
- **F2: ADDRESSED.** `station/StationMenu.java:389-392`. `viewFor` always carries `Payment.count`, off hand included (`:223`), so a count change changes the view.
- **FA1, question 15: ADDRESSED.** Design `:532` has the form of items 11-14: a title, the part and §19.4 choice 12, "Intanto", and a one-line "L'alternativa".
  - The "Intanto" is today's behaviour: the main hand's `ENTER` wins; the refusal is "You are already inside an exoframe", or the cell message first, as `FrameEntry.java:129-137` orders them; a sword or a stick in the main hand lets the kit repair.
  - The alternative is FA1's own fix.
- **FA2, question 16: ADDRESSED.** Design `:533`. "All" is right of the cell (`StationLayout` `CELL` 19-39, `ALL_BUTTON` 41-71). "All: N" is right of "Repair" (`REPAIR` 102-146, `REPAIR_ALL` 148-207, 59 px). "Tutti" and "Tutto: N" are §5.16's Italian names. The alternative goes with 4b-2.

**The other checks of the assignment.**
- **Nothing outside the list.** Each of the 14 files traces to an id:
  - design: FB6, FB10 c-d, questions 15 and 16;
  - `m4b1-riparare.md`: FB1-FB5, FB11 a;
  - `m4a1-banco.md` and `m4c-hud.md`: FB10 b, a 2-line head note each and nothing else;
  - `m3c_shots.sh` and `m4c_shots.sh`: FB10 a;
  - `m4b_shots.sh`: FB8;
  - the client README: FB7 (`:191`) and FB8 (`:189`);
  - the six Java files: E2, J4, F1 (two), FA3, F2.
- **Left as ruled.** K1, K2, E4, N3, FB11 b-d and the older checklists' first lines are untouched. FB9 is untouched too: `m9` and `m10` are still missing from `:380`.
- **Javadoc.** The Java changes are Javadoc-only: no non-comment Java line is in the diff. Every apostrophe is ASCII; the only non-ASCII character added to Java is "§". The only new citation is the design's (Piece), and no added code or script line says "piano", "task", "revisione" or "ruling".
- **The mod's texts.** Every mod text in the changed checklist lines, notes and §9 items is `en_us.json`'s: "You are already inside an exoframe", "All", "All: N", "Repair", "Leave the exoframe first", "Helmet: +45". The quoted log lines are the code's: `Client preferences file`, `Suit rendering failed`.
- **The repository's own checks.** `git diff --check` is clean, and the names grep prints nothing on the added lines.

### New Breakage in the Fix Diff

1. **Minor: `m4b1-riparare.md:36-37` now contradict each other for a reader who cannot ask.**
   - **What changed.** The rewritten `:36` says, for the kit in the off hand inside the suit, that an item that acts by itself in the main hand takes the click: "uno scudo si alza, un cibo si mangia se hai fame". `:37`, unchanged, says right after: "dentro la tuta il clic usa solo il kit, non l'oggetto dell'altra mano: uno scudo non si alza, un cibo non si mangia". With the kit in the off hand, "l'altra mano" is the main hand, so the same click is described both ways.
   - **Why it reads as a contradiction.** `:37` is true only with the kit in the main hand: the client's `use` succeeds inside the suit (`content/RepairKitItem.java:97-99`), and the loop stops there. Before the fix the two lines agreed, both overstated; now only `:37` is.
   - **Why it is Minor.** No numbered step reaches the case. Step 18 uses an empty main hand inside the suit, and step 19 keeps the kit in the main hand. So the steps produce no false "non OK", but the reference section does.
   - **Fix before merge.** This is the triage reviewer B gave T3, the same class of defect: reference text that invites a false defect report, which no numbered step reaches. Start `:37` with "con il kit nella mano principale,". The fixer proposed this himself and left it as outside his list.
2. **Nit: design `:976`, "questi testi li guarda solo la checklist della 4b-1, ai passi 7-9".**
   - It is exact for a count of 2 or more before the item name: "+135 points, 3 …", "+180 points, 4 …", "Cost: 2 …", "Cost: 5 …". That is the paragraph's plural problem.
   - But the same paragraph hands 4b-2 "la forma di un numero davanti al nome di un oggetto" for every count. Count-1 forms are also checked at steps 5, 6 and 9 ("You need: 1 …") and at step 23.
   - "ai passi 5-9 e 23", or "(con 2 o più) ai passi 7-9", would spare the 4b-2 planner a miss. Not blocking.

### Out-of-Scope Observations

- **Plural steps.** `m4b1-riparare.md:231` gives the plural's steps as "(passi 7 e 9)"; step 8 also shows "+180 points, 4 Lingotto di ferro". §20 now says 7-9.
- **Questions 15 and 16.** The checklist's owner questions (`:216-222`) are still 1, 2 and 14. Questions 15 and 16 exist only in design §9, and `docs/memoria/mappa.md:17` still says "§9 domande (1-13 …)". Whether the owner should meet them at the PC run is the coordinator's call.
- **Same class as FB10 a, not on its list.**
  - `tools/client/README.md:90` keeps "(dal Task 14)", the twin of the m3c comment fixed here.
  - `tools/client/m4c_shots.sh:132` says "nei task di prima della parte 4c": a time reference, not a citation.
- **The bench's users in the design.** Design §19.4 choice 15 (`:874`) still says "il banco serve a tre classi". `Bench` has two users (StationActionGameTests, RepairGameTests), the point F1 corrected in the Javadoc.
- **Stale line citations in the design.** `:871` cites `FrameInteractions.java:114-129` for `action()`, which is at `:137-147` today. This is beside the two the fixer listed (`:677`, `:863`).
- **Twins of line 37.** Design §19.4 choice 12 (`:871`, "Dentro la tuta il kit funziona dalle due mani") and `content/RepairKitItem.java:41-45` state the off-hand rule inside the suit without the main-hand-first caveat that FB3 added to the checklist. They are twins of line 37, as the README's "(dal Task 14)" is of the m3c comment.
- **An old warning.** `m4c_shots.sh:388` gives SC2034 (`m5` unused). The same warning is on a6d7e46, so it predates the wave.

### Verdict

Every id of the wave is ADDRESSED. The new texts are true to the code, the tools, `en_us.json` and the reference shots, and the four SOLO runs give nine `ok` each. The wave changed nothing outside its list, and the Java changes are Javadoc-only.

The fix diff brings one Minor inconsistency and one nit:
- **The Minor one** is checklist lines 36-37. It is triaged like T3: fix before merge, although no numbered step reaches the case.
- **The nit** is §20's "ai passi 7-9", which can wait.

**Ready to fast-forward:** with one fix, the clause "con il kit nella mano principale," at the start of `m4b1-riparare.md:37`.
