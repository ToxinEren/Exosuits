### Task 1: Le misure delle luci e la sequenza della 4d, che su `main` fallisce

**Files:**
- Modify: `tools/client/arm_measure.sh` (le misure `luci` e `chiari`, l'uso, il commento in testa, il selftest)
- Create: `tools/client/m4d_shots.sh`
- Modify: `tools/client/measure_lib.sh` (il commento in testa: anche `m4d_shots.sh`)
- Modify: `tools/client/client_shot.sh` (il selftest: `"@tieni F5 0.2"` e `"@tieni F3+t 0.3"` fra i passi giusti)
- Modify: `tools/client/README.md` (le righe d'uso di `m4d_shots.sh` e delle due misure; il paragrafo di `m4d_shots.sh`, nella forma di quello di `m4a_shots.sh`; `measure_lib.sh` e i tasti del selftest)

**Interfaces:**
- Produces: `bash tools/client/arm_measure.sh luci|chiari <scatto.png> [<LxA+X+Y>]` con le righe di "Le due misure nuove"; `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>` con i nove controlli della tabella e `M4D_SOLO_CONTROLLI=1`; in testa allo script `SCENE_RECT`, `VISOR_RECT` e le cinque soglie con il valore della prova accanto, che il Task 2 rimisura.

- [ ] **Step 1: le cinque uscite nuove nel selftest.** In `selftest()` di `arm_measure.sh` la costruzione di `buio.png` e le cinque righe `expect` della tabella.
- [ ] **Step 2: il selftest fallisce.** Run: `bash tools/client/arm_measure.sh --selftest` — Expected: uscita 1, con `misura sconosciuta 'luci'` fra le uscite trovate.
- [ ] **Step 3: le due misure** in `arm_measure.sh`, nella forma di `magenta`.
- [ ] **Step 4: il selftest passa.** Run: `bash tools/client/arm_measure.sh --selftest` — Expected: `OK arm_measure`.
- [ ] **Step 5: `m4d_shots.sh`.** Testa con l'uso, i passi numerati come in "La sequenza" e i controlli descritti come in `m4a_shots.sh` (che cosa misura ciascuno e perché); `unset EXO_SHOT_SERVER_CONFIG EXO_SHOT_CLIENT_PREFS`; le misure con `measure_lib.sh` (`measure` impostato prima del `source`); il conto delle righe di `client.log` con `grep -c`.
- [ ] **Step 6: i controlli sulle cartelle della prova, senza client.** Per ciascuna delle due cartelle che dà chi coordina, una copia in una cartella temporanea, con `buio-retro.png` copiato anche come `notte-retro.png` (la prova non ha la notte). Run: `M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <copia>` — Expected: con lo strato nove `ok` e `OK 1.21.1-neoforge`, con le misure della tabella; senza lo strato `ok giorno`, `ok prima`, gli altri sette `KO` e `FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte`, uscita 1.
- [ ] **Step 7: il client vero su `main`, la prova che fallisce.** Run: `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge <cartella>` — Expected: come la cartella senza strato dello Step 6, con `luce-retro` 2771 e `buio-retro` 0, nessun avviso in `log-check.txt` e una riga `Reloaded resource packs` in `client.log`.
- [ ] **Step 8: i documenti e il selftest dei passi.** `client_shot.sh --selftest` con i due passi nuovi; `README.md` e il commento di `measure_lib.sh`. Run: `bash tools/client/client_shot.sh --selftest` — Expected: `OK passi`.
- [ ] **Step 9: i comandi di fine task** (Global Constraints), poi il commit:

```bash
git add tools/client/arm_measure.sh tools/client/m4d_shots.sh tools/client/measure_lib.sh tools/client/client_shot.sh tools/client/README.md
git commit -m "test: le luci della tuta nel client vero (misure luci e chiari, sequenza m4d_shots.sh, rossa su main)"
```
