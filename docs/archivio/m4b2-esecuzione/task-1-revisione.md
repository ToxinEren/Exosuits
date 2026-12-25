### Spec Compliance

- ✅ Spec compliant: passi 1-8 e il quarto pezzo ci sono, senza parti mancanti; in `graphify-out/` e `docs/memoria/` nulla.
  - Passi 1-3: file con i nomi del brief; `EXO_SERVER_PROVE` obbligatoria con uscita 2; due colori su tre pezzi di oggi e il solo secondario su una gamba pesante (`tools/server/telai.py`, `DI_OGGI`/`PESANTE`/`dipinti_di`); `tools/nbt.py` preso con `sys.path.insert`.
  - Passi 4-6: 0,30 in `arm_measure.sh:140`, `gui.py` e `SpriteSheet.magenta`; `StationLayoutTest.java:300,308` e `HudModelTest.java:194,211` chiamano quella; `lamp_mask` resta a 0,45; selftest con i cinque colori chiesti (22+5=27 uscite, come dice la testa).
  - Passi 7-8: `EXO_SHOT_PRESET_FILE` con le guardie di `EXO_SHOT_CLIENT_PREFS` (`client_shot.sh:395,413-418`); `preset_file.py` con `write`/`read` nella forma di §21.5 punto 5; README aggiornati.
  - Quarto pezzo: le due uguaglianze sono controllate byte per byte da `config_vecchia.py:62-75`, chiamato da `server.sh` (`config-vecchie`); casi `senza-tinte`, `una-tinta`, `predefinito-cambiato`, `pesante-cambiato` in `prova.sh`, visti nel registro `prova-47-casi.txt`; commit a sé; sezione nel rapporto.
- Extra: controllo `FF55FF` in `SpriteSheet.assertMagentaRuleWorks` e i due file di prima usati anche in `vecchia`/`telai`/`riletti`. Piccoli, motivati, senza avvii in più: nessuna obiezione.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - Le sequenze `m*_shots.sh` fanno `unset EXO_SHOT_CLIENT_PREFS` ma non `unset EXO_SHOT_PRESET_FILE`: chi l'ha esportata la ritrova in ogni sequenza. Va assegnato al task che cambia le sequenze.
  - `server.sh` contro il gioco ha girato solo su 1.21.1-neoforge (come chiesto); le altre tre varianti restano al Task 11.

Controlli fuori dal diff (un rischio per controllo, nessun test rilanciato):
- Una quarta copia della soglia del magenta: `grep` di `0.45`/`0,45`/`g<0.` in `tools/` e `src/test/`; le altre (`suit_reference.py:344`, `GlowMaskTest.java:154`, `arm_measure.sh:146`) sono la regola della lampada. Nessuna dimenticata.
- Il server finto scrive davvero il file del gioco: il `sed` di `prova.sh` su `config-4p3.json` è identico (`cmp`) a `config-scritta-dal-gioco.json`.
- La corsa vera è dello stato finale: le impronte in fondo a `chiavi-server-vero.txt` sono quelle dei file in `tools/server/` e di `tools/nbt.py` nel checkout.
- L'UUID fuori linea di `Exo` calcolato a parte è `<id>`, il nome del file in `playerdata/` delle corse (`preset-corse.txt`).
- Nelle righe aggiunte dei due diff: nessun "task", piano, ruling, data, percorso di macchina o nome vietato (le righe di firma dei commit sono quelle dell'ambiente).

### Strengths

- `config_vecchia.py`: un elenco solo (`VERSIONI`), confronto testuale e riscontro sul JSON riletto, messaggi che nominano la voce; ogni ramo visto rosso (`chiavi-rosso.txt`, `chiavi-mano.txt`).
- Il confronto della config in `server.sh:267` è diventato `cmp` con il file versionato: non dipende più da un `config-vecchia.json` di una corsa prima, e l'ultimo avvio prova anche il file della parte del pesante.
- `prova.sh`: porta propria per i repository finti (un server vero acceso non fa più cadere tutto) e ciclo del caso "interrotto" che finisce anche se lo script muore.
- `client_shot.sh`: la sparizione del file dal mondo è un errore (uscita 1), ed è stata vista rossa nel gioco vero; guardie viste anche con un altro nome dello stesso file.
- La strada del file preparato nel mondo è provata nel client vero su 1.21.1-neoforge e 1.20.1-forge, con impronte uguali.
- La soglia è provata con un rosso sia nel selftest sia in Java; i controlli sulle sedici cartelle archiviate sono fatti su copie (`archiviate.txt`, 164 ok, 0 KO).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/client/client_shot.sh:413-418`: se `EXO_SHOT_PRESET_FILE` indica il file del mondo stesso (`versions/<variante>/run-shot-server/world/data/...`, per ripartire da una corsa di prima), la guardia di esistenza passa, `rm -rf "$sdir/world"` lo cancella e il `cp` fallisce: il file è perso. La copia fra gli scatti è protetta (riga 395), questa no. Rimedio: un secondo `-ef` contro quel percorso, o una riga nel README.
2. `tools/server/quattro.sh:29,33`: il comportamento nuovo (uscita 1 se una variante fallisce, 2 senza cartella) non ha un caso in `prova.sh` né una prova in `task-1-prove/`. Una riga di regressione tornerebbe a uscire con 0 in silenzio. Due casi (variante inesistente, nessun argomento) costano poco.
3. `tools/server/server.sh:271-272`: quando la config è cambiata, il KO riporta il testo di `cmp` ("cmp: EOF on <percorso assoluto> after byte 1955, in line 94", si veda il caso `config-riscritta`): è in inglese, sotto `tools/`, e non dice che il file è cambiato. Meglio "il file non è più config-4b1.json" seguito dal dettaglio.
4. `tools/client/preset_file.py`: le 27 chiamate giuste, sbagliate e su file rovinati stanno solo nel registro delle prove; nel repository non c'è un `--selftest`, e le prove dei preset dei task dopo si appoggiano a questo lettore. Non era chiesto.

### Assessment

**Task quality:** Approved

**Reasoning:** I tre strumenti e il quarto pezzo fanno ciò che è chiesto, con rossi veri e una corsa vera sullo stato finale; restano solo rifiniture che non toccano l'affidabilità del cancello.
