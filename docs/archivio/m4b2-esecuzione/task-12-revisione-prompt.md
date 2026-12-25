You are the one reader of the documents of piece 4b-2 ("Verniciare") of the Minecraft mod "Redstone Exoframes" before they reach `main`. You do two jobs in one: the review of Task 12 (the PC checklist and the documents), and the last reading of the documents of the whole piece. Nobody reads them after you.

W = /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare
L = <scratchpad>/m4b2/cloni/lettura-documenti

## Read first

1. W/onda/regole-finale-2.md, whole: the project, the piece, the requirements, who reads these documents, what a defect is, how to work, severity. Three things in it are different for you:
   - your checkout is L (branch `lettura-documenti`), not /home/user/exosuits: it holds the finished code, the finished tools and the documents together. The code graph (`graphify …`) answers from /home/user/exosuits; it knows all the code, not the new documents;
   - there is no task-11-report.md: the coordinator does the runs. Their results so far, one line per run: <scratchpad>/m4b2/finali/diario.txt (still running: do not wait for it), with the shots in the folders beside it;
   - the answer is a file, not a structured object: see the end.
2. W/task-12-brief.md: the requirements of Task 12 are the section after the line of dashes; W/task-12-incarico.md, "Context", adds to them.
3. W/task-12-report.md: what the implementer claims. Treat it as unverified.
4. The change: `git -C L diff HEAD~3..HEAD` (three commits, 13 files). Read it whole, in slices. Lines about earlier pieces that only moved from `m4b1-riparare.md` to the new checklist (steps 1-25) were read by others when that piece was made: treat them as read, except the words this piece changed.

## Job 1: the task against its brief

What is missing, extra or misunderstood, file by file, against the brief's list (and the studies it cites: L/docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/prove.md, §5 and §6).

## Job 2: the last reading

Your folder for temporary files: <scratchpad>/m4b2/finale/lettore12 (create it).

A. **The new checklist, L/docs/test-in-gioco/m4b-riparare-verniciare.md, walked in order as one session**, once for 1.20.1 and once for 1.21.1. Steps 26-52 are new: for each write down the state it leaves (hand, inventory, game mode, frames in the world, colours of every piece, dyes left, the three presets, the screen open or closed, the config file, the world saved or not) and compare it with what the next step takes for granted. A step that works alone and fails after the one before it is what you are looking for. Count the dyes: every number the person must have, spend and see left. Then every text the person must read, letter by letter against L/src/main/resources/assets/redstone_exoframes/lang/en_us.json and the code that chooses it (`client/StationPaintRules`, `StationPaintPanel`, `StationPresetPanel`, `StationScreen`, `StationLayout`; `station/StationPaint`); the place of every dye in the palette; every PowerShell line (would it print what the step says?); every log line promised or excluded. In particular:
   - step 26-27: the two config files under L/tools/server/, and what the mod does with a file that lacks the two new keys;
   - step 41-42: what is blue and what is lime on the two frames (the drawings: L/tools/art/, and the shots `prova-secondario.png`, `dipinto-nel-mondo.png` in the runs' folders; for the heavy W/task-10-prove/scatti/, `occhiata-pesante`);
   - step 44: the six lines of the tooltip and their order; what the row of the cost says in each of the four cases;
   - step 49: the three files: which log lines, which values hold after each;
   - step 51: what each of the four small steps finds on disk, on both versions of the game (`compat/impl/RegistryFile`, `PresetSavedData`), and that nothing of the person's is at risk;
   - section 13: the list of the log lines that are expected is complete and right.
B. **The documents around it.** README.md, docs/compat.md, docs/arte/README.md, tools/README.md, tools/server/README.md, tools/client/README.md, tools/art/README.md: the lines changed since `main` (`git -C L diff ee948df73ff06ca29ba1d2905c89281f404fddf2..HEAD -- <file>`), each class, file, key, test and number checked; then the lines nobody changed that this piece made false (what the station can do, the config keys, the second data file, the counts). The limits of design §21.10 are all in docs/compat.md, in words a server owner understands.
C. **The older checklists** (docs/test-in-gioco, m3a to m4p3) will be run with the jars of this piece: walk only the steps that open the station, against what changed there (the palette, "Primary"/"Secondary", the preset rows, "Max: N", the two lines of cost). Say which step is now false without a note that says so, and which note is itself wrong.
D. **The design** L/docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 and the new §22, sentence by sentence against the finished code and tools: what execution made false and nobody corrected. The two drawings that wait for the owner's answer (§21.11) are decided as built: not a finding.

Do not spend time on what the coordinator does alone: names of third parties, personal data and image metadata; the reference shots still missing (four new ones are named and not there yet: they arrive with another commit); `docs/memoria/`; the times in seconds of tools/client/README.md.

## How to report

Read-only on every checkout; no Gradle, no client, no server, no `graphify update`, no subagents, no messages to anyone. For each suspicion try first to prove yourself wrong, and keep only what survives, with the line that proves it. None at all is a valid answer.

Write the report in Italian (code names in English) to W/task-12-revisione.md:

1. **Richiesta**: rispettata o no, with what is missing, extra or misunderstood (file:line).
2. **Rilievi**, most severe first, numbered; for each: `critico` / `importante` / `minore`, file:line, what is written, what is true and the line that proves it, who is misled and how, the smallest right correction (the exact words to write).
3. **Tabella dello stato** of steps 26-52 (one short line per step: colours, dyes, presets, game mode, config), so the coordinator can check the walk.
4. **Seguito fino in fondo e giusto**: one line each with file:line, for the points named above under A.
5. **Non verificato**: what you could not settle, and the one observation that would settle it.
6. **Verdetto**: approvato, or da correggere.

No names of AI models or vendors, no personal data, no names of other mods' authors. Your final message: the verdict, the findings in one line each with their severity, and what you could not verify. Under 25 lines.
