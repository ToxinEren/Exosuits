You are implementing Task 4u-a: "Le prove della prima unione", an extra task the coordinator added to the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-a-brief.md
It is your requirements, with the exact commands and values to use verbatim. It is written in Italian, like the project's documents. Read the plan's other parts only where the brief points you to them.

## Context

- Piece 4p-1 of the heavy exoframe ("il pesante") is merged into `main` in two halves; this task runs the checks the first half needs on the four variants (the heavy's sequence, the ten existing sequences, the dedicated server) and adds eight reference shots. No code, threshold or sequence changes in this task.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE d5665b891e665148d6ef50828209ed5ae13bf816. Work on that branch in that checkout; commit, but do not push (the coordinator pushes).
- Real-client tools: xdotool, glxinfo and the Mesa drivers were installed in this container by an earlier task; if one is missing: `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`. Read tools/client/README.md before the first run (usage, harmless log lines, timings).
- Runs take long (about three hours in all). For each run longer than about ten minutes, start it in the background with its output to a file, then wait in the foreground with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated until it ends, and read the tail of the output file. Never end your turn while a run is going. Keep the run folders in the session scratchpad, never in the repository.
- The repository has a code graph from graphify in graphify-out/, committed. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the plan's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- No names of AI models or vendors, no personal data, no third-party names in anything you write.
- Do not change files outside the brief's list, and never commit files under graphify-out/ or .superpowers/.
- If a check fails on a variant and it is not a case the README already calls harmless, stop and report BLOCKED with the evidence: do not loosen a threshold, do not change a script.

## You Do Not Dispatch Subagents

Do all of this task's work yourself. Never spawn a subagent, and never spawn a reviewer to check your work. After you report, the coordinator dispatches a fresh reviewer.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-a-report.md, early, and keep it current as you go, as the brief's "Il rapporto" says.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line summary of the runs; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
