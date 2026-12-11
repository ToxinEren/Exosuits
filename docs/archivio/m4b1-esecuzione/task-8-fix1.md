Review fix round 1 of Task 8. The reviewer's report is /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-8-review.md: read T1 there in full. Fix exactly this finding, quoted from the reviewer:

- T1 (Important): `docs/test-in-gioco/m4b1-riparare.md:191`: in step 21, the bed is placed 2 blocks ahead, then the assistant steps back 2 and puts the suit on. The suit raises the eye to 2.67 and reach stays 4.5, so the bed's centre is about 4.97 away. A click there misses, the kit repairs in the air and "Leave the exoframe first" never shows, which looks like the accepted limit not happening. Fix: drop the step back, and require the bed's black outline before clicking.

T2, T3 and T4 are Minor and deferred to the final review: do not touch them.

Covering checks: the step's distances against the code (the suit's eye height, the reach with the suit on: cite the lines), the quoted texts against en_us.json and the game's language file, and `git diff --check`. No build is needed for a documents-only change; say so. One new commit on top of the current head (no amend: 259590a is pushed), signed, with the attribution lines, not pushed. Append a "Fix round 1 (review T1)" section to task-8-report.md with what changed and the checks run with their output, then reply with the short status contract.
