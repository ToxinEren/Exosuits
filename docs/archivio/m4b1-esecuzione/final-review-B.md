# Final review B: tools and documents of piece 4b-1 (dcbd1f4..957dc09)

**Scope:** tools/ (the shot scripts and their README, the checks, the generators touched), docs/ (compat.md, the
READMEs, the PC checklists in docs/test-in-gioco/ with the reference shots, design §19-§20) and README.md. I worked
from the package `final-review-B-dcbd1f4..957dc09.diff` and the checkout. docs/memoria, the plans, the
reconnaissance reports and the heavy exoframe's documents are out of scope. During the review HEAD moved to a6d7e46,
a memory commit that changes only `docs/memoria/LEGGIMI.md`, so the reviewed files are those of 957dc09.

**What I read:** the package; plan `docs/superpowers/plans/2026-12-04-m4b1-riparare.md` (Global Constraints, Review
Focus, Tasks 1-10, Decisions); design §17-§20, with a spot-check of the in-place corrections that §19.2 lists (§5.5,
§5.8, §5.19); the ledger `progress.md`; `docs/memoria/regole.md`; and the code each document describes
(StationScreen, StationLayout, StationRepairPanel, RepairKitItem, FrameInteractions, Payment, RepairMaterial,
ConfigFile, PieceCondition, PieceSlot, FrameSounds, ModItems, ModCreativeTabs, SuitRestrictions, FrameEntry,
en_us.json, gen_data.py and its data files, check_art.sh, check_jars.sh, log_allowlist.txt).

