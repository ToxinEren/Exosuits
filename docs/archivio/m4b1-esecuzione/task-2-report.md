# Task 2 report: the repair material in the config and its check at server start

Status: DONE (the concerns at the end are observations, with no known defect). Commit f758ba8 on m4-stazione (signed, both attribution lines, not pushed). BASE of the dispatch 4645d56; the coordinator's memory commit f3c8a66 (docs/memoria/LEGGIMI.md only) landed in between and is the parent of f758ba8.

## What I implemented

- `core/config/ExoframesConfig.Station`: `repairMaterialScrap = "minecraft:iron_ingot"`, `repairUnitFraction = 0.25`; the class Javadoc lists the three keys (design M4 §5.15, §5.8, §19.4 choice 10).
- `core/config/ConfigValidation`:
  - `public static final int MAX_ITEM_ID_LENGTH = 94` (Javadoc: the translation key made from the id stays within the 100-character reply text cap, design M4 §19.3);
  - private `ITEM_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+")`, the expression of `tools/gen_data.py` (used there with `fullmatch`, here with `matches()`);
  - new `Ctx.itemId(name, v, def)`: null gives `<name>: missing, using default <def>`; longer than 94 or not a full match gives `<name>: <v> is invalid (must be namespace:path, at most 94 characters), using default <def>`;
  - in `validate`, section `station`: `reachBlocks` as before, `repairMaterialScrap` with `c.itemId`, `repairUnitFraction` with `c.positive(..., 1.0)` (messages "(must be > 0)" for 0, negatives, NaN, infinity; "(must be <= 1.0)" above 1);
  - the class Javadoc list has two new items (the id, and the fraction, which, unlike the [0, 1] fractions above it, is not clamped).
