# Task 1 review A: spec compliance and code quality

Range: base 5420a4e, head 7364a08 (Task 1 commits d12ac68 and 7364a08; the coordinator's 789cd26 excluded by path).
Read: the brief, the dispatch (rulings B4, B8, B10), contesto-comune.md, the implementer's report, the diff, design
§19 in full (§19.3 and §19.5 line by line), and the touched files at HEAD. Read-only: no Gradle, client, game tests or
server run; scratch in mktemp -d only; the checkout's git state is unchanged.

### Spec Compliance (Verdict: compliant)

Every requirement of the brief and of §19.3 is present. Each item below was checked against the code at HEAD:

- **`StationView`**: `MAX_TEXT` 100 and `MAX_ARGS` 2. `fits` is false for null, false over 100 characters, and accepts
  only 0x20-0x7E. `ReplyArg` throws NPE first, then IAE through `fits`, and has `plain` and `translatable`. `Reply`
  requires `serial >= 1` and a non-empty key that passes `fits`. It allows at most 2 args and copies them with
  `List.copyOf`, so they are unmodifiable and null elements throw NPE. `Optional<Reply> reply` is the last component.
  The nine-argument constructor and `of(...)` give no reply. `withReply` exists, `withSelection` copies the reply, and
  the Javadoc is updated.
- **`StationViewCodec`**: the format matches Step 4 exactly: `writeBoolean`, `writeVarInt(serial)`,
  `writeUtf(key, 100)`, the count as a byte, then for each argument `writeBoolean` and `writeUtf(text, 100)`. The
  reader uses `readUtf(100)` and the record constructors. I recomputed the Javadoc's 500 bytes as
  188 + 1 + 5 + 101 + 1 + 2 x 102.
- **`StationMenu`**:
  - `reply()` and the package-private `reply(key, args...)`. The serial goes up by one and starts at 1. It is not
    consumed if the record rejects the reply.
  - `viewFor` takes the reply. The opening passes `Optional.empty()`, so a reopened menu starts again from 0.
    `sendViewIfChanged` passes the menu's reply.
  - The serial takes part in `equals`, so a repeated reply is a new view.
  - A reply goes out with the next `broadcastChanges` (from `ServerPlayer.tick`). One write per tick per menu means a
    reply cannot be overwritten before it is sent.
- **Which replies, and where**:
  - Station replies: `SLOT_TAKEN` (`outcome`), `UNLOCK_DONE` and `LOCK_DONE` (`toggleLock`), and `FAILED` (every
    `FAILED` in `press`).
  - No reply: the lock refused to others, wrong items, selections, and the `DONE` of a mount or unmount.
  - The only `displayClientMessage` left in `station/` is `FRAME_GONE`.
  - `FrameFitting.mountPiece` no longer calls `tell`.
  - `FrameInteractions.result` is a switch over every value with no `default`, and the hands `tell` `SLOT_TAKEN`.
  - The `ExoframeCommand` import is gone.
  - The four public `FrameFitting` methods and the class Javadoc say "letto dal registro nella stessa chiamata (design
    M4 §15)", and the stale slot-taken Javadoc is fixed (B10).
- **Lang files**: both files have the three lines in the same place and order, with the exact texts from "Testi".
  `StationTexts.KEYS` has `UNLOCK_DONE` and `LOCK_DONE`.
- **Client**:
  - `COST_ROW` (177,205,307,224) equals `riga.costi` in `tools/art/gui_layout.py:51`.
  - The constants are 179, 127, 210, 206, 9 and 60.
  - `replyLines` follows Decision 7: it wraps by word while `font.width` stays at or below 127, breaks a wider word by
    characters, keeps two lines with "..." when there would be more, and returns no lines for an empty text.
  - `ReplyClock` has the exact semantics of the brief.
  - `StationScreen`:
    - The clock is a `final` field built in the constructor from the opening view, and `init()` does not touch it.
    - `containerTick` calls `see`, then `tick`.
    - `send` calls `clear()` only after the number is really sent.
    - `renderLabels` draws a translatable argument as `Component.translatable` and a plain one as `Component.literal`,
      then `getString()` and `replyLines(text, font::width)`. One line sits at y 210, two at 206 and 215, from x 179,
      in `TEXT`, with no shadow.
