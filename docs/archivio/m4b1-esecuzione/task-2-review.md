# Task 2 review: spec compliance and quality (the repair material in the config, checked at server start, design M4 §19 and §5.15)

Range: base 4645d56, head f758ba8. f758ba8 is the task's only commit; f3c8a66 in the range is the coordinator's
`docs/memoria` commit, excluded.
Read: the brief, the dispatch (rulings B12, B1, B8), `contesto-comune.md`, the report (treated as claims), the diff
package, design M4 §19 (all) and §5.15, §5.8, rulings B1, B8, B10, B12 in `progress.md`, preflight F1 and C7, and the
touched files at HEAD.
Read-only: no Gradle, client, server or game-test run. Scratch work was in a directory made with `mktemp -d`: the
Architectury, Fabric API and patched Minecraft sources/jars from the Gradle and Loom caches (read, javap), and one
scratch compile of `core/` plus `configfile/ConfigFile.java` against Gson 2.10 to probe file loading. `git status` was
clean after the static source check and at the end; this file is in the git-ignored `.superpowers/sdd`.
Java paths are relative to the mod's package root under `src/main/java` (tests: `test/...` under `src/test/java`).

### Spec Compliance verdict

**Compliant** with the brief, the dispatch rulings (B12, B1, B8) and design §19 / §5.15 for this task. No Critical or
Important finding; three Minor documentation findings (E1-E3) and one design note (E4).

**The two keys and their validation (core)**
- `core/config/ExoframesConfig.java:140-144`: `repairMaterialScrap = "minecraft:iron_ingot"`, `repairUnitFraction = 0.25`.
  The `Station` Javadoc (:128-139) lists the three keys and cites design M4 §5.15, §19.4 scelta 10 and §5.8.
- `core/config/ConfigValidation.java`:
  - `:82` `MAX_ITEM_ID_LENGTH = 94`. The Javadoc (:77-81) explains the cap: "item."/"block." plus the id with ':'
    turned into '.', so at most 100, which is `StationView.MAX_TEXT` (`core/station/StationView.java:54`, design
    §19.3). The cap belongs here: the brief lists it in this task, and the JUnit tests both sides of it.
  - `:61` `ITEM_ID`, character for character the expression of `tools/gen_data.py:93`. Python uses `fullmatch`
    (:178), the code uses `matches()`.
  - `:396-407` `Ctx.itemId`. `null` gives "missing, using default". Longer than 94 or not a full match gives "is
    invalid (must be namespace:path, at most 94 characters), using default". The length test comes first.
  - `:202-212` section `station`. `reachBlocks` is unchanged, the id goes through `itemId`, and the fraction through
    `c.positive(..., 1.0)` (:331-347, :422-428). 0, negatives, NaN and ±∞ give "(must be > 0)"; above 1 gives
    "(must be <= 1.0)". No value is clamped, as §5.15 and the brief want.
  - Class Javadoc (:37-43): two new items, and the second one says the fraction is not clamped, unlike the [0, 1]
    fractions above it.
- Gson really writes `null` for `"repairMaterialScrap": null`. The test at `test/configfile/ConfigFileTest.java:202-206`
  would get an empty problem list if it did not (design §19.6, "Il primo campo di testo della config").

**JUnit: the brief's cases, exact messages**
- `test/core/config/ExoframesConfigTest.java`:
  - `:66-67` defaults.
  - `:110-124` kept ids, including the 94-character one.
  - `:126-140` refused ids, including the 95-character one. The list also catches a `find()` regression:
    `minecraft:iron ingot` and `minecraft:ferro_è` start with a valid id.
  - `:142-150` `null`.
  - `:152-177` fraction: 1.0 and 0.001 kept; 0, −0.5, NaN and +∞ refused with "> 0"; 1.0001 refused with "<= 1.0".
- `test/configfile/ConfigFileTest.java`:
  - `:150-168` the 3c file (no `station` section): no problem, both new keys at their defaults, the file not rewritten.
  - `:170-192` the 4a file, written with ConfigFile's Gson settings and `station` reduced to
    `{"reachBlocks": 2.0}`: the same assertions, plus a guard that the written text lacks both new keys.
  - `:194-207` `{"station": {"repairMaterialScrap": null}}` gives exactly one problem, "missing".

**`station/RepairMaterial.java`**
- `:30-32`: `public final class`, `DEFAULT_ID`.
- `:45-47` `register()`: `SERVER_STARTING` writes `fromConfig()` (:88-90) into the `volatile` field (:35).
- `:55-66` `resolve`:
  - `tryParse` (guarded against `null`), then `containsKey`, then `get`; `Items.AIR` is refused.
  - Otherwise the WARN of "Le righe del log", verbatim (:63-64), and `Items.IRON_INGOT`.
  - It never touches the field.
