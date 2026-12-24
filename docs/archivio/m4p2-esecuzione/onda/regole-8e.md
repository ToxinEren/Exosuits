# Deep reading of four small corrections (design §12.14): rules for every reader

**The project.** "Redstone Exoframes", a Minecraft mod, one source tree for four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge) with version conditions in the comments (`//? if ...`): code inside such a comment is live on the variants the condition names. Checkout: /home/user/exosuits, branch m4p2-banco.

**What you read.** One commit, just delivered: the diff file is named in your prompt. It follows a commit already read in depth (37ad3c6) and changes four things:
1. **Three heights instead of two** for who arrives from another dimension inside the floor (`PortalArrival.settle`: the first whole height above the feet and the two after it).
2. **Crawling at once**: who is moved takes the crawling pose in the same tick, so that the standing eyes are never inside a block at the damage check.
3. **Who is not moved**: a spectator, and who sees a new dimension at the very coordinates of the tick before (on 1.20.1 a teleport made by another mod in the middle of the player's tick is applied only when the client confirms it).
4. **A frame that comes apart from inside its box** (`FrameInteractions.unmount`): for a player whose eyes are inside the frame's standing box, the crouched click that finds nothing in its band and no cell takes the first piece left. Before, somebody wearing a frame inside a shaft one block wide, on top of another placed frame, was shut in.

**Requirements.** /home/user/exosuits/docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 (whole) and the "Dalla rilettura del codice" part of §6.2. The findings these corrections come from, with the second readers' verdicts: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/rilievi-8c.md. Already decided, so not findings: nobody is moved if none of the three heights is free (an obstacle taller than a block beside an arrival three high stays); another player's locked frame cannot be taken apart, so who falls into it with no room beside stays there; holding the button repeats the click.

**Why this reading.** After this commit 48 real-client runs start (almost four hours) and then the release branch moves. A defect found later costs all of them. A task reviewer checks in parallel that the plan was followed: do not repeat that work. Look for what these four changes break, on the server of a real player.

**What a defect is.** A concrete state or input that gives a wrong result to a player, to a server owner, or to who runs the tests: a crash, an error in the log, a player stuck, bounced back or moved where they should not be, items lost or duplicated, someone who takes from a frame that is not theirs, a difference between two variants that nobody wants, a test that cannot fail. Not wanted: style, names, refactors, comments, wishes.

**How to work.**
- Read the diff once, whole; then follow each risk into the code at HEAD, callers included. For a question about the structure of the code use the graph before grep or raw reads (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify callees NAME`, `graphify outline FILE`, `graphify tests NAME`); it may be one commit behind HEAD, so line numbers in the touched files can be off by a few.
- When a finding depends on what the game or a loader does, do not trust memory: look at the bytecode, `javap -c -p -cp <jar> <class>`. The four game jars, with readable names, patched by their loader, are in <scratchpad>/m4p2/onda/jar/ (`1.20.1-forge.jar`, `1.20.1-fabric.jar`, `1.21.1-fabric.jar`, `1.21.1-neoforge.jar`).
- For each suspicion try first to prove yourself wrong: a guard upstream, a test that already covers it, a decision in the design. Report only what survives, with the line that proves it. None at all is a valid answer.
- **The machine is busy** with real-client runs from this same checkout: start no Gradle build, no client and no server; anything heavier than a small read under `nice -n 19`, one command at a time.
- **Read-only**: change nothing in the checkout, run no `graphify update`, no git command that writes. Temporary files only in your own folder under <scratchpad>/m4p2/onda/8e/.
- Never dispatch subagents, never message anyone, never stop to wait: keep calling tools until your answer is ready.
- Text in your answer: Italian, plain, with code names in English. No names of AI models or vendors, no personal data, no names of other mods' authors.

**Severity.** `critical`: crash, lost or duplicated items, corrupted save, exploit on a server. `important`: a player or a server owner would notice and call it a bug, or a test that says "green" on a broken thing that matters. `minor`: real, but small or rare.