- **Tests**:
  - Every item of Steps 1 and 2 is there: 7 new JUnit cases, the new game test, the five rewritten action-bar
    assertions, and the missing `failed` lock step at tick 2 (`then(1)`, then `last(2)`). `secondArmGoesToTheFreeSide`
    asserts 1 slot-taken message.
  - `RESERVED_4B` matches "Disposizione". `table()` and the no-overlap map take `COST_ROW`.
    `screenPointsAtNineSixtyByFiveFortyMatchTheSequence` asserts `"260x38+518+448"`. `GuiMapTest` moved `riga.costi`
    to `matched()`, with its Javadoc.
  - The assertions can fail: the `== 0` message counts, the serials, and `viewsSent()` 1 then 2 with the same reply
    key. The extra assertions stay inside the tests the brief names.
- **`m4a_shots.sh`**:
  - Steps 11 and 12 are verbatim from the brief.
  - The ninth check, `risposta`, wants each of the two differences at or above `REPLY_MIN` with its box inside
    `COST_RECT`, and 0 for `risposta-finita` against `prima-della-risposta`.
  - There are 16 shots.
  - The §18 fixes: `unset EXO_SHOT_MAIN_HAND`; an unknown variant exits 2 before anything, also with
    `M4A_SOLO_CONTROLLI=1`; in solo-checks mode a non-empty `log-check.txt` fails, and the OK line ends "(esecuzione
    saltata, solo i controlli)".
  - `REPLY_MIN=520` is half of min(1040, 1484), with both values and boxes written beside it.
  - The header has ruling B4's pointer exception, citing design §19.5 and not the ruling. It also has the B10 fix to
    the "Non prova" list, the exit code 2 and the new durations.
- **Docs**:
  - `tools/client/README.md`: the m4a paragraph, the `risposta` row with the measured values, the solo-checks line and
    exit 2, and the "OK non dice" and "non prova" lists. The `EXO_SHOT_MAIN_HAND` row is true by grep: m4a removes it,
    m3d and m4c set it. The durations are updated.
  - `docs/compat.md`: `CompatContainerScreen` with `containerTick`, `StationScreen`/`StationLayout`, "I pulsanti", "Il
    lucchetto e lo scudo" (no action bar left) and "La vista del telaio" (reply, codec caps, 500 bytes, the clock
    outside `init()`).
  - Both are true of the code. No stale "188 byte" remains anywhere.
- **Project rules**:
  - No Stonecutter directive is added. `core/station/StationView` imports only `java.util`. Client code stays in
    `client/`.
  - Comments cite the design. No plan, task, ruling, review or ledger words, and no model or vendor names, in the added
    lines.
  - The added .java and .sh lines are ASCII except the section sign: 68 `§`, nothing else. They are at most 120
    columns. Italian Javadoc uses ASCII apostrophes.
  - `bash tools/check_sources.sh` gives `OK sources` (re-run).

### Issues

**Critical**: none.

**Important**: none.

**Minor**:

