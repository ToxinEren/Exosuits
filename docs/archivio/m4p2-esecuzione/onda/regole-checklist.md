# Checking the PC checklist of piece 4p-2: rules for every reader

**What it is.** /home/user/exosuits/docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md (Italian, 306 lines, points A-F and steps 1-28) is the checklist that a person will follow on their own PC, in the real game, with the production jars of the Minecraft mod "Redstone Exoframes" on four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). That person did not see the work and cannot ask questions. The mod is in English only; the game is in Italian. The checklist is a draft: its texts were checked by its author, who will next run throwaway sequences in the real client. You check it first, by reading, so that those runs do not fail on something that could be read, and so that what no run covers is right.

**The code.** Checkout /home/user/exosuits, branch m4p2-banco, one source tree with version conditions in the comments (`//? if ...`). **Another agent is changing `src/` right now** for three corrections (design §12.14: getting back into a frame with an empty cell from inside its box; landing on the floor out of a portal; a placed frame that has its look at once when read from disk). For everything else read the committed code (`git show HEAD:<path>`, or the file if `git diff --quiet HEAD -- <path>`); for steps 12, 24-27 and the "Da lontano" line read the design §12.14 as the truth, and the working tree only to see whether it agrees so far.

**The requirements.** /home/user/exosuits/docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md §12 (this piece) and §6.2; the station: docs/superpowers/specs/2026-11-19-m4-stazione-design.md. The author's own table of promises and proofs: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10a-report.md ("Le promesse, passo per passo"): a claim, not a proof; look yourself.

**How to check.**
- For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`); it reflects HEAD.
- What the game does: `javap -c -p -cp <jar> <class>` on the four game jars with readable names in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`). Do not trust memory for a command's syntax, a default, a distance, a time.
- The game's Italian texts: ~/.gradle/caches/fabric-loom/assets/objects/9a/9a07b41ffeda89590e902b023c1f9dc0ceceed84 is `it_it.json`, the same for 1.20.1 and 1.21.1; the English ones are `assets/minecraft/lang/en_us.json` inside the game jars (or in the client jar in the same Gradle caches). The mod's texts: src/main/resources/assets/redstone_exoframes/lang/en_us.json.
- Shots and measures already made are in the `task-<n>-prove/` folders next to the report.
- Geometry (where a look lands, whether a box fits, what a `distance=` or a volume selector catches) is to be computed, not guessed: write a few lines of `python3 -I` in your own folder.
- For each suspicion try first to prove yourself wrong. Report only what survives.
- **The machine is busy** (another agent builds and runs the game): start no Gradle build, no client and no server; anything heavier than a small read under `nice -n 19`, one command at a time.
- **Read-only**: change nothing in the checkout or in the report's folder; temporary files only in your own folder under <scratchpad>/m4p2/onda/checklist/. No git command that writes, no `graphify update`.
- Never dispatch subagents, never message anyone, never stop to wait: keep calling tools until your answer is ready.
- Text in your answer: Italian, plain, with code names in English. No names of AI models or vendors, no personal data, no names of third parties.

**What counts.** A claim is wrong when the person would type something the game refuses, look for something that is not there, read a number that will not be that, mark "non OK" something that works, or mark "OK" something broken. Also wrong: a step that needs something no earlier step gives; a command valid only on one of the two game versions; a label that the Italian game does not show. Not wanted: style, wording, wishes for more steps.

**Severity.** `alta`: the step cannot be done, or gives a false alarm or a false OK. `media`: the person is misled but can go on. `bassa`: a small inexactness.
