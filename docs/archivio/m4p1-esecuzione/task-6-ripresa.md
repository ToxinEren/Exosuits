# Task 6: resuming after an interruption

You take over Task 6 from an implementer that was stopped by mistake at about 09:26 UTC on 18/12, in the middle of the task. Read, in this order:
1. /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-incarico.md, your assignment: the brief, the rules, the report contract. Its BASE is 69bb99d16fa39d844a7b4bd11550accddc85970c.
2. /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-report.md, the previous implementer's report: what it did in Steps 1-4, the first Step 5 run on 1.21.1-neoforge, and its Step 6 analysis with the projection.
3. This file: the coordinator's decision on Step 6 and what to do first.

## State you inherit

- Nothing of Task 6 is committed: HEAD is 69bb99d. The previous implementer's work is in the working tree, uncommitted:
  - modified: docs/compat.md, src/main/java/com/toxineren/exoframes/client/FirstPersonArm.java, src/main/java/com/toxineren/exoframes/client/PilotPose.java, src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java, src/test/java/com/toxineren/exoframes/client/FirstPersonArmTest.java, src/test/java/com/toxineren/exoframes/client/HudLayoutTest.java, src/test/java/com/toxineren/exoframes/client/PilotPoseTest.java, tools/client/m4p1_shots.sh;
  - new: src/test/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImplTest.java.
- Its evidence is in task-6-prove/ (tdd/, client/, proiezione/ with proj.py and proiezione.txt). Its first run folder is in the session scratchpad, as the report says.
- No client, Xvfb or server is running. The idle Gradle daemon is alive and can be reused.
- What the report says was done: Steps 1-4. RED was 16 compile errors. 474 JUnit passed on 1.20.1-forge and 1.21.1-neoforge (the Step 3 build). SuitRendererImplTest passed 3/3 on the four variants. In the first Step 5 run on 1.21.1-neoforge (315 s, empty log-checks in A and B), `barra` was 804 with the right arm and 792 with the left; WORN_RECT was re-measured to 288x308+336+215 with the head limit.

## First: check the inherited work, then commit it

1. Read the diff of the working tree against 69bb99d and check it against the brief's Steps 1-4. Treat the report as claims to verify. Fix what is wrong; say in your report what you changed and why.
2. Run the covering JUnit (PilotPoseTest, FirstPersonArmTest, HudLayoutTest, SuitRendererImplTest) with `./gradlew --console=plain :1.21.1-neoforge:test` and check the count (474).
3. Commit Steps 1-4 right away, as their own commit, with explicit paths: the Java, the tests, tools/client/m4p1_shots.sh and docs/compat.md as they are, even if the script still has values "da misurare". Never amend; do not push.

Why commit early: at 11:00 UTC the session moves to a plan with lower usage limits, and the work may be cut then. Commit again when Step 6 is green (generator, test, `check_art`), before the long client runs. Keep task-6-report.md current as you go: append under a heading "## Ripresa (nuovo implementatore)" and do not rewrite the previous implementer's sections.

## The coordinator's decision on Step 6

Take road 1 of the report: shrink the front of the forearm piece boxes. Do not use a shift.

Why: design §10.4 ("Le misure sono della geometria vera") wants K 1.3 without a shift, and says "se una scatola del segnaposto entra nel rettangolo della barra, si stringe la scatola e K resta". A shift would pre-empt the owner's open question 11. The plan's "(fuori dall'avambraccio e dalla mano, che non cambiano)" cannot hold literally, since in first person only the hand and the forearm are on screen. So: the frame forearm and the 12 hand cubes do not change, and the piece boxes around them shrink. That also makes design §4.5's "non è più largo di quello vero, così il braccio in prima persona non è più grosso" true again (it is false today, 261 px against 231).

Constraints:
1. **What changes:** only the front (-z) of the piece boxes below the elbow: p1, p2 and the `n` zone of `pieceRightArm_s<k>`, plus the two p2 slabs at the wrist and beside the thumb, mirrored on the left arm. Nothing above the elbow changes. K stays 1.3 and `armShiftPx` stays 0.
2. **Where the edge comes from:** choose the front so that the left edge of the armed arm in first person comes from the bare frame (the hand), not from a piece box. Check it first with the projection (task-6-prove/proiezione/proj.py), then with the measurement. Then `barra` with pieces equals `barra` of the bare frame on every variant. The report's z -2.0 looks like it does this (the projection gives 250x171+669+369, the bare edge); say in the report which box gives the leftmost column.
3. **No new coplanar fronts:**
   - Today the fronts are staggered. Keep a stagger, or the 0.05 px inset of design §4.5 (rewritten after Task 5; read it), so that n, p1 and p2 never share a front plane where their footprints overlap, n against p1 included. Every box stays at least `MIN_THICKNESS` thick.
   - Re-run coplanar.py and exposed.py (/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1d-prove/dopo-D4/) and visible.py (/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-5-prove/coplanari/) with `python3 -I`, from outside the repository. Put the outputs in task-6-prove/coplanari/ and report the pairs before and after.
   - `$W heavy scrap 0 FF00FF FF00FF` paints p1 and p2 the same magenta, so the arm shots cannot show combing between them. Take one extra first-person shot of the heavy arm with primary FF00FF and secondary 00FF00: a one-off client_shot.sh run, not a new step of the sequence. Do it on 1.21.1-neoforge and on one other variant, look at it magnified (`convert ... -crop ... -filter point -resize 1600%`), and put it in task-6-prove/.
4. **The test:**
   - `everyBoneFillsItsEnvelopeExceptTheVoids` (the brief's `everyBoneStaysInsideItsEnvelopeAndTouchesIt`) excludes by name each bone that no longer touches its envelope: `pieceRightArm_s<k>_n` at z -2.75 and its mirror. Give the reason in the Javadoc: design §10.4, a placeholder box that enters the bar is shrunk and K stays.
   - The exact-fill predicate gets the new forearm front.
   - The three small Task 5 review findings that come with Step 6 (in task-6-incarico.md) apply.
5. **Zero margin:** if `barra` with pieces is above 0 on a variant while `nudo` is 0, shrink further; never loosen a threshold. If `nudo` itself is above 0 on any variant, stop and report NEEDS_CONTEXT, with the hand and K untouched.
6. **HudLayoutTest:** keep 95 and 85 if the armed arm comes back to column 670. If the measurement gives other numbers, write them (design §10.4: "95 e 85 si rimisurano sul segnaposto") and report them.
7. **The design:** §4.5 (the forearm piece space, the pair list) and §11 belong to the coordinator. Do not touch the design.
8. **The rest of the task:** after Step 6, do Step 5 again on the four variants (runs A and B), then `m3d_shots.sh` on the four variants, then Step 7 (the documents, the end-of-task commands, the commit).
9. **The previous implementer's three choices:** WORN_RECT re-measured with the head limit, no extra `$F1` after the pilot step (the pilot step already ends with the interface visible, and one more F1 would hide it), and `PilotPose.applies` removed (it was used only by the two entry points, which now take the view once). Keep them if you agree after checking, give the reason for each in the report, and say so if you change one. The reviewer will check them.
