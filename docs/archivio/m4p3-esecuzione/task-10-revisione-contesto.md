## Notes for this review

- **What this task is, and which half you review.** While its wearer crouches, the heavy suit, drawn three times larger than the player, brings its bust down three times as much; the pilot inside did not follow, and with the real art their head would come out of the suit's neck. Steps 1 and 2 (the Java and its tests) are this diff; the check in the real client (Steps 3 to 5 of the brief) is a later one, after the real art is in the game: nothing under `tools/client/` belongs here.
- The design is §14.13 of the heavy design; the study is RV (`controlli.md`) §5, in the folder of studies of this checkout.
- **What you may run**: `graphify` and reads. Gradle is the implementer's: the report has the builds, the JUnit, the jars and the game tests. The game's classes can be read with `javap` in <scratchpad>/m4p2/onda/jar/<variant>.jar (`unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS` first).
- Look in particular at:
  1. the signs and the units: in the player model's space y grows downwards and z towards the back; the numbers are pixels of the model, the `PoseStack` wants blocks; `raise` has already moved and the player's own scale applies: is the shift applied in the space the design says?
  2. the order and the balance of the calls: `onScale` applies after `raise`; `SuitLayer.render` undoes it around the drawing of the suit with its own push and pop, also when the drawing throws or returns early; `onBeforeHand` takes it away from the item, right and left; no other layer (the player's armour, cape, elytra, head item) needs or loses it without the design saying so;
  3. the condition: the same `isCrouching()` in the three places, for the local player and for one seen by somebody else, and the same answer the game uses to pick the crouching pose (flying, swimming, riding, sleeping);
  4. with `STANDARD`, crouched or not, and with `HEAVY` standing, no method calls anything on the `PoseStack`: the test asks for equality to the bit, with no tolerance;
  5. the JUnit: each new test was seen red for the reason the brief gives, the reference numbers are the game's (body tilted 0.5 rad and 3.2 down, head 4.2, arms 3.2), and the tolerance 0.02 is explained;
  6. the methods without callers are gone and nothing names them any more, not even a Javadoc `{@link}`;
  7. `docs/compat.md`: the rows on `SuitLayer`, `PilotPose`, the numbers of `BuildLook`, `onScale` and `handShiftPx` true at HEAD.
