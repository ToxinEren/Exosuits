# Lens: the list of corrections, entry by entry

The review is over; its confirmed findings became two lists that one person will apply without rethinking them:
- `onda/correzioni-finali.md`: the documents, applied now;
- `onda/correzioni-strumenti.md`: the texts of the test tools, applied when the client runs are over.

Each entry has the sentence of today ("Oggi"), the new one ("Testo") and the reason. You are the check before they enter `main`.

For every entry:
1. Is the new text true? Check each fact in it against the code, the game's bytecode, the reports or the script it talks about; do not trust the reason written beside it, nor the reader who proposed it.
2. Read the paragraph around it in the file: does the new sentence fit, or does it now repeat, contradict or leave hanging the sentence before or after?
3. Look for the same claim elsewhere (README.md, docs/compat.md, docs/test-in-gioco/*.md, the two designs, tools/README.md, tools/client/README.md, CHANGELOG if any): is there another place that says the old thing and is not in the list?
4. Two entries that touch the same paragraph, or that contradict each other.

Verdict per entry: `ok`; `change` with the text you would write instead (complete, ready to be pasted, in the style of the file); `drop` with the reason. A sentence that is true and only less elegant than you would like is `ok`.
Places left out go in `missing`, each with the exact sentence of today and the new one.
