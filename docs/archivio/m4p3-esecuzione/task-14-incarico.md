You are implementing Task 14: "Secchi, barche, ninfee e bottiglie lontani come gli altri clic", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-14-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 14 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the owner answered on 24 December that, in the heavy suit, buckets, boats, lily pads, bottles "and so on" must reach as far as the other clicks on Fabric 1.20.1 too. The aim of the heavy already reaches 5.75 blocks there (`GameRendererReachMixin`, `client/HeavyReach`); these items ignore the aimed block and cast a ray of their own from the eyes, on both sides, 5.0 long. The brush does the same on both 1.20.1 loaders. This task is new code in `src/`, asked for after the plan was written: design §14.15 is its spec, whole.
- Read design §14.15 whole, §3.4 (the reach of the heavy, and why the aim discards some blocks on Fabric 1.20.1) and §11 where it speaks of the priority 1500 and of `@ModifyExpressionValue` next to other mods. Then `client/HeavyReach`, `mixin/client/fabric/GameRendererReachMixin` and `client/SuitCamera` with their tests: they are the models to follow (an entry point that never throws and logs once, a pure rule beside it that the JUnit tests, a mixin that is one single call).
- **Facts already read with javap in the game's jars** (<scratchpad>/m4p2/onda/jar/<variant>.jar; `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS` first): `Item.getPlayerPOVHitResult(Level, Player, ClipContext.Fluid)` is `protected static`; on Fabric 1.20.1 it loads the constant 5.0d four times (one goes into a local nobody reads, the other three multiply x, y and z); on Forge 1.20.1 it uses the attribute of the block reach plus 0.5, on 1.21.1 `blockInteractionRange()`. `BrushItem.calculateHitResult(LivingEntity)` is a private instance method; on 1.20.1 it passes a static field (5.0) as the third argument of `ProjectileUtil.getHitResultOnViewVector`, on 1.21.1 `blockInteractionRange()`. `ServerGamePacketListenerImpl.handleUseItem` has no distance check on 1.20.1.
- The names after remapping: `Item` is `class_1792`, `getPlayerPOVHitResult` is `method_7872`; `BrushItem` is `class_8162`, `calculateHitResult` is `method_49999` on Fabric and `m_280200_` on Forge; `ProjectileUtil` is `class_1675`, `getHitResultOnViewVector` is `method_49998` on Fabric and `m_278180_` on Forge.
- Forge 1.20.1 ships Mixin 0.8.5 and no MixinExtras: `@ModifyExpressionValue` cannot be used in a class of the common 1.20.1 configuration. That is why the brush has a `@ModifyArg`.
- `SuitReach` lives in `frame/`, common to both sides: nothing of `net.minecraft.client` there, not even in a comment (`tools/check_sources.sh`). `ItemReachMixin` cannot live under `mixin/client/` for the same reason: hence the new folder `mixin/fabric/` and the root as the package of the Fabric-only configuration.
- `tools/check_jars.sh`: read (e2) and (e3) whole before touching them. Seven planted defects are told in `docs/compat.md` for (e3): the ones that still make sense must still be caught after your change; redo at least the three of the brief, on copies of the jars, never on the jars in `build/libs`.
- The game tests: the counts come from the lines `add(tests, "…")`, and every test cleans up after itself (`GameTestKit`, class Javadoc). The mock player that says "not creative" is `Compat.gameTests().operatorPlayer(helper)` in survival; the heavy is put on with `exoframeCommand(helper, player, 2, "debug wear heavy scrap")` and `SuitTick.tick`, as in `reachModifiersFollowTheBuild`. The water must be gone before the next tick, the boat discarded, also when an assertion fails (`finally`). If the empty structure has no solid floor where you aim, put a stone block at the aimed cell and remove it afterwards.
- `m4p1_shots.sh`: your base has the thresholds measured on the real art. You touch only run C (the course of the reach) and the table of the expected `Aim` lines, with the texts that describe them. Another task adds shots to run A of the same script after you: no reflowing, no moving of paragraphs, in the script and in `tools/client/README.md`.
- **The heavy slot** (one Gradle build, real client or dedicated server at a time on this machine) may be in use by another implementer when you start. Write the tests, the code, the scripts and the texts first. Then start each heavy command only when `pgrep -af 'exo.shot.tag|GradleWrapperMain|gradle-wrapper'` shows nothing for at least a minute; if it is busy, wait in the background with a loop that ends when it is free, and never stop a process you did not start.
- Real client runs, in this order: `1.20.1-fabric` with `fabric.ItemReachMixin` taken out of the configuration (the red, not committed), `1.20.1-fabric` (green), `1.21.1-neoforge` (green). Shots in <scratchpad>/m4p3/corse/task14/<variant>/m4p1/. A run takes about eight minutes. All eighteen checks must be `ok` on `1.21.1-neoforge`. On `1.20.1-fabric` the thresholds of the worn suit were measured on `1.21.1-neoforge` only: if a check of the art (not `mira`, not a step of the course) falls there by a hair, do not move its threshold, put the numbers in the report.
- If `require = 4` does not find its four constants in the development client or in the jar, stop and say so: do not lower the number.
- In `docs/compat.md`, in the checklist and in the Javadoc the sentences must be true at your commit. The checklist is for the owner, who plays with Minecraft in Italian: keep its form (the command, what is seen, what the chat says).
- A word of caution on the names check: `tools/art/names.py` finds a forbidden name inside `stop…UsingItem`; it is a false alarm of that list, and it only runs on `tools/` and on the resources.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/secchi-clone, branch m4p3-secchi, BASE 222f9acc7b3ace34a17b1a314540b7990968249f. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 514 JUnit and 316 game tests; after it 516 JUnit and 318 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t14/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-14-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design exoframe pesante §2.3"), never the plan, a task, a ledger, a review or a ruling.
- No names of AI models or vendors, no personal data, no third-party names in anything you write.
- Do not change files outside the task's list, and never commit files under graphify-out/ or .superpowers/.

## Before You Begin

If you have questions about the requirements, the approach, dependencies or anything unclear in the brief, ask them now, before starting.

## Your Job

Once you're clear on requirements: implement exactly what the task specifies, write the tests first as its steps say (TDD), verify, commit, self-review, report. While iterating, run the focused test for what you're changing; run the full end-of-task commands once before committing.

If you encounter something unexpected or unclear, ask. Don't guess.

## You Do Not Dispatch Subagents

Do all of this task's work yourself. Never spawn a subagent to implement part of the task, and never spawn a reviewer to check your work: self-review means reading your own diff. After you report, the coordinator dispatches a fresh reviewer against your diff.

## Code Organization

Follow the file structure the plan defines; each file one clear responsibility. If a file you create grows beyond the plan's intent, stop and report DONE_WITH_CONCERNS. In existing code, follow established patterns and don't restructure outside your task.

## When You're in Over Your Head

It is always OK to stop and say "this is too hard". Report BLOCKED or NEEDS_CONTEXT when the task needs an architectural decision with several valid approaches, when you cannot understand the code you need, when you are unsure your approach is right, or when the code needs restructuring the plan did not foresee: say what you are stuck on, what you tried, and what help you need.

## Before Reporting Back: Self-Review

Completeness (everything in the task, the edge cases), quality (names, clarity), discipline (no overbuilding, existing patterns), testing (tests verify behaviour, TDD followed, output pristine). Fix what you find before reporting.

## After Review Findings

If the review finds issues you will be resumed with them: fix, re-run the covering tests, and append a fix report (what changed, the tests, the command, the output) to your report file; then reply with the same short contract.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-14-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
