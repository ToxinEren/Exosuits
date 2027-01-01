Second round of your task: the numbers, and what the wave of corrections changed. Same checkout, same rules, same report file (add a section "Secondo giro").

**First bring your clone up to date**: the coordinator's branch has moved (the wave, `67e3677..e960372`; a plan for the next piece; memory). `git fetch /home/user/exosuits m4e-primo-istante && git merge FETCH_HEAD` in your clone is fine: only your own commits are carried to the branch. Then read `finale/ondata-report.md` in the folder of your report, and the heads of `tools/client/film.py` and `tools/client/m4e_shots.sh` as they are now.

**The numbers** (final runs, commit `e960372`, 1 January 2027, 00:28-00:53 UTC):
- `m4e_shots.sh` on the four variants: 30 checks out of 30 on each (14 per build, 2 for the hands); 342-360 seconds, so about six minutes; 1.3 GB of films each. In all 56 entries, 8 of them from a boat, and 48 exits without one wrong frame.
- Centre of the back lights in those entries: 478.7-479.1 with today's frame against 478.7 of the still suit, 479.5 against 479.4 with the heavy.
- `m4b_shots.sh` lasts 266-325 seconds on the two variants measured so far: write "da quattro a sei minuti".
- `velo-livello` (the veil of the station): 320 and 320 pixels changed in the two windows, on every variant run so far.
- The dedicated server: 28 checks on 1.20.1-forge, 34 on 1.21.1-neoforge.
- The six older sequences (`m3b`, `m4b`, `m3c`, `m3c_rules`, `m3d`, `m4p1`) and the server have passed on 1.21.1-neoforge and 1.20.1-forge; 1.21.1-fabric and 1.20.1-fabric are running now. **Write the sentences as if the last two had passed too, with no `@@` left**: the coordinator merges your commits only after seeing them pass, and corrects the sentence if a number differs.

**What to change:**
1. Every `@@` of your table.
2. The sentences you listed as aged by the wave: 18 pixels instead of 20, where the suit arrives now, the window of the hands (the paint of the arm is looked for from the first frame without the exoframe), ffmpeg from 5.1, what `mani-ingresso` and `mani-r` prove, the date of "Già verificato".
3. Design M4 §23.7, the list of the in-world tests: two additions of the wave, inside tests that were there (who is reborn does not inherit the count of the entry; a refused exit sends no slot). And §23.11: the line on how the measure of the films was wrong both ways, with how it was corrected, in two sentences.
4. The sentences that say `velo-livello` was seen only on 1.21.1-neoforge: the head of `tools/client/m4b_shots.sh` (a comment), `tools/client/README.md`, `docs/test-in-gioco/m4b-riparare-verniciare.md`. This is the only line of a script you may touch.
5. `README.md`, where the plans are listed: the plan of the next piece, `docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md`, if that list is meant to be complete.
6. §23.11, "Per la 4e-2": the plan now exists and has already taken those points; say in one line where it is, and keep only what the plan does not say.

The three pictures of `docs/test-in-gioco/m3b-screenshot/` are the coordinator's, as you wrote.

Then the end-of-task checks again, a commit, and the same short answer as before.