- `:75-85` `scrap(MinecraftServer)`:
  - `requireNonNull(server)`.
  - If the field is empty: the first-use WARN, verbatim (:79-80), then resolution from the config.
  - The first-use result is stored (:82), as ruling B1 wants: the field is written once on Fabric's game-test server
    and never by `scrap` where the hook fired.
- Javadoc (:12-29), in Italian with ASCII apostrophes, citing design M4 §19.4 scelta 10. It covers:
  - why at server start and not in `init()`: on Forge and NeoForge the other mods' items are not registered yet;
    on Fabric it depends on the entrypoint order;
  - the first-use fallback;
  - why the accessor wants the server.

  See E2 for one clause.
- `RedstoneExoframes.java:84`: `RepairMaterial.register()` right after `StationNet.register()` (:83).
  `RedstoneExoframes.java:117`: `register(RepairGameTests.class)`.

**The hook on the four loaders** (from the cached Architectury sources, and javap of the Forge/NeoForge-patched
Minecraft jars)
- Forge 9.2.14 and NeoForge 13.0.11: `EventHandlerImplCommon.java:87-90` maps `ServerStartingEvent` to
  `LifecycleEvent.SERVER_STARTING`.
- `ServerLifecycleHooks.handleServerStarting` is the return value of `initServer` in three classes, on Forge 47.4.29
  and NeoForge 21.1.266:
  - `DedicatedServer`, after the `Done (` log line;
  - `IntegratedServer`;
  - `GameTestServer`.
- Fabric 9.2.14 and 13.0.11 fire it only from two mixins, `MixinDedicatedServer` and `client/MixinIntegratedServer`:
  - each is `@Inject(method = "initServer", at = @At("RETURN"))`, guarded by `cir.getReturnValueZ()`;
  - Fabric's `GameTestServer` gets no event.
- Both Architectury versions declare `Event<ServerState> SERVER_STARTING` (`LifecycleEvent.java:43`).
- The implementer's final game-test logs, `versions/<v>/build/gametest/server.log`, were written 17:18-17:20, before
  the commit at 17:20:25. Per variant:

  | Variant | First-use WARN | Unusable-id WARN |
  |---|---|---|
  | 1.20.1-forge | 0 | 2 |
  | 1.20.1-fabric | 1 | 2 |
  | 1.21.1-fabric | 1 | 2 |
  | 1.21.1-neoforge | 0 | 2 |

  - Each log has "All 258 required tests passed".
  - Every WARN comes from "Server thread".
