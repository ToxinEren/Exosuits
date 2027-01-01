### Spec Compliance

- ✅ Conforme. I quattro passi del task ci sono, file per file, e il diff (db465a4..478b803) non porta texture, testi, risorse, classi di disegno della tuta, test nuovi né `graphify-out/`.
  - Codice: `StationPaintPanel.drawTierColour` riceve `!paintable` e disegna `TINTA_SPENTA` nell'angolo delle due finestre di `tierColourWindow`, dopo la cornice e prima dell'anello (diff, `StationPaintPanel.java` righe nuove 191-244); l'anello resta null senza nulla da dipingere (righe 193-194); il Javadoc della classe è corretto e cita solo il design (righe 165-170). Coincide con il design M4 §21.11.
  - Sequenza: scatto `cella-scelta` in creativa con il puntatore nel punto neutro, controllo `velo-livello` nelle due finestre `24x20+552+216` e `24x18+552+238`, soglia 160 (metà dei 320 della lime), 22 scatti e `run_checks checks 23` (`m4b_shots.sh`, diff: passo 9 bis, `VEIL_MIN`, `checks()`).
  - Documenti: `tools/client/README.md` (paragrafo, riga del controllo, scatti da guardare), checklist `m4b-riparare-verniciare.md` (casella più grande, paragrafo e tabella del client vero, passo 30).
  - Fuori dall'elenco del task: una frase di `docs/compat.md`, che diceva il contrario del comportamento nuovo. È dovuta e limitata a quella frase; il rapporto la dichiara.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - `velo-livello` è misurato solo su `1.21.1-neoforge`; le altre tre varianti sono del Task 7. Dopo quelle corse vanno aggiornate le tre frasi che lo dicono (testa di `m4b_shots.sh`, paragrafo delle soglie del README, riga sopra la tabella della checklist) e rilette le durate scritte per i controlli (il rapporto ne misura 76 s contro 38-45).
  - La corsa rossa ha usato il nome di prima del controllo (`predefinito-spento`, `task-9-prove/rosso/corsa.log:230`). Le misure sono le stesse tre del controllo finale: non chiedo di rifarla.
  - Il rifacimento dei soli controlli con lo script del commit, dopo l'ultima modifica ai commenti, e le tre prove con il difetto piantato non hanno un log nella cartella delle prove (ci sono le tre immagini in `difetti/`).

### Strengths

- Il cambio di codice è minimo e usa la regola che c'è già (`StationPaintRules.paintable`): cella, slot vuoto e "All" senza pezzi prendono il velo dalla stessa domanda, senza una seconda regola.
- La terza misura del controllo (la vaschetta uguale alla somma delle due finestre) chiude un falso verde reale, lo scatto senza schermata, e in più prova che le tinte hanno il velo anche in creativa.
- Le prove reggono. Ho rimisurato con `arm_measure.sh` sugli scatti verdi: lime 320 pixel fra `tinta-prima` e `colore-livello`, finestre 320 e 320, vaschetta 640. Il rosso dà 0, 0 e 0. Gli altri ventidue controlli sono uguali fra la corsa rossa e la verde, salvo `addosso`.
- Guardati `verde/cella-scelta.png` e `verde/A-sopra-scatto-sotto.png`: cella scelta, velo sulle sedici tinte e sulle due metà del colore del livello, cornice intatta, pari al disegno approvato.
- Il passo 9 bis non disturba i passi dopo: la scelta si perde con la schermata e il passo 10 rimette oggetto in mano, posizione e modalità.
- Uscite pulite: 589 JUnit per variante (`junit.txt`), quattro righe OK con 353 test (`gametest.txt`), script di controllo e selftest OK.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

Nessuno sul codice, sullo script o sui testi di questo task. Restano solo le note ⚠️ qui sopra.

Controlli fuori dal diff, uno per rischio:
- Rischio: il disegno del velo (12x10) più grande della finestra bassa. Letti `StationLayout.TINTA_SPENTA` e `tierColourWindow`, e `StationLayoutTest.java:241-243` per i tre riquadri: coincidono con quelli dello script; lo scatto mostra il velo dentro la cornice.
- Rischio: altri testi rimasti a dire "resta acceso". Cercato in `src/`, negli script, nel README e nella checklist, con i conti vecchi (21 scatti, 22 controlli): nessun residuo.
- Rischio: soglia e conformità dichiarate senza riscontro. Rimisurati i quattro riquadri (sopra) e letto il design §21.11.

Non ho rifatto build, test né corse del client.

### Assessment

**Task quality:** Approved

**Reasoning:** Il velo è disegnato dove e quando il design lo chiede, con un cambio di poche righe; il controllo nuovo è stato visto rosso, è verde su `1.21.1-neoforge` e può fallire. Restano le misure sulle altre tre varianti, previste dal Task 7.
