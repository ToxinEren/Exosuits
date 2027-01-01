# Strumenti di lavoro di chi coordina

Script, modelli di incarico e disegni di prova che nel lavoro vivono fuori dal repository, nel blocco appunti di un contenitore che si può perdere. Qui ce n'è una copia del 1° gennaio 2027, con i segnaposti al posto dei percorsi della sessione, delle righe di attribuzione dei commit e dei nomi che nel repository non si scrivono.

## Come si rimettono

In un contenitore nuovo, da una copia di questa cartella:

```bash
python3 -I ripristina.py <blocco appunti> <cartella skills> "<prima riga di attribuzione>" "<seconda riga di attribuzione>"
```

Lo script dice da sé che cosa sono i quattro argomenti, rimette i file agli stessi posti di prima e non ne sovrascrive nessuno. La copia la rinnova `prepara-strumenti.py` (in `modelli/`), che prova da sé che ogni file torni uguale.

## Che cosa c'è

- **`registro-4e2-copia/modelli/`**, gli ultimi usati, nella parte 4e-2. Per una parte nuova si copiano nella cartella `modelli/` del suo registro e si cambiano ramo, piano, design e registro: `grep -rnE "m4e2|4e-2|2027-01-01" modelli/` dice dove.
  - `posto.sh`: il lucchetto per i lavori pesanti, uno alla volta.
  - `fai-incarico.sh`, `fai-revisione.sh`, `fai-rerevisione.sh`, `pacchetto.sh`: gli incarichi e i pacchetti di revisione di un task, dai modelli `incarico-*.md` e `revisione-*.md`; `fai-finale-pacchetti.sh` quelli dell'ultima revisione (i percorsi sono ancora quelli della 4b-2).
  - `consegna.sh`: i controlli quando un implementatore consegna; `fondi-parole.py`: fonde parola per parola le righe lunghissime su cui due rami si scontrano.
  - `corse.sh`: le sequenze nel client vero e i server dedicati, una variante alla volta, con un diario; `confronta.py`: gli scatti di due corse, prima e dopo, con i pixel che cambiano e i fogli da guardare; `verifica-finale.sh`, `scatti-riferimento.sh`, `testa-finale.sh`: la fine di una parte.
  - `grafo.sh`: il grafo del codice, in un commit a parte.
  - `archivia.py`, `manda-archivio.sh`, `archivio-leggimi-bozza.md`, `prepara-strumenti.py`: i fascicoli e questa copia, su questo ramo.
- **`registro-4e2-copia/strumenti/`**, tre modi di guardare il gioco nati con la 4e-2:
  - `giocatore-finto/`: che cosa vede un altro giocatore. `guarda-sul-codice-nuovo.patch` si applica a un clone di `main` (`50b983d`) e non si committa mai: mette nel mondo del client vero uno o due giocatori finti che entrano, escono, nuotano e muoiono con un copione, e scrive a ogni fotogramma che cosa si disegna. `scene9.sh` gira le scene, `conta.sh` e `conta9.py` contano i fotogrammi in cui il cambio si vede a metà, `leggi.py` e `tabella.py` leggono i film.
  - `giocatore-singolo/`: il giocatore singolo e i suoni, che con un server dedicato non si provano. `mondo.py` fa il mondo, `solo2.py` guida il client con OpenAL che scrive in un file, `audio.py` trova gli attacchi dei suoni; `prova1.sh` ripercorre una checklist con i comandi scritti in chat (vuole il `client_shot.sh` che le sta accanto).
  - `video/`: `riprese.py` e `monta.py`, il video nel gioco vero con il suo audio.
- **`workflow/`**: sei verifiche a più agenti, da adattare: il progetto e il piano prima di costruire (`verifica-progetto-4e`, `verifica-piano-4e1`, `rirevisione-piano-4e1`), una rilettura a fondo del codice (`pesante-codice-a-fondo`), l'ultima revisione (`finale-4p2-codice-e-strumenti`, `finale-4p2-documenti`).
- **`m4e/`**: la preparazione delle animazioni.
  - `disegno/py/posed.py`, `proposta/py/curve.py` e `scena.py`, `anteprime/anima.py`: il disegnatore delle anteprime in movimento e le due sceneggiature di ciascun telaio, da cui viene la 4e-2.
  - `vp-strumenti/`: i disegni da cui vengono le soglie dei filmati nel piano della 4e-1.
