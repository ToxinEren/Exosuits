## Notes for this review

- **What this task is.** `heavy_design/checks.py` with the rules that the heavy's shape and painting must obey, `heavy.py` that writes nothing when a rule is broken, and eleven negative tests (30 to 40) in `tools/art/selftest.py` that show each rule can fail. The rules are in design §14.6; the exact numbers in RV (`controlli.md`) §2.2 to §2.6, in the folder of studies of this checkout.
- **Two runs are worth making**, one at a time, with `nice -n 19`: `python3 -I tools/art/selftest.py` (its CPU time matters, not the clock: the machine is busy) and `python3 -I tools/art/heavy.py --out <empty folder under <scratchpad>/m4p3/rev4/>`, whose three lines must still be those of gate step 6: atlas `3f9fa27f174102e5`, mask `6de9c9050a11c682`, bones `084f9a230016c2fd`.
- If one of the counts of the brief's table came out different, the report must give both numbers and the cause: judge the cause, do not take the new number for good because the test is green.
- Look in particular at:
  1. every row of the table is there with both halves (the defect with its number of problems and its message, and the same model without the defect giving 0), each test calls the rule it is about on the cubes it needs, and none passes because of another rule or because of an exception it did not expect;
  2. test 40: the check that stops `heavy.py` is the new one and not the overlaps that already stopped it; the painting is never called; the folder stays empty; and every rule is really called by `check` or `check_paint`;
  3. the tilt of the suit's head: down, with the snout going down; a wrong sign would pass always;
  4. the filling that proves the suit is closed: where it starts, its box, the two named openings and the sentence that says how they differ from the `WINDOW` and `COCKPIT` of `upper.py`;
  5. the separating axes and their tolerance (1e-6 on margins that are touched exactly), and the contact between rotated cubes (1e-3): the units, the pilot's pixels against the suit's;
  6. `SUIT_SCALE = 3.0` and `PILOT_LIFT_PX = 36.0`, each alone on its line;
  7. `tools/art/README.md`: the list of the heavy's checks and of the tests, true at HEAD; the messages in Italian, the identifiers in English.
- No code of the package's own checking scripts may be in the diff: they are outside the repository, and the names or comments of their design would give them away.
