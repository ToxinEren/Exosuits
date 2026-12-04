### Finding Verdicts

**A1: ADDRESSED.**
- `docs/test-in-gioco/m4d-grafica.md:183` now closes step 14 with `Select-String -Path logs\latest.log -Pattern 'Suit rendering failed','Suit geometry has no bones'`, before step 15's "Esci dal gioco" (`:184`). It asks for the full lines with their trace and points to the ERROR/WARN lines.
- `:208` asks for the ERROR/WARN lines "di ogni sessione di gioco" and says when to look: the end of step 14, each try of step 15, and step 17. It also says where earlier logs stay: in `logs`, compressed, with the date in the name.
- So the log of steps 1-14 is now searched before step 15 relaunches.
- The command that `:208` adds has a defect of its own: see New Breakage 1.

**A2: ADDRESSED.**
- `:191` adds the branch for a group of mods that does not start:
  - note the group and the loader's message;
  - add the mods the loader says are missing, or split the group;
  - go on with the groups that start.
- The pairs appear only as examples (Iris/Sodium, Oculus/Embeddium, EMF/ETF, OptiFine "in una prova a parte"), and "Vale anche per le prove con una mod alla volta".
- `:189` adds "con le mod che chiede" to the one-at-a-time loop.
- `:206` asks for the groups that did not start, each with the loader's message. `:207` limits the crash-report item to the mod with its dependencies.
- See New Breakage 3.

**A3: ADDRESSED.** `tools/client/README.md:215` now ends the not-proved list with "un pacchetto di risorse che ridipinge la tuta (la checklist ne scrive la regola, non lo prova)", the finding's wording. The checklist states the rule only (`m4d-grafica.md:20`).

**B1: ADDRESSED.**
- **Text.** `:125` defines "le due viste":
  - F5 from behind: the suit's back with the cell; the frames are hidden, and at most the bare frame's small top lamp peeks over the left shoulder;
  - F5 twice: first person, the two frames 6 blocks ahead, lit, the bare frame on the left.

  Both views are checked before F3+T and after each of the three reloads, with a screenshot of each view after each reload. The step ends in first person, which the "Premi F5 (da dietro)" of step 9 (`:126`) expects.
- **Shot `b1-passo8-terza`.** Lamp-red mask (r > 0.2, g and b < 0.45 r, over `960x440+0+0`): 12 clusters. All of them are the suit's cell and its two upper lamps (`17x12+389+301`, `16x12+555+301`), except `5x3+335+220` (15 px), above the suit's left shoulder: the bare frame's top lamp. Nothing else of either frame shows. This is what the text says.
- **Shot `b1-passo8-prima`.** Both frames 6 blocks ahead, lit, the bare frame on the left, as the text says.

**B2, blindness part: ADDRESSED.**
- **Text.**
  - `:131` (in the tank): the scene goes black. The suit is nearer than the 5 blocks where the blindness fog turns fully black, so it darkens and stays barely visible, and the cell stays a dim red on the suit. Only these are wrong: a light as bright as without the effect, a light away from the suit, or a hole.
  - `:132` (out of the water): the same.
  - `:134` adds the clean vanishing test: first person, frames at 8 blocks, "nessun puntino rosso o verde". It names what stays: the HUD with the vignette glints, the crosshair, the arm, and the effect icon at the top right. After `effect clear` the frames come back lit.
  - The header at `:130` and the count at `:137` follow the new order: four scenes in third person, two in first person, six screenshots.
- **Shots.**
  - `b2-acqua-cecita-terza`: the scene black except dim blue underwater dots (e.g. 20,20,54). No pixel with luminance over 25 lies off the suit, the icon and the HUD. The suit is barely visible, the cell a dim red on it.
  - `b2-cecita-terza`: the suit dark, the cell and the upper lamps dim red on it. All lamp-red clusters are on the suit, except the icon.
  - `b2-cecita-prima-8` and `b2-cecita-prima-6`: black, with the HUD, the glints, the crosshair, the arm and the icon. Their only lamp-red cluster is the icon (`24x24+922+66`, 136 px).
  - `b2-prima-6-senza`: the frames back, lit.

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

**B8: ADDRESSED.**
- **Text.**
  - `:138` starts step 11 with `/tp @s 0.5 -60 -1.5 180 0` (facing north) before the `/fill`. The camera behind is then at Z 2.5, with both frames (Z 4.5) behind it.
  - `:138` also describes the third-person view (the suit's back, cell lit, the dark wall beyond, no frame) and adds the W fix.
  - `:140`: in spectator mode the screen stays dark, with at most the chat line of the mode change.
- **Shots.**
  - `b8-spettatore` (the old command): the frames' lamps where the suit stood, the finding's defect.
  - `b8-terza-nord`: the suit's back with the cell and the wall, no frame.
  - `b8-invisibile-nord`: the suit and its lamps stay.
  - `b8-spettatore-nord`: an empty dark room with only the chat line, 0 lamp-red pixels.

**Tests.**
- The fix report shows its covering checks with their output:
  - `git diff --check`: exit 0;
  - `bash tools/check_sources.sh`: `OK sources`, exit 0;
  - the names grep on the added lines: exit 1 (no line);
  - `git diff --cached --check`: clean.
- It also shows the real-client run: `exit=1 seconds=149`, stopping on the expected 33-colour `b8-spettatore-nord`.
- What I checked myself:
  - the run left 20 PNGs, and its `client.log` has 0 `Suit rendering failed` / `Suit geometry has no bones` lines (counted);
  - in the 20 added lines: ASCII apostrophes and no typographic quotes; the only non-ASCII characters are Italian accented letters and "→";
  - no plan, task, ledger, review, ruling, model, vendor or personal name ("in primo piano" is the Italian phrase).

### New Breakage in the Fix Diff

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
   - In those views the icon at the top right is lamp-red: 136 px in `24x24+922+66`, in both `b2-cecita-terza` and `b2-acqua-cecita-terza`.
   - `:134` names it; `:131` should too, for example "l'icona dell'effetto in alto a destra è del gioco base".
3. **Minor: `m4d-grafica.md:191` with `:207`. A group of mods with which the game closes during start-up is called "non è un errore della mod", and its crash report is not asked for.**
   - A crash has no loader message to note, and `:207` now asks for the crash report only for the mod with its dependencies.
   - The mod's own client mixins are a plausible failing side next to a renderer mod: `src/main/resources-mc1.20.1/redstone_exoframes.mixins.json` and `-mc1.21.1/` list `PlayerRendererMixin`, `ItemInHandLayerMixin` and `LivingEntityCullingMixin`, with `"defaultRequire": 1`.
   - Fix: ask for the crash report's description when the game closes, and for the whole report when it names `redstone_exoframes` or `com.toxineren`.

### Out-of-Scope Observations

- `m4d-grafica.md:130`, the tank sentences, and the `/tp` of `:132`, both unchanged: in `b2-acqua-terza` and `b2-acqua-cecita-terza` the suit is turned about 45 degrees after the `/tp`. This is the body lagging the head that steps 3, 8, 9 and 11 warn about, and those two places have no W fix. It is harmless for the current wording, but the view is not quite "da dietro". Non-blocking.

### Verdict

**Fix round:** Findings remain open.
- B2, render-distance part (`m4d-grafica.md:135`): NOT ADDRESSED.
- New Important breakage at `m4d-grafica.md:208`: the log pattern misses the mod's own ERROR/WARN lines.