- `station/RepairMaterial` (new, `public final class`): `DEFAULT_ID`; `register()` registers `LifecycleEvent.SERVER_STARTING` and stores `resolve(config id)` in the `volatile` field; `resolve(String)` (`ResourceLocation.tryParse`, `BuiltInRegistries.ITEM.containsKey`, `get`, air refused; otherwise the WARN `station.repairMaterialScrap: {id} is not an item that can be paid with, using minecraft:iron_ingot` and `Items.IRON_INGOT`; never touches the field; `null` counts as an unreadable id); `scrap(MinecraftServer)` (`requireNonNull(server)`; empty field: the WARN `Repair material resolved on first use: the server start event did not arrive`, resolve from the config and store it, as ruling B1 asks). Javadoc in Italian: why at server start and not in `init()`, the first-use fallback, why the access wants the server, design M4 §19.4 choice 10.
- `RedstoneExoframes.init()`: `RepairMaterial.register()` right after `StationNet.register()`; `Compat.gameTests().register(RepairGameTests.class)` after `FrameItemGameTests`.
- `gametest/RepairGameTests` (new, in the form of `StationActionGameTests`): one test, `repairMaterialFallsBackToIron`. Premise: the config id is the default. Then `scrap(server)` is the iron ingot, `resolve("minecraft:no_such_item")` and `resolve("minecraft:air")` give the iron ingot, `resolve("minecraft:copper_ingot")` gives the copper ingot, and `scrap(server)` asked again is still iron. The second `scrap` call shows `resolve` did not touch the field, and on Fabric the exact count of 1 for the first-use WARN proves the caching (ruling B1).
- `tools/log_allowlist.txt`: the three lines of "Le righe del log", copied verbatim, producer field included, each with its comment. The two gametest lines are in the "test in gioco" block; the client line is in the "avvio" block.
- `README.md`, the configuration paragraph: the two 4b-1 keys (default, limits, what an unusable id does, and that the fraction falls back instead of being clamped) and the 4a file that takes the new keys silently.
- `docs/compat.md`: a new entry "Fuori dalle interfacce: `RepairMaterial`" after `Ids`. It covers the hook, the same on both Architectury versions; which servers send it per loader (Fabric's game-test server does not); the first use with its WARN and the per-loader counts; the access that wants the server; and the test.

No language keys: the task adds no texts (ruling B12 does not apply).

## Tests and results

End-of-task commands, all on the committed tree. Every edit came before the Forge and Fabric pre-builds, the gate build and the four-variant game-test run below. Only the Step 6 runs predate the last edits: the NeoForge build, and the NeoForge and Fabric game tests. Those edits were two Javadoc rewordings, a README and compat.md sentence, and an allowlist comment. The gate recompiled NeoForge to identical bytecode, see the note below.

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 4s` (the variants had been built just before, one command per variant group, same tree) |
| JUnit count (the plan's loop) | 1.20.1-forge 421, 1.20.1-fabric 421, 1.21.1-fabric 421, 1.21.1-neoforge 421 |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/run_gametests.sh` (3 min 12 s) | `OK 1.20.1-forge: 258 test obbligatori passati, nessun avviso fuori elenco`, the same for 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge |

Counts of the two new WARNs in `versions/<v>/build/gametest/server.log` of that run:

| Variant | First-use WARN | Unusable-id WARN |
|---|---|---|
| 1.20.1-forge | 0 | 2 |
| 1.20.1-fabric | 1 | 2 |
| 1.21.1-fabric | 1 | 2 |
| 1.21.1-neoforge | 0 | 2 |

So the hook fires on the Forge 1.20.1 and NeoForge game-test servers, and the fallback runs exactly once on the two Fabric variants. On Fabric, the order is the first-use WARN, then the two unusable-id WARNs (log lines 1124-1126 of the Step 6 run).

The per-loader counts are live (seconds, on copies of the logs, in the scratchpad):
- 1.21.1-fabric log with the first-use WARN line duplicated: `check_log.py gametest --variant 1.21.1-fabric` exits 1, "2 volte la riga ammessa esattamente 1 volte". This is what an uncaching `scrap` would give.
- 1.21.1-neoforge log with one first-use WARN inserted: exits 1, "1 volte la riga ammessa esattamente 0 volte". This is what a missing hook would give.
- The real Fabric log: exits 0.
- The logs of the run before this task (no repair WARNs) fail the new `=2` and `fabric=1` lines: the allowlist parses (exit 1 with count problems, never 2).

Note on the final gate: in the four-variant gate invocation `:1.21.1-neoforge:compileJava` re-ran (the last two Javadoc rewordings), and `jar`, `remapJar` and `test` stayed UP-TO-DATE. The class files were identical (no line-count change), so the 421 tests and the jar are those of the identical code.

## TDD evidence

RED (Step 3, as the brief and ruling B8 expect): `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.core.config.ExoframesConfigTest'` gave exit 1 and `BUILD FAILED in 6s`, with `:1.21.1-neoforge:compileJava FAILED`:
```
RepairGameTests.java:6: error: cannot find symbol
import com.toxineren.exoframes.station.RepairMaterial;
  symbol:   class RepairMaterial
RepairGameTests.java:46: error: cannot find symbol
        String configured = RedstoneExoframes.config().station.repairMaterialScrap;
  symbol:   variable repairMaterialScrap
RepairGameTests.java:47: error: package RepairMaterial does not exist
```
This was expected: the game test in src/main names `RepairMaterial` and the new config key before either exists, so compileJava stops before the test sources.

RED with assertions (an extra step, so the JUnit tests are seen failing for the right reason): with the two fields and `MAX_ITEM_ID_LENGTH` added but no validation, and `RepairGameTests.java` moved aside to the scratchpad for this one run and then put back, I ran `./gradlew --console=plain :1.21.1-neoforge:test --tests '...ExoframesConfigTest' --tests '...ConfigFileTest'`. It exited 1 with "37 tests completed, 5 failed":
```
ConfigFileTest > nullStationSectionIsOneProblem() FAILED  expected: <[station.repairMaterialScrap: missing, using default minecraft:iron_ingot]> but was: <[]>
ExoframesConfigTest > repairMaterialScrapKeepsAnItemId() FAILED  expected: <minecraft:copper_ingot> but was: <minecraft:iron_ingot>
ExoframesConfigTest > nullRepairMaterialScrapFallsBackWithAProblem() FAILED  expected: <[station.repairMaterialScrap: missing, ...]> but was: <[]>
ExoframesConfigTest > repairUnitFractionStaysAboveZeroAndAtMostOne() FAILED  expected: <1.0> but was: <0.25>
ExoframesConfigTest > repairMaterialScrapRefusesABadId() FAILED  iron_ingot ==> expected: <[station.repairMaterialScrap: iron_ingot is invalid (must be namespace:path, at most 94 characters), ...]> but was: <[]>
```
This was expected: `validate` neither copied nor checked the new keys. The 3c and 4a file cases passed already, because absent keys take their defaults silently through Gson, which is what they assert.

GREEN:
- The same focused command after the validation and `RepairMaterial`: `BUILD SUCCESSFUL`, ExoframesConfigTest 18 tests and ConfigFileTest 19 tests, 0 failures.
- `./gradlew --console=plain :1.21.1-neoforge:build`: `BUILD SUCCESSFUL`, 421 JUnit.
- `bash tools/run_gametests.sh 1.21.1-neoforge` and `bash tools/run_gametests.sh 1.21.1-fabric`: `OK ...: 258 test obbligatori passati, nessun avviso fuori elenco` on both. On NeoForge the first use wrote nothing; on Fabric it wrote once.

## Files changed (f758ba8)

- `src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java`
- `src/main/java/com/toxineren/exoframes/core/config/ConfigValidation.java`
- `src/main/java/com/toxineren/exoframes/station/RepairMaterial.java` (new)
- `src/main/java/com/toxineren/exoframes/RedstoneExoframes.java`
- `src/main/java/com/toxineren/exoframes/gametest/RepairGameTests.java` (new)
- `src/test/java/com/toxineren/exoframes/core/config/ExoframesConfigTest.java` (4 new tests, `defaultsMatchSpec` extended)
- `src/test/java/com/toxineren/exoframes/configfile/ConfigFileTest.java` (1 new test, two extended)
- `tools/log_allowlist.txt`, `README.md`, `docs/compat.md`

## Self-review

- Scope: only the brief's file list (its `git add` list). New `@Test` methods: exactly five (4 + 1). New `add(tests,` lines: exactly one.
- Java sources are ASCII except `§`. The test's accented id is written as a backslash-u escape of the e with grave accent (0xE8), built with Python `chr(92)` to avoid the tool-parameter trap. Comments cite only the design. No model or vendor names, no personal data; `git diff --check` clean. New lines stay within 120 columns.
- No `net.minecraft.client` anywhere in the new common code or comments (rule 8): `DedicatedServer` and `IntegratedServer` are named only as plain `{@code}` words.
- Fixed during self-review: the comment above the client allowlist line first said "every dedicated server of the real client proves the hook". That is not true at this commit, because no client sequence uses the material yet. It now says that in a dedicated server the hook resolves the material, on the four variants (design M4 §19.5). The compat.md entry says the Fabric hook is proven not by the game tests but by a dedicated server (design M4 §19.6).

## Concerns (observations)

1. This task proves the hook only on Forge 1.20.1 and NeoForge (0 first-use WARN in the game tests). On Fabric it proves only the fallback, because the Fabric `GameTestServer` does not send the event. I checked the Fabric hook by reading the Architectury 13.0.11 Fabric sources: `MixinDedicatedServer` and `MixinIntegratedServer` fire `SERVER_STARTING` at the return of `initServer`. No dedicated server ran in this task: that is Task 7's gate (design M4 §19.6).
2. `GameTestKit`'s class Javadoc, which lists the test classes by part, does not name `RepairGameTests` yet. I left it to Task 3, which touches `GameTestKit` (preflight F10.3, ruling B10); it was not in my file list.
3. `resolve(null)` is treated as an unreadable id: the WARN with "null", then the iron ingot. The plan did not say, `ResourceLocation.tryParse(null)` throws on both versions, and a throw inside the server-start hook would break the start. The Javadoc says so. Validated configs never carry null.
4. The producer field of the first-use line ("repairMaterialFallsBackToIron, o il primo test che apre una stazione, su Fabric") is the plan's text, copied verbatim. Its second alternative becomes possible only from Task 3 on, when `StationMenu.viewFor` calls `scrap`.
5. The refusal message for the empty string reads `station.repairMaterialScrap:  is invalid (...)`, with two spaces. That is the brief's format with an empty value; values stay unquoted, as in the existing messages.
6. The README's "oggi 256 test" is unchanged; Decision 16 gives the count to Task 8. The real count is 258 after this task.
