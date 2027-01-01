The findings come from the last review of the whole piece. Their full text, with the evidence, is in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/finale/revisione-strumenti.md (numbers 1-7) and, for number 9, in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/finale/revisione-codice.md ("Che cosa i test nuovi non vedrebbero"). What the coordinator decided on each, and so what must be there now:

1. (Important) `film.py` passes five wrong films. Wanted: 2 pixels where the frame stands alone (`prima` in the entries, `dopo` in the exits), 14 only for the suit; a `prima` after the first `dopo` counts as `altro`; the frame alone at the end of an exit within 2 pixels of the measured place (447/730, 412/751), written at the head of the script; the lamps count in the exits too; `dopo` in the entries wants at least nine tenths of the paint of the reference.
2. (Important) A right entry of the heavy frame can give `KO` because of the copper rings of the arms. Wanted: the lamps are counted only within 60 columns of the centre of the reference's; the two thresholds on the centre do not move.
3. (Important) The suit's arm that appears at once, entering in first person, passes. Wanted: not one magenta pixel in the rectangle of the arm from the first frame without the exoframe up to 200 ms.
4. (Important) Nobody checks that who enters stands in the frame's place. Wanted: a check on the server after each entry (within 0.1 blocks), and no sentence that promises more than the film can see.
5. (Minor) With checks only, a folder of another variant passes. Wanted: refused, for every sequence that uses `measure_lib.sh`, with its self-test case.
6. (Minor) An ffmpeg that cannot do what `film.py` asks is discovered after the two runs. Wanted: refused at the start, next to numpy; the `ERRORE:` line of `film.py` reaches the `KO` line.
7. (Minor) Wrong numbers in tools/client/README.md. Wanted: corrected from the films.
8. (Minor) `tools/client/m3b_shots.sh:18-20`: a sentence made false by this piece.
9. (Minor) Two gaps in the in-world tests. Wanted, inside methods that exist (the count stays 369): the clock does not survive a rebirth; a refused exit sends no `EQUIPMENT`.
10. (Part of the plan, Task 7, Step 1) One entry from a boat for each of the two builds, with the server checks (within 0.1 blocks, the boat empty), each check seen red once.

The coordinator accepts the five choices that the report lists under "Dove ho deciso io"; judge whether they keep the intent of the finding, not whether they follow its letter. The implementer declares one residue, the paint threshold left at nine tenths: say what you think of it, but it is the decided value.
