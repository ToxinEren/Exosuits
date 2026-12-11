# Task 1 report: the station's replies drawn in its own screen (gate in the real client)

Status: DONE (gate passed on the four variants). Branch m4-stazione, BASE 5420a4e. Commits: d12ac68 and the
follow-up 7364a08 (see the end of this file).

## What I implemented

Server and common code
- `core/station/StationView`: `MAX_TEXT` = 100, `MAX_ARGS` = 2, `fits(String)` (non null, <= 100 chars, each 0x20..0x7E),
  `record ReplyArg(String text, boolean translatable)` with `plain`/`translatable`, `record Reply(int serial, String key,
  List<ReplyArg> args)` (serial >= 1, key non-empty and `fits`, <= 2 args copied with `List.copyOf`); the record gains the
  last component `Optional<Reply> reply`; the nine-argument constructor stays and gives an empty reply; `of(...)` gives an
  empty reply; `withReply(Optional<Reply>)`; `withSelection` copies the reply. Javadoc updated.
- `station/StationViewCodec`: after the selection byte, `writeBoolean` of the reply and, if present, `writeVarInt(serial)`,
  `writeUtf(key, MAX_TEXT)`, `writeByte(args.size())`, per argument `writeBoolean(translatable)` + `writeUtf(text,
  MAX_TEXT)`; read with `readUtf(MAX_TEXT)` and the record constructors. Javadoc: format item and the largest view, 500
  bytes (188 + 1 + 5 + 101 + 1 + 2 x 102).
- `station/StationMenu`: fields `reply` (Optional) and `replySerial`; `public Optional<StationView.Reply> reply()`;
  package-private `reply(String, ReplyArg...)` (serial + 1, first is 1); `viewFor(player, frame, selection, reply)`, the
  opening with `Optional.empty()`, `sendViewIfChanged` with the menu's reply. Javadoc.
- `station/StationActions`: no `ExoframeCommand` import, no `Component`; `outcome(menu, result)` maps `SLOT_TAKEN` to
  `REFUSED` with `menu.reply(FrameInteractions.SLOT_TAKEN)`; `FAILED` sets `menu.reply(StationTexts.FAILED)` instead of
  `displayClientMessage`; `toggleLock(menu, ...)` sets `UNLOCK_DONE`/`LOCK_DONE`. Class and `press` Javadoc list the replies.
- `station/StationTexts`: `UNLOCK_DONE`, `LOCK_DONE` (in `KEYS`); class and `FAILED` Javadoc updated.
- `frame/FrameFitting`: `Result.SLOT_TAKEN` (new), `REFUSED` Javadoc without "o occupato"; `mountPiece` returns
  `SLOT_TAKEN` without `tell`; class Javadoc and `@param frame` of the four public methods: "letto dal registro nella stessa
  chiamata (design M4 §15)" (the §15 lines 25/66/134/157 are the guards: the sentence went in the class Javadoc and on
  `frame` of `mountPiece`, `insertCell`, `unmountPiece`, `removeCell`, per ruling B10).
- `frame/FrameInteractions`: `result(ServerPlayer, FrameFitting.Result)` is an exhaustive switch (`SLOT_TAKEN`: `tell`
  then `CONSUME`), the four call sites pass the player; `SLOT_TAKEN` and `mountPiece` Javadoc.
- Lang files (same place and order, after `station.failed`): `station.failed` new text, `station.unlock.done`,
  `station.lock.done` (texts of "Testi").

Client
- `client/StationLayout`: `COST_ROW` = Rect(177,205,307,224); `REPLY_X` 179, `REPLY_WIDTH` 127, `REPLY_TOP_ONE` 210,
  `REPLY_TOP_TWO` 206, `REPLY_LINE_STEP` 9, `REPLY_TICKS` 60; `replyLines(String, ToIntFunction<String>)` (word wrap,
  character break of a too-wide word, more than two lines -> second line loses chars from the end until it fits with
  "...", empty text -> no lines; plan Decision 7, literally); `static final class ReplyClock` with
  `ReplyClock(int openingSerial)`, `see`, `tick`, `clear`, `showing`.
