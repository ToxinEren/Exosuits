## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.

## Progetto (Redstone Exoframes)

- Chi coordina il lavoro, dopo ogni compattazione o ripresa, legge prima `docs/memoria/LEGGIMI.md` e `docs/memoria/regole.md` (regola del proprietario del 3/12). La memoria sta sul ramo della parte in corso finché la parte non arriva su `main`, e `LEGGIMI.md` dice quale. Un sotto-agente con un incarico preciso segue il suo incarico.
- Il grafo in `graphify-out/` si committa (richiesta del proprietario del 17/12: lo vuole anche sul suo PC), senza la cache, il manifesto e lo stato della build (`.gitignore`). Lo costruisce `graphify update .`, sul codice e sui titoli dei documenti, senza IA, in pochi secondi; lo script di setup dell'ambiente cloud lo costruisce solo se manca.
- Lo aggiorna e lo committa chi coordina, a parte, dopo ogni task chiuso. Un implementatore non lancia `graphify update .` e non committa nulla in `graphify-out/`: se il grafo è indietro rispetto al codice, lo dice nel rapporto.