- `python3 -I tools/check_log.py gametest --variant <v>` exits 0 on all four logs.
- On a copy of the 1.21.1-fabric log without the first-use line, it exits 1 ("0 volte la riga ammessa esattamente 1
  volte"). The report says the other directions also fail (2 on Fabric, 1 on NeoForge); I reproduced only the removed
  line. So the counts prove the hook on Forge/NeoForge, and the fallback and its caching on Fabric.

**`tools/log_allowlist.txt`**
- The three lines of "Le righe del log" are copied verbatim: scope, count, expression and producer (`:50`, `:54`,
  `:64`).
- Each has its comment (:48-49, :51-53, :61-63), in the "test in gioco" and "avvio" blocks.
- Count semantics follow `tools/check_log.py:57-69`: "N" is at most, "=N" and the per-loader form are exact.

**`gametest/RepairGameTests.java`**
- The class has the form of the other test classes (:24-34), and its Javadoc cites design M4 §19.
- `:45-59` checks, in order:
  - the premise: the configured id is the default;
  - `scrap` gives iron;
  - `no_such_item` and `air` give iron;
  - `copper_ingot` gives copper;
  - `scrap` again gives iron.
- Because copper is the last `resolve`, the second `scrap` fails if `resolve` ever writes the field. On Fabric, an
  uncached `scrap` would log a second first-use WARN against the exact `fabric=1`.
- The test never writes the field.

**Thread safety (asked)**
- The field is `volatile` (:35). The hook writes it inside `initServer`, on the server thread, for all three server
  types. The first use writes it at :82.
- At this commit `scrap` has one caller, the game test, and the log lines show it on "Server thread".
- The check-then-act at :77-83 is not atomic. Two threads racing at first use would log two WARNs and write the same
  `Item`, which is harmless. No second thread calls `scrap`. No issue.

**A second world in the same client session (asked)**
- Nothing clears the field when a server stops: there is no STOPPING or STOPPED listener.
- On all four loaders, every integrated-server start overwrites it unconditionally. That happens before the first
  tick and before the local player joins, so world B never reads world A's resolution.
- The config is read once per process (`RedstoneExoframes.java:63-71`), so A and B resolve the same id anyway.
- A stale value cannot be reached from a client on a remote server. `scrap` wants a `MinecraftServer`, and
  `getSingleplayerServer()` is null there, so :76 throws.
- One residue: a stale value would suppress the first-use WARN on a later server in the same process whose start event
  did not arrive. Only Fabric's `GameTestServer` is such a server, and it never shares a process with a client world.
- The Javadoc wording is E2.

**Documents**
- `README.md:38`, the new sentence, is true of the code:
  - the key and its default;
  - the `spazio:percorso` form and the 94-character limit;
  - a badly formed id: its `Config file …` line (`RedstoneExoframes.java:68-70`);
  - an unknown id or `minecraft:air`: the iron ingot, with the WARN at server start;
  - the fraction: above 0 and at most 1, falling back instead of clamping;
  - the 4a file: read silently.

  E3 is one edge case of the paragraph's general rule.
- `docs/compat.md:185-192` covers the brief's four points:
  - the same hook on both Architectury versions;
  - Fabric's game-test server without it;
  - the first use, with its WARN and the per-loader counts;
  - the accessor that wants the server.

  It also has the proofs, and its [javap] statements match what I read.
- Added lines (all 349 of the diff, docs and allowlist included): no citation of plan, task, ruling or review, and no
  model or vendor names. The only non-ASCII character in the added Java is §.
- A badly formed value is echoed as-is in its `Config file …` line, whatever its length or line breaks (the brief's
  `<valore>` format). It is written by the server admin: not an issue.

**Counts and housekeeping**
- JUnit:
  - `@Test` goes from 416 to 421: four new in `ExoframesConfigTest`, one in `ConfigFileTest`. There are no
    parameterized tests.
  - The four sets of `TEST-*.xml` sum to 421 each.
  - The Forge and Fabric results (17:14-17:15) come after the last source edit (17:13:55).
  - NeoForge's (17:10) come after the last edit to the core config classes (17:09) and to `RedstoneExoframes.java`
    (17:10:02). The later edits are to `station/RepairMaterial.java` and `gametest/RepairGameTests.java`, which no
    JUnit covers, and to the documents; the game-test run at 17:20 compiled them.
- Game tests: with `run_gametests.sh`'s expression, `add(tests,` lines go from 257 to 258. This matches ruling B12.
- `bash tools/check_sources.sh` → `OK sources` (static, run read-only).
- f758ba8 touches exactly the brief's ten files.
- Signed (gpgsig header present), both attribution lines present, `git diff --check` clean.

### Issues

**E1 — Minor — `tools/README.md:34-37` (with `tools/log_allowlist.txt:64`)**
- Scenario: the sentence "Gli avvisi voluti di oggi sono tutti esatti: un avviso voluto che smette di comparire ...
  fa fallire il controllo come uno in più" is false from this commit.
  - At the base all eleven lines were exact.
  - `client | 1 | station\.repairMaterialScrap: minecraft:no_such_item …` is the first "at most" line.
  - The case the sentence rules out is now possible: in the client scope, a dedicated-server log with no material WARN
    passes `check_log.py`.
- The line itself is right. Design §19.5 asks for "al più una volta": the default-config sequences write it 0 times.
  Plan Task 7 Step 5 greps for exactly 1 on its own, so no proof is lost. Only the document is stale.
- Fix: one sentence in `tools/README.md`, for example "tutti esatti salvo la riga `client` del materiale con l'id
  sconosciuto, al più una volta: le sequenze con la config predefinita non la scrivono, e il passo del server dedicato
  conta da sé che compaia una volta".
  - The file is not in this task's list. Either a small fix commit now, or a ledger note for Task 8, which rereads
    `tools/README.md` (§19.1, point 8).

**E2 — Minor — `station/RepairMaterial.java:26-28`**
- Scenario: the Javadoc says "Su un client collegato a un server dedicato nessun server risolverebbe il campo del
  client, che resterebbe vuoto".
  - The field is process-wide and never cleared.
  - A player who opens a singleplayer world and then joins a dedicated server keeps, in the client's field, the
    integrated server's material, resolved with the client's config.
- The reason for the accessor still holds, and is even stronger, but "che resterebbe vuoto" is not true in that common
  sequence.
- `docs/compat.md:191` words it correctly ("nessun server risolverebbe il campo del client"). The plan's Step 5 used
  the same inexact words.
- Fix: reword the clause, for example "che resterebbe vuoto, o terrebbe il materiale dell'ultimo mondo in locale,
  risolto con la config del client".
  - Optionally, also clear the field on `LifecycleEvent.SERVER_STOPPED`, which removes the residue noted above.

**E3 — Minor (optional, low priority) — `README.md:38`**
- Scenario: the paragraph says the whole config falls back to its defaults when "un valore ha il tipo sbagliato". For
  the new text key that is not so: Gson reads a number or a true/false as text.
  - `{"station": {"repairMaterialScrap": 5}}` (and `true`, `1e400`) loads with one problem, "station.repairMaterialScrap:
    5 is invalid (must be namespace:path, at most 94 characters), using default minecraft:iron_ingot".
  - Every other value is kept.
  - An array or an object still resets the whole file.
  - Evidence: a scratch run of `ConfigFile.load` at f758ba8.
- The behaviour is benign; the sentence is only inexact for this key. It was already inexact for numeric strings in
  numeric fields: `"repairUnitFraction": "0.5"` is read as 0.5.
- Fix: in the 4b-1 sentence, add something like "(un numero o un vero/falso al posto dell'id si legge come testo e
  torna al predefinito da solo, con la sua riga)".

