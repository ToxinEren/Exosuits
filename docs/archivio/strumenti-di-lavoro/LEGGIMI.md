# Strumenti di lavoro di chi coordina

Script, modelli di incarico e disegni di prova che nel lavoro vivono fuori dal repository, nel blocco appunti di un contenitore che si può perdere. Qui ce n'è una copia del 25 dicembre 2026, con i segnaposti al posto dei percorsi della sessione, delle righe di attribuzione dei commit e dei nomi che nel repository non si scrivono.

## Come si rimettono

In un contenitore nuovo, da una copia di questa cartella:

```bash
python3 -I ripristina.py <blocco appunti> <cartella skills> "<prima riga di attribuzione>" "<seconda riga di attribuzione>"
```

Lo script dice da sé che cosa sono i quattro argomenti, rimette i file agli stessi posti di prima e non ne sovrascrive nessuno. Provato il 25/12: 48 file su 48 identici agli originali.

## Che cosa c'è

- **`registro-4b2-copia/modelli/`**, gli ultimi usati, nella parte 4b-2. Per una parte nuova si copiano nella cartella `modelli/` del suo registro e si cambiano ramo, piano, design e registro: `grep -rnE "m4b2|4b-2|2026-12-25" modelli/` dice dove.
  - `posto.sh`: il lucchetto per i lavori pesanti, uno alla volta.
  - `fai-incarico.sh`, `fai-revisione.sh`, `fai-rerevisione.sh`, `pacchetto.sh`: gli incarichi e i pacchetti di revisione di un task, dai modelli `incarico-*.md` e `revisione-*.md`; `fai-finale-pacchetti.sh` quelli dell'ultima revisione.
  - `consegna.sh`: i controlli quando un implementatore consegna, poi il push.
  - `verifica-finale.sh`, `corse-finali.sh`, `scatti-riferimento.sh`, `testa-finale.sh`: la fine di una parte.
  - `grafo.sh`: il grafo del codice, in un commit a parte.
  - `archivia.py`, `manda-archivio.sh`, `archivio-leggimi-bozza.md`: i fascicoli su questo ramo.
- **`workflow/`**: sei verifiche a più agenti, da adattare: il progetto e il piano prima di costruire (`verifica-progetto-4e`, `verifica-piano-4e1`, `rirevisione-piano-4e1`), una rilettura a fondo del codice (`pesante-codice-a-fondo`), l'ultima revisione (`finale-4p2-codice-e-strumenti`, `finale-4p2-documenti`).
- **`m4e/`**: la preparazione delle animazioni.
  - `disegno/py/posed.py`, `proposta/py/curve.py` e `scena.py`, `anteprime/anima.py`: il disegnatore delle anteprime in movimento e le due sceneggiature di ciascun telaio. Servono alla 4e-2.
  - `vp-strumenti/`: i disegni da cui vengono le soglie dei filmati nel piano della 4e-1.
