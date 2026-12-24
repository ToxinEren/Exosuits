You are implementing Task 8b: "La visuale del pesante", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8b-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 8b section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This task is the owner's answer to an open question, given while the piece was in progress: inside the heavy exoframe ("il pesante") the slowness of the suit must no longer narrow the view. Only the heavy; today's exoframe keeps its narrowed view; the real speed does not change. The requirement is §12.7 of the design, with its proof in §6.2 ("La visuale del pesante"). It goes in before a long set of real-client runs that follows this task, so everything that touches `src/` must be done and proven here.
- **First, a small fix of its own, in a commit of its own (call it A1)**, decided from the final review of the code: read /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/final-fix-brief-codice.md (in Italian; it is a requirement list like your brief, with its five proofs, all on 1.20.1-forge). It is about the flat test world of Forge 1.20.1 in `build.gradle.kts`, it changes no jar and has nothing to do with the view. Its files (`build.gradle.kts`, and the texts it names if they become false) are allowed on top of your task's list. Do it first and commit it, then the task. Its evidence goes in task-8b-prove/ too, and your report has a section for it. Keep the run logs of both: the end-of-task `run_gametests.sh` counts for the second commit, not for A1's two runs.
- Facts already checked in the four game jars with javap (check them again, as step 3 says, before you rely on them): `AbstractClientPlayer.getFieldOfViewModifier()F` starts from `f = 1`; times 1.1 if flying; `f *= (movement speed / walking speed + 1) / 2`; back to 1 if the walking speed is 0 or f is NaN or infinite; then the bow; the spyglass returns 0.1 at once; then `lerp(fovEffectScale, 1, f)`, on Forge and NeoForge through their event. So the third store into the first float local is the speed step on all four variants. `GameRenderer.tickFov` calls it each tick on the camera entity and moves halfway to the value; the first-person arm uses a fixed angle and is not affected.
- The form of the injection already exists in the code: `mixin/client/fabric/GameRendererReachMixin` has a `@ModifyVariable ... STORE, ordinal 0`; the Javadoc style of a client mixin (no state, no logic, targets checked with javap, names in the jars) is that of `mixin/client/LocalPlayerSprintMixin`. Your mixin is common to the four variants: it goes in `mixin/client/`, in the two common configurations, never in the Fabric-only one, with no directive, no exclusion in `build.gradle.kts` and no MixinExtras. No handler and no called method may carry the name of the target: `check_jars.sh` (e2) looks for the Mojang name in the whole class, which is why the Mojang marker ends with `(`.
- Which build narrows the view is data (`BuildLook.slownessNarrowsView`), never an `if` on a build's name in `SuitFov`.
- Without a torso worn, a leftover `frame_speed` is taken out too (design §12.7): the client gets the slots every tick and the attributes up to two ticks later, so on leaving the heavy the view would jump about 8 degrees and come back.
- `SuitFov.onSpeedApplied` is called every tick: no allocation worth noting, no exception out of it, one log line per client start on failure and the game's value kept, as `client/HeavyReach` does (`failureLogged`, `logFailureOnce`).
- `AimLog` compares the written line with the last one (`write(line, last)`): do the same for `View`, so 0.99999994 and 1.0 do not give two lines; its last line goes back to null when the player is null, like the other two. Its Javadocs say "due righe" in four places.
- **The run that proves it.** Only the third run of `m4p1_shots.sh` (C, in `<cartella>/percorso`) has the game's field-of-view effects on: the others, and all of `m4p2_shots.sh`, use `EXO_SHOT_PLAIN_VIEW=true`, where the modifier is always 1. So no pixel threshold changes. Take the suit off between the heavy and today's exoframe in every sequence: changing the torso in place mixes the slots of one with the attributes of the other for up to two ticks and would write an extra `View` line. The values you should see: heavy standing, walking or empty 1.0000; today's exoframe charged and standing or walking 0.9250; with the defect 0.7750 (heavy) and 0.5825 (heavy at 0 RE). The heavy sprinting would be 1.1500 and today's 1.0600 [calculated]: in C nobody sprints.
- There is no switch that runs only C: `M4P1_SOLO_CONTROLLI=1` redoes only the checks on the folders that are there. That is why step 6 asks for one full `m4p1_shots.sh` (about 7 minutes on 1.21.1-neoforge) and short throwaway `client_shot.sh` sequences (about a minute and a half each) on the other three; one throwaway sequence script with the variant as its argument, kept in your run folder, does them all, the red case included. A folder made before this task has no `View` lines: there `visuale` is `KO`, and that is right. Put the numbers of the full run (times, `ok` lines) in the report.
- Texts that this change makes false, found with grep (check the list, it may miss some): `docs/compat.md` (`FrameAttributes`: the list of version differences and "Uso"; the client start-up entry on `AimLog.register()`, "le righe della mira e della posizione"; "Mixin": "di quattro tipi", the (e2) sentence, "i quattro mixin client" twice, the list of names under "Nessun refmap", "Bersagli verificati"; "Limiti noti e rinvii": a mod that rewrites `getFieldOfViewModifier` stops the client at start, like the entry on `pick`); `tools/client/README.md` (the paragraph on `m4p1_shots.sh`, its table of checks, `EXO_SHOT_AIM_LOG`); the header of `m4p1_shots.sh` (the lines read by C, its numbered steps, "I controlli dell'esecuzione C", the times) and the comment above `course_checks`; the comment on `EXO_SHOT_AIM_LOG` in `client_shot.sh`; the head comment of `tools/client/shot.init.gradle` (comment only: that file is allowed too); the comment of (e2) in `check_jars.sh`, "quattro classi ammesse" and the sentence that lists the targets checked by name.
- The coordinator may commit `docs/memoria/` and `docs/superpowers/` on this branch while you work: that is not your concern, never touch those folders, and do not be surprised if HEAD moves by such a commit.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE 216ee816f5fde63522d6a0cf9def5f4ff598e404. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 497 JUnit and 312 game tests; after it 501 JUnit and 312 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t8b/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8b-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section). Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/: the coordinator refreshes the graph after each task. The graph reflects HEAD before your changes.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English; comments cite the design ("design exoframe pesante §2.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8b-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
