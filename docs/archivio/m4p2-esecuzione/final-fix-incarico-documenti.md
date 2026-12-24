You are implementing the single fix wave of the last review of part 4p-2 of the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). It touches documents only: the complete list of corrections the coordinator decided from the last review, before the branch goes into main. There is no second wave.

## Task Description

Read the list first, whole: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/correzioni-finali.md
It is your requirements (in Italian, like the documents): 44 entries, each with the place, the reason, the text of today and the new text, already read one by one by a second reader.

The list is also a script, which refuses unless every old text is found exactly once:

    python3 -I /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/correzioni_finali.py <scratchpad>/m4p2/clone-documenti controlla
    python3 -I …/onda/correzioni_finali.py <scratchpad>/m4p2/clone-documenti applica

1. Run `controlla`, then `applica`, on the clone (below).
2. Read every changed place in its document, with the paragraph or the list around it: the new sentence has to fit what comes before and after (grammar, no repetition, no pronoun left without its noun, tables with the right number of columns, lists that still parse, blank lines). Where it does not, adjust the wording, never the fact, and write the adjustment in the report with old and new text.
3. Look for what the corrections made false elsewhere in the same nine documents: other sentences that repeat the old fact (the arrival beside an obstacle through a Nether portal, who gets a new player object when coming back from the End, the instant without the suit when entering, the farther camera the owner asked for on 18/12, the owner's answer about the previews and the red eyes, the list of what changed for today's exoframe, the number of in-world tests, the heavy's package that came back), and every reference to a section or to a sentence that the corrections moved or renamed. Fix them only if the sentence is false after the corrections; list them in the report. Anything else you notice goes in the report, not in the documents.
4. Commit.

Facts you may rely on, checked by the coordinator in the bytecode of the four game jars, in the measured positions of a real journey and in the shots: for a living entity the game sets to zero the distance from the plane of the arrival portal (`LivingEntity.getRelativePortalPosition`), so with a Nether portal a player always arrives on the middle plane; on 1.21.1 only the first return from the End (the one with the credits) makes a new player object, on 1.20.1 every return does; when a player enters a frame, the server removes the frame and moves the player at once, and sends the armour slots at the next tick, so for at most one tick the client may draw the player at normal size without the suit; the owner said yes to the previews of 11/12 on 18/12, with the eyes to be made red, and the art enters the game only after an explicit yes to a new preview that shows them.

## Context

- Work only in the clone <scratchpad>/m4p2/clone-documenti, branch m4p2-ondata, BASE 09dc1574130f693a50179d33cb893adeaf7baa99. The main checkout /home/user/exosuits is busy with the final client runs: read it if you need to, never write there. Commit in the clone, do not push: the coordinator brings the commit over. Never amend: fix a commit with a new one.
- The machine is running the real client: no Gradle, no client, no server; anything heavier than a read goes under `nice -n 19`. You do not need any of them.
- The documents are in the clone: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, docs/superpowers/specs/2026-11-12-redstone-exoframes-design.md, docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md, docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, docs/compat.md, docs/superpowers/specs/2026-11-13-m3-telaio-design.md, docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md, docs/test-in-gioco/m3b-entrare-e-uscire.md, README.md.
- For a question about the code use the graph of the main checkout before grep (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify section "<heading>"`). Do not run `graphify update .`.

## Rules that bind you

- Documents in Italian, plain and dense like the text around; code names in English. The repository is public: no personal data, no names of third parties, of AI models or vendors, no private paths; write "il proprietario".
- Do not touch src/, tools/, docs/memoria/, graphify-out/, .superpowers/. Another list, onda/correzioni-strumenti.md, is for tools/ and is not yours.
- Before the commit: `git diff --check`, and `git diff --stat` shows only the nine documents above (one more only for a sentence made false by the corrections, and then say it).
- The commit is signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. Subject in Italian: "docs: le correzioni dell'ultima revisione della 4p-2". End the message with the attribution lines your environment gives you.

## You Do Not Dispatch Subagents

Do all of this work yourself. Never spawn a subagent or a reviewer. After you report, the coordinator dispatches a scoped re-review.

## Report Format

Write your report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/final-fix-report-documenti.md: the outcome of `controlla` and `applica`; the entries whose wording you adjusted, with old and new text and why; the sentences outside the list that the corrections had made false, with old and new text; what you noticed and left alone; the commands run before the commit with their outcome.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commit (short SHA and subject); how many entries applied, how many adjusted, how many sentences outside the list; your concerns, if any; the report path.
