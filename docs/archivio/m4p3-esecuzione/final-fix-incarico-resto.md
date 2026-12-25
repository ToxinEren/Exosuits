You are implementing the second and last half of the fix wave of the final review of part 4p-3 ("L'arte del pesante") of the Minecraft mod "Redstone Exoframes": the complete list of fixes the coordinator decided for everything but the generator of the art (which had its own half, already on the branch), before the branch goes into main.

## Task Description

Read the list first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-brief-resto.md
It is your requirements (in Italian, like the project's documents). Two readers are still at work: the coordinator may send you a few more items as a message while you work, or resume you with them after you report; they are appended to the same file. For each item it says where the evidence is: read there the section of the finding and the second reader's judgement, then the code it names.

## Context

- The spec is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3", above all §14.9 and §14.11 (what is measured, what is looked at), §14.15 (the items that cast a ray of their own) and §13. The studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/: RP is prove.md, RV controlli.md.
- Your checkout: <scratchpad>/m4p3/corregge-resto, branch m4p3-corregge-resto, BASE 2ab2aeb519509c3a7a272393563244eecda82517. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/. The folders of the two readers under <scratchpad>/m4p3/finale/ are theirs: read or copy, never change.
- The art is approved by the owner: `tools/art/` and the three files of the art in `src/main/resources/` are not touched by this work, and the shots of the game do not change. If a fix would change what is drawn or how the player moves or reaches, stop and ask.
- Commit at clean points and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/tfix-resto/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-resto-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.
- One heavy job at a time on this machine (a Gradle build, a real client, a dedicated server; 4 cores, 15 GB): every such command goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/modelli/posto.sh <command> [arguments…]`, run in the background: it waits for its turn, runs the command and returns its exit code. The final runs of the four variants may be holding the place for up to half an hour at a time: meanwhile do the items that need no heavy job. `nice -n 19` in front of every other command heavier than a grep, one at a time.
- The shots of the final runs, one folder per variant and sequence, are in <scratchpad>/m4p3/corse/finali/<variant>/<sequence>/ (read-only: the checks-only mode writes in the folder it checks, so work on copies). Earlier ones: …/corse/task7/m4p2/1.21.1-neoforge, …/corse/task10/verde, …/corse/task11/<variant>/m4p3.
- The real client needs `EXO_ACCEPT_EULA=true` in front (the owner gave the consent).

## Rules that bind you

- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. Commit messages in Italian, with the area in front ("tools, art: …"), ending with the attribution lines your environment gives you.
- Under tools/ comments, docstrings and the messages of scripts are in Italian with ASCII apostrophes; identifiers in English. In `src/` Javadoc and comments are in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and logs in English. Comments cite the design ("design exoframe pesante §14.9"), never the plan, a task, a ledger, a review or a ruling.
- No names of AI models or vendors, no personal data, no third-party names in anything you write.
- Change only the files the list names (and a test or a selftest an item needs), and never commit files under graphify-out/, docs/memoria/ or .superpowers/.
- Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read.

## You Do Not Dispatch Subagents

Do all of this work yourself. Never spawn a subagent or a reviewer. After you report, the coordinator dispatches a scoped re-review.

If you encounter something unexpected or unclear, ask. Don't guess. It is always OK to stop and say what you are stuck on.

## Before Reporting Back

Read your own diff with fresh eyes: every item of the list done, nothing more than it asks, the texts true, the tests really red without the fix. Fix what you find before reporting.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-report-resto.md, early, and keep it current: for each item of the list what you changed; the RED (command and failing output) and the GREEN; the end commands with their outputs; anything the list did not foresee.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path.
