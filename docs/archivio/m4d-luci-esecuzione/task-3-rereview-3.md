### Finding Verdicts

**New breakage 1 of fix round 1 (Important, `m4d-grafica.md:208`, which `:183` points to), the log search on the two Fabric variants: ADDRESSED.**

What changed (`70f7104`, +2 −2, only `docs/test-in-gioco/m4d-grafica.md`):
- `:208` no longer keys on the mod's name.
  - It asks for every `ERROR` and `WARN` line of every session with the new jars, each with its trace.
  - The same rule holds on all four variants.
  - It gives the reason: "sulle due varianti Fabric il log non dice quale mod ha scritto una riga".
- The command is `Select-String -Path logs\latest.log -Pattern '/ERROR\]','/WARN\]' -Context 0,30`, run in the instance folder. It keys on the `[thread/LEVEL]` field.
- The false sentence is gone.
  - I grepped for `Redstone Exoframes|parentesi tonde|parentesi quadre|nomina il mod|nominano il mod|qualche riga di contesto|dopo qualche spazio`.
  - It matches 2 lines at `ef5b001` (`:183`, `:208`) and 0 at `70f7104`.
- `:183`, at the end of step 14, now says the same: "Guarda anche tutte le righe `ERROR` e `WARN` del log, ciascuna con la sua traccia, come dice "Cosa riportare"".
- Kept, as the round's decisions ask:
  - "di ogni sessione di gioco", now followed by "con i jar nuovi";
  - the moments to look: the end of step 14, every try of step 15, and step 17;
  - the two-string search of steps 1, 8, 14, 15 and 17 (`:110`, `:125`, `:183`, `:187`, `:195`);
  - the note on older logs in `logs`.
- The match needs only the `[thread/LEVEL]` field, which every log format I saw has.
- Only the stated reason depends on the launcher premise, which round 2 and the coordinator confirmed.

Real logs in the PC's Fabric format (`[HH:mm:ss] [thread/LEVEL]: message`, no logger name):
- Eight `Test worker` logs from the mod's own unit tests, in the implementer's scratchpad: `{t12-client,t13,t14,m3b-t15}/repo/versions/1.2{0,1}.1-fabric/logs/latest.log`.
- Each has 20 lines, all `WARN` or `ERROR`.
  - None has a trace, and none contains `exoframe`.
  - Two of them: "Dropping mod piece with invalid max durability 0" and "Frame states saved with schema 2 (known: 1): read-only, ...".
- In each log the new pattern matches 20 of 20. The round-2 pattern `exoframe|geckolib|mixin` matches 0.
- This was the open case: a mod line with no trace and without the word matched nothing. It is now found.
- Traces in this format exist only in synthetic lines (below).