**How:** read-only, in several passes (scripts and their README; the new checklist step by step against the code;
the older checklists' head notes; compat.md, READMEs and §20). No Gradle, client, server or game-test run, no
generator run (they would write bytecode into tools/), no git command that changes state; `git status --short` is
empty at the end. What I ran:
- `M4B_SOLO_CONTROLLI=1 bash tools/client/m4b_shots.sh <v> task-7-shots/fix3/<v>/m4b` on the four variants;
- `M4A_SOLO_CONTROLLI=1 bash tools/client/m4a_shots.sh <v> task-7-shots/<v>/m4a` on the four variants;
- both scripts on the empty folder and on an unknown variant, and `shellcheck -x` on both;
- ImageMagick `compare -metric AE` of every reference PNG against the final run's shot, and a chunk listing;
- small read-only Python checks of quoted texts against `en_us.json`, the base game's `it_it.json` (Loom asset cache)
  and the `en_us.json` of both client jars;
- `javap` on the 1.21.1 Mojang-mapped jar for the label keys of the LAN and world-creation screens.

### Strengths

- **The shot checks hold on the final runs.** All nine `m4b_shots.sh` checks are ok on the four fix3 folders, with
  the exact values the header, the client README and §20 quote:
  - 496 yellow, 864 bright, 48 white, 1276, 927, 52, 2016, magenta 0;
  - 125208-125266 for `kit-telaio`, 732 for `kit-messaggio`, 2940 for `kit-tuta`;
  - the `kit-tuta` whole-shot sums equal their parts (67409-67505).
- **`m4a_shots.sh`'s nine checks are ok on the four variants** (`risposta` 1040/1484/0, with the 30-pixel height
  check that closes Task 1's B1).
- **The scripts exit as documented.** Both give exit 1 on an empty folder and exit 2 on an unknown variant, and both
  are shellcheck-clean. Every threshold follows the rule: half the measured value, rounded down to the ten.
- **The reference shots are the ones the final runs took.** All 24 reference PNGs are pixel-identical (AE 0) to the
  shots of those passing runs, and they carry only IHDR/IDAT/IEND. I opened 14 of them, and each matches what the
  checklist and the README say it shows:
  - all seven 1.21.1-neoforge 4b-1 shots;
  - five 1.20.1-forge 4b-1 shots: `rotto`, `riparato`, `kit-telaio`, `tuta-kit`, `risposta-lucchetto`;
  - two m4a shots: neoforge `smontato`, forge `stazione-colori-suoi`.
- **`m4b1-riparare.md` is careful and true to the code almost everywhere.**
  - Every mod text it quotes (about 70) matches `en_us.json`.
  - About fifty of the base game's Italian and English labels it quotes, spot-checked against the game's language
    files, all match. Among them are "Modalità", "Sì/No", "Italiano (Italia)", and "Allow Cheats" on 1.20.1 against
    "Allow Commands" on 1.21.1 (`selectWorld.allowCommands.new`, which `ShareToLanScreen` and
    `CreateWorldScreen$GameTab` use per javap).
  - The arithmetic of steps 5-11 and 23-24 is right against `RepairRule` and `PieceCondition`: 45- and 90-point
    units, "All: N" by excess, reached/below-max, 90/180 still Damaged, 135/180 Intact, the worst-piece order.
  - The places of the frame panel match `StationLayout.pieceSlots`. The tooltips match `StationRepairPanel`, the
    creative "none before free" rule holds, the sounds match `FrameSounds`, and the debug-command feedback matches
    `ExoframeCommand`.
- **The checklist follows ruling B3:** the shield, apple and bow clicks are at least 2 s apart, the held key runs
  with an empty off hand, the off-hand kit on the frame has a sword in the main hand, and the close double click is
  annotated, not expected.
- **The older checklists' notes are right.** The 204 head-note table rows in nine older checklists all match
  `en_us.json`. The debug words note now sits in its own note in all eight (D2), and the placeholders are
  `<state>`/`<primary>`/`<secondary>`.
- **compat.md describes the code exactly.**
  - The off-hand payment: `Payment.take` sends one inventory-slot packet (menu −2, slot 40) and then calls
    `setRemoteSlot(45)`.
  - `RepairMaterial`: `SERVER_STARTING`, the two WARN texts, the first-use fallback and the server-only access.
  - The kit's "Limiti noti" entries: the bed; the off hand on a placed frame, K3's wording included; the cooldown.
  - No Italian mod text is left in compat.md (C2, J3, J5).
- **README.md and tools/README.md hold up.**
  - The counts are right: 281 game tests, nine recipes, 21 data files per tree and 42 in all.
  - The indexes of `m4b_shots.sh` and of the checklist are there.
  - The config paragraph (E3) is right: Gson's text adapter reads a number or a boolean as text, so only that key
    falls back, while an array or an object fails the whole file.
  - The allowlist sentence (E1) is right: only one plain-count line exists.
- **Counts:** a static count gives 411 → 443 JUnit and 256 → 281 game tests, per class as the checklist says.
- **Owner's rules:** the range adds no model or vendor name and no personal data, and every new script comment cites
  the design.

### Issues

#### Critical (Must Fix)

None.

#### Important (Should Fix)

Both are documentation-only. Both fail the assignment's bar that the PC checklist be followable to the letter by an
assistant who cannot ask questions.

**FB1** `docs/test-in-gioco/m4b1-riparare.md:191`, step 21 (the ledger's deferred "lontano dai telai", raised here).
- **What is wrong.** Step 20 ends in front of the step-16 frame, within entity reach (about 3 blocks), facing it. Step
  21 says "clic destro sull'erba a due blocchi da te" and "Resta dove sei", with nothing about moving away.
  - Looking straight ahead, the grass two blocks out is at the frame's feet.
  - The frame's hitbox (0.8 × 2.97: `content/ModEntities.java:26`, `frame/SuitSize.java:31`) starts about 1.6 blocks
    out when its centre is 2 blocks away, so it takes a ray aimed at the grass two blocks ahead. The bed click then
    hits the frame, and no bed is placed.
  - Later the closing "guarda l'erba accanto al letto e clic destro" can land on the frame too. That repairs the
    placed frame ("Right arm: +45"-like) instead of the suit ("Helmet: +45").
- **Why it matters.** It is the same class as T1, which Task 8's reviewer graded Important: the tester gets stuck, or
  writes a false "non OK".
- **Fix.** Start the step with "Allontanati di almeno cinque blocchi dai telai, poi …".

**FB2** `m4b1-riparare.md:190`, step 20, the frame half (and the suit half, less exposed).
- **What is wrong.** The step says "tieni premuto il tasto destro sul suo corpo per circa tre secondi …, poi un doppio
  clic sul telaio (un kit solo)". While the key is held, uses come every 20-24 ticks. So at release the wait from the
  last use has between 0 and about a second left.
  - A double click made "il più veloce che puoi" right after release has a fair chance of landing entirely inside it.
  - `RepairKitItem.usePlaced` (`content/RepairKitItem.java:147-149`) then consumes both clicks and does nothing:
    zero kits, not one.
  - The suit half has "Annota …" in between, which usually lets the wait run out.
- **Why it matters.** The expected result depends on an untold timing, so a correct mod can produce a "non OK".
- **Fix.** "lascia il tasto e aspetta due secondi, poi un doppio clic", in both halves.

#### Minor (Nice to Have)

**FB3** `m4b1-riparare.md:36` (T3).
- **What is wrong.** Two claims in the off-hand line overstate the rule.
  - "dalla seconda mano: dentro la tuta sempre". Inside the suit the off-hand kit acts only when the main hand does
    not take the click first. A block in the main hand is placed on the grass, a shovel makes a path, a shield is
    raised, food is eaten, a bow is drawn (vanilla `Minecraft.startUseItem` tries the main hand first).
  - "con … la mano vuota nella principale vince la principale (… entra nel telaio)". With the suit on, the empty
    hand's entry is refused with "You are already inside an exoframe" (`frame/FrameInteractions.java:150-165`,
    `frame/FrameEntry.java:135`). The main hand still wins, but nothing enters.
- **Why it matters.** "Cosa c'è da vedere" is the reference for the tester and the owner. Trying a block or a shield
  in the main hand would be reported as a defect. No numbered step does that, hence Minor.
- **Fix.** Say the kit acts from the off hand inside the suit when the main hand is empty or holds an item with no use
  of its own (sword, stick). Say that with the suit on, the empty main hand gives "You are already inside an
  exoframe".

**FB4** `m4b1-riparare.md:92`, with `:120` and `:122` (T2).
- **What is wrong.** No cloud client ever showed the kit's tooltip or its place as the last item of the creative tab;
  the game tests only check that the text keys exist. Yet the "Il cloud non prova" list names only the recipe book
  and the stacks of 16 from step 3, and step 3 has none of the "Nel client del cloud … non è stato visto" marks that
  steps 8, 10, 11, 12 and 17-20 carry.
- **Fix.** Add "il suggerimento del kit e il suo posto nella scheda creativa (passo 3)" to that list.

**FB5** `m4b1-riparare.md:224` and `:231` (T4).
- **What is wrong.** The intro calls the bullets "le scelte di design M4 §19.4", but the last bullet (no plural,
  "Cost: 2 Iron Ingot") comes from §20.
- **Fix.** "§19.4 e §20".

**FB6** `docs/superpowers/specs/2026-11-19-m4-stazione-design.md:974` (§20, "Per la 4b-2").
- **What is wrong.** The sentence "Nella 4b-1 i testi restano come §5.16 e §19.4 li scrivono, e gli scatti di
  riferimento li mostrano" is false. No reference shot shows a repair tooltip ("Cost: …", "+P points, …"): every
  m4b-screenshot and m4a-screenshot shot has the pointer at the neutral point or an item on the cursor. The clause
  comes from ruling B16's premise.
- **Why it matters.** The 4b-2 planner who rebuilds the cost row and "its shots" would look for shots that do not
  exist.
- **Fix.** Drop the clause, or say that only the checklist's steps 7 and 9 show those tooltips.

**FB7** `tools/client/README.md:191` (N2).
- **What is wrong.** "Gli stessi scatti … sono i riferimenti della checklist della parte 4b-1" refers back to a list
  that includes `chiusa`, and `docs/test-in-gioco/m4b-screenshot/` has no `chiusa`.
- **Fix.** "Gli stessi scatti, salvo `chiusa`, …".

**FB8** `tools/client/m4b_shots.sh:132-136` and `tools/client/README.md:189` (L3), with `m4b_shots.sh:437`.
- **What is wrong.**
  - The header says "Con due eccezioni …: … e FRAME_RECT viene dalla differenza di kit-telaio della prima variante".
    But three other boxes were also measured on the first variant rather than taken from the code's layout:
    OFFHAND_RECT (`:200-203`), HAND_RECT (`:224-233`) and NUMBER_RECT (`:197-199`).
  - The README names OFFHAND_RECT and HAND_RECT in the sentence just before, and still says "Due eccezioni".
  - The `kit-telaio` verdict text says "il telaio piazzato cambia aspetto, e nient'altro", while FRAME_RECT is
    960x406 of a 960x540 shot. The README row at `:185` qualifies it, but the KO line does not.
- **Fix.**
  - List the exceptions as "kit-telaio 1,5 s dopo il clic; i riquadri misurati sulla prima variante (FRAME_RECT,
    OFFHAND_RECT, HAND_RECT, NUMBER_RECT)".
  - In the verdict text, say what is left outside: "… dentro FRAME_RECT (fuori restano solo le righe di sotto)".
  - Then re-run the SOLO checks on the fix3 folders.

