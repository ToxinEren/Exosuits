## Esito per rilievo

- **1. Il suggerimento di "applica" copre quante tinte mancano**: RISOLTO. `StationLayout.tooltipY` (`client/StationLayout.java:1016`) alza il riquadro fino alla cima di `COST_ROW` e `StationScreen.java:310` lo usa per ogni suggerimento. JUnit `StationLayoutTest.java:702`, controllo `tinte-mancanti` (`tools/client/m4b_shots.sh:760`), visti rossi. Ho guardato lo scatto verde di neoforge: "Dyes: 10, you lack 10" si legge intero. Lo scarto del preset a due colori (`m4b_shots.sh:584`) va bene: il difetto non passa, perché il controllo cade su qualunque sovrapposizione (1200 pixel con il codice di prima, 116 con un solo pixel di schermata). Il caso esatto "you lack 1" non sta in uno scatto.
- **2. Telaio senza pezzi e vernice**: RISOLTO. `gametest/PresetGameTests.java:336`: salva, "All" più una tinta, "applica"; `REFUSED`, tinte, preset e telaio restano. Visto rosso con due difetti messi apposta; 353 test in mondo.
- **3. Mezza tuta non dipinta passa**: RISOLTO. Riquadri per pezzo in `m4b_shots.sh:430` (anteprima), `:441` (secondario), `:460` (mondo), grandezza del riquadro `:465`, `PRESET_MIN=810` `:454`, pesante in `m4p2_shots.sh:215`. I falsi di un pezzo alla volta cadono tutti (`falsi-35.txt`, `falsi-35p.txt`). Scarti verificati da me sulle maschere: i riquadri delle anteprime (sei, quattro, sei del pesante) non hanno un pixel di altri pezzi; i due riquadri delle braccia proposti per `regioni` hanno 382 e 371 pixel del torso e nessuno delle braccia, quindi spostarli era giusto. I sei riquadri di `mondo` li giudico dai falsi: anche le due braccia e il "solo torso" con l'anteprima buona cadono. Resta il limite dichiarato: un pezzo dipinto solo in parte può passare.
- **4. Server che si ferma da solo**: RISOLTO. `tools/server/server.sh:236`; caso `crolla` in `prova.sh:110`, visto rosso. Sulle console archiviate che ho contato, le sole senza la riga sono di server finti (crollo, muto, interrotto).
- **5. Tuta dipinta addosso**: RISOLTO. Controllo `addosso` (`m4b_shots.sh:799`, soglia `:470`), falso con `front` non dipinta, i tre scatti finali fra quelli da guardare in testa allo script e nel README. Il limite (un pezzo solo non si vede) è scritto.
- **6. Ctrl-C su `quattro.sh`**: RISOLTO. `tools/server/quattro.sh:34`; caso in `prova.sh:184` con SIGINT a un gruppo suo, visto rosso. Un TERM al solo `quattro.sh` lascia andare `server.sh`: dichiarato, ed era così anche prima.
- **7. `client_shot.sh` perde config o preferenze**: RISOLTO. `tools/client/client_shot.sh:447` e `:451`, prima di ogni `rm`; tre casi nella selftest, visti rossi; README aggiornato.
- **8. `costo` e `regioni` non guardano il colore**: RISOLTO. `m4b_shots.sh:738` (0 rossi) e `:728` (lime in `prova-secondario`), ognuno con il suo falso (`falsi-8.txt`).
- **9. La selftest di `measure_lib.sh` eredita `_SOLO_CONTROLLI`**: RISOLTO. `tools/client/measure_lib.sh:463`, vale per ogni sequenza; visto rosso.

## Guasti introdotti dalle correzioni

Nessuno, né critico, né importante, né minore.

## Osservazioni fuori dal diff

- `README.md:43` (radice) descrive ancora la sequenza di prima: dichiarato dall'implementatore, lo scrive un altro.

## Controlli fatti da me

- "Solo controlli" con gli script di `2449975` su copie (in `rerev/fab/`): `m4b` di 1.21.1-fabric 22 ok, `m4p2` di 1.20.1-fabric 7 ok, uscita 0.
- Conto dei pixel dei riquadri per pezzo sulle maschere di `tondata/due` (`rerev/masc.py`, `rerev/br.py`).
- Non ho rifatto Gradle, client, server, `prova.sh` né le selftest: valgono le uscite archiviate. Checkout pulito.

**Verdetto:** tutti e nove i rilievi risolti, nessun guasto nuovo critico o importante.
