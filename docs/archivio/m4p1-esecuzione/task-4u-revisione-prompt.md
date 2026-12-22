You review the two extra tasks of the first merge of piece 4p-1 (Task 4u-a: the checks on the four variants and eight reference shots; Task 4u-b: the first PC checklist, notes on old checklists, README.md, tools/README.md and §11 of the design) for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md; plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md). The repository has a code graph from graphify in graphify-out/ (it reflects the code; use `graphify def/callers/outline` for structural lookups before grep). Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing two tasks' implementation: first whether they match their requirements, then whether they are well-built. This is a task-scoped gate; a whole-branch review follows separately.

## What Was Requested

Read the two briefs: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-a-brief.md and task-4u-b-brief.md in the same folder. They are written by the coordinator from the plan's "Se si divide in due unioni" (first merge) and Tasks 9-10, restricted to what exists after Task 4.

Your main job is the one the project's rules give to the checklist's verifier (docs/memoria/come-si-fa.md, "Checklist PC"): read docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md step by step against the code at HEAD. The assistant on the owner's PC follows it to the letter and cannot ask questions. For every step: the command, key or label exists and is spelled as the game shows it (the mod's words from src/main/resources/assets/redstone_exoframes/lang/en_us.json; the base game's in Italian from the game's language file, whose location come-si-fa.md gives); every expectation ("you see", "the chat says", "nothing happens") is true in the code — cite the file:line that makes it true, or the evidence of a real-client run; the order of steps leaves the game in the state the next step assumes; nothing promises what the first half does not have (the brief's "Cosa non c'è ancora" list). The implementer's report names a code line for each expectation: verify them, do not trust them.

Also check: the notes added at the head of eight old checklists (each true: on Fabric the log now has one more ERROR line, "No data fixer registered for heavy_exoframe", which tools/log_allowlist.txt lists); README.md and tools/README.md (counts, commands, the new lines true in the code and the tools; the four grep checks of the brief); §11 of the design (facts match the reports and the scripts; no promise beyond the first half); the README change of 4u-a (tools/client/README.md) and the eight PNGs (open two or three to check they show what their names say). The implementer of 4u-b added some steps and README content beyond the brief, each with a reason in its report: judge them on their merits like any other content.

Global constraints that bind these tasks (from the plan's Global Constraints and the project's rules):
- Documents in Italian; the mod's player-facing words in English, exactly as in en_us.json (the mod is English only); the base game's words in Italian with the English in parentheses, as in the previous checklists.
- The checklist sections and form of docs/test-in-gioco/m4b1-riparare.md, the log rule of docs/test-in-gioco/m4d-grafica.md (all ERROR and WARN lines, with their traces).
- No names of AI models or vendors, no personal data ("il proprietario", "l'assistente sul PC"), no third-party names.
- No code changes in these tasks; graphify-out/ must not appear in the diff.

## What the Implementers Claim They Built

Read the reports: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-a-report.md and task-4u-b-report.md (same folder). The coordinator already resolved some of 4u-a's concerns (the ledger's rulings U-2 and U-3: check_log.py's dated-line gap is fixed in the final fix wave; the README values outside their old ranges stay); you need not re-raise them unless you find something new.

## Diff Under Review

**Base:** d5665b891e665148d6ef50828209ed5ae13bf816
**Head:** 32c0f7cff479b38e4790bd1403c7aedb30f71e75
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-d5665b8..32c0f7c.diff

The range has three commits: 0ffb0e6 (4u-a), 7f8d2f8 (the coordinator's memory notes, docs/memoria: not part of these tasks) and 32c0f7c (4u-b). Read the diff file once; open the code to verify the checklist, as said above. Your review is read-only on this checkout: do not mutate the working tree, the index, HEAD or branches. A throwaway real-client run is allowed only if a promised view cannot be judged from the code and the evidence, one at a time on this machine (tools/client/client_shot.sh, EXO_ACCEPT_EULA=true, the owner consented for cloud runs), with its folder in the session scratchpad.

## You Do Not Dispatch Subagents

Do all of this review yourself. Never spawn a subagent or another reviewer.

## Output Format

### Spec Compliance
- ✅ Spec compliant | ❌ Issues found: [with file:line]
- ⚠️ Cannot verify from diff: [what the coordinator should check]

### Checklist, step by step
One line per step: the step number, verified / wrong / unverifiable, and the file:line (or evidence) you checked.

### Strengths

### Issues
#### Critical (Must Fix)
#### Important (Should Fix)
#### Minor (Nice to Have)
For each issue: file:line, what's wrong, why it matters, how to fix.

### Assessment
**Task quality:** [Approved | Needs fixes]
**Reasoning:** [1-2 sentences]
