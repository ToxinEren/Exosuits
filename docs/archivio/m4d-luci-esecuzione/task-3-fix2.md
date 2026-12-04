# Task 3, fix round 2 (FIX_BASE f31eb9d)

The scoped re-review of fix round 1 is back (full text: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-rereview-1.md). A1, A2, A3, B1, B8 and the blindness part of B2 are ADDRESSED. Two findings stay open; fix them on branch m4-stazione, commit, do not push.

## The two open findings, verbatim from the re-review

### B2, the render-distance part (m4d-grafica.md:135)

**B2, render-distance part: NOT ADDRESSED.**
- `:135` keeps "le loro luci si velano e spariscono **insieme ai telai**, e nessuna luce resta sospesa dove un telaio non si vede più". The only change is dropping the leading F5s.
- The report calls the claim not reproduced ("at 63 blocks a faint silhouette and no lamp pixel"). That rests on the `luci` count, whose mask needs r > 0.2 (`tools/client/arm_measure.sh:133-134`), so it cannot see a fogged lamp.
- The pixels of the same shots show the finding's case:
  - `b2-bordo-60`: a clear lamp at 464,279 (120,22,18), with both frame bodies visible.
  - `b2-bordo-63`: the fog is (9,10,18), and the frame bodies stand only 4-9 levels above it (13-15, 14-16, 24-27). The Rottame frame's chest bars still leave a dim red 1x2 px at 484,275-276 (35,13,18), the strongest contrast left where the frames stand.
  - `b2-bordo-66`: nothing.
- So the lamp outlasts the frame body for a moment, but never outlasts the frame. That is the finding's claim, and `:135` tells the assistant to report it as a failure.
- The run is also not the step's setting. It used 4 chunks with teleport stills (client `renderDistance:4`, server `view-distance=4`, fog at 57.6-64 blocks). The step asks for 2 chunks and walking backward, where the frames are about twice as large on screen in the fog band.
- Still needed is the finding's sentence: the lamps may outlast the frame body for a moment; wrong is a lamp that stays once the frame is fully gone.


### New breakage of fix round 1 (Important): m4d-grafica.md:208, which :183 points to

1. **Important: `m4d-grafica.md:208`, which `:183` points to. The new `Select-String` cannot find the mod's own ERROR/WARN lines.**
   - **Where the mod logs.** It logs under the logger "Redstone Exoframes" (`src/main/java/com/toxineren/exoframes/RedstoneExoframes.java:52`). In the cloud client logs that shows as `[Redstone Exoframes/]` on Forge and NeoForge and `(Redstone Exoframes)` on Fabric.
   - **What its messages say.** Its ERROR/WARN messages do not contain the id: for example `SuitDraw.java:85` "Suit rendering failed with ...", `HudKeys.java:81` "Suit HUD keys failed with ...", `StationMenu.java:357` "Station view update failed for player ...".
   - **What the pattern matches.** `-Pattern 'redstone_exoframes','geckolib','mixin'` matches none of these lines, even case-insensitively. A `grep -iE` with the same three patterns over five synthetic ERROR/WARN lines in both formats matched none of them.
   - **Effect.**
     - "mostra le righe che li nominano" is false for the mod's own lines.
     - An assistant following the letter reports no mod ERROR/WARN line for a session that had one. That is the "any ERROR or WARN that names the mod" part of A1's failure scenario.
     - A stack-trace frame that names the module may match, but it carries no level, so "riporta quelle con `ERROR` o `WARN`" drops it. An error logged without a trace matches nothing at all.
     - Only the two render strings are still caught, by the two-string search.
   - **Fix.** Add `'exoframe'` to the pattern. It matches the logger, the id and `com.toxineren.exoframes`, as `tools/check_log.py:12-14` does.
2. **Minor: `m4d-grafica.md:131-132`. The effect icon is not named in the two third-person blindness scenes.**
   - The rewritten text makes "una luce lontana dalla tuta" a failure.

## Decisions

- B2 render distance: write the finding's sentence into step 10's render-distance scene: near the edge the lamps may outlast the frame's body for a moment, as a dim dot, while the body sinks into the dark fog; what is wrong is a lamp that stays once the frame is fully gone (say how the assistant tells: for example, keep walking a few blocks more until nothing is left). Keep the step's own setting (2 chunks, walking backward). A new client run is not required; if you make one, use the step's setting.
- The log pattern: `exoframe` in the pattern, as tools/check_log.py does ("exoframe" in any form: the logger "Redstone Exoframes", the id redstone_exoframes, the classes com.toxineren.exoframes); the words that say which lines name the mod must say the same. Fix every place in m4d-grafica.md that names the mod for a log search the same way (:183, :208 and any other).
- The re-review's two Minor items (the effect icon in the third-person blindness scenes; a crash with a group of mods) and its out-of-scope observation (the tank's /tp leaves the suit turned) are deferred to the final whole-branch review. Leave them, except where a sentence you rewrite contains one: then write it right and say so in the fix report.

## Rules and covering checks

As in fix round 1 (task-3-fix1.md, "Rules" and "Covering checks"), with FIX_BASE f31eb9d in the names grep (`git diff f31eb9d -U0 | grep '^+' | ...`). Add one check: the new log pattern, as a case-insensitive grep (PowerShell's Select-String is case-insensitive by default), matches the mod's own lines in a real client log of each format: a Forge or NeoForge log (`[Redstone Exoframes/]`) and a Fabric log (`(Redstone Exoframes)`) from your run folders; show the command and the matching lines.

Commit message in Italian, for example "docs: m4d-grafica.md, il bordo della distanza di disegno e la ricerca delle righe della mod nel log", ending with the two attribution lines.

## Report

Append a section "## Fix round 2" to /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-report.md: for each of the two findings what changed with file:line; the covering checks with their outputs; the commit. Then reply with only: status, commit, one line on the checks, concerns.
