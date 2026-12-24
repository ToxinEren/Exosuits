# Lens: the design against the finished code

Package: `W/finale/design.diff` (the heavy design §12, §13 and the smaller edits; the edits to the M4 and M3 designs). The heavy design is the binding requirement of this piece and the first thing read by whoever starts the next one (4p-3, the real art of the heavy; 4b-2, painting; 4e, animations; the farther camera).

1. **§12, sentence by sentence, against the code**: numbers, conditions, order of the checks, names. Build a table requirement → code (file:line) → test that would go red without it. Report the requirements with no code, those whose code does something else, and those that no automatic test and no client sequence holds, if a regression there would reach a player unseen. Mind the paragraphs corrected twice (§12.6, §12.7, §12.8, §12.14): an older sentence may survive next to the newer one.
2. **§13**: is everything the next piece needs there, once, true and findable? The limits left (`W/final-review-rulings.md`, minors 1-4, 16, 17, 24-26), the ready remedies, the owner's answers and the questions still open, the state of the heavy's package, what the art must keep (the mask of the lights, `BuildLook`, `StationLayout`, the size of the icon, the number of bones, the tool that measures). Would somebody who has only the repository know where to start?
3. **References**: every "§" cited in the changed lines exists and says that; every file, test and class named exists; the M4 and M3 designs do not still state what the heavy design replaced; the same number is the same everywhere (2.1 and 4.2; 30 and 15; 0.75; 22 pixels; 4.95 and 5; 0x383838; 1 RE; 502 and 316).
4. **The owner's answers** (§3.12, and §9 of the M4 design): what the piece promised to them, it did; what it did not is written as still to do.
5. **The rulings as a whole** (`W/final-review-rulings.md`): two that contradict each other, one whose stated cost is wrong, one you would decide differently, with the evidence.

No deferred minors in your area beyond those named above: give your verdict on 1, 2, 3, 4 only if the design's words change it.
