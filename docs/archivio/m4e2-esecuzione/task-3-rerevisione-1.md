### Verdetti sui rilievi

- **Riga del difetto 1 presa da una versione superata della sequenza** — ADDRESSED.
  - `task-3-prove/rosso-quattro-difetti.txt:1-20`: la corsa del difetto 1 è rifatta con lo script di `64b8b1b`. Le soglie stampate sono quelle di adesso (al più 10, su almeno 7820; elmo addosso almeno 2660 e 520). Cadono otto controlli: `0-100`, `100-0`, `pezzi` e `braccio` nelle due corporature.
  - `tools/client/README.md:375`: i numeri della riga tornano con le righe `KO`. Fermi di oggi 5532, 5598, 4982; fermi del pesante 10 672, 10 926, 9037; braccio 46 191 e 47 552.
  - Rapporto, `task-3-report.md:54-62` e `:110-137`: aggiornato, con il comando di copertura (`pose` da sola, `FAIL`, uscita 1) e `OK measure_lib`.
- **L'affermazione dell'implementatore (lo 0 di "telaio in vista" è effetto del difetto, non dell'errore di S5)** — regge.
  - La prova dell'oggi viene tolta al giocatore prima dei passi del pesante (`tools/client/m4e_shots.sh:416`), quindi l'errore di S5 non c'è più in questa corsa.
  - Quando si scatta `pesante-braccio-riposo`, D del pesante è ancora a 100 dai passi `pezzi` (`m4e_shots.sh:395`, `hold 50 off 50 100`), e nessuno lo toglie dalla prova. È il solo telaio pesante a 100: l'altro a 100 in quel momento è quello di oggi sulla stazione (`:413`), un altro modello. Con le ossa scritte solo fuori dal riposo, il pesante sulla stazione può quindi restare nella posa a 100.
  - `difetto-1-braccio.png`: con il difetto, il pesante nello scatto "a riposo" si vede aperto come in quello giusto a 100, e il braccio a riposo si vede come quello giusto.
  - L'uguaglianza al pixel (pesante sulla stazione contro quello giusto a 100; braccio a riposo, 0 di differenza) non l'ho rimisurata: l'immagine è coerente, il numero è dell'implementatore. Il verdetto sul rilievo non dipende da quello.

### Nuovi problemi nel diff della correzione

Nessuno. Il diff tocca una sola riga, `tools/client/README.md:375`, e la frase aggiunta è coerente con lo script e con le prove.

### Osservazioni fuori ambito

Nessuna.

### Verdetto

**Giro di correzione:** tutti i rilievi chiusi, nessun nuovo problema Critico o Importante. Aperti: nessuno.
