## Notes for this review

- **What this task is.** In the heavy suit, on 1.20.1, some items ignore the aimed block and cast a ray of their own from the eyes, 5.0 long: buckets, boats, lily pads, bottles, spawn eggs on water, ender eyes on Fabric; the brush on Fabric and on Forge. Now that ray is as long as the heavy's aim, 5.75, out of creative. The owner asked for it on 24 December. The spec is design §14.15, whole; the heavy's reach is §3.4.
- **What you may run**: `graphify` and reads. Gradle and the client are the implementer's: the report has the builds, the JUnit, the jars, the game tests and the client runs. The game's classes can be read with `javap` in <scratchpad>/m4p2/onda/jar/<variant>.jar (`unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS` first).
- Look in particular at:
  1. `SuitReach` (common to both sides): the rule is one, `HeavyReach` uses it and no longer has a copy; a null entity, an entity that is not a player, a player without the heavy and a player in creative get the game's number back unchanged; a `RuntimeException` is logged once and the game's number stays; nothing of the client package in it;
  2. the two mixins: full descriptors, one single call each, no logic; `require = 4` on the item's ray and why; `index = 2` on the brush; the static handler for a static target; no MixinExtras in a class that Forge 1.20.1 loads;
  3. the two mixin configurations and `build.gradle.kts`: each class is compiled only where a configuration lists it, and every configuration lists only classes that its jar holds; the Fabric-only one changed package, so the old entry must be written with its folder;
  4. `tools/check_jars.sh` (e2) and (e3): the names expected in the jars, the three planted defects, and that the defects the old check caught are still caught;
  5. the game tests: they fail for the right reason without the hooks (the report quotes the messages), the distances are those of the brief, they clean up also when an assertion fails, and today's frame is really tried;
  6. the boat step in run C of `m4p1_shots.sh`: it disturbs neither the steps after it nor the list of `Aim` lines; the red run stops at that step and at no other;
  7. the texts: `docs/compat.md` (the declared limit is gone, what remains is true), the checklist of the 4p-1, `tools/README.md`, `tools/client/README.md`, the Javadoc that say where the reach comes from on Fabric 1.20.1. No sentence left that says the aim's mixin is the only one of the Fabric-only configuration.
- `docs/superpowers/` holds the design and the plan, written by the coordinator: they are not part of the diff.
