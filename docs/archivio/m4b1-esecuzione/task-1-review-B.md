# Task 1, review B: the reply end to end, and the real-client gate

Range 5420a4e..7364a08 (the coordinator's 789cd26 excluded), branch m4-stazione. Read-only: no edits to the checkout,
no git state changes, scratch only in `mktemp -d`. Nothing heavy was run (no Gradle, client, game tests or server).

### Verdict

**Approved.** The reply works end to end on the four variants. The server menu keeps it and numbers it, and
`viewFor` puts it in the view. The codec writes and reads it with the same 100-character cap. The screen draws it in
the cost row for about 60 client ticks, with a clock that `init()` does not touch.

The gate in the real client passed on the four variants. The shots show the reply visible, readable and inside the
well, and gone after 3 s. The class files that made the gate shots are byte-identical to the final build.

There are no Critical or Important issues. There are four Minor items (a check blind to the second line, an untested
size, and two stale documents left for later on purpose) and two optional polish items.

### Checks 1-5 with evidence

**1. The reply's path.**

Server action, then `StationMenu.reply`:
- `StationActions.press` (StationActions.java:98-110) handles the replies:
  - `SLOT_TAKEN` goes through `outcome` (141-151), which calls `menu.reply(FrameInteractions.SLOT_TAKEN)` and returns
    `REFUSED`.
  - Every `FAILED` sets `menu.reply(StationTexts.FAILED)` (107-109).
  - `toggleLock` sets `UNLOCK_DONE` or `LOCK_DONE` only after a successful `updatePlaced` (127-131).
  - `REFUSED` from `canUse`, `IGNORED`, `THROTTLED`, `SELECTED` and a `DONE` of mounting or unmounting have no reply.
    This is the §19.3 table.
- `StationMenu.reply(key, args)` (StationMenu.java:280-283) sets the serial to the previous one plus 1, so the first
  is 1. The field starts empty with serial 0 (123-125) and is never reset while the menu lives.
- `viewFor` (204-210) is `StationView.of(...).withReply(reply)`. The opening passes `Optional.empty()` (195) and
  `sendViewIfChanged` passes the menu's own reply (409).
- The serial is part of record equality, so the same reply with a new serial makes the view different, and it is sent
  again.

The codec (StationViewCodec.java:81-90 and 114-125):
- It writes a boolean, then `writeVarInt(serial)`, `writeUtf(key, 100)`, a count byte, and for each argument a
  boolean and `writeUtf(text, 100)`. `read` mirrors this with `readUtf(100)` and the record constructors. The two
  sides are symmetric.
- javap on the cached mapped jars confirms the cap:
  - On 1.20.1, `FriendlyByteBuf.writeUtf(String,int)` throws `EncoderException` when the length is over the cap, and
    `readUtf(int)` throws `DecoderException` when the decoded length is over the cap.
  - On 1.21.1, both delegate to `Utf8String.write` and `Utf8String.read`, with the same checks.
  - `fits` allows only ASCII 0x20-0x7E, so characters equal bytes. The cap is the same for writer and reader.
- Size:
  - The base view is 188 bytes: 1 + 6 × (11 for the tier id "industrial" + 5 + 5 + 4 + 4) + 11 for the cell + 1 for
    the flags + 1 for the selection.
  - The longest reply adds 312 bytes: 1 + 5 + 101 + 1 + 2 × 102.
  - The total is 500 bytes. That is under §19.3's 650 and under the 1 KiB that the test checks. The test pins only
    `< 1024` (B2).
- A long material id: `replyTextsShareOneCapForWriterAndReader` round-trips the 100-character `block.` key of a
  94-character id. It then proves the reader's own cap with a hand-written 101-character key: the read throws
  `DecoderException` before the record constructor runs. It passed on four variants (XML).
- Non-ASCII or over-cap text: the record constructor rejects it on the server (`IllegalArgumentException`) before
  any byte is written.
  - No Task 1 caller can build such a reply: there are four constant keys of 37-46 characters and no arguments.
  - From Task 4, `missing` takes a dynamic argument, and `nameArg` is its guard. An exception that left
    `clickMenuButton` would become a packet-handling error on the server thread (javap of `PacketUtils` and the
    listener interfaces):
    - On 1.20.1, `ServerPacketListener.shouldPropagateHandlingExceptions()` returns false, so the error is logged as
      "Failed to handle packet ..., suppressing error" and not rethrown.
    - On 1.21.1, it goes to the listener's `onPacketError`.

    The Task 4 review should check that `nameArg` keeps this unreachable.

The client:
- `StationNet.apply` (StationNet.java:33-36) sets the view only on the open menu with the packet's container id, so a
  late packet for an old menu is dropped.
- In `StationScreen`:
  - The clock is a final field built in the constructor from the opening view's serial (118). `init()` never touches
    it (121-131).
  - `containerTick` calls `see(serial)` and then `tick()` (138-142).
  - `renderLabels` draws the reply only while `showing()` is true and the current view has a reply.
  - `send` calls `clear()` only after the number has really been sent (367-371).
- javap: on both versions `AbstractContainerScreen.tick()` calls the protected `containerTick()`.

The serial in each case:
- **The same reply again.** The game test `sameReplyGetsANewSerialAndReopeningHasNone` gets serial 2, `viewsSent` 2
  and a `lastSentView` that carries 2. On the client, `see(2)` after 1 restarts the clock (JUnit).
- **A reopen.** The new server menu starts at serial 0, and its opening view has no reply (the test asserts both). The
  new screen builds a new clock from serial 0. A late packet for the old container id is dropped.
- **A window resize.** `init()` does not touch the clock (code reading), and the JUnit checks that
  `new ReplyClock(5).see(5)` does not show. The real client was never resized (see Cannot verify).
- **Selection prediction.** The client's `select` calls `view.withSelection` (StationMenu.java:299), which copies the
  reply (JUnit `withSelectionKeepsTheReply`). The serial stays the same, so nothing shows again. The click also clears
  the reply.
- **Two players on one station.** Each server menu has its own `reply` field, and `viewFor` takes that menu's field,
  so A's reply never enters B's view. `othersCannotToggleTheLock` checks that B's own reply is empty. No test gives A a
  reply while B's menu is open (B6, optional).
- **A timing edge, by design.** A reply to click A that arrives after click B has cleared the clock still shows for 60
  ticks. It is A's answer and was never shown, so this is consistent with §19.3.

**2. What still goes to the action bar, and why.** I searched for `displayClientMessage` and `tell`:
- In `station/`, the only one left is StationMenu.java:450, `FRAME_GONE`: the screen closes on the next tick, so the
  message must go to the action bar.
- StationBlock.java:252 and 254 send `no_frame` and the block's `locked`: no screen opens.
- FrameInteractions.java:95 sends the hands' `locked`, and :247 the hands' `slot_taken`, now inside the switch in
  `result()`.
- Everything else is outside the station: the suit (SuitDamage, SuitRestrictions, SuitTick), the frame item
  (ExoframeItem), entering the frame (FrameEntry), the cell swap (CellSwap), the charger and the client keys.
- `StationActions` has no `displayClientMessage`, no `Component` and no `ExoframeCommand` import.
- `FrameFitting.mountPiece` no longer tells anyone. It returns `SLOT_TAKEN` before any write or shrink.
- The exhaustive switch makes the hands handle the new value, so they keep their message.

This matches §19.3, "Sulla barra delle azioni restano".

**3. The game tests.**
- The evidence on disk:
  - `versions/<v>/build/gametest/server.log` says "All 257 required tests passed" on all four variants, written at
    14:54-14:56 UTC, after the last code change.
  - The JUnit XML shows 418 tests on each variant, with no failures or errors.
- NeoForge 1.21.1, whose fake player gets no packets: the assertions read server-side state.
  - They read `menu.reply()` right after `press`, and `lastSentView()` and `viewsSent()` one tick later.
  - `viewsSent()` counts the decision to send even when `Net` skips the fake player (StationMenu.java:244-253).
  - So the tests prove the reply on all four loaders up to the send. JUnit and the gate prove the codec and the
    client.
- The `== 0` message assertions can fail. `MockPlayer.sendSystemMessage` (GameTestsImpl.java:211-212) records
  action-bar messages, and `secondArmGoesToTheFreeSide` now asserts `== 1` for the hands.
- The assertions that changed:
  - `mountRefusesTakenSlotsAndWrongItems`: no messages and `slotTaken(1)`, still 1 after the refusals that have no
    reply.
  - `refusedWriteTakesNothingAndSaysSo`: no messages, then `failed(1)` and `failed(2)`. The new step at tick 2 is the
    lock with the write refused: `FAILED`, `failed(3)`, the frame still locked, no sound, still no messages. The frame
    is locked at the start, so A's 26 does reach `updatePlaced`; otherwise the outcome would be `REFUSED`.
  - `ownerTogglesTheLockFromTheStation`: `Reply(1, UNLOCK_DONE)` and `Reply(2, LOCK_DONE)`, no command or station
    message, and `viewsSent` 2 with the last view carrying the lock reply.
  - `othersCannotToggleTheLock`: B's reply is empty and B has no messages.

  All of these match §19.3 and the brief.
- `refusePlacedUpdates` refuses in silence (FrameStateAccessImpl.java:200-201), so the new step adds no log line.

**4. The real-client gate.**

The runs:
- There are four run folders, `<scratchpad>/gate/<variante>`, and the outputs `neo.out`, `forge.out`, `fabric20.out`
  and `fabric21.out`.
- Each run shows nine `ok` and `OK <variante>`, and `log-check.txt` is 0 bytes.
- The client_shot.sh log says "nessun avviso o errore del mod fuori dall'elenco". The client and server logs hold only
  offline-authentication and OpenAL noise: no decoding error and no kick.

The shots came from the committed code:
- The build cache holds the compile outputs of the four gate compilations (14:25, 14:34, 14:38 and 14:41).
- These classes are byte-identical to the final build on all four variants: StationLayout, ReplyClock, StationScreen,
  StationActions, StationMenu, StationViewCodec, StationView with Reply and ReplyArg, FrameFitting and
  FrameInteractions.
- `en_us.json` has not changed since 14:22.
- m4a_shots.sh was edited at 14:45, after the last run (which ended at 14:43). The steps did not change: the four
  outputs ran exactly the 109 steps of the committed `steps` array (77 steps and 32 commands, compared line by line).
  The edit changed only `REPLY_MIN` and the comments, and the checks I re-ran use the committed script.

I re-ran the checks only (`M4A_SOLO_CONTROLLI=1`), with the committed script and `REPLY_MIN=520`, on copies of the
four folders. Each gives nine `ok`, with `risposta` at 1040 in 198x32+522+450, 1484 in 192x34+522+450 and 0. The OK
line ends "(esecuzione saltata, solo i controlli)".

The numbers:
- `REPLY_MIN` is half of min(1040, 1484), so 520, already a multiple of 10. It was measured on 1.21.1-neoforge, and
  the values are the same on all four variants.
- Both boxes are inside COST_RECT 260x38+518+448: x runs 522-720 and 522-714 (up to 778 allowed), y runs 450-482 and
  450-484 (up to 486 allowed).
- The timing from `neo.out`:

  | Event | Time | After its click |
  |---|---|---|
  | click on the helmet place | 124 s | |
  | `risposta` | 125 s | 1 s |
  | `risposta-finita` | 130 s | 6 s |
  | click on the lock | 132 s | |
  | `risposta-lucchetto` | 133 s | 1 s |
  | `sbloccato` | 137 s | 5 s |

What I looked at:
- I opened with the Read tool four full shots from 1.21.1-neoforge: `risposta`, `risposta-lucchetto`,
  `risposta-finita` and `sbloccato`.
- I also opened a contact sheet, at ×3, of the cost-row crop of five shots (`prima-della-risposta`, `risposta`,
  `risposta-finita`, `risposta-lucchetto`, `sbloccato`) from 1.20.1-forge and 1.20.1-fabric.
- In what I saw:
  - "That slot is already" / "taken" and "Exoframe unlocked:" / "anyone can use it" are visible and readable: light
    text inside the dark well. The descender of "y" sits on the well's last row.
  - In `risposta-lucchetto` the lock is open.
  - `risposta-finita` and `sbloccato` show the empty well.
- For the other variants, `compare -metric AE` on the cost row gives 0 against neoforge for those five shots on
  1.20.1-forge, 1.20.1-fabric and 1.21.1-fabric. Across the whole screen the two versions differ only by the known
  11906 preview pixels.

The carried helmet cannot be seen:
- `prima-della-risposta`, `risposta-finita` and `scelta-torso` have the same md5 on each variant.
- The helmet on the cursor is drawn exactly over the place's helmet icon, so the report's "the helmet on the cursor
  sits over the helmet place" is not visible in the pixels.
- Two things prove it was carried. The reply appears while the header still reads "Scrap Torso": with an empty
  cursor the click would send 0 and select the helmet. And the later `execute if data ... Slot:1b ...` after
  `@clic 232 470` passed (rcon.log).

Could the check pass with the feature broken?
- It fails for a reply that is missing, misplaced, later than 1 s or never goes away. My tampers, on copies of the
  neoforge folder:
  - `sbloccato` := `risposta-lucchetto` (the reply never goes away) gives KO on lucchetto, vista and risposta.
  - `prima-della-risposta` := `risposta` gives KO on risposta.
  - A non-empty `log-check.txt` gives FAIL.
  - Two of the implementer's tampers test the box condition alone, and I reproduced both:
    - `risposta` := `montato` gives 648 pixels in 28x28+218+454, over the threshold but outside the row: KO.
    - `risposta-lucchetto` := `rinforzato` gives 696 pixels in 62x24+716+44: KO.

    Both exit 1. I did not reproduce the implementer's other three shot tampers.
- It passes in four cases:
  - **The second line is lost.** I pasted the empty well's lower band from the "before" shot over the second line.
    The check still passes: the slot reply gives 792 in 198x16 and the lock reply 796 in 192x14, both over 520
    (B1).
  - **Wrong text of a similar size**, such as a raw key or the wrong reply. The game tests cover the key and the
    serial, the text tests cover the lang files, and the README lists these shots as ones to look at.
  - **A reply that lasts up to about 5 s.** The 60-tick JUnit covers the duration.
  - **A reply that also goes to the action bar.** It is hidden under the opaque screen. The game tests'
    `messages == 0` cover it.

**5. The m4a_shots.sh fixes from design §18.**
- `unset EXO_SHOT_MAIN_HAND` is at m4a_shots.sh:200, next to the other two and before the only call to
  client_shot.sh (:350).
- The `case` that rejects an unknown variant is at :212, before anything else. I ran
  `1.21.1-nonsense <tmp>` with `M4A_SOLO_CONTROLLI=1` and without it. Both times the output was
  "ERRORE: variante sconosciuta ...", the exit code was 2 and no folder was created.
- In checks-only mode, a non-empty `log-check.txt` fails (:359-361; my tamper gives "FAIL ...: avvisi del mod fuori
  elenco"). The OK line is "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)" (:472-473),
  as seen on my re-runs.
- The `EXO_SHOT_MAIN_HAND` row of the README (tools/client/README.md:252) says that m4a removes it and that m3d and
  m4c set it for each run. That is true. It makes no claim about m4d, whose gap is still the known deferred item
  (trappole.md:74).
- `client_shot.sh --selftest` gives `OK passi` and `arm_measure.sh --selftest` gives `OK arm_measure`.

### Issues

There are no Critical or Important issues.

**Minor**

- **B1: the `risposta` check cannot see the second line.**
  - Where: tools/client/m4a_shots.sh:449-461.
  - What fails: the first line alone passes `REPLY_MIN`: 792 pixels for the slot reply and 796 for the lock reply,
    against 520. The clean tamper (lower band from the "before" shot) still gives `ok`, with boxes 198x16 and
    192x14. A regression that drops the second line or draws it over the first would pass the gate. The shots
    are listed as ones to look at, and the threshold follows the plan's half rule, so this is Minor.
  - Fix: also require each box to be two lines tall. Measured heights are 32 and 34, a single line is 14-16, so
    `BA >= 30`. Alternatively, measure the lower band 260x20+518+466 on its own: measured 248 and 688.
- **B2: the size of the largest view is barely tested.**
  - Where: StationViewCodecTest.java:119 and StationViewCodec.java:21.
  - What fails: the test only requires `< 1024`. The Javadoc's 500 bytes and §19.3's 650-byte budget are not tested.
    Task 3 grows the view with unit points, the material id and its count, so the number can go stale, or pass 650,
    without a red test.
  - Fix: assert the exact size (500 now), or at least `<= 650` with the size in the message, and let Task 3 update it.
- **B3: two documents still describe the old behavior (left for Task 8 on purpose; recorded here).**
  - Where: docs/test-in-gioco/m4a-stazione.md:30-31, 101, 173, 178 and 183.
  - What is untrue since this commit: the station's replies "vanno sulla barra delle azioni"; the instruction "premi
    Esc subito dopo il clic" (an Esc now shows nothing there); the old `failed` text; and the command's lock text.
  - The pointer "le guarda la checklist della parte 4b-1" in the m4a_shots.sh header and in the README names a
    checklist that does not exist yet.
  - Design §19.1 item 8 ("le note in testa a m4a-stazione.md") and §19.5 (m4b1-riparare.md) give both to Task 8, and
    the implementer flagged it, so this is not a Task 1 defect.
  - Fix: write it in the ledger so that Task 8's note covers these exact lines.
- **B4: the coordinator's memory is stale.**
  - Where: docs/memoria/mappa.md:117, which is the coordinator's file.
  - What is untrue: it still says the screen covers the station's messages and that the fix is "il primo task della
    4b". That fix is now done.
  - Fix: update the entry.
- **B5 (optional): a space before the dots.**
  - Where: StationLayout.java:636-639.
  - What happens: a cut second line can end with a space before "..." ("its owner can use ...", from the plan's
    Decision 7 read literally). Only a text of three lines gets there, such as Task 4's `missing` with a long item
    name.
  - Fix: strip trailing spaces before adding "...".
- **B6 (optional): reply isolation between two players is untested.**
  - Where: StationActionGameTests.
  - What is missing: no test gives A a reply while B's menu on the same frame is open, and checks that B's
    `lastSentView().reply()` stays empty. Isolation holds by construction (each menu has its own field,
    StationMenu.java:123 and 409).
  - Fix: add one assertion to an existing test with two players.

### Cannot verify

- **Builds and tests.** As instructed, I did not run Gradle, JUnit, the game tests, the client or the server. The test
  evidence is the JUnit XML (418 per variant, no failures), the game-test logs (257 per variant) and the gate folders,
  all on disk.
- **Window changes with a reply visible or just finished** (resize, fullscreen, change of the interface scale): I
  checked this only by reading the code (a final field that `init()` does not touch) and through the ReplyClock JUnit.
  The cloud gate never changes the window; the 4b-1 PC checklist (Task 8) is meant to.
- **Italian texts and accented letters in the well, and other interface scales.** The cloud client runs in English at
  scale 2. Design §19.3 and §19.6 leave these to the checklist.
- **Two players on one station, and the same reply repeated, in the real client.** Neither is run in the real client.
  The server side is covered by the game tests and by construction.
- **A reply with arguments over the real network.** Task 1 has none; only the JUnit round trip covers one.

### Assessment

Task quality: **Approved**. B1 and B2 are cheap test fixes that can go in now or with Task 3. B3 and B4 are tracking
items for the coordinator. B5 and B6 are optional.
