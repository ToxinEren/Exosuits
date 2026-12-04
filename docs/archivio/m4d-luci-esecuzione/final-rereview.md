### Finding Verdicts

- **F1: ADDRESSED.**
  - `README.md:38`: the `m4d_shots.sh` clause comes after the `m4c_shots.sh` one, verbatim.
  - The `arm_measure.sh` sentence now reads "del braccio, della stazione, dell'HUD e delle luci" and ends "…, i pixel rosso lampada, i pixel chiari".
  - `README.md:60`: the `m4d-grafica.md` entry is appended verbatim.
  - `tools/README.md:6-7`: `m4d_shots.sh` comes after `m4c_shots.sh`.
  - The optional `README.md:9` sentence is added (Scostamento 8, checked below).
  - Check: "nove controlli" and "circa quattro minuti" agree with `m4d-grafica.md:36` and `tools/client/README.md:265` (249 s and 237 s).
- **F2: ADDRESSED.**
  - `m4d-grafica.md:138`: the new title.
  - `:140`: the new bullet, between invisibility (`:139`) and spectator (`:141`). It asserts the lamps lit, then asks to note and screenshot.
  - `:65`: "la **Luminescenza**" is added.
  - `:206`: "11 (che cosa si vede attorno alla tuta con la Luminescenza)" is added.
  - The added description (a thin white outline and the effect icon) matches the shots, re-measured with `arm_measure.sh`:
    - `n21/f2-luminescenza.png`: luci 4083, the same as `f2-terza.png` and `f2-invisibile.png` (both 4083); a white outline along the suit; the icon at the top right.
    - `f2-luminescenza-fronte.png`: chest bars and visor lit. Luci 311 is the three bars (114+91+91) plus 15 px of the bare frame's lamp; chiari 42 in `80x12+440+266`.
  - The run itself: 0 lines with either search string in `client.log` and `gradle-client.log`; `log-check.txt` is empty; `n21.out` ends `exit=0`.
  - The label `effect.minecraft.glowing` is "Luminescenza"/"Glowing" in both versions' language files.
- **L93: ADDRESSED.**
  - `SuitDraw.java:16-19`: the fix list's text, with "cio'".
  - `SuitDraw.java:88-89`: "Suit rendering failed with {}; the suit may be missing or incomplete (logged once until the entity renderers are reloaded)". The prefix is unchanged.
  - `FirstPersonArm.java:186-188`: the parenthesis follows the error-case "il gioco disegna il suo braccio".
  - `SuitRendererImpl.java:177`: "; la tuta resta, senza le luci o con una parte di esse".
  - `git grep` at 83e1482 finds no "is not drawn" and no bare "prosegue senza la tuta" in src, docs or tools.
  - The other `logFailureOnce` callers (`ExoframeEntityRenderer.java:92`, `SuitLayer.java:75`) are view-decoding failures, where "missing" is the true case.
- **L98 (first half): ADDRESSED.** `docs/compat.md:200`: the parenthetical is verbatim.
- **L116: ADDRESSED.**
  - `m4d-grafica.md:63`: "Sofisticata" twice, and "("Favolosa!", "Fabulous!")".
  - `:103` and `:115`: "Sofisticata".
  - `:72`: ", "Limite frequenza: No" in italiano".
  - No "Dettagliata" is left in the file.
  - Labels checked in the 1.20.1 and 1.21.1 `it_it.json`:
    - `options.graphics.fancy` = "Sofisticata";
    - `options.graphics.fabulous` = "Favolosa!";
    - `options.framerateLimit` = "Limite frequenza";
    - `options.framerateLimit.max` = "No".
- **L122: ADDRESSED.**
  - `m4d-grafica.md:195`: "(Open to LAN → Allow Cheats: ON, su 1.21.1 Allow Commands: ON → Start LAN World)".
  - `selectWorld.allowCommands.new` = "Allow Commands" exists only in the 1.21.1 `en_us.json`.
- **L133: ADDRESSED.**
  - `m4d-grafica.md:192`: the replacement is verbatim, followed by the unchanged "poi aggiungi le mod …".
  - `:207`: the addition is verbatim.
- **L117: ADDRESSED.**
  - `:114` (step 2), `:115` (step 3, both its `/tp` and the W-fix `/tp`) and `:186` (step 15) use `0 15`. Steps 4-5 inherit the pose.
  - `l117-buio-retro.png` against `m4d-screenshot/1.21.1-neoforge-buio-retro.png`: 4 px differ. Luci is 2771 in `152x125+404+310` on both.
  - `l117-buio-fronte.png` against `-buio-fronte.png`: 255 px differ. Luci is 209 in `22x24+556+349` on both.
  - The old pitch 0 (`l117-buio-retro-p0.png`) gives luci 4083 in a taller box.