**FB9** `tools/client/m4b_shots.sh:378` (L4).
- **What is wrong.** `m9` and `m10` are assigned at `:457-458` but are missing from the `local` list of `checks()`.
- **Why it matters little.** Nothing else reads them, and the script exits right after.

**FB10** Follow-ups the design tied to "the next change" of a file. This range changed those files, but did not do
the follow-ups or carry them into §20. This is a plan issue: §19.1 took only part of §18 (the m4a_shots fixes, the
m4a-stazione log rule, the tools/art phrase), while Tasks 9, 10 and 8 also edited the other files §17 and §18 name.
- **a. Script comments cite the plan and tasks**, against the owner's rule that comments cite the design.
  - `tools/client/m4c_shots.sh:16`, `:63` and `:160` cite "Decisione 6/10 del piano" and the 4c plan's table. §17
    says to fix this "al prossimo cambio di quello script", and c22f660 and c3e1531 changed the script.
  - `tools/client/m3c_shots.sh:11` and `:28` cite "Task 14" and "Task 23", and c3e1531 changed that script too.
- **b. Two checklists keep the old log rule.** `docs/test-in-gioco/m4c-hud.md:192` and `m4a1-banco.md:202` still ask
  only for ERROR/WARN lines "che nomina il mod (`redstone_exoframes`)".
  - §18 explains that on the PC the Fabric log has neither the logger name nor the mod id. So on the two Fabric
    variants a run of m4c-hud.md misses the mod's own lines.
  - The trigger "alla prossima modifica delle checklist di prima" fired: both files were edited in this range.
  - m4c-hud.md still awaits its PC run.
