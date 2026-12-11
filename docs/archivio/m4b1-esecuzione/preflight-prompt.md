You run the pre-flight conflict scan of an implementation plan before its first task is dispatched. Read-only on the checkout; you write one file.

Project: the Minecraft mod "Redstone Exoframes", four variants, checkout /home/user/exosuits, branch m4-stazione. The plan: docs/superpowers/plans/2026-12-04-m4b1-riparare.md (Italian, eight tasks, "4b-1, Riparare"). Its binding spec: design docs/superpowers/specs/2026-11-19-m4-stazione-design.md §19 (and the sections §19 relies on). The method: <skills>/subagent-driven-development/references/preflight.md (read it first).

Produce the scan's table, exactly as the method asks:
- one row for every pair of tasks that share a file or an interface: the two tasks, what one produces against what the other consumes (names, signatures, files, test names, counts), and what you found;
- one row for every task: whether its own text agrees with itself (the tests it specifies against the code it specifies, the files it creates against the files it later touches, its expected outputs against its steps, its count table row against its tests);
- also: anything the plan mandates that a reviewer would treat as a defect (a test that asserts nothing, duplicated logic), and any contradiction between a task and the Global Constraints or §19.
For each finding, propose a ruling (the spec binds, the plan argues), with what it costs if wrong. Check facts against the code where a row depends on it (file:line).

Rules: read-only (no edits except your output file, no git state changes, scratch only in mktemp -d). No Gradle, client or server runs. No subagents. No names of AI models or vendors, no personal data.

Write the table and the findings, in English, to /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/preflight.md. Reply with only: the number of rows, and one line per finding with its proposed ruling.
