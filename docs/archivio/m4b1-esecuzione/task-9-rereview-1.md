# Task 9 re-review, fix round 1 (C1)

Range: FIX_BASE 51e546a, head c22f660 (one commit, parent 51e546a). Read: the finding C1 (`task-9-review.md`), the fix
diff package, the "## Fix round 1" section of `task-9-report.md` (treated as claims), design M4 §19.7, ruling B14 in
`progress.md`, and the touched files at c22f660. The branch has since gained 49aa6f0, a `docs/memoria` commit that
touches only `LEGGIMI.md`, so nothing reviewed here changed. Read-only: no Gradle, client, server or game-test run; scratch work in
`mktemp -d`; the checkout's git state is unchanged (this file is in the git-ignored `.superpowers/sdd`).
Java paths are relative to the mod's package root under `src/main/java`.

## C1: ADDRESSED

**Source, `command/ExoframeCommand.java` at c22f660**
- Constants: `:122` `STATE = "state"`, `:123` `PRIMARY = "primary"`, `:124` `SECONDARY = "secondary"`,
  `:126` `VALUE = "value"`. `:125` `ENERGY = "re"` is unchanged: it is the RE unit symbol, which `en_us.json` uses
  ("Cell: %s / %s RE"), and the first review accepted it.
- Every argument definition uses a constant: `:163` (ENERGY), `:166` (VALUE), `:175` (STATE), `:177` (PRIMARY),
  `:180` (SECONDARY). Nowhere is an argument name written as a string literal.
- Every read uses the same constant: `:168` `getBool(context, VALUE)`, `:179` and `:182` `getString(context,
  PRIMARY)`, `:183` `getString(context, SECONDARY)`, `:187` `getInteger(context, STATE)`, `:266`
  `getInteger(context, ENERGY)`.
- The literals are `exoframe`, `unlock`, `lock`, `remove`, `debug`, `wear`, `place`, `energy` and `reinforced`, plus
  B14's `nudo`, `rottame` and `via` (`:151-159`, `:173`). So every argument name of the command is English (or the
  unit symbol), apart from B14's three literal words.
- There are no other places to rename:
  - `ExoframeCommand` is the only class that defines command nodes (`Commands.literal`/`argument`).
  - `src` has no `.suggests(`, `SuggestionProvider`, `SuggestionsBuilder` or custom `ArgumentType`.
  - There are no per-version Java sources under `versions/`.

**The four built jars** (`versions/*/build/libs/redstone-exoframes-*-0.1.0+mc*.jar`, the non-sources jars)
- `ExoframeCommand.class`, read with `javap`, gives the same result in all four:
  - the constant pool has `state`, `primary`, `secondary`, `value` and `re`;
  - the `ldc` before each `Commands.argument` call (`m_82129_` on Forge, `class_2170.method_9244` on Fabric) loads
    `re`, `value`, `state`, `primary` and `secondary`;
  - the `ldc` before each `getInteger`/`getString`/`getBool` loads `state`, `re`, `primary`, `secondary`, `primary`
    and `value`.
- Each jar was unpacked and searched in full: 412, 411, 410 and 409 files, with no nested archives.
  - `stato|primario|secondario|valore`, case-insensitive and as a substring: 0 files in each jar.
  - Positive controls, so the search itself works: `rottame` is found in `ExoframeCommand.class` and
    `ExoframeGameTests.class`, and `secondary` in 11 classes.
- The copies in `build/libs/all` are byte-identical to the per-version jars (4 md5 pairs).

**Do the jars belong to HEAD?** They were built at 16:46, before the commit at 16:50:03, as the report says.
- The 1.21.1-neoforge sources jar matches c22f660's `src/main/java` file by file: 209 files compared, 0 differ. The
  210th, `mixin/PlayerSize120Mixin.java`, exists only on 1.20.
- The other three sources jars are remapped, so they were not compared file by file. Their constant lines
  (`:122-126`) and usage Javadoc (`:75`, `:171`, `:317`) are identical to HEAD's.