- **c. "Dettagliata" for the Fancy option** is still in `m3a-vedere-il-telaio.md:63` and `:89` and in
  `m3b-entrare-e-uscire.md:91`. The Italian game says "Sofisticata" (checked in the base game's `it_it.json`). The
  §18 trigger was "al primo task che tocca quei file".
- **d. `tools/client/m4d_shots.sh` keeps its §18 items.** I read its variant handling (`:94-110`) and its SOLO branch
  (`:178-200`):
  - an inherited `EXO_SHOT_MAIN_HAND` still passes, since there is no `unset`;
  - an unknown variant is not checked up front: it reaches `client_shot.sh` and ends in exit 1 rather than 2;
  - in SOLO mode neither the variant nor a non-empty `log-check.txt` is checked, and the final line is the plain
    "OK".
  - `m4d-grafica.md:203-207` still sends the "una mod alla volta" redo through step 15's `/fill … hollow` again.
  - Both files were changed in this range, and §18 tied these items to the next change.
- **Fix.** Before the merge, do a and b: a few comment lines, and the log bullet of `m4a-stazione.md:74` copied into
  the two notes. Add one §20 bullet that lists c, d and §18's code item as still open, with their triggers re-armed.

**FB11** Nits, which can wait.
- **a.** `m4b1-riparare.md:44` says "… e i costi nella riga dei costi sono disegni fermi". The cost row has no
  drawings: it is an empty trough that now carries the replies.
- **b.** The `m4a_shots.sh` header and "Quanto dura" (`tools/client/README.md:287`) give the m4a durations as
  175-201 s (Task 1's runs, with compilation), while §20 (`design:967`) gives 150-170 s (the final runs).
- **c.** compat.md never names `RepairGameTests.viewCountsTheMaterialWithTheOffhand`, the test of the view's material
  count with the off hand (Task 3's reviewer noted it). Of the 10 `RepairKitGameTests` it names only
  `kitInCreativeIsNotUsedUp`.
- **d.** `tools/client/README.md:157` names the select-all button "Tutti" ("Tutti" nel punto (276, 260)), and `:173`
  does the same, while the screen shows "All" and the same paragraph says "Repair" and "All: 0". This is Task 9's
  observation 3, which ruling B13 routed here.

### Deferred minors triage

Each ledger item of my area, as it stands at 957dc09, including the Task 9 observations that ruling B13 routed to
this review.

| Item | State at 957dc09 | Triage and reason |
|---|---|---|
| Task 1 A1 = B3 (README "otto controlli", m4a-stazione texts and header pointer) | done: "nove controlli"; m4a-stazione head note; m4b1-riparare.md exists | closed |
| Task 1 B1 (`risposta` blind to the second line) | done: `REPLY_HEIGHT_MIN` 30, measured 32/34 | closed |
| Task 9 C2 (compat.md Italian texts) | done: no Italian mod text left | closed |
| Task 9 placeholders `<stato>`… | done in m3a, m4c, m4d | closed |
| Task 9 / B13 observation 3 (docs and tool READMEs quoting Italian design names for on-screen texts) | compat.md is clean; `tools/client/README.md:157` and `:173` still say "Tutti" for "All" (FB11 d). docs/arte/README.md:153's "Ripara" describes a 27/11 preview image, which is right | can wait: an internal tool README, and the button is pinned by its point; fold into the wave if convenient |
| Task 9 / B13 observation 6 (recipe-book search with English words never tried in a real client) | m4b1-riparare.md:120 marks it untried; the older notes (`m4a-stazione.md:15`, `m4a1-banco.md:23`, "scrivi `station`") state it without a mark | can wait: the claim is very likely true, since vanilla's search matches the item's displayed name and its id, and the tester reports what happens either way |
| Task 10 D2 (older-jars words in their own note) | done in all eight checklists | closed |
| Task 2 E1 (tools/README "tutti esatti") | done, and true: one plain-count line | closed |
| Task 2 E3 (README text-key rule) | done, and true to Gson's behaviour | closed |
| Task 2 E4 (`SERVER_STARTED`) | recorded in §20 | can wait: a design decision for the next part that touches `RepairMaterial`, not a defect |
| Task 5 J3, J5 (compat.md :279, :261) | done | closed |
| Task 5 J6 (creative tooltip, 999+) | recorded in §20 | can wait: the choice is recorded |
| Task 5 J7 (m4a header, README, m4a-screenshot/) | done: header, README:173, ten PNGs redone and identical to the final runs | closed |
| Task 6 K3 (compat.md weapon wording) | done | closed |
| Rulings B3, B4, B6, B12, B15, B16 (doc parts) | done; B16's §20 text has a false clause (FB6) | closed, except FB6 |
| Ruling B5 (m4b's exceptions in the header) | done, but stale since fix rounds 1-2 | see L3 |
| Task 7 L3 (header and README "two exceptions"; "e nient'altro") | open (FB8) | fix before merge: the header says something untrue, and it is two sentences |
| Task 7 L4 (`m9`, `m10` not local) | open (FB9) | can wait: no effect, fold into the next touch |
| Task 7 N2 (README:191 "chiusa") | open (FB7) | fix before merge: a false statement, one word |
| Task 7 N3 (off-hand record after a five-action swap) | code behaviour | reviewer A's area; if it waits, add a "Limiti noti" line to compat.md |
| Task 8 T2 (tooltip and creative tab not marked) | open (FB4) | fix before merge: the checklist's own convention, one phrase |
| Task 8 T3 (off-hand rule overstated) | open (FB3) | fix before merge: invites false defect reports |
| Task 8 T4 ("§19.4" for a §20 item) | open (FB5) | fix before merge: wrong reference, trivial |
| Task 8 re-review: step 21 "lontano dai telai" | open, raised to Important (FB1) | fix before merge: a likely false report or a stuck tester, one phrase |

### Declined to judge

- N3, Task 9's observation 4 (layout tests sized on Italian widths) and every code-area deferred minor (A2, B6, E2,
  F1, F2, H1, H2, J1, J2, J4, K1, K2, C3): reviewer A's area.
- The PC assistant's personal name in the first line of five older checklists (m1-setup, m2b-compat, m3a, m3b, m3c),
  since 20/11, and the third-party names in docs/arte/README.md:7 and design :33: they predate the range, and the
  range did not touch those lines (see Recommendations).
- docs/memoria, the plans, the reconnaissance reports, the heavy exoframe's documents: excluded by the assignment.
- The build, data, art and jar checks were not re-run: Gradle is excluded, and the generators would write bytecode
  into tools/. I relied on the ledger's evidence for `OK art`, `OK data` and `OK jars`.
- E4 and the 4b-2 plural form: design decisions that §20 defers, not defects.
- FRAME_RECT covering three quarters of the shot: the coordinator accepted it (Task 7 concern 2), and §20 records it
  with the remedy.
- The 1.20.1 Italian labels: the 1.20.1 and 1.21.1 asset indexes point to the same `it_it.json` object, so I could
  not check them against an older translation.
- The in-place corrections that §19.2 lists: I spot-checked three (§5.5, §5.8, §5.19), not all eight.

### Recommendations

1. **One short documentation-only wave before the merge.**
   - It covers FB1 and FB2, then FB3-FB8, FB10 a-b and FB11 a.
   - Only FB8 touches a script, and only its texts. Re-run `M4B_SOLO_CONTROLLI=1` on the fix3 folders afterwards; it
     reads images only.
2. **§20 gets one bullet for FB10 c-d** (and §18's code item), so that the spent triggers do not hide the open items.
3. **The PC assistant's name in the five older checklists** should read "l'assistente sul PC", as the owner's rule
   for documents asks. It predates the range; it is a one-word change per file, now or at the next touch.
4. **For the plan template.**
   - A dispatch that touches a file named by an earlier "Riporti" trigger carries that trigger (FB10).
   - A ruling that cites reference shots gets its premise checked against the shots (FB6).
   - A checklist step whose expected count depends on the kit's wait says how long to wait first (FB2).

### Assessment

**Ready to merge?** With fixes

**Reasoning:** The tools and documents are true to the code and to the final runs: every check re-verified, the
reference shots identical to the runs, the quoted texts matched to the language files. Two checklist steps (FB1,
FB2) can produce a false "non OK" for a tester who cannot ask; they and the deferred documentation items (FB3-FB8,
FB10 a-b) are a short documentation-only wave before the merge.
