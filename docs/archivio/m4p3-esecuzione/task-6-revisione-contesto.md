## Notes for this review

- **What this task is.** `tools/client/suit_reference.py` draws the scene from the repository's files the way the game draws it, and counts the pixels that differ from a shot of the real client. Later tasks call it from two sequences: its command line, its exit codes and the names of the values it prints are fixed in the brief. The check `oggi` in `m4p1_shots.sh` is the first user: it guards today's frame for the whole part.
- The recipe is RP (`prove.md`) §2.6, with the faults of §2.4, in the folder of studies of this checkout; the design is §14.9.
- **Focused runs you may make** (a few seconds each, `nice -n 19`, output under <scratchpad>/m4p3/rev6/): the selftest once, and one `compare` on saved shots, read-only, for example <scratchpad>/m4p2/t9/corse-3/1.21.1-neoforge/m4p1/{piazzato-oggi,vuoto}.png with the camera and the suit of Step 3 of the brief. Never run `M4P1_SOLO_CONTROLLI=1` on the original folder: it writes there.
- Look in particular at:
  1. whether each fault of the selftest would really be caught by the comparison (a test that passes for another reason is worth nothing), and whether the good scene is compared with something that does not come from the same function;
  2. the rule for a wrong pixel: nine neighbours, 4 %, in both directions; an empty reference or an empty shot must not give "0 wrong pixels" with exit 0;
  3. what happens when a file is missing, the shot has another size, numpy or `convert` is missing: exit 2 with a message, never a trace and never an OK;
  4. constants that live in two places (tints, light, scale and lift of the two builds): each must say where it comes from, and what would notice if the game's value changed;
  5. `m4p1_shots.sh`: the number of checks and the header agree, the threshold carries the measured value next to it, and the sequence says that numpy is missing before it starts the game;
  6. the sentences of the two README files: true at HEAD, and "Cosa non copre" says what this comparison cannot see.
- `tools/client/README.md` and `m4p1_shots.sh` are also changed by another branch that merges later: extra reflowing or renumbering here is a finding, because it makes conflicts.

- **Requirements changed after the brief was written** (recorded by the coordinator when the task was delivered, so that you can read the report against them): (a) for the grey placeholder the expected value of Step 3 is 11 wrong pixels, not 0: two boxes share a plane there and the recipe has no rule for a tie; `REF_MAX` stays 20. (b) The brief's table says that `oggi` rejects a change "in the files": it cannot once the shots are taken again, because the reference reads the same files; `tools/check_art.sh` guards the files. What the script's header and the README say about it is for you to check like any other sentence.
