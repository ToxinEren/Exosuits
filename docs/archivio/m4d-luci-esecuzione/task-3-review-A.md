# Task 3 review A: requirements and build quality

Scope: the diff f3edbd2..2e310af, task paths only:
- `docs/test-in-gioco/m4d-grafica.md`, new, 217 lines;
- `docs/test-in-gioco/m4c-hud.md:11`;
- `tools/client/README.md:99`.

HEAD is now b8c912e. Its only later change is the coordinator's `docs/memoria/LEGGIMI.md`, and `m4d-grafica.md` is byte-identical to 2e310af (md5 d4f55f34…). Line numbers without a file name are lines of `docs/test-in-gioco/m4d-grafica.md`. I read the diff in one pass. I read other files only to check a named risk; each check below lists what I read.

### Spec Compliance

**Verdict:** ✅ Spec compliant

Every item of the brief's Step 4 is present, in the brief's order, and so is every add-on in the dispatch. Nothing is misunderstood. The defects are elsewhere:
- two places where the checklist cannot be followed to the letter (A1, A2);
- one Task 2 README sentence (A3);
- polish (A4-A9).

| Brief / dispatch item | Where |
|---|---|
| Head: the four 4d production jars, `m4-stazione` or `main`; recognised by the back cell lit red in the dark | :3, :5 |
| "Cosa c'è da vedere": cell, lamps and visor lit in the dark and at night, on the worn suit, the bare frame, the placed frame, the first-person arm (forearm lamp, step 7) and the station preview (already at full light); always lit (Q13); some lamps off on critical and broken pieces; visor dark green; downward faces darker | :11-:18 |
| The suit in the inventory, named explicitly (dispatch) | :14 ("nella finestra dell'inventario") |
| "Cosa non c'è ancora": 4b, 4e, M5, armour stands and item icons | :25-:28 |
| "Già verificato": the four `GlowMaskTest`; the nine-check table with the outcome on four variants; the six sequences green; the preview equal to the pixel; the server | :32, :38-:48, :52 |
| "Già verificato": what the cloud does not prove (real GPU, production jars, shaders, other graphics mods, FPS, fog and effects, other GUI scales, a resource pack, a second player) | :65 |
| The ImmediatelyFast caveat (dispatch) | :65 |
| The preview "al pixel" (dispatch) | :52 |
| "0. Preparazione" written out in full, with the extra point before the jar swap | A :69, B :70-:100, then C :101, D-F :102-:104 |
| Steps 1-17, in order | :110, :114, :115, :116, :117, :118, :119-:124, :125, :126, :130-:136, :137-:141, :142-:146, :150, :151-:180, :181-:186, :187, :188 |
| The vignette note where shots are compared (dispatch) | :63, :115; steps 4, 5, 6 and 9 point back to it (:116-:118, :126) |
| The inventory named in the step that looks at it (dispatch) | :142 (title), :144 |
| "Cosa riportare", with the FPS of steps 13 and 14 and the step 15 mods (version, lit or off) | :194-:203 (FPS :197, mods :199) |
| "Domande": 12 and 13 with the steps that show them; the note on the station and HUD graphics | :209-:210, :217 (this wording was accepted by the ruling on m4a-stazione.md) |

### Checks 1-6 (each with evidence)

**1. Spec compliance against Step 4 and the dispatch add-ons.** See the table above. Step by step:

- **(1)** :110: the launch, then the m4c-hud `Select-String` with the two patterns. The strings exist in the code: `Suit rendering failed` in SuitDraw.java:85, `Suit geometry has no bones` in SuitRendererImpl.java:138.
- **(2)** :114: by day, F5, "uguale a prima", compared with `m4c-screenshot/<v>-terza.png`.
- **(3)** :115: brightness "Predefinita" by Opzioni... → Grafica... → Luminosità, and the `/fill -6 -61 -6 6 -54 6 minecraft:stone hollow` of `m4d_shots.sh`. Back and front are compared with `buio-retro` and `buio-fronte`, with the vignette note.
- **(4)** :116, state 3 against `buio-fronte-rotto`. **(5)** :117, the bare frame against `buio-fronte-nudo`. **(6)** :118, the placed frame against `buio-telaio`.
- **(7)** :119-:124: the three poses; no floating light; for the forearm lamp, is it visible, and is it lit.
- **(8)** :125: F3+T, then Programmer Art on and off; the lights stay lit.
- **(9)** :126: midnight, compared with `notte-retro`.
- **(10)** :130-:136: underwater, blindness and Darkness in third person (Darkness lowers the lights, which is accepted).
  - Darkness is tried on land (:133), not underwater.
  - That is acceptable: the brief's "sott'acqua di notte, con la cecità ... e con l'effetto Oscurità" reads as three conditions, and Review Focus 4 lists them separately.
