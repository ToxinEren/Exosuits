# The last review of piece 4p-3 before `main`, the documents: rules for every reader

**The project.** "Redstone Exoframes", a Minecraft mod, one source tree for four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge) with version conditions in the comments (`//? if ...`): code inside such a comment is live on the variants the condition names. Checkout: /home/user/exosuits, branch m4p3-arte. The repository is public: everything committed is read by anyone.

**The piece.** "L'arte del pesante", the art of the heavy exoframe (0.8 x 4.95 blocks):
- the generator `tools/art/heavy.py` with the package `tools/art/heavy_design/`, which writes the model, the atlas and the light mask of the heavy (approved by the owner in all four states of wear), the same bytes on any processor, with its own checks on shape and paint; `tools/art/names.py` and `tools/check_art.sh`, which guard the repository against third-party names and against files that are not the generator's;
- the three files in the game instead of the placeholder, with `HeavyGeometryTest` and the other Java tests that hold them;
- the third-person camera of the heavy at 6 blocks instead of 4 (`BuildLook.cameraFactor`, `SuitCamera`, one mixin per game version), and the crouched pilot who comes down with the suit (`crouchDownPx`, `crouchBackPx`, `PilotPose`, `SuitLayer`);
- the measuring tools: `tools/client/suit_reference.py` (draws the suit from its files and compares it with a game shot, pixel by pixel), the checks `oggi`, `telecamera`, `accovacciato` and the new thresholds of `m4p1_shots.sh` and `m4p2_shots.sh`, the new sequence `m4p3_shots.sh` (four heavy frames in a row against their files), the corrections to `client_shot.sh`;
- the items that cast a ray of their own (buckets, boats, lily pads, bottles, spawn eggs on water, ender eyes, the brush): on 1.20.1, for who wears the heavy out of creative, that ray is as long as the aim, 5.75 (`frame/SuitReach`, `mixin/fabric/ItemReachMixin`, `mixin/BrushReach120Mixin`; design §14.15, asked by the owner on 24 December).

**Requirements.**
- The heavy design, binding: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 (this piece), §4 and §6.3 where §14 is silent, §2.6 (today's frame does not change), §3.12 (the owner's answers), §13 (what the piece before carried over).
- The plan: docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, its header (Global Constraints, "Review Focus", "Nomi, numeri e testi comuni") and the fourteen tasks. The contexts with the coordinator's decisions (task-N-contesto.md), the reports (task-N-report.md) and the task reviews (task-N-revisione.md) are in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante (called W below).
- W/final-review-rulings.md: the coordinator's rulings, each with its cost if wrong, and the deferred minors, numbered.
- The spec is a vision document: where it is silent, a reasonable player's, server owner's or maintainer's expectation is a requirement, and silence is not permission. Grade a finding by its effect on that person.

**The code and the tools were read already**, in two halves (W/onda/esiti-prima-meta.md, W/onda/esiti-seconda-meta.md), corrected in one wave, and then run on the four variants: sixteen real-client runs and the dedicated servers (W/task-12-report.md). `src/` and the tools are closed: a finding there is worth it only if a player, a server owner or the person at the PC would really meet it, because a correction costs those runs again. You read what was written after and around them: the new checklist with its data pack, the notes on the older ones, README.md, docs/arte/README.md, docs/compat.md, the design, the reference shots, the memory.

**Who reads these documents.** The owner and the assistant on the owner's PC (Windows, a real graphics card, the production jars from the CI, the game in Italian while the mod is in English), who have not seen any of this work and cannot ask; the maintainer who opens a file after months; and anyone who lands on the public repository.

**The art is approved.** The owner said yes to these exact pixels (the fingerprints are in the plan). A finding that would change a pixel of the atlas, of the mask or of the model must say so, and must be a defect that a player would see: taste is not a finding.

**What a defect is.** Code: a concrete state or input that gives a wrong result to a player, a server owner or who runs the tests. Scripts and checks: a run that says `OK` on something broken or not checked, or fails on something right. Documents: a sentence that the code or the game makes false; a step that cannot be followed, or whose expected result is not what the game does; two places that contradict each other; a number that is not the measured one; personal data, names of third parties, of AI models or vendors, private paths. Not wanted: style, wording you would prefer, refactors, wishes.

**How to work.**
- Your prompt names one package (a diff with context, some of them long: read them in slices, whole). Open a file outside it to check a concrete risk or a claim. For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify callees NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify section "<heading>"`).
- When a finding depends on what the game or a loader does, do not trust memory: `javap -c -p -cp <jar> <class>` on the four game jars with readable names in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`), after `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`.
- You may run the fast tools on copies in your own folder (`python3 -I tools/art/heavy.py --out <your folder>/...`, `names.py`, `suit_reference.py` on shots already taken, the `--selftest` of the scripts), each under `nice -n 19`, one at a time.
- For each suspicion try first to prove yourself wrong. Report only what survives, with the line that proves it. None at all is a valid answer: do not lower the bar to have something to say.
- **No Gradle, no client, no server**: the machine has one heavy place and it may be taken.
- **Read-only**: change nothing in the checkout or in W, run no `graphify update`, no git command that writes. Temporary files only in your own folder, named in your prompt.
- Never dispatch subagents, never message anyone, never stop to wait: keep calling tools until your answer is ready.
- Your answer: Italian, plain, code names in English. No names of AI models or vendors, no personal data, no names of other mods' authors.

**Severity.** `critical`: crash, lost or duplicated items, corrupted save, exploit on a server, personal data or third-party material published. `important`: a player, a server owner, the person at the PC or the next maintainer would be misled or stopped by it, or a test says "green" on a broken thing that matters. `minor`: real, but small or rare.

**Deferred minors.** Your prompt names those of your area. For each: "fix before merge", "can stay" or "obsolete", with one line of reason.
