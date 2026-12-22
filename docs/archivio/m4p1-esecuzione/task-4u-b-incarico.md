You are implementing Task 4u-b: "I documenti della prima unione", an extra task the coordinator added to the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-b-brief.md
It is your requirements. It is written in Italian, like the project's documents, which you write in Italian too. Read the plan's other parts, the design and the code where the brief points you to them.

## Context

- Piece 4p-1 of the heavy exoframe ("il pesante") is merged into `main` in two halves; this task writes the documents of the first half: the first PC checklist, notes on the old checklists if a step changes, README.md and tools/README.md, and §11 of the design. No code changes.
- The checklist is for the assistant on the owner's PC, who follows it to the letter and cannot ask questions: every expectation must be true in the code, and you name the line that makes it true in your report. A reviewer will check the checklist step by step against the code.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 7f8d2f8f2ae6ca45d9e54fc8714be5f4a646076b. Work on that branch in that checkout; commit, but do not push (the coordinator pushes).
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify query "..."`). Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the plan's Global Constraints)

- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- No names of AI models or vendors, no personal data ("il proprietario", "l'assistente sul PC"), no third-party names in anything you write.
- Do not change files outside the brief's list, and never commit files under graphify-out/ or .superpowers/.
- If a promised view needs to be seen to be written (what the screen shows after a `/tp`, in third person), the project's rule is to check it in the real client with a throwaway run of tools/client/client_shot.sh before writing it (docs/memoria/come-si-fa.md, "Checklist PC"); one real client at a time, EXO_ACCEPT_EULA=true (the owner consented for cloud runs).

## You Do Not Dispatch Subagents

Do all of this task's work yourself. Never spawn a subagent, and never spawn a reviewer to check your work. After you report, the coordinator dispatches a fresh reviewer.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-b-report.md, early, and keep it current as you go, as the brief's "Il rapporto" says.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
