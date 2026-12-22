You are implementing the fix wave of the second merge of piece 4p-1 of the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge): the complete list of fixes the coordinator decided from the two final reviews of the second half and the deferred minors of its tasks, before it is fast-forwarded into main.

## Task Description

Read the list first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/final-fix-brief-2.md
It is your requirements (in Italian, like the project's documents); each item points to the reviewer's report section with the details and evidence. Read those sections, and the code, scripts and documents they name.

## Context

- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 62fe37bf476b58d568df976090184570a3e6cfb3. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Two behaviours change, both on 1.20.1-fabric and in the test tools (the mixin of item 1, the scripts of items 2 and 6); the rest is comments, tests and documents. The real client runs of section D are part of the work: one at a time, in the background with output to a file, waiting with `timeout 590 tail --pid=<PID> -f /dev/null`; run folders in the session scratchpad. Commit at clean points (the code with its proofs, the scripts, the documents), so that a stop loses little.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions use it before grep (graphify def/callers/outline). Do not run graphify update and do not stage, commit or change anything under graphify-out/.

## Rules that bind you

- One Gradle build at a time on this machine; long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read.
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Comments and Javadoc in Italian with ASCII apostrophes; identifiers, messages and log text in English; comments cite the design, never the plan, a task, a ledger, a review or a ruling. No names of AI models or vendors, no personal data, no third-party names.
- Do not change files outside the list, and never commit files under graphify-out/ or .superpowers/.

## You Do Not Dispatch Subagents

Do all of this work yourself. Never spawn a subagent or a reviewer. After you report, the coordinator dispatches a scoped re-review.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/final-fix-report-2.md, early, and keep it current, as the list's "Il rapporto" says.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path.
