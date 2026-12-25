
Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- What changes, what it costs and whether it can be done is said only by `PaintPlan`; which regions a piece has only by `PaintRegions`; which dyes exist only by `DyePalette`: no other file compares a build with a slot, counts dyes per region or writes one of the sixteen colours (`DyePaletteTest` excepted).
- One `updatePlaced` per click, with the plan computed before it; dyes are taken only after it succeeded, and never from the cursor. Free is `getAbilities().instabuild`, never `isCreative()`.
- The view is compared with `equals` every tick: only copied lists and maps in its records, never an array. The saved format of the frames does not change by a byte, and `NbtKeys` only grows.
- The trial view keeps the build and the lights of the real one: never `new SuitView(pieces)`.
- Today's art, `tools/art/` (apart from the magenta threshold) and the suit's drawing classes do not change.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: @DOPO@ per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-@FILE@-report.md

