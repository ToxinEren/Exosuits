**The project.** "Redstone Exoframes", a Minecraft mod, one source tree for four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge) with version conditions in the comments (`//? if ...`): code inside such a comment is live on the variants the condition names. Checkout: /home/user/exosuits, branch m4e-tuta-che-si-apre. The repository is public: everything committed is read by anyone.

**The piece.** "La tuta che si apre" (4e-2), on top of the piece before, already released ("Il primo istante": who enters a frame is at once in its place, straight and still). When a player enters a suit frame, the worn suit appears closed in the frame's place, opens and closes around him in twelve ticks, for himself in third person and for who looks; a closing sound falls at the end. At rest not one pixel changes.
- the movement: `core/frame/SuitOpening` (the curve, in plain Java), `compat/client/OpeningBones` (39 bones of the library's model), `compat/impl/client/SuitRendererImpl` (writes all of them at every draw, zeros included), `SuitRenderer`, `SuitDraw` and its three callers;
- the entry: `frame/SuitMotion` (clock, `opening`, `mayBeOpen`, `replay`, the swim pose), `client/SuitClosing` (the sound), `client/PilotPose` (the item in the other hand follows the heavy frame's arm), `frame/SuitSize`, `core/frame/FrameBuild`, `entity/ExoframeEntity` (wider culling boxes), `frame/SwimPose` with `mixin/client/LivingEntityCullingMixin`;
- the entry in one bundle (design §23.12, added after the plan, on a finding of the trial with a fake player): `Net.sendBundled`, `SuitMotion.announce`;
- the debug command: `/exoframe debug opening <0-100, play, off>`, `frame/DebugOpening`, `frame/DebugOpeningPacket`;
- test tools and scripts: `tools/art/designs/suit_opening.json` (the approved numbers), `tools/client/suit_reference.py` (draws an open suit), `m4e_shots.sh` (still poses and films), `film.py`, `tools/check_jars.sh`.

**Requirements.**
- The design, binding: docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23.4-§23.9 and §23.12, and §23.11 for what the piece before left. The approved movement: docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md, rows "Oggi, A" and "Pesante, A" only.
- The plan: docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md, its header ("Global Constraints", "Review Focus"), the tasks, and "Decisioni del piano", where it departs from the design. Tasks 7 (final runs on the four variants, dedicated servers) and 8 (checklist, design, docs/compat.md, root README, tools/README.md) are still open: what they will do is not a finding. The reports (task-N-report.md) and the task reviews (task-N-revisione.md) are in /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre.
- finale/ruling-e-minori.md in that folder: the coordinator's rulings, each with its cost if wrong, and the minors left for later. For each minor say: fix now, can stay, or obsolete.
- The spec is a vision document: where it is silent, a reasonable player's, server owner's or maintainer's expectation is a requirement, and silence is not permission. Grade a finding by its effect on that person.

**What a defect is.** A concrete state or input that gives a wrong result to a player, a server owner, or who runs the tests or the scripts. Not wanted: style, wording you would prefer, refactors, wishes.

**How to work.**
- Read your package whole, in slices. Open a file outside it only to check a concrete risk or a claim. For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify callees NAME`, `graphify outline FILE`, `graphify tests NAME`).
- When a finding depends on what the game, a loader or the library does, do not trust memory: `javap -c -p -cp <jar> <class>` on the four game jars with readable names in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`), after `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`; the sources of the library, four versions, are in <scratchpad>/m4e/lib-src/.
- For each suspicion try first to prove yourself wrong. Report only what survives, with the scenario step by step, the file and line that prove it, and what you did to refute it. None at all is a valid answer: do not lower the bar to have something to say.
- No Gradle, no client, no server: the machine has one heavy place and it is taken, and films are being made: nothing heavier than reading, `javap` and small scripts of a few seconds.
- Read-only on the checkout: change nothing there, run no `graphify update`, no git command that writes. Temporary files only in your own folder.
- Do all of it yourself: never dispatch subagents, never message anyone, never stop to wait.
- Your answer in Italian, plain, code names in English. No names of AI models or vendors, no personal data, no third-party names.

**The answer.** Strengths, short. Then the findings: Critical (must fix), Important (should fix), Minor, each with file:line, what is wrong, why it matters, how to fix it. Then "Declined to judge": every behaviour you considered and set aside as outside the plan or the spec, one line each with the reason. Then the triage of the minors. Then the verdict: ready to merge, yes, no, or with fixes, and why in one or two sentences.
