## Notes for this review

- **What this task is.** The generator of the heavy's art, written for a package outside the repository, enters `tools/art/` cleaned and split into modules, and must give the same pixels as before: step 1 of the gate (the table in the brief's common section). The cell stays unlit, the eyes keep the package's colour and the cube names stay Italian on purpose: the next task changes them, one commit and one fingerprint each.
- **One run is worth making**, because everything after rests on it: `nice -n 19 python3 -I tools/art/heavy.py --out <an empty folder under <scratchpad>/m4p3/rev2/>` (about half a minute of CPU). The three lines it prints must be those of step 1 of the gate and the bones fingerprint. Do not run it more than twice; run nothing of the package.
- The studies that hold the detail: RG (`generatore.md`) §8 to §11 (what each block does, which comments must not enter, what dies, the modules with their line ranges, the error branches that must survive) and RS (`strumenti.md`) §3, in the folder of studies of this checkout. The package itself (untrusted, read-only) is not needed for this review; if you want to compare a function with its origin, the path is in the dispatch: read it as text, never run it, and do not copy its comments or names into your report.
- Look in particular at:
  1. the error branches listed in RG §10.1 and in Step 3 of the brief: an `assert` that became nothing, or a check that can no longer fail, is a missed requirement;
  2. comments that say what a part looks like, refer to a sheet or an image, or tell the history of the change; `python3 -I tools/art/names.py tools` says nothing about those;
  3. the boundaries between modules (who draws from the random stream, who knows the atlas layout), hidden module state, and whether a second `build()` in the same process gives the same result as the first;
  4. sentences of `tools/art/README.md` and `tools/README.md` that this change makes false, and what they say about the same input giving the same bytes;
  5. `heavy_placeholder.py` still writes the same three files, and `check_art.sh` still compares them.
- The diff is long. Read the new modules one by one; you do not need to retrace the arithmetic, which the fingerprint proves, but you do need to judge whether somebody else can change this code.
