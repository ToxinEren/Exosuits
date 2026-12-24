# Deep reading of three code corrections (design §12.14): rules for every reader

**The project.** "Redstone Exoframes", a Minecraft mod, one source tree for four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge) with version conditions in the comments (`//? if ...`): code inside such a comment is live on the variants the condition names. Checkout: /home/user/exosuits, branch m4p2-banco.

**What you read.** One commit, just delivered: the diff file is named in your prompt. It corrects three defects that a deep reading had found in finished code:
1. **Back into the frame with an empty cell**: who has the eyes inside the standing box of a placed frame enters it even if the cell is empty or missing (`FrameEntry.enter`, `eyesInside`).
2. **Out of a portal with the feet on the floor**: at the first tick that sees a new dimension, who wears a frame and does not fit even crawling is moved to the first whole height above the feet, or the next one (`PortalArrival.settle`, called by `SuitTick.tick`).
   The real client changed this one: `ServerPlayer.teleportTo` alone was not enough, because `ServerGamePacketListenerImpl.tick` puts the player back, after `doTick`, on the last place it took note of (`absMoveTo(firstGoodX, firstGoodY, firstGoodZ, ...)`). So `settle` also calls `connection.resetPosition()`, as the game does after its own teleport. The throwaway trials are in <scratchpad>/m4p2/t8c/viaggio/ (`*/campiona.log`: the position sampled around the arrival; `rosso-*` without the correction, `verde-*` with it), on 1.20.1-forge and 1.21.1-neoforge.
3. **The look at once**: a placed frame read back from disk takes its summary (parts, colours, lights) from its record while it is read (`ExoframeEntity.readAdditionalSaveData`).
Plus two unit tests, and `SuitFov.forBuild` (the choice of `onSpeedApplied`, without the game).

**Requirements.** /home/user/exosuits/docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 (whole, with the discarded alternatives) and the "Dalla rilettura del codice" part of §6.2. The original findings, with a second reader's judgement: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/rilievi-codice.md (partita-1, partita-3, client-1). Already decided, so not findings: the refusal "no room" stays even from inside the box; outside the box the charged cell is still needed; nobody is moved if neither height is free; the first tick of the entity stays as it was; the held right click.

**Why this reading.** After this commit 48 real-client runs start (almost four hours) and then the release branch moves. A defect found later costs all of them. So: look for what these three changes break or leave broken, on the server of a real player. A task reviewer checks in parallel that the plan was followed: do not repeat that work.

**What a defect is.** A concrete state or input that gives a wrong result to a player, to a server owner, or to who runs the tests: a crash, an error in the log, a player stuck, bounced back or moved where they should not be, items lost or duplicated, someone who gets into a frame that is not theirs, a wrong look, a difference between two variants that nobody wants, a test that cannot fail. Not wanted: style, names, refactors, comments, wishes.

**How to work.**
- Read the diff once, whole; then follow each risk into the code at HEAD, callers included. For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify callees NAME`, `graphify outline FILE`, `graphify tests NAME`); it may be one commit behind HEAD, so line numbers in the touched files can be off by a few.
- When a finding depends on what the game or a loader does, do not trust memory: look at the bytecode, `javap -c -p -cp <jar> <class>`. The four game jars, with readable names, patched by their loader, are in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`).
- For each suspicion try first to prove yourself wrong: a guard upstream, a test that already covers it, a decision in the design. Report only what survives, with the line that proves it. None at all is a valid answer.
- **The machine may be busy** with real-client runs from this same checkout: start no Gradle build, no client and no server; anything heavier than a small read under `nice -n 19`, one command at a time.
- **Read-only**: change nothing in the checkout, run no `graphify update`, no git command that writes. Temporary files only in your own folder under <scratchpad>/m4p2/onda/8c/.
- Never dispatch subagents, never message anyone, never stop to wait: keep calling tools until your answer is ready.
- Text in your answer: Italian, plain, with code names in English. No names of AI models or vendors, no personal data, no names of other mods' authors.

**Severity.** `critical`: crash, lost or duplicated items, corrupted save, exploit on a server. `important`: a player or a server owner would notice and call it a bug, or a test that says "green" on a broken thing that matters. `minor`: real, but small or rare.
