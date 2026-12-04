# Task 3, fix round 1 (FIX_BASE 2e310af)

The two reviews of Task 3 are back (full texts: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-review-A.md and /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-review-B.md). Both say the checklist covers every item of the brief and that almost every fact in it holds; six findings are Important and go into this round. Fix them on branch m4-stazione, commit, do not push.

## Decisions already taken (the coordinator's ledger)

- A1, A2 and A3 are documentation findings: the coordinator confirmed them against the texts. Fix them.
- B1, B2 and B8 are claims about what the game shows at the checklist's camera positions. Before changing those steps, reproduce each view in the real client on 1.21.1-neoforge with a throwaway client_shot.sh steps file in your scratchpad (never committed): step 8's third-person view from `/tp @s 0.5 -60 -1.5 0 8` with the two frames placed as in step 6; step 10's blindness in third person (in and out of the water, if the tank is easy to rebuild; out of the water is enough to settle the distance question) and a first-person view of the placed frames from 6 or more blocks with blindness; step 11's spectator view after the step's own commands. Gamemode and effects are fine in a throwaway run. Look at the shots. Then write each step to what the game shows. If a claim does not reproduce, leave that step as it is and put the shot in your fix report.
- A3 is Task 2's sentence in tools/client/README.md:215: this round's Files clause includes it. Keep the checklist without a repainting-pack test (reviewer A advises against one: PC time and a pack format per version); make the README say what the checklist does with that pack.
- The m3c sprint range in README:99 stands (both reviewers agree with your evidence).
- The minor findings of the two reviews (A4-A9, B3-B7) are deferred to the final whole-branch review, which decides them. Leave them, except where the sentence you rewrite for one of the six findings contains one: then write it right and say so in the fix report.

## The six findings, verbatim from the reviews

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


**B1 (Important), `docs/test-in-gioco/m4d-grafica.md:125` (step 8): in third person the two placed frames are behind the player's own suit, so their lamps cannot be checked after the reloads.**

What the step says:
- `/tp @s 0.5 -60 -1.5 0 8` and F5 should show "in primo piano la schiena della tuta, … e oltre, nel buio, i due telai piazzati con le loro luci accese";
- after F3+T "le luci della tuta e dei due telai sono accese come prima", and after each pack change "la tuta e i telai sono come prima".

Why that is wrong:
- The wall at Z −5 clips the camera to about 3,4 blocks behind the eye: about (0,5, −56,85, −4,9), looking 8° down.
- The Rottame frame stands at (0,5, −60, 4,5), on the same axis and 9,4 blocks from the camera.
- The player's suit is about 3,2 blocks tall (model top at about −56,84) and its silhouette is 318 px wide at 4 blocks.
- The line from the camera to the frame's chest bars (about −58,33) crosses the player's plane at −57,3; to its visor (about −57,32) at −57,0; to its top at −56,82. All three are inside the player's helmet or upper back. The frame is fully hidden.
- The bare frame at X 3,5 is 3 blocks to the side, about 18°. That is inside the suit's shoulder pads (about ±1,5 blocks at the player, about 25°, at the same screen height). At most its top lamp peeks out.
- A real shot confirms it. In Task 2's run `scratchpad/m4d-n21-j9IP/back.png`, the final `client_shot.sh` view from behind, the player stands at (0,5, −60, −3,5) with the suit on, and the frame placed at (0,5, −60, 4,5) is on the same axis 8 blocks beyond. In that shot the frame is not visible at all: the suit's back covers the middle of the screen.

Failure scenario: an assistant following the letter cannot see the frames before or after the reloads. They report the frames missing or their lamps unverifiable, or they mark step 8 "non OK". The design's Review Focus 3 ("con la tuta addosso e un telaio piazzato: le luci restano accese") then goes untested on the PC.

Fix: check the frames in first person. After each of the three reloads:
- F5 for the suit from behind, as now;
- then F5 twice more to first person, where the two frames stand 6 blocks ahead as in step 6 (that view is in `m4d-screenshot/<v>-buio-telaio.png`);
- reword "e oltre … i due telai" accordingly.

Alternatively, drop the claim that the frames show in the third-person view.

**B2 (Important), `docs/test-in-gioco/m4d-grafica.md:131-132` (step 10, blindness in and out of the water): at the third-person distance the suit and its lamps do not "sparire"; the lamps stay a visible dim red.**

What the step says: "tutto sparisce in una nebbia nera, e le luci spariscono con la tuta: nessuna luce resta sospesa dove la tuta non si vede più", and out of the water "tuta e luci spariscono insieme nella nebbia".

What the game does:
- Blindness fog is start 1,25 and end 5 blocks (`FogRenderer$BlindnessFogFunction`, javap 5.0f and 0.25f, both versions), with smoothstep (`shaders/include/fog.glsl`).
- The third-person camera is 4 blocks back (`Camera.setup`, `getMaxZoom(4.0)`), so the cell is about 3,6 blocks away.
- Smoothstep((3,6 − 1,25) / 3,75) ≈ 0,7: about 30% of each colour survives. The lamps and the suit get the same factor (`rendertype_armor_cutout_no_cull.fsh:24-25`), which is the intended behaviour.
- The lamps start at full light and the suit at night light. Underwater the night light is weaker still (sky light under 3-4 water blocks).
- What appears on screen is a dim red cell and lamps in a black scene, around a suit body that is nearly black.

