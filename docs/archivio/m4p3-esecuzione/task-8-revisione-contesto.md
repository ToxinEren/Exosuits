## Notes for this review

- **What this task is.** The thresholds of the two client sequences of the heavy frame (`tools/client/m4p1_shots.sh`, `m4p2_shots.sh`) were measured on a grey placeholder and with the camera at 4 blocks; the real art is in the game now and the camera stands at 6. This diff measures them again on the shots the previous task saved, and rewrites the texts around them. No new client run, nothing in `src/`.
- The design is §14.9 of the heavy design; the study is RP (`prove.md`) §1 and RC (`camera.md`) §5.4, in the folder of studies of this checkout.
- **Focused runs you may make** (seconds to a minute each, `nice -n 19`): the checks alone on a COPY of the saved shots, in a throwaway folder under <scratchpad>/m4p3/rev8/ (`M4P1_SOLO_CONTROLLI=1`, `M4P2_SOLO_CONTROLLI=1`; those modes write in the folder they check). The report names the folders of the shots. No Gradle, no real client, no server.
- Look in particular at:
  1. every constant that the brief's table marks for this task is there, and is what the rule gives from the measured value written next to it (half, rounded down to ten, for a count; the measured rectangle for a rectangle): redo the arithmetic of each one;
  2. a constant changed although the brief does not list it, or one that no longer lets its check fail: for each check, what broken drawing would it still refuse?
  3. `cella`: by day it looks inside `CELL_RECT`, in the dark on the whole shot, and the text says why (copper rings under the forearms);
  4. the red on the old shots: the list of the checks that fall is the brief's, and any difference is explained with numbers;
  5. the texts, in the header of the script, next to the constants and in `tools/client/README.md`: true at HEAD, in the present tense, no measure and no reason of the placeholder left; the entry of `oggi` says what it does not see (one view, from the front, by day);
  6. other branches are changing the same README and the same scripts: extra reflowing or renumbering is a finding.
