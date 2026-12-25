### Spec Compliance

- ✅ Spec compliant. Verificato sul diff e con due corse (HEAD `e411314`, checkout pulito prima e dopo):
  - `selftest.py`: `OK selftest: 42 difetti su 42 segnalati, premesse valide`, 30,4 s di CPU, uscita senza avvisi.
  - `heavy.py --out <cartella vuota>`: `atlante 3f9fa27f174102e5`, `maschera 6de9c9050a11c682`, `ossa 084f9a230016c2fd`, 5,8 s di CPU. Sono le tre del passo 6.
  - Tabella delle prove: ogni riga ha le due metà. I numeri stampati sono quelli del brief (30: 1,1,1,2,1/0; 31: 1,1 e cinque rifiuti/0; 32: 1/0; 33: 3,1,38,1/0,0; 34: 1,1/0; 35: 2,1,1,4,4,4,1,1/0; 36: 8088 e 7656 celle; 37: 1,4,34,18, 257 cubi; 38: due rifiuti, 1/0; 39: 1/0; 40: 1 e 11 righe). Nessun conto diverso da spiegare. I casi aggiunti (31, 33, 36, 37, 38) sono coerenti con RV e non cambiano quelli richiesti.
  - Nessuna prova passa per un'altra regola o per un'eccezione: ognuna chiama la sola funzione della sua regola, `verdict` pretende conto e parole, `refusal` cattura solo `ValueError`. I messaggi della mia corsa nominano il cubo, o la parte del pilota, attesi.
  - Prova 40: il cubo intruso dà una sola riga, `pilota (head)`, quindi nessuna faccia sovrapposta; pittura chiamata 0 volte; cartella vuota; 11 righe con la pittura nera; chiamate tutte e 10 le regole.
  - Segno della testa: `checks.py:120-125` gira il pilota in su attorno a `TOP_PIVOT['armorHead']`. Con `rotation_matrix` di `shapes.py` è l'inverso del muso (a -z) che scende, e il rosso a 25 gradi con il verde a 20 lo conferma.
  - Riempimento: `checks.py:30-38` e `146-168`, scatola x ±7, y 12..28, z ±6, celle di 0,25, partenza dalle quattro scatole del pilota con i margini. La frase su `WINDOW` e `COCKPIT` (`checks.py:32-33`) è vera: confrontata con `upper.py:7-9`.
  - Assi separatori e contatto: `checks.py:90-111` e `171-186`. Le normali e i nove prodotti degli spigoli ci sono. Margini e coordinate del pilota sono divisi per `SUIT_SCALE`, quindi le tolleranze 1e-6 e 1e-3 sono in pixel di modello della tuta.
  - `SUIT_SCALE = 3.0` e `PILOT_LIFT_PX = 36.0`: soli sulle loro righe (`checks.py:22-23`).
  - `heavy.py`: ordine costruire, `check`, dipingere, `check_paint`, scrivere; una riga `FAIL:` per problema, anche da `build()`.
  - I tre avanzi stanno in un commit a parte (`d7d81f0`); la riga del README sulle impronte e `OK art` è raddrizzata; elenco dei controlli e delle prove veri a HEAD; messaggi in italiano, identificatori in inglese; i commenti citano solo il design; nel diff solo `tools/art/`. Nei nomi e nei commenti di `checks.py` non vedo tracce degli script di controllo del pacchetto.
- ⚠️ Non verificabile dal diff:
  - CPU di `heavy.py` con la forma sbagliata (1,07 s) e scarto di CPU rispetto a BASE: letti nel rapporto e in `forma-sbagliata.txt`, non rimisurati. Il limite di §14.6 (meno di 5 s) è rispettato con largo margine.
  - Gli altri comandi di fine task (`check_sources.sh`, `check_data.sh`, `check_art.sh`, i tre `--selftest` dei client): non rieseguiti.
  - Che `flake8` segnali in `selftest.py` righe già presenti in BASE (punto 5 del rapporto): non controllato.
  - Per chi coordina: una sola rotazione con il segno sbagliato può passare i controlli (`checks.py:172-176`, README). È il limite della regola che il design chiede, ed è scritto onestamente; la guardia resta l'impronta delle ossa.

### Strengths

- `checks.py` è piccolo (249 righe), una funzione per regola, senza pittura dentro le regole geometriche; `overlaps` resta dov'era e `heavy.py` si semplifica.
- Le prove vogliono il numero esatto e lo zero, e falliscono con `Premise` se il cubo cercato per nome sparisce. `changed()` lavora su copie, quindi i casi non si sporcano fra loro.
- I casi in più (tolleranza di 1e-6 da tutti e due i lati, spigolo contro spigolo, aperture non tappate) coprono guasti che la tabella da sola non vede.
- `connected()` e il README dicono con precisione che cosa la regola non vede.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/art/selftest.py:1166-1181` con `heavy_design/checks.py:229-244`: la prova 40 confronta solo l'insieme dei nomi delle regole. `closed` è chiamata due volte (righe 240 e 241): se una delle due sparisce da `check()` (per esempio quella del telaio nudo) il nome resta nell'insieme e nessuna prova cade. Lo stesso se `check()` passa un sottoinsieme di cubi sbagliato a `tilted_head`, `connected`, `pilot_clear` o `closed` (dedotto dalla lettura; `guasti.py` toglie le due righe di `closed` solo insieme). Il brief chiede i nomi, quindi il task è conforme. Rimedio piccolo: le sostitute di `closed` registrano i loro argomenti, e la prova vuole due chiamate con le aperture `[FLOOR_GAP]` e `[FLOOR_GAP, WINDOW]`.
2. `tools/art/heavy_design/details.py:35-37`: ogni `IndexError` di un dettaglio diventa "in WxH texel non ci sta", anche se venisse da un errore di programmazione su una faccia grande; `heavy.py` stampa solo il messaggio, e la traccia concatenata si perde. Si può tradurre solo se `min(canvas.w, canvas.h) == 1` e rilanciare negli altri casi.

### Assessment

**Task quality:** Approved

**Reasoning:** Le regole corrispondono a §14.6 e a RV, le undici prove danno i conti attesi e sanno distinguere il difetto, `heavy.py` non scrive nulla quando una regola fallisce e le impronte sono invariate. Restano due rifiniture non bloccanti.
