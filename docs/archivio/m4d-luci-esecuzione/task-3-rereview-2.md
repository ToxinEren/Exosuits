### Finding Verdicts

**B2, render-distance part (`docs/test-in-gioco/m4d-grafica.md:135`): ADDRESSED.**
- The setting is still the step's own:
  - "Visibilità" at 2 chunks;
  - `/tp @s 0.5 -60 -6.5 0 0`, 11 blocks from the frames;
  - S held to walk backward to the fog at about 30 blocks.
- The old claim is gone: "spariscono **insieme ai telai**, e nessuna luce resta sospesa dove un telaio non si vede più".
- `:135` now says, in this order:
  - frames and lights fade together;
  - right at the edge a light may stay visible a moment longer than its frame's dark body, as a dim red dot, while the body sinks into the dark fog, and that is fine;
  - to tell, walk back a few more blocks: the dot must go too, and in the end nothing of the frames or their lights is left;
  - wrong is only a light that stays once the frame is fully gone.
- This is the finding's sentence, with the "how to tell" test the round's decision asked for.
- It matches the round-1 shots. I re-sampled them:
  - `b2-bordo-60`: 464,279 = (120,22,18);
  - `b2-bordo-63`: 484,275-276 = (35,13,18), on fog of about (12,15,20);
  - `look/bordo.png`: nothing is left at 66.
- No 2-chunk run exists, by the round's decision. The verdict rests on the text and on those 4-chunk shots.
- The old claim does not appear anywhere else in the checklist.
  - I grepped for `nebbia|sospes|insieme ai telai|distanza di disegno`.
  - The only hits are `:65` (a topic list), `:135`, and `:205` (what to annotate).

**New breakage 1 of fix round 1 (Important, `m4d-grafica.md:208`, which `:183` points to): NOT ADDRESSED on the two Fabric variants. It is ADDRESSED on Forge and NeoForge.**

What changed:
- `:208` now searches `-Pattern 'exoframe','geckolib','mixin'`.
- It says a line names the mod if it contains `exoframe` in any form: the logger, the id, or the classes.
- It adds a rule for trace lines.
- `:183` uses the same words.
- This is the fix the finding prescribed.

Cloud logs (Loom dev runs): the mod's lines are found.
- `m3b-n21/server.log` and `m3b-fa21/server.log`: the new pattern matches 8 of 8 mod-logger lines; the old one matched 1 of 8.
- `m4a-n21/client.log` and `m4a-fa21/client.log`: 1 of 1.
- Six synthetic lines built from the mod's own error calls, in both formats: 6 matched by the new pattern, 2 by the old.

On the PC, Forge and NeoForge: closed.
- `fmlloader-1.20.1-47.4.29.jar` and FancyModLoader `loader-4.0.45.jar` each ship a `log4j2.xml`.
- Its `latest.log` pattern is `[%d{ddMMMyyyy HH:mm:ss.SSS}] [%t/%level] [%logger/%markerSimpleName]: ...`.
- The cloud `m4a-f20` and `m4a-n21` `client.log` files switch to that form after the first ModLauncher lines. Each `client.log` is a copy of the client's `latest.log` (`tools/client/client_shot.sh:462`).
- From those two facts I infer that the PC also shows `[Redstone Exoframes/]`. I did not run a production Forge or NeoForge log. If the inference were wrong, the gap would only be wider.

On the PC, Fabric: open.
- The `(Redstone Exoframes)` form exists only in Loom's dev config. Its `latest.log` appender is `.gradle/loom-cache/projects/1.21.1-fabric/log4j.xml:35`: `[%d{HH:mm:ss}] [%t/%level] (%logger{1}) %msg{nolookups}%n`.
- On the PC, the log config comes from the launcher. `m1-setup.md` names no launcher, so the next point holds for a launcher that applies the version JSON's "logging" entry, as the official one does:
  - The "logging" entry of the 1.20.1 and 1.21.1 version JSONs (`~/.gradle/caches/fabric-loom/<v>/mojang_minecraft_info.json`) passes `-Dlog4j.configurationFile` with `client-1.12.xml`.
  - I fetched that file (sha1 `bd65e7d2e3c237be76cfbef4c2405033d7f91521`, as in the JSON).
  - Its `latest.log` pattern is `[%d{HH:mm:ss}] [%t/%level]: %msg{nolookups}%n`, with no logger name.