- **L118: ADDRESSED.**
  - `:115`: the crooked-body check comes right after the first F5, and "Fai uno screenshot." follows each view.
  - "Premi F5 (la prima persona)" is the last F5, so step 4 (`:116`, "Premi F5 due volte (di fronte)") still starts from first person.
- **L119: ADDRESSED.**
  - `:119`: the "non contano" list ends "e, in avventura, le barre del gioco base sopra la barra degli oggetti: l'armatura, i cuori rossi, la fame e l'esperienza".
  - `l119-avventura.png` shows the red hearts, the food and the empty XP bar. The armour row there is under the chat line.
  - The armour row is seen in survival (`l120-p55.png`). That adventure draws it too is reasoned, as the report says.
- **L120: ADDRESSED.**
  - `:144`: the `/tp` before the wear is `0.5 -60 9.5 0 55`, with the reason.
  - `:145`: the bullet starts "con il mirino sul fronte della stazione, sotto il telaio", with the "Sei già dentro un telaio" fallback.
  - `l120-p55.png` has the crosshair on the station front, below the frame. `l120-p55-clic.png` shows the screen open. `l120-p30-clic.png` shows "You are already inside an exoframe".
  - The checklist's order (pitch set, then the wear) is sound: `frame/DebugWear.java` has no teleport or rotation call, only `refreshDimensions()` at `:76`.
  - Geometry: the suited eye is at y −57.33. At z 11.0 the ray is at y −59.47, inside the station (−60 to −59) and before the frame's box, which starts at z 11.1.
- **L121: ADDRESSED.**
  - `:69` (point A): the jars go in their own folder `jar-4d` (`-D jar-4d`, or copied from `build/libs/all/`), then `check_jars.sh <cartella jar-4d>`. The script takes the folder as `$1` (`tools/check_jars.sh:20`).
  - `:71` (point B): the old jar goes in `jar-prima-4d`. On a restart: quit, swap the jar, restart, delete `telai-4d` from the world list, then make a new world.
    - The labels "Elimina" and "Vuoi davvero eliminare questo mondo?" are `selectWorld.delete`, `.deleteQuestion` and `.deleteButton`, in both versions' `it_it.json` and `en_us.json`.
    - Only one `telai-4d` exists at any time, so steps 13 (`:152`) and 15 (`:187`) open the right world.
  - `:101` (point C): the jar comes from `jar-4d`.
  - `:115` (step 3): a `Get-FileHash` comparison before noting non OK, and the redo without the `/fill`.
- **L123: ADDRESSED.**
  - `:146` now has the 1.20.1 spill sentence.
  - `scratchpad/t3/m3d-f20/inventario.png` (1.20.1-forge) shows the suit above the window and over the armour slots.
- **L132: ADDRESSED.**
  - `:131`: "In alto a destra c'è l'icona dell'effetto, del gioco base (un occhio barrato di rosso): non è una luce."
  - `:132`: "e in alto a destra l'icona dell'effetto".
  - In `l132-vasca-cecita.png` and `l132-fuori-cecita.png` the icon is an eye crossed by a red stroke, at the top right.
- **L134: ADDRESSED.**
  - `:130`: the tank's W fix, with the tank's `/tp`. `:132`: the W fix out of the water.
  - `l134-vasca.png` and `l134-fuori.png` show the suit turned about 45 degrees; `l134-vasca-w.png` and `l134-fuori-w.png` show it square from behind.
- **L146: ADDRESSED.** `:209`: "…, ciascuna dopo il nome del file e il numero della riga (`logs\latest.log:<numero>:`): la regola del `[` vale per il testo del log che viene dopo questo prefisso." The PowerShell output format is modelled; PowerShell was not run.

### New Breakage in the Fix Diff

None.

Checks run:
- **The package is the range.** `git diff -U10 a59f764 83e1482` excluding `docs/memoria` is identical to the package's diff section (480 lines each). `git diff --check` on the range is clean.
- **Java.**
  - Every added line is at most 120 characters.
  - The apostrophes are ASCII ("cio'", "entita'", "e'", "com'era").
  - The only non-ASCII character added is "§" in "(design M4 §16)". That is the fix list's own text, and these files already use "§".
  - The log call still starts with "Suit rendering failed" (`SuitDraw.java:88`).