Every real log in the scratchpad: 1166 files named `client.log`, `server.log` or `latest.log`.
- By format (a file can hold two: a Forge or NeoForge log starts in Loom's format and then switches, so the counts add up to more than 1166):
  - 650 have the Forge/NeoForge production format after the ModLauncher switch;
  - 1139 have Loom's format;
  - 8 have the vanilla format.
- They hold 15263 lines with level `ERROR` or `WARN`.
- The new pattern, case-insensitive like `Select-String`, matches all 15263, with 0 false positives.

Synthetic lines I wrote in the two PC formats (in a temporary directory of my own):
- Vanilla (Fabric) format, 13 lines, 5 of them `ERROR` or `WARN`:
  - the data-fixer `ERROR`;
  - the Shader `WARN`;
  - the `WARN` of `ClientRules.java:91`;
  - a "Suit rendering failed" `ERROR` with its trace: the exception line and `Caused by:` at column 0, the `\tat` lines and `\t... 12 more`;
  - the `WARN` of `FrameFitting.java:141`.
  - The new pattern matches 5 of 5. The round-2 pattern matches 1 of 5 (the data-fixer line).
- Forge production format, 10 lines: 3 of 3 matched (round-2 pattern: 2 of 3).

**Minor 1 (`:208` did not call the Fabric data-fixer line known): ADDRESSED.**
- `:208` now says: "Sulle due varianti Fabric c'è una riga `ERROR` `No data fixer registered for exoframe`, una volta a ogni avvio: è nota e innocua."
  - This is the sentence of `m3b-entrare-e-uscire.md:71`, plus the level and how often the line appears.
  - Before it: "Due righe sono note e innocue: riportale, ma non sono errori."
- The real logs bear it out.
  - Exactly once in each Fabric client log: `t3/m4a-fa20`, `t3/m4a-fa21`, `m4d-fa20-ghCy`, `m4d-fa21-fXxg`.
  - Never in the Forge or NeoForge ones: `t3/m4a-f20`, `t3/m4a-n21`, `m4d-f20-WLau`, `m4d-n21-j9IP`.
  - This agrees with `tools/log_allowlist.txt:53` (`client | fabric=1,forge=0,neoforge=0`).

**Minor 2 (the trace-line test did not fit the log): ADDRESSED.**
- The test "comincia, dopo qualche spazio, con `at` o con `Caused by`" is gone.
- `:208` now defines the trace: "le righe che la seguono senza un livello, cioè che non cominciano con `[` (la riga dell'eccezione, le righe `at ...`, `Caused by: ...` e `... N more`); la traccia finisce alla prima riga che ricomincia con `[`".
  - This is the definition at `tools/check_log.py:11-12`.
  - It is broader than the regex at `check_log.py:47`, so it can only report more lines.
- On `t3/m4a-f20/client.log`, the trace of the `ERROR` at `:38` is now `:39-:70`.
  - It includes the exception line at `:39` and `Caused by` at `:50`, both at column 0.
- Across the 1166 logs, the rule collects 79291 trace lines after 2434 `ERROR`/`WARN` lines.
  - All but one match `check_log.py:47`.
  - The exception is a log4j `StatusConsoleListener` line in a Gradle console log, which never occurs in a PC `latest.log`.
- Only 2 lines in all those logs start with `[` and have no level. Both are console output lines with no level (`[Incubating] Problems report ...`, `[x]: All 2 required tests passed :)`), and neither follows an `ERROR`/`WARN` record, so no real trace is cut short.

**Tests.**
- The fix report (`task-3-report.md`, "## Fix round 3") shows these checks with their output:
  - `git diff --check`: exit 0;
  - `bash tools/check_sources.sh`: `OK sources`, exit 0;
  - the names grep on the added lines: exit 1 (no line). Its list is rot13-encoded in the command, so the report does not show it;
  - the new pattern on four real client logs, as counts against a reference regex: `m4a-n21` 16/16, `m4a-f20` 13/13, `m4a-fa20` 9/9, `m4a-fa21` 9/9;
  - the synthetic file `t3fix/righe-vanilla.log`, with the command and its output: 3 of 3; the round-2 pattern matches 0 of the 3.
- What I re-ran or checked myself:
  - the four counts: 16/16, 13/13, 9/9, 9/9;
  - `righe-vanilla.log`: 3 of 3. The round-2 pattern matches none of its `ERROR`/`WARN` lines and 1 trace line;
  - `bash tools/check_sources.sh`: `OK sources`, exit 0;
  - `git diff --check ef5b001 70f7104`: exit 0;
  - the review diff is byte-identical to `git diff -U10 ef5b001 70f7104 -- docs/test-in-gioco/m4d-grafica.md` (`cmp`);
  - `70f7104` touches only that file (+2 −2); `3fac8d7` touches only `docs/memoria`;
  - the working tree is clean at HEAD `70f7104`, before and after my checks.
- PowerShell is not installed here, so two behaviours are modelled, not executed:
  - the `>` marker on match lines;
  - a match's printed context stopping at the next match.
- `-Context 0,30` prints a whole trace only when the trace is short.
  - In the real logs, 2176 of the 2434 traces are longer than 30 lines; the longest is 63.
  - An example is `t3/m4a-f20/client.log:38`, whose trace is `:39-:70`.
  - `:208` covers this case ("una traccia più lunga di 30 righe leggila per intero in `logs\latest.log`"), so its sentence is true.
- The second known line, the Shader `WARN` at `:208`:
  - Its sources are `tools/client/README.md:285` and `docs/memoria/trappole.md:64`, not the allowlist.
  - A string match finds it in 548 of the 550 `client.log` files in the scratchpad.
  - 439 of those logs are older than 2026-12-01, back to 13 Nov, so they predate this part's light layer.
  - In the eight `t3/m4a-*` and `m4d-*` client logs, which cover the four variants, it is always at `WARN`.
  - It appears once in each `t3/m4a-*` client log and twice in each `m4d-*` one (start and F3+T): once per resource load, as `:208` says.
  - So calling it harmless does not hide a defect of this part. "può comparire" fits a real graphics card.
- Wording of the 2 added lines (`:183`, `:208`):
  - Italian, with 12 ASCII apostrophes (4 in `:183`, 8 in `:208`), 4 ASCII double quotes and no typographic quotes. The only non-ASCII characters are à, è, ò and ù.
  - The names grep finds no model or vendor name.
  - They mention no plan, task, ledger, review or ruling, and cite no document.
  - They hold no personal data.

### New Breakage in the Fix Diff

1. **Minor: `m4d-grafica.md:208`. The test "non cominciano con `[`" is applied to `Select-String` output, where no printed line starts with `[`.**
   - With `-Path` and `-Context`, each printed line starts with `> ` or two spaces, then `logs\latest.log:<n>:`, then the log text. This is modelled; PowerShell was not run.
   - Read to the letter, every context line passes the test, so all 30 lines count as trace and every trace looks longer than 30 lines.
   - The worst case is over-reporting, or a detour to `logs\latest.log`, where the test works. Nothing is missed.
   - Not a regression: round 2's test ("comincia, dopo qualche spazio, con `at`") was applied to the same prefixed output.
   - Fix, if wanted: say that the test applies to the log text after `logs\latest.log:<numero>:`.

No Critical or Important breakage.

### Out-of-Scope Observations

- The round-2 observation on `docs/memoria/trappole.md:77` is fixed by the coordinator's `3fac8d7`.
  - The entry is now `:77-80`: the cloud logs have the logger name, the PC's Fabric log does not, and PC checklists ask for all `ERROR` and `WARN` lines.
- `tools/check_log.py:11` also reads `FATAL` lines. The rule and pattern at `:208` cover only `ERROR` and `WARN`, as the round's decisions set.
  - I found 0 `FATAL` lines in the 1166 logs. Non-blocking.
- Steps 15 (`:187`) and 17 (`:195`) repeat only the two-string search.
  - Unlike `:183`, they do not point to the `ERROR`/`WARN` rule. `:208` names both moments.
  - Step 17 quits the game before searching, while `:208` says "prima di ogni "Esci dal gioco"". `latest.log` stays until the next start, so both orders work.
  - Both predate this fix and are harmless.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
- The log search on the two Fabric variants (Important, `:208` and `:183`): ADDRESSED.
- Minor 1, the data-fixer line named as known: ADDRESSED.
- Minor 2, the trace definition: ADDRESSED.
- New breakage: one Minor at `:208` (the `[` test against the prefixed `Select-String` output), non-blocking.
