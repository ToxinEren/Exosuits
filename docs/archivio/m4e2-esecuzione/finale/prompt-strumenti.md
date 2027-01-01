You make the last review of the measuring scripts of one piece of a Minecraft mod, before it is merged. Read first, in full, the instructions, and follow them to the letter:

/home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/comune.md

Your package, to read whole, in slices: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/strumenti.diff (everything under `tools/` but `check_jars.sh`, from the released commit 83ef076 to e43fea9, the head of the branch; the README comes last, with one line of context, because its lines are very long). The evidence of the runs, with their counts, is in task-3-prove/, task-5-prove/ and task-9-prove/ of that folder. The Java code is another reviewer's, already read: open it only to know what the scripts measure.

Look at the piece as a whole, which the reviews of the single tasks could not do. In particular:
- for each check of `m4e_shots.sh`, the plainest defect of the mod that it should see: does it fall? And the plainest right run that it would refuse: how often? A count from the evidence folders is worth more than an opinion;
- a measure that fails to run (an empty file, no paint found, one frame missing, a film cut short): does the check fall, or does it pass with nothing in hand?
- the thresholds: where each one comes from, how far it is from the right values and from the wrong ones, and what happens on a slower machine or with more frames a second;
- `suit_reference.py` and the game draw the same file of numbers: what would both get wrong together, and is there a third thing that says so?
- who runs these scripts a year from now, with nothing but the README and the head of each script: where do they stop?

Write the report to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/revisione-strumenti.md, early, and keep it current (this folder is ignored by git; it is the only place you may write besides <scratchpad>/m4e2/finale-strumenti/). Your final message: the verdict, the findings in one line each with their severity, the triage of the minors in one line each, and the path of the report.
