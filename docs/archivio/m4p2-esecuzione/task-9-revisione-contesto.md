In short: the measures of the whole piece on the four variants, after the last change of the code. No source of the mod changes: only thresholds' comments, ranges, durations and reference shots. The coordinator ran the forty-eight client runs with a loop and handed the results over; the implementer ran the dedicated servers. A number written in a script or in the README must be found in a run's output; a threshold that moved must have its reason beside it.

## Notes for this review

- **One commit only**: `5fb8bd3`, on the branch of the main checkout (the implementer made it as `c41f56e` in a clone and the coordinator brought it over unchanged). In the eleven sequences and in the README only comments and texts change: no line of code of a script, no threshold. Eighteen PNG files are new.
- **Where the numbers come from**: the outputs of the forty-eight runs in `<scratchpad>/m4p2/t9/corse-3/` (one folder per variant and sequence), and their table `task-10b-prove/tabella-48.txt` next to this prompt. `task-9-prove/tempo3.py` is the script that applied the places, `task-9-prove/dove.md` lists them, and `onda/correzioni_strumenti.py` holds the eight text corrections (S1-S8) of the last whole-branch review, applied after them.
- Points to check, in this order:
  1. at least fifteen of the numbers written (thresholds' measured values, ranges, durations), spread over all the sequences, against the table or the output of the run of that variant; name them in the report;
  2. every sentence that says "sulle quattro varianti" or gives a range: it must be true of all four;
  3. that the code of the scripts is untouched: in the diff of `tools/client/*.sh` every changed line is a comment;
  4. the eight corrections S1-S8: applied, once each, and true of the script they speak of;
  5. six of the eighteen shots, three per variant: open them and say what they show and whether it is what their name says; no debug text, no player name, no path in the picture;
  6. the README of the client tools and the headers of the sequences say the same things: number of checks, durations, what each check refuses.
- The dedicated servers are in `task-9-prove/` too (`server.txt` and the like): the report says which variants started, what was read back after the restart, and with which logs.
- No Gradle, no client, no server; change nothing; `nice -n 19` in front of anything that runs for more than a few seconds.
