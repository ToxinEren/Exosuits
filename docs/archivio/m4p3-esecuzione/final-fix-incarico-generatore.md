You are implementing the first half of the fix wave of the final review of part 4p-3 ("L'arte del pesante") of the Minecraft mod "Redstone Exoframes": the complete list of fixes the coordinator decided for one area of the branch, the Python generator of the heavy exoframe's art, before the branch goes into main. The other areas are reviewed and fixed later, by others.

## Task Description

Read the list first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-brief-generatore.md
It is your requirements (in Italian, like the project's documents). For each item it says where the evidence is: read there the section of the finding and the second reader's judgement, then the code it names.

## Context

- The spec is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3", above all §14.6 (the checks of the art) and §14.2 (the generator). The studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/: RG is generatore.md, RV controlli.md.
- Your checkout: <scratchpad>/m4p3/corregge-generatore, branch m4p3-corregge-generatore, BASE fc3a4e2c71d48735c836cdf61eb0059265bb3bbf. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/. The folders of the two readers under <scratchpad>/m4p3/finale/ are theirs: read or copy, never change.
- The art is approved by the owner: the three fingerprints of the list are the boundary of this work. If a fix moves one of them, stop and ask.
- Commit at clean points and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/tfix-generatore/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-generatore-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.
- While you work, a real Minecraft client is being measured on this same machine (4 cores), so: NO Gradle, NO client, NO dedicated server, and `nice -n 19` in front of every command heavier than a grep, one heavy process at a time. At the end run check_sources.sh, check_data.sh and check_art.sh (under tools/), with `git diff --stat <BASE> -- src` empty.

## Rules that bind you

- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. Commit messages in Italian, with the area in front ("tools, art: …"), ending with the attribution lines your environment gives you.
- Under tools/ comments, docstrings and the messages of scripts are in Italian with ASCII apostrophes; identifiers in English. Comments cite the design ("design exoframe pesante §14.6"), never the plan, a task, a ledger, a review or a ruling.
- No names of AI models or vendors, no personal data, no third-party names in anything you write.
- Do not change files outside the list's own list of files, and never commit files under graphify-out/, docs/memoria/ or .superpowers/.
- Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read.

## You Do Not Dispatch Subagents

Do all of this work yourself. Never spawn a subagent or a reviewer. After you report, the coordinator dispatches a scoped re-review.

If you encounter something unexpected or unclear, ask. Don't guess. It is always OK to stop and say what you are stuck on.

## Before Reporting Back

Read your own diff with fresh eyes: every item of the list done, nothing more than it asks, the texts true, the tests really red without the fix. Fix what you find before reporting.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-report-generatore.md, early, and keep it current: for each item of the list what you changed; the RED (command and failing output) and the GREEN; the three fingerprints after each commit; the end commands with their outputs; anything the list did not foresee.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path.
