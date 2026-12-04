# Task 3, fix round 3 (FIX_BASE ef5b001)

The scoped re-review of fix round 2 is back (full text: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-rereview-2.md). B2's render-distance part is ADDRESSED. The log search is ADDRESSED on Forge and NeoForge but NOT on the two Fabric variants, because on the PC the game's log has no logger name on Fabric. Fix it on branch m4-stazione, commit, do not push. This is the last round with you.

## The open finding, verbatim from the re-review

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


## Two Minor items of the same sentence (:208), verbatim: fix them in the sentence you rewrite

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

## Decisions

- The coordinator confirmed the premise: the version files of 1.20.1 and 1.21.1 (the Loom cache's mojang_minecraft_info.json) give the client `-Dlog4j.configurationFile` with `client-1.12.xml`, whose pattern has no logger name; the cloud's `(Redstone Exoframes)` comes from Loom's own development config.
- One rule for the four variants, so the assistant does not need to know which format its log has: report every `ERROR` and `WARN` line of each session, with the lines that follow it without a level (the exception, `at ...`, `Caused by`, `... N more`), as tools/check_log.py:11-12 defines a trace. A command that works on both formats, for example `Select-String -Path logs\latest.log -Pattern '/ERROR\]','/WARN\]' -Context 0,<n>`, with the reason in a few words (on Fabric the log does not say which mod wrote a line).
- Name the known, harmless lines so they are reported but not read as failures: take them from tools/log_allowlist.txt and the earlier checklists (the Fabric "No data fixer registered for exoframe" line of m3b-entrare-e-uscire.md:71, and any other the allowlist calls harmless on a client).
- Remove the false sentence that Fabric writes `(Redstone Exoframes)`. Keep "di ogni sessione di gioco" and the moments to look (before every "Esci dal gioco" with the new jars), and keep the two-string search of steps 1, 8, 14, 15 and 17 (it searches the message text, which every format has).
- Every place in m4d-grafica.md that tells the assistant which log lines to report must say the same (:183, :208 and any other).

## Rules and covering checks

As in fix round 1 (task-3-fix1.md, "Rules" and "Covering checks"), with FIX_BASE ef5b001 in the names grep. Replace the log-pattern check with: the new pattern, as a case-insensitive grep, finds every ERROR and WARN line in a real NeoForge or Forge client log from your run folders and in a Fabric one, and in a few synthetic lines written in the PC's vanilla format `[HH:mm:ss] [Render thread/WARN]: message` and `[HH:mm:ss] [Render thread/ERROR]: message` followed by a trace; show the commands and the counts.

Commit message in Italian, for example "docs: m4d-grafica.md, tutte le righe ERROR e WARN del log, con quelle note", ending with the two attribution lines.

## Report

Append a section "## Fix round 3" to /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-report.md: what changed with file:line; the covering checks with their outputs; the commit. Then reply with only: status, commit, one line on the checks, concerns.
