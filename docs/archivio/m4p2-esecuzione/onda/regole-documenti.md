# Sweep of the documents after piece 4p-2: rules for every reader

**The project.** "Redstone Exoframes", a Minecraft mod, four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). Checkout: /home/user/exosuits, branch m4p2-banco. The code to believe is HEAD (code unchanged since 5b2eec3d8dd3b7c4a99044e580a1d03b22253d38); `main` (383a0e45cd66d6438dbfc91be5df12a261a459cf) is what the documents described before this piece. The documents are in Italian.

**What the piece changed**, in the facts a document can state:
- the heavy exoframe has a recipe, is in the creative tab right after today's exoframe, has its own icon and a two-line tooltip; it is placed from its item (five free blocks), and the entity search sees a heavy whose head is in the section below; the station's recipe is harder (three copper ingots, four iron ingots, an intact anvil, a block of redstone); ten recipes in all;
- the station's preview draws a heavy as a heavy (22 pixels per block instead of 34), the click bands of a heavy end at 2.1 and 4.2 blocks above its feet (today's exoframe: 1.1 and 2.2), with the helmet also last in the middle band;
- the heavy's numbers are times three (protection 30 with a charged cell, capped at 30 before the halving; slowness −0.45 charged, stronger with an empty cell; energy use times three), with three multipliers in the config section `heavy`;
- the lights of both frames are off without a cell or at 0 RE, lit with at least 1 RE;
- inside the heavy the slowness of the suit no longer narrows the view; today's exoframe still narrows it;
- tests: 501 JUnit and 312 game tests per variant; the client sequences share a skeleton in tools/client/measure_lib.sh; a new sequence tools/client/m4p2_shots.sh; `m4p1_shots.sh` has sixteen checks, `m4d_shots.sh` eleven in two runs; the test world of 1.20.1-forge is flat, seed 0, void biome.

The binding text is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12. The facts each task left for the documents are in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-contesto.md: they are already known, do not look for them again, but check that each is still true and say where the line has moved.

**What this sweep is for.** One writer will then correct all the documents. Give them a list that needs no more research: every sentence, number, step or expected result that with the new jars is false, misleading or missing something needed, each with the evidence and the text to put in its place. A step of a checklist changes only if with the new jars it gives a result different from what is written; the steps are not renumbered. For the older checklists the correction is normally a line in the note on top of the file ("Con i jar della parte 4p-2 e di dopo"), in the form of the notes that are already there; the text of a step changes only if it is simply wrong.
Not wanted: style, rewording of true sentences, history (a document may say what an earlier piece did), docs/superpowers/plans and docs/memoria.

**How to work.**
- Read your files whole. For every claim about the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify section "<heading>"`), then read the lines it points to. For a claim about a script read the script. For what the client shows, the reports `task-N-report.md` and their `task-N-prove/` folders next to the context file say what has been seen.
- For each candidate try first to prove that the sentence is still true.
- **The machine is busy** with long real-client runs from this checkout: no Gradle, no client, no server; anything heavier than a small read under `nice -n 19`.
- **Read-only**: change nothing in the checkout, no `graphify update`, no git command that writes. Never dispatch subagents, never message anyone, never stop to wait.
- Your text in Italian, plain, code names in English. No names of AI models or vendors, no personal data, no third-party names, no private paths.