- Whatever the launcher, nothing on the Fabric side adds a logger name:
  - Fabric Loader 0.20.1 (the version in `m1-setup.md:49,51`) sets no log config of its own: the strings `configurationFile` and `PatternLayout` appear nowhere in its jar.
  - The client jars (sha1 equal to Mojang's) hold no `log4j2.xml`.
- Effect on the two Fabric variants on the PC:
  - `:208` says "fra parentesi tonde su Fabric, `(Redstone Exoframes)`". That is false there.
  - A mod line logged with a throwable is still found. Its `at com.toxineren.exoframes...` frames match, and the new trace rule leads to the ERROR line.
  - A mod line with no trace and without the word matches nothing. This is the finding's "An error logged without a trace matches nothing at all". Examples:
    - `src/main/java/com/toxineren/exoframes/frame/ClientRules.java:91`: "Received client rule {} = {} out of range, using {}";
    - `frame/FrameFitting.java:141`: "Cannot unmount {} from frame {}: {}";
    - `command/ExoframeCommand.java:410`: "Frame {} removed by {}; ...".
- Fix: on Fabric the search cannot key on the mod's name.
  - Correct the Fabric sentence.
  - On Fabric, ask for every ERROR and WARN line, for example `Select-String -Path logs\latest.log -Pattern '/ERROR\]','/WARN\]'`.

The Minor quoted in the same block (the effect icon, `:131-132`) is unchanged by the fix. The round's decisions defer it to the final review, so it is not counted here.

**Tests.**
- The fix report shows these checks with their output:
  - `git diff --check`: exit 0;
  - `bash tools/check_sources.sh`: `OK sources`, exit 0;
  - the names grep on the added lines: exit 1 (no line);
  - the new pattern on `m3b-n21/server.log` and `m3b-fa21/server.log`, with the command and the matching lines;
  - five synthetic lines: 5 matches for the new pattern, 0 for the old.
- It describes the client logs in prose only, without command output. I re-ran the pattern on both client logs; the counts are above.
- What I ran myself:
  - The review diff is byte-identical to `git diff -U10 f31eb9d ef5b001 -- docs/test-in-gioco/m4d-grafica.md` (`cmp`).
  - `ef5b001` touches only that file (+3 −3); `e79ee5a` touches only `docs/memoria`.
  - `git diff --check f31eb9d ef5b001`: exit 0.
  - The working tree is clean.

### New Breakage in the Fix Diff

1. **Minor: `m4d-grafica.md:208`. The new pattern catches the known Fabric line `No data fixer registered for exoframe`, and `:208` does not call it known.**
   - The line is an ERROR at every start on Fabric:
     - `m4a-fa21/client.log:134`;
     - also in `m4a-fa20/client.log` and `m3b-fa21/server.log`.
   - On `m4a-fa21/client.log` the new pattern matches it once; the old pattern did not match it.
   - These call it known and harmless:
     - `tools/log_allowlist.txt:50-53`;
     - `m3a-vedere-il-telaio.md:5`;
     - `m3b-entrare-e-uscire.md:71`;
     - `m3c-giocarci.md:161`.
   - The assistant will report it in every Fabric session. No step's outcome depends on it.
   - Fix: add the sentence of `m3b-entrare-e-uscire.md:71`.
2. **Minor: `m4d-grafica.md:208`. The trace-line test does not fit the log.**
   - The test reads "comincia, dopo qualche spazio, con `at` o con `Caused by`".
   - In the log, `Caused by` starts at column 0 (`m4a-f20/client.log:50`).
   - So does the exception line (`:39`). The rule leaves it among "le altre ... non contano".
   - The gap is narrow: a trace from the mod's code also has an `at com.toxineren.exoframes...` frame.
   - Fix: define trace lines as `tools/check_log.py:11-12` does: the lines with no level that follow an ERROR or WARN line (the exception, `at ...`, `Caused by`, `... N more`).

Wording of the 3 added lines:
- Italian, with 13 ASCII apostrophes and no typographic quotes.
- The only non-ASCII characters are à, é, è, È, ò, ù and →.
- No model, vendor, plan, task, ledger, review or ruling.
- `com.toxineren.exoframes` is the code's package name, already in `README.md` and `docs/compat.md`.

### Out-of-Scope Observations

- `docs/memoria/trappole.md:77` (coordinator commit `e79ee5a`, not part of the task) has the same error.
  - It gives the Fabric form `(Redstone Exoframes)` and adds "Vale anche per le checklist PC".
  - That is false on the PC's Fabric logs, for the reason given in the second verdict.
  - Later PC checklists would inherit the wrong premise.

### Verdict

**Fix round:** Findings remain open.
- Open: the log search at `m4d-grafica.md:208` (and `:183`), on the two Fabric variants.
  - The fix followed what the finding prescribed. The finding's premise holds only for the cloud.
  - The `(Redstone Exoframes)` form is dev-only (Loom). The PC's Fabric log has no logger name, with the launcher config the version JSON names.
  - So mod ERROR/WARN lines that have no trace and lack `exoframe` are still missed. Lines with a trace are found through the new trace rule.
  - The sentence describing the Fabric log format is false on the PC.
- B2, render-distance part: ADDRESSED.
- New breakage: none Critical or Important; two Minors at `:208`.
