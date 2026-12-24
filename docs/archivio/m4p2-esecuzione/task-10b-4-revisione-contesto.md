## Notes for this review

- **This is the last half of the documents task**: what waited for the forty-eight client runs. Its request is in three files next to this prompt: `task-10b-prove/ultima-meta.md` (every place with today's text and the new one; the places marked "se" are applied only when the thing happened), `task-10b-prove/tabella-48.txt` (the table of the forty-eight runs, all ended with exit code 0) and `task-10b-prove/osservazioni.md` (three small observations of an earlier re-review). Of the places marked "se" the coordinator asked for `d13-unione`, `d13-revisione` and, if in line, `d13-tempi`; none of the four that wait for an answer of the owner.
- The report file is the report of the whole task: judge only its last section, the one on this last half. The earlier parts were reviewed and approved.
- **Where the commit is**: not in the main checkout yet, but in the clone `<scratchpad>/m4p2/clone-documenti` (branch `m4p2-ultima-meta`, HEAD `b3b22f3`): read the files there. The main checkout has the same base plus one commit of notes.
- Another task writes the measured values in `tools/client/**` and the eighteen reference shots in `docs/test-in-gioco/m4p2-screenshot/`; its commit goes on the branch before this one, and both reach `main` together. So a folder or a shot that is missing in the clone is not a finding by itself: check that every name cited is one of the eighteen that `task-9-prove/tempo3.py` (next to this prompt) writes.
- Points to check, in this order:
  1. every number that this diff writes against `tabella-48.txt`, reading the row of the sequence and of the variant it speaks of;
  2. "sulle quattro varianti", "sono verificate nel cloud" and the like: each such sentence must be true of the thing it names (client runs, dedicated servers, tests in the world), and must not claim anything about the PC or about the production jars, which only the PC tries;
  3. a text that keeps saying that something waits for the runs, or that the piece is not finished;
  4. the three observations: read the passages they name, not only the changed line;
  5. that nothing else changed.
- The diff has very long lines (whole paragraphs): the same diff word by word, without context, is `review-e8f658d..b3b22f3-parole.txt` next to it (`[-removed-]`, `{+added+}`): start there and read the whole paragraphs in the clone. No Gradle, no client, no server; change nothing; `nice -n 19` in front of anything that runs for more than a few seconds.
