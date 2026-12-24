### Spec Compliance

- ✅ Conforme, per il primo tempo. Tutti i file della scheda hanno le loro modifiche; `tools/client/README.md` e la checklist nuova sono lasciati ad altri, con la ragione scritta. Nel diff solo documenti: niente `src/`, niente `graphify-out/`.
  - Voci dell'incarico, controllate nel diff: §12.14 (315 test; rientro a cella vuota in README, note e design; clic breve; domanda 13 di `m3c-giocarci.md` estesa al telaio; salita su Fabric 1.20.1 in `docs/compat.md:465` e §13), Task 8d in §13, la rilettura in §13, i minori rimandati (risposta del `/give` al passo 24, `CompatItem`, `framesTouching` e le prove di posa, `heavyViewCarriesItsBuild`, per 3, `m4d_shots.sh` a undici controlli, "moved wrongly", `tools/README.md`, terza corporatura, margine dell'anteprima, luci per la 4p-3, visuale, bioma del vuoto).
  - Correzioni preparate: confronto con uno script di tutte le 124 voci. 93 sono nei file alla lettera; le 31 che non lo sono coincidono con le 14 della tabella più le 17 `pesante-*` dichiarate. Le 14 della tabella corrispondono a ciò che il rapporto dice. Campione riletto: tuta-3, stazione-18, pesante-5, pesante-12, pesante-20, pesante-22, design-20, design-25, compat-2, compat-8.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - i conti 502 e 315 sono quelli dell'incarico, non misurati;
  - `HeavyReachTest.jumpingTowerIsOutOfReach` (`docs/compat.md:465`, §13) oggi esiste solo nell'albero di lavoro del Task 8c: le modifiche non vanno unite senza 8c e 8d, e il nome va ricontrollato dopo il suo commit;
  - il Task 8c sta cambiando `docs/compat.md:28` nel checkout: la riga non è toccata da questo commit;
  - i rimandi a `m4p2-pesante-banco-e-stazione.md` sono giusti sulla bozza di oggi (passo 22 per i tre disegni a luci spente, passo 27 per il rientro e "No cell") e nessuna nota ne cita i numeri di passo; se la revisione del 10a toglie quei contenuti, vanno riguardati.

### Strengths

- La nota della 4p-1 regge alla lettura dalla parte di chi segue i passi. Ricontrollati i conti: passo 20, con -13 il clic cade a circa 1,6 blocchi e con -45 a circa 2,9; passi 4 e 26, a 2,4 e 0,7 blocchi al secondo i tempi nuovi tornano; consumi, durata della cella (28 e 7 minuti), velocità e protezione per 3 coerenti fra loro; le sei righe grigie nell'ordine di `ExoframeItem.tooltip`.
- Le note di 3b, 3c, 4a e 4a-1 nominano il passo giusto e dicono l'esito giusto (controllati fra gli altri: 3b 8, 13, 20, 37; 3c 28, 31, 43, 76, 113; 4a 9 con l'anteprima del telaio nudo, 21; le categorie di ricettario di Heavy Exoframe, Repair Kit e Maintenance Station; le dieci sezioni della config).
- §13 ha tutto ciò che il passo 4 della scheda chiede. Controllati sul codice a `679e296`: soglie, valori misurati e riquadri di `m4p2_shots.sh` (nove passi, tredici scatti, sei controlli), `CELL_RECT`/`CELL_MIN` uguali a quelli di `m4p1_shots.sh`, `EDGE_MAX` 23,61, `SPENTA_RECT`, il bioma del vuoto, il bit 6 letto con un ternario, i nomi dei test citati.
- Il conto di `docs/compat.md:465` torna (4,455 + 1,0 + 0,5 = 5,955 contro 5,95; nel punto più alto del salto 5,71 contro 5,75).
- Il rapporto dichiara le deviazioni e la lista del secondo tempo in modo verificabile.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:13`: l'apertura della nota elenca i passi che cambiano (4, 9, 20, 26, 27) e quelli dove "si vede qualcosa in più" (12, 13, 21), ma non nomina il passo 24, che i punti 13 e 15 cambiano (limite della salita su Fabric 1.20.1, cella che dura un terzo). Chi usa l'elenco per decidere che cosa rileggere lo salta. Aggiungere 24 fra quelli "in più" (ed eventualmente 10 e 11, per la cella spenta del punto 3).
- `docs/test-in-gioco/m4d-grafica.md:28`: la parentesi "nel client del cloud si sono guardati solo la tuta di oggi indossata e il pesante piazzato" dipende da che cosa si guarda nelle corse del Task 9 (i primi scatti di `m3b_shots.sh` mostrano il telaio di oggi piazzato a luci spente, come dice §13 alla fine). Non è nella lista "Che cosa deve riempire il secondo tempo": aggiungerla.

### Controlli fuori dal diff, con il rischio nominato

- Numeri e nomi citati nei documenti diversi dal codice: `git show 679e296:` di `m4p2_shots.sh`, `m4p1_shots.sh`, `m4d_shots.sh`, `build.gradle.kts`, `ExoframeItem.java`, `ExoframesConfig.java`, `StationViewCodec.java`, `PilotPose.java`, `SuitLayer.java`, le tre ricette; ricerca dei nomi dei test.
- Note che sbagliano il passo: letti nel clone i passi nominati delle checklist 3b, 3c, 4a, 4a-1, 4c, 4d, 4b-1 e 4p-1.
- Frasi vecchie rimaste: ricerca in README, `docs/compat.md`, `tools/README.md` e design M4 di nove ricette, 296/312 test, luci sempre accese, cella sempre necessaria per entrare. Nessuna che valga ancora come stato di oggi.
- L'anteprima "uguale sulle quattro varianti" (§13): le misure del cancello in `task-1-prove/` ci sono per tutte e quattro.
- Il diff, a righe lunghissime, è stato letto in passate attraverso una vista parola per parola generata nello scratchpad.

### Assessment

**Task quality:** Approved

**Reasoning:** I documenti del primo tempo dicono il vero nei punti controllati, le voci dell'incarico sono fatte o lasciate con una ragione, e le note si possono seguire sul PC. Restano due ritocchi minori, che il secondo tempo può assorbire.
