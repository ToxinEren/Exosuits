
Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- Only the numbers of the approved movement: rows "Oggi, A" and "Pesante, A" of docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md, in tools/art/designs/suit_opening.json and in the constants of `SuitOpening`, with a JUnit that compares them.
- At rest not one pixel changes: the rest pose is made of exact positive zeros, and all 39 bones are written at every draw, zeros included, by the worn suit, the first-person arm, the station preview and the placed frames.
- The pose is an argument of the drawing, read once per draw by the caller: never a field of `SuitView`, never looked up by entity inside the renderer. The `armor*` bones, the torso and the legs are never moved.
- Under `src/main/resources*` only `en_us.json` changes, with the answers of the debug command; no new mixin class (an existing one may grow), no config key, no saved data, no `.geo.json`, texture, mask or animation file; `tools/log_allowlist.txt` does not change.
- Packet handlers never throw and trust nothing: a value out of range or an entity the client does not know do nothing.
- Nothing of the first piece changes: entry, announcement, armour slots, then the frame goes, in the same tick; no game packet is made up to move somebody.
- `core/` is plain Java, and each new type of it is named in a test; Stonecutter conditions only in `compat/impl/`, `platform/` and `compat/Ids.java`.
- Every threshold of a pixel count is half of what `1.21.1-neoforge` measured, rounded down to the ten, written at the head of the script with the measured value; every check says where it looks and can fail.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: @DOPO@ per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-@FILE@-report.md

