# Lens: `docs/compat.md` and `README.md`

Package: `W/finale/compat.diff` (very long lines: read it in slices). Then read `docs/compat.md` and `README.md` whole from the files: a sentence nobody touched can be false because of this piece.

Who reads them: the maintainer who opens a file of this mod after months, or who ports it to the next game version; and, for `README.md`, anyone who lands on the public repository.

1. **Every line changed by the piece**: the class, method, file, key and test it names exist and do what the sentence says; "sulle quattro varianti" is true on the four; a claim about the game's or a loader's bytecode holds in the jar (javap). Read the code, not the sentence next to it.
2. **Lines not changed that the piece made false**: the click zones, who may enter a frame and with which cell, the lights, the tooltip, the recipes (count and shapes), the station's packet and its version, the summary keys, the config sections, the mixins and their targets, the allow lists of the log, the test world of Forge 1.20.1, the counts of tests and sequences, the arrival from a portal, the reach.
3. **"Limiti noti e rinvii"**: each limit is still true, says who meets it and what to do, and what to do works. A limit already corrected in the code and still listed is a defect; so is one that the code has and nobody wrote (the re-reads: `W/onda/rilievi-8c.md`, `W/onda/rilievi-8e.md`).
4. **Contradictions** between `docs/compat.md`, `README.md`, `tools/README.md`, `tools/client/README.md`, the heavy design §12-13 and the checklists: the same fact told in two ways.
5. **`README.md`**: could a newcomer build, test and run the mod with it? Are the steps of the user's side (what the mod is, what works today, what does not) right for the state after this piece? Values and times of the forty-eight runs, the count of the game tests and the folder of the new shots arrive later: not findings.

Deferred minors to triage (`W/final-review-rulings.md`, "Minor rimandati"): 9, 10, 23, 27.