- **A1. Two documents made untrue by this task, both outside the brief's file list.**
  - `README.md:38` still describes `m4a_shots.sh` as "con otto controlli sugli scatti, poco più di due minuti" and does
    not mention the replies. The sequence now has 9 checks and 16 shots and takes about three minutes (175-201 s
    measured).
  - `docs/test-in-gioco/m4a-stazione.md:27, 30-31, 47, 101, 173, 178, 183` still has the station's slot-taken and lock
    replies on the action bar, and the old `failed` text.
  - Failure scenario: someone runs `m4a_shots.sh` from the root README and expects eight `ok` lines and two minutes.
    The owner follows the m4a checklist on the PC and looks for the lock or slot-taken message under the screen. It is
    now in the cost row, in the new words.
  - Why Minor and not Important: the plan gives both files to Task 8 (design §19.1 point 8: `README.md`, and "le note
    in testa a `m4a-stazione.md`"), and the README's m4a sentence was written by 4a-2's final docs commit (d0d454b).
    Decision 16, however, names only the test numbers of `README.md` for Task 8.
  - Fix: either correct `README.md:38` now ("nove controlli", "circa tre minuti", the reply steps), or write both
    places explicitly into Task 8's brief so they are not lost.
- **A2. `compat/impl/client/ContainerScreenBase.java:22-25`**: the Javadoc lists the `AbstractContainerScreen` API
  "uguali sulle due versioni, e lasciati alle sottoclassi". It does not name `containerTick`, which `StationScreen` now
  overrides; `docs/compat.md` names it. Incomplete, not false; the implementer flagged it. The file is outside the
  brief's list. Fix: add `{@code containerTick}` to that list.
- **A3. `client/StationLayout.java:636-639`**: when a third line is cut, the second loses characters until it fits
  with "...". It can end with a space before the dots ("its owner can use ...", pinned by `StationLayoutTest.java:472`).
  This is Decision 7 taken literally. It is reachable only with a long translated argument, such as another mod's item
  name in Task 4's `missing`. Fix (polish): `second.stripTrailing()` before appending the ellipsis, and the test
  expectation becomes `"its owner can use..."`.

### Cannot verify

- **Gradle, JUnit and game tests (not re-run, per the rules).** Evidence I read instead:
  - The `test-results` XML gives 418 tests on each of the four variants, 0 failures and errors, stamped 14:59. All
    seven new cases are present.
  - The four `run-gametest/logs/latest.log` files say "All 257 required tests passed", at 14:54-14:55.
  - That game-test run used the 14:50 build. d12ac68 was committed at 14:56, and 7364a08 changed only two JUnit string
    literals, so I cannot prove byte for byte that the game-tested code is d12ac68.
  - Not re-run: `check_jars.sh`, `check_data.sh`, `check_art.sh`, `arm_measure.sh --selftest`.
- **The real-client gate (client not re-run).** On copies of the implementer's four gate folders, I re-ran only the
  checks (`M4A_SOLO_CONTROLLI=1`):
  - Each variant gives nine `ok` and the solo-checks `OK` line.
  - `risposta` gives slot taken 1040 in `198x32+522+450`, lock 1484 in `192x34+522+450`, and finita 0, on all four.
  - `log-check.txt` is 0 bytes on all four, and the server and client logs have no WARN or ERROR line of the mod.
  - The cost-row crops of the four reply shots match 1.21.1-neoforge exactly (`compare -metric AE` 0) on the other
    three variants.
  - The crops read "That slot is already" / "taken" and "Exoframe unlocked:" / "anyone can use it". The well is empty
    in `prima-della-risposta`, `risposta-finita` and `sbloccato`.
  - Other cheap checks: an unknown variant exits 2; `EXO_SHOT_STEPS_ONLY=true` gives `OK passi: 77`;
    `client_shot.sh --selftest` gives `OK passi`.
  - Two tamper tests of my own, on private copies, both `KO risposta` with exit 1: `risposta-finita` replaced by
    `risposta` gives finita pixel=1040; `risposta-lucchetto` replaced by `montato` gives lock pixel=144, outside the
    cost row.
- **The timing margin of `risposta-finita` and `sbloccato`.** Both are shot about 5 s after the click, 2 s beyond the
  60 ticks. The game runs at most 10 client ticks per frame, so below about 1.3 frames per second (a heavily loaded
  machine) the reply would outlast the wait and `risposta` would fail. This passed on all four measured runs, and the
  waits are those of design §19.5. It is a residual risk, not a defect.
- **Review Focus 3 (resize, fullscreen, GUI scale).** Verified only by reading the code (the clock is a `final` field
  built in the constructor; `init()` does not touch it) and by the `ReplyClock` JUnit test. The cloud client does not
  resize. The Italian texts and accents, and other GUI scales, are left to the PC checklist (Task 8).
- **Commit signatures.** d12ac68 and 7364a08 both carry a `gpgsig` header. I could not verify the signatures here: no
  allowed-signers file is configured.

### Assessment (Task quality: Approved)

The implementation matches the brief, rulings B4, B8 and B10, and §19.3 point by point.

- The view, the codec and the menu carry and number the reply correctly. The reply cannot be lost or overwritten
  before it is sent. A reopened menu has no reply.
- The screen's clock stays outside `init()`.
- The hands keep the slot-taken message, through an exhaustive switch.
- The tests can fail: the `risposta` check was shown to give KO on tampered shots, and the game-test assertions count
  real messages, serials and sends.
- The script and the two documents in scope are true of the code.

The three Minor items are documentation and polish. A1 is the one to act on: fix it now, or make sure Task 8's brief
names both places.