- **(11)** :137-:141:
  - invisibility: the suit and its lights stay;
  - spectator: no suit, no lights and no floating light;
  - then back to creative.
- **(12)** :142-:146: GUI scales 1, 3 and 4 with the brief's menu path; the station preview and "la tuta nell'inventario"; no displaced edge.
- **(13)** :150: the same world, point, direction and night. The FPS after a minute sit beside B's, and the lit cells are counted. A drop of a fifth or more is to be reported, citing design §16 decision 6.
- **(14)** :151-:180:
  - twenty stations from `/give @s redstone_exoframes:station 20`, with the FPS from the same point before and after;
  - one station across a chunk border, shown by F3+G;
  - every side, by day and in the dark, one screenshot per side.
- **(15)** :181-:186: the brief's list of mods; steps 3 and 13 with all of them together; one at a time if lights are off; "non provato" without them. The content is complete; for whether it can be followed, see A2.
- **(16)** :187. **(17)** :188.

Missing: none. Misunderstood: none. Extra: see check 4.

**2. The form of m4c-hud.md (design §5.19).**
- The head is for the PC assistant: which jars, and where to get them (:3, A :69), and how to recognise them (:5).
- "I testi sono scritti in italiano..." is at :7, as in m4c-hud.md.
- The sections are those of m4c-hud.md: "Cosa c'è da vedere" (:9), "Cosa non c'è ancora (non è un errore)" (:23), "Già verificato nella sessione cloud (4 dicembre 2026)" (:30).
- "0. Preparazione" (:67) is written out, not referenced:
  - A repeats the jar list and `check_jars.sh` of m4c-hud.md;
  - D, E and F follow m4c-hud.md's D-F;
  - m4c's C (the HUD preferences file) is rightly dropped;
  - the extra point B comes before the swap at C (:70-:101).
- After that come the numbered steps under "## 1." to "## 4.", then "## 5. Cosa riportare" (:190) and "## 6. Domande per il proprietario" (:205), which ends with the list of choices to show, as m4c-hud.md does. ✓

**3. Followable to the letter.** I traced the state through B and steps 1-17: where the player stands, the game mode, the time, what is worn or placed, and the camera view.

What holds:
- Every step sets or states its starting state. Examples: :119 "Sei ancora nella stanza buia, con la tuta integra e la mano vuota"; :130 "di notte, con la tuta integra"; :150 and :151 reopen the named worlds; :151 resets the suit with `/exoframe debug wear via`.
- Every `/fill` comes after the `/tp` that loads its area.
- The builds do not overlap:
  - the room at −6..6;
  - the glass tank at x 20..34, z −7..7;
  - the step 12 station at z 11, outside the room;
  - the step 14 grid at z 100..112, the column at z 88, and the dark box at x 91..100, z 76..86;
  - the step 15 room at 34..46 and the step 16 room at 54..66.
- Pass criteria are stated. Where the result is not known in advance, the step says "annota" (:119, :130, :133, :150, :151-:180, :186).

Risks I checked in the code:
- **Twenty frames placed while standing on each spot.** `FramePlacement.place` ignores players in the frame's box and refuses only blocks or another frame's box (FramePlacement.java:32-48). The spacing is 4 blocks; the box is 0.8 wide (`SuitSize.standingBox`). ✓
- **All rows visible from the column (:99).** Frames are 2.97 blocks tall (SuitSize HEIGHT_SCALE 1.65), and the viewer's eye is at y −48.38. Each row's cell (about y −58) shows above the top of the row in front: row 2's cell is 31° below the horizon, row 1's top 35.8°. ✓ (computed, not observed)
- **`/exoframe debug place nudo` (step 6).** It mounts no pieces and inserts no cell (ExoframeCommand.java:421-435), so the step really shows Q13 "senza cella". `place rottame` has existed since part 3b (c9ab957, 14 Nov), so B's recognition test is right. ✓
- **Step 7 in adventure mode.** It is needed: the room's north wall is 3.5 blocks away, within reach, so a creative left click would break it. ✓ (but see A7)
- **Step 12: opening the station with the suit on.** `StationBlock.onClick` has no check on what the player wears (StationBlock.java:234-266). ✓ (but see A8 for the crosshair)
- **The mod's chat texts** quoted in steps 2, 5, 6 and 12 match `it_it.json` and `en_us.json`. ✓

