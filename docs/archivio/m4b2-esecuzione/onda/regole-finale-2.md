# The last review of piece 4b-2 before `main`, the documents: rules for every reader

**The project.** "Redstone Exoframes", a Minecraft mod, one source tree for four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge) with version conditions in the comments (`//? if ...`): code inside such a comment is live on the variants the condition names. Checkout: /home/user/exosuits, branch m4b2-verniciare. The repository is public: everything committed is read by anyone.

**The piece.** "Verniciare": at the maintenance station the player paints the pieces of a placed frame (today's frame and the heavy one) with the sixteen dyes of the game, in two regions, goes back to the colour of the tier for free, and keeps three colour presets of their own.
- Core, pure Java: `core/station/` (`DyePalette`, `PaintRegion`, `PaintRegions`, `Colors`, `ColorPreset`, `PaintPlan`), two config keys;
- server: `station/StationPaint`, `DyeStacks`, `StationActions`, `Payment.countBy`, the paint data at the tail of `StationView` and its codec; the presets' file (`compat/PresetAccess`, `compat/impl/PresetSavedData`, `PresetTags`, `RegistryFile.Recovery`);
- client: `client/StationTarget`, `StationPaintRules`, `StationPaintPanel`, `StationPresetPanel`, `StationLayout`, `StationScreen`;
- tests: JUnit, in-world tests (`gametest/PaintGameTests`, `PresetGameTests`), `tools/log_allowlist.txt`;
- tools: `tools/server/` (dedicated servers), `tools/nbt.py`, `tools/client/preset_file.py`, `client_shot.sh`, the sequences `m4a_shots.sh`, `m4b_shots.sh`, `m4p2_shots.sh`, the magenta threshold 0.30.

**Requirements.**
- The design, binding: docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 (this piece); §5 and §19 where §21 is silent.
- The plan: docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, its header ("Global Constraints", "Review Focus") and the tasks. The coordinator's decisions (task-N-contesto.md), the reports (task-N-report.md) and the task reviews (task-N-revisione.md) are in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare (called W below).
- W/final-review-rulings.md: the coordinator's rulings, each with its cost if wrong, and the deferred minors, numbered.
- The spec is a vision document: where it is silent, a reasonable player's, server owner's or maintainer's expectation is a requirement, and silence is not permission. Grade a finding by its effect on that person.
- Two drawings wait for the owner's answer (design §21.11): until then the tier-colour button is drawn as lit when there is nothing to paint, and the box of a slot a preset does not touch is dark. That is decided: not a finding.

**The code and the tools were read already** (four readers, each with a second one; W/onda/rilievi-ondata.md), corrected in one wave, and then run on the four variants: twelve real-client runs and the dedicated servers (W/task-11-report.md). `src/` and the tools are closed: a finding there is worth it only if a player, a server owner or the person at the PC would really meet it, because a correction costs those runs again. You read what was written after and around them: the new checklist, the notes on the older ones, README.md, docs/arte/README.md, docs/compat.md, the design, the reference shots, the memory.

**Who reads these documents.** The owner and the assistant on the owner's PC (Windows, a real graphics card, the production jars from the CI, the game in Italian while the mod is in English), who have not seen any of this work and cannot ask; the maintainer who opens a file after months; and anyone who lands on the public repository.

**What a defect is.** Code: a concrete state or input that gives a wrong result to a player, a server owner or who runs the tests: an item taken and nothing painted, something painted and not paid, a click lost without a sign, a colour shown and not the one bought, a file lost. Scripts and checks: a run that says `OK` on something broken or not checked, or fails on something right. Documents: a sentence that the code or the game makes false; a step that cannot be followed, or whose expected result is not what the game does; two places that contradict each other; a number that is not the measured one; personal data, names of third parties, of AI models or vendors, private paths. Not wanted: style, wording you would prefer, refactors, wishes.

**How to work.**
- Your prompt names one package (a diff with context, some of them long: read them in slices, whole). Open a file outside it to check a concrete risk or a claim. For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify callees NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify section "<heading>"`).
- When a finding depends on what the game or a loader does, do not trust memory: `javap -c -p -cp <jar> <class>` on the four game jars with readable names in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`), after `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`.
- You may run the fast tools on copies in your own folder (`preset_file.py`, `nbt.py`, the `--selftest` of the scripts, the checks-only mode of a sequence on a copy of its shots), each under `nice -n 19`, one at a time.
- For each suspicion try first to prove yourself wrong. Report only what survives, with the line that proves it. None at all is a valid answer: do not lower the bar to have something to say.
- **No Gradle, no client, no server**: the machine has one heavy place and it is taken.
- **Read-only**: change nothing in the checkout or in W, run no `graphify update`, no git command that writes. Temporary files only in your own folder, named in your prompt.
- Never dispatch subagents, never message anyone, never stop to wait: keep calling tools until your answer is ready.
- Your answer: Italian, plain, code names in English. No names of AI models or vendors, no personal data, no names of other mods' authors.

**Severity.** `critical`: crash, lost or duplicated items, corrupted save, exploit on a server, personal data or third-party material published. `important`: a player, a server owner, the person at the PC or the next maintainer would be misled or stopped by it, or a test says "green" on a broken thing that matters. `minor`: real, but small or rare.

**Deferred minors.** Your prompt names those of your area. For each: "fix before merge", "can stay" or "obsolete", with one line of reason.