**E4 — Minor (design note; no change asked in this task) — `station/RepairMaterial.java:46`, design §19.4 scelta 10**
- Scenario, from the sources and javap (not run): Architectury's `LifecycleEvent.SERVER_STARTED` reaches all four
  game-test servers:
  - Fabric API's `MinecraftServerMixin` (fabric-lifecycle-events-v1 2.2.23 for 1.20.1 and 2.6.0 for 1.21.1, at the
    `createMetadata` call in `runServer`) fires `ServerLifecycleEvents.SERVER_STARTED` right after `initServer`, for
    every server class. Architectury Fabric maps it (`EventHandlerImpl.java:69` in 9.2.14, `:67` in 13.0.11).
  - Fabric's game-test server goes through that path: fabric-gametest-api-v1 (1.2.15 and 2.0.5) starts it with
    `GameTestServer.spin(... GameTestServer.create(...))` (`FabricGameTestHelper.java:80` and `:78`), and javap shows
    `GameTestServer` overrides `initServer` but not `runServer`, on both versions.
  - Forge and NeoForge call `ServerLifecycleHooks.handleServerStarted` in `runServer` right after `initServer`
    (javap). That is before `buildServerStatus` and the first `tickServer`, so before any player.
- With that event:
  - the game tests would prove the hook on all four loaders;
  - the first-use path would be only a defence;
  - the Fabric hook would not need the dedicated-server step for its proof.
- The design binds `SERVER_STARTING`, so the code is right as it stands.
- Fix: none in this task. A question for the design owner: is removing the first-use machinery (its WARN, the
  per-loader counts, the dependence on Task 7) worth a design change?

### Cannot verify

- No Gradle build, JUnit, game test, dedicated or integrated server ran.
  - The counts and passes rest on the implementer's result files and logs in `versions/*/build`, whose timestamps fit
    the final tree.
  - The Fabric hook in a dedicated or integrated server, the `client | 1` line and the second-world behaviour rest only
    on the Architectury and Fabric API sources and on javap.
- No automated check at this commit shows that the hook resolves the configured id. Every game-test server runs with
  the default, so a hook that ignored the config would still give iron and no WARN. The first proof is plan Task 7
  Step 5: the dedicated server with `minecraft:no_such_item`, which greps for exactly one WARN and no first-use WARN.
  That covers it.
- E3 comes from a scratch compile against Gson 2.10. Gson 2.10.1 (1.21.1) has the same string adapter; not run.
- E4 rests on the Fabric API and Architectury sources and on javap; no server ran with `SERVER_STARTED`.
- The commit's SSH signature is present but not checked cryptographically: there is no allowed-signers file here.
- Already ruled, not raised:
  - `GameTestKit`'s class list without `RepairGameTests`: Task 3, ruling B10.
  - README's "256 test": Task 8, plan Decision 16.
  - The producer field's second alternative: the plan's text verbatim, true from Task 3.
  - 421 instead of the plan's 423: ruling B12.

### Assessment: Approved

The task does what the brief and §19 ask, on the four variants. The logs show:
- the hook on Forge and NeoForge;
- the fallback and its caching on Fabric;
- the right WARN counts.

The tests check real behaviour. E1-E3 are documentation wording, and E4 is a design note; none blocks Task 3. E1 and
E2 can go in a small fix commit, or into the ledger for Task 8 (`tools/README.md`) and Task 3 (the touched Javadoc).
