### Finding Verdicts

- **Important: se i trascinamenti non girano l'anteprima, la sequenza dà `OK`** — ADDRESSED.
  - `tools/client/m4p2_shots.sh:337-351`: dentro `anteprima` ogni angolo si confronta nel ritaglio (`CLIP_RECT`) con tutti quelli prima; sotto `ROT_MIN` si ha `rest=1`, quindi `KO anteprima`. Una misura non riuscita vale -1 (o `misura-non-riuscita` in `got`) e fa fallire il controllo.
  - `tools/client/m4p2_shots.sh:181-185`: `ROT_MIN=4970`, la metà della coppia misurata che cambia meno (9940, 0-180). Le sei misure sono in `task-8-prove/giro-misure.txt`, uguali su 1.21.1-neoforge e 1.20.1-fabric.
  - I controlli restano sei, con gli stessi nomi, come da ruling. La riga è nella testata (`m4p2_shots.sh:88-94`) e nella tabella di `tools/client/README.md` (riga `anteprima`), con le stesse soglie e misure dello script.
  - Il confronto con tutti gli angoli precedenti, e non solo con il precedente, comprende la forma del ruling e serve: `giro-solo-precedente.txt` mostra che con la sola forma del ruling `anteprima-0` al posto di 90 o di 180 darebbe `OK`.
  - Prove salvate, lette e non rifatte: `giro-rosso.txt` (con lo script di prima le sette copie con un angolo ripetuto passavano); `guasti.txt` (le stesse sette, compresa la prova del rilievo con `anteprima-0` al posto di tutti e tre, ora `KO anteprima`; `TUTTI I ROSSI SONO GIUSTI`); `giro-verde.txt` (cartelle buone delle due varianti, sei `ok`, uscita 0); `fine-correzione-1.txt` (`check_sources.sh` e i selftest `OK`).
  - La correzione è solo nei controlli e i passi non cambiano: rifare i controlli sugli scatti già presi, senza una nuova esecuzione del client, è una prova sufficiente.

### New Breakage in the Fix Diff

None.

### Out-of-Scope Observations

None.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
