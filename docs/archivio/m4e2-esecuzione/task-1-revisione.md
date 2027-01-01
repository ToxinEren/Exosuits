### Conformita' alla specifica

- ✅ Conforme. Controllato voce per voce:
  - `tools/art/designs/suit_opening.json` coincide con il blocco del piano e con le righe "Oggi, A" e "Pesante, A" dell'anteprima (cerniera del pesante 26,5; 1); e' il primo commit, da solo (`fd14031`).
  - Settimo campo 0-100 e pezzi `armed-<pezzo>...`: `tools/client/suit_reference.py:508-545`; tick `fully_open * percentuale / 100` e R(c - p) + p + t su vertici, lati e normali, prima dell'imbardata: `suit_reference.py:310-340`.
  - Numeri letti a ogni avvio, file che non torna rifiutato con uscita 2: `suit_reference.py:246-294`, `:431-434`.
  - `--selftest` con tutti i casi dello Step 2 (punti a 100 nelle due corporature, `frameRightArm` fermo oggi e mosso nel pesante, 0 uguale a senza campo, 101 / -1 / testo, `armed-helmet`, pezzo inesistente) e le due tute di una corporatura con aperture diverse.
  - Step 4: `task-1-prove/passo4-anteprime.txt`, stesse facce, scarto massimo 0,006926 px.
  - Quattro file in tutto, nulla in `src/`, nessun comando esistente cambiato. Nessun nome di terzi, di modelli o di fornitori nei file e nel testo dei commit (salvo le righe di attribuzione); commenti senza rimandi a piano o task.
- ⚠️ Non verificabile dal diff:
  - `tools/art/README.md` (ultimo paragrafo di "Apertura della tuta") dice che nel gioco i numeri sono costanti di `core/frame/SuitOpening` confrontate da un JUnit: oggi non e' vero. Chi coordina controlli che il Task 2 porti classe e JUnit prima che il ramo si unisca.
  - I conti 600 JUnit / 369 in mondo: nessuna build (il diff non tocca `src/`).
  - Assenza di `graphify-out/` e `docs/memoria/`: il pacchetto di revisione li esclude per intestazione; lo stat elenca solo i quattro file.

### Punti di forza

- Apertura fatta su una copia dei soli campi mossi, il modello condiviso resta intatto (`suit_reference.py:310-340`); a 0 ritorna il modello stesso, quindi le righe di prima non possono cambiare.
- Lettore dei numeri breve e severo (`suit_reference.py:246-294`): voci in piu' o in meno, tipi, ordine delle corse; 13 guasti provati uno alla volta.
- Prove vere: colori in punti calcolati a parte, vertici al decimillesimo, confronto pixel per pixel con geometrie senza le ossa tolte, e il controllo che non siano uguali alla tuta intera.
- `shoot` ora ferma la prova se il disegno non riesce, invece di riusare lo scatto precedente.
- Rossi e verdi archiviati e coerenti con il rapporto (11 casi su 77, 13 sul lettore, 57 difetti piantati e 57 presi).

### Problemi

#### Critical
Nessuno.

#### Important
Nessuno.

#### Minor
- `tools/client/README.md`, paragrafo "L'apertura e' quella della tuta attorno a chi entra": dice che la posa coincide con le anteprime entro 0,007 px. E' una misura fatta una volta, con script non committati e che con il nuovo `draw` non girano piu' (rapporto, "Da sapere"). Meglio dire che e' stata controllata una volta, sul disegnatore di `1d6f2a7`, cosi' chi riprende un movimento sa perche' non puo' rifarla.
- `tools/client/suit_reference.py:677-1049`: `selftest()` era gia' lunga e ora e' una funzione di quasi 400 righe (file a 1066). Le prove dell'apertura e del file dei numeri starebbero bene in due funzioni a parte, passando `expect`.

### Controlli fatti fuori dal diff

- Rischio: il perno preso dall'osso non e' quello della spalla, o le piastre sono figlie del telaio e si muoverebbero due volte. Controllate le due geometrie: tutte le ossa `pieceRightArm_*` / `pieceLeftArm_*` e i `frame*Arm` hanno perno (∓5; 22; 0) e padre `armor*Arm`; gli elmi sono figli di `armorHead`. Nessun problema.
- Rischio: il file `.json` nuovo in `designs/` rompe chi carica i design. `tools/art/build.py` passa da `load_all`, e `check_art.sh` archiviato e' verde con le impronte di prima.
- Rischio: le firme cambiate di `compare`, `lights`, `measure` rompono chi chiama. `m4p1_shots.sh` e `m4p3_shots.sh` usano solo la riga di comando.
- `suit_reference.py --selftest` eseguito una volta: `OK suit_reference: 96 casi`, uscita 0, nessun avviso, 13 s.

### Valutazione

**Qualita' del task:** Approved

**Motivo:** fa quanto chiesto, la posa e' quella della specifica (perni e versi controllati) e le prove sanno cadere; restano due rifiniture che non bloccano.
