
## Two Pieces, Two Diff Files

This task was delivered in four commits of its own, with another task's commit in between:

- 77ff706, 1fbec0a, 17ef188: Steps 1-8 of the brief. Diff file: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/review-a243f64..17ef188.diff
- 7e38ef9: a copy of another task's commit (two new config keys, and the pure Java rules), reviewed on its own. It is not under review.
- b93d81d: a fourth piece the coordinator added by message. Diff file: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/review-7e38ef9..b93d81d.diff

Read both diff files. The fourth piece's requirements, as the coordinator gave them:

1. From another task's text, verbatim: "`config_vecchia.py` toglie anche le due chiavi: file nuovo meno loro = `config-4p3.json`, quello meno `heavy` = `config-4b1.json`, byte per byte; `bash tools/server/prova.sh <cartella>` → `OK server.sh`." The keys are `station.paintDyesPerRegion` and `station.presetDyesPerRegion`, ints, default 1, after `repairUnitFraction` (design M4 §21.6). Both equalities must be checked by something that runs, not only the last one.
2. The fake server of prova.sh writes a new file with the two keys; new cases see each new check red: at least a new file without the two keys, or with only one of them.
3. One real run of server.sh on 1.21.1-neoforge on the final state.
4. One commit of its own; the end-of-task commands once, on the final state; a section "Le due chiavi in config_vecchia.py" in the report.

Because of 7e38ef9 the counts on the final state are 554 JUnit per variant (516 on the first three commits) and 318 in-world tests. The files of the server scripts came from earlier parts of this project, where they were already reviewed; what is new here is their place in the repository, their names, their comments, and what the brief asks to change.
