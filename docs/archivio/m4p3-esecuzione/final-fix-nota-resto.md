## What to know about this area

- The game must not change: no pixel of the art, no threshold, no box of the measuring scripts, unless an entry says so. `git diff --stat <FIX_BASE> <HEAD> -- src tools/art` shows at a glance what the wave touched there.
- The new mode of `arm_measure.sh` counts a dim red that `luci` does not see. Two things the second reader asked for: the threshold is an argument of the function and never a variable that the environment can set; the new mode prints its own name. Try both: an inherited variable must not change what `luci` answers.
- You may run the fast tools: the `--selftest` of the scripts, and the checks alone (`M4P1_SOLO_CONTROLLI=1`, `M4P2_SOLO_CONTROLLI=1`, `M4P3_SOLO_CONTROLLI=1`) on COPIES of the shots in <scratchpad>/m4p3/corse/finali/<variant>/<sequence>/: that mode writes in the folder it checks.
- For the sentences: each one must be true against the code or the game, not only against the list. The game's classes can be read with `javap` in <scratchpad>/m4p2/onda/jar/<variant>.jar (`unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS` first).