- `client/StationScreen`: `private final StationLayout.ReplyClock replyClock` built in the constructor from the opening
  view's serial (0 without), not touched by `init()`; `containerTick()` -> `see(serial of menu.view())` then `tick()`;
  `send` calls `clear()` only when the number is really sent; `renderLabels` draws the reply when `showing()` and the view
  has one: `Component.translatable(key, args)` (translatable arg -> `Component.translatable`, plain -> `literal`),
  `getString()`, `replyLines(text, font::width)`, one line at y 210 or two at 206/215, x 179, `StationLayout.TEXT`, no
  shadow. Class Javadoc: the reply in the cost row.

Tests (JUnit +7, game tests +1)
- `StationViewTest`: `replyCarriesItsSerialKeyAndArguments`, `replyRejectsTextsOverTheCapOrNotAscii`,
  `withSelectionKeepsTheReply`.
- `StationViewCodecTest`: `fullView()` with a reply of both argument kinds; `largest` with the longest reply
  (`Integer.MAX_VALUE`, key and two args of 100 chars); `roundTripsAReplyOfBothArgumentKinds`;
  `replyTextsShareOneCapForWriterAndReader` (94-char id -> 100-char `block.` key round-trips; a forged 101-char key
  written without cap makes `read` throw `DecoderException`, i.e. the reader's cap, not the record constructor).
- `StationLayoutTest`: `RESERVED_4B` as in "Disposizione" (preset label + three rows instead of the preset panel);
  `table()` and the `blocks` no-overlap map take `COST_ROW`; `"260x38+518+448"`; `replyWrapsInTwoLinesClosedWithDots`
  (6 px per char; also a premise that one and two lines sit inside `COST_ROW`); `replyShowsForSixtyTicksFromANewSerial`.
- `GuiMapTest`: `riga.costi` from `BACKGROUND_ONLY` to `matched()` with `COST_ROW`; the list's Javadoc says so.
- `StationActionGameTests`: the five action-bar assertions of §19.3 rewritten (slot taken: 0 messages + reply 1;
  failed: 0 messages + replies 1, 2 and the new third step at tick 2, the lock with the write refused -> `FAILED`, reply 3,
  frame still locked, no sound; owner lock: replies `UNLOCK_DONE` 1 and `LOCK_DONE` 2, no command/station message on the
  bar, `viewsSent()` still 2; others: B's reply empty, no message). New `sameReplyGetsANewSerialAndReopeningHasNone`.
- `ExoframeGameTests.secondArmGoesToTheFreeSide`: `messages(player, SLOT_TAKEN) == 1` after the third arm.

Script and documents
- `tools/client/m4a_shots.sh`: step 11 (`@punta 244 100`, `prima-della-risposta`, `@clic 244 100`, `risposta`,
  `@attendi 4`, `risposta-finita`, between "execute unless entity" and "@clic 232 470"), step 12 (`risposta-lucchetto`
  1 s after the click with the neutral pointer, `sbloccato` 4 s later); ninth check `risposta` (two differences >=
  `REPLY_MIN` with the box inside `COST_RECT=260x38+518+448`, and 0 for `risposta-finita` vs `prima-della-risposta`);
  sixteen shots; §18 fixes: `unset EXO_SHOT_MAIN_HAND`, an unknown variant exits 2 before anything, with
  `M4A_SOLO_CONTROLLI=1` a non-empty `log-check.txt` fails and the OK line says "(esecuzione saltata, solo i controlli)".
  Header: steps 11 and 12, the check, sixteen shots, exit 2, the pointer exception of the three reply shots with its
  reason (design §19.5, ruling B4), the "Non prova" list fixed (ruling B10), the new durations. `REPLY_MIN=520` measured.
- `tools/client/README.md`: the m4a paragraph (steps 11 and 12, sixteen shots, nine checks, the cost-row rect), the
  `risposta` table row with the measured values, the solo-checks OK line and exit 2, the "OK non dice" and "non prova"
  lists, the `EXO_SHOT_MAIN_HAND` row naming m4a (removes it) and m3d/m4c (set it), "Quanto dura".
- `docs/compat.md`: CompatContainerScreen (API list with `containerTick`, usage), the StationScreen/StationLayout
  paragraph (cost row, `replyLines`, `ReplyClock`, the `risposta` check), "I pulsanti" (slot taken and failed as replies,
  the bar no longer used; the new game test in the list), "Il lucchetto" (station keys, no action bar), "La vista del
  telaio" (the `reply` field, the codec strings and 500 bytes, how the menu keeps and numbers the reply, the 60-tick clock
  outside `init()`, the `risposta` check).

## Tests and results

- JUnit, per variant (`for v in ...; cat TEST-*.xml | ... | bc`): 1.20.1-forge 418, 1.20.1-fabric 418, 1.21.1-fabric 418,
  1.21.1-neoforge 418; no failures or errors. Last run executed (not from the cache) after the follow-up commit's
  change: `./gradlew --console=plain :1.20.1-forge:test --rerun :1.20.1-fabric:test --rerun :1.21.1-fabric:test --rerun
  :1.21.1-neoforge:test --rerun` -> `BUILD SUCCESSFUL in 23s`, XMLs stamped 14:59 UTC, 418 x 4.
- Build: `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL` (run twice: I touched a Javadoc of `StationLayout` during the first run; the second run, 14:50 UTC,
  recompiled what changed and is clean).
- `bash tools/check_sources.sh` -> `OK sources`; `check_jars.sh` -> `OK jars`; `check_data.sh` -> `OK data`;
  `check_art.sh` -> `OK art`; `tools/client/arm_measure.sh --selftest` -> `OK arm_measure`;
  `tools/client/client_shot.sh --selftest` -> `OK passi`.
- `M4A_SOLO_CONTROLLI=1 bash tools/client/m4a_shots.sh 1.21.1-nonsense <cartella>; echo $?` -> `ERRORE: variante
  sconosciuta '1.21.1-nonsense' (...)`, 2, and the folder is not created.
- `EXO_SHOT_STEPS_ONLY=true bash tools/client/m4a_shots.sh 1.21.1-neoforge <cartella>` -> `OK passi: 77` (step syntax).
- Game tests: see "Game tests, four variants" below.

## TDD evidence

RED (Step 3, ruling B8): after writing all Step 1 and Step 2 tests, `./gradlew --console=plain :1.21.1-neoforge:test`
-> `BUILD FAILED in 45s`, `> Task :1.21.1-neoforge:compileJava FAILED`, 38 errors, all `cannot find symbol` on the new
symbols (the game tests in src/main fail first, as B8 says):

```
StationActionGameTests.java:760: error: cannot find symbol
    private static StationView.Reply slotTaken(int serial) {
  symbol:   class Reply
  location: class StationView
StationActionGameTests.java:236: error: cannot find symbol
            helper.assertTrue(menu.reply().equals(Optional.of(slotTaken(1))), "the reply is " + menu.reply());
  symbol:   method reply()
  location: variable menu of type StationMenu
symbols over the 38 errors: class Reply (6), method reply() (30), variable UNLOCK_DONE (1), variable LOCK_DONE (1)
```

Expected: `Reply`, `reply()`, `UNLOCK_DONE`/`LOCK_DONE` do not exist yet; `ReplyClock` and `COST_ROW` are in test
sources and never reached.

GREEN (Step 7):
- `./gradlew --console=plain :1.21.1-neoforge:test` -> `BUILD SUCCESSFUL in 20s`, 418 JUnit, 0 failures; the seven new
  cases present in the XML (`replyCarriesItsSerialKeyAndArguments`, `replyRejectsTextsOverTheCapOrNotAscii`,
  `withSelectionKeepsTheReply`, `roundTripsAReplyOfBothArgumentKinds`, `replyTextsShareOneCapForWriterAndReader`,
  `replyWrapsInTwoLinesClosedWithDots`, `replyShowsForSixtyTicksFromANewSerial`).
- `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL`, 418.
- `bash tools/run_gametests.sh 1.21.1-neoforge` -> `OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori
  elenco` (the tick-1 `lastSentView()`/`viewsSent() == 1` expectation of the new test holds).

## The gate in the real client (Step 9, design §19.6)

`EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh <variante> <scratchpad>/gate/<variante>`, one variant at a time:
nine `ok` and `OK <variante>` on each, `log-check.txt` empty (0 bytes) on each.

| Variant | `risposta` | total / client_shot.sh |
|---|---|---|
| 1.21.1-neoforge | slot occupato pixel=1040 riquadro=198x32+522+450; lucchetto pixel=1484 riquadro=192x34+522+450; finita pixel=0 | 189 s / 174 s |
| 1.20.1-forge | the same three values | 201 s / 184 s (compiled the variant) |
| 1.20.1-fabric | the same | 175 s / 160 s (compiled) |
| 1.21.1-fabric | the same | 179 s / 166 s (compiled) |

The other eight checks give the same values as before on every variant (anteprima 18582, rotazione 24245 on 1.21.1 /
24503 on 1.20.1, scelta 972, smontaggio 952 and 497, montaggio 0/0/648, lucchetto 144, vista 144/0, rinforzato 552).
The cost-row crop of `prima-della-risposta`, `risposta`, `risposta-finita` and `risposta-lucchetto` is pixel-identical on
the four variants (`compare -metric AE` = 0 against neoforge).

Looked at (crop of 260x38+518+448, x4): `risposta` reads "That slot is already" / "taken" in two lines inside the well;
`risposta-lucchetto` reads "Exoframe unlocked:" / "anyone can use it"; `prima-della-risposta` and `risposta-finita` show
the empty well. Full shots: the helmet on the cursor sits over the helmet place in `risposta` (pointer at 244,100); in
`risposta-lucchetto` the lock is open and the helmet is back in hotbar slot 1.

The four real-client runs above used the provisional `REPLY_MIN=10` (Step 8). Then `REPLY_MIN` = half the smaller
count, 1040 -> 520 (written in the header with both values and boxes), and the final script was re-checked with
`M4A_SOLO_CONTROLLI=1` on the same four gate folders: nine `ok` each and `OK <variante>: scatti in ... (esecuzione
saltata, solo i controlli)`.

The check can fail (`M4A_SOLO_CONTROLLI=1` on tampered copies of the neoforge folder):
- `risposta` <- `prima-della-risposta`: `KO risposta: slot occupato pixel=0 ...`
- `risposta-finita` <- `risposta`: `KO risposta: ... finita pixel=1040 riquadro=198x32+522+450`
- `risposta-lucchetto` <- `montato`: `KO risposta: ... lucchetto pixel=144 riquadro=28x20+750+46`
- `risposta-lucchetto` <- `rinforzato` (696 >= 520, outside the cost row): `KO risposta: ... lucchetto pixel=696
  riquadro=62x24+716+44` (the "inside" condition alone)
- `risposta` <- `montato` (648 >= 520, outside): `KO risposta: slot occupato pixel=648 riquadro=28x28+218+454`
- a non-empty `log-check.txt`: `FAIL 1.21.1-neoforge: avvisi del mod fuori elenco in .../log-check.txt`
Each exits 1. The run folders and shots stay in the scratchpad (not committed).

## Game tests, four variants

`bash tools/run_gametests.sh` (14:52-14:56 UTC, after the final build):

```
OK 1.20.1-forge: 257 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 257 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 257 test obbligatori passati, nessun avviso fuori elenco
```

The new test's tick-1 timing (`lastSentView()` with reply 1 and `viewsSent() == 1` one tick after the refused press)
holds on the four loaders. `refusePlacedUpdates` refuses in silence (FrameStateAccessImpl.java:200-201), so the third
refused write adds no log line: `tools/log_allowlist.txt` is unchanged.

## Files changed

- src/main/java/com/toxineren/exoframes/core/station/StationView.java
- src/main/java/com/toxineren/exoframes/station/StationViewCodec.java, StationMenu.java, StationActions.java,
  StationTexts.java
- src/main/java/com/toxineren/exoframes/frame/FrameFitting.java, FrameInteractions.java
- src/main/java/com/toxineren/exoframes/client/StationLayout.java, StationScreen.java
- src/main/resources/assets/redstone_exoframes/lang/it_it.json, en_us.json
- src/test/java/com/toxineren/exoframes/core/station/StationViewTest.java
- src/test/java/com/toxineren/exoframes/station/StationViewCodecTest.java
- src/test/java/com/toxineren/exoframes/client/StationLayoutTest.java, GuiMapTest.java
- src/main/java/com/toxineren/exoframes/gametest/StationActionGameTests.java, ExoframeGameTests.java
- tools/client/m4a_shots.sh, tools/client/README.md, docs/compat.md

## Self-review findings

- Fixed during review: `ReplyClock` Javadoc linked `#REPLY_TICKS` from the nested class (now
  `StationLayout#REPLY_TICKS`); paragraph wraps in the m4a header; a long Javadoc link in `StationActions`.
- Small additions beyond the letter of the brief, each inside a test or doc the brief names: in
  `mountRefusesTakenSlotsAndWrongItems` the last step also checks the reply is still number 1 (the refusals without a
  row in §19.3 have no reply); in `ownerTogglesTheLockFromTheStation` the last view sent carries the lock reply; in
  `StationLayoutTest` `COST_ROW` also joins the `blocks` no-overlap map, and the reply's one and two lines are checked
  inside `COST_ROW`; `compat.md` lists the new game test and `containerTick` in the CompatContainerScreen API list.
- `replyLines` follows Decision 7 literally: when a third line is cut, the second loses characters until it fits with
  "...", so it can end with a space before the dots ("its owner can use ..." in the test). None of the §19.3 texts reach
  three lines; only a long item name from another mod would (Task 4's `missing`).
- No Stonecutter directives, no new packet, no `net.minecraft.client` outside the client packages (`OK sources`).

## Issues or concerns

- `compat/impl/client/ContainerScreenBase.java`'s Javadoc lists the `AbstractContainerScreen` API the subclasses use
  and does not name `containerTick` (incomplete, not false). It is not in this task's files, so I left it; `compat.md`
  names it.
- The new m4a durations include the variant's compilation on three variants (written so in the header and README).
  The neoforge run (no compilation) took 189 s against 133 s before: the sequence waits about 10 s more, and the
  client took longer to join (42 s); no check depends on it.
- `docs/test-in-gioco/m4a-stazione.md` still describes the old action-bar texts; the plan gives that note to Task 8.

## Commits

- `d12ac68 station, client: le risposte della stazione nella sua schermata, nella riga dei costi, con il controllo
  risposta di m4a_shots.sh`, staged with the task's exact `git add` list, on top of the coordinator's 789cd26 (not on
  5420a4e: the coordinator committed `docs/memoria/LEGGIMI.md` while I worked).
- `7364a08 test: StationViewTest, la lettera accentata dei testi rifiutati scritta come escape ASCII`: the final grep of
  the committed diff found two literal accented characters in `StationViewTest` strings (the tool had turned my escapes
  into the character); now the ASCII escape for e-grave. Same bytecode (the build cache restored the test results), so
  I forced the four test tasks with `--rerun`: 418 x 4.
- Both signed (`gpgsig` = 1), working tree clean, not pushed. The final grep of added lines: no "ruling", "task",
  "piano", "Decisione", "ledger", "revisione", no model or vendor names; in added .java/.sh lines no non-ASCII character
  but the section sign.