Defects:
- A1: the log of steps 9-14 is never searched when step 15 runs.
- A2: step 15 has no branch for a set of mods that does not start, so "all together" and "one at a time" cannot always be followed.
- A5-A9: Minor.

Damage: no step breaks a test room or loses a world. The only path to mixed jars, or to a second `telai-4d`, is B's fallback (A9).

**4. Content beyond the brief (concern 2).** Each addition serves a brief item or a named review focus, at a small cost. None is scope creep.

- **B's measurement options and clean world.** Frame limit off, VSync off, brightness "Predefinita", the same RD, FOV and window, three readings averaged; mobs and weather cleared (:72-:73, :100).
  - Needed: with a frame cap or VSync, both B and step 13 would read the cap, and the §16 decision 6 comparison would say nothing.
  - The options are restored at :188.
- **Q13, shown by `/exoframe debug energy 0` (:117) and a placed bare frame (:118).** Needed: the brief's Domande asks for "i passi che le mostrano". Without these, no step shows "senza cella o a 0 RE".
- **Step 7.**
  - Adventure mode (:119) is needed, to avoid damage.
  - The repeat with the bare frame (:124) was not asked for. Review Focus 1 (hidden bones of the bare frame in first person) and its uncovered forearm lamps justify it. It costs about 3 minutes per variant.
- **Step 10.**
  - The render-distance edge (:134) is named by Review Focus 4 and by the limit of the first proof in design §16.
  - Blindness out of the water (:132) takes a minute; it separates the water fog from blindness.
- **Step 14's closed box (:180).** It makes "al buio" doable without touching the station (outline mode).
- **The list of choices under Domande (:212-:215).** It is the m4c-hud.md form.
- **:19 (the lights do not light the world) and :21 (no visible change by day).** They prevent false reports.

**5. m4c-hud.md:11, README:99, README:215.**

- **m4c-hud.md:11.** A word diff shows that only the menu path changed:
  - before: "(Opzioni → Grafica → Scala dell'interfaccia, Options → Video Settings → GUI Scale";
  - after: "(Opzioni... → Grafica... → Scala, Options... → Video Settings... → GUI Scale".

  That is the brief's path. The current Italian language file has `options.guiScale` = "Scala" (A4 gives the source). ✓
- **README:99.** It changed from "misurati 9,38" to "misurati 9,15-9,38".
  - This task's four `rcon.log` (`scratchpad/t3/m3c-<v>/rcon.log`) end at z −14.754 / −14.884 / −14.646 / −14.884, starting from −5.5. That is 9.25 / 9.38 / 9.15 / 9.38 for n21 / f20 / fa20 / fa21.
  - The three pre-layer logs the report cites all hold −14.6458, that is 9.15:
    - `shots/c1-1.20.1-fabric`, 16 Nov;
    - `m4c/t3/m3c-neo`, 26 Nov;
    - `fix1/1.21.1-fabric/m3c`, 27 Nov.
  - So the range matches the runs, and the spread is older than the layer.
  - The 999 RE sprint of this task (7.04 / 7.12 / 7.22 / 7.12) is inside the README's 7,04-7,22.
  - For the coordinator: the brief's stop rule says that a number moving by more than rounding between runs "ferma il task". The implementer did not stop; they reported it with this evidence (report, Concern 1). Accepting the README edit is a coordinator ruling, and the evidence supports it. ✓
- **README:215.** It says the checklist covers six things the sequence does not prove. For one of them, the repainting pack, that is not true. See A3.