- **Scostamenti.**
  1. `SuitDraw.java:78-79`: "si salta il resto del disegno della tuta e si avvisa" is true for a failure in either pass.
  2. `SuitLayer.java:23-25`: the class Javadoc now matches `SuitDraw`'s. Javadoc only.
  3. The step 2 W fix (`:114`) has the same form as steps 3 and 8-11. The run did not exercise it (the body was already straight).
  4. The world-deletion path and labels are confirmed in the language files. `Get-FileHash <wildcard path> | Format-List` is valid PowerShell; not run.
  5. The armour bar is in the list by reasoning (L119 above).
  6. The outline description matches the shots (F2 above).
  7. The command order of step 12 is sound (L120 above).
  8. The `README.md:9` sentence holds:
     - the design names the part "4d — La grafica" (`2026-11-19-m4-stazione-design.md:456`);
     - the head note is at `m4c-hud.md:11`;
     - `m4d-grafica.md:225` makes the same split (lamps in this checklist, station and HUD graphics in `m4a-stazione.md` and the `m4c-hud.md` head note).
  9. Step 3's redo goes back into the saved world, where the room exists; a second `fill … hollow` would change nothing and report an error.
  10. Step 15 at pitch 15 with the W fix (`:186`) matches step 3.
- **Flow.** Every changed step still follows from the one before it:
  - A, then B, then C;
  - step 2, then 3 (with its redo), then 4-5;
  - step 7;
  - step 10's tank and out-of-water scenes;
  - step 11: invisibility, effect cleared, Luminescenza, effect cleared, then spectator;
  - step 12: the `/tp`, the wear, survival, the scale loop;
  - steps 15 and 16;
  - "Cosa riportare".
- **Wording.**
  - The project's names check (the ROT13 list in `regole.md`) prints nothing over all 65 added lines.
  - No plan, task, ledger, review or ruling word appears in the 43 added lines outside the design. The only hit, "un registro sul server" on `README.md:9`, is the frames' save file, in text that was already there.
  - No personal data.

### Design §18

- **Placement: as the final review's triage put each item.**
  - Under "Al prossimo cambio di `m4d_shots.sh` o di `arm_measure.sh`": L61 (`:748`), L64 (`:749`), L90 (`:750`) and L74 (`:751`). L66 (`:752`) is there too, with "`m4a_shots.sh` fa lo stesso: si sistemano insieme".
  - L135 (`:753`): at the next edit of the older checklists (4b for `m4a-stazione.md`).
  - L89 (`:754`): at the next touch of `tools/art/README.md`.
  - L91 (`:746`): an M5 item, with the `compat.md` limit.
  - The CI note: `:762`. The red row: `:761`.
- **Contents checked against the ledger** (`progress.md` L61, L64, L66, L74, L89, L90, L91, L135) **and the sources:**
  - The `arm_measure.sh` colours, 719 and 350, 2745/2756/1370, the two `unset` lines (`m4d_shots.sh:96`, `:99`), `M4D_SOLO_CONTROLLI` and the client README row (`tools/client/README.md:251`).
  - "nei posti del suo atlante": the phrase wraps across `tools/art/README.md:47-48`.
  - `client-1.12.xml` (`trappole.md:79`).
- **Minor, `:746`, the M5 bullet: "Su 1.21.1 uno strato che scrive nel buffer che riceve trova il lotto delle luci già chiuso" names the wrong batch.**
  - The buffer every layer receives is the suit's: javap of GeckoLib 4.9.3 `GeoRenderer.applyRenderLayers` passes its `buffer` argument unchanged to each `GeoRenderLayer.render`.
  - `GlowLayer` hands `bufferSource.getBuffer(glow)` only to its own `reRender` (`SuitRendererImpl.java:194`).
  - On 1.21.1 that request is what closes the suit's builder: `docs/compat.md:200` says "chiuso su 1.21.1"; `task-2-review-A.md:112` says "They receive GeckoLib's suit `buffer`, which by then is closed (1.21.1)".
  - Suggested text: "trova chiuso il buffer della tuta che riceve: la richiesta del buffer delle luci lo ha già disegnato".
  - The rest of the bullet is true (ledger L91; `task-2-review-B.md:243-246`): "Not building!", logged once, the game's arm drawn over the suit's every frame, the 1.20.1 vertices going into the next batch with that batch's texture, and bone hiding undone for the lamps.
- **Nit, `:753`.** The quoted "che nominano il mod (`redstone_exoframes`)" paraphrases the files, which say "ogni riga `ERROR` o `WARN` del log che nomina il mod (`redstone_exoframes`), GeckoLib o un mixin" (`m4a-stazione.md:212`, `m4a1-banco.md:160`, `m4c-hud.md:161`). No change needed.
- **Check, `:744`.** "Le carte … sono nel ramo `archivio/m3c-fascicoli`" is prospective.
  - At 83e1482 the archive's `docs/archivio/` has no folder for this unit. `m4d-esecuzione/` holds the station unit's papers (`mappa.md:72`).
  - It becomes true with the archive step of the end of the part (`come-si-fa.md:103-109`).
