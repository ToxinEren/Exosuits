## Notes for this review

- **What this task is, and which half you review.** A new sequence for the real client, `tools/client/m4p3_shots.sh`: four heavies in a row, seen from the front and from behind, by day and in the dark, and compared pixel by pixel with the image that `suit_reference.py` computes from the files of the art. This diff is Step 1 up to its first commit, tried on the grey placeholder; the runs with the real art, `REF_MAX` and the reds of Steps 2 to 5 are a later diff.
- The design is §14.9 of the heavy design; the study is RP (`prove.md`) §2 (scene, steps, checks) and §6.4, in the folder of studies of this checkout. The model is `tools/client/m4p2_shots.sh` with `measure_lib.sh`.
- **On the placeholder three checks are meant to fail**: `retro` (coplanar strips of the placeholder), `luci-fronte` and `occhi` (the placeholder has only the back cell lit, so there is no expected pixel where the check wants at least one). `fronte` and `luci-retro` must pass. The report gives the reason of each `KO` with its numbers: judge whether the reasons are those.
- **Focused runs you may make** (seconds each, `nice -n 19`, in a throwaway folder under <scratchpad>/m4p3/rev11/): the checks alone on the implementer's saved shots (`M4P3_SOLO_CONTROLLI=1`, on a copy of the folder), and the self-tests. No Gradle, no real client, no server.
- Look in particular at:
  1. every check can fail and says where it looks; a run that draws nothing, a missing shot, a shot of another run or an empty reference never end in `OK` (the minimum of the row's pixels, at least one expected light);
  2. numpy missing: exit 2 before the game starts, with the reason;
  3. the rules of measured shots in `tools/client/README.md`: the first shot at least 12 seconds after the first step, F1 and F5 even, no measured shot by day after the dark box, the interface visible in the dark; every step that the mod could refuse with a 0 is looked at by the next one;
  4. the cameras written once and used both by the steps and by the reference: two copies of the same numbers that nothing ties are a finding;
  5. `EXO_SHOT_*` variables inherited from the shell: unset like the other sequences;
  6. the texts: the script's header with the same headings as its model, the rows of `tools/client/README.md` and `tools/README.md`, what the sequence does not cover; Italian messages, comments that cite the design only; no reflowing of paragraphs that other branches are changing.