**6. Wording rules.** A Python scan of lines 1-217 found:
- no typographic apostrophes or quotes (U+2018, U+2019, U+201C, U+201D, «, ») and no long dashes; apostrophes in prose are ASCII;
- no model or vendor names;
- no plan, task, ledger, review or ruling cited ("il piano" at :179 is the station's top surface);
- the design cited where a rule is named: §16 decision 6 (:150), and §9 for the questions (:207). :20 names the repaint rule and points to `docs/compat.md` rather than the design. That is allowed; "design M4 §16, decisione 6" could be added;
- no personal data: the text says "il proprietario" and "l'assistente". ✓

### Issues

#### Critical

None.

#### Important

**A1: Important: m4d-grafica.md:180-:181 (end of step 14, start of step 15), with :184 and :188. The log of steps 9-14 is never searched when step 15 runs.**
- `latest.log` restarts at every launch (:106 says so). The checklist searches it four times:
  - at step 1 (:110);
  - mid-session at step 8 (:125);
  - at the end of step 15's own session (:184);
  - at step 17 (:188), which reads only the last session.
- Step 15 opens with "Esci dal gioco" (:181). So the session that ran steps 9-14 is closed without a search:
  - fog and effects, invisibility and spectator;
  - GUI scales 1, 3 and 4, with the station preview and the inventory;
  - twenty frames and twenty stations.
- The next launch moves that log to `logs\<data>-<n>.log.gz`, which the checklist never mentions.
- Failure scenario: a `Suit rendering failed` raised first in step 12's preview at scale 1 is lost. It is logged only once until the renderers reload (SuitDraw.java:81-86). So is a `Suit geometry has no bones`, and so is any ERROR or WARN that names the mod, GeckoLib or a mixin (:201). Step 17 prints nothing, and the assistant reports a clean log. This happens whenever step 15 is done.
- Fix:
  - At the end of step 14, before step 15's "Esci dal gioco", add: "Da PowerShell, `Select-String -Path logs\latest.log -Pattern 'Suit rendering failed','Suit geometry has no bones'` non stampa nulla; se stampa qualcosa, riporta le righe per intero, con la traccia che le segue".
  - In "Cosa riportare" (:201), ask for the ERROR/WARN lines of each session.

**A2: Important: m4d-grafica.md:181, :186 (step 15). Step 15 has no branch for a set of mods that does not start, so "tutte quelle che ci sono, insieme" and "una mod alla volta" cannot always be followed to the letter.**
- **What I verified.** Step 15 branches only on "luci spente" (:186). A grep finds no "non parte" handling anywhere in the checklist except step 1's "nessun crash" (:110) and "se il client non parte" in "Cosa riportare" (:200).
  - Step 15 tells the assistant to put "tutte quelle che ci sono, insieme" into `mods`, and then to try "una sola di quelle mod".
  - If the loader refuses either set, the step gives no way on. The assistant then either reports a crash under :200, which reads as the mod failing with the graphics mods, or guesses a grouping. Either way, the part of step 15 that tests the lights with the mods goes untested or is guessed.
- **Why this is likely, as examples.** These come from general knowledge and were **not verified in this session** (see ⚠️):
  - OptiFine, which the step names for 1.20.1-forge, is known not to run together with Embeddium and Oculus;
  - some named mods need another named mod to load: Iris needs Sodium, Oculus needs Embeddium, and Entity Model Features needs Entity Texture Features. "Una sola di quelle mod" would stop at the loader's missing-dependency screen.
- Fix: add a generic branch to step 15, and to its one-at-a-time loop: "se il gioco non parte con un gruppo di mod, annota il gruppo e il messaggio del loader; aggiungi le dipendenze che il loader chiede, oppure dividi il gruppo e riprova; non è un errore della mod". Name the pairs above only as examples (for instance "OptiFine in una prova a parte"). Add the sets that did not start, with the loader's message, to "Cosa riportare" (:199).

**A3: Important: tools/client/README.md:215 (Task 2's sentence, outside this task's Files clause). The README says the checklist covers "un pacchetto di risorse che ridipinge la tuta"; the checklist does not test one.**
- README:215 lists what `m4d_shots.sh` does not prove. The list ends with the repainting pack and is followed by "Sono nella checklist per il PC".
- The checklist does write the rule (:20). Its only resource-pack test is Programmer Art, which, as :125 itself says, does not repaint the suit.
- The design asks for the rule to be written in the checklist (§16 decision 6: "scritti in docs/compat.md e nella checklist"). So the checklist is right, and the README overstates what the PC run covers.
- Failure scenario: a later part reads README:215 and takes the repaint-pack behaviour as observed on the PC.
- Fix: one sentence, by the coordinator, or by widening the Files clause. For example: "...; un pacchetto di risorse che ridipinge la tuta (la checklist ne scrive la regola, non lo prova)". I do not recommend adding a repaint step to the checklist instead: it would cost PC time and need a pack format per version.

#### Minor

**A4: Minor: :63, :103, :115. "Dettagliata" is not the current Italian label for Fancy (concern 3).**
- Where I looked: the dev clients downloaded their asset indexes on 3 Dec (`/root/.gradle/caches/fabric-loom/assets/indexes/1.20.1-5.json` and `1.21.1-17.json`).
  - Both point to `minecraft/lang/it_it.json` 9a07b41f… The implementer's copy in `scratchpad/t3/lang` has the same hash.
  - That file holds strings of later releases (for example `block.minecraft.pale_oak_log`). So Mojang refreshes the translations in old indexes, and the PC's launcher very likely shows the same file.
- In that file:
  - `options.graphics.fancy` is "Sofisticata", and Fabulous is "Favolosa!";
  - `options.framerateLimit.max` is "No": the slider at its right end reads "Limite frequenza: No".
- The same file confirms every other label concern 3 doubted: "Limite frequenza", "Sincronismo verticale", "Visibilità", "Campo visivo"/"Normale", "Arte del programmatore".

  It also confirms "Scala", "Luminosità: Predefinita", "Pacchetti di risorse...", "Rete locale...", "Apri il mondo in rete locale", "[Diagnostica]: Pacchetti di risorse ricaricati", "Aspetto...", "Riprendi la partita" and "Salva ed esci dal mondo".
- Failure scenario: an assistant playing in Italian reads "Grafica: Sofisticata" at E (:103) and cannot tell whether it is the setting of the shots.
- Fix:
  - "Sofisticata" (Fancy) at :63, :103 and :115;
  - "Favolosa!" next to "Fabulous!" at :63;
  - "Limite frequenza: No" next to "Unlimited" at :72.

  This overlaps reviewer B's label check.

**A5: Minor: :114-:115 (steps 2-3, inherited by 4-5). The camera pitch differs from the reference shots.**
- Steps 2 and 3 use `/tp @s 0.5 -60 0.5 0 0`, pitch 0.
- The references were taken from `client_shot.sh`'s start pose `tp 0.5 -60 0.5 0 15` (client_shot.sh:564, :575). Neither `m4d_shots.sh` (its steps up to `buio-fronte-nudo`) nor `m4c_shots.sh` (:264-:286, up to `@scatto terza`; its only `tp`, `AWAY` at :252, comes at the end) has a `tp` before those shots. The references are:
  - `m4d-screenshot/<v>-buio-retro`, `-buio-fronte`, `-buio-fronte-rotto` and `-buio-fronte-nudo`;
  - `m4c-screenshot/<v>-terza`.
- With the suit on, the eye is about 2.7 blocks up (SuitSize HEIGHT_SCALE 1.65). A level third-person camera then puts the suit lower on the screen: the legs go behind the hotbar and the HUD, and the cell sits nearer the bottom edge, where the vignette darkens it more than in the reference.
- Failure scenario: the framing differs from the shot the step says to match ("come in").
- Fix: `/tp @s 0.5 -60 0.5 0 15` at :114 and :115, and in the crooked-body fix of :115.

**A6: Minor: :115 (step 3). The screenshot and crooked-body instructions come after the views they belong to.**
- "Fai uno screenshot da dietro e uno di fronte" comes after both F5 presses, when the camera is already in front.
- "Se la tuta è girata di traverso..." comes after the comparisons that a crooked suit would spoil.
- Failure scenario: to the letter, the assistant cycles F5 back for the rear screenshot. The closing "Premi F5 (la prima persona)" then lands in a different view, and that carries into step 4's "Premi F5 due volte (di fronte)" (:116).
- Fix: put "Fai uno screenshot" right after each view, and the crooked-body check right after the first F5.

**A7: Minor: :119 (step 7). Adventure mode shows the vanilla hearts and food bar, which the list of things that "non contano" leaves out.**
- :63 says the reference shots have no hearts or food because they are in creative ("non ci sono cuori né fame (creativa)"). In adventure, the red hearts and the food bar appear above the hotbar.
- The list at :119 names only:
  - the mod's HUD group, with its red cell icon;
  - the crosshair;
  - the two vignette glints.
- Failure scenario: an assistant following the letter sees red marks "che non stanno sul braccio né sull'HUD" and reports them as a floating light.
- Fix: add "e, in avventura, i cuori e la fame del gioco base, sopra la barra degli oggetti".

**A8: Minor: :142-:143 (step 12). Once the suit is on, the given pitch aims at the frame, not at the station's front.**
- `/tp @s 0.5 -60 9.5 0 30` aims at the station's front for a player without the suit: the eye is at y −58.38, and the ray meets z 11.0 at y −59.25.
- The next commands put the suit on (`/exoframe debug wear rottame 0`). That raises the eye to about −57.33 (SuitSize HEIGHT_SCALE 1.65). The crosshair then rests on the frame standing on the station (box x 0.1-0.9, z 11.1-11.9, y −59 to about −56).
- A right click there only says that the player is already inside a frame (FrameEntry.enter → ALREADY_INSIDE), so nothing breaks. :143 does say "guarda il fronte della stazione, sotto il telaio". But to the letter, the station screen does not open.
- Fix: put `/exoframe debug wear rottame 0` before the `/tp`, and set the pitch for the suited eye (about 55: `/tp @s 0.5 -60 9.5 0 55`). Or say "abbassa lo sguardo finché il mirino sta sul fronte della stazione".

**A9: Minor: :69-:71, :150, :183 (A, B, steps 13 and 15). B's fallback can mix jars and leave two worlds named `telai-4d`.**
- **Mixed jars.** When the instance's jars do not qualify, B fetches `main`'s jars "come al punto A": the same artifact and the same four file names as A's new jars, with no instruction to keep the two sets apart.
  - The head's recognition rule (:5) and step 3's pass test are the same observation: the cell lit in the dark.
  - So an old jar put in `mods` at C reads on the PC as "lights off". Design §16 decision 5 answers that outcome by removing the layer from a variant.
- **Two worlds.** "ricomincia da questo punto con un mondo nuovo" (:71) creates a second world with the same display name.
  - Steps 13 (:150) and 15 (:183) open "il mondo `telai-4d`" by name.
  - In the pre-3b case, the first of the two worlds has no frames.
- Fix:
  - in A and B, use two named folders (for example `jar-4d` and `jar-prima-4d`);
  - on a restart: "elimina prima il mondo `telai-4d` (Modifica → Elimina, Edit → Delete)";
  - in step 3: "se la cella è scura, controlla che in `mods` ci sia il jar del punto A prima di annotare non OK".

### ⚠️ Cannot verify from diff

- **Coordinator ruling: README:99 and the brief's stop rule.**
  - The brief says that a number moving by more than rounding between runs "ferma il task". The implementer did not stop; they edited README:99 and reported the change (report, Concern 1).
  - The evidence supports accepting the edit. The m3c sprint at 5000 RE gave 9.25 / 9.38 / 9.15 / 9.38 in this task, and three logs from before the layer (16, 26 and 27 Nov) hold the 9.15 endpoint.
  - Accept the edit or revert the line.
- **The graphics-mod conflicts and dependencies named in A2.** OptiFine against Embeddium/Oculus, Iris → Sodium, Oculus → Embeddium and EMF → ETF are from general knowledge. I did not check them in this session. A2 rests on the missing "non parte" branch, which I did verify.
- **Which graphics mods are on the owner's PC.** How likely A2 is depends on which of them are there, and together for which variant.
- **The PC launcher's Italian translation (A4).** The dev indexes are from 3 Dec. A launcher that has not re-validated the 1.20.1 or 1.21.1 assets could still show an older string.
- **In-game behaviour I could not run.** The instructions allow no client. Not observed:
  - the suit and its lights on an invisible player, and nothing for a spectator (step 11);
  - the fog and Darkness behaviour (step 10);
  - the seam of a station across a chunk border (step 14);
  - the twenty frames all visible from the column (computed only);
  - whether FPS readings with F3 open are stable.
- **Lamp positions and per-state descriptions against the reference shots** (:13, :16, :116 "quasi tutto spento"). These are reviewer B's facts.
- **Run evidence beyond the m3c positions I read:** the 24 runs, the eight `differenza` comparisons, the servers and the end-of-task gates. These come from the report and reviewer B.

### Assessment

The checklist covers every item of the brief's Step 4 and every add-on in the dispatch, in order and in the form of m4c-hud.md. Each addition is needed to make a brief item measurable or safe.
- The starting state is defined step by step, and the builds do not collide.
- The code facts the checklist relies on hold:
  - frames can be placed on the player's own spot;
  - `place nudo` places a frame without a cell;
  - the station opens with a suit on.

Two things stop it from being followable to the letter, and each needs only one or two sentences in the checklist:
- the log of steps 9-14 is lost when step 15 restarts the game (A1);
- step 15's "all together" and "one at a time" have no branch for a set of mods that does not start; conflicts such as OptiFine with Embeddium, or a mod without its dependency, make that likely (A2).

A3 is a README sentence for the coordinator. m4c-hud.md:11 and README:99 are right, and README:99's range matches this task's runs and the logs from before the layer.

**Task quality:** Needs fixes