Failure scenario: an assistant following the letter sees that "tutto sparisce" did not happen, and that red lamps remain where the suit can barely be seen. They report "luci sospese" or "non OK" for a behaviour that is correct.

The render-distance part (`:134`) has a milder form of the same issue. At night the dark frame body blends into the dark fog a moment before the bright lamps (28-32 blocks at 2 chunks). The frame is untracked beyond about 32 blocks (`clientTrackingRange(10)` capped at `viewDistance * 16`, check 5). So a red dot may be the last thing seen.

Fix:
- Describe what should be seen. With blindness, in third person, the suit and its lamps darken together toward black, but the suit is closer than the fog's end, so both stay faintly visible and the lamps stay a dim red on the suit. What is wrong is a lamp as bright as without the effect, or a lamp away from the suit, or a hole.
- Add a clean vanishing test. In first person, with blindness, face the two placed frames from 6 or more blocks (beyond the 5-block fog end). Frames and lamps must be completely invisible: no red or green dot.
- At the render-distance edge: the lamps may outlast the frame body by a moment; what is wrong is a lamp that stays once the frame is fully gone.

**B8 (Important), `docs/test-in-gioco/m4d-grafica.md:137-139` (step 11, spectator): the placed frames' lit lamps appear right where the suit was.**

What the step says:
- `/tp @s 0.5 -60 0.5 0 0`, the stone room again "attorno a te e ai due telai", and F5 from behind;
- then `/gamemode spectator`: "niente tuta e niente luci, e nessuna luce sospesa nel punto dove stava la tuta".

What the game shows:
- The camera is 4 blocks behind the eye, at Z −3,5, unclipped (the wall is at −5).
- The Rottame frame placed in step 6 is at (0,5, −60, 4,5), on the same axis 8 blocks from the camera. It faces north, toward the camera: `/tp … 180 0` before `place`, and `place` keeps the player's yaw (`ExoframeCommand.java:436-438`).
- Its lamps are lit always (`GlowLayer`): the visor at about eye height, at screen centre, and the three bars about 7° lower.
- The bare frame's lamps are 3 blocks to the left (about 20°).
- While the suit is drawn it hides both frames: the same occlusion as B1, and the m4d `back.png` above.
- In spectator mode the vanilla renderer draws no layers (check 5), so the suit is gone and those lamps appear exactly "nel punto dove stava la tuta". The frames' bodies are near-black at light 0, so the lamps look like floating lights.

Failure scenario: an assistant following the letter sees red bars and a green visor at screen centre and reports "luci sospese" for the spectator. That is a false failure on a PC check the design leaves to this checklist (§17, spectator).

Fix: either of these.
- Do step 11 facing north, as step 9 does: after the `/fill`, `/tp @s 0.5 -60 -1.5 180 0`. The camera behind is then at Z 2,5, inside the room, and the frames at Z 4,5 stay behind it. Do not use `/tp @s 0.5 -60 0.5 180 0`: that puts the camera at Z 4,5, inside the Rottame frame.
- Or tell the assistant that the two placed frames beyond the suit show their own lit lamps once the suit is gone, and that only a light where the suit stood, nearer than the frames, counts.


## Rules (as in your task)

- Italian, ASCII apostrophes, labels in Italian with the English in parentheses; cite the design (for example "design M4 §16"), never the plan, a task, the ledger, a review or a ruling; no names of AI models or vendors; no personal data ("il proprietario", "l'assistente sul PC").
- One heavy job at a time on this machine: your client run is the only one.
- The checklist is followed to the letter by an assistant who cannot ask questions: every changed step says the command, the key or the label, what must be seen, and what counts as a pass.

## Covering checks, on the final tree, before the commit

- `git diff --check` clean;
- `bash tools/check_sources.sh` -> `OK sources`;
- no forbidden names in the added lines: `git diff 2e310af -U0 | grep '^+' | grep -iE "$(echo 'pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|/gzc/pynhqr|\.pynhqr/' | tr 'a-zA-Z' 'n-za-mN-ZA-M')"` prints nothing;
- the real-client run above: its command, run folder and the shots you looked at.
- No Gradle build or JUnit run is needed for a documents-only change.

Commit message in Italian, for example "docs: m4d-grafica.md, le viste dei passi 8, 10 e 11 e il log prima di ogni uscita", ending with the two attribution lines as in your earlier commits.

## Report

Append a section "## Fix round 1" to /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-report.md: for each finding (A1, A2, A3, B1, B2, B8), what changed with file:line, or "not reproduced" with the shot; the client run (command, folder, which shots, what each shows); the covering checks with their outputs; the commit. Then reply with only: status, commit, one line on the checks, concerns.
