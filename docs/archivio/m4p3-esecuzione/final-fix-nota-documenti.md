## What to know about this area

- Only documents change: `git diff --stat <FIX_BASE> <HEAD>` must show five files and no code, art, threshold or reference shot. There is no "red without the fix" to try: instead, check that each new sentence is TRUE against its source (the scripts in `tools/client/`, `tools/art/heavy_design/`, the study reports in `docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/`, the design of milestone 4 for part 4e, the committed geometry), and that the checklist, followed in order from step 5 to step 9 and from step 15 to step 20, leaves the person where the next step needs them: suit on or off, hour, place, F1 and F5 counts.
- Look for the same wrong statement elsewhere in the same five files: if a corrected sentence still contradicts another one there, that is an open entry.
- The checklist is read by a person at a PC who cannot ask: a step that can be misread is a problem of the diff if the diff wrote it.
- `docs/arte/README.md` is read by a JUnit test (`TierPaletteTest`): the line with the two colours must be unchanged.
- The coordinator is replaying steps 5-9 and 16-17 in the real client: you do not need to.
