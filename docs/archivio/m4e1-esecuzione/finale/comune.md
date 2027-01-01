**The project.** "Redstone Exoframes", a Minecraft mod, one source tree for four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge) with version conditions in the comments (`//? if ...`): code inside such a comment is live on the variants the condition names. Checkout: /home/user/exosuits, branch m4e-primo-istante. The repository is public: everything committed is read by anyone.

**The piece.** "Il primo istante" (4e-1): when a player enters a suit frame, leaves it or dies in it, the frame and the worn suit change places in the same instant, with no empty moment and no double one, and who enters is at once in the frame's place, straight and still, for himself and for who looks.
- server: `frame/FrameEntry` (enter, exit, onDeath), `frame/SuitMotion` (announcement, armour slots), `frame/SuitMotionPacket`, `frame/FrameInteractions` (the click that enters does not swing the arm);
- client: the handler `SuitMotion.accept` (common code), `core/frame/EntryClock`, `compat/EntityMotion`, `entity/ExoframeEntity.recreateFromPacket` (a newborn frame is drawn straight), `client/SuitHands`, `CellSwapKey.counting`, `FirstPersonArm`, `PilotPose`, `StationPaintPanel` (a veil on the tier colour when there is nothing to paint);
- two older remedies: `frame/Handouts` with `FrameFitting` (taking a frame apart from inside spares the hand; what falls cannot be picked up for ten seconds), `frame/PortalArrival` with `SuitTick` (who arrives from another dimension against an obstacle steps aside);
- test tools: `compat/impl/PacketRecorder`, `compat/GameTests`, `gametest/SuitMotionGameTests`;
- scripts: the step `@filma` of `client_shot.sh`, `film.py`, `m4e_shots.sh`, one new check of `m4b_shots.sh`.

**Requirements.**
- The design, binding: docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23.1-§23.3 and §23.6-§23.8 for this piece (§23.4-§23.5 are the next piece: not built yet, not a finding); §21.4 and §21.11 for the veil. docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 and §13, for the two older remedies.
- The plan: docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md, its header ("Global Constraints", "Review Focus") and the tasks. Tasks 7 (final runs on the four variants, dedicated servers) and 8 (checklist, documents, README) are still to be done: what they will do is not a finding. The reports (task-N-report.md) and the task reviews (task-N-revisione.md) are in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante.
- /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/finale/ruling-e-minori.md: the coordinator's rulings, each with its cost if wrong, and the minors left for later. For each minor say: fix now, can stay, or obsolete.
- The spec is a vision document: where it is silent, a reasonable player's, server owner's or maintainer's expectation is a requirement, and silence is not permission. Grade a finding by its effect on that person.

**What a defect is.** A concrete state or input that gives a wrong result to a player, a server owner, or who runs the tests or the scripts. Not wanted: style, wording you would prefer, refactors, wishes.

**How to work.**
- Read your package whole, in slices. Open a file outside it only to check a concrete risk or a claim. For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify callees NAME`, `graphify outline FILE`, `graphify tests NAME`).
- When a finding depends on what the game or a loader does, do not trust memory: `javap -c -p -cp <jar> <class>` on the four game jars with readable names in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`), after `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`.
- For each suspicion try first to prove yourself wrong. Report only what survives, with the scenario step by step, the file and line that prove it, and what you did to refute it. None at all is a valid answer: do not lower the bar to have something to say.
- No Gradle, no client, no server: the machine has one heavy place and it is taken. The fast tools may run on copies in your own folder, under `nice -n 19`.
- Read-only on the checkout: change nothing there, run no `graphify update`, no git command that writes. Temporary files only in your own folder.
- Do all of it yourself: never dispatch subagents, never message anyone, never stop to wait.
- Your answer in Italian, plain, code names in English. No names of AI models or vendors, no personal data, no third-party names.

**The answer.** Strengths, short. Then the findings: Critical (must fix), Important (should fix), Minor, each with file:line, what is wrong, why it matters, how to fix it. Then "Declined to judge": every behaviour you considered and set aside as outside the plan or the spec, one line each with the reason. Then the triage of the minors. Then the verdict: ready to merge, yes, no, or with fixes, and why in one or two sentences.
