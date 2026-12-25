You are the single implementer of the wave of fixes that follows the whole re-reading of a finished part of the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). The part, called "Verniciare", lets the player paint the frames at the maintenance station with the game's sixteen dyes and keep three colour presets; its plan is docs/superpowers/plans/2026-12-25-m4b2-verniciare.md.

## Task Description

Your requirements are the findings in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/onda/rilievi-ondata.md: read the file first, whole. In each finding the paragraph "Deciso" binds you; the rest is evidence. Then read the plan's header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds names, numbers and measures.

The wave comes in two halves, and you do both. **Now: the findings written in that file (1 and 2).** Meanwhile somebody else is reading the tools (`tools/`): what survives of that reading arrives as a second message, after you report. So do not touch, now, anything in `tools/` that finding 1 does not need.

## Context

- The part is built, reviewed task by task and re-read as a whole; three readers found one minor defect in the code, which is finding 1. Keep the change as small as it can be: no refactors on the way, no other improvements. If you see something else that is wrong, write it in the report and leave it.
- No drawing changes: `src/main/resources/`, `tools/art/` and the suit's drawing classes stay as they are.
- After you the sequences of the real client run on the four variants with the reference shots, so whatever you change in `m4b_shots.sh` must work on all four: run it whole on 1.21.1-neoforge and on 1.20.1-forge, and look at the new shots at full size. Say in the header of the script and in the README on which variants a number was measured, as the lines around already do.
- Every new threshold follows the rule written in the script (half of the measured value, rounded down to ten).
- The evidence of the last task, with the commands for false shots (`falsi-m4b.sh`), is in the folder task-10-prove of the coordinator's workspace, next to task-10-report.md: reuse it.
- End-of-task commands: `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/verifica.sh <your checkout> <a folder for the logs> <JUnit expected> 353`, once, in the background, on the committed head: it builds the four variants, counts the JUnit, runs the check scripts, the selftests and the in-world tests (about five minutes). "fatal: bad revision 'origin/main..HEAD'" in its output is harmless in a clone. Then `python3 -I tools/client/preset_file.py --selftest`.