- **Check, `:761`, the red row is measured as written.**
  - `l117-buio-fronte-p0.png` has 30 px at x 438-467, y 292, all rgb 114,15,8.
  - At pitch 15 the box has luci 0: `l117-buio-fronte.png` and both `*-buio-fronte.png` reference shots have only the 209 px of the chest bars.
  - The `*-buio-telaio.png` references (6 blocks) have only the three bars.
  - "nessun passo della checklist guarda da lì" holds for the F5 views: steps 2-5 and 15 are at pitch 15.
  - Caveat for step 16. If step 15 was done, the viewer still wears the suit (step 15's first bullet is in `prova-4d`). Step 16 then looks at the other suit's front at pitch 0 from 3 blocks, at the suit's eye height.
    - The wave's report reasons from an unsuited viewer.
    - The nearest measured case suggests no row there: `f2-luminescenza-fronte.png` (pitch 0, the camera pulled in to about 3.4 blocks by the wall) has luci 0 under the visor.
    - Step 16 itself is untested.
- **Check: the "Fatti misurati" bullets (`:755-760`) trace to sources.**
  - The frame 8 blocks beyond is hidden: `task-3-fix1.md:60`.
  - Spectator and the blindness distances (6 and 8 blocks, the cell 103,42,42): `progress.md:128`.
  - The dot at the edge of the render distance: `task-3-fix2.md:13-14`, `task-3-rereview-2.md:11-18`.
  - `luci` misses lamps veiled by the fog: `task-3-fix2.md:11`.
  - The 3c runs (9,15-9,38 at 5000 RE; 7,30 at 999 RE before the layer; no check reads that range): `task-3-review-B.md:243-245`.
- **Check: the other claims hold.**
  - "Le tre cose di §17 restano aperte": `git diff --stat 3133512 83e1482` is empty for `tools/art/bench.py`, `tools/client/m4c_shots.sh`, `SuitScaleTest.java` and `GuiMapTest.java`. `GlowMaskTest` loads with `getResourceAsStream` (`:84`), so §17's trigger for `findInRepository` (a third test searching the repository) did not fire.
  - "tre passi" are steps 8, 10 and 11 (`progress.md:128`, `LEGGIMI.md:23`).
  - The CI note agrees with `final-review.md:102` and `:222`.
  - Mentioning "la revisione finale" and "task" follows the design's earlier riporti (`:623`, `:644`, `:682`). The code-comment rule (`regole.md:97`) does not apply to the design.
- **Verdict on §18:** true and placed as the triage says, except one Minor wording error at `:746`. Non-blocking.

### Out-of-Scope Observations

- **`README.md:63`: the plan list lacks M4d.** It ends "(M1, …, M4c, M4a-2)", but `docs/superpowers/plans/2026-12-03-m4d-luci-della-tuta.md` is tracked. `7e33121` and `d0d454b`, the precedents F1 cites, added M4c and M4a-2 to this list. It is the same kind of stale index as F1. Non-blocking, a one-word fix worth folding in before the fast-forward.
- **`m4d-grafica.md:71`: point B's "ricomincia da questo punto" predates the wave.**
  - It re-runs "Le opzioni della misura" (`:72`), whose "annota" would then record values already changed (no frame limit, VSync off, brightness at default) as the ones step 17 restores.
  - It also says "Avvia il gioco" right after the wave's new "riavvia il gioco".
- **`m4d-grafica.md:190`: "rifai le stesse prove con una mod alla volta" predates the wave.** It repeats `:186`'s `/fill … hollow` in a room that already exists: a harmless red "nothing filled" error, the case the wave fixed in step 3.
- **"Dettagliata" for Fancy remains in older files:** `m3a-vedere-il-telaio.md:50` and `:76`, `m3b-entrare-e-uscire.md:54`, and a comment at `tools/client/client_shot.sh:374`.
- **`SuitDraw.java:49` is 121 characters.** It dates from `94bf8e08` (14 Nov); this wave did not touch it.
- **Not run:**
  - Gradle, the client and the server, as instructed;
  - PowerShell: `Get-FileHash` and the `Select-String` prefix are modelled only.
- **Working tree:** `git status --short` empty before and after; nothing mutated. Scratch files were in `mktemp -d` directories, except one list of added Java lines that went straight to `/tmp/added_java.txt`; all were removed.
  - During the review HEAD moved to `1db03af` ("docs: memoria, il test in mondo che salta da solo nella CI"), which touches only `docs/memoria/trappole.md`.
  - `git diff --quiet 83e1482 1db03af` excluding `docs/memoria` is clean, so every verdict here holds at `1db03af`.

### Verdict

**Fix wave:** All items addressed, no new Critical/Important breakage.