**Runtime coverage, from the implementer's build** (`versions/*/build/gametest/server.log`, 16:48-16:49): "All 257
required tests passed" on each variant, and JUnit has 416 tests per variant (XML from 16:46). Three of the passing
tests type commands that read every renamed argument:
- `ExoframeGameTests` (`debugWearWithStateAndColors`, `:401`): `exoframe debug wear rottame 2 Ab12Ef 00ff00`;
- `StationActionGameTests:725`: `debug reinforced true`;
- `EnergyGameTests:702`: `exoframe debug energy 500`.

## The fix diff

- **Package.** Its body equals `git diff -U10 51e546a c22f660`. Six files, 14 insertions and 14 deletions.
  `git diff --check` is clean, and the commit has a gpgsig header.
- **Only the four names change.** A word-level diff gives exactly these pairs: `stato`→`state`,
  `primario`→`primary`, `secondario`→`secondary`, `valore`→`value`. They appear as the four constants and as
  placeholders in usage texts.
- **Every usage text the diff changes agrees with the code:**
  - `README.md:36` and `command/ExoframeCommand.java:75`: `[state 0..3] [primary RRGGBB] [secondary RRGGBB]`. This
    matches `integer(0, 3)`, `word`, `word`, each optional only after the one before;
  - `command/ExoframeCommand.java:171` (`rottame [state] [primary] [secondary]`) and `:317` (`debug reinforced
    <value>`);
  - `gametest/ExoframeGameTests.java:381` (`rottame 2 <primary> <secondary>`). The test types
    `rottame 2 Ab12Ef 00ff00`;
  - `tools/client/README.md:174,200`, `tools/client/m4c_shots.sh:10` and `tools/client/m4d_shots.sh:10,143`
    (`rottame <state>`). The scripts type `rottame $1`, `rottame 0` and `rottame 3`.

  `README.md:36` keeps `debug energy <RE>` and `debug reinforced <true|false>`. These are earlier value placeholders,
  untouched by the fix, and they match the values the code accepts.
- **No sequence or checklist types an argument name.**
  - The script edits are in comments only. At `m4d_shots.sh:143` the change is after a `#` that is outside the
    quotes. `bash -n` passes on both scripts at c22f660.
  - Every command the sequences and game tests type (`tools/client/*.sh`, `gametest/*`) uses values and literals
    only.
  - No checklist, tool or living document checks what the game shows for this command. A grep for `/help` and for
    hint, usage or suggestion wording near the command finds nothing, apart from item and screen tooltips.

**Minor, non-blocking (not in the diff; the implementer left these on purpose):**
`docs/test-in-gioco/m3a-vedere-il-telaio.md:40-41` (`<stato 0..3>`, `<stato> <primario RRGGBB> <secondario
RRGGBB>`), `docs/test-in-gioco/m4c-hud.md:72` and `docs/test-in-gioco/m4d-grafica.md:51` (`rottame <stato>`) still
use the old names as placeholders.
- Before c22f660 the names matched the chat hint. Now the hint says `<state>`.
- Nobody types these placeholders: m3a:41 gives the example `rottame 0 3A6EA5 D9D9D9`. No step relies on the hint
  text.
- The checklist bodies are frozen. Documents keep Italian names (§19.7, `README.md:7`).
- So nothing breaks. If the coordinator wants them aligned, one sentence in the 4b-1 head note of those three
  checklists is enough ("the hints show `<state>`, `<primary>`, `<secondary>`").

## Cannot verify

- The chat hints and the `/help exoframe` lines were not seen in a game. As in the first review, they are expected
  from how vanilla commands behave; this re-review rests on the names in the source and in the jars.
- Gradle, JUnit and the game tests were not re-run. The counts come from the implementer's build outputs, tied to
  c22f660 by the sources-jar comparison above.
- The commit signature cannot be checked here (no allowed-signers file); only its header is present.

## Round verdict: Approved

C1 is closed in the source, in all four jars, and at runtime through the game tests. The fix diff introduces no new
breakage. The only item is the Minor checklist-placeholder note above, which does not block. C2 and C3 of the first
review are Minor, belong to Task 8, and are outside this round.
